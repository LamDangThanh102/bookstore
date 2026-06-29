package com.bookstore.service;

import com.bookstore.dto.cart.CartDTO;
import com.bookstore.dto.cart.CartItemDTO;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.Product;
import com.bookstore.entity.User;
import com.bookstore.repository.CartItemRepository;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final HttpSession session;

    /**
     * Lấy thông tin giỏ hàng hiện tại của người dùng.
     * Nếu người dùng chưa đăng nhập (user == null), lấy giỏ hàng từ Session.
     * Nếu đã đăng nhập, truy xuất các mục trong giỏ hàng từ Database và tính toán tổng tiền/số lượng.
     *
     * @param user Đối tượng người dùng hiện tại (có thể null nếu là khách vãng lai)
     * @return CartDTO chứa danh sách sản phẩm, tổng tiền và tổng số lượng
     */
    public CartDTO getCart(User user) {
        if (user == null) {
            return getGuestCart();
        }

        List<CartItem> items = cartItemRepository.findByUser(user);
        List<CartItemDTO> itemDTOs = items.stream().map(this::toItemDTO).collect(Collectors.toList());

        long totalAmount = itemDTOs.stream().mapToLong(CartItemDTO::getSubtotal).sum();
        int totalQuantity = itemDTOs.stream().mapToInt(CartItemDTO::getQuantity).sum();

        return CartDTO.builder()
                .items(itemDTOs)
                .totalAmount(totalAmount)
                .totalQuantity(totalQuantity)
                .build();
    }

    /**
     * Trích xuất giỏ hàng của khách vãng lai từ HttpSession.
     * Nếu Session chưa có giỏ hàng, khởi tạo một giỏ hàng mới rỗng và lưu vào Session.
     * Tự động tính toán lại tổng tiền và số lượng mỗi khi được gọi.
     *
     * @return CartDTO của khách vãng lai
     */
    private CartDTO getGuestCart() {
        CartDTO guestCart = (CartDTO) session.getAttribute("GUEST_CART");
        if (guestCart == null) {
            guestCart = CartDTO.builder().items(new ArrayList<>()).totalAmount(0L).totalQuantity(0).build();
            session.setAttribute("GUEST_CART", guestCart);
        } else {
            long totalAmount = guestCart.getItems().stream().mapToLong(CartItemDTO::getSubtotal).sum();
            int totalQuantity = guestCart.getItems().stream().mapToInt(CartItemDTO::getQuantity).sum();
            guestCart.setTotalAmount(totalAmount);
            guestCart.setTotalQuantity(totalQuantity);
        }
        return guestCart;
    }

    /**
     * Thêm một sản phẩm vào giỏ hàng.
     * Phân luồng xử lý: 
     * - Khách vãng lai: Lưu hoặc cộng dồn số lượng vào đối tượng trong Session.
     * - Thành viên: Tìm kiếm CartItem trong DB. Nếu đã có thì cộng số lượng, nếu chưa thì tạo mới (đảm bảo gán Cart để tránh lỗi nullable).
     *
     * @param user      Đối tượng người dùng (có thể null)
     * @param productId ID của sản phẩm cần thêm
     * @param quantity  Số lượng thêm vào
     * @throws RuntimeException nếu không tìm thấy ID sản phẩm trong Database
     */
    @Transactional
    public void addItem(User user, Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại!"));

        if (user == null) {
            CartDTO guestCart = getGuestCart();
            Optional<CartItemDTO> existing = guestCart.getItems().stream()
                    .filter(i -> i.getProductId().equals(productId)).findFirst();
            
            if (existing.isPresent()) {
                CartItemDTO item = existing.get();
                item.setQuantity(item.getQuantity() + quantity);
                item.setSubtotal(item.getQuantity() * item.getPrice());
            } else {
                long tempId = System.currentTimeMillis();
                CartItemDTO newItem = CartItemDTO.builder()
                        .id(tempId)
                        .productId(product.getId())
                        .productName(product.getName())
                        .productSlug(product.getSlug())
                        .thumbnail(product.getThumbnail())
                        .price(product.getPrice())
                        .quantity(quantity)
                        .subtotal(product.getPrice() * quantity)
                        .build();
                guestCart.getItems().add(newItem);
            }
            session.setAttribute("GUEST_CART", guestCart);
            return;
        }

        Optional<CartItem> existingItem = cartItemRepository.findByUserAndProductAndVariant(user, product, null);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            Cart cart = cartRepository.findByUser(user).orElseGet(() -> {
                Cart newCart = Cart.builder().user(user).build();
                return cartRepository.save(newCart);
            });

            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .user(user)
                    .product(product)
                    .quantity(quantity)
                    .price(product.getPrice())
                    .build();
            cartItemRepository.save(newItem);
        }
    }

    /**
     * Cập nhật số lượng của một sản phẩm cụ thể trong giỏ hàng.
     * Tự động xóa sản phẩm nếu số lượng cập nhật <= 0.
     *
     * @param user        Đối tượng người dùng (có thể null)
     * @param cartItemId  ID của mục giỏ hàng (CartItem ID hoặc ID ảo trong Session)
     * @param newQuantity Số lượng mới
     * @throws RuntimeException nếu người dùng cố cập nhật CartItem không thuộc sở hữu
     */
    @Transactional
    public void updateItemQty(User user, Long cartItemId, Integer newQuantity) {
        if (user == null) {
            CartDTO guestCart = getGuestCart();
            if (newQuantity <= 0) {
                guestCart.getItems().removeIf(i -> i.getId().equals(cartItemId));
            } else {
                guestCart.getItems().stream().filter(i -> i.getId().equals(cartItemId)).findFirst().ifPresent(item -> {
                    item.setQuantity(newQuantity);
                    item.setSubtotal(item.getPrice() * newQuantity);
                });
            }
            session.setAttribute("GUEST_CART", guestCart);
            return;
        }

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm trong giỏ"));
        
        if (!item.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Không có quyền thao tác!");
        }

        if (newQuantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
        }
    }

    /**
     * Xóa một sản phẩm cụ thể khỏi giỏ hàng.
     *
     * @param user       Đối tượng người dùng (có thể null)
     * @param cartItemId ID của mục giỏ hàng cần xóa
     */
    @Transactional
    public void removeItem(User user, Long cartItemId) {
        if (user == null) {
            CartDTO guestCart = getGuestCart();
            guestCart.getItems().removeIf(i -> i.getId().equals(cartItemId));
            session.setAttribute("GUEST_CART", guestCart);
            return;
        }
        
        CartItem item = cartItemRepository.findById(cartItemId).orElse(null);
        if (item != null && item.getUser().getId().equals(user.getId())) {
            cartItemRepository.delete(item);
        }
    }

    /**
     * Dọn dẹp toàn bộ sản phẩm có trong giỏ hàng.
     * Thường dùng khi người dùng nhấn nút "Xóa tất cả" hoặc sau khi đặt hàng thành công.
     *
     * @param user Đối tượng người dùng (có thể null)
     */
    @Transactional
    public void clearCart(User user) {
        if (user == null) {
            session.removeAttribute("GUEST_CART");
            return;
        }
        cartItemRepository.deleteByUser(user);
    }

    /**
     * Đồng bộ giỏ hàng từ Session sang Database.
     * Hàm này nên được gọi (lắng nghe sự kiện) ngay sau khi khách hàng đăng nhập thành công.
     * Giúp người dùng không bị mất sản phẩm đã chọn khi còn là khách vãng lai.
     *
     * @param user Người dùng vừa đăng nhập thành công
     */
    @Transactional
    public void mergeGuestCartToUser(User user) {
        CartDTO guestCart = (CartDTO) session.getAttribute("GUEST_CART");
        if (guestCart != null && !guestCart.getItems().isEmpty()) {
            for (CartItemDTO itemDTO : guestCart.getItems()) {
                addItem(user, itemDTO.getProductId(), itemDTO.getQuantity());
            }
            session.removeAttribute("GUEST_CART");
        }
    }

    /**
     * Chuyển đổi Entity CartItem sang DTO để hiển thị trên View.
     * Trích xuất các thông tin cần thiết từ Product và ProductVariant.
     *
     * @param item Entity CartItem
     * @return CartItemDTO chứa dữ liệu phẳng
     */
    private CartItemDTO toItemDTO(CartItem item) {
        return CartItemDTO.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .productSlug(item.getProduct().getSlug())
                .thumbnail(item.getProduct().getThumbnail())
                .variantId(item.getVariant() != null ? item.getVariant().getId() : null)
                .variantName(item.getVariant() != null ? item.getVariant().getName() : null)
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }
}