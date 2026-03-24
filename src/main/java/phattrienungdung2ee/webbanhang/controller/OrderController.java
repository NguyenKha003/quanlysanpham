package phattrienungdung2ee.webbanhang.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import phattrienungdung2ee.webbanhang.model.*;
import phattrienungdung2ee.webbanhang.repository.UserRepository;
import phattrienungdung2ee.webbanhang.service.OrderService;

import java.util.Map;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/checkout")
    public String checkoutPage(HttpSession session, Model model) {
        @SuppressWarnings("unchecked")
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            return "redirect:/products/cart";
        }

        long totalAmount = cart.values().stream()
                .mapToLong(item -> item.getPrice() * item.getQuantity())
                .sum();

        model.addAttribute("cartItems", cart.values());
        model.addAttribute("totalAmount", totalAmount);
        return "order/checkout";
    }

    @PostMapping("/checkout")
    public String processCheckout(@RequestParam("customerName") String customerName,
                                  @RequestParam("customerPhone") String customerPhone,
                                  @RequestParam(value = "customerAddress", required = false) String customerAddress,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  HttpSession session, Model model) {
        @SuppressWarnings("unchecked")
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            return "redirect:/products/cart";
        }

        try {
            // Lấy user hiện tại
            User currentUser = null;
            if (userDetails != null) {
                currentUser = userRepository.findByUsername(userDetails.getUsername()).orElse(null);
            }

            // Thực hiện checkout
            Order order = orderService.checkout(cart, customerName, customerPhone, customerAddress, currentUser);

            // Xóa giỏ hàng sau khi đặt thành công
            session.removeAttribute("cart");
            session.removeAttribute("cartCount");

            model.addAttribute("order", order);
            return "order/success";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/orders/checkout";
        }
    }
}
