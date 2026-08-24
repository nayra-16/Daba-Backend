package com.oseor.daba.stock.entity;

import com.oseor.daba.audit.Auditable;
import com.oseor.daba.model.entity.Product;
import com.oseor.daba.production.entity.FinishedProduct;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "stocks")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Stock extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "finished_product_id")
    private FinishedProduct finishedProduct;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "lot_number", nullable = false, length = 100)
    private String lotNumber;

    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @Column(name = "quantity_available", nullable = false)
    private Integer quantityAvailable;

    @Column(name = "quantity_reserved")
    private Integer quantityReserved;

    @Column(name = "quantity_minimum", nullable = false)
    private Integer quantityMinimum;

    @Column(name = "weight_kg")
    private Double weightKg;

    @Column(name = "unit", nullable = false, length = 50)
    private String unit;

    @Column(name = "unit_price")
    private Double unitPrice;

    @Column(name = "date_entree")
    private LocalDate dateEntree;

    @Column(name = "date_peremption")
    private LocalDate datePeremption;

    @Column(name = "location", length = 200)
    private String location;

    @Column(columnDefinition = "TEXT")
    private String observations;
}
