package com.bookstore.security;

import com.bookstore.entity.User;
import com.bookstore.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoginSuccessListener implements ApplicationListener<AuthenticationSuccessEvent> {

    private final CartService cartService;

    @Override
    public void onApplicationEvent(AuthenticationSuccessEvent event) {
        Object principal = event.getAuthentication().getPrincipal();
        
        // Khi người dùng đăng nhập thành công, Spring Security sẽ ném event này.
        // Ta hứng lấy Entity User vừa đăng nhập và trộn giỏ hàng từ Session vào CSDL.
        if (principal instanceof User) {
            User user = (User) principal;
            cartService.mergeGuestCartToUser(user);
        }
    }
}