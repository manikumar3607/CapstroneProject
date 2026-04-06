package com.aerosure.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "reinsurances")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reinsurance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "policy_id", referencedColumnName = "id", nullable = false)
    private Policy policy;

    @Column(nullable = false)
    private String reinsurerName;

    @Column(nullable = false)
    private Double sharePercentage;
}
