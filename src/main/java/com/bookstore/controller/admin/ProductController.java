package com.bookstore.controller.admin;

import com.bookstore.dto.product.ProductDTO;
import com.bookstore.entity.Product;
import com.bookstore.repository.AuthorRepository;
import com.bookstore.repository.BrandRepository;
import com.bookstore.repository.CategoryRepository;
import com.bookstore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final AuthorRepository authorRepository;

    // Load dữ liệu chung cho Form
    private void loadFormData(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        model.addAttribute("authors", authorRepository.findAll());
        model.addAttribute("activePage", "products");
    }

    @GetMapping
    public String index(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String type, // ĐÃ THÊM: Tham số bắt loại sản phẩm (BOOK, STATIONERY...)
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Product.Status productStatus = null;
        if (status != null) {
            productStatus = status == 1 ? Product.Status.ACTIVE : Product.Status.INACTIVE;
        }

        Pageable pageable = PageRequest.of(page, 10, Sort.by("createdAt").descending());
        
        // ĐÃ SỬA: Truyền biến 'type' vào Service thay vì fix cứng là 'null'
        Page<ProductDTO> productPage = productService.getFilteredProductsAdmin(keyword, categoryId, productStatus, type, pageable);

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("activePage", "products");

        return "admin/product/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("productDTO", new ProductDTO());
        loadFormData(model);
        return "admin/product/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes rt) {
        try {
            model.addAttribute("productDTO", productService.findById(id));
            loadFormData(model);
            return "admin/product/form";
        } catch (Exception e) {
            rt.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/products";
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("productDTO") ProductDTO dto,
                       BindingResult result,
                       @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                       @RequestParam(value = "extraImageFiles", required = false) List<MultipartFile> extraImageFiles,
                       Model model,
                       RedirectAttributes rt) {
        
        if (result.hasErrors()) {
            loadFormData(model);
            return "admin/product/form";
        }

        try {
            productService.saveProduct(dto, imageFile, extraImageFiles);
            rt.addFlashAttribute("success", "Lưu sản phẩm thành công!");
            return "redirect:/admin/products";
        } catch (Exception e) {
            loadFormData(model);
            result.rejectValue("slug", "error.productDTO", e.getMessage());
            return "admin/product/form";
        }
    }

    @PostMapping("/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        try {
            boolean isActive = productService.toggleStatus(id);
            Map<String, Object> response = new HashMap<>();
            response.put("isActive", isActive);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes rt) {
        try {
            productService.delete(id);
            rt.addFlashAttribute("success", "Đã đưa sản phẩm vào thùng rác!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }
}