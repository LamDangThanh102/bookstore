package com.bookstore.dto.user;

import lombok.Data;

@Data
public class AddressDTO {
    private Long id;
    private String recipientName;
    private String recipientPhone;
    private String provinceCode;
    private String provinceName;
    private String districtCode;
    private String districtName;
    private String wardCode;
    private String wardName;
    private String streetAddress;
    private Boolean isDefault;
}