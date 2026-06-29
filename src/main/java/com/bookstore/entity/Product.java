package com.bookstore.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE products SET deleted_at = NOW() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id")
	private Category category;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "brand_id")
	private Brand brand;

	@Column(nullable = false, length = 255)
	private String name;

	@Column(nullable = false, unique = true, length = 300)
	private String slug;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(nullable = false)
	private Long price;

	@Column(name = "original_price")
	private Long originalPrice;

	@Column(length = 500)
	private String thumbnail;

	@Column(name = "published_at")
	private LocalDate publishedAt; // Ngày xuất bản

	@Column(length = 20)
	@Builder.Default
	private String language = "vi"; // Ngôn ngữ: vi / en / ...

	@Column(name = "page_count")
	private Integer pageCount; // Số trang

	@Column(length = 20)
	private String isbn; // Mã ISBN

	@Column(length = 100)
	private String publisher; // Nhà xuất bản

	@Column(name = "cover_type", length = 50)
	private String coverType; // Bìa mềm / Bìa cứng

	@Column(length = 200)
	private String dimensions; // Kích thước: 14x20cm

	@Column(name = "weight_gram")
	private Integer weightGram; // Trọng lượng (gram)

	@Column(length = 200)
	private String translator; // Dịch giả

	@Column(length = 100)
	private String edition;
    
	@Builder.Default
	@Column(name = "is_featured", nullable = false)
	private Boolean isFeatured = false;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Status status = Status.ACTIVE;

	@Builder.Default
	@Column(name = "sold_count", nullable = false)
	private Integer soldCount = 0;

	@Builder.Default
	@Column(name = "average_rating", precision = 3, scale = 2)
	private BigDecimal averageRating = BigDecimal.ZERO;

	@Builder.Default
	@Column(name = "review_count", nullable = false)
	private Integer reviewCount = 0;

	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;
	
	@ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "product_authors",
        joinColumns = @JoinColumn(name = "product_id"),
        inverseJoinColumns = @JoinColumn(name = "author_id")
    )
    @Builder.Default
    private List<Author> authors = new ArrayList<>(); // ĐÃ SỬA: Set<Author> thành List<Author>

	@Builder.Default
	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ProductVariant> variants = new ArrayList<>();

	@Builder.Default
	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("displayOrder ASC")
	private List<ProductImage> images = new ArrayList<>();

	@Builder.Default
	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
	private List<Review> reviews = new ArrayList<>();

	@Builder.Default
	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
	private List<Inventory> inventories = new ArrayList<>();

	@Enumerated(EnumType.STRING)
	@Column(name = "product_type", length = 30)
	@Builder.Default
	private ProductType productType = ProductType.BOOK;

	@Column(name = "meta_data", columnDefinition = "TEXT")
	private String metaData;

	@PrePersist
	public void prePersist() {
		this.createdAt = LocalDateTime.now();
		this.updatedAt = LocalDateTime.now();
	}

	@PreUpdate
	public void preUpdate() {
		this.updatedAt = LocalDateTime.now();
	}

	public int getDiscountPercent() {
		if (originalPrice == null || originalPrice <= price)
			return 0;
		return (int) Math.round((originalPrice - price) * 100.0 / originalPrice);
	}

	public boolean isOnSale() {
		return originalPrice != null && originalPrice > price;
	}

	public enum Status {
		ACTIVE, INACTIVE
	}

	public enum ProductType {
		BOOK, STATIONERY, ACCESSORY, TOY, GIFT 
	}
}