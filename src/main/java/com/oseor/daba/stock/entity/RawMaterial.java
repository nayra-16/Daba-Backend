package com.oseor.daba.stock.entity;

import com.oseor.daba.audit.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "raw_materials")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RawMaterial extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @Column(name = "reference", length = 100, unique = true)
    private String reference;

    @Column(name = "supplier", length = 200)
    private String supplier;

    @Column(name = "quantity_available", nullable = false)
    private Double quantityAvailable;

    @Column(name = "quantity_minimum", nullable = false)
    private Double quantityMinimum;

    @Column(name = "unit", nullable = false, length = 50)
    private String unit;

    @Column(name = "unit_price")
    private Double unitPrice;

    @Column(name = "date_reception")
    private LocalDate dateReception;

    @Column(name = "date_peremption")
    private LocalDate datePeremption;

    @Column(name = "location", length = 200)
    private String location;

    @Column(columnDefinition = "TEXT")
    private String observations;
}
