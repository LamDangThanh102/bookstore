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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookstore.dto.review.ReviewDTO;
import com.bookstore.entity.Setting;
import com.bookstore.repository.SettingRepository;
import com.bookstore.service.ReviewService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final SettingRepository settingRepository;

    @GetMapping
    public String index(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) Boolean status,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Pageable pageable = PageRequest.of(page, 10, Sort.by("createdAt").descending());
        Page<ReviewDTO> reviewPage = reviewService.getFilteredReviews(keyword, rating, status, pageable);

        model.addAttribute("reviews", reviewPage.getContent());
        model.addAttribute("reviewPage", reviewPage);
        model.addAttribute("activePage", "reviews"); 
        
        String badWords = settingRepository.findByKeyName("bad_words")
                .map(Setting::getValue)
                .orElse("dm, vcl, cc, lừa đảo, rác rưởi"); 
        model.addAttribute("badWords", badWords);

        return "admin/review/index";
    }

    @PostMapping("/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        try {
            boolean isApproved = reviewService.toggleApproval(id);
            Map<String, Object> response = new HashMap<>();
            response.put("isApproved", isApproved);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }
    
    @PostMapping("/settings/bad-words")
    @ResponseBody
    public ResponseEntity<?> saveBadWords(@RequestBody Map<String, String> payload) {
        try {
            String words = payload.get("words");
            
            Setting setting = settingRepository.findByKeyName("bad_words")
                    .orElse(Setting.builder()
                            .groupName("system")
                            .keyName("bad_words")
                            .build());
                            
            setting.setValue(words);
            settingRepository.save(setting);
            
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteReview(@PathVariable Long id, RedirectAttributes rt) {
        try {
            reviewService.delete(id);
            rt.addFlashAttribute("success", "Đã xóa đánh giá vi phạm thành công!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Không thể xóa: " + e.getMessage());
        }
        return "redirect:/admin/reviews";
    }
}