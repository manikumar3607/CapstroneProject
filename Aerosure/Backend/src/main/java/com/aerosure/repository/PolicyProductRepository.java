package com.aerosure.repository;

import com.aerosure.entity.PolicyProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PolicyProductRepository extends JpaRepository<PolicyProduct, Long> {
    List<PolicyProduct> findAllByActiveTrue();
    boolean existsByName(String name);
}
