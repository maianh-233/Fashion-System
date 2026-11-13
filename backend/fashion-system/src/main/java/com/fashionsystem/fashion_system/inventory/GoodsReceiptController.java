package com.fashionsystem.fashion_system.inventory;

import com.fashionsystem.fashion_system.inventory.GoodsReceiptDto;
import com.fashionsystem.fashion_system.inventory.GoodsReceiptRequest;
import com.fashionsystem.fashion_system.inventory.GoodsReceiptItemRequest;
import com.fashionsystem.fashion_system.inventory.GoodsReceiptItemDto;
import com.fashionsystem.fashion_system.security.AuthenticatedUser;
import com.fashionsystem.fashion_system.inventory.GoodsReceiptService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.fashionsystem.fashion_system.security.Permissions;

/** Store-scoped import receipt API. Actor and effective Store always come from the backend. */
@RestController
@RequestMapping("/api/import-receipts")
@RequiredArgsConstructor
@PreAuthorize("principal instanceof T(com.fashionsystem.fashion_system.security.AuthenticatedUser)")
public class GoodsReceiptController {
    private final GoodsReceiptService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_CREATE + "')")
    public GoodsReceiptDto create(Authentication auth, @Valid @RequestBody GoodsReceiptRequest request) {
        return service.create(userId(auth), request);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_VIEW + "')")
    public Page<GoodsReceiptDto> list(Authentication auth,
            @RequestParam(required = false) String keyword,
            @RequestParam UUID storeId,
            @RequestParam(required = false) UUID supplierId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return service.getList(userId(auth), keyword, storeId, supplierId, status, fromDate, toDate, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_VIEW + "')")
    public GoodsReceiptDto detail(Authentication auth, @PathVariable UUID id) {
        return service.getById(userId(auth), id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_UPDATE + "')")
    public GoodsReceiptDto update(Authentication auth, @PathVariable UUID id,
            @Valid @RequestBody GoodsReceiptRequest request) {
        return service.update(userId(auth), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_CANCEL + "')")
    public void delete(Authentication auth, @PathVariable UUID id) {
        service.delete(userId(auth), id);
    }

    @GetMapping("/{id}/items")
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_VIEW + "')")
    public List<GoodsReceiptItemDto> items(Authentication auth, @PathVariable UUID id) {
        return service.getItems(userId(auth), id);
    }

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_UPDATE + "')")
    public GoodsReceiptItemDto addItem(Authentication auth, @PathVariable UUID id,
            @Valid @RequestBody GoodsReceiptItemRequest request) {
        return service.addItem(userId(auth), id, request);
    }

    @PutMapping("/{id}/items/{itemId}")
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_UPDATE + "')")
    public GoodsReceiptItemDto updateItem(Authentication auth, @PathVariable UUID id,
            @PathVariable UUID itemId, @Valid @RequestBody GoodsReceiptItemRequest request) {
        return service.updateItem(userId(auth), id, itemId, request);
    }

    @DeleteMapping("/{id}/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_UPDATE + "')")
    public void deleteItem(Authentication auth, @PathVariable UUID id, @PathVariable UUID itemId) {
        service.removeItem(userId(auth), id, itemId);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_CONFIRM + "')")
    public GoodsReceiptDto approve(Authentication auth, @PathVariable UUID id) {
        return service.approve(userId(auth), id);
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_UPDATE + "')")
    public GoodsReceiptDto submit(Authentication auth, @PathVariable UUID id) {
        return service.submit(userId(auth), id);
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_CONFIRM + "')")
    public GoodsReceiptDto confirm(Authentication auth, @PathVariable UUID id) {
        return service.confirm(userId(auth), id);
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_COMPLETE + "')")
    public GoodsReceiptDto complete(Authentication auth, @PathVariable UUID id,
                                    @RequestBody(required = false) CompleteRequest request) {
        return service.complete(userId(auth), id, request == null ? null : request.received());
    }

    /** @param received số thực nhận theo id dòng; bỏ trống là nhận đủ */
    public record CompleteRequest(java.util.Map<UUID, Integer> received) {}

    /** @param reason bắt buộc khi hủy phiếu đã duyệt */
    public record CancelRequest(@jakarta.validation.constraints.Size(max = 500) String reason) {}

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('" + Permissions.IMPORT_RECEIPT_CANCEL + "')")
    public GoodsReceiptDto cancel(Authentication auth, @PathVariable UUID id,
                                  @jakarta.validation.Valid @RequestBody(required = false) CancelRequest request) {
        return service.cancel(userId(auth), id, request == null ? null : request.reason());
    }

    private UUID userId(Authentication authentication) {
        return ((AuthenticatedUser) authentication.getPrincipal()).userId();
    }
}
