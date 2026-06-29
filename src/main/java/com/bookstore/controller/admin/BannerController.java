package com.bookstore.controller.admin;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookstore.entity.Banner;
import com.bookstore.repository.BannerRepository;
import com.bookstore.service.FileUploadService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/banners")
@RequiredArgsConstructor
public class BannerController {

    private final BannerRepository bannerRepository;
    private final FileUploadService fileUploadService;

    @GetMapping
    public String index(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Banner> bannerPage = bannerRepository.findAll(PageRequest.of(page, 10, Sort.by("displayOrder").ascending()));
        model.addAttribute("banners", bannerPage.getContent());
        model.addAttribute("bannerPage", bannerPage);
        return "admin/banner/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("banner", new Banner());
        return "admin/banner/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("banner", bannerRepository.findById(id).orElseThrow());
        return "admin/banner/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("banner") Banner banner, 
                       @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                       RedirectAttributes rt) {
        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                String imageUrl = fileUploadService.upload(imageFile, "banners");
                banner.setImageUrl(imageUrl);
            }
            if(banner.getIsActive() == null) banner.setIsActive(true);
            bannerRepository.save(banner);
            rt.addFlashAttribute("success", "Lưu Banner thành công!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/banners";
    }

    @PostMapping("/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        Banner banner = bannerRepository.findById(id).orElseThrow();
        banner.setIsActive(!banner.getIsActive());
        bannerRepository.save(banner);
        return ResponseEntity.ok(Map.of("isActive", banner.getIsActive()));
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes rt) {
        bannerRepository.deleteById(id);
        rt.addFlashAttribute("success", "Xóa Banner thành công!");
        return "redirect:/admin/banners";
    }
}