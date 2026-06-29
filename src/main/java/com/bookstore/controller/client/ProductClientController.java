package com.bookstore.controller.client;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.bookstore.dto.product.ProductDTO;
import com.bookstore.entity.Product;
import com.bookstore.repository.CategoryRepository;
import com.bookstore.service.ProductService;
import com.bookstore.service.ReviewService;

import lombok.RequiredArgsConstructor;

/**
 * Controller xử lý các yêu cầu liên quan đến hiển thị sản phẩm ở phía người dùng (Client).
 * Cung cấp các chức năng: Xem danh sách sản phẩm, Xem chi tiết sản phẩm và Tìm kiếm.
 */
@Controller
@RequiredArgsConstructor
public class ProductClientController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;
    private final ReviewService reviewService; // Đã thêm ReviewService để lấy đánh giá

    /**
     * Xử lý hiển thị danh sách sản phẩm. Hỗ trợ lọc theo từ khóa, danh mục, phân loại sản phẩm và sắp xếp.
     */
    @GetMapping("/products")
    public String listProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String priceRange, // THÊM BỘ LỌC GIÁ
            @RequestParam(required = false) Integer rating,    // THÊM BỘ LỌC ĐÁNH GIÁ
            @RequestParam(required = false, defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        
        Sort sortObj = Sort.by("createdAt").descending();
        if ("priceAsc".equals(sort)) sortObj = Sort.by("price").ascending();
        else if ("priceDesc".equals(sort)) sortObj = Sort.by("price").descending();
        else if ("sold".equals(sort)) sortObj = Sort.by("soldCount").descending();

        Pageable pageable = PageRequest.of(page, 12, sortObj);
        
        // Đã cập nhật gọi hàm Client mới hỗ trợ Lọc Giá và Đánh Giá
        Page<ProductDTO> productPage = productService.getFilteredProductsClient(q, category, Product.Status.ACTIVE, type, priceRange, rating, pageable);
        
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", categoryRepository.findAll());
        
        if (category != null) {
            categoryRepository.findById(category).ifPresent(c -> model.addAttribute("currentCategory", c));
        }

        model.addAttribute("title", "Danh mục sản phẩm");
        model.addAttribute("activeSort", sort);
        model.addAttribute("keyword", q);
        model.addAttribute("selectedCategoryId", category);
        
        return "client/product/category";
    }

    /**
     * Xử lý hiển thị thông tin chi tiết của một sản phẩm.
     */
    @GetMapping("/product/{slug}")
    public String productDetail(@PathVariable String slug, Model model) {
        try {
            ProductDTO product = productService.findBySlug(slug);
            
            // TRUYỀN DANH SÁCH ĐÁNH GIÁ (REVIEW) RA GIAO DIỆN
            model.addAttribute("reviews", reviewService.getReviewsByProduct(product.getId()));
            
            model.addAttribute("product", product);
            model.addAttribute("title", product.getName());
            return "client/product/detail";
        } catch (Exception e) {
            return "redirect:/?error=not_found";
        }
    }
    
    /**
     * Xử lý tính năng tìm kiếm sản phẩm.
     */
    @GetMapping("/search")
    public String searchProducts(
            @RequestParam(name = "q", required = false) String keyword,
            @RequestParam(required = false, defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Sort sortObj = Sort.by("createdAt").descending();
        if ("priceAsc".equals(sort)) sortObj = Sort.by("price").ascending();
        else if ("priceDesc".equals(sort)) sortObj = Sort.by("price").descending();
        else if ("sold".equals(sort)) sortObj = Sort.by("soldCount").descending();

        Pageable pageable = PageRequest.of(page, 12, sortObj);

        // ĐÃ FIX LỖI: Truyền `null` vào tham số thứ 4 (type) để khớp với hàm getFilteredProductsAdmin
        Page<ProductDTO> productPage = productService.getFilteredProductsAdmin(keyword, null, Product.Status.ACTIVE, null, pageable);

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("productPage", productPage);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("activeSort", sort);
        model.addAttribute("title", "Tìm kiếm: " + (keyword != null ? keyword : "Tất cả"));

        return "client/product/search-result";
    }
}