package com.seckill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seckill.entity.Product;
import org.apache.ibatis.annotations.Param;

public interface ProductMapper extends com.baomidou.mybatisplus.core.mapper.BaseMapper<Product> {
    /**
     * 关联查询商品和库存信息
     * @param id 商品ID
     * @return 商品信息（包含库存）
     */
    Product getProductWithStock(@Param("id") Long id);
}