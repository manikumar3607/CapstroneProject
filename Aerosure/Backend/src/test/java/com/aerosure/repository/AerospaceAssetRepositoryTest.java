package com.aerosure.repository;

import com.aerosure.entity.AerospaceAsset;
import com.aerosure.entity.Customer;
import com.aerosure.entity.Role;
import com.aerosure.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class AerospaceAssetRepositoryTest {

    @Autowired
    private AerospaceAssetRepository aerospaceAssetRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByCustomerId_ReturnsAssets() {
        User user = User.builder().username("c1").password("p").role(Role.CUSTOMER).build();
        entityManager.persist(user);

        Customer customer = Customer.builder().companyName("AirCo").user(user).build();
        entityManager.persist(customer);

        AerospaceAsset asset = AerospaceAsset.builder()
                .model("Model X")
                .manufacturer("SpaceX")
                .serialNumber("SN1")
                .customer(customer)
                .build();
        aerospaceAssetRepository.save(asset);

        List<AerospaceAsset> result = aerospaceAssetRepository.findByCustomerId(customer.getId());

        assertEquals(1, result.size());
        assertEquals("SN1", result.get(0).getSerialNumber());
    }
}
