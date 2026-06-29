package com.bookstore.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bookstore.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{
	Optional<User> findByEmail(String email);
	
	boolean existsByEmail(String email);
	
	@Query("SELECT u FROM User u WHERE " +
	           "(:keyword IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
	           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
	           "(:role IS NULL OR u.role = :role) AND " +
	           "(:status IS NULL OR u.isActive = :status)")
	    Page<User> searchAndFilterUsers(
	            @Param("keyword") String keyword, 
	            @Param("role") User.Role role, 
	            @Param("status") Boolean status, 
	            Pageable pageable
	    );
}
