package com.bookstore.service;

import com.bookstore.dto.inventory.InventoryDTO;
import com.bookstore.entity.Inventory;
import com.bookstore.entity.Product;
import com.bookstore.entity.Warehouse;
import com.bookstore.repository.InventoryRepository;
import com.bookstore.repository.ProductRepository;
import com.bookstore.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;

    public Page<InventoryDTO> getFilteredInventories(String keyword, Long warehouseId, Pageable pageable) {
        if (keyword != null && keyword.trim().isEmpty()) {
            keyword = null;
        }
        return inventoryRepository.searchAndFilter(keyword, warehouseId, pageable).map(this::toDTO);
    }

    // ==========================================
    // CÁC HÀM XỬ LÝ FORM (BỊ THIẾU) ĐÃ ĐƯỢC THÊM
    // ==========================================

    public InventoryDTO findById(Long id) {
        Inventory inv = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy dữ liệu tồn kho!"));
        return toDTO(inv);
    }

    @Transactional
    public void save(InventoryDTO dto) {
        Inventory inventory;
        
        if (dto.getId() == null) {
            // 1. Nếu là THÊM MỚI
            if (dto.getWarehouseId() == null || dto.getProductId() == null) {
                throw new RuntimeException("Vui lòng chọn Kho hàng và Sản phẩm!");
            }
            
            // Kiểm tra chống trùng lặp (1 sản phẩm chỉ có 1 bản ghi tồn kho trong 1 kho)
            boolean exists = inventoryRepository.findByWarehouseIdAndProductIdAndVariantId(
                    dto.getWarehouseId(), dto.getProductId(), null).isPresent();
            
            if (exists) {
                throw new RuntimeException("Sản phẩm này đã được khởi tạo trong kho đã chọn! Vui lòng tìm ở ngoài danh sách và bấm Sửa.");
            }
            
            inventory = new Inventory();
            Warehouse w = warehouseRepository.findById(dto.getWarehouseId()).orElseThrow();
            Product p = productRepository.findById(dto.getProductId()).orElseThrow();
            
            inventory.setWarehouse(w);
            inventory.setProduct(p);
            inventory.setQuantityReserved(0); // Khách chưa đặt
        } else {
            // 2. Nếu là CẬP NHẬT
            inventory = inventoryRepository.findById(dto.getId()).orElseThrow();
        }

        // Cập nhật số lượng và điểm cảnh báo
        inventory.setQuantityAvailable(dto.getQuantityAvailable() != null ? dto.getQuantityAvailable() : 0);
        inventory.setReorderPoint(dto.getReorderPoint() != null ? dto.getReorderPoint() : 10);
        
        inventoryRepository.save(inventory);
    }

    @Transactional
    public void delete(Long id) {
        inventoryRepository.deleteById(id);
    }

    // ==========================================
    // CÁC HÀM XỬ LÝ NHẬP KHO NHANH / IMPORT (GIỮ NGUYÊN)
    // ==========================================

    @Transactional
    public void quickUpdateStock(Long id, Integer newQuantity) {
        if (newQuantity < 0) {
            throw new RuntimeException("Số lượng tồn kho không được âm!");
        }
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bản ghi tồn kho!"));
        
        inventory.setQuantityAvailable(newQuantity);
        inventoryRepository.save(inventory);
    }

    @Transactional
    public void importStock(Long warehouseId, Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Số lượng nhập phải lớn hơn 0!");
        }
        
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new RuntimeException("Kho hàng không tồn tại!"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại!"));

        // Kiểm tra xem sản phẩm đã có trong kho này chưa
        Inventory inventory = inventoryRepository.findByWarehouseIdAndProductIdAndVariantId(warehouseId, productId, null).orElse(null);
        
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setWarehouse(warehouse);
            inventory.setProduct(product);
            inventory.setQuantityAvailable(quantity);
            inventory.setQuantityReserved(0);
            inventory.setReorderPoint(10); // Mặc định cảnh báo khi tồn kho dưới 10
        } else {
            // Nếu có rồi thì cộng dồn số lượng
            inventory.setQuantityAvailable(inventory.getQuantityAvailable() + quantity);
        }
        
        inventoryRepository.save(inventory);
    }

    private InventoryDTO toDTO(Inventory inv) {
        return InventoryDTO.builder()
                .id(inv.getId())
                .warehouseId(inv.getWarehouse().getId())
                .warehouseName(inv.getWarehouse().getName())
                .productId(inv.getProduct().getId())
                .productName(inv.getProduct().getName())
                .productThumbnail(inv.getProduct().getThumbnail())
                // SỬA LỖI: Dùng getIsbn() thay cho getSku()
                .productSku(inv.getProduct().getIsbn())
                .variantId(inv.getVariant() != null ? inv.getVariant().getId() : null)
                .variantName(inv.getVariant() != null ? inv.getVariant().getName() : null)
                .variantSku(inv.getVariant() != null ? inv.getVariant().getSku() : null)
                .quantityAvailable(inv.getQuantityAvailable())
                .quantityReserved(inv.getQuantityReserved())
                .reorderPoint(inv.getReorderPoint())
                .build();
    }
}