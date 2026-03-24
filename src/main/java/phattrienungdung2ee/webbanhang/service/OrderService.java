package phattrienungdung2ee.webbanhang.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import phattrienungdung2ee.webbanhang.model.*;
import phattrienungdung2ee.webbanhang.repository.OrderRepository;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

    /**
     * Tạo đơn hàng từ giỏ hàng (Session)
     * Thực hiện đồng thời: tạo Order + OrderDetail + tính tổng tiền
     */
    @Transactional
    public Order checkout(Map<Integer, CartItem> cart, String customerName, String customerPhone, String customerAddress, User user) {
        if (cart == null || cart.isEmpty()) {
            throw new RuntimeException("Giỏ hàng trống!");
        }

        // 1. Tạo đơn hàng (Order)
        Order order = new Order();
        order.setCustomerName(customerName);
        order.setCustomerPhone(customerPhone);
        order.setCustomerAddress(customerAddress);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("Chờ xử lý");
        order.setUser(user);

        // 2. Tạo chi tiết đơn hàng (OrderDetail) + tính tổng tiền
        long totalAmount = 0;

        for (CartItem item : cart.values()) {
            Product product = productService.get(item.getProductId());
            if (product == null) continue;

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setProductName(item.getProductName());
            detail.setPrice(item.getPrice());
            detail.setQuantity(item.getQuantity());
            detail.setSubtotal(item.getPrice() * item.getQuantity());

            order.getOrderDetails().add(detail);
            totalAmount += detail.getSubtotal();
        }

        // 3. Lưu tổng tiền
        order.setTotalAmount(totalAmount);

        // 4. Lưu đồng thời Order + OrderDetail (cascade)
        return orderRepository.save(order);
    }
}
