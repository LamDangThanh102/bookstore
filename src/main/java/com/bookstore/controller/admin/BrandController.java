package com.bookstore.controller.admin;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookstore.dto.brand.BrandDTO;
import com.bookstore.entity.Brand;
import com.bookstore.repository.BrandRepository;
import com.bookstore.service.BrandService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/brands")
public class BrandController {

    private final BrandService brandService;
    private final BrandRepository brandRepository;

    @GetMapping
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) Boolean status,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("id").descending());
        Page<BrandDTO> brandPage = brandService.getFilteredBrands(keyword, status, pageable);
        
        model.addAttribute("brands", brandPage.getContent());
        model.addAttribute("brandPage", brandPage);
        model.addAttribute("activePage", "brands"); // Để active menu sidebar
        
        return "admin/brand/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("brandDTO", new BrandDTO());
        model.addAttribute("activePage", "brands");
        return "admin/brand/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes rt) {
        try {
            model.addAttribute("brandDTO", brandService.findById(id));
            model.addAttribute("activePage", "brands");
            return "admin/brand/form";
        } catch (Exception e) {
            rt.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/brands";
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("brandDTO") BrandDTO dto,
                       BindingResult result,
                       @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
                       RedirectAttributes rt) {
        if (result.hasErrors()) {
            return "admin/brand/form";
        }
        try {
            brandService.saveBrand(dto, logoFile);
            rt.addFlashAttribute("success", "Lưu thông tin thương hiệu thành công!");
            return "redirect:/admin/brands";
        } catch (Exception e) {
            result.rejectValue("slug", "error.brandDTO", e.getMessage());
            return "admin/brand/form";
        }
    }

    @PostMapping("/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        try {
            boolean isActive = brandService.toggleStatus(id);
            Map<String, Object> response = new HashMap<>();
            response.put("isActive", isActive);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteBrand(@PathVariable Long id, RedirectAttributes rt) {
        try {
            brandService.delete(id);
            rt.addFlashAttribute("success", "Đã xóa thương hiệu khỏi hệ thống!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Không thể xóa: " + e.getMessage());
        }
        return "redirect:/admin/brands";
    }
    
    @PostMapping("/quick-add")
    @ResponseBody
    public ResponseEntity<?> quickAdd(@RequestBody BrandDTO dto) {
        try {
            // Lưu thương hiệu (không cần logo)
            dto.setIsActive(true);
            brandService.saveBrand(dto, null); 
            
            // Tìm lại chính brand vừa lưu bằng slug để lấy ID
            Brand savedBrand = brandRepository.findBySlug(dto.getSlug())
                .orElseThrow(() -> new RuntimeException("Lưu thất bại"));
            
            // Trả về JSON cho Javascript tự động nạp vào Select box
            Map<String, Object> response = new HashMap<>();
            response.put("id", savedBrand.getId());
            response.put("name", savedBrand.getName());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }
}