package com.seckill.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ProductDTO {
    private Long id;
    private String name;            // 修改字段名
    private String title;           // 修改字段名
    private String img;             // 修改字段名
    private String detail;          // 修改字段名
    private BigDecimal price;       // 修改字段名
    private Integer status;
    
    // 库存信息
    private Integer availableStock; // 修改字段名
    
    private Date createTime;
    private Date updateTime;
}