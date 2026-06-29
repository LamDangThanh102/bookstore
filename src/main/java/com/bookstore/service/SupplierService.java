package com.bookstore.service;

import com.bookstore.entity.Supplier;
import com.bookstore.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public Page<Supplier> getFilteredSuppliers(String keyword, Boolean status, Pageable pageable) {
        if (keyword != null && keyword.trim().isEmpty()) {
            keyword = null;
        }
        return supplierRepository.searchAndFilter(keyword, status, pageable);
    }

    public Supplier findById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Nhà cung cấp!"));
    }

    @Transactional
    public void save(Supplier supplier) {
        supplier.setIsActive(supplier.getIsActive() != null ? supplier.getIsActive() : true);
        supplierRepository.save(supplier);
    }

    @Transactional
    public boolean toggleStatus(Long id) {
        Supplier supplier = findById(id);
        supplier.setIsActive(!supplier.getIsActive());
        supplierRepository.save(supplier);
        return supplier.getIsActive();
    }

    @Transactional
    public void delete(Long id) {
        supplierRepository.deleteById(id);
    }
}