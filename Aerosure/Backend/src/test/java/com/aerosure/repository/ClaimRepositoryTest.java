package com.aerosure.repository;

import com.aerosure.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class ClaimRepositoryTest {

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByPolicyAerospaceAssetCustomerId_ReturnsClaims() {
        User user = User.builder().username("c1").password("p").role(Role.CUSTOMER).build();
        entityManager.persist(user);

        Customer customer = Customer.builder().companyName("AirCo").user(user).build();
        entityManager.persist(customer);

        AerospaceAsset asset = AerospaceAsset.builder()
                .model("M1").manufacturer("X").serialNumber("S1").customer(customer).build();
        entityManager.persist(asset);

        PolicyProduct product = PolicyProduct.builder().name("P1").baseRate(1.0).active(true).build();
        entityManager.persist(product);

        Policy policy = Policy.builder()
                .aerospaceAsset(asset)
                .policyProduct(product)
                .status(PolicyStatus.ACTIVE)
                .build();
        entityManager.persist(policy);

        Claim claim = Claim.builder()
                .policy(policy)
                .claimAmount(1000.0)
                .status(ClaimStatus.PENDING_ASSIGNMENT)
                .build();
        claimRepository.save(claim);

        List<Claim> result = claimRepository.findByPolicyAerospaceAssetCustomerId(customer.getId());

        assertEquals(1, result.size());
        assertEquals(1000.0, result.get(0).getClaimAmount());
    }
}
