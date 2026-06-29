package com.bookstore.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookstore.dto.inventory.PurchaseOrderDTO;
import com.bookstore.entity.Inventory;
import com.bookstore.entity.Product;
import com.bookstore.entity.PurchaseOrder;
import com.bookstore.entity.PurchaseOrderItem;
import com.bookstore.repository.InventoryRepository;
import com.bookstore.repository.ProductRepository;
import com.bookstore.repository.PurchaseOrderRepository;
import com.bookstore.repository.SupplierRepository;
import com.bookstore.repository.WarehouseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public Page<PurchaseOrderDTO> getFiltered(String keyword, String statusStr, Long warehouseId, Pageable pageable) {
        PurchaseOrder.Status status = null;
        if (statusStr != null && !statusStr.isEmpty()) status = PurchaseOrder.Status.valueOf(statusStr);
        if (keyword != null && keyword.trim().isEmpty()) keyword = null;

        return purchaseOrderRepository.searchAndFilter(keyword, status, warehouseId, pageable).map(this::toDTO);
    }

    public PurchaseOrderDTO findById(Long id) {
        return toDTO(purchaseOrderRepository.findById(id).orElseThrow());
    }

    @Transactional
    public void save(PurchaseOrderDTO dto) {
        PurchaseOrder po;
        if (dto.getId() == null) {
            po = new PurchaseOrder();
            po.setStatus(PurchaseOrder.Status.PENDING);
        } else {
            po = purchaseOrderRepository.findById(dto.getId()).orElseThrow();
            if (po.getStatus() == PurchaseOrder.Status.COMPLETED) {
                throw new RuntimeException("Phiếu nhập đã hoàn thành, không thể chỉnh sửa!");
            }
        }

        po.setSupplier(supplierRepository.findById(dto.getSupplierId()).orElseThrow());
        po.setWarehouse(warehouseRepository.findById(dto.getWarehouseId()).orElseThrow());
        po.setNote(dto.getNote());

        if (po.getItems() == null) po.setItems(new ArrayList<>());
        po.getItems().clear();

        long total = 0;
        if (dto.getItems() != null) {
            for (PurchaseOrderDTO.PurchaseOrderItemDTO itemDto : dto.getItems()) {
                if (itemDto.getProductId() == null) continue;
                Product p = productRepository.findById(itemDto.getProductId()).orElse(null);
                if (p != null) {
                    PurchaseOrderItem item = new PurchaseOrderItem();
                    item.setPurchaseOrder(po);
                    item.setProduct(p);
                    item.setQuantity(itemDto.getQuantity());
                    item.setUnitPrice(itemDto.getUnitPrice());
                    item.setSubtotal(item.getQuantity() * item.getUnitPrice()); // Đơn giá * Số lượng
                    po.getItems().add(item);
                    total += item.getSubtotal();
                }
            }
        }
        po.setTotalAmount(total);

        // LOGIC "THẦN THÁNH": XỬ LÝ CHỐT NHẬP KHO -> TỰ ĐỘNG TĂNG TỒN KHO
        if ("COMPLETED".equals(dto.getStatus())) {
            po.setStatus(PurchaseOrder.Status.COMPLETED);
            
            for (PurchaseOrderItem item : po.getItems()) {
                // Tìm xem Sản phẩm này đã tồn tại trong Kho chưa?
                Inventory inv = inventoryRepository.findByWarehouseIdAndProductIdAndVariantId(
                        po.getWarehouse().getId(), item.getProduct().getId(), null).orElse(null);
                
                if (inv == null) {
                    // Nếu chưa có, tạo bản ghi Tồn kho mới
                    inv = new Inventory();
                    inv.setWarehouse(po.getWarehouse());
                    inv.setProduct(item.getProduct());
                    inv.setQuantityAvailable(item.getQuantity());
                    inv.setQuantityReserved(0);
                    inv.setReorderPoint(10);
                } else {
                    // Nếu đã có sẵn trong kho, cộng dồn số lượng nhập vào
                    inv.setQuantityAvailable(inv.getQuantityAvailable() + item.getQuantity());
                }
                inventoryRepository.save(inv); // Cập nhật vào DB
            }
        }

        purchaseOrderRepository.save(po);
    }

    @Transactional
    public void cancel(Long id) {
        PurchaseOrder po = purchaseOrderRepository.findById(id).orElseThrow();
        if (po.getStatus() == PurchaseOrder.Status.COMPLETED) {
            throw new RuntimeException("Không thể hủy phiếu nhập đã chốt!");
        }
        po.setStatus(PurchaseOrder.Status.CANCELLED);
        purchaseOrderRepository.save(po);
    }

    private PurchaseOrderDTO toDTO(PurchaseOrder po) {
        List<PurchaseOrderDTO.PurchaseOrderItemDTO> itemDTOs = po.getItems() != null ? po.getItems().stream().map(i ->
            PurchaseOrderDTO.PurchaseOrderItemDTO.builder()
                .id(i.getId())
                .productId(i.getProduct().getId())
                .productName(i.getProduct().getName())
                .productThumbnail(i.getProduct().getThumbnail())
                .quantity(i.getQuantity())
                .unitPrice(i.getUnitPrice())
                .subtotal(i.getSubtotal())
                .build()
        ).collect(Collectors.toList()) : new ArrayList<>();

        return PurchaseOrderDTO.builder()
                .id(po.getId())
                .supplierId(po.getSupplier().getId())
                .supplierName(po.getSupplier().getName())
                .warehouseId(po.getWarehouse().getId())
                .warehouseName(po.getWarehouse().getName())
                .totalAmount(po.getTotalAmount())
                .note(po.getNote())
                .status(po.getStatus().name())
                .createdAt(po.getCreatedAt())
                .items(itemDTOs)
                .build();
    }
}