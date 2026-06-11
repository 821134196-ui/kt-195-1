package com.lab.chem.requisition.repository;

import com.lab.chem.requisition.domain.DualPersonVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DualPersonVerificationRepository extends JpaRepository<DualPersonVerification, Long> {

    Optional<DualPersonVerification> findByOrderId(Long orderId);
}
