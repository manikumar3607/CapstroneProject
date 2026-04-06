package com.aerosure.service;

import com.aerosure.entity.Policy;
import com.aerosure.entity.Reinsurance;
import com.aerosure.repository.PolicyRepository;
import com.aerosure.repository.ReinsuranceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReinsuranceServiceTest {

    @Mock
    private ReinsuranceRepository reinsuranceRepository;

    @Mock
    private PolicyRepository policyRepository;

    @InjectMocks
    private ReinsuranceService reinsuranceService;

    @Test
    void addReinsurance_Success() {
        Policy policy = Policy.builder().id(1L).build();
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));
        when(reinsuranceRepository.save(any(Reinsurance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reinsurance result = reinsuranceService.addReinsurance(1L, "Swiss Re", 25.0);

        assertNotNull(result);
        assertEquals("Swiss Re", result.getReinsurerName());
        assertEquals(25.0, result.getSharePercentage());
        assertEquals(policy, result.getPolicy());
    }

    @Test
    void addReinsurance_ThrowsException_IfPolicyNotFound() {
        when(policyRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reinsuranceService.addReinsurance(1L, "Swiss Re", 25.0));
    }
}
