package com.minimall.controller;

import com.minimall.dto.Result;
import com.minimall.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ProductController {

    @Autowired
    private ProductService productService;

    // GET /api/categories
    @GetMapping("/categories")
    public Result<?> categories() {
        return productService.getCategories();
    }

    // GET /api/products?keyword=手机&categoryId=1&page=1&size=12&sort=price_asc
    @GetMapping("/products")
    public Result<?> products(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false, defaultValue = "new") String sort,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return productService.getProducts(keyword, categoryId, shopId,
            minPrice, maxPrice, sort, page, size);
    }

    // GET /api/products/1
    @GetMapping("/products/{id}")
    public Result<?> product(@PathVariable Long id) {
        return productService.getProduct(id);
    }
}
