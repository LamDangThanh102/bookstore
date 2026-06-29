package com.bookstore.dto.order;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.bookstore.entity.Order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {

	private Long id;
	private Long userId;
	private String userName;

	@NotBlank(message = "Tên người nhận không được để trống!")
	private String recipientName;

	@NotBlank(message = "Số điện thoại không được để trống!")
	@Pattern(regexp = "^[0-9]{10,11}$", message = "Số điện thoại không hợp lệ!")
	private String recipientPhone;

	@NotBlank(message = "Vui lòng chọn tỉnh/thành!")
	private String provinceCode;
	private String provinceName;

	@NotBlank(message = "Vui lòng chọn quận/huyện!")
	private String districtCode;
	private String districtName;

	@NotBlank(message = "Vui lòng chọn phường/xã!")
	private String wardCode;
	private String wardName;

	@NotBlank(message = "Địa chỉ không được để trống!")
	private String streetAddress;

	private Long subtotal;
	private Long discountAmount;
	private Long shippingFee;
	private Long totalAmount;

	@NotNull(message = "Vui lòng chọn phương thức thanh toán!")
	private Order.PaymentMethod paymentMethod;

	@Builder.Default
	private Order.PaymentStatus paymentStatus = Order.PaymentStatus.PENDING;

	@Builder.Default
	private Order.OrderStatus orderStatus = Order.OrderStatus.PENDING;

	private String couponCode;
	private String note;
	private LocalDateTime createdAt;
	
	private Integer itemsCount;

	@Builder.Default
	private List<OrderItemDTO> items = new ArrayList<>();

	// Helper
	public String getFullAddress() {
		return streetAddress + ", " + wardName + ", " + districtName + ", " + provinceName;
	}
}