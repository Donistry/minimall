package com.minimall.controller;

import com.minimall.dto.Result;
import com.minimall.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    private Long getUserId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    @GetMapping
    public Result<?> getCart(HttpServletRequest request) {
        return cartService.getCart(getUserId(request));
    }

    @PostMapping
    public Result<?> addToCart(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long productId = Long.parseLong(body.get("productId").toString());
        Integer quantity = Integer.parseInt(body.getOrDefault("quantity", 1).toString());
        return cartService.addToCart(getUserId(request), productId, quantity);
    }

    @PutMapping("/{id}/quantity")
    public Result<?> updateQuantity(HttpServletRequest request,
                                     @PathVariable Long id,
                                     @RequestBody Map<String, Object> body) {
        Integer quantity = Integer.parseInt(body.get("quantity").toString());
        return cartService.updateQuantity(getUserId(request), id, quantity);
    }

    @PutMapping("/{id}/checked")
    public Result<?> updateChecked(HttpServletRequest request,
                                    @PathVariable Long id,
                                    @RequestBody Map<String, Object> body) {
        Boolean checked = Boolean.parseBoolean(body.get("checked").toString());
        return cartService.updateChecked(getUserId(request), id, checked);
    }

    @PutMapping("/check-all")
    public Result<?> checkAll(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Boolean checked = Boolean.parseBoolean(body.get("checked").toString());
        return cartService.updateAllChecked(getUserId(request), checked);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteItem(HttpServletRequest request, @PathVariable Long id) {
        return cartService.deleteItem(getUserId(request), id);
    }
}