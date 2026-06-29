package com.bookstore.controller.admin;

import java.util.List;
import java.util.Map;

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

import com.bookstore.dto.category.CategoryDTO;
import com.bookstore.entity.Category;
import com.bookstore.service.CategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class CategoryController {

	private final CategoryService categoryService;

	@GetMapping
	public String index(@RequestParam(name = "keyword", required = false) String keyword,
			@RequestParam(name = "status", required = false) Boolean status, Model model) {

		model.addAttribute("categories", categoryService.searchAndFilter(keyword, status));
		model.addAttribute("title", "Categories");
		return "admin/category/index";
	}

	@GetMapping("/create")
	public String create(Model model) {
		model.addAttribute("categoryDTO", new CategoryDTO());
		model.addAttribute("parentCategories", categoryService.findRootCategories());
		return "admin/category/form";
	}

	@PostMapping("/create")
	public String store(@Valid @ModelAttribute("categoryDTO") CategoryDTO dto, BindingResult result, Model model,
			RedirectAttributes redirectAttributes) {

		if (result.hasErrors()) {
			model.addAttribute("parentCategories", categoryService.findRootCategories());
			return "admin/category/form";
		}

		try {
			categoryService.create(dto);
			redirectAttributes.addFlashAttribute("success", "Lưu danh mục thành công!");
		} catch (RuntimeException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/admin/categories";
	}

	@GetMapping("edit/{id}")
	public String edit(@PathVariable Long id, Model model) {
		model.addAttribute("categoryDTO", categoryService.findById(id));
		model.addAttribute("parentCategories", categoryService.findRootCategories());
		return "admin/category/form";
	}

	@PostMapping("edit/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("categoryDTO") CategoryDTO dto,
			BindingResult result, Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			model.addAttribute("parentCategories", categoryService.findRootCategories());
			return "admin/category/form";
		}

		try {
			categoryService.update(id, dto);
			redirectAttributes.addFlashAttribute("success", "Cập nhật danh mục thành công!");
		} catch (RuntimeException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/admin/categories";
	}

	@PostMapping("delete/{id}")
	public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			categoryService.delete(id);
			redirectAttributes.addFlashAttribute("success", "Xóa danh mục thành công!");
		} catch (RuntimeException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/categories";
	}

	@PostMapping("/toggle-status/{id}")
	@ResponseBody
	public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
		try {
			boolean newStatus = categoryService.toggleStatus(id);

			return ResponseEntity.ok(Map.of("isActive", newStatus));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
		}
	}

	@GetMapping("/admin/categories/search")
	public String searchCategories(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
		List<Category> categories = categoryService.search(keyword);
		model.addAttribute("categories", categories);

		return "admin/category/index :: #category-table-body";
	}

}
