package com.aerosure.service;

import com.aerosure.entity.Policy;
import com.aerosure.entity.PolicyStatus;
import com.aerosure.repository.PolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class PolicyExpiryScheduler {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private NotificationService notificationService;

    // Run every day at midnight
    @Scheduled(cron = "0 0 0 * * *")
    public void processExpiredPolicies() {
        LocalDateTime now = LocalDateTime.now();
        List<Policy> activePolicies = policyRepository.findAll().stream()
                .filter(p -> p.getStatus() == PolicyStatus.ACTIVE && p.getExpiryDate() != null)
                .filter(p -> now.isAfter(p.getExpiryDate()))
                .toList();

        for (Policy policy : activePolicies) {
            policy.setStatus(PolicyStatus.EXPIRED);
            policyRepository.save(policy);

            // Notify Customer
            notificationService.createNotification(
                policy.getAerospaceAsset().getCustomer().getUser(),
                "Your policy #" + policy.getId() + " for asset " + policy.getAerospaceAsset().getSerialNumber() + " has expired.",
                "POLICY_EXPIRED"
            );
        }
    }
}
