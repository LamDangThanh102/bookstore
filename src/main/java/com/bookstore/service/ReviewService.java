package com.bookstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookstore.dto.review.ReviewDTO;
import com.bookstore.entity.Product;
import com.bookstore.entity.Review;
import com.bookstore.entity.User;
import com.bookstore.repository.ProductRepository;
import com.bookstore.repository.ReviewRepository;
import com.bookstore.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // ==========================================
    // 1. CÁC HÀM CHO GIAO DIỆN ADMIN (QUẢN TRỊ VIÊN)
    // ==========================================
    
    // Lọc danh sách đánh giá có phân trang
    public Page<ReviewDTO> getFilteredReviews(String keyword, Integer rating, Boolean status, Pageable pageable) {
        if (keyword != null && keyword.trim().isEmpty()) {
            keyword = null;
        }
        return reviewRepository.searchAndFilterReviews(keyword, rating, status, pageable)
                .map(this::toDTO);
    }

    // Nút Duyệt / Ẩn trên giao diện Admin
    @Transactional
    public boolean toggleApproval(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá!"));
        
        review.setIsApproved(!review.getIsApproved());
        reviewRepository.save(review);
        
        // TÍNH NĂNG HAY: Cập nhật lại số sao của Sản Phẩm khi Admin duyệt/ẩn đánh giá
        updateProductRating(review.getProduct());
        
        return review.getIsApproved();
    }

    // Xóa đánh giá vi phạm
    @Transactional
    public void delete(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá!"));
        
        Product product = review.getProduct();
        reviewRepository.delete(review);
        
        // Cập nhật lại số sao sau khi xóa
        updateProductRating(product);
    }

    // ==========================================
    // 2. CÁC HÀM CHO GIAO DIỆN CLIENT (KHÁCH HÀNG)
    // ==========================================

    // Lấy danh sách review theo productId
    public List<ReviewDTO> getReviewsByProduct(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<ReviewDTO> findByUserId(Long userId) {
        return reviewRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    // Khách hàng thêm review mới
    @Transactional
    public ReviewDTO addReview(Long productId, String userEmail, ReviewDTO dto) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        Review review = new Review();
        review.setProduct(product);
        review.setUser(user);
        review.setRating(dto.getRating());
        review.setComment(dto.getComment()); // Đã sửa getContent -> getComment

        reviewRepository.save(review);

        // Cập nhật lại averageRating và reviewCount trên Product
        updateProductRating(product);

        return toDTO(review);
    }

    // ==========================================
    // 3. HÀM DÙNG CHUNG
    // ==========================================

    // Cập nhật rating trung bình của sản phẩm
    private void updateProductRating(Product product) {
        Double avg = reviewRepository.getAverageRatingByProductId(product.getId());
        long count = reviewRepository.countByProductId(product.getId());

        if (avg != null) {
            product.setAverageRating(BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP));
        } else {
            product.setAverageRating(BigDecimal.ZERO); // Nếu bị xóa hết thì về 0
        }
        product.setReviewCount((int) count);
        productRepository.save(product);
    }

    // Mapper Entity -> DTO
    private ReviewDTO toDTO(Review review) {
        return ReviewDTO.builder()
                .id(review.getId())
                .productId(review.getProduct() != null ? review.getProduct().getId() : null)
                .productName(review.getProduct() != null ? review.getProduct().getName() : null)
                .productImage(review.getProduct() != null ? review.getProduct().getThumbnail() : null)
                .userId(review.getUser() != null ? review.getUser().getId() : null)
                .userName(review.getUser() != null && review.getUser().getName() != null 
                        ? review.getUser().getName() 
                        : review.getUser().getEmail())
                .orderId(review.getOrder() != null ? review.getOrder().getId() : null)
                .rating(review.getRating())
                .comment(review.getComment())
                .isApproved(review.getIsApproved())
                .createdAt(review.getCreatedAt())
                .build();
    }
}