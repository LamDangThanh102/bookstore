package com.bookstore.controller.api;

import com.bookstore.entity.Author;
import com.bookstore.entity.Brand;
import com.bookstore.entity.Category;
import com.bookstore.repository.AuthorRepository;
import com.bookstore.repository.BrandRepository;
import com.bookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/api/quick-add")
@RequiredArgsConstructor
public class QuickAddApiController {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final AuthorRepository authorRepository;

    // Hàm tiện ích tạo Slug
    private String generateSlug(String input) {
        return input.toLowerCase()
                .replaceAll("[áàảạãăâấầẩẫậăắằẳẵặ]", "a")
                .replaceAll("[éèẻẹẽêếềểễệ]", "e")
                .replaceAll("[íìỉịĩ]", "i")
                .replaceAll("[óòỏọõôốồổỗộơớờởỡợ]", "o")
                .replaceAll("[úùủụũưứừửữự]", "u")
                .replaceAll("[ýỳỷỵỹ]", "y")
                .replaceAll("đ", "d")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }

    @PostMapping("/{type}")
    @Transactional // Rất quan trọng để lưu được vào Database
    public ResponseEntity<?> quickAdd(@PathVariable String type, @RequestParam("name") String name) {
        if (name == null || name.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Tên không được để trống"));
        }

        try {
            Long id = null;
            String slug = generateSlug(name.trim());

            switch (type.toLowerCase()) {
                case "category":
                    Category cat = new Category();
                    cat.setName(name.trim());
                    cat.setSlug(slug);
                    cat.setIsActive(true);
                    id = categoryRepository.save(cat).getId();
                    break;
                case "brand":
                    Brand brand = new Brand();
                    brand.setName(name.trim());
                    brand.setSlug(slug);
                    brand.setIsActive(true);
                    id = brandRepository.save(brand).getId();
                    break;
                case "author":
                    Author author = new Author();
                    author.setName(name.trim());
                    author.setSlug(slug);
                    author.setIsActive(true);
                    id = authorRepository.save(author).getId();
                    break;
                default:
                    return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Loại thực thể không hợp lệ"));
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "id", id,
                    "name", name.trim()
            ));

        } catch (Exception e) {
            // In thẳng lỗi ra màn hình console của Spring Boot để dễ bắt lỗi
            System.err.println("LỖI KHI QUICK ADD: ");
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Lỗi hệ thống: " + e.getMessage()));
        }
    }
}