package com.bookstore.controller.admin;

import com.bookstore.entity.Supplier;
import com.bookstore.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) Boolean status,
                        @RequestParam(defaultValue = "0") int page, 
                        Model model) {
                        
        Page<Supplier> supplierPage = supplierService.getFilteredSuppliers(
            keyword, status, PageRequest.of(page, 10, Sort.by("id").descending())
        );
        
        model.addAttribute("suppliers", supplierPage.getContent());
        model.addAttribute("supplierPage", supplierPage);
        model.addAttribute("activePage", "suppliers");
        
        return "admin/supplier/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("supplier", new Supplier());
        model.addAttribute("activePage", "suppliers");
        return "admin/supplier/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("supplier", supplierService.findById(id));
        model.addAttribute("activePage", "suppliers");
        return "admin/supplier/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("supplier") Supplier supplier, RedirectAttributes rt) {
        try {
            supplierService.save(supplier);
            rt.addFlashAttribute("success", "Lưu Nhà cung cấp thành công!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/suppliers";
    }

    @PostMapping("/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        try {
            boolean isActive = supplierService.toggleStatus(id);
            return ResponseEntity.ok(Map.of("isActive", isActive));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes rt) {
        try {
            supplierService.delete(id);
            rt.addFlashAttribute("success", "Xóa Nhà cung cấp thành công!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Không thể xóa do Nhà cung cấp này đang có Phiếu nhập hàng!");
        }
        return "redirect:/admin/suppliers";
    }
}