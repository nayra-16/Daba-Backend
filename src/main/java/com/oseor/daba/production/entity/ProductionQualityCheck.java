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
@Table(name = "production_quality_checks")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ProductionQualityCheck extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_lot_id", nullable = false)
    private ProductionLot productionLot;

    @Enumerated(EnumType.STRING)
    @Column(name = "visual_control", nullable = false, length = 20)
    private ControlStatus visualControl;

    @Enumerated(EnumType.STRING)
    @Column(name = "weight_control", nullable = false, length = 20)
    private ControlStatus weightControl;

    @Enumerated(EnumType.STRING)
    @Column(name = "temperature_control", nullable = false, length = 20)
    private ControlStatus temperatureControl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ControlStatus conformity;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "control_date", nullable = false)
    private LocalDate controlDate;

    private String responsible;
}
