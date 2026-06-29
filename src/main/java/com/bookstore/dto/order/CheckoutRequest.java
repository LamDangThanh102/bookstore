package com.bookstore.dto.order;

import lombok.Data;

@Data
public class CheckoutRequest {
    private String recipientName;
    private String recipientPhone;
    private String provinceCode;
    private String provinceName;
    private String districtCode;
    private String districtName;
    private String wardCode;
    private String wardName;
    private String streetAddress;
    private String note;
    private String shippingProvider;
    private String paymentMethod;
    private String couponCode;
}