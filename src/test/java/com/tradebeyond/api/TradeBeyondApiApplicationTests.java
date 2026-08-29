package com.tradebeyond.api;

import com.tradebeyond.api.model.Order;
import com.tradebeyond.api.repository.OrderRepository;
import com.tradebeyond.api.repository.UserRepository;
import com.tradebeyond.api.service.OrderService;
import com.tradebeyond.api.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TradeBeyondApiApplicationTests {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void testOrderCreationAndTotalCostCalculation() {
        // 測試資料已由 DataInitializer 注入：
        // 使用者：alice (ID 1)
        // 電子產品分類 (ID 1) 稅率為 0.05
        // 手機商品 (ID 1) 單價為 1000.00
        
        // 替使用者 1 (alice) 建立手機商品 (1) 的訂單，數量為 2
        // 總金額 = 2 * 1000.00 * (1 + 0.05) = 2100.00
        Order order = orderService.createOrder(1L, 1L, 2);
        assertNotNull(order.getOrderId());
        assertEquals(2, order.getOrderAmount());
        assertEquals(0, new BigDecimal("2100.00").compareTo(order.getTotalCost()));
        
        // 查詢使用者 1 的訂單列表
        List<Order> orders = orderService.getOrdersByUserId(1L);
        assertFalse(orders.isEmpty());
        assertEquals(1, orders.size());
    }

    @Test
    void testPatchOrder() {
        Order order = orderService.createOrder(1L, 1L, 1);
        assertEquals(0, new BigDecimal("1050.00").compareTo(order.getTotalCost()));
        
        // 修改訂單數量為 5
        // 總金額 = 5 * 1000.00 * (1 + 0.05) = 5250.00
        Order patched = orderService.patchOrder(order.getOrderId(), 5, null);
        assertEquals(5, patched.getOrderAmount());
        assertEquals(0, new BigDecimal("5250.00").compareTo(patched.getTotalCost()));
    }

    @Test
    void testDeleteUserCascadesOrderDeletion() {
        orderService.createOrder(1L, 1L, 2);
        orderService.createOrder(1L, 2L, 3);
        
        assertFalse(orderRepository.findByUserUserId(1L).isEmpty());
        
        // 刪除使用者 1
        userService.deleteUser(1L);
        
        // 確認該使用者已刪除
        assertFalse(userRepository.findById(1L).isPresent());
        
        // 確認該使用者的訂單也已全部連帶刪除
        assertTrue(orderRepository.findByUserUserId(1L).isEmpty());
    }
}
