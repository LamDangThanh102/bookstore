package com.bookstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookstore.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {}
