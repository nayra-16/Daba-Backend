package com.oseor.daba.production.entity;

import com.oseor.daba.audit.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "production_slaughters")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ProductionSlaughter extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_lot_id", nullable = false)
    private ProductionLot productionLot;

    @Column(name = "slaughter_date", nullable = false)
    private LocalDate slaughterDate;

    @Column(name = "slaughter_time")
    private LocalTime slaughterTime;

    private String responsible;

    @Column(name = "quantity_received", nullable = false)
    private Integer quantityReceived;

    @Column(name = "quantity_slaughtered", nullable = false)
    private Integer quantitySlaughtered;

    @Column(nullable = false)
    private Integer losses;

    @Column(name = "losses_reason", length = 500)
    private String lossesReason;

    @Column(columnDefinition = "TEXT")
    private String observations;
}
