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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookstore.dto.coupon.CouponDTO;
import com.bookstore.service.CouponService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/coupons")
public class CouponController {

    private final CouponService couponService;

    @GetMapping
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) Boolean status,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("id").descending());
        Page<CouponDTO> couponPage = couponService.getFilteredCoupons(keyword, status, pageable);
        
        model.addAttribute("coupons", couponPage.getContent());
        model.addAttribute("couponPage", couponPage);
        model.addAttribute("activePage", "coupons"); // Dành cho Sidebar
        
        return "admin/coupon/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("couponDTO", new CouponDTO());
        model.addAttribute("activePage", "coupons");
        return "admin/coupon/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes rt) {
        try {
            model.addAttribute("couponDTO", couponService.findById(id));
            model.addAttribute("activePage", "coupons");
            return "admin/coupon/form";
        } catch (Exception e) {
            rt.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/coupons";
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("couponDTO") CouponDTO dto,
                       BindingResult result,
                       RedirectAttributes rt) {
        if (result.hasErrors()) {
            return "admin/coupon/form";
        }
        try {
            couponService.saveCoupon(dto);
            rt.addFlashAttribute("success", "Lưu mã giảm giá thành công!");
            return "redirect:/admin/coupons";
        } catch (Exception e) {
            result.rejectValue("code", "error.couponDTO", e.getMessage());
            return "admin/coupon/form";
        }
    }

    @PostMapping("/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        try {
            boolean isActive = couponService.toggleStatus(id);
            Map<String, Object> response = new HashMap<>();
            response.put("isActive", isActive);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteCoupon(@PathVariable Long id, RedirectAttributes rt) {
        try {
            couponService.delete(id);
            rt.addFlashAttribute("success", "Đã xóa mã giảm giá!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Không thể xóa: " + e.getMessage());
        }
        return "redirect:/admin/coupons";
    }
}