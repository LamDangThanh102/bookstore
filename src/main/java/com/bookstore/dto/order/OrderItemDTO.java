package com.bookstore.dto.order;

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
public class OrderItemDTO {

	private Long id;
	private Long productId;
	private String productName;
	private String productImage;
	private Long variantId;
	private String variantName;
	private Long price;
	private Integer quantity;

	@Builder.Default
	private Long subtotal = 0L;
}