package com.aerosure.service;

import com.aerosure.entity.PolicyProduct;
import com.aerosure.repository.PolicyProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PolicyProductService {

    @Autowired
    private PolicyProductRepository policyProductRepository;

    public PolicyProduct createPolicyProduct(PolicyProduct policyProduct) {
        if (policyProductRepository.existsByName(policyProduct.getName())) {
            throw new IllegalArgumentException("A policy product with the name '" + policyProduct.getName() + "' already exists.");
        }
        return policyProductRepository.save(policyProduct);
    }

    public List<PolicyProduct> getAllPolicyProducts() {
        return policyProductRepository.findAll();
    }

    public List<PolicyProduct> getActivePolicyProducts() {
        return policyProductRepository.findAllByActiveTrue();
    }

    public PolicyProduct toggleStatus(Long id) {
        PolicyProduct product = policyProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy product not found"));
        product.setActive(!product.isActive());
        return policyProductRepository.save(product);
    }
}
