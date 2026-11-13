package com.fashionsystem.fashion_system.customer;

import com.fashionsystem.fashion_system.customer.CustomerSource;
import java.util.UUID;

public record CustomerLookupResponse(
        UUID id, String customerCode, String fullName, String phone, String email,
        CustomerSource source, UUID originStoreId, boolean editable) {
}

