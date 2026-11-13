package com.fashionsystem.fashion_system.attendance;

import com.fashionsystem.fashion_system.attendance.LeaveType;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, UUID> {
    boolean existsByCodeIgnoreCase(String code);
}
