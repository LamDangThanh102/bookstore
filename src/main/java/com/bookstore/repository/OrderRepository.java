package com.bookstore.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bookstore.entity.Order;
import com.bookstore.entity.User;

/**
 * Repository quản lý các thao tác truy xuất dữ liệu cho Đơn hàng (Order).
 * Cung cấp các phương thức tìm kiếm, lọc, phân trang và thống kê doanh thu.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Lấy danh sách toàn bộ đơn hàng của một Khách hàng, sắp xếp mới nhất lên đầu.
     *
     * @param user Đối tượng Khách hàng (User).
     * @return Danh sách Đơn hàng (List<Order>).
     */
    List<Order> findByUserOrderByCreatedAtDesc(User user);

    /**
     * Lấy danh sách đơn hàng của một Khách hàng (theo ID) có hỗ trợ phân trang.
     *
     * @param userId   Mã định danh của Khách hàng.
     * @param pageable Cấu hình phân trang và sắp xếp.
     * @return Trang (Page) chứa các đơn hàng tương ứng.
     */
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * Lấy danh sách đơn hàng lọc theo Trạng thái đơn hàng (Ví dụ: PENDING, DELIVERED).
     *
     * @param status   Trạng thái đơn hàng cần lọc.
     * @param pageable Cấu hình phân trang và sắp xếp.
     * @return Trang (Page) chứa các đơn hàng tương ứng.
     */
    Page<Order> findByOrderStatusOrderByCreatedAtDesc(Order.OrderStatus status, Pageable pageable);

    /**
     * Đếm tổng số lượng đơn hàng đang ở một trạng thái cụ thể.
     * Thường dùng để đếm số đơn hàng "Chờ duyệt" hiển thị trên Dashboard.
     *
     * @param status Trạng thái đơn hàng cần đếm.
     * @return Số lượng đơn hàng (long).
     */
    long countByOrderStatus(Order.OrderStatus status);

    /**
     * Tính tổng doanh thu trong một khoảng thời gian nhất định.
     * Chỉ cộng dồn những đơn hàng có trạng thái thanh toán là 'PAID' (Đã thanh toán).
     *
     * @param from Thời điểm bắt đầu.
     * @param to   Thời điểm kết thúc.
     * @return Tổng doanh thu (Long), có thể trả về null nếu không có đơn hàng nào.
     */
    @Query("SELECT SUM(o.totalAmount) FROM Order o " +
           "WHERE o.paymentStatus != 'CANCELLED' " +
           "AND o.createdAt BETWEEN :from AND :to")
    Long sumRevenueByDateRange(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    /**
     * Đếm tổng số đơn hàng mà một Khách hàng đã đặt.
     *
     * @param userId Mã định danh của Khách hàng.
     * @return Tổng số lượng đơn hàng.
     */
    long countByUserId(Long userId);

    /**
     * Tính tổng số tiền mà một Khách hàng đã chi tiêu trên hệ thống.
     * Lưu ý: Chỉ tính những đơn hàng đã giao thành công ('DELIVERED').
     * Sử dụng COALESCE để đảm bảo trả về 0 nếu khách chưa mua đơn nào thành công.
     *
     * @param userId Mã định danh của Khách hàng.
     * @return Tổng số tiền đã chi tiêu (long).
     */
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.user.id = :userId AND o.orderStatus = 'DELIVERED'")
    long sumTotalByUserId(@Param("userId") Long userId);

    /**
     * Truy vấn tìm kiếm và lọc đơn hàng linh hoạt dành cho trang Quản trị Admin.
     * Hỗ trợ tìm kiếm theo Mã đơn, Tên người nhận, Số điện thoại.
     * Hỗ trợ lọc theo Trạng thái đơn hàng và Phương thức thanh toán.
     *
     * @param keyword  Từ khóa tìm kiếm (Mã đơn, Tên, SĐT) - (Tùy chọn).
     * @param status   Trạng thái đơn hàng cần lọc - (Tùy chọn).
     * @param payment  Phương thức thanh toán cần lọc - (Tùy chọn).
     * @param pageable Cấu hình phân trang và sắp xếp.
     * @return Trang (Page) chứa các đơn hàng đã được lọc.
     */
    @Query("SELECT o FROM Order o WHERE " +
           "(:keyword IS NULL OR LOWER(o.recipientName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR o.recipientPhone LIKE CONCAT('%', :keyword, '%') " +
           "OR CAST(o.id AS string) LIKE CONCAT('%', :keyword, '%')) AND " +
           "(:status IS NULL OR o.orderStatus = :status) AND " +
           "(:payment IS NULL OR o.paymentMethod = :payment)")
    Page<Order> searchAndFilterOrders(
            @Param("keyword") String keyword, 
            @Param("status") Order.OrderStatus status, 
            @Param("payment") Order.PaymentMethod payment, 
            Pageable pageable
    );
    
    /**
     * Truy vấn trực tiếp từ Database: Lấy ra Top sản phẩm bán chạy nhất trong khoảng thời gian.
     * Bỏ qua các đơn hàng đã bị hủy.
     */
    @Query("SELECT oi.product, SUM(oi.quantity) as totalSold " +
           "FROM OrderItem oi " +
           "WHERE oi.order.orderStatus != 'CANCELLED' " +
           "AND oi.order.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY oi.product " +
           "ORDER BY totalSold DESC")
    List<Object[]> findTopSellingProducts(@Param("startDate") LocalDateTime startDate, 
                                          @Param("endDate") LocalDateTime endDate, 
                                          Pageable pageable);
}