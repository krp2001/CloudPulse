package com.cloudpulse.repository;

import com.cloudpulse.model.HealthCheckResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface HealthCheckResultRepository extends JpaRepository<HealthCheckResult, UUID> {
    List<HealthCheckResult> findByService_IdOrderByCheckedAtDesc(UUID serviceId);
}