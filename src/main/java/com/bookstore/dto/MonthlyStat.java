package com.bookstore.dto;

import lombok.Data;

/**
 * DTO lưu trữ dữ liệu thống kê chi tiết cho từng tháng
 */
@Data
public class MonthlyStat {
    private int month;
    private long revenue;
    private long orderCount;
    private long productCount;
    private double percentage;
    private String note;
}
