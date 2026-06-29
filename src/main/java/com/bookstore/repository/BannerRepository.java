package com.bookstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookstore.entity.Banner;

public interface BannerRepository extends JpaRepository<Banner, Long> {
	List<Banner> findByIsActiveTrueOrderByDisplayOrderAsc();
}