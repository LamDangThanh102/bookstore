package com.bookstore.entity;
 
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
 
@Entity
@Table(name = "payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
 
    @Column(nullable = false)
    private Long amount;
 
    @Column(nullable = false, length = 20)
    private String method;
 
    @Column(name = "transaction_id", length = 100)
    private String transactionId;
 
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Status status = Status.PENDING;
 
    @Column(name = "gateway_response", columnDefinition = "TEXT")
    private String gatewayResponse;
 
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
 
    @Column(name = "paid_at")
    private LocalDateTime paidAt;
 
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
 
    @PrePersist public void prePersist() { createdAt = LocalDateTime.now(); }
 
    public boolean isPaid()    { return status == Status.SUCCESS; }
    public boolean isExpired() { return expiresAt != null && LocalDateTime.now().isAfter(expiresAt); }
 
    public enum Status { PENDING, SUCCESS, FAILED, REFUNDED }
}