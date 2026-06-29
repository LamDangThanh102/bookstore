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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookstore.dto.inventory.InventoryDTO;
import com.bookstore.repository.ProductRepository;
import com.bookstore.repository.WarehouseRepository;
import com.bookstore.service.InventoryService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/inventories")
public class InventoryController {

    private final InventoryService inventoryService;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;

    @GetMapping
    public String index(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        
        Pageable pageable = PageRequest.of(page, 15, Sort.by("id").descending());
        Page<InventoryDTO> inventoryPage = inventoryService.getFilteredInventories(keyword, warehouseId, pageable);
        
        model.addAttribute("inventories", inventoryPage.getContent());
        model.addAttribute("inventoryPage", inventoryPage);
        // Load danh sách kho đang hoạt động để làm bộ lọc
        model.addAttribute("warehouses", warehouseRepository.findAll()); 
        // BỔ SUNG: Load danh sách sản phẩm để hiện trong Modal Nhập Kho
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("activePage", "inventories"); 
        
        return "admin/inventory/index";
    }

    // ==========================================
    // BỔ SUNG: CÁC HÀM XỬ LÝ FORM THÊM/SỬA TỒN KHO
    // ==========================================
    
    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("inventoryDTO", new InventoryDTO());
        model.addAttribute("warehouses", warehouseRepository.findAll());
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("activePage", "inventories");
        return "admin/inventory/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes rt) {
        try {
            model.addAttribute("inventoryDTO", inventoryService.findById(id));
            model.addAttribute("warehouses", warehouseRepository.findAll());
            model.addAttribute("products", productRepository.findAll());
            model.addAttribute("activePage", "inventories");
            return "admin/inventory/form";
        } catch (Exception e) {
            rt.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/inventories";
        }
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("inventoryDTO") InventoryDTO dto, RedirectAttributes rt) {
        try {
            inventoryService.save(dto);
            rt.addFlashAttribute("success", "Cập nhật số lượng tồn kho thành công!");
            return "redirect:/admin/inventories";
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return dto.getId() == null ? "redirect:/admin/inventories/create" : "redirect:/admin/inventories/edit/" + dto.getId();
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes rt) {
        try {
            inventoryService.delete(id);
            rt.addFlashAttribute("success", "Đã xóa bản ghi tồn kho khỏi hệ thống!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Không thể xóa: " + e.getMessage());
        }
        return "redirect:/admin/inventories";
    }

    // API dùng cho Modal "Điều chỉnh tồn kho" (AJAX)
    @PostMapping("/quick-update")
    @ResponseBody
    public ResponseEntity<?> quickUpdate(@RequestBody Map<String, Object> payload) {
        try {
            Long id = Long.valueOf(payload.get("id").toString());
            Integer qty = Integer.valueOf(payload.get("quantity").toString());
            
            // Nếu bạn không dùng hàm quickUpdateStock nữa thì có thể bỏ qua hàm này
            inventoryService.quickUpdateStock(id, qty);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Cập nhật tồn kho thành công!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/import")
    @ResponseBody
    public ResponseEntity<?> importStock(@RequestBody Map<String, Object> payload) {
        try {
            Long warehouseId = Long.valueOf(payload.get("warehouseId").toString());
            Long productId = Long.valueOf(payload.get("productId").toString());
            Integer qty = Integer.valueOf(payload.get("quantity").toString());
            
            inventoryService.importStock(warehouseId, productId, qty);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Nhập kho thành công!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}