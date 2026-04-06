package com.aerosure.service;

import com.aerosure.entity.PolicyProduct;
import com.aerosure.repository.PolicyProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PolicyProductServiceTest {

    @Mock
    private PolicyProductRepository policyProductRepository;

    @InjectMocks
    private PolicyProductService policyProductService;

    private PolicyProduct mockProduct;

    @BeforeEach
    void setUp() {
        mockProduct = PolicyProduct.builder()
                .id(1L)
                .name("Test Product")
                .active(true)
                .build();
    }

    @Test
    void createPolicyProduct_Success() {
        when(policyProductRepository.save(any(PolicyProduct.class))).thenReturn(mockProduct);

        PolicyProduct result = policyProductService.createPolicyProduct(mockProduct);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        verify(policyProductRepository, times(1)).save(mockProduct);
    }

    @Test
    void getActivePolicyProducts_FiltersCorrectly() {
        PolicyProduct p2 = PolicyProduct.builder().active(false).build();
        when(policyProductRepository.findAll()).thenReturn(Arrays.asList(mockProduct, p2));

        List<PolicyProduct> result = policyProductService.getActivePolicyProducts();

        assertEquals(1, result.size());
        assertTrue(result.get(0).isActive());
    }

    @Test
    void toggleStatus_Success() {
        when(policyProductRepository.findById(1L)).thenReturn(Optional.of(mockProduct));
        when(policyProductRepository.save(any(PolicyProduct.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PolicyProduct result = policyProductService.toggleStatus(1L);

        assertFalse(result.isActive());
        verify(policyProductRepository, times(1)).save(mockProduct);
    }
}
