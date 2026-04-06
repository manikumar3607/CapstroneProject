package com.aerosure.service;

import com.aerosure.entity.*;
import com.aerosure.exception.AerosureException;
import com.aerosure.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock private ClaimRepository claimRepository;
    @Mock private PolicyRepository policyRepository;
    @Mock private UserRepository userRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private NotificationService notificationService;
    @Mock private ReinsuranceRepository reinsuranceRepository;

    @InjectMocks
    private ClaimService claimService;

    private Policy mockPolicy;
    private PolicyProduct mockProduct;
    private AerospaceAsset mockAsset;
    private Customer mockCustomer;
    private User mockCustomerUser;

    @BeforeEach
    void setUp() {
        mockCustomerUser = new User();
        mockCustomerUser.setUsername("customer1");

        mockCustomer = new Customer();
        mockCustomer.setId(1L);
        mockCustomer.setUser(mockCustomerUser);

        mockAsset = new AerospaceAsset();
        mockAsset.setId(1L);
        mockAsset.setCustomer(mockCustomer);

        mockProduct = new PolicyProduct();
        mockProduct.setMaxCoverageAmount(1_000_000.0);
        mockProduct.setAggregateLimit(5_000_000.0);
        mockProduct.setDeductibleAmount(10_000.0);
        mockProduct.setMinClaimIntervalDays(30);

        mockPolicy = Policy.builder()
                .id(1L).policyProduct(mockProduct).aerospaceAsset(mockAsset)
                .status(PolicyStatus.ACTIVE).riskScore(2.0).premium(5000.0)
                .isPaid(true).totalPaidOut(0.0)
                .expiryDate(LocalDateTime.now().plusYears(1))
                .build();
    }

    @Test
    void submitClaim_success() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(mockPolicy));
        when(claimRepository.findAll()).thenReturn(List.of());
        when(claimRepository.findFirstByPolicyIdOrderBySubmissionDateDesc(1L))
                .thenReturn(Optional.empty());
        when(userRepository.findAll()).thenReturn(List.of());
        when(claimRepository.save(any())).thenAnswer(i -> {
            Claim c = i.getArgument(0);
            c.setId(10L);
            return c;
        });

        Claim result = claimService.submitClaim(1L, 50_000.0, "Engine fire during takeoff");

        assertNotNull(result);
        assertEquals(ClaimStatus.PENDING_ASSIGNMENT, result.getStatus());
        assertEquals("Engine fire during takeoff", result.getIncidentDescription());
    }

    @Test
    void submitClaim_nonActivePolicy_throwsException() {
        mockPolicy.setStatus(PolicyStatus.PENDING_ASSIGNMENT);
        when(policyRepository.findById(1L)).thenReturn(Optional.of(mockPolicy));

        assertThrows(AerosureException.class, () ->
            claimService.submitClaim(1L, 50_000.0, "Test incident"));
    }

    @Test
    void submitClaim_expiredPolicy_throwsException() {
        mockPolicy.setExpiryDate(LocalDateTime.now().minusDays(1));
        when(policyRepository.findById(1L)).thenReturn(Optional.of(mockPolicy));

        assertThrows(AerosureException.class, () ->
            claimService.submitClaim(1L, 50_000.0, "Test incident"));
    }

    @Test
    void submitClaim_exceedsPerClaimLimit_throwsException() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(mockPolicy));
        when(claimRepository.findFirstByPolicyIdOrderBySubmissionDateDesc(1L))
                .thenReturn(Optional.empty());

        // 1.5M > maxCoverageAmount of 1M
        assertThrows(Exception.class, () ->
            claimService.submitClaim(1L, 1_500_000.0, "Test"));
    }

    @Test
    void submitClaim_exceedsAggregateLimit_throwsException() {
        mockPolicy.setTotalPaidOut(4_900_000.0); // only 100K remaining
        when(policyRepository.findById(1L)).thenReturn(Optional.of(mockPolicy));
        when(claimRepository.findFirstByPolicyIdOrderBySubmissionDateDesc(1L))
                .thenReturn(Optional.empty());

        assertThrows(Exception.class, () ->
            claimService.submitClaim(1L, 500_000.0, "Test"));
    }

    @Test
    void approveClaim_calculatesPayoutCorrectly() {
        Claim claim = Claim.builder()
                .id(1L).policy(mockPolicy).claimAmount(200_000.0)
                .status(ClaimStatus.UNDER_REVIEW).incidentDescription("Hail damage").build();

        User officer = new User();
        officer.setUsername("officer1");

        when(claimRepository.findById(1L)).thenReturn(Optional.of(claim));
        when(userRepository.findByUsername("officer1")).thenReturn(Optional.of(officer));
        when(claimRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(policyRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(reinsuranceRepository.findByPolicyId(any())).thenReturn(Optional.empty());
        when(userRepository.findAll()).thenReturn(List.of());

        Claim approved = claimService.approveClaim(1L, "officer1");

        // Payout = min(200K, 5M - 0) - 10K deductible = 190K
        assertEquals(190_000.0, approved.getApprovedPayoutAmount(), 0.01);
        assertEquals(ClaimStatus.APPROVED, approved.getStatus());
    }
}
