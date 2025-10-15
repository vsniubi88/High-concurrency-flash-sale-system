package com.seckill.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class Order {
    private Long id;          // 雪花算法生成
    private Long userId;      // 用户ID
    private Long productId;   // 商品ID
    private BigDecimal price; // 订单金额
    private Integer status;   // 订单状态：0-未支付，1-已支付，2-已取消
    private Date createTime;  // 创建时间
    private Date updateTime;  // 更新时间
}