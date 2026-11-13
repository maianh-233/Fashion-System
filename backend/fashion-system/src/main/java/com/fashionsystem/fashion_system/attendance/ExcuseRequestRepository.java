package com.fashionsystem.fashion_system.attendance;

import com.fashionsystem.fashion_system.attendance.ExcuseRequest;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExcuseRequestRepository extends JpaRepository<ExcuseRequest, UUID> {
}
