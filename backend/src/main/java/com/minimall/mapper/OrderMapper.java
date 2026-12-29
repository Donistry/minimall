package com.minimall.mapper;

import com.minimall.entity.Order;
import com.minimall.entity.OrderItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMapper {

    // ===== 创建订单 =====

    @Insert("INSERT INTO orders (order_no, user_id, total_amount, status, address_snapshot, remark) " +
            "VALUES (#{orderNo}, #{userId}, #{totalAmount}, #{status}, #{addressSnapshot}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    @Insert("INSERT INTO order_items (order_id, product_id, product_title, product_image, " +
            "product_price, quantity) VALUES (#{orderId}, #{productId}, #{productTitle}, " +
            "#{productImage}, #{productPrice}, #{quantity})")
    int insertItem(OrderItem item);

    // ===== 查订单 =====

    // 查用户所有订单（可按状态筛选）
    @Select("""
        <script>
        SELECT * FROM orders WHERE user_id = #{userId}
        <if test='status != null and status != ""'>AND status = #{status}</if>
        ORDER BY created_at DESC
        </script>
    """)
    List<Order> findByUserId(@Param("userId") Long userId, @Param("status") String status);

    // 查订单详情
    @Select("SELECT * FROM orders WHERE id = #{id} AND user_id = #{userId}")
    Order findById(@Param("id") Long id, @Param("userId") Long userId);

    // 查订单项
    @Select("SELECT *, product_price * quantity AS subtotal FROM order_items WHERE order_id = #{orderId}")
    List<OrderItem> findItems(Long orderId);

    // ===== 状态流转 =====

    // 待付款 → 待发货（模拟支付）
    @Update("UPDATE orders SET status = 'PENDING_SHIPMENT' " +
            "WHERE id = #{id} AND user_id = #{userId} AND status = 'PENDING_PAYMENT'")
    int payOrder(@Param("id") Long id, @Param("userId") Long userId);

    // 待发货 → 待收货（模拟发货）
    @Update("UPDATE orders SET status = 'PENDING_RECEIPT' " +
            "WHERE id = #{id} AND status = 'PENDING_SHIPMENT'")
    int shipOrder(Long id);

    // 待收货 → 已完成
    @Update("UPDATE orders SET status = 'COMPLETED' " +
            "WHERE id = #{id} AND user_id = #{userId} AND status = 'PENDING_RECEIPT'")
    int receiveOrder(@Param("id") Long id, @Param("userId") Long userId);

    // 取消订单（只有待付款可取消）
    @Update("UPDATE orders SET status = 'CANCELLED' " +
            "WHERE id = #{id} AND user_id = #{userId} AND status = 'PENDING_PAYMENT'")
    int cancelOrder(@Param("id") Long id, @Param("userId") Long userId);
}
