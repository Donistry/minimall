package com.minimall.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Product {
    private Long id;
    private Long shopId;
    private Long categoryId;
    private String title;
    private String subtitle;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer sales;
    private String mainImage;
    private String detail;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 关联字段（列表展示用，不存数据库）
    private String shopName;
    private String categoryName;
    private List<String> images;    // 商品图片列表
}
