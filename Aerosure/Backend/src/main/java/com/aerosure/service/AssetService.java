package com.aerosure.service;

import com.aerosure.entity.AerospaceAsset;
import com.aerosure.entity.Customer;
import com.aerosure.repository.AerospaceAssetRepository;
import com.aerosure.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssetService {

    @Autowired
    private AerospaceAssetRepository assetRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public AerospaceAsset registerAsset(Long customerId, AerospaceAsset asset) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        asset.setCustomer(customer);
        return assetRepository.save(asset);
    }

    public List<AerospaceAsset> getAllAssets() {
        return assetRepository.findAll();
    }

    public List<AerospaceAsset> getAssetsByCustomer(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return assetRepository.findByCustomerId(customer.getId());
    }
}
