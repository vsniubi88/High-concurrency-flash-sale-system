package com.seckill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seckill.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    @Update("UPDATE t_order SET status = 2, update_time = NOW() WHERE id = #{orderId} AND status = 0")
    int cancelOrder(Long orderId);

    @Select("SELECT COUNT(*) FROM t_order WHERE user_id = #{userId} AND product_id = #{productId} AND status = 0")
    int countByUserIdAndProductId(Long userId, Long productId);
}