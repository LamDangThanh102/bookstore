package com.bookstore.entity;
 
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
 
@Entity
@Table(name = "flash_sale_items",
    uniqueConstraints = @UniqueConstraint(columnNames = {"flash_sale_id","product_id"})
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FlashSaleItem {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flash_sale_id", nullable = false)
    private FlashSale flashSale;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
 
    @Column(name = "sale_price", nullable = false)
    private Long salePrice;
 
    @Column(name = "discount_percent", nullable = false)
    @Builder.Default
    private Integer discountPercent = 0;
 
    @Column(name = "quantity_limit")
    private Integer quantityLimit;   // null = không giới hạn
 
    @Column(name = "quantity_sold", nullable = false)
    @Builder.Default
    private Integer quantitySold = 0;
 
    public int getSoldPercent() {
        if (quantityLimit == null || quantityLimit == 0) return 0;
        return (int) Math.min(100, Math.round(quantitySold * 100.0 / quantityLimit));
    }
}
 