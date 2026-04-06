package com.aerosure.service;

import com.aerosure.dto.ApplyPolicyRequest;
import com.aerosure.dto.PolicyDTO;
import com.aerosure.entity.*;
import com.aerosure.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock private PolicyRepository policyRepository;
    @Mock private PolicyProductRepository policyProductRepository;
    @Mock private AerospaceAssetRepository aerospaceAssetRepository;
    @Mock private UserRepository userRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private PolicyService policyService;

    private PolicyProduct mockProduct;
    private AerospaceAsset mockAsset;
    private Customer mockCustomer;
    private User mockCustomerUser;

    @BeforeEach
    void setUp() {
        mockCustomerUser = new User();
        mockCustomerUser.setId(1L);
        mockCustomerUser.setUsername("testcustomer");
        mockCustomerUser.setRole(Role.CUSTOMER);

        mockCustomer = new Customer();
        mockCustomer.setId(1L);
        mockCustomer.setCompanyName("AirCo");
        mockCustomer.setUser(mockCustomerUser);

        mockAsset = new AerospaceAsset();
        mockAsset.setId(10L);
        mockAsset.setModel("Boeing 737");
        mockAsset.setManufacturer("Boeing");
        mockAsset.setSerialNumber("B737-TEST");
        mockAsset.setManufacturingYear(2010); // 15+ years old → risk > 1.0
        mockAsset.setEstimatedValue(5_000_000.0);
        mockAsset.setCustomer(mockCustomer);

        mockProduct = new PolicyProduct();
        mockProduct.setId(1L);
        mockProduct.setName("Hull Insurance");
        mockProduct.setBaseRate(0.5);
        mockProduct.setActive(true);
        mockProduct.setMaxCoverageAmount(4_000_000.0);
        mockProduct.setAggregateLimit(8_000_000.0);
        mockProduct.setDeductibleAmount(50_000.0);
        mockProduct.setDurationInMonths(12);
    }

    // ─── calculateRiskScore ───────────────────────────────────────────

    @Test
    void applyPolicy_computesNonZeroRiskScore() {
        when(policyProductRepository.findById(1L)).thenReturn(Optional.of(mockProduct));
        when(aerospaceAssetRepository.findById(10L)).thenReturn(Optional.of(mockAsset));
        when(policyRepository.findAll()).thenReturn(List.of());
        when(userRepository.findAll()).thenReturn(List.of());
        when(policyRepository.save(any(Policy.class))).thenAnswer(i -> {
            Policy p = i.getArgument(0);
            p.setId(100L);
            return p;
        });

        ApplyPolicyRequest req = new ApplyPolicyRequest(1L, 10L, PaymentFrequency.ANNUAL);
        Policy result = policyService.applyPolicy(req);

        assertTrue(result.getRiskScore() > 1.0, "Risk score must be > 1.0 for a 15-year-old aircraft");
        assertTrue(result.getPremium() > 0, "Premium must be computed at apply time");
    }

    @Test
    void applyPolicy_riskScore_cappedAt9ForVeryOldAircraft() {
        mockAsset.setManufacturingYear(1950); // 75+ years
        when(policyProductRepository.findById(1L)).thenReturn(Optional.of(mockProduct));
        when(aerospaceAssetRepository.findById(10L)).thenReturn(Optional.of(mockAsset));
        when(policyRepository.findAll()).thenReturn(List.of());
        when(userRepository.findAll()).thenReturn(List.of());
        when(policyRepository.save(any())).thenAnswer(i -> { Policy p = i.getArgument(0); p.setId(1L); return p; });

        Policy result = policyService.applyPolicy(new ApplyPolicyRequest(1L, 10L, PaymentFrequency.ANNUAL));

        assertEquals(9.0, result.getRiskScore(), "Risk must be capped at 9.0");
    }

    @Test
    void applyPolicy_inactiveProduct_throwsException() {
        mockProduct.setActive(false);
        when(policyProductRepository.findById(1L)).thenReturn(Optional.of(mockProduct));

        assertThrows(RuntimeException.class, () ->
            policyService.applyPolicy(new ApplyPolicyRequest(1L, 10L, PaymentFrequency.ANNUAL)));
    }

    @Test
    void applyPolicy_duplicateActivePolicy_throwsException() {
        Policy existing = Policy.builder()
                .id(99L).policyProduct(mockProduct).aerospaceAsset(mockAsset)
                .status(PolicyStatus.ACTIVE).riskScore(1.5).premium(1000.0)
                .isPaid(true).build();

        when(policyProductRepository.findById(1L)).thenReturn(Optional.of(mockProduct));
        when(aerospaceAssetRepository.findById(10L)).thenReturn(Optional.of(mockAsset));
        when(policyRepository.findAll()).thenReturn(List.of(existing));

        assertThrows(RuntimeException.class, () ->
            policyService.applyPolicy(new ApplyPolicyRequest(1L, 10L, PaymentFrequency.ANNUAL)));
    }

    @Test
    void applyPolicy_monthlyFrequency_addsSurcharge() {
        when(policyProductRepository.findById(1L)).thenReturn(Optional.of(mockProduct));
        when(aerospaceAssetRepository.findById(10L)).thenReturn(Optional.of(mockAsset));
        when(policyRepository.findAll()).thenReturn(List.of());
        when(userRepository.findAll()).thenReturn(List.of());
        when(policyRepository.save(any())).thenAnswer(i -> { Policy p = i.getArgument(0); p.setId(1L); return p; });

        Policy annualPolicy = policyService.applyPolicy(new ApplyPolicyRequest(1L, 10L, PaymentFrequency.ANNUAL));

        when(policyRepository.findAll()).thenReturn(List.of()); // Reset
        when(policyRepository.save(any())).thenAnswer(i -> { Policy p = i.getArgument(0); p.setId(2L); return p; });
        Policy monthlyPolicy = policyService.applyPolicy(new ApplyPolicyRequest(1L, 10L, PaymentFrequency.MONTHLY));

        // Monthly premium should be roughly annualPremium * 1.05 / 12
        double expectedMonthly = Math.round(annualPolicy.getPremium() * 1.05 / 12.0 * 100.0) / 100.0;
        assertEquals(expectedMonthly, monthlyPolicy.getPremium(), 0.01);
    }

    @Test
    void toDTO_mapsAllFlatFields() {
        Policy policy = Policy.builder()
                .id(1L).policyProduct(mockProduct).aerospaceAsset(mockAsset)
                .riskScore(2.5).premium(50000.0).status(PolicyStatus.ACTIVE)
                .isPaid(true).paymentFrequency(PaymentFrequency.ANNUAL)
                .totalPaidOut(0.0).totalPaidPremiums(50000.0).build();

        PolicyDTO dto = policyService.toDTO(policy);

        assertEquals(10L, dto.assetId());
        assertEquals("Boeing 737", dto.assetModel());
        assertEquals("B737-TEST", dto.assetSerialNumber());
        assertEquals(2.5, dto.riskScore());
        assertEquals("Hull Insurance", dto.productName());
        assertEquals(PolicyStatus.ACTIVE, dto.status());
    }
}
