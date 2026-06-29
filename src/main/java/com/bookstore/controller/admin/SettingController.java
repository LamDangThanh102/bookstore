package com.bookstore.controller.admin;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookstore.service.FileUploadService;
import com.bookstore.service.SettingService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/settings")
@RequiredArgsConstructor
public class SettingController {

    private final SettingService    settingService;
    private final FileUploadService fileUploadService;

    // ── GET — hiện form với tab active ────────────────────────
    @GetMapping
    public String index(@RequestParam(defaultValue = "general") String tab,
                        Model model) {
        model.addAttribute("settings", settingService.getAll());
        model.addAttribute("tab", tab);
        return "admin/settings";
    }

    // ── POST: Tab 1 — Thông tin cửa hàng ─────────────────────
    @PostMapping("/general")
    public String saveGeneral(
            @RequestParam Map<String, String> params,
            @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
            RedirectAttributes ra) {
        try {
            Map<String, String> data = filterKeys(params,
                    "store_name", "store_email", "store_phone",
                    "store_address", "store_description",
                    "social_facebook", "social_zalo", "social_instagram");

            if (!isEmpty(logoFile)) {
                data.put("store_logo", fileUploadService.upload(logoFile, "settings"));
            }

            settingService.saveAll(data);
            ra.addFlashAttribute("success", "Đã lưu thông tin cửa hàng!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/settings?tab=general";
    }

    // ── POST: Tab 2 — Vận chuyển ──────────────────────────────
    @PostMapping("/shipping")
    public String saveShipping(@RequestParam Map<String, String> params,
                               RedirectAttributes ra) {
        try {
            settingService.saveAll(filterKeys(params,
                    "shipping_fee_default", "shipping_free_from",
                    "shipping_provider", "shipping_days_min",
                    "shipping_days_max", "shipping_note"));
            ra.addFlashAttribute("success", "Đã lưu cài đặt vận chuyển!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/settings?tab=shipping";
    }

    // ── POST: Tab 3 — Thanh toán ──────────────────────────────
    @PostMapping("/payment")
    public String savePayment(
            @RequestParam Map<String, String> params,
            @RequestParam(value = "bankQrFile", required = false) MultipartFile bankQrFile,
            RedirectAttributes ra) {
        try {
            // Checkbox: nếu không gửi lên → = "0"
            Map<String, String> data = filterKeys(params,
                    "payment_bank_number", "payment_bank_name",
                    "payment_bank_owner", "payment_bank_note");
            data.put("payment_cod_enabled",  params.getOrDefault("payment_cod_enabled",  "0"));
            data.put("payment_bank_enabled", params.getOrDefault("payment_bank_enabled", "0"));

            if (!isEmpty(bankQrFile)) {
                data.put("payment_bank_qr", fileUploadService.upload(bankQrFile, "settings"));
            }

            settingService.saveAll(data);
            ra.addFlashAttribute("success", "Đã lưu cài đặt thanh toán!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/settings?tab=payment";
    }

    // ── POST: Tab 4 — Email ───────────────────────────────────
    @PostMapping("/email")
    public String saveEmail(@RequestParam Map<String, String> params,
                            RedirectAttributes ra) {
        try {
            Map<String, String> data = filterKeys(params,
                    "mail_from_address", "mail_from_name");
            data.put("notify_order_confirmed", params.getOrDefault("notify_order_confirmed", "0"));
            data.put("notify_order_delivered", params.getOrDefault("notify_order_delivered", "0"));

            settingService.saveAll(data);
            ra.addFlashAttribute("success", "Đã lưu cài đặt email!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/settings?tab=email";
    }

    // ── POST: Tab 5 — SEO ─────────────────────────────────────
    @PostMapping("/seo")
    public String saveSeo(@RequestParam Map<String, String> params,
                          RedirectAttributes ra) {
        try {
            settingService.saveAll(filterKeys(params,
                    "seo_meta_title", "seo_meta_description",
                    "seo_google_analytics"));
            ra.addFlashAttribute("success", "Đã lưu cài đặt SEO!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/settings?tab=seo";
    }

    // ── HELPERS ───────────────────────────────────────────────
    private Map<String, String> filterKeys(Map<String, String> source, String... keys) {
        Map<String, String> result = new HashMap<>();
        for (String k : keys) {
            if (source.containsKey(k)) result.put(k, source.get(k));
        }
        return result;
    }

    private boolean isEmpty(MultipartFile file) {
        return file == null || file.isEmpty();
    }
}