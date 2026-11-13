package com.fashionsystem.fashion_system.customer;

import com.fashionsystem.fashion_system.customer.CustomerMembershipStatus;
import com.fashionsystem.fashion_system.customer.CustomerSource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record CustomerDetailResponse(
        UUID id, String customerCode, String fullName, String phone, String email,
        LocalDate birthday, String gender, String note, CustomerSource source,
        CustomerMembershipStatus membershipStatus, UUID originStoreId, String originStoreName,
        String tier, boolean hasWebAccount, Boolean active,
        LocalDateTime createdAt, LocalDateTime updatedAt) {
}

