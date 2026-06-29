package com.bookstore.controller.admin;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookstore.entity.Notification;
import com.bookstore.entity.User;
import com.bookstore.repository.NotificationRepository;
import com.bookstore.repository.UserRepository;

import lombok.RequiredArgsConstructor;


@Controller
@RequestMapping("/admin/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @GetMapping
    public String index(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Notification> notifPage = notificationRepository.findAll(PageRequest.of(page, 15, Sort.by("createdAt").descending()));
        model.addAttribute("notifications", notifPage.getContent());
        model.addAttribute("notifPage", notifPage);
        return "admin/notification/index";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("notification", new Notification());
        model.addAttribute("users", userRepository.findAll()); // Dùng để chọn User gửi
        return "admin/notification/form";
    }

    @PostMapping("/send")
    public String send(@ModelAttribute("notification") Notification notification, 
                       @RequestParam("userIdStr") String userIdStr, 
                       RedirectAttributes rt) {
        try {
            if(userIdStr.equals("ALL")) {
                // Gửi cho tất cả mọi người
                List<User> allUsers = userRepository.findAll();
                for (User u : allUsers) {
                    Notification n = Notification.builder()
                            .user(u).title(notification.getTitle())
                            .message(notification.getMessage()).type(notification.getType())
                            .isRead(false).build();
                    notificationRepository.save(n);
                }
                rt.addFlashAttribute("success", "Đã gửi thông báo đến toàn bộ người dùng!");
            } else {
                // Gửi cho 1 người
                User user = userRepository.findById(Long.valueOf(userIdStr)).orElseThrow();
                notification.setUser(user);
                notification.setIsRead(false);
                notificationRepository.save(notification);
                rt.addFlashAttribute("success", "Đã gửi thông báo cho " + user.getEmail());
            }
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/notifications";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes rt) {
        notificationRepository.deleteById(id);
        rt.addFlashAttribute("success", "Xóa thông báo thành công!");
        return "redirect:/admin/notifications";
    }
}