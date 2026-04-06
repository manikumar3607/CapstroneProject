package com.aerosure.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "policies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "policy_product_id", nullable = false)
    private PolicyProduct policyProduct;

    @ManyToOne
    @JoinColumn(name = "aerospace_asset_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private AerospaceAsset aerospaceAsset;

    private Double riskScore;

    private Double premium;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PolicyStatus status;

    @ManyToOne
    @JoinColumn(name = "assigned_underwriter_id")
    private User assignedUnderwriter;

    private Boolean isPaid;

    private java.time.LocalDateTime startDate;

    private java.time.LocalDateTime expiryDate;

    @Builder.Default
    private Double totalPaidOut = 0.0;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PaymentFrequency paymentFrequency = PaymentFrequency.ANNUAL;

    private java.time.LocalDateTime lastRenewalDate;

    @Builder.Default
    private Double totalPaidPremiums = 0.0;

    @ManyToOne
    @JoinColumn(name = "approved_by_user_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private User approvedBy;
}
