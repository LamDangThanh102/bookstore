package com.bookstore.entity;
 
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
 
@Entity
@Table(name = "banners")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Banner {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @Column(length = 200)
    private String title;
 
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;
 
    @Column(name = "link_url", length = 500)
    private String linkUrl;
 
    @Column(length = 50, nullable = false)
    @Builder.Default
    private String position = "HOME_TOP";
 
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;
 
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
 
    @Column(name = "starts_at")
    private LocalDateTime startsAt;
 
    @Column(name = "ends_at")
    private LocalDateTime endsAt;
 
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
 
    @PrePersist public void prePersist() { createdAt = LocalDateTime.now(); }
}