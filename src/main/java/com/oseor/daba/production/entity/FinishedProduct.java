package com.oseor.daba.production.entity;

import com.oseor.daba.audit.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "finished_products")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class FinishedProduct extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_lot_id")
    private ProductionLot productionLot;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "lot_number", nullable = false, length = 100, unique = true)
    private String lotNumber;

    @Column(name = "elevage_lot_number", length = 100)
    private String elevageLotNumber;

    @Column(name = "date_fabrication")
    private LocalDate dateFabrication;

    @Column(name = "date_limite")
    private LocalDate dateLimite;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Double weight;

    @Column(nullable = false, length = 50)
    private String status;

    @Column(nullable = false)
    private Integer stock;
}
