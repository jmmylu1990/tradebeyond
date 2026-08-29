package com.tradebeyond.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tradebeyond.api.model.Product;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class ProductResponse {

    @JsonProperty("product_id")
    private Long productId;

    @JsonProperty("category_id")
    private Long categoryId;

    @JsonProperty("category_name")
    private String categoryName;

    @JsonProperty("unit_price")
    private BigDecimal unitPrice;

    @JsonProperty("tax_rate")
    private BigDecimal taxRate;

    public static ProductResponse fromProduct(Product product) {
        ProductResponse response = new ProductResponse();
        response.setProductId(product.getProductId());
        if (product.getCategory() != null) {
            response.setCategoryId(product.getCategory().getCategoryId());
            response.setCategoryName(product.getCategory().getCategoryName());
            response.setTaxRate(product.getCategory().getTaxRate());
        }
        response.setUnitPrice(product.getUnitPrice());
        return response;
    }
}
