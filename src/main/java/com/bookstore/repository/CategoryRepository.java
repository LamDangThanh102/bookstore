package com.bookstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bookstore.entity.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long>{
	// Tìm theo slug
    Optional<Category> findBySlug(String slug);

    // Kiểm tra slug tồn tại
    boolean existsBySlug(String slug);

    // Kiểm tra slug tồn tại nhưng khác id (dùng khi update)
    boolean existsBySlugAndIdNot(String slug, Long id);

    // Lấy danh mục gốc (không có cha) đang active
    List<Category> findByParentIsNullAndIsActiveTrueOrderByDisplayOrderAsc();

    // Lấy danh mục con theo cha
    List<Category> findByParentIdAndIsActiveTrueOrderByDisplayOrderAsc(Long parentId);

    // Lấy tất cả đang active
    List<Category> findByIsActiveTrueOrderByDisplayOrderAsc();
    
    List<Category> findByNameContainingIgnoreCaseOrSlugContainingIgnoreCase(String name, String slug);
    
    @Query("SELECT c FROM Category c WHERE " +
    	       "(:keyword IS NULL OR :keyword = '' OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.slug) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
    	       "AND (:status IS NULL OR c.isActive = :status) " +
    	       "ORDER BY c.displayOrder ASC")
    	List<Category> searchAndFilter(@Param("keyword") String keyword, @Param("status") Boolean status);
	
}
