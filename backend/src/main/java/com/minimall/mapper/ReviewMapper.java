package com.minimall.mapper;

import com.minimall.entity.Review;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReviewMapper {

    // 查商品评价（带用户昵称）
    @Select("""
        SELECT r.*, u.nickname, u.username
        FROM reviews r
        JOIN users u ON r.user_id = u.id
        WHERE r.product_id = #{productId}
        ORDER BY r.created_at DESC
        LIMIT #{offset}, #{limit}
    """)
    List<Review> findByProductId(@Param("productId") Long productId,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    // 查商品评价总数
    @Select("SELECT COUNT(*) FROM reviews WHERE product_id = #{productId}")
    int countByProductId(Long productId);

    // 查商品平均评分
    @Select("SELECT IFNULL(AVG(rating), 0) FROM reviews WHERE product_id = #{productId}")
    Double avgRating(Long productId);

    // 查某用户是否已评价某商品（通过订单）
    @Select("""
        SELECT r.* FROM reviews r
        JOIN orders o ON r.order_id = o.id
        WHERE r.product_id = #{productId} AND r.user_id = #{userId}
    """)
    Review findByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    // 新增评价
    @Insert("INSERT INTO reviews (order_id, product_id, user_id, rating, content) " +
            "VALUES (#{orderId}, #{productId}, #{userId}, #{rating}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Review review);
}
