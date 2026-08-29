package com.tradebeyond.api.controller;

import com.tradebeyond.api.dto.ProductResponse;
import com.tradebeyond.api.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{product_id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable("product_id") Long productId) {
        return productService.getProductById(productId)
                .map(product -> ResponseEntity.ok(ProductResponse.fromProduct(product)))
                .orElse(ResponseEntity.notFound().build());
    }
}
