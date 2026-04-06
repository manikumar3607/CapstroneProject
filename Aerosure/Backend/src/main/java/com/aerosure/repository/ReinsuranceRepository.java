package com.aerosure.repository;

import com.aerosure.entity.Reinsurance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReinsuranceRepository extends JpaRepository<Reinsurance, Long> {
    java.util.Optional<Reinsurance> findByPolicyId(Long policyId);
}
