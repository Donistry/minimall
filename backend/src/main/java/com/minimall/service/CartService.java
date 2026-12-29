package com.minimall.service;

import com.minimall.dto.Result;
import com.minimall.entity.CartItem;
import com.minimall.entity.Product;
import com.minimall.mapper.CartMapper;
import com.minimall.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    // 查购物车
    public Result<?> getCart(Long userId) {
        List<CartItem> items = cartMapper.findByUserId(userId);

        // 计算每个商品小计
        for (CartItem item : items) {
            item.setSubtotal(item.getProductPrice().multiply(
                BigDecimal.valueOf(item.getQuantity())));
        }
        return Result.success(items);
    }

    // 加入购物车（幂等：已有则加数量）
    public Result<?> addToCart(Long userId, Long productId, Integer quantity) {
        // 检查商品是否存在且有库存
        Product product = productMapper.findById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }

        // 检查购物车是否已有该商品
        CartItem existing = cartMapper.findByUserAndProduct(userId, productId);
        if (existing != null) {
            // 已有 → 数量叠加
            int newQty = existing.getQuantity() + quantity;
            if (newQty > product.getStock()) {
                return Result.error("库存不足，当前库存 " + product.getStock());
            }
            cartMapper.updateQuantity(existing.getId(), userId, newQty);
        } else {
            // 没有 → 新增
            if (quantity > product.getStock()) {
                return Result.error("库存不足，当前库存 " + product.getStock());
            }
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(quantity);
            item.setChecked(true);
            cartMapper.insert(item);
        }
        return Result.success("已加入购物车");
    }

    // 修改数量
    public Result<?> updateQuantity(Long userId, Long cartItemId, Integer quantity) {
        if (quantity < 1) {
            return Result.error("数量不能小于 1");
        }
        int rows = cartMapper.updateQuantity(cartItemId, userId, quantity);
        return rows > 0 ? Result.success("已更新") : Result.error("购物车项不存在");
    }

    // 勾选/取消勾选
    public Result<?> updateChecked(Long userId, Long cartItemId, Boolean checked) {
        int rows = cartMapper.updateChecked(cartItemId, userId, checked);
        return rows > 0 ? Result.success("已更新") : Result.error("购物车项不存在");
    }

    // 全选/取消全选
    public Result<?> updateAllChecked(Long userId, Boolean checked) {
        cartMapper.updateAllChecked(userId, checked);
        return Result.success("已更新");
    }

    // 删除
    public Result<?> deleteItem(Long userId, Long cartItemId) {
        int rows = cartMapper.deleteById(cartItemId, userId);
        return rows > 0 ? Result.success("已删除") : Result.error("购物车项不存在");
    }
}
