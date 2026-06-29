package com.bookstore.repository;

import com.bookstore.entity.Product;
import com.bookstore.entity.User;
import com.bookstore.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    
    // Lấy danh sách yêu thích của user, sắp xếp mới nhất lên đầu
    List<Wishlist> findByUserOrderByAddedAtDesc(User user);
    
    // Tìm kiếm xem user đã thêm product này vào wishlist chưa
    Optional<Wishlist> findByUserAndProduct(User user, Product product);
    
    // Xóa một sản phẩm khỏi danh sách yêu thích
    void deleteByUserAndProductId(User user, Long productId);
    
    // Kiểm tra tồn tại
    boolean existsByUserAndProduct(User user, Product product);
}