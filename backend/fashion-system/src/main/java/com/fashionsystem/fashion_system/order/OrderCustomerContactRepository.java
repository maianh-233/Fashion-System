package com.fashionsystem.fashion_system.order;

import com.fashionsystem.fashion_system.order.OrderCustomerContact;
import java.util.List;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

public interface OrderCustomerContactRepository extends BaseRepository<OrderCustomerContact, UUID> {
    List<OrderCustomerContact> findAllByOrderIdOrderByCreatedAtDesc(UUID orderId);
}
