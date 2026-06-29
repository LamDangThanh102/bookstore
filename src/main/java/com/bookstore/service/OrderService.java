package com.bookstore.service;

import com.bookstore.dto.cart.CartDTO;
import com.bookstore.dto.cart.CartItemDTO;
import com.bookstore.dto.order.CheckoutRequest;
import com.bookstore.dto.order.OrderDTO;
import com.bookstore.dto.order.OrderItemDTO;
import com.bookstore.entity.*;
import com.bookstore.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final AddressRepository addressRepository;

    // ======================================================
    // CÁC HÀM XỬ LÝ CHO PHÍA CLIENT (ĐẶT HÀNG)
    // ======================================================
    
    @Transactional
    public Order placeOrder(User user, CartDTO cart, CheckoutRequest request, Map<String, String> settings) {
        
        // 1. Tính toán Phí vận chuyển
        long shippingFee = 0L;
        long freeShipThreshold = settings.containsKey("shipping_free_from") ? Long.parseLong(settings.get("shipping_free_from")) : 300000L;
        long defaultFee = settings.containsKey("shipping_fee_default") ? Long.parseLong(settings.get("shipping_fee_default")) : 30000L;
        
        if (cart.getTotalAmount() < freeShipThreshold) {
            shippingFee = defaultFee;
        }

        // 2. TÍNH TOÁN GIẢM GIÁ & TĂNG LƯỢT SỬ DỤNG MÃ
        long discountAmount = 0L;
        if (request.getCouponCode() != null && !request.getCouponCode().trim().isEmpty()) {
            Coupon appliedCoupon = couponRepository.findByCode(request.getCouponCode().trim().toUpperCase()).orElse(null);
            
            if (appliedCoupon != null && appliedCoupon.getIsActive()) {
                
                // A. Tính toán số tiền được giảm
                if ("FIXED".equals(appliedCoupon.getDiscountType().name())) {
                    discountAmount = appliedCoupon.getDiscountValue().longValue();
                } else if ("PERCENT".equals(appliedCoupon.getDiscountType().name())) {
                    discountAmount = (long) (cart.getTotalAmount() * (appliedCoupon.getDiscountValue().doubleValue() / 100.0));
                    // Giới hạn số tiền giảm tối đa nếu có
                    if(appliedCoupon.getMaxDiscountAmount() != null && discountAmount > appliedCoupon.getMaxDiscountAmount()) {
                        discountAmount = appliedCoupon.getMaxDiscountAmount();
                    }
                }

                // B. Tự động tăng lượt sử dụng mã lên 1
                int currentUsage = appliedCoupon.getUsageCount() != null ? appliedCoupon.getUsageCount() : 0;
                appliedCoupon.setUsageCount(currentUsage + 1);
                couponRepository.save(appliedCoupon);
            }
        }

        // 3. Tính tổng tiền cuối cùng
        long totalAmount = cart.getTotalAmount() + shippingFee - discountAmount;
        if (totalAmount < 0) totalAmount = 0L;

        // 4. Lưu thông tin Đơn hàng (Order)
        Order order = new Order();
        order.setUser(user);
        order.setRecipientName(request.getRecipientName());
        order.setRecipientPhone(request.getRecipientPhone());
        order.setProvinceCode(request.getProvinceCode());
        order.setProvinceName(request.getProvinceName());
        order.setDistrictCode(request.getDistrictCode());
        order.setDistrictName(request.getDistrictName());
        order.setWardCode(request.getWardCode());
        order.setWardName(request.getWardName());
        order.setStreetAddress(request.getStreetAddress());
        order.setNote(request.getNote());
        
        order.setSubtotal(cart.getTotalAmount());
        order.setShippingFee(shippingFee);
        order.setDiscountAmount(discountAmount); 
        order.setTotalAmount(totalAmount);
        
        order.setOrderStatus(Order.OrderStatus.PENDING);
        order.setPaymentMethod(Order.PaymentMethod.valueOf(request.getPaymentMethod()));
        order.setPaymentStatus(Order.PaymentStatus.PENDING);
        
        Order savedOrder = orderRepository.save(order);

        // 5. Lưu Chi tiết Đơn hàng (Order Items)
        for (CartItemDTO itemDTO : cart.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getThumbnail());
            orderItem.setPrice(itemDTO.getPrice());
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setSubtotal(itemDTO.getSubtotal());
            
            if (itemDTO.getVariantName() != null) {
                orderItem.setVariantName(itemDTO.getVariantName());
            }

            orderItemRepository.save(orderItem);
        }

        // 6. Lưu thông tin Thanh toán (Payment)
        Payment payment = Payment.builder()
                .order(savedOrder)
                .amount(totalAmount)
                .method(request.getPaymentMethod())
                .status(Payment.Status.PENDING)
                .build();
        paymentRepository.save(payment);

        // 7. LƯU HOẶC CẬP NHẬT ĐỊA CHỈ ĐỂ AUTO-FILL LẦN MUA SAU
        if (user != null) {
            Address address = addressRepository.findByUserAndIsDefaultTrue(user).orElse(new Address());
            address.setUser(user);
            address.setRecipientName(request.getRecipientName());
            address.setRecipientPhone(request.getRecipientPhone());
            address.setProvinceCode(request.getProvinceCode());
            address.setProvinceName(request.getProvinceName());
            address.setDistrictCode(request.getDistrictCode());
            address.setDistrictName(request.getDistrictName());
            address.setWardCode(request.getWardCode());
            address.setWardName(request.getWardName());
            address.setStreetAddress(request.getStreetAddress());
            address.setIsDefault(true);
            addressRepository.save(address);
        }

        return savedOrder;
    }

    // ======================================================
    // CÁC HÀM QUẢN LÝ CHO PHÍA ADMIN
    // ======================================================

    public Page<OrderDTO> getFilteredOrders(String keyword, Order.OrderStatus status, Order.PaymentMethod payment, Pageable pageable) {
        if (keyword != null && keyword.trim().isEmpty()) {
            keyword = null;
        }
        return orderRepository.searchAndFilterOrders(keyword, status, payment, pageable)
                .map(this::toDTO);
    }

    public List<OrderDTO> getAllFilteredOrders(String keyword, Order.OrderStatus status, Order.PaymentMethod payment) {
        if (keyword != null && keyword.trim().isEmpty()) {
            keyword = null;
        }
        return orderRepository.searchAndFilterOrders(keyword, status, payment, Pageable.unpaged())
                .getContent()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public OrderDTO getOrderDetail(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng mã #" + id));
        return toDTO(order);
    }

    public List<OrderDTO> findOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId, Pageable.unpaged())
                .getContent()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * CẬP NHẬT TRẠNG THÁI ĐƠN HÀNG VÀ TỰ ĐỘNG TRỪ/CỘNG TỒN KHO
     */
    @Transactional
    public void updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng mã #" + id));
        
        Order.OrderStatus oldStatus = order.getOrderStatus();
        order.setOrderStatus(status);
        
        // Đánh dấu đã thanh toán nếu giao COD thành công
        if (status == Order.OrderStatus.DELIVERED && order.getPaymentMethod() == Order.PaymentMethod.COD) {
            order.setPaymentStatus(Order.PaymentStatus.PAID);
        }

        // ====================================================
        // LOGIC 1: TỰ ĐỘNG TRỪ TỒN KHO KHI XÁC NHẬN ĐƠN HÀNG
        // ====================================================
        if (status == Order.OrderStatus.CONFIRMED && oldStatus == Order.OrderStatus.PENDING) {
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    Product product = item.getProduct();
                    if (product != null) {
                        
                        // 1. Tăng số lượng đã bán (SoldCount)
                        int currentSold = product.getSoldCount() != null ? product.getSoldCount() : 0;
                        product.setSoldCount(currentSold + item.getQuantity());

                        // 2. Trừ tồn kho Biến thể (nếu khách mua phân loại cụ thể: màu sắc, bìa...)
                        if (item.getVariantName() != null && product.getVariants() != null) {
                            for (var variant : product.getVariants()) {
                                if (item.getVariantName().equals(variant.getName())) {
                                    int currentVariantStock = variant.getStock() != null ? variant.getStock() : 0;
                                    variant.setStock(Math.max(0, currentVariantStock - item.getQuantity()));
                                    break;
                                }
                            }
                        }

                        // 3. Trừ tồn kho chung trong danh sách Inventories
                        if (product.getInventories() != null && !product.getInventories().isEmpty()) {
                            int remainingToDeduct = item.getQuantity();
                            for (var inv : product.getInventories()) {
                                if (remainingToDeduct <= 0) break;
                                
                                int currentInvStock = inv.getQuantityAvailable() != null ? inv.getQuantityAvailable() : 0;
                                if (currentInvStock > 0) {
                                    int deduct = Math.min(currentInvStock, remainingToDeduct);
                                    inv.setQuantityAvailable(currentInvStock - deduct);
                                    remainingToDeduct -= deduct;
                                }
                            }
                        }
                        productRepository.save(product);
                    }
                }
            }
        }

        // ====================================================
        // LOGIC 2: HOÀN LẠI TỒN KHO NẾU ĐƠN BỊ HỦY SAU KHI DUYỆT
        // ====================================================
        if (status == Order.OrderStatus.CANCELLED && 
           (oldStatus == Order.OrderStatus.CONFIRMED || oldStatus == Order.OrderStatus.SHIPPING || oldStatus == Order.OrderStatus.DELIVERED)) {
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    Product product = item.getProduct();
                    if (product != null) {
                        
                        // 1. Giảm lại số lượng đã bán
                        int currentSold = product.getSoldCount() != null ? product.getSoldCount() : 0;
                        product.setSoldCount(Math.max(0, currentSold - item.getQuantity()));

                        // 2. Cộng hoàn lại tồn kho Biến thể
                        if (item.getVariantName() != null && product.getVariants() != null) {
                            for (var variant : product.getVariants()) {
                                if (item.getVariantName().equals(variant.getName())) {
                                    int currentVariantStock = variant.getStock() != null ? variant.getStock() : 0;
                                    variant.setStock(currentVariantStock + item.getQuantity());
                                    break;
                                }
                            }
                        }

                        // 3. Cộng hoàn lại tồn kho chung vào kho đầu tiên tìm thấy
                        if (product.getInventories() != null && !product.getInventories().isEmpty()) {
                            var firstInv = product.getInventories().iterator().next();
                            int currentInvStock = firstInv.getQuantityAvailable() != null ? firstInv.getQuantityAvailable() : 0;
                            firstInv.setQuantityAvailable(currentInvStock + item.getQuantity());
                        }
                        productRepository.save(product);
                    }
                }
            }
        }
        
        orderRepository.save(order);
    }

    public OrderDTO toDTO(Order order) {
        List<OrderItemDTO> items = order.getItems() != null ? order.getItems().stream().map(item -> {
            Long productId = item.getProduct() != null ? item.getProduct().getId() : null;
            return OrderItemDTO.builder()
                    .id(item.getId())
                    .productId(productId) 
                    .productName(item.getProductName())
                    .productImage(item.getProductImage())
                    .variantName(item.getVariantName())
                    .price(item.getPrice())
                    .quantity(item.getQuantity())
                    .subtotal(item.getSubtotal())
                    .build();
        }).collect(Collectors.toList()) : null;

        return OrderDTO.builder()
                .id(order.getId())
                .userId(order.getUser() != null ? order.getUser().getId() : null)
                .userName(order.getUser() != null ? order.getUser().getName() : null)
                .recipientName(order.getRecipientName())
                .recipientPhone(order.getRecipientPhone())
                .provinceCode(order.getProvinceCode())
                .provinceName(order.getProvinceName())
                .districtCode(order.getDistrictCode())
                .districtName(order.getDistrictName())
                .wardCode(order.getWardCode())
                .wardName(order.getWardName())
                .streetAddress(order.getStreetAddress())
                .subtotal(order.getSubtotal())
                .discountAmount(order.getDiscountAmount())
                .shippingFee(order.getShippingFee())
                .totalAmount(order.getTotalAmount())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .orderStatus(order.getOrderStatus())
                .couponCode(order.getCoupon() != null ? order.getCoupon().getCode() : null)
                .note(order.getNote())
                .createdAt(order.getCreatedAt())
                .itemsCount(items != null ? items.size() : 0)
                .items(items)
                .build();
    }
}