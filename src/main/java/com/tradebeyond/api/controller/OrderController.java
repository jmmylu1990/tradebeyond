package com.tradebeyond.api.controller;

import com.tradebeyond.api.dto.OrderRequest;
import com.tradebeyond.api.dto.OrderResponse;
import com.tradebeyond.api.model.Order;
import com.tradebeyond.api.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        try {
            Order order = orderService.createOrder(
                    request.getUserId(),
                    request.getProductId(),
                    request.getOrderAmount()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.fromOrder(order));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{order_id}")
    public ResponseEntity<?> patchOrder(@PathVariable("order_id") Long orderId,
                                        @RequestBody OrderRequest request) {
        try {
            Order order = orderService.patchOrder(
                    orderId,
                    request.getOrderAmount(),
                    request.getProductId()
            );
            return ResponseEntity.ok(OrderResponse.fromOrder(order));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{order_id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable("order_id") Long orderId) {
        try {
            orderService.deleteOrder(orderId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getOrdersByUserId(@PathVariable("userId") Long userId) {
        try {
            List<Order> orders = orderService.getOrdersByUserId(userId);
            List<OrderResponse> responses = orders.stream()
                    .map(OrderResponse::fromOrder)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
