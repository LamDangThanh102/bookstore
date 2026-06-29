package com.bookstore.controller.admin;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.bookstore.entity.Payment;
import com.bookstore.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;



@Controller
@RequestMapping("/admin/payments")
@RequiredArgsConstructor
public class PaymentController {

	private final PaymentRepository paymentRepository;

	@GetMapping
	public String index(@RequestParam(defaultValue = "0") int page, Model model) {
		Page<Payment> paymentPage = paymentRepository
				.findAll(PageRequest.of(page, 15, Sort.by("createdAt").descending()));
		model.addAttribute("payments", paymentPage.getContent());
		model.addAttribute("paymentPage", paymentPage);
		return "admin/payment/index";
	}
}