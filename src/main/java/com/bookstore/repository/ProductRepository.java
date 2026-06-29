package com.bookstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bookstore.entity.Product;

/**
 * Repository quản lý các thao tác truy xuất dữ liệu cho Sản phẩm (Product).
 * Cung cấp các hàm tìm kiếm, lọc theo danh mục, tính toán tồn kho và truy vấn sản phẩm nổi bật.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Tìm kiếm sản phẩm theo đường dẫn tĩnh (Slug).
     *
     * @param slug Đường dẫn tĩnh của sản phẩm.
     * @return Optional chứa Sản phẩm nếu tìm thấy.
     */
    Optional<Product> findBySlug(String slug);

    /**
     * Kiểm tra xem một đường dẫn tĩnh (Slug) đã tồn tại trong hệ thống chưa.
     * Dùng khi tạo mới sản phẩm để tránh trùng lặp URL.
     *
     * @param slug Đường dẫn tĩnh cần kiểm tra.
     * @return true nếu đã tồn tại, false nếu chưa.
     */
    boolean existsBySlug(String slug);

    /**
     * Kiểm tra xem Slug đã tồn tại ở một sản phẩm khác hay chưa (ngoại trừ sản phẩm đang cập nhật).
     *
     * @param slug Đường dẫn tĩnh cần kiểm tra.
     * @param id   Mã định danh của sản phẩm đang cập nhật.
     * @return true nếu trùng với sản phẩm khác, false nếu hợp lệ.
     */
    boolean existsBySlugAndIdNot(String slug, Long id);

    /**
     * Lấy danh sách các sản phẩm Nổi bật (IsFeatured = true) có phân trang.
     *
     * @param status   Trạng thái sản phẩm (Ví dụ: ACTIVE).
     * @param pageable Đối tượng phân trang.
     * @return Trang chứa danh sách sản phẩm nổi bật.
     */
    Page<Product> findByIsFeaturedTrueAndStatus(Product.Status status, Pageable pageable);

    /**
     * Lấy danh sách toàn bộ sản phẩm Nổi bật (IsFeatured = true) không phân trang.
     *
     * @param status Trạng thái sản phẩm.
     * @return Danh sách sản phẩm nổi bật.
     */
    List<Product> findByIsFeaturedTrueAndStatus(Product.Status status);

    /**
     * Lấy danh sách sản phẩm thuộc một Danh mục cụ thể có phân trang.
     *
     * @param categoryId Mã định danh danh mục.
     * @param status     Trạng thái sản phẩm.
     * @param pageable   Đối tượng phân trang.
     * @return Trang chứa danh sách sản phẩm thuộc danh mục.
     */
    Page<Product> findByCategoryIdAndStatus(Long categoryId, Product.Status status, Pageable pageable);

    /**
     * Lấy danh sách sản phẩm thuộc một Thương hiệu (Nhà xuất bản) cụ thể.
     *
     * @param brandId  Mã định danh thương hiệu.
     * @param status   Trạng thái sản phẩm.
     * @param pageable Đối tượng phân trang.
     * @return Trang chứa danh sách sản phẩm.
     */
    Page<Product> findByBrandIdAndStatus(Long brandId, Product.Status status, Pageable pageable);

    /**
     * Lấy danh sách các sản phẩm Bán chạy nhất dựa trên số lượng đã bán (SoldCount).
     * Sử dụng cho Dashboard Admin và Trang chủ Client.
     *
     * @param status   Trạng thái sản phẩm (ACTIVE).
     * @param pageable Đối tượng phân trang (Dùng để Limit số lượng lấy ra, VD: Top 4).
     * @return Danh sách sản phẩm bán chạy.
     */
    List<Product> findByStatusOrderBySoldCountDesc(Product.Status status, Pageable pageable);

    /**
     * Lọc sản phẩm ở trang danh sách Khách hàng (Client).
     * Kết hợp lọc theo Slug danh mục, Loại sản phẩm và Từ khóa tìm kiếm.
     *
     * @param categorySlug Slug của danh mục (Tùy chọn).
     * @param type         Loại sản phẩm: BOOK, STATIONERY... (Tùy chọn).
     * @param keyword      Từ khóa tìm kiếm (Tùy chọn).
     * @param pageable     Đối tượng phân trang.
     * @return Trang chứa danh sách sản phẩm đã lọc.
     */
    @Query("SELECT p FROM Product p WHERE " +
           "(:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:categorySlug IS NULL OR p.category.slug = :categorySlug) AND " +
           "(:type IS NULL OR p.productType = :type)")
    Page<Product> filterProducts(
            @Param("categorySlug") String categorySlug, 
            @Param("type") Product.ProductType type, 
            @Param("keyword") String keyword, 
            Pageable pageable
    );

    /**
     * Tìm kiếm và lọc sản phẩm dùng cho màn hình Quản lý Admin (Bản 3 tham số).
     *
     * @param keyword    Từ khóa tìm kiếm (Tùy chọn).
     * @param categoryId Mã danh mục (Tùy chọn).
     * @param status     Trạng thái sản phẩm (Tùy chọn).
     * @param pageable   Đối tượng phân trang.
     * @return Trang chứa danh sách sản phẩm.
     */
    @Query("SELECT p FROM Product p WHERE " +
           "(:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:status IS NULL OR p.status = :status)")
    Page<Product> searchAndFilterAdmin(
            @Param("keyword") String keyword, 
            @Param("categoryId") Long categoryId, 
            @Param("status") Product.Status status, 
            Pageable pageable
    );

    /**
     * Tìm kiếm và lọc sản phẩm dùng cho màn hình Quản lý Admin (Bản 4 tham số có ProductType).
     *
     * @param keyword     Từ khóa tìm kiếm (Tùy chọn).
     * @param categoryId  Mã danh mục (Tùy chọn).
     * @param status      Trạng thái sản phẩm (Tùy chọn).
     * @param productType Phân loại sản phẩm: Sách, VPP... (Tùy chọn).
     * @param pageable    Đối tượng phân trang.
     * @return Trang chứa danh sách sản phẩm.
     */
    @Query("SELECT p FROM Product p WHERE " +
           "(:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:productType IS NULL OR p.productType = :productType)")
    Page<Product> searchAndFilterAdmin(
            @Param("keyword") String keyword, 
            @Param("categoryId") Long categoryId, 
            @Param("status") Product.Status status, 
            @Param("productType") Product.ProductType productType, 
            Pageable pageable
    );

    // THÊM MỚI HÀM NÀY: Bộ lọc đầy đủ cho phía Khách hàng (Lọc kết hợp Giá và Đánh giá)
    @Query("SELECT p FROM Product p WHERE " +
           "(:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:productType IS NULL OR p.productType = :productType) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:minRating IS NULL OR p.averageRating >= :minRating)")
    Page<Product> filterProductsClient(
            @Param("keyword") String keyword, 
            @Param("categoryId") Long categoryId, 
            @Param("status") Product.Status status, 
            @Param("productType") Product.ProductType productType,
            @Param("minPrice") Long minPrice,
            @Param("maxPrice") Long maxPrice,
            @Param("minRating") Double minRating,
            Pageable pageable
    );
}