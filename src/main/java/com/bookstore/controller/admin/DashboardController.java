package com.bookstore.controller.admin;

import com.bookstore.entity.Order;
import com.bookstore.entity.Product;
import com.bookstore.repository.OrderItemRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.ProductRepository;
import com.bookstore.repository.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @GetMapping({"/admin", "/admin/dashboard"})
    public String dashboard(@RequestParam(required = false, defaultValue = "thisMonth") String timeRange, Model model) {
        
        LocalDate today = LocalDate.now();
        LocalDateTime startDate;
        LocalDateTime endDate = today.atTime(23, 59, 59);
        
        LocalDateTime prevStartDate;
        LocalDateTime prevEndDate;

        if ("today".equals(timeRange)) {
            startDate = today.atStartOfDay();
            prevStartDate = startDate.minusDays(1);
            prevEndDate = endDate.minusDays(1);
        } else if ("7days".equals(timeRange)) {
            startDate = today.minusDays(6).atStartOfDay();
            prevStartDate = startDate.minusDays(7);
            prevEndDate = endDate.minusDays(7);
        } else {
            startDate = YearMonth.now().atDay(1).atStartOfDay();
            YearMonth prevMonth = YearMonth.from(startDate).minusMonths(1);
            prevStartDate = prevMonth.atDay(1).atStartOfDay();
            prevEndDate = prevMonth.atEndOfMonth().atTime(23, 59, 59);
        }

        Long currentRevenue = orderRepository.sumRevenueByDateRange(startDate, endDate);
        Long prevRevenue = orderRepository.sumRevenueByDateRange(prevStartDate, prevEndDate);
        
        long actualCurrRev = currentRevenue != null ? currentRevenue : 0L;
        long actualPrevRev = prevRevenue != null ? prevRevenue : 0L;
        
        double growthRate = 0.0;
        if (actualPrevRev > 0) {
            growthRate = ((double) (actualCurrRev - actualPrevRev) / actualPrevRev) * 100;
        } else if (actualCurrRev > 0) {
            growthRate = 100.0;
        }
        
        model.addAttribute("monthlyRevenue", actualCurrRev);
        model.addAttribute("growthRate", Math.round(growthRate * 10.0) / 10.0);
        model.addAttribute("timeRange", timeRange);

        List<Order> allOrders = orderRepository.findAll();
        long pendingOrders = allOrders.stream().filter(o -> o.getOrderStatus() == Order.OrderStatus.PENDING).count();
        
        model.addAttribute("totalOrders", allOrders.size());
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("totalUsers", userRepository.count());

        long lowStockCount = productRepository.findAll().stream().filter(p -> {
            int totalStock = p.getInventories() != null ? 
                p.getInventories().stream().mapToInt(inv -> inv.getQuantityAvailable() != null ? inv.getQuantityAvailable() : 0).sum() : 0;
            return totalStock < 10;
        }).count();
        model.addAttribute("lowStockCount", lowStockCount); 

        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();
        
        if ("today".equals(timeRange)) {
            for (int i = 0; i < 24; i += 4) {
                labels.add(i + "h-" + (i + 4) + "h");
                Long rev = orderRepository.sumRevenueByDateRange(today.atTime(i, 0), today.atTime(i + 3, 59, 59));
                data.add(rev != null ? rev : 0L);
            }
        } else if ("7days".equals(timeRange)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
            for (int i = 6; i >= 0; i--) {
                LocalDate date = today.minusDays(i);
                labels.add(date.format(formatter)); 
                Long rev = orderRepository.sumRevenueByDateRange(date.atStartOfDay(), date.atTime(23, 59, 59));
                data.add(rev != null ? rev : 0L);
            }
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
            for (int i = 1; i <= today.getDayOfMonth(); i++) {
                LocalDate date = today.withDayOfMonth(i);
                labels.add(date.format(formatter));
                Long rev = orderRepository.sumRevenueByDateRange(date.atStartOfDay(), date.atTime(23, 59, 59));
                data.add(rev != null ? rev : 0L);
            }
        }
        
        model.addAttribute("chartLabels", labels);
        model.addAttribute("chartData", data);

        List<Object[]> topSellingData = orderItemRepository.findTopSellingProducts(startDate, endDate, PageRequest.of(0, 4));
        List<Product> realBestSellers = new ArrayList<>();
        
        for (Object[] row : topSellingData) {
            Product p = (Product) row[0];
            Long soldQty = (Long) row[1];
            p.setSoldCount(soldQty.intValue());
            realBestSellers.add(p);
        }
            
        model.addAttribute("bestSellers", realBestSellers);

        List<Order> recentOrders = orderRepository.findAll(
                PageRequest.of(0, 5, Sort.by("createdAt").descending())
        ).getContent();
        model.addAttribute("recentOrders", recentOrders);

        model.addAttribute("activePage", "dashboard");

        return "admin/dashboard";
    }

    @GetMapping("/admin/reports")
    public String reports(@RequestParam(required = false) Integer year, Model model) {
        
        // 1. Xác định Năm cần xem báo cáo (Mặc định là năm nay)
        int currentYear = (year != null) ? year : LocalDate.now().getYear();
        int previousYear = currentYear - 1;
        
        List<String> monthLabels = new ArrayList<>();
        List<Long> monthData = new ArrayList<>();
        
        long totalYearlyRevenue = 0L;
        long maxMonthRevenue = 0L;
        int bestMonth = 1;
        
        // 2. Lấy dữ liệu của 12 tháng trong năm
        for (int i = 1; i <= 12; i++) {
            monthLabels.add("Tháng " + i);
            
            YearMonth yearMonth = YearMonth.of(currentYear, i);
            LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
            LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);
            
            Long revenue = orderRepository.sumRevenueByDateRange(startOfMonth, endOfMonth);
            long actualRevenue = (revenue != null) ? revenue : 0L;
            
            monthData.add(actualRevenue);
            totalYearlyRevenue += actualRevenue;
            
            // Tìm tháng cao điểm nhất
            if (actualRevenue > maxMonthRevenue) {
                maxMonthRevenue = actualRevenue;
                bestMonth = i;
            }
        }
        
        // 3. Tính toán Tăng trưởng so với năm ngoái
        LocalDateTime startOfPrevYear = YearMonth.of(previousYear, 1).atDay(1).atStartOfDay();
        LocalDateTime endOfPrevYear = YearMonth.of(previousYear, 12).atEndOfMonth().atTime(23, 59, 59);
        Long prevYearRev = orderRepository.sumRevenueByDateRange(startOfPrevYear, endOfPrevYear);
        long actualPrevYearRev = (prevYearRev != null) ? prevYearRev : 0L;

        double growthRate = 0.0;
        if (actualPrevYearRev > 0) {
            growthRate = ((double) (totalYearlyRevenue - actualPrevYearRev) / actualPrevYearRev) * 100;
        } else if (totalYearlyRevenue > 0) {
            growthRate = 100.0; // Năm ngoái 0đ, năm nay có tiền -> Tăng 100%
        }
        
        model.addAttribute("reportMonthLabels", monthLabels);
        model.addAttribute("reportMonthData", monthData);
        model.addAttribute("currentYear", currentYear);
        model.addAttribute("totalYearlyRevenue", totalYearlyRevenue);
        model.addAttribute("bestMonth", bestMonth);
        model.addAttribute("growthRate", Math.round(growthRate * 10.0) / 10.0);
        
        model.addAttribute("activePage", "reports");

        return "admin/report/index";
    }

    // ==========================================
    // API XUẤT BÁO CÁO RA FILE CSV (CHUẨN DOANH NGHIỆP)
    // ==========================================
    @GetMapping("/admin/reports/export")
    public void exportReportToCsv(@RequestParam(required = false) Integer year, HttpServletResponse response) throws IOException {
        int currentYear = (year != null) ? year : LocalDate.now().getYear();
        int previousYear = currentYear - 1;

        // Thiết lập Header để trình duyệt tải file
        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=Bao_Cao_Doanh_Thu_FahasaTech_" + currentYear + ".csv";
        response.setHeader(headerKey, headerValue);

        // Ghi BOM (Byte Order Mark) để MS Excel đọc tiếng Việt có dấu chuẩn 100%
        response.getOutputStream().write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8));
        
        // --- BƯỚC 1: TRUY VẤN DỮ LIỆU ---
        long[] monthlyRevenues = new long[12];
        long totalYearlyRevenue = 0L;
        long maxRevenue = 0L;
        int bestMonth = 1;

        for (int i = 1; i <= 12; i++) {
            YearMonth yearMonth = YearMonth.of(currentYear, i);
            LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
            LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);

            Long revenue = orderRepository.sumRevenueByDateRange(startOfMonth, endOfMonth);
            long actualRevenue = (revenue != null) ? revenue : 0L;
            
            monthlyRevenues[i - 1] = actualRevenue;
            totalYearlyRevenue += actualRevenue;

            if (actualRevenue > maxRevenue) {
                maxRevenue = actualRevenue;
                bestMonth = i;
            }
        }

        // Truy vấn dữ liệu năm ngoái để lấy % tăng trưởng
        LocalDateTime startOfPrevYear = YearMonth.of(previousYear, 1).atDay(1).atStartOfDay();
        LocalDateTime endOfPrevYear = YearMonth.of(previousYear, 12).atEndOfMonth().atTime(23, 59, 59);
        Long prevYearRev = orderRepository.sumRevenueByDateRange(startOfPrevYear, endOfPrevYear);
        long actualPrevYearRev = (prevYearRev != null) ? prevYearRev : 0L;

        double growthRate = 0.0;
        if (actualPrevYearRev > 0) {
            growthRate = ((double) (totalYearlyRevenue - actualPrevYearRev) / actualPrevYearRev) * 100;
        } else if (totalYearlyRevenue > 0) {
            growthRate = 100.0;
        }

        // --- BƯỚC 2: TIẾN HÀNH GHI FILE CSV VỚI LAYOUT CHUYÊN NGHIỆP ---
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        // Block 1: Header Báo Cáo
        writer.println("HỆ THỐNG NHÀ SÁCH TRỰC TUYẾN FAHASA TECH,,,,");
        writer.println("BÁO CÁO KẾT QUẢ KINH DOANH NĂM " + currentYear + ",,,,");
        writer.println("Ngày lập báo cáo:," + LocalDateTime.now().format(dtf) + ",,,");
        writer.println("Người xuất:," + "Quản trị viên (Admin)" + ",,,");
        writer.println(",,,,"); // Dòng trống cách điệu
        
        // Block 2: Tiêu đề Cột
        writer.println("STT,Thời gian,Doanh thu (VNĐ),Tỷ trọng (%),Ghi chú");

        // Block 3: Dữ liệu chi tiết từng tháng
        for (int i = 1; i <= 12; i++) {
            long rev = monthlyRevenues[i - 1];
            
            // Tính tỷ trọng % của tháng đó so với cả năm
            double percentage = (totalYearlyRevenue > 0) ? ((double) rev / totalYearlyRevenue) * 100 : 0.0;
            // Dùng Locale.US để đảm bảo dấu thập phân là dấu chấm, không làm gãy cấu trúc CSV
            String strPercentage = String.format(Locale.US, "%.2f%%", percentage); 
            
            String note = (i == bestMonth && rev > 0) ? "Tháng cao điểm nhất" : "";
            
            writer.println(i + ",Tháng " + i + "," + rev + "," + strPercentage + "," + note);
        }

        writer.println(",,,,"); // Dòng trống cách điệu
        
        // Block 4: Khối Tổng Kết
        writer.println("TỔNG KẾT NĂM " + currentYear + ",,,,");
        writer.println("Tổng doanh thu:," + totalYearlyRevenue + ",VNĐ,,");
        writer.println("Trung bình/tháng:," + (totalYearlyRevenue / 12) + ",VNĐ,,");
        writer.println("Doanh thu năm " + previousYear + ":," + actualPrevYearRev + ",VNĐ,,");
        
        String growthText = growthRate > 0 ? "+" : "";
        writer.println("Tỷ lệ tăng trưởng:," + growthText + String.format(Locale.US, "%.2f%%", growthRate) + ",,,");
        
        // Xả luồng và đóng file
        writer.flush();
        writer.close();
    }
}