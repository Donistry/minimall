package com.minimall.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Order {
    private Long id;
    private String orderNo;
    private Long userId;
    private BigDecimal totalAmount;
    private String status;
    private String addressSnapshot;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 关联字段
    private List<OrderItem> items;
}
