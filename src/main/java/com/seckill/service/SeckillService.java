package com.seckill.service;

import com.alibaba.csp.sentinel.slots.block.BlockException;

public interface SeckillService {
    /**
     * 执行秒杀
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 秒杀结果
     */
    boolean seckill(Long userId, Long productId);
    
    /**
     * 限流处理
     */
    String blockHandler(Long userId, Long productId, BlockException ex);
}