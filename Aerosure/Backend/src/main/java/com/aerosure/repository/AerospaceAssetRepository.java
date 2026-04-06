package com.aerosure.repository;

import com.aerosure.entity.AerospaceAsset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AerospaceAssetRepository extends JpaRepository<AerospaceAsset, Long> {
    List<AerospaceAsset> findByCustomerId(Long customerId);
}
