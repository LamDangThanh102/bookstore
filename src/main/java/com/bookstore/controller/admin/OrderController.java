package com.bookstore.controller.admin;

import com.bookstore.dto.order.OrderDTO;
import com.bookstore.entity.Order;
import com.bookstore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/orders")
public class OrderController {

    private final OrderService orderService;

    // ==========================================
    // 1. DANH SÁCH ĐƠN HÀNG
    // ==========================================
    @GetMapping
    public String index(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Order.OrderStatus status,
            @RequestParam(required = false) Order.PaymentMethod payment,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Pageable pageable = PageRequest.of(page, 10, Sort.by("createdAt").descending());
        Page<OrderDTO> orderPage = orderService.getFilteredOrders(keyword, status, payment, pageable);

        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("orderPage", orderPage);
        model.addAttribute("activePage", "orders");

        return "admin/order/index";
    }

    // ==========================================
    // 2. XEM CHI TIẾT ĐƠN HÀNG (HÀM BỊ THIẾU 1)
    // ==========================================
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes rt) {
        try {
            OrderDTO order = orderService.getOrderDetail(id);
            model.addAttribute("order", order);
            model.addAttribute("activePage", "orders");
            return "admin/order/detail"; // Trả về file detail.html
        } catch (Exception e) {
            rt.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/orders";
        }
    }

    // ==========================================
    // 3. CẬP NHẬT TRẠNG THÁI (HÀM BỊ THIẾU 2)
    // ==========================================
    @PostMapping("/{id}/update-status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam("status") Order.OrderStatus status,
                               RedirectAttributes rt) {
        try {
            orderService.updateOrderStatus(id, status);
            rt.addFlashAttribute("success", "Cập nhật trạng thái đơn hàng thành công!");
        } catch (Exception e) {
            rt.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        // Sau khi lưu xong, quay lại đúng trang chi tiết của đơn hàng đó
        return "redirect:/admin/orders/" + id;
    }

    // ==========================================
    // 4. XUẤT EXCEL
    // ==========================================
    @GetMapping("/export")
    public void exportToExcel(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Order.OrderStatus status,
            @RequestParam(required = false) Order.PaymentMethod payment,
            HttpServletResponse response) throws IOException {

        List<OrderDTO> orders = orderService.getAllFilteredOrders(keyword, status, payment);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=don_hang_fahasa_" + System.currentTimeMillis() + ".xlsx";
        response.setHeader(headerKey, headerValue);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Danh sách Đơn hàng");

        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"Mã ĐH", "Tên Khách Hàng", "Số Điện Thoại", "Tổng Tiền", "Thanh Toán", "Trạng Thái", "Ngày Đặt"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        int rowCount = 1;
        for (OrderDTO order : orders) {
            Row row = sheet.createRow(rowCount++);
            row.createCell(0).setCellValue(order.getId());
            row.createCell(1).setCellValue(order.getRecipientName());
            row.createCell(2).setCellValue(order.getRecipientPhone());
            row.createCell(3).setCellValue(order.getTotalAmount() != null ? order.getTotalAmount() : 0);
            row.createCell(4).setCellValue(order.getPaymentMethod() != null ? order.getPaymentMethod().name() : "");
            row.createCell(5).setCellValue(order.getOrderStatus() != null ? order.getOrderStatus().name() : "");
            row.createCell(6).setCellValue(order.getCreatedAt() != null ? order.getCreatedAt().format(formatter) : "");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}