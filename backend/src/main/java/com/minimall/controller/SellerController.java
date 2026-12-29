package com.minimall.controller;

import com.minimall.dto.Result;
import com.minimall.entity.Product;
import com.minimall.mapper.ProductMapper;
import com.minimall.mapper.ShopMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seller")
public class SellerController {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ShopMapper shopMapper;

    private Long getUserId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    private String getRole(HttpServletRequest request) {
        return (String) request.getAttribute("role");
    }

    // 校验卖家权限
    private boolean isSeller(HttpServletRequest request) {
        String role = getRole(request);
        return "SELLER".equals(role) || "ADMIN".equals(role);
    }

    // GET /api/seller/products — 查看我的商品
    @GetMapping("/products")
    public Result<?> myProducts(HttpServletRequest request) {
        if (!isSeller(request)) {
            return Result.error(403, "只有卖家可以访问");
        }
        Long userId = getUserId(request);
        // 查用户所属店铺的商品
        Long shopId = shopMapper.findShopIdByUserId(userId);
        if (shopId == null) {
            return Result.error("您还没有店铺");
        }
        List<Product> products = productMapper.findByShopId(shopId);
        return Result.success(products);
    }

    // POST /api/seller/products — 新增商品
    @PostMapping("/products")
    public Result<?> createProduct(HttpServletRequest request,
                                    @RequestBody Product product) {
        if (!isSeller(request)) {
            return Result.error(403, "只有卖家可以操作");
        }
        Long userId = getUserId(request);
        Long shopId = shopMapper.findShopIdByUserId(userId);
        if (shopId == null) {
            return Result.error("您还没有店铺");
        }
        product.setShopId(shopId);
        product.setStatus(1);   // 默认上架
        productMapper.insert(product);
        return Result.success(product);
    }

    // PUT /api/seller/products/{id} — 编辑商品
    @PutMapping("/products/{id}")
    public Result<?> updateProduct(HttpServletRequest request,
                                    @PathVariable Long id,
                                    @RequestBody Product product) {
        if (!isSeller(request)) {
            return Result.error(403, "只有卖家可以操作");
        }
        Long userId = getUserId(request);
        Long shopId = shopMapper.findShopIdByUserId(userId);
        product.setId(id);
        product.setShopId(shopId);
        int rows = productMapper.update(product);
        return rows > 0 ? Result.success("已更新") : Result.error("商品不存在或无权操作");
    }

    // PUT /api/seller/products/{id}/status — 上架/下架
    @PutMapping("/products/{id}/status")
    public Result<?> toggleStatus(HttpServletRequest request,
                                   @PathVariable Long id,
                                   @RequestBody Map<String, Object> body) {
        if (!isSeller(request)) {
            return Result.error(403, "只有卖家可以操作");
        }
        Long userId = getUserId(request);
        Long shopId = shopMapper.findShopIdByUserId(userId);
        Integer status = Integer.parseInt(body.get("status").toString());
        int rows = productMapper.updateStatus(id, shopId, status);
        return rows > 0 ? Result.success("已更新") : Result.error("商品不存在或无权操作");
    }

    // GET /api/seller/orders — 查看店铺订单
    @GetMapping("/orders")
    public Result<?> sellerOrders(HttpServletRequest request) {
        if (!isSeller(request)) {
            return Result.error(403, "只有卖家可以访问");
        }
        // 卖家查看含自己商品的订单
        Long userId = getUserId(request);
        Long shopId = shopMapper.findShopIdByUserId(userId);
        return Result.success(productMapper.findOrdersByShopId(shopId));
    }
}
