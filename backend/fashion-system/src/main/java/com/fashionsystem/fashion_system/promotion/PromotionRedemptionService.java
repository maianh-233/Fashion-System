package com.fashionsystem.fashion_system.promotion;

import com.fashionsystem.fashion_system.config.CacheNames;
import com.fashionsystem.fashion_system.promotion.PromotionDto;
import com.fashionsystem.fashion_system.promotion.CustomerPromotionResponse;
import com.fashionsystem.fashion_system.promotion.CustomerPromotion;
import com.fashionsystem.fashion_system.customer.CustomerTier;
import com.fashionsystem.fashion_system.customer.LoyaltyAccount;
import com.fashionsystem.fashion_system.customer.LoyaltyTransaction;
import com.fashionsystem.fashion_system.promotion.Promotion;
import com.fashionsystem.fashion_system.promotion.PromotionStatus;
import com.fashionsystem.fashion_system.promotion.PromotionType;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.promotion.PromotionMapper;
import com.fashionsystem.fashion_system.promotion.CustomerPromotionRepository;
import com.fashionsystem.fashion_system.customer.CustomerTierRepository;
import com.fashionsystem.fashion_system.customer.LoyaltyAccountRepository;
import com.fashionsystem.fashion_system.customer.LoyaltyTransactionRepository;
import com.fashionsystem.fashion_system.promotion.PromotionRepository;
import com.fashionsystem.fashion_system.promotion.PromotionTierRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fashionsystem.fashion_system.customer.LoyaltyPointLots;

/**
 * Khách hàng dùng điểm tích lũy để đổi khuyến mãi loại POINT_REDEMPTION. Mỗi lần đổi trừ điểm, ghi giao dịch
 * REDEEM vào sổ điểm và lưu liên kết khách hàng - khuyến mãi; khách được đổi không giới hạn số lần khi đủ điểm.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PromotionRedemptionService {
    static final String REDEEM_TRANSACTION = "REDEEM";
    static final String REFERENCE_TYPE = "PROMOTION_REDEMPTION";

    private final PromotionRepository promotionRepository;
    private final PromotionTierRepository promotionTierRepository;
    private final CustomerTierRepository tierRepository;
    private final CustomerPromotionRepository customerPromotionRepository;
    private final LoyaltyAccountRepository loyaltyAccountRepository;
    private final LoyaltyTransactionRepository loyaltyTransactionRepository;
    private final PromotionMapper mapper;
    private final LoyaltyPointLots pointLots;

    /** Các khuyến mãi đổi điểm đang hoạt động mà hạng hiện tại của khách được đổi. */
    public Page<PromotionDto> redeemable(UUID customerId, String keyword, Pageable pageable) {
        String normalized = keyword == null ? "" : keyword.trim();
        UUID tierId = tierRepository.findCurrentByCustomerId(customerId).map(CustomerTier::getId).orElse(null);
        return promotionRepository.findRedeemable(normalized, tierId, pageable).map(mapper::toDto);
    }

    /** Voucher riêng của khách (đổi điểm, sinh nhật), mới nhất trước. */
    public Page<CustomerPromotionResponse> mine(UUID customerId, Pageable pageable) {
        return customerPromotionRepository.findAllByCustomerId(customerId, pageable).map(row ->
                new CustomerPromotionResponse(row.getId(), row.getRedeemedAt(), row.getPointsSpent(), null,
                        promotionRepository.findById(row.getPromotionId()).map(mapper::toDto).orElse(null),
                        row.getUsedOrderId(), row.getUsedAt(), row.getSource(), row.getValidFrom(), row.getExpiresAt()));
    }

    /** Đổi điểm lấy khuyến mãi. */
    @Transactional
    @com.fashionsystem.fashion_system.audit.AuditInfrastructure(
            reason = "Customer self-service; recorded in the loyalty_transactions ledger")
    @CacheEvict(cacheNames = CacheNames.PROMOTION_DETAIL, key = "#promotionId")
    public CustomerPromotionResponse redeem(UUID customerId, UUID promotionId) {
        LocalDateTime now = PromotionService.now();
        Promotion promotion = promotionRepository.findByIdForUpdate(promotionId)
                .orElseThrow(() -> BusinessException.notFound("Khuyến mãi không tồn tại"));
        if (promotion.getPromotionType() != PromotionType.POINT_REDEMPTION)
            throw BusinessException.badRequest("Khuyến mãi này không dùng để đổi điểm");
        if (promotion.getStatus() != PromotionStatus.ACTIVE
                || now.isBefore(promotion.getStartDate()) || !now.isBefore(promotion.getEndDate()))
            throw BusinessException.invalidState("Khuyến mãi không trong thời gian đổi điểm");
        if (promotionTierRepository.existsByPromotionId(promotionId)) {
            UUID tierId = tierRepository.findCurrentByCustomerId(customerId).map(CustomerTier::getId).orElse(null);
            if (tierId == null || !promotionTierRepository.existsByPromotionIdAndTierId(promotionId, tierId))
                throw BusinessException.forbidden("Hạng thành viên của bạn không được đổi khuyến mãi này");
        }
        if (promotion.getUsageLimit() != null
                && customerPromotionRepository.countByPromotionId(promotionId) >= promotion.getUsageLimit())
            throw BusinessException.invalidState("Khuyến mãi đã hết lượt đổi");

        int points = promotion.getPointsRequired();
        LoyaltyAccount account = loyaltyAccountRepository.findByCustomerIdForUpdate(customerId)
                .orElseThrow(() -> BusinessException.invalidState("Bạn chưa có điểm tích lũy"));
        int balance = account.getPointsBalance() == null ? 0 : account.getPointsBalance();
        if (balance < points)
            throw BusinessException.invalidState("Bạn không đủ điểm để đổi khuyến mãi này (cần "
                    + points + " điểm, hiện có " + balance + " điểm)");
        account.setPointsBalance(balance - points);
        account.setUpdatedAt(now);
        loyaltyAccountRepository.save(account);
        pointLots.consume(customerId, points, null);

        CustomerPromotion redeemed = customerPromotionRepository.save(CustomerPromotion.builder()
                .customerId(customerId).promotionId(promotionId).pointsSpent(points).redeemedAt(now).build());
        loyaltyTransactionRepository.save(LoyaltyTransaction.builder()
                .customerId(customerId).transactionType(REDEEM_TRANSACTION).points(-points)
                .referenceType(REFERENCE_TYPE).referenceId(redeemed.getId())
                .note("Đổi khuyến mãi " + promotion.getCode()).createdAt(now).build());
        return new CustomerPromotionResponse(redeemed.getId(), now, points, account.getPointsBalance(),
                mapper.toDto(promotion), null, null, redeemed.getSource(), null, null);
    }
}
