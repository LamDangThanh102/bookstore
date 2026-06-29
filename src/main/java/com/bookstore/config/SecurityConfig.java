package com.bookstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.bookstore.service.CustomUserDetailsService;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
	
	private final CustomUserDetailsService userDetailsService;

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.ignoringRequestMatchers("/admin/products/**"))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/", "/login", "/register", "/forgot-password", "/css/**", "/js/**", "/images/**", "/uploads/**",
								"/products/**", "/product/**", "/cart/**", "/api/search/**", "/error/**")
						.permitAll()
						// Chỉ ADMIN mới vào được
						.requestMatchers("/admin/**").hasRole("ADMIN")
						// Chỉ CUSTOMER mới vào được
						.requestMatchers("/customer/**").hasRole("CUSTOMER")
						// Còn lại phải đăng nhập
						.anyRequest().authenticated())
				.formLogin(form -> form.loginPage("/login")
						.loginProcessingUrl("/login")
						.successHandler((request, response, authentication) -> {
							var authorities = authentication.getAuthorities();
							String role = authorities.iterator().next().getAuthority();
							if (role.equals("ROLE_ADMIN") || role.equals("ADMIN")) {
								response.sendRedirect("/admin/dashboard");
							} else {
								response.sendRedirect("/");
							}
						}).failureUrl("/login?error=true").permitAll())
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login").permitAll())
				.exceptionHandling(exception -> exception.accessDeniedPage("/error/403"));

		return http.build();
	}
}