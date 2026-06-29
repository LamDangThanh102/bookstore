package com.bookstore.service;

import com.bookstore.dto.inventory.WarehouseDTO;
import com.bookstore.entity.Warehouse;
import com.bookstore.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public Page<WarehouseDTO> getFilteredWarehouses(String keyword, Boolean status, Pageable pageable) {
        if (keyword != null && keyword.trim().isEmpty()) {
            keyword = null;
        }
        return warehouseRepository.searchAndFilter(keyword, status, pageable).map(this::toDTO);
    }

    public WarehouseDTO findById(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy kho hàng!"));
        return toDTO(warehouse);
    }

    @Transactional
    public void saveWarehouse(WarehouseDTO dto) {
        Warehouse warehouse;
        if (dto.getId() == null) {
            warehouse = new Warehouse();
        } else {
            warehouse = warehouseRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy kho hàng!"));
        }

        // Cập nhật thêm Code
        warehouse.setCode(dto.getCode() != null ? dto.getCode().toUpperCase().trim() : null);
        warehouse.setName(dto.getName());
        warehouse.setAddress(dto.getAddress());
        warehouse.setPhone(dto.getPhone());
        warehouse.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);

        warehouseRepository.save(warehouse);
    }

    @Transactional
    public boolean toggleStatus(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy kho hàng!"));
        warehouse.setIsActive(!warehouse.getIsActive());
        warehouseRepository.save(warehouse);
        return warehouse.getIsActive();
    }

    @Transactional
    public void delete(Long id) {
        warehouseRepository.deleteById(id);
    }

    private WarehouseDTO toDTO(Warehouse w) {
        return WarehouseDTO.builder()
                .id(w.getId())
                .code(w.getCode())
                .name(w.getName())
                .address(w.getAddress())
                .phone(w.getPhone())
                .isActive(w.getIsActive())
                .totalProducts(w.getInventories() != null ? w.getInventories().size() : 0)
                .build();
    }
}