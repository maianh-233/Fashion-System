package com.fashionsystem.fashion_system.attendance;

import com.fashionsystem.fashion_system.attendance.LeaveRequest;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {
}
