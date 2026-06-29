package com.bookstore.repository;

import com.bookstore.entity.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

	@Query("SELECT i FROM Inventory i " +
	           "LEFT JOIN i.variant v " +
	           "WHERE (:keyword IS NULL OR LOWER(i.product.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
	           "OR LOWER(i.product.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
	           "OR (LOWER(v.sku) LIKE LOWER(CONCAT('%', :keyword, '%')))) " +
	           "AND (:warehouseId IS NULL OR i.warehouse.id = :warehouseId)")
	    Page<Inventory> searchAndFilter(
	            @Param("keyword") String keyword, 
	            @Param("warehouseId") Long warehouseId, 
	            Pageable pageable
	    );

	    @Query("SELECT i FROM Inventory i WHERE i.warehouse.id = :warehouseId AND i.product.id = :productId AND (i.variant.id = :variantId OR (:variantId IS NULL AND i.variant IS NULL))")
	    Optional<Inventory> findExactInventory(
	            @Param("warehouseId") Long warehouseId, 
	            @Param("productId") Long productId, 
	            @Param("variantId") Long variantId
	    );
    // Dùng cho tương lai khi làm Nhập hàng (Purchase Order)
    Optional<Inventory> findByWarehouseIdAndProductIdAndVariantId(Long warehouseId, Long productId, Long variantId);
}