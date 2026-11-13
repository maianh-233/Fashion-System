package com.fashionsystem.fashion_system.organization;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserDepartmentDto {
    private UUID userId;
    private UUID departmentId;
    private LocalDateTime assignedAt;
}
