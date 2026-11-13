package com.fashionsystem.fashion_system.attendance;

import com.fashionsystem.fashion_system.attendance.OvertimeRequest;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OvertimeRequestRepository extends JpaRepository<OvertimeRequest, UUID> {
}
