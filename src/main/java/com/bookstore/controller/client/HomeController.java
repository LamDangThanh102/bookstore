package com.bookstore.controller.client;

import com.bookstore.entity.Banner;
import com.bookstore.entity.Category;
import com.bookstore.entity.FlashSale;
import com.bookstore.entity.Product;
import com.bookstore.repository.BannerRepository;
import com.bookstore.repository.CategoryRepository;
import com.bookstore.repository.FlashSaleRepository;
import com.bookstore.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BannerRepository bannerRepository;
    private final FlashSaleRepository flashSaleRepository;

    @GetMapping("/")
    public String index(Model model) {
        
        // 1. LẤY BANNER QUẢNG CÁO (Đang active, xếp theo thứ tự)
        List<Banner> banners = bannerRepository.findByIsActiveTrueOrderByDisplayOrderAsc();
        model.addAttribute("banners", banners);

        // 2. LẤY DANH MỤC NỔI BẬT (Lấy 10 danh mục đang Active)
        // Lưu ý: Nếu Repository của bạn chưa có hàm findByIsActiveTrue thì dùng findAll tạm
        List<Category> categories = categoryRepository.findAll(
                PageRequest.of(0, 10, Sort.by("displayOrder").ascending())
        ).getContent();
        model.addAttribute("categories", categories);

        // 3. LẤY FLASH SALE ĐANG DIỄN RA (Lấy 1 chiến dịch có status ACTIVE)
        List<FlashSale> activeFlashSales = flashSaleRepository.searchAndFilter(
                null, FlashSale.Status.ACTIVE, PageRequest.of(0, 1)
        ).getContent();
        
        if (!activeFlashSales.isEmpty()) {
            model.addAttribute("flashSale", activeFlashSales.get(0));
        }

        // 4. SÁCH MỚI VỀ (10 sản phẩm mới nhất)
        List<Product> newArrivals = productRepository.findAll(
                PageRequest.of(0, 10, Sort.by("createdAt").descending())
        ).getContent();
        model.addAttribute("newArrivals", newArrivals);

        // 5. SÁCH BÁN CHẠY NHẤT (10 sản phẩm có soldCount cao nhất)
        List<Product> bestSellers = productRepository.findByStatusOrderBySoldCountDesc(
                Product.Status.ACTIVE, PageRequest.of(0, 10)
        );
        model.addAttribute("bestSellers", bestSellers);

        // Cài đặt title cho trang
        model.addAttribute("title", "Trang chủ");

        return "client/home/index";
    }
}