package com.bookstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bookstore.entity.Brand;

public interface BrandRepository extends JpaRepository<Brand, Long> {
	Optional<Brand> findByName(String name);

	boolean existsByName(String name);

	boolean existsByNameAndIdNot(String name, Long id);

	List<Brand> findByIsActiveTrueOrderByNameAsc();
	
	Optional<Brand> findBySlug(String slug);
	
    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);
	
	@Query("SELECT b FROM Brand b WHERE " +
	           "(:keyword IS NULL OR LOWER(b.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
	           "(:status IS NULL OR b.isActive = :status)")
	Page<Brand> searchAndFilter(@Param("keyword") String keyword, 
	                           	@Param("status") Boolean status, 
	                           	Pageable pageable);
}
