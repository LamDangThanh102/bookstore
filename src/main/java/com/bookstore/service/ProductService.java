package com.bookstore.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.bookstore.dto.product.ProductDTO;
import com.bookstore.dto.product.ProductVariantDTO;
import com.bookstore.entity.Author;
import com.bookstore.entity.Product;
import com.bookstore.entity.ProductVariant;
import com.bookstore.repository.AuthorRepository;
import com.bookstore.repository.BrandRepository;
import com.bookstore.repository.CategoryRepository;
import com.bookstore.repository.ProductRepository;
import com.bookstore.repository.ProductImageRepository; // Thêm import này

import lombok.RequiredArgsConstructor;

/**
 * Service xử lý các nghiệp vụ logic liên quan đến Sản phẩm (Product).
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final AuthorRepository authorRepository;
    private final FileUploadService fileUploadService;
    private final ProductImageRepository productImageRepository; // Thêm Repository ảnh phụ

    public Page<ProductDTO> getFilteredProductsAdmin(String keyword, Long categoryId, Product.Status status, String type, Pageable pageable) {
        Product.ProductType productType = null;
        if (type != null && !type.trim().isEmpty()) {
            try {
                productType = Product.ProductType.valueOf(type.toUpperCase());
            } catch (IllegalArgumentException e) { }
        }
        return productRepository.searchAndFilterAdmin(keyword, categoryId, status, productType, pageable).map(this::toDTO);
    }

    // Hàm lọc sản phẩm nâng cao dành riêng cho Client (Có Khoảng giá và Đánh giá)
    public Page<ProductDTO> getFilteredProductsClient(String keyword, Long categoryId, Product.Status status, String type, String priceRange, Integer rating, Pageable pageable) {
        Product.ProductType productType = null;
        if (type != null && !type.trim().isEmpty()) {
            try { productType = Product.ProductType.valueOf(type.toUpperCase()); } catch (IllegalArgumentException e) {}
        }
        
        Long minPrice = null;
        Long maxPrice = null;
        if ("under50".equals(priceRange)) {
            maxPrice = 50000L;
        } else if ("50to150".equals(priceRange)) {
            minPrice = 50000L;
            maxPrice = 150000L;
        } else if ("over150".equals(priceRange)) {
            minPrice = 150000L;
        }

        Double minRating = null;
        if (rating != null) {
            minRating = rating.doubleValue();
        }

        return productRepository.filterProductsClient(keyword, categoryId, status, productType, minPrice, maxPrice, minRating, pageable).map(this::toDTO);
    }

    public ProductDTO findById(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy SP"));
        return toDTO(product);
    }

    public ProductDTO findBySlug(String slug) {
        Product product = productRepository.findBySlug(slug).orElseThrow(() -> new RuntimeException("Không tìm thấy SP"));
        return toDTO(product);
    }

    @Transactional
    public void saveProduct(ProductDTO dto, MultipartFile imageFile, List<MultipartFile> extraImageFiles) throws Exception {
        Product product;
        if (dto.getId() == null) {
            product = new Product();
        } else {
            product = productRepository.findById(dto.getId()).orElseThrow();
        }

        // Thông tin chung
        product.setName(dto.getName());
        product.setSlug(dto.getSlug());
        product.setPrice(dto.getPrice());
        product.setOriginalPrice(dto.getOriginalPrice());
        product.setDescription(dto.getDescription());
        product.setIsFeatured(dto.getIsFeatured() != null ? dto.getIsFeatured() : false);
        product.setStatus(dto.getStatus() != null ? dto.getStatus() : Product.Status.ACTIVE);
        product.setProductType(dto.getProductType() != null ? dto.getProductType() : Product.ProductType.BOOK);

        // THUẬT TOÁN SANITIZATION: Kiểm tra loại sản phẩm
        if (product.getProductType() == Product.ProductType.STATIONERY || product.getProductType() == Product.ProductType.TOY || product.getProductType() == Product.ProductType.ACCESSORY) {
            // Nếu không phải là SÁCH, set NULL cho tất cả các trường thuộc tính của Sách
            product.setIsbn(null);
            product.setPublisher(null);
            product.setCoverType(null);
            product.setDimensions(null);
            product.setPageCount(null);
            product.setWeightGram(null);
            product.setTranslator(null);
            product.setLanguage(null);
            product.setPublishedAt(null);
            product.setAuthors(new ArrayList<>()); // Xóa tác giả
        } else {
            // Nếu là SÁCH, nhận dữ liệu bình thường
            product.setIsbn(dto.getIsbn());
            product.setPublisher(dto.getPublisher());
            product.setCoverType(dto.getCoverType());
            product.setDimensions(dto.getDimensions());
            product.setPageCount(dto.getPageCount());
            product.setWeightGram(dto.getWeightGram());
            product.setTranslator(dto.getTranslator());
            product.setLanguage(dto.getLanguage());
            product.setPublishedAt(dto.getPublishedAt()); // Đã bổ sung trường ngày xuất bản
            
            if (dto.getAuthorIds() != null) {
                List<Author> authors = authorRepository.findAllById(dto.getAuthorIds());
                product.setAuthors(authors);
            }
        }

        // Map Danh mục và Thương hiệu
        if (dto.getCategoryId() != null) {
            product.setCategory(categoryRepository.findById(dto.getCategoryId()).orElse(null));
        }
        if (dto.getBrandId() != null) {
            product.setBrand(brandRepository.findById(dto.getBrandId()).orElse(null));
        }

        // Map Ảnh
        if (imageFile != null && !imageFile.isEmpty()) {
            product.setThumbnail(fileUploadService.upload(imageFile, "products"));
        }

        // LƯU PRODUCT TRƯỚC ĐỂ LẤY ID CHO BẢNG ẢNH VÀ BIẾN THỂ
        product = productRepository.save(product);

        // --- XỬ LÝ ẢNH PHỤ (GALLERY) ---
        List<com.bookstore.entity.ProductImage> oldImages = productImageRepository.findByProductIdOrderByDisplayOrderAsc(product.getId());
        
        // 1. Xóa các ảnh cũ không còn trong danh sách gửi lên
        if (oldImages != null) {
            for (com.bookstore.entity.ProductImage oldImg : oldImages) {
                if (dto.getExtraImages() == null || !dto.getExtraImages().contains(oldImg.getImageUrl())) {
                    productImageRepository.delete(oldImg);
                }
            }
        }
        
        // 2. Thêm các ảnh upload mới
        if (extraImageFiles != null && !extraImageFiles.isEmpty()) {
            int displayOrder = oldImages != null ? oldImages.size() : 0;
            for (MultipartFile file : extraImageFiles) {
                if (file != null && !file.isEmpty()) {
                    String url = fileUploadService.upload(file, "products/gallery");
                    com.bookstore.entity.ProductImage pImage = new com.bookstore.entity.ProductImage();
                    pImage.setProduct(product);
                    pImage.setImageUrl(url);
                    pImage.setDisplayOrder(displayOrder++);
                    productImageRepository.save(pImage);
                }
            }
        }

        // Xử lý Biến thể (Variants)
        if (product.getVariants() == null) {
            product.setVariants(new ArrayList<>());
        }
        product.getVariants().clear();
        
        if (dto.getVariants() != null) {
            for (ProductVariantDTO vDto : dto.getVariants()) {
                ProductVariant v = ProductVariant.builder()
                        .product(product)
                        .name(vDto.getName())
                        .sku(vDto.getSku())
                        .price(vDto.getPrice())
                        .originalPrice(vDto.getOriginalPrice())
                        .stock(vDto.getStock() != null ? vDto.getStock() : 0)
                        .build();
                product.getVariants().add(v);
            }
        }

        productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) { 
        productRepository.deleteById(id); 
    }

    @Transactional
    public boolean toggleStatus(Long id) {
        Product p = productRepository.findById(id).orElseThrow();
        p.setStatus(p.getStatus() == Product.Status.ACTIVE ? Product.Status.INACTIVE : Product.Status.ACTIVE);
        productRepository.save(p);
        return p.getStatus() == Product.Status.ACTIVE;
    }

    private ProductDTO toDTO(Product p) {
        ProductDTO dto = ProductDTO.builder()
                .id(p.getId())
                .name(p.getName())
                .slug(p.getSlug())
                .price(p.getPrice())
                .originalPrice(p.getOriginalPrice())
                .thumbnail(p.getThumbnail())
                .description(p.getDescription())
                .isbn(p.getIsbn())
                .publisher(p.getPublisher())
                .coverType(p.getCoverType())
                .dimensions(p.getDimensions())
                .pageCount(p.getPageCount())
                .weightGram(p.getWeightGram())
                .translator(p.getTranslator())
                .language(p.getLanguage())
                .publishedAt(p.getPublishedAt()) // Trả ra DTO
                .isFeatured(p.getIsFeatured())
                .status(p.getStatus())
                .productType(p.getProductType())
                .categoryId(p.getCategory() != null ? p.getCategory().getId() : null)
                .categoryName(p.getCategory() != null ? p.getCategory().getName() : null)
                .brandId(p.getBrand() != null ? p.getBrand().getId() : null)
                .brandName(p.getBrand() != null ? p.getBrand().getName() : null)
                .soldCount(p.getSoldCount())
                .averageRating(p.getAverageRating() != null ? p.getAverageRating().doubleValue() : 0.0)
                .reviewCount(p.getReviewCount())
                .build();

        if (p.getAuthors() != null) {
            dto.setAuthorIds(p.getAuthors().stream().map(Author::getId).collect(Collectors.toList()));
            dto.setAuthorNames(p.getAuthors().stream().map(Author::getName).collect(Collectors.toList()));
        }

        if (p.getVariants() != null) {
            dto.setVariants(p.getVariants().stream().map(v -> ProductVariantDTO.builder()
                    .id(v.getId())
                    .name(v.getName())
                    .sku(v.getSku())
                    .price(v.getPrice())
                    .originalPrice(v.getOriginalPrice())
                    .stock(v.getStock())
                    .build()).collect(Collectors.toList()));
        }

        int totalStock = 0;
        if (p.getInventories() != null) {
            totalStock = p.getInventories().stream()
                    .mapToInt(inv -> inv.getQuantityAvailable() != null ? inv.getQuantityAvailable() : 0)
                    .sum();
        }
        dto.setStockQuantity(totalStock);

        // MAP LẠI ẢNH PHỤ TỪ DATABASE LÊN DTO ĐỂ HIỂN THỊ TRÊN FORM
        List<com.bookstore.entity.ProductImage> pImages = productImageRepository.findByProductIdOrderByDisplayOrderAsc(p.getId());
        if (pImages != null && !pImages.isEmpty()) {
            dto.setExtraImages(pImages.stream().map(com.bookstore.entity.ProductImage::getImageUrl).collect(Collectors.toList()));
        }

        return dto;
    }
}