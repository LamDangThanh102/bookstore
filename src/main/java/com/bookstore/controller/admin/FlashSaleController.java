package com.bookstore.controller.admin;

import com.bookstore.dto.marketing.FlashSaleDTO;
import com.bookstore.entity.Product;
import com.bookstore.repository.ProductRepository;
import com.bookstore.service.FlashSaleService;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/flash-sales")
public class FlashSaleController {

    private final FlashSaleService flashSaleService;
    private final ProductRepository productRepository; 

    @GetMapping
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String status,
                        @RequestParam(defaultValue = "0") int page, 
                        Model model) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("id").descending());
        Page<FlashSaleDTO> fsPage = flashSaleService.getFiltered(keyword, status, pageable);
        
        model.addAttribute("flashSales", fsPage.getContent());
        model.addAttribute("fsPage", fsPage);
        model.addAttribute("activePage", "flash-sales");
        
        return "admin/flashsale/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("flashSaleDTO", new FlashSaleDTO());
        // Đẩy danh sách Sản phẩm đang ACTIVE sang View để Javascript dựng <select>
        List<Product> products = productRepository.findAll(); 
        model.addAttribute("products", products);
        model.addAttribute("activePage", "flash-sales");
        return "admin/flashsale/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("flashSaleDTO", flashSaleService.findById(id));
        List<Product> products = productRepository.findAll(); 
        model.addAttribute("products", products);
        model.addAttribute("activePage", "flash-sales");
        return "admin/flashsale/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("flashSaleDTO") FlashSaleDTO dto,
                       BindingResult result,
                       @RequestParam(value = "bannerFile", required = false) MultipartFile bannerFile,
                       Model model, RedirectAttributes rt) {
        if (result.hasErrors()) {
            model.addAttribute("products", productRepository.findAll());
            return "admin/flashsale/form";
        }
        try {
            flashSaleService.save(dto, bannerFile);
            rt.addFlashAttribute("success", "Lưu chiến dịch Flash Sale thành công!");
            return "redirect:/admin/flash-sales";
        } catch (Exception e) {
            model.addAttribute("products", productRepository.findAll());
            result.rejectValue("name", "error.flashSaleDTO", e.getMessage());
            return "admin/flashsale/form";
        }
    }

    @PostMapping("/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("isActive", flashSaleService.toggleStatus(id)));
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes rt) {
        flashSaleService.delete(id);
        rt.addFlashAttribute("success", "Đã xóa Flash Sale!");
        return "redirect:/admin/flash-sales";
    }
}