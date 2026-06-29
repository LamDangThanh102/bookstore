package com.bookstore.controller.admin;

import java.util.HashMap;
import java.util.List;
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

import com.bookstore.dto.order.OrderDTO;
import com.bookstore.dto.user.UserDTO;
import com.bookstore.entity.User;
import com.bookstore.service.AddressService;
import com.bookstore.service.OrderService;
import com.bookstore.service.ReviewService;
import com.bookstore.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/users")
public class UserController {

	private final UserService userService;
	private final AddressService addressService;
	private final OrderService orderService;
	private final ReviewService reviewService;
	

	@GetMapping
	public String index(@RequestParam(required = false) String keyword, @RequestParam(required = false) User.Role role,
			@RequestParam(required = false) Boolean status, @RequestParam(defaultValue = "0") int page, Model model) {
		Pageable pageable = PageRequest.of(page, 10, Sort.by("createdAt").descending());

		Page<UserDTO> userPage = userService.getFilteredUsers(keyword, role, status, pageable);

		model.addAttribute("users", userPage.getContent());
		model.addAttribute("userPage", userPage);

		return "admin/user/index";
	}
	
	@GetMapping("/{id}")
	public String viewDetail(@PathVariable Long id, Model model, RedirectAttributes rt) {
		try {
			UserDTO userDTO = userService.findById(id);
			model.addAttribute("userDTO", userDTO);
			
			 List<OrderDTO> orders = orderService.findOrdersByUserId(id);
			 model.addAttribute("orders", orders);
			
			 model.addAttribute("addresses", addressService.findByUserId(id));
			 model.addAttribute("reviews", reviewService.findByUserId(id));

			return "admin/user/detail"; 
		} catch (Exception e) {
			rt.addFlashAttribute("error", "Lỗi: " + e.getMessage());
			return "redirect:/admin/users";
		}
	}

	@GetMapping("/create")
	public String create(Model model) {
		model.addAttribute("userDTO", new UserDTO());
		return "admin/user/form";
	}

	@GetMapping("/edit/{id}")
	public String edit(@PathVariable Long id, Model model, RedirectAttributes rt) {
		try {
			model.addAttribute("userDTO", userService.findById(id));
			return "admin/user/form";
		} catch (Exception e) {
			rt.addFlashAttribute("error", e.getMessage());
			return "redirect:/admin/users";
		}
	}

	@PostMapping("/save")
	public String save(@Valid @ModelAttribute("userDTO") UserDTO userDTO, BindingResult result, RedirectAttributes rt) {

		if (userDTO.getId() == null && (userDTO.getPassword() == null || userDTO.getPassword().trim().isEmpty())) {
			result.rejectValue("password", "error.userDTO", "Mật khẩu không được để trống khi tạo mới!");
		}

		if (result.hasErrors()) {
			return "admin/user/form";
		}

		try {
			userService.saveUser(userDTO);
			rt.addFlashAttribute("success", "Lưu thông tin tài khoản thành công!");
			return "redirect:/admin/users";
		} catch (Exception e) {
			result.rejectValue("email", "error.userDTO", e.getMessage());
			return "admin/user/form";
		}
	}

	@PostMapping("/toggle-status/{id}")
	@ResponseBody
	public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
		try {
			boolean isActive = userService.toggleStatus(id);

			Map<String, Object> response = new HashMap<>();
			response.put("isActive", isActive);
			return ResponseEntity.ok(response);

		} catch (Exception e) {
			return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
		}
	}

	@PostMapping("/delete/{id}")
	public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			userService.delete(id);
			redirectAttributes.addFlashAttribute("success", "Đã khóa/xóa tài khoản thành công!");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
		}
		return "redirect:/admin/users";
	}
}