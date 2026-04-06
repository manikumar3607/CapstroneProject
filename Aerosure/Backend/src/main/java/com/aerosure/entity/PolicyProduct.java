package com.aerosure.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "policy_products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private Double baseRate;

    private String description;

    private Integer durationInMonths;

    private Double maxCoverageAmount;

    private Double aggregateLimit;

    private Double deductibleAmount;

    private Integer minClaimIntervalDays;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
