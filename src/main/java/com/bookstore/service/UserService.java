package com.bookstore.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookstore.dto.RegisterDTO;
import com.bookstore.dto.user.UserDTO;
import com.bookstore.entity.User;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final OrderRepository orderRepository;

	public boolean existsByEmail(String email) {
		return userRepository.existsByEmail(email);
	}

	public User register(RegisterDTO dto) {
		User user = User.builder().name(dto.getName()).email(dto.getEmail())
				.password(passwordEncoder.encode(dto.getPassword())).role(User.Role.CUSTOMER).build();
		return userRepository.save(user);
	}

	public Page<UserDTO> findAll(Pageable pageable) {
		return userRepository.findAll(pageable).map(this::toDTO);
	}

	public UserDTO findById(Long id) {
		User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy user!"));
		return toDTO(user);
	}

	@Transactional
	public void delete(Long id) {
		User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy user!"));
		userRepository.delete(user);
	}

	public Page<UserDTO> getFilteredUsers(String keyword, User.Role role, Boolean status, Pageable pageable) {
		if (keyword != null && keyword.trim().isEmpty()) {
			keyword = null;
		}
		return userRepository.searchAndFilterUsers(keyword, role, status, pageable).map(this::toDTO);
	}

	@Transactional
	public boolean toggleStatus(Long id) {
		User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy user!"));
		user.setIsActive(!user.getIsActive());
		userRepository.save(user);
		return user.getIsActive();
	}

	@Transactional
	public void saveUser(UserDTO dto) {
		if (dto.getId() == null) {
			if (userRepository.existsByEmail(dto.getEmail())) {
				throw new RuntimeException("Email này đã được sử dụng!");
			}
			User user = User.builder().name(dto.getName()).email(dto.getEmail())
					.password(passwordEncoder.encode(dto.getPassword())).role(dto.getRole())
					.isActive(dto.getIsActive() != null ? dto.getIsActive() : true).build();
			userRepository.save(user);
		} else {
			User user = userRepository.findById(dto.getId())
					.orElseThrow(() -> new RuntimeException("Không tìm thấy user!"));

			if (!user.getEmail().equals(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
				throw new RuntimeException("Email này đã được sử dụng!");
			}

			user.setName(dto.getName());
			user.setEmail(dto.getEmail());
			user.setRole(dto.getRole());
			user.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : false);

			if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
				user.setPassword(passwordEncoder.encode(dto.getPassword()));
			}
			userRepository.save(user);
		}
	}

	public UserDTO toDTO(User user) {
		java.util.List<com.bookstore.entity.Order> validOrders = orderRepository.findByUserOrderByCreatedAtDesc(user)
	            .stream()
	            .filter(o -> o.getOrderStatus() != null && !o.getOrderStatus().name().equals("CANCELLED"))
	            .toList();

	    int orderCount = validOrders.size();
	    long totalSpent = validOrders.stream().mapToLong(com.bookstore.entity.Order::getTotalAmount).sum();
		
		return UserDTO.builder()
				.id(user.getId())
				.name(user.getName())
				.email(user.getEmail())
				.role(user.getRole())
				.isActive(user.getIsActive()).emailVerifiedAt(user.getEmailVerifiedAt())
				.createdAt(user.getCreatedAt())
				.orderCount(orderCount)
				.totalSpent(totalSpent)
				.build();
	}

}
