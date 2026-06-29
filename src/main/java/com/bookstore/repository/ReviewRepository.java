package com.bookstore.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bookstore.entity.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // ==========================================
    // CÁC HÀM XỬ LÝ PHÍA CLIENT (FRONTEND)
    // ==========================================
    Page<Review> findByProductIdAndIsApprovedTrue(Long productId, Pageable pageable);

    boolean existsByUserIdAndProductIdAndOrderId(Long userId, Long productId, Long orderId);
    
    // Lấy tất cả review của 1 sản phẩm, mới nhất trước
    List<Review> findByProductIdOrderByCreatedAtDesc(Long productId);
 
    // Phân trang
    Page<Review> findByProductId(Long productId, Pageable pageable);
 
    // Kiểm tra user đã review chưa
    boolean existsByProductIdAndUserId(Long productId, Long userId);
    
    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Tính rating trung bình
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId AND r.isApproved = true")
    Double getAverageRatingByProductId(@Param("productId") Long productId);

    // Đếm review chờ duyệt
    long countByIsApprovedFalse();
    
    long countByProductId(Long productId);

    // ==========================================
    // BỔ SUNG: CÁC HÀM XỬ LÝ PHÍA ADMIN QUẢN TRỊ
    // ==========================================
    @Query("SELECT r FROM Review r WHERE " +
           "(:keyword IS NULL OR LOWER(r.product.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(r.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(r.comment) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:rating IS NULL OR r.rating = :rating) AND " +
           "(:status IS NULL OR r.isApproved = :status)")
    Page<Review> searchAndFilterReviews(
            @Param("keyword") String keyword, 
            @Param("rating") Integer rating, 
            @Param("status") Boolean status, 
            Pageable pageable
    );
}