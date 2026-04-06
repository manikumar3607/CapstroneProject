//package com.aerosure.service;
//
//import com.aerosure.entity.AerospaceAsset;
//import com.aerosure.entity.Customer;
//import com.aerosure.repository.AerospaceAssetRepository;
//import com.aerosure.repository.CustomerRepository;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.util.Arrays;
//import java.util.List;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class AssetServiceTest {
//
//    @Mock
//    private AerospaceAssetRepository assetRepository;
//
//    @Mock
//    private CustomerRepository customerRepository;a();
//        mockAsset.setSerialNumber("TEST-123");
//    }
//
//    @Test
//    void registerAsset_Success() {
//        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));
//        when(assetRepository.save(any(AerospaceAsset.class))).thenAnswer(i -> {
//            AerospaceAsset asset = i.getArgument(0);
//            asset.setId(10L);
//            return asset;
//        });
//
//        AerospaceAsset result = assetService.registerAsset(1L, mockAsset);
//
//        assertNotNull(result);
//        assertEquals(10L, result.getId());
//        assertEquals(mockCustomer, result.getCustomer());
//    }
//
//    @Test
//    void registerAsset_CustomerNotFound_ThrowsException() {
//        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
//
//        assertThrows(RuntimeException.class, () -> assetService.registerAsset(1L, mockAsset));
//    }
//
//    @Test
//    void getAssetsByCustomer_Success() {
//        when(customerRepository.findByUserUsername("user1")).thenReturn(Optional.of(mockCustomer));
//        when(assetRepository.findByCustomerId(1L)).thenReturn(Arrays.asList(mockAsset));
//
//        List<AerospaceAsset> assets = assetService.getAssetsByCustomer("user1");
//
//        assertFalse(assets.isEmpty());
//        assertEquals(1, assets.size());
//    }
//}
