package com.minimall.service;

import com.minimall.dto.Result;
import com.minimall.entity.*;
import com.minimall.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    // ===== 创建订单（核心事务方法）=====
    // @Transactional = 整个方法在同一个数据库事务里
    // 任何一步失败，所有步骤回滚（扣了的库存退回来、建的订单删掉）
    @Transactional(rollbackFor = Exception.class)
    public Result<?> createOrder(Long userId, String address, String remark) {
        // 1. 获取购物车勾选项
        List<CartItem> checkedItems = cartMapper.findCheckedByUserId(userId);
        if (checkedItems.isEmpty()) {
            return Result.error("购物车没有勾选商品");
        }

        // 2. 计算总金额 + 检查库存
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem item : checkedItems) {
            // 扣库存（乐观锁：WHERE stock >= quantity，原子操作）
            int rows = productMapper.deductStock(item.getProductId(), item.getQuantity());
            if (rows == 0) {
                throw new RuntimeException("商品 [" + item.getProductTitle() + "] 库存不足");
                // 抛异常 → @Transactional 自动回滚所有已扣的库存
            }
            BigDecimal subtotal = item.getProductPrice().multiply(
                BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
        }

        // 3. 生成订单号（日期 + 随机数）
        String orderNo = generateOrderNo();

        // 4. 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING_PAYMENT");
        order.setAddressSnapshot(address);
        order.setRemark(remark);
        orderMapper.insert(order);

        // 5. 创建订单项（保存商品快照！）
        for (CartItem item : checkedItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(item.getProductId());
            orderItem.setProductTitle(item.getProductTitle());     // 快照
            orderItem.setProductImage(item.getProductImage());     // 快照
            orderItem.setProductPrice(item.getProductPrice());     // 快照
            orderItem.setQuantity(item.getQuantity());
            orderMapper.insertItem(orderItem);
        }

        // 6. 清空购物车勾选项
        cartMapper.deleteCheckedByUserId(userId);

        // 7. 返回订单信息
        order.setItems(orderMapper.findItems(order.getId()));
        return Result.success(order);
    }

    // 查订单列表
    public Result<?> getOrders(Long userId, String status) {
        List<Order> orders = orderMapper.findByUserId(userId, status);
        // 加载每个订单的订单项
        for (Order order : orders) {
            order.setItems(orderMapper.findItems(order.getId()));
        }
        return Result.success(orders);
    }

    // 查订单详情
    public Result<?> getOrder(Long userId, Long orderId) {
        Order order = orderMapper.findById(orderId, userId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        order.setItems(orderMapper.findItems(orderId));
        return Result.success(order);
    }

    // 模拟支付（状态机：PENDING_PAYMENT → PENDING_SHIPMENT）
    public Result<?> payOrder(Long userId, Long orderId) {
        int rows = orderMapper.payOrder(orderId, userId);
        if (rows == 0) {
            return Result.error("订单不存在或状态不允许支付（只有待付款订单可支付）");
        }
        return Result.success("支付成功（模拟）");
    }

    // 确认收货（PENDING_RECEIPT → COMPLETED）
    public Result<?> receiveOrder(Long userId, Long orderId) {
        int rows = orderMapper.receiveOrder(orderId, userId);
        if (rows == 0) {
            return Result.error("订单不存在或状态不允许收货");
        }
        return Result.success("已确认收货");
    }

    // 取消订单（只有 PENDING_PAYMENT 可取消，需恢复库存）
    @Transactional(rollbackFor = Exception.class)
    public Result<?> cancelOrder(Long userId, Long orderId) {
        Order order = orderMapper.findById(orderId, userId);
        if (order == null) {
            return Result.error("订单不存在");
        }

        int rows = orderMapper.cancelOrder(orderId, userId);
        if (rows == 0) {
            return Result.error("只有待付款订单可取消");
        }

        // 恢复库存
        List<OrderItem> items = orderMapper.findItems(orderId);
        for (OrderItem item : items) {
            productMapper.restoreStock(item.getProductId(), item.getQuantity());
        }
        return Result.success("订单已取消");
    }

    // 发货（卖家操作，PENDING_SHIPMENT → PENDING_RECEIPT）
    public Result<?> shipOrder(Long orderId) {
        int rows = orderMapper.shipOrder(orderId);
        return rows > 0 ? Result.success("已发货") : Result.error("订单状态不允许发货");
    }

    // 生成订单号：yyyyMMddHHmmss + 4位随机数
    private String generateOrderNo() {
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int) (Math.random() * 10000);
        return "MM" + timestamp + String.format("%04d", random);
    }
}
