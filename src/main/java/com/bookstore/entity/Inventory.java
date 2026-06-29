package com.bookstore.entity;
 
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
 
@Entity
@Table(name = "inventory",
    uniqueConstraints = @UniqueConstraint(columnNames = {"warehouse_id","product_id","variant_id"})
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Inventory {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    private ProductVariant variant;
 
    @Column(name = "quantity_available", nullable = false)
    @Builder.Default
    private Integer quantityAvailable = 0;
 
    @Column(name = "quantity_reserved", nullable = false)
    @Builder.Default
    private Integer quantityReserved = 0;
 
    @Column(name = "reorder_point")
    @Builder.Default
    private Integer reorderPoint = 0;
 
    @Column(name = "alert_threshold")
    @Builder.Default
    private Integer alertThreshold = 0;
 
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
 
    @PreUpdate public void preUpdate() { updatedAt = LocalDateTime.now(); }
 
    public int getAvailable() {
        return quantityAvailable - quantityReserved;
    }
}