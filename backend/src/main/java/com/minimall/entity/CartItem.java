package com.minimall.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItem {
    private Long id;
    private Long userId;
    private Long productId;
    private Integer quantity;
    private Boolean checked;

    // 关联展示字段
    private String productTitle;
    private String productImage;
    private BigDecimal productPrice;
    private Integer productStock;
    private BigDecimal subtotal;    // 小计 = price × quantity
}
