package com.aerosure.repository;

import com.aerosure.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByPolicyAerospaceAssetCustomerId(Long customerId);
    List<Claim> findByAssignedClaimsOfficerUsername(String username);
    java.util.Optional<Claim> findFirstByPolicyIdOrderBySubmissionDateDesc(Long policyId);
}
