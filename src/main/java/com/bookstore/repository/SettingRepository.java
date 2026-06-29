package com.bookstore.repository;

import com.bookstore.entity.Setting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SettingRepository extends JpaRepository<Setting, Long> {

    Optional<Setting> findByKeyName(String keyName);

    List<Setting> findByGroupName(String groupName);

    boolean existsByKeyName(String keyName);
    
}