package com.bookstore.repository;

import com.bookstore.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    @Query("SELECT p FROM PurchaseOrder p WHERE " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:warehouseId IS NULL OR p.warehouse.id = :warehouseId) AND " +
           "(:keyword IS NULL OR CAST(p.id AS string) LIKE CONCAT('%', :keyword, '%') " +
           "OR LOWER(p.supplier.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<PurchaseOrder> searchAndFilter(@Param("keyword") String keyword,
                                        @Param("status") PurchaseOrder.Status status, 
                                        @Param("warehouseId") Long warehouseId, 
                                        Pageable pageable);
}