package com.tradebeyond.api.service;

import com.tradebeyond.api.model.Order;
import com.tradebeyond.api.model.Product;
import com.tradebeyond.api.model.User;
import com.tradebeyond.api.repository.OrderRepository;
import com.tradebeyond.api.repository.ProductRepository;
import com.tradebeyond.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public Order createOrder(Long userId, Long productId, Integer orderAmount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + productId));

        if (orderAmount == null || orderAmount <= 0) {
            throw new IllegalArgumentException("Order amount must be greater than zero");
        }

        BigDecimal totalCost = calculateTotalCost(product, orderAmount);

        Order order = new Order();
        order.setUser(user);
        order.setProduct(product);
        order.setOrderAmount(orderAmount);
        order.setTotalCost(totalCost);

        return orderRepository.save(order);
    }

    public Order patchOrder(Long orderId, Integer orderAmount, Long productId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));

        boolean updated = false;

        if (productId != null && !productId.equals(order.getProduct().getProductId())) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + productId));
            order.setProduct(product);
            updated = true;
        }

        if (orderAmount != null) {
            if (orderAmount <= 0) {
                throw new IllegalArgumentException("Order amount must be greater than zero");
            }
            order.setOrderAmount(orderAmount);
            updated = true;
        }

        if (updated) {
            BigDecimal totalCost = calculateTotalCost(order.getProduct(), order.getOrderAmount());
            order.setTotalCost(totalCost);
        }

        return orderRepository.save(order);
    }

    public void deleteOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));
        orderRepository.delete(order);
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found with id: " + userId);
        }
        return orderRepository.findByUserUserId(userId);
    }

    private BigDecimal calculateTotalCost(Product product, int amount) {
        BigDecimal unitPrice = product.getUnitPrice();
        BigDecimal taxRate = product.getCategory().getTaxRate();
        BigDecimal count = BigDecimal.valueOf(amount);
        // 計算公式：訂單數量 * 單價 * (1 + 稅率)
        return count.multiply(unitPrice).multiply(BigDecimal.ONE.add(taxRate));
    }
}
