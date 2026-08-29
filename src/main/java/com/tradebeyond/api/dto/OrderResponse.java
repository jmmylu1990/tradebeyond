package com.tradebeyond.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tradebeyond.api.model.Order;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class OrderResponse {

    @JsonProperty("order_id")
    private Long orderId;

    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("username")
    private String username;

    @JsonProperty("product_id")
    private Long productId;

    @JsonProperty("unit_price")
    private BigDecimal unitPrice;

    @JsonProperty("tax_rate")
    private BigDecimal taxRate;

    @JsonProperty("order_amount")
    private Integer orderAmount;

    @JsonProperty("total_cost")
    private BigDecimal totalCost;

    public static OrderResponse fromOrder(Order order) {
        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getOrderId());
        if (order.getUser() != null) {
            response.setUserId(order.getUser().getUserId());
            response.setUsername(order.getUser().getUsername());
        }
        if (order.getProduct() != null) {
            response.setProductId(order.getProduct().getProductId());
            response.setUnitPrice(order.getProduct().getUnitPrice());
            if (order.getProduct().getCategory() != null) {
                response.setTaxRate(order.getProduct().getCategory().getTaxRate());
            }
        }
        response.setOrderAmount(order.getOrderAmount());
        response.setTotalCost(order.getTotalCost());
        return response;
    }
}
