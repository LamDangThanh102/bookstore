package com.bookstore.service;

import com.bookstore.dto.wishlist.WishlistDTO;
import com.bookstore.entity.Product;
import com.bookstore.entity.User;
import com.bookstore.entity.Wishlist;
import com.bookstore.repository.ProductRepository;
import com.bookstore.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;

    /**
     * Lấy toàn bộ danh sách yêu thích của một người dùng
     */
    public List<WishlistDTO> getUserWishlist(User user) {
        return wishlistRepository.findByUserOrderByAddedAtDesc(user)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Xử lý thêm hoặc bỏ yêu thích (Toggle).
     * Nếu đã có trong wishlist -> Xóa (Bỏ yêu thích).
     * Nếu chưa có -> Thêm mới.
     * * @return Thông báo trạng thái để hiển thị popup
     */
    @Transactional
    public String toggleWishlist(User user, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại!"));

        Optional<Wishlist> existing = wishlistRepository.findByUserAndProduct(user, product);
        
        if (existing.isPresent()) {
            wishlistRepository.delete(existing.get());
            return "Đã gỡ sản phẩm khỏi danh sách yêu thích";
        } else {
            Wishlist newWishlist = Wishlist.builder()
                    .user(user)
                    .product(product)
                    .build();
            wishlistRepository.save(newWishlist);
            return "Đã thêm vào danh sách yêu thích";
        }
    }

    /**
     * Xóa trực tiếp một sản phẩm khỏi danh sách yêu thích (Dùng cho nút Xóa ở trang Wishlist)
     */
    @Transactional
    public void removeProductFromWishlist(User user, Long productId) {
        wishlistRepository.deleteByUserAndProductId(user, productId);
    }

    /**
     * Helper chuyển đổi Entity sang DTO
     */
    private WishlistDTO toDTO(Wishlist w) {
        return WishlistDTO.builder()
                .id(w.getId())
                .productId(w.getProduct().getId())
                .productName(w.getProduct().getName())
                .productSlug(w.getProduct().getSlug())
                .thumbnail(w.getProduct().getThumbnail())
                .price(w.getProduct().getPrice())
                .categoryName(w.getProduct().getCategory() != null ? w.getProduct().getCategory().getName() : "Khác")
                .averageRating(w.getProduct().getAverageRating())
                .addedAt(w.getAddedAt())
                .build();
    }
}