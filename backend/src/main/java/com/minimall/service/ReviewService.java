package com.minimall.service;

import com.minimall.dto.Result;
import com.minimall.entity.Review;
import com.minimall.mapper.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    // 查商品评价列表
    public Result<?> getProductReviews(Long productId, int page, int size) {
        int offset = (page - 1) * size;
        List<Review> reviews = reviewMapper.findByProductId(productId, offset, size);
        int total = reviewMapper.countByProductId(productId);
        Double avgRating = reviewMapper.avgRating(productId);

        Map<String, Object> data = new HashMap<>();
        data.put("list", reviews);
        data.put("total", total);
        data.put("avgRating", avgRating != null ? String.format("%.1f", avgRating) : "0.0");
        return Result.success(data);
    }

    // 提交评价
    public Result<?> createReview(Long userId, Long orderId, Long productId,
                                   Integer rating, String content) {
        // 校验评分
        if (rating == null || rating < 1 || rating > 5) {
            return Result.error("评分必须在 1-5 之间");
        }

        // 检查是否已评价
        Review existing = reviewMapper.findByUserAndProduct(userId, productId);
        if (existing != null) {
            return Result.error("该商品已评价过");
        }

        Review review = new Review();
        review.setUserId(userId);
        review.setOrderId(orderId);
        review.setProductId(productId);
        review.setRating(rating);
        review.setContent(content);

        reviewMapper.insert(review);
        return Result.success("评价成功");
    }
}
