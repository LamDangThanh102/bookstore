//package com.bookstore.dto.cart;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import lombok.AllArgsConstructor;
//import lombok.Builder;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//import lombok.Setter;
//
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class CartDTO {
//
//	private Long id;
//
//	@Builder.Default
//	private List<CartItemDTO> items = new ArrayList<>();
//
//	// Helper
//	public int getTotalQuantity() {
//		return items.stream().mapToInt(CartItemDTO::getQuantity).sum();
//	}
//
//	public long getTotalPrice() {
//		return items.stream().mapToLong(CartItemDTO::getSubtotal).sum();
//	}
//}

package com.bookstore.dto.cart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    @Builder.Default
    private List<CartItemDTO> items = new ArrayList<>();
    private Long totalAmount;
    private Integer totalQuantity;
}