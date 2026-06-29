package com.bookstore.controller.admin;

import com.bookstore.dto.inventory.PurchaseOrderDTO;
import com.bookstore.repository.ProductRepository;
import com.bookstore.repository.SupplierRepository;
import com.bookstore.repository.WarehouseRepository;
import com.bookstore.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;

    @GetMapping
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String status,
                        @RequestParam(required = false) Long warehouseId,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("id").descending());
        Page<PurchaseOrderDTO> poPage = purchaseOrderService.getFiltered(keyword, status, warehouseId, pageable);
        
        model.addAttribute("purchaseOrders", poPage.getContent());
        model.addAttribute("poPage", poPage);
        model.addAttribute("warehouses", warehouseRepository.findAll());
        model.addAttribute("activePage", "purchase-orders");
        return "admin/purchase-order/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("purchaseOrderDTO", new PurchaseOrderDTO());
        loadFormData(model);
        return "admin/purchase-order/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("purchaseOrderDTO", purchaseOrderService.findById(id));
        loadFormData(model);
        return "admin/purchase-order/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("purchaseOrderDTO") PurchaseOrderDTO dto, RedirectAttributes rt) {
        try {
            purchaseOrderService.save(dto);
            rt.addFlashAttribute("success", "Thao tác trên Phiếu nhập kho thành công!");
            return "redirect:/admin/purchase-orders";
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/purchase-orders";
        }
    }

    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id, RedirectAttributes rt) {
        try {
            purchaseOrderService.cancel(id);
            rt.addFlashAttribute("success", "Đã hủy phiếu nhập!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/purchase-orders";
    }

    private void loadFormData(Model model) {
        // Đẩy danh sách Kho, NCC, Sản phẩm ra cho Giao diện tạo Form Select Option
        model.addAttribute("suppliers", supplierRepository.findAll());
        model.addAttribute("warehouses", warehouseRepository.findAll());
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("activePage", "purchase-orders");
    }
}