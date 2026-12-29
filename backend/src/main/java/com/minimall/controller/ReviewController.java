package com.minimall.controller;

import com.minimall.dto.Result;
import com.minimall.service.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    private Long getUserId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    // GET /api/products/1/reviews?page=1&size=10
    @GetMapping("/products/{productId}/reviews")
    public Result<?> getReviews(@PathVariable Long productId,
                                @RequestParam(defaultValue = "1") int page,
                                @RequestParam(defaultValue = "10") int size) {
        return reviewService.getProductReviews(productId, page, size);
    }

    // POST /api/products/1/reviews  body: {"orderId": 3, "rating": 5, "content": "..."}
    @PostMapping("/products/{productId}/reviews")
    public Result<?> createReview(HttpServletRequest request,
                                   @PathVariable Long productId,
                                   @RequestBody Map<String, Object> body) {
        Long orderId = Long.parseLong(body.get("orderId").toString());
        Integer rating = Integer.parseInt(body.get("rating").toString());
        String content = body.getOrDefault("content", "").toString();
        return reviewService.createReview(getUserId(request), orderId, productId, rating, content);
    }
}
