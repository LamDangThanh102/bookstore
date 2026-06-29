package com.bookstore.controller.advice;

import com.bookstore.entity.User;
import com.bookstore.service.SettingService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice("com.bookstore.controller.admin")
@RequiredArgsConstructor
public class GlobalAdminAdvice {

	private final SettingService settingService;
	
	@ModelAttribute("currentUser")
	public User getCurrentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()
				&& !authentication.getPrincipal().equals("anonymousUser")) {

			return (User) authentication.getPrincipal();
		}
		return null;
	}

	@ModelAttribute("shopName")
	public String getShopName() {
		return settingService.get("store_name");
	}
}