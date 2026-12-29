package com.minimall.controller;

import com.minimall.dto.Result;
import com.minimall.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    private Long getUserId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    // POST /api/orders — 从购物车创建订单
    @PostMapping
    public Result<?> createOrder(HttpServletRequest request,
                                  @RequestBody Map<String, String> body) {
        return orderService.createOrder(
            getUserId(request),
            body.getOrDefault("address", "默认地址"),
            body.getOrDefault("remark", "")
        );
    }

    // GET /api/orders?status=PENDING_PAYMENT — 查订单列表
    @GetMapping
    public Result<?> getOrders(HttpServletRequest request,
                                @RequestParam(required = false) String status) {
        return orderService.getOrders(getUserId(request), status);
    }

    // GET /api/orders/1 — 订单详情
    @GetMapping("/{id}")
    public Result<?> getOrder(HttpServletRequest request, @PathVariable Long id) {
        return orderService.getOrder(getUserId(request), id);
    }

    // PUT /api/orders/1/pay — 模拟支付
    @PutMapping("/{id}/pay")
    public Result<?> payOrder(HttpServletRequest request, @PathVariable Long id) {
        return orderService.payOrder(getUserId(request), id);
    }

    // PUT /api/orders/1/receive — 确认收货
    @PutMapping("/{id}/receive")
    public Result<?> receiveOrder(HttpServletRequest request, @PathVariable Long id) {
        return orderService.receiveOrder(getUserId(request), id);
    }

    // PUT /api/orders/1/cancel — 取消订单
    @PutMapping("/{id}/cancel")
    public Result<?> cancelOrder(HttpServletRequest request, @PathVariable Long id) {
        return orderService.cancelOrder(getUserId(request), id);
    }
}
