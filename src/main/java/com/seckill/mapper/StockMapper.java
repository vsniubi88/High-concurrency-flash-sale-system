package com.seckill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seckill.entity.Stock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface StockMapper extends BaseMapper<Stock> {
    @Update("UPDATE t_stock SET stock_num = stock_num - 1 WHERE product_id = #{productId} AND stock_num > 0")
    int decreaseStock(Long productId, Object version);

    @Update("UPDATE t_stock SET stock_num = stock_num + 1 WHERE product_id = #{productId}")
    int increaseStock(Long productId);

    Stock selectByProductId(Long productId);
}