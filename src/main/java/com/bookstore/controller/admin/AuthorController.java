package com.bookstore.controller.admin;

import com.bookstore.dto.product.AuthorDTO;
import com.bookstore.service.AuthorService;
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

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/authors")
public class AuthorController {

    private final AuthorService authorService;

    @GetMapping
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("id").descending());
        Page<AuthorDTO> authorPage = authorService.getFilteredAuthors(keyword, pageable);
        model.addAttribute("authors", authorPage.getContent());
        model.addAttribute("authorPage", authorPage);
        model.addAttribute("activePage", "authors"); // Để Active menu Sidebar nếu bạn có
        return "admin/author/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("authorDTO", new AuthorDTO());
        return "admin/author/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("authorDTO", authorService.findById(id));
        return "admin/author/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("authorDTO") AuthorDTO dto, BindingResult result,
                       @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
                       RedirectAttributes rt) {
        if (result.hasErrors()) return "admin/author/form";
        try {
            authorService.saveAuthor(dto, avatarFile);
            rt.addFlashAttribute("success", "Lưu tác giả thành công!");
            return "redirect:/admin/authors";
        } catch (Exception e) {
            result.rejectValue("slug", "error.author", e.getMessage());
            return "admin/author/form";
        }
    }

    @PostMapping("/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("isActive", authorService.toggleStatus(id)));
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes rt) {
        try {
            authorService.delete(id);
            rt.addFlashAttribute("success", "Xóa tác giả thành công!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Lỗi xóa: " + e.getMessage());
        }
        return "redirect:/admin/authors";
    }
}