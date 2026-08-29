package com.tradebeyond.api.config;

import com.tradebeyond.api.model.Product;
import com.tradebeyond.api.model.ProductCategory;
import com.tradebeyond.api.model.User;
import com.tradebeyond.api.repository.ProductCategoryRepository;
import com.tradebeyond.api.repository.ProductRepository;
import com.tradebeyond.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductCategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataInitializer(UserRepository userRepository,
                           ProductCategoryRepository categoryRepository,
                           ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // 初始化使用者
        User alice = new User();
        alice.setUsername("alice");

        User bob = new User();
        bob.setUsername("bob");

        userRepository.saveAll(Arrays.asList(alice, bob));

        // 初始化商品分類
        ProductCategory electronics = new ProductCategory();
        electronics.setCategoryName("Electronics");
        electronics.setTaxRate(new BigDecimal("0.05")); // 5% 稅率

        ProductCategory clothing = new ProductCategory();
        clothing.setCategoryName("Clothing");
        clothing.setTaxRate(new BigDecimal("0.08")); // 8% 稅率

        ProductCategory food = new ProductCategory();
        food.setCategoryName("Food");
        food.setTaxRate(BigDecimal.ZERO); // 0% 稅率

        categoryRepository.saveAll(Arrays.asList(electronics, clothing, food));

        // 初始化商品
        Product phone = new Product();
        phone.setCategory(electronics);
        phone.setUnitPrice(new BigDecimal("1000.00"));

        Product tshirt = new Product();
        tshirt.setCategory(clothing);
        tshirt.setUnitPrice(new BigDecimal("50.00"));

        Product bread = new Product();
        bread.setCategory(food);
        bread.setUnitPrice(new BigDecimal("10.00"));

        productRepository.saveAll(Arrays.asList(phone, tshirt, bread));
    }
}
