package com.aerosure.service;

import com.aerosure.entity.Policy;
import com.aerosure.entity.Reinsurance;
import com.aerosure.repository.PolicyRepository;
import com.aerosure.repository.ReinsuranceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReinsuranceService {

    @Autowired
    private ReinsuranceRepository reinsuranceRepository;

    @Autowired
    private PolicyRepository policyRepository;

    public Reinsurance addReinsurance(Long policyId, String reinsurerName, Double sharePercentage) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found"));

        Reinsurance reinsurance = Reinsurance.builder()
                .policy(policy)
                .reinsurerName(reinsurerName)
                .sharePercentage(sharePercentage)
                .build();

        return reinsuranceRepository.save(reinsurance);
    }

    public List<Reinsurance> getAllReinsurances() {
        return reinsuranceRepository.findAll();
    }
}
