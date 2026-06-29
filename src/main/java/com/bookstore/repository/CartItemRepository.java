package com.bookstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bookstore.entity.CartItem;
import com.bookstore.entity.Product;
import com.bookstore.entity.ProductVariant;
import com.bookstore.entity.User;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartIdAndProductIdAndVariantId(
            Long cartId, Long productId, Long variantId
    );

    void deleteByCartId(Long cartId);
    
    List<CartItem> findByUser(User user);

    // Tìm xem sản phẩm (và biến thể) đã có trong giỏ của User đó chưa
    Optional<CartItem> findByUserAndProductAndVariant(User user, Product product, ProductVariant variant);

    // Xóa sản phẩm khỏi giỏ hàng
    void deleteByUserAndProductId(User user, Long productId);
    
    // Xóa sạch giỏ hàng khi đặt hàng thành công
    void deleteByUser(User user);	
}