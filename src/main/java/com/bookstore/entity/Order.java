package com.bookstore.entity;
 
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
 
@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id")
    private Coupon coupon;
 
    // Địa chỉ giao hàng (snapshot)
    @Column(name = "recipient_name", nullable = false, length = 100)
    private String recipientName;
 
    @Column(name = "recipient_phone", nullable = false, length = 20)
    private String recipientPhone;
 
    @Column(name = "province_code", nullable = false, length = 10)
    private String provinceCode;
 
    @Column(name = "province_name", nullable = false, length = 100)
    private String provinceName;
 
    @Column(name = "district_code", nullable = false, length = 10)
    private String districtCode;
 
    @Column(name = "district_name", nullable = false, length = 100)
    private String districtName;
 
    @Column(name = "ward_code", nullable = false, length = 10)
    private String wardCode;
 
    @Column(name = "ward_name", nullable = false, length = 100)
    private String wardName;
 
    @Column(name = "street_address", nullable = false, columnDefinition = "TEXT")
    private String streetAddress;
 
    // Tiền
    @Column(nullable = false)
    private Long subtotal;
 
    @Column(name = "discount_amount", nullable = false)
    @Builder.Default
    private Long discountAmount = 0L;
 
    @Column(name = "shipping_fee", nullable = false)
    @Builder.Default
    private Long shippingFee = 0L;
 
    @Column(name = "total_amount", nullable = false)
    private Long totalAmount;
 
    // Trạng thái
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    @Builder.Default
    private PaymentMethod paymentMethod = PaymentMethod.COD;
 
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
 
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 20)
    @Builder.Default
    private OrderStatus orderStatus = OrderStatus.PENDING;
 
    @Column(columnDefinition = "TEXT")
    private String note;
 
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
 
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
 
    @PrePersist public void prePersist() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate  public void preUpdate()  { updatedAt = LocalDateTime.now(); }
 
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();
 
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    private Payment payment;
 
    public enum PaymentMethod  { COD, BANK_TRANSFER, MOMO, VNPAY, ZALOPAY }
    public enum PaymentStatus  { PENDING, PAID, FAILED, REFUNDED }
    public enum OrderStatus    { PENDING, CONFIRMED, PROCESSING, SHIPPING, DELIVERED, CANCELLED, RETURNED }
}