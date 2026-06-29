package com.bookstore.entity;
 
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
 
@Entity
@Table(name = "authors")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Author {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @Column(nullable = false, length = 200)
    private String name;
 
    @Column(name = "pen_name", length = 200)
    private String penName;
 
    @Column(nullable = false, unique = true, length = 250)
    private String slug;
 
    @Column(columnDefinition = "TEXT")
    private String biography;
 
    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;
 
    @Column(name = "birth_date")
    private LocalDate birthDate;
 
    @Column(name = "death_date")
    private LocalDate deathDate;
 
    @Column(length = 100)
    private String nationality;
 
    @Column(name = "website_url", length = 500)
    private String websiteUrl;
 
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
 
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
 
    @PrePersist public void prePersist() { createdAt = LocalDateTime.now(); }
 
    @ManyToMany(mappedBy = "authors")
    @Builder.Default
    private List<Product> products = new ArrayList<>();
}