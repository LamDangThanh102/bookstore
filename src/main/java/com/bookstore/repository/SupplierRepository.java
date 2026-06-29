package com.bookstore.repository;

import com.bookstore.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    
    @Query("SELECT s FROM Supplier s WHERE " +
           "(:keyword IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR s.phone LIKE CONCAT('%', :keyword, '%')) AND " +
           "(:status IS NULL OR s.isActive = :status)")
    Page<Supplier> searchAndFilter(@Param("keyword") String keyword, 
                                   @Param("status") Boolean status, 
                                   Pageable pageable);
}