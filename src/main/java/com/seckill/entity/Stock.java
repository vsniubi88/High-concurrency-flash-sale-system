package com.seckill.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_stock")
public class Stock {
    private Long id;
    private Long productId;
    private Integer stockNum;
    private Integer quantity;

    public Object getVersion() {
        return stockNum;
    }


}