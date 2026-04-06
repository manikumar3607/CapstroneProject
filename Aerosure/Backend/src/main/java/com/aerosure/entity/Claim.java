package com.aerosure.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "claims")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @Column(nullable = false)
    private Double claimAmount;

    private Double approvedPayoutAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    private java.time.LocalDateTime submissionDate;

    @Column(length = 2000)
    private String incidentDescription;

    private String documentPath;

    private String documentOriginalName;

    @ManyToOne
    @JoinColumn(name = "assigned_claims_officer_id")
    private User assignedClaimsOfficer;

    @ManyToOne
    @JoinColumn(name = "reviewed_by_user_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private User reviewedBy;

    @Column(columnDefinition = "TEXT")
    private String aiVerdict;
}
