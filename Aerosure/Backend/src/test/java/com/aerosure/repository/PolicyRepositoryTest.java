package com.aerosure.repository;

import com.aerosure.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class PolicyRepositoryTest {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByAerospaceAssetCustomerId_ReturnsPolicies() {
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
        policyRepository.save(policy);

        List<Policy> result = policyRepository.findByAerospaceAssetCustomerId(customer.getId());

        assertEquals(1, result.size());
        assertEquals("S1", result.get(0).getAerospaceAsset().getSerialNumber());
    }
}
