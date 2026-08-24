package com.oseor.daba.production.entity;

import com.oseor.daba.audit.Auditable;
import com.oseor.daba.elevage.entity.Lot;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "production_lots")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ProductionLot extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "elevage_lot_id")
    private Lot elevageLot;

    @Column(name = "elevage_lot_number", length = 100)
    private String elevageLotNumber;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Double weight;

    @Column(name = "date_fabrication")
    private LocalDate dateFabrication;

    @Column(name = "date_limite")
    private LocalDate dateLimite;

    private String responsible;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ProductionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "quality_status", nullable = false, length = 20)
    private QualityStatus qualityStatus;

    @Column(columnDefinition = "TEXT")
    private String observations;
}
