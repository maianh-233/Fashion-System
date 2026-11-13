package com.fashionsystem.fashion_system.order;

import com.fashionsystem.fashion_system.order.RefundDto;
import com.fashionsystem.fashion_system.order.Order;
import com.fashionsystem.fashion_system.payment.Payment;
import com.fashionsystem.fashion_system.payment.PaymentTransaction;
import com.fashionsystem.fashion_system.order.Refund;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.order.RefundMapper;
import com.fashionsystem.fashion_system.order.OrderRepository;
import com.fashionsystem.fashion_system.payment.PaymentRepository;
import com.fashionsystem.fashion_system.payment.PaymentTransactionRepository;
import com.fashionsystem.fashion_system.order.RefundRepository;
import com.fashionsystem.fashion_system.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fashionsystem.fashion_system.customer.LoyaltyEarningService;

/** Quản lý yêu cầu hoàn tiền và đồng bộ trạng thái payment/order. */
@Service
@com.fashionsystem.fashion_system.audit.BusinessAudit("REFUND")
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RefundService {
    private static final Set<String> SORT_FIELDS = Set.of(
            "id", "paymentId", "refundCode", "amount", "status", "requestedBy", "requestedAt", "processedAt");
    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RefundMapper mapper;
    private final LoyaltyEarningService loyalty;

    /** Tạo yêu cầu hoàn tiền sau khi kiểm tra số tiền còn có thể hoàn. */
    @Transactional
    public RefundDto request(RefundDto request) {
        Payment payment = paymentRepository.findByIdForUpdate(request.getPaymentId())
                .orElseThrow(() -> BusinessException.notFound("Payment không tồn tại"));
        if (!Set.of("SUCCESS", "REFUNDED").contains(payment.getStatus()))
            throw BusinessException.invalidState("Chỉ payment thành công mới được hoàn tiền");
        if (request.getAmount() == null || request.getAmount().signum() <= 0)
            throw BusinessException.badRequest("Số tiền hoàn phải lớn hơn 0");
        BigDecimal remaining = payment.getAmount().subtract(refundRepository.sumCommittedAmount(payment.getId()));
        if (request.getAmount().compareTo(remaining) > 0)
            throw BusinessException.badRequest("Số tiền hoàn vượt số tiền còn có thể hoàn");
        if (request.getRequestedBy() != null && !userRepository.existsById(request.getRequestedBy()))
            throw BusinessException.notFound("Người yêu cầu hoàn tiền không tồn tại");
        String code = normalizeNullable(request.getRefundCode());
        if (code != null && refundRepository.existsByRefundCode(code))
            throw BusinessException.conflict("Mã hoàn tiền đã tồn tại");
        Refund refund = Refund.builder().paymentId(payment.getId()).refundCode(code).amount(request.getAmount())
                .reason(request.getReason()).status("PENDING").requestedBy(request.getRequestedBy())
                .requestedAt(LocalDateTime.now()).build();
        return mapper.toDto(refundRepository.save(refund));
    }

    /** Lấy chi tiết yêu cầu hoàn tiền. */
    @Transactional(readOnly = true)
    public RefundDto getById(UUID id) { return mapper.toDto(requireRefund(id)); }

    /** Lấy yêu cầu hoàn tiền với bộ lọc và phân trang. */
    @Transactional(readOnly = true)
    public Page<RefundDto> getList(UUID paymentId, String status, String keyword, Pageable pageable) {
        validateSort(pageable);
        return refundRepository.search(paymentId, normalize(status), trimToEmpty(keyword), pageable).map(mapper::toDto);
    }

    /** Hoàn tất yêu cầu hoàn tiền và ghi transaction REFUND append-only. */
    @Transactional
    public RefundDto complete(UUID id, String gatewayTransactionId, String rawResponse) {
        Refund refund = requirePendingForUpdate(id);
        Payment payment = paymentRepository.findByIdForUpdate(refund.getPaymentId())
                .orElseThrow(() -> BusinessException.notFound("Payment không tồn tại"));
        if (refund.getRefundCode() == null) refund.setRefundCode("HT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        refund.setStatus("COMPLETED");
        refund.setProcessedAt(LocalDateTime.now());
        refundRepository.save(refund);
        refundRepository.flush();
        transactionRepository.save(PaymentTransaction.builder().paymentId(payment.getId())
                .gatewayTransactionId(trimToNull(gatewayTransactionId)).transactionType("REFUND")
                .amount(refund.getAmount()).status("SUCCESS").rawResponse(rawResponse)
                .createdAt(LocalDateTime.now()).build());
        BigDecimal refunded = refundRepository.sumCompletedAmount(payment.getId());
        if (refunded.compareTo(payment.getAmount()) >= 0) {
            payment.setStatus("REFUNDED");
            if (!refund.isDuplicatePayment()) syncOrderStatus(payment.getOrderId(), "REFUNDED");
        }
        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);
        if (!refund.isDuplicatePayment()) loyalty.reverseForRefund(refund, payment);
        return mapper.toDto(refund);
    }

    /** Từ chối yêu cầu hoàn tiền đang chờ xử lý. */
    @Transactional
    public RefundDto reject(UUID id) {
        return reject(id, null);
    }

    /** Từ chối yêu cầu hoàn tiền kèm lý do. */
    @Transactional
    public RefundDto reject(UUID id, String reason) {
        Refund refund = requirePendingForUpdate(id);
        refund.setRejectReason(trimToNull(reason));
        refund.setStatus("REJECTED");
        refund.setProcessedAt(LocalDateTime.now());
        return mapper.toDto(refundRepository.save(refund));
    }

    private Refund requireRefund(UUID id) {
        return refundRepository.findById(id).orElseThrow(() -> BusinessException.notFound("Yêu cầu hoàn tiền không tồn tại"));
    }
    private Refund requirePendingForUpdate(UUID id) {
        Refund refund = refundRepository.findByIdForUpdate(id)
                .orElseThrow(() -> BusinessException.notFound("Yêu cầu hoàn tiền không tồn tại"));
        if (!"PENDING".equals(refund.getStatus())) throw BusinessException.invalidState("Yêu cầu hoàn tiền không còn chờ xử lý");
        return refund;
    }
    private void syncOrderStatus(UUID orderId, String status) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> BusinessException.notFound("Đơn hàng không tồn tại"));
        order.setPaymentStatus(status); order.setUpdatedAt(LocalDateTime.now()); orderRepository.save(order);
        // Đơn tách: thanh toán ở đơn tổng, các đơn con hiển thị cùng trạng thái.
        orderRepository.findAllByParentOrderId(orderId).forEach(child -> {
            child.setPaymentStatus(status); child.setUpdatedAt(LocalDateTime.now()); orderRepository.save(child);
        });
    }
    private void validateSort(Pageable pageable) {
        if (pageable.getSort().stream().anyMatch(o -> !SORT_FIELDS.contains(o.getProperty())))
            throw BusinessException.badRequest("Trường sắp xếp hoàn tiền không hợp lệ");
    }
    private String normalize(String value) { return value == null ? "" : value.trim().toUpperCase(Locale.ROOT); }
    private String normalizeNullable(String value) { String v = trimToNull(value); return v == null ? null : v.toUpperCase(Locale.ROOT); }
    private String trimToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private String trimToEmpty(String value) { return value == null ? "" : value.trim(); }
}
