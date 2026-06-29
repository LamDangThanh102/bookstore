package com.bookstore.service;

import com.bookstore.dto.marketing.FlashSaleDTO;
import com.bookstore.dto.marketing.FlashSaleItemDTO;
import com.bookstore.entity.FlashSale;
import com.bookstore.entity.FlashSaleItem;
import com.bookstore.entity.Product;
import com.bookstore.repository.FlashSaleRepository;
import com.bookstore.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlashSaleService {

    private final FlashSaleRepository flashSaleRepository;
    private final ProductRepository productRepository;
    private final FileUploadService fileUploadService;

    public Page<FlashSaleDTO> getFiltered(String keyword, String statusStr, Pageable pageable) {
        FlashSale.Status status = null;
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            status = FlashSale.Status.valueOf(statusStr);
        }
        if (keyword != null && keyword.trim().isEmpty()) keyword = null;
        
        return flashSaleRepository.searchAndFilter(keyword, status, pageable).map(this::toDTO);
    }

    public FlashSaleDTO findById(Long id) {
        FlashSale fs = flashSaleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Flash Sale"));
        return toDTO(fs);
    }

    @Transactional
    public void save(FlashSaleDTO dto, MultipartFile bannerFile) throws Exception {
        if (dto.getEndsAt().isBefore(dto.getStartsAt())) {
            throw new RuntimeException("Ngày kết thúc phải sau ngày bắt đầu!");
        }

        FlashSale fs;
        if (dto.getId() == null) {
            fs = new FlashSale();
            fs.setStatus(FlashSale.Status.DRAFT); // Mới tạo mặc định là Bản nháp
        } else {
            fs = flashSaleRepository.findById(dto.getId()).orElseThrow();
            if (dto.getStatus() != null) {
                fs.setStatus(FlashSale.Status.valueOf(dto.getStatus()));
            }
        }

        fs.setName(dto.getName());
        fs.setStartsAt(dto.getStartsAt());
        fs.setEndsAt(dto.getEndsAt());
        fs.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);

        // Xử lý Banner
        if (bannerFile != null && !bannerFile.isEmpty()) {
            String bannerUrl = fileUploadService.upload(bannerFile, "flashsale");
            fs.setBanner(bannerUrl);
        }

        // Xử lý Thêm / Sửa Sản phẩm trong Flash Sale
        if (fs.getItems() == null) fs.setItems(new ArrayList<>());
        fs.getItems().clear(); // Xóa cũ map mới (giống Variants)

        if (dto.getItems() != null) {
            for (FlashSaleItemDTO itemDTO : dto.getItems()) {
                if (itemDTO.getProductId() == null) continue;
                
                Product product = productRepository.findById(itemDTO.getProductId()).orElse(null);
                if (product != null) {
                    FlashSaleItem item = new FlashSaleItem();
                    item.setFlashSale(fs);
                    item.setProduct(product);
                    item.setSalePrice(itemDTO.getSalePrice());
                    item.setDiscountPercent(itemDTO.getDiscountPercent());
                    item.setQuantityLimit(itemDTO.getQuantityLimit());
                    item.setQuantitySold(itemDTO.getQuantitySold() != null ? itemDTO.getQuantitySold() : 0);
                    
                    fs.getItems().add(item);
                }
            }
        }

        flashSaleRepository.save(fs);
    }

    @Transactional
    public void delete(Long id) {
        flashSaleRepository.deleteById(id);
    }
    
    @Transactional
    public boolean toggleStatus(Long id) {
        FlashSale fs = flashSaleRepository.findById(id).orElseThrow();
        fs.setIsActive(!fs.getIsActive());
        flashSaleRepository.save(fs);
        return fs.getIsActive();
    }

    // Map Entity to DTO
    private FlashSaleDTO toDTO(FlashSale fs) {
        List<FlashSaleItemDTO> itemDTOs = fs.getItems() != null ? fs.getItems().stream().map(item -> 
            FlashSaleItemDTO.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .productThumbnail(item.getProduct().getThumbnail())
                .originalPrice(item.getProduct().getPrice())
                .salePrice(item.getSalePrice())
                .discountPercent(item.getDiscountPercent())
                .quantityLimit(item.getQuantityLimit())
                .quantitySold(item.getQuantitySold())
                .build()
        ).collect(Collectors.toList()) : new ArrayList<>();

        return FlashSaleDTO.builder()
                .id(fs.getId())
                .name(fs.getName())
                .banner(fs.getBanner())
                .startsAt(fs.getStartsAt())
                .endsAt(fs.getEndsAt())
                .status(fs.getStatus().name())
                .isActive(fs.getIsActive())
                .items(itemDTOs)
                .build();
    }
}