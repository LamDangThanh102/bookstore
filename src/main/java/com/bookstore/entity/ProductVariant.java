package com.bookstore.entity;
 
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
 
@Entity
@Table(name = "product_variants")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductVariant {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
 
    @Column(nullable = false, length = 100)
    private String name;
 
    @Column(unique = true, length = 100)
    private String sku;
 
    @Column(nullable = false)
    private Long price;
 
    @Column(name = "original_price")
    private Long originalPrice;
 
    @Column(nullable = false)
    @Builder.Default
    private Integer stock = 0;
 
    @Column(columnDefinition = "JSON")
    private String attributes;
 
    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;
 
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;
 
    @OneToMany(mappedBy = "variant", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Inventory> inventories = new ArrayList<>();
 
    public boolean isInStock() { return stock != null && stock > 0; }
}