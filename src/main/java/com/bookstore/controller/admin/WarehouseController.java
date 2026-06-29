package com.bookstore.controller.admin;

import com.bookstore.dto.inventory.WarehouseDTO;
import com.bookstore.service.WarehouseService;
import jakarta.validation.Valid;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    @GetMapping
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) Boolean status,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("id").descending());
        Page<WarehouseDTO> warehousePage = warehouseService.getFilteredWarehouses(keyword, status, pageable);
        
        model.addAttribute("warehouses", warehousePage.getContent());
        model.addAttribute("warehousePage", warehousePage);
        model.addAttribute("activePage", "warehouses");
        
        return "admin/warehouse/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("warehouseDTO", new WarehouseDTO());
        model.addAttribute("activePage", "warehouses");
        return "admin/warehouse/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes rt) {
        try {
            model.addAttribute("warehouseDTO", warehouseService.findById(id));
            model.addAttribute("activePage", "warehouses");
            return "admin/warehouse/form";
        } catch (Exception e) {
            rt.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/warehouses";
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("warehouseDTO") WarehouseDTO dto,
                       BindingResult result,
                       RedirectAttributes rt) {
        if (result.hasErrors()) {
            return "admin/warehouse/form";
        }
        try {
            warehouseService.saveWarehouse(dto);
            rt.addFlashAttribute("success", "Lưu thông tin Kho hàng thành công!");
            return "redirect:/admin/warehouses";
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
            return "admin/warehouse/form";
        }
    }

    @PostMapping("/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        try {
            boolean isActive = warehouseService.toggleStatus(id);
            Map<String, Object> response = new HashMap<>();
            response.put("isActive", isActive);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteWarehouse(@PathVariable Long id, RedirectAttributes rt) {
        try {
            warehouseService.delete(id);
            rt.addFlashAttribute("success", "Đã xóa kho hàng!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Không thể xóa kho đang chứa hàng hóa: " + e.getMessage());
        }
        return "redirect:/admin/warehouses";
    }
}