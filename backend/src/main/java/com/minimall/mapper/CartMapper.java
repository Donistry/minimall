package com.minimall.mapper;

import com.minimall.entity.CartItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CartMapper {

    // 查购物车（带商品信息）
    @Select("""
        SELECT ci.*, p.title AS product_title, p.main_image AS product_image,
               p.price AS product_price, p.stock AS product_stock
        FROM cart_items ci
        JOIN products p ON ci.product_id = p.id
        WHERE ci.user_id = #{userId}
        ORDER BY ci.created_at DESC
    """)
    List<CartItem> findByUserId(Long userId);

    // 查某用户的勾选项（结算用）
    @Select("""
        SELECT ci.*, p.title AS product_title, p.main_image AS product_image,
               p.price AS product_price, p.stock AS product_stock
        FROM cart_items ci
        JOIN products p ON ci.product_id = p.id
        WHERE ci.user_id = #{userId} AND ci.checked = 1
    """)
    List<CartItem> findCheckedByUserId(Long userId);

    // 查单条（判断是否已存在）
    @Select("SELECT * FROM cart_items WHERE user_id = #{userId} AND product_id = #{productId}")
    CartItem findByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    // 新增（如果已存在由 Service 判断走 update）
    @Insert("INSERT INTO cart_items (user_id, product_id, quantity, checked) " +
            "VALUES (#{userId}, #{productId}, #{quantity}, #{checked})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CartItem item);

    // 更新数量
    @Update("UPDATE cart_items SET quantity = #{quantity} WHERE id = #{id} AND user_id = #{userId}")
    int updateQuantity(@Param("id") Long id, @Param("userId") Long userId, @Param("quantity") Integer quantity);

    // 勾选/取消勾选
    @Update("UPDATE cart_items SET checked = #{checked} WHERE id = #{id} AND user_id = #{userId}")
    int updateChecked(@Param("id") Long id, @Param("userId") Long userId, @Param("checked") Boolean checked);

    // 全选/取消全选
    @Update("UPDATE cart_items SET checked = #{checked} WHERE user_id = #{userId}")
    int updateAllChecked(@Param("userId") Long userId, @Param("checked") Boolean checked);

    // 删除
    @Delete("DELETE FROM cart_items WHERE id = #{id} AND user_id = #{userId}")
    int deleteById(@Param("id") Long id, @Param("userId") Long userId);

    // 清空勾选项（下单后从购物车移除）
    @Delete("DELETE FROM cart_items WHERE user_id = #{userId} AND checked = 1")
    int deleteCheckedByUserId(Long userId);
}
