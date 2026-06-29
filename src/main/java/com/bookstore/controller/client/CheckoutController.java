package com.bookstore.controller.client;

import com.bookstore.dto.cart.CartDTO;
import com.bookstore.dto.order.CheckoutRequest;
import com.bookstore.entity.Address;
import com.bookstore.entity.Order;
import com.bookstore.entity.Setting;
import com.bookstore.entity.User;
import com.bookstore.repository.AddressRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.SettingRepository;
import com.bookstore.service.CartService;
import com.bookstore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final SettingRepository settingRepository;
    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;

    private User getUser(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return (User) auth.getPrincipal();
        }
        return null;
    }

    private Map<String, String> getSettingsMap() {
        return settingRepository.findAll().stream()
                .collect(Collectors.toMap(
                    Setting::getKeyName, 
                    s -> s.getValue() == null ? "" : s.getValue()
                ));
    }

    // 1. HIỂN THỊ TRANG THANH TOÁN (Load địa chỉ thông minh)
    @GetMapping
    public String showCheckoutPage(Authentication auth, Model model, RedirectAttributes rt) {
        User user = getUser(auth);
        CartDTO cart = cartService.getCart(user);

        if (cart == null || cart.getItems().isEmpty()) {
            rt.addFlashAttribute("error", "Giỏ hàng của bạn đang trống!");
            return "redirect:/cart";
        }

        // Lấy TẤT CẢ địa chỉ của User đẩy ra View để khách hàng tự do chọn lựa
        if (user != null) {
            List<Address> addresses = addressRepository.findByUser(user);
            model.addAttribute("addresses", addresses);
            
            // Tìm địa chỉ Mặc định (hoặc địa chỉ đầu tiên) để auto-fill lần đầu
            Address defaultAddress = addresses.stream()
                    .filter(Address::getIsDefault)
                    .findFirst()
                    .orElse(addresses.isEmpty() ? null : addresses.get(0));
            model.addAttribute("defaultAddress", defaultAddress);
        }

        model.addAttribute("cart", cart);
        model.addAttribute("settings", getSettingsMap());
        model.addAttribute("title", "Thanh Toán Đơn Hàng");
        return "client/payment";
    }

    // 2. XỬ LÝ SUBMIT FORM ĐẶT HÀNG
    @PostMapping("/process")
    public String processCheckout(Authentication auth, 
                                  @ModelAttribute CheckoutRequest request,
                                  RedirectAttributes rt) {
        try {
            User user = getUser(auth);
            CartDTO cart = cartService.getCart(user);

            if (cart == null || cart.getItems().isEmpty()) {
                return "redirect:/cart";
            }

            Map<String, String> settings = getSettingsMap();
            Order newOrder = orderService.placeOrder(user, cart, request, settings);
            
            cartService.clearCart(user);

            if ("VNPAY".equals(request.getPaymentMethod()) || "MOMO".equals(request.getPaymentMethod())) {
                // TODO: Chuyển hướng VNPay sau
            }

            // ĐÃ SỬA TẠI ĐÂY: Dùng Flash Attribute để che ID đơn hàng, đẩy ngầm qua Session
            rt.addFlashAttribute("completedOrderId", newOrder.getId());
            return "redirect:/checkout/success";

        } catch (Exception e) {
            e.printStackTrace();
            rt.addFlashAttribute("error", "Lỗi đặt hàng: " + e.getMessage());
            return "redirect:/checkout";
        }
    }

    // 3. TRANG HOÀN TẤT (URL SẠCH /checkout/success)
    @GetMapping("/success")
    public String checkoutSuccess(Model model) {
        // Lấy ID đơn hàng từ Flash Attribute (chỉ lấy được 1 lần duy nhất ngay sau khi đặt)
        Long orderId = (Long) model.getAttribute("completedOrderId");
        
        // Nếu user F5 lại trang hoặc tự gõ trực tiếp URL, chặn lại và đẩy về trang chủ (chống spam)
        if (orderId == null) {
            return "redirect:/";
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

        model.addAttribute("order", order);
        model.addAttribute("settings", getSettingsMap());
        model.addAttribute("title", "Đặt hàng thành công");
        
        return "client/order-success";
    }

    // 4. API HỖ TRỢ XEM LẠI TỪ TRANG HỒ SƠ CÁ NHÂN (PROFILE)
    @GetMapping("/success/{orderId}")
    public String viewOrderDetails(@PathVariable Long orderId, Authentication auth, Model model) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

        // BẢO MẬT: Đảm bảo chỉ chủ nhân đơn hàng mới được phép xem
        User user = getUser(auth);
        if (user == null || !order.getUser().getId().equals(user.getId())) {
            return "redirect:/login";
        }

        model.addAttribute("order", order);
        model.addAttribute("settings", getSettingsMap());
        model.addAttribute("title", "Chi tiết đơn hàng #" + orderId);
        
        return "client/order-success";
    }
}