package com.bookstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bookstore.entity.Author;

public interface AuthorRepository extends JpaRepository<Author, Long>{
	
	Optional<Author> findBySlug(String slug);
	 
    boolean existsBySlug(String slug);
 
    List<Author> findByIsActiveTrueOrderByNameAsc();
 
    @Query("SELECT a FROM Author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%',:q,'%')) AND a.isActive = true")
    List<Author> searchByName(@Param("q") String query);
 
    @Query("SELECT a FROM Author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%',:q,'%')) OR LOWER(a.penName) LIKE LOWER(CONCAT('%',:q,'%'))")
    Page<Author> searchAdmin(@Param("q") String query, Pageable pageable);
    
    @Query("SELECT a FROM Author a JOIN a.products p WHERE p.id = :productId")
    List<Author> findByProductId(@Param("productId") Long productId);
 
    Optional<Author> findByNameIgnoreCase(String name);

}
