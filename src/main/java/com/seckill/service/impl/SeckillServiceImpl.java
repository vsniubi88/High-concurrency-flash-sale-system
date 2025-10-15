package com.seckill.service.impl;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.seckill.entity.Stock;
import com.seckill.mapper.OrderMapper;
import com.seckill.mapper.StockMapper;
import com.seckill.message.OrderMessage;
import com.seckill.service.SeckillService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class SeckillServiceImpl implements SeckillService {

    private final StringRedisTemplate redisTemplate;
    private final RedissonClient redissonClient;
    private final RabbitTemplate rabbitTemplate;
    private final OrderMapper orderMapper;
    private final StockMapper stockMapper;

    public SeckillServiceImpl(StringRedisTemplate redisTemplate,
                            RedissonClient redissonClient,
                            RabbitTemplate rabbitTemplate,
                            OrderMapper orderMapper,
                            StockMapper stockMapper) {
        this.redisTemplate = redisTemplate;
        this.redissonClient = redissonClient;
        this.rabbitTemplate = rabbitTemplate;
        this.orderMapper = orderMapper;
        this.stockMapper = stockMapper;
    }

    @Override
    @SentinelResource(value = "seckill", blockHandler = "blockHandler")
    public boolean seckill(Long userId, Long productId) {
        // 1. 校验用户是否已下单
        if (orderMapper.countByUserIdAndProductId(userId, productId) > 0) {
            throw new RuntimeException("您已经下过单了");
        }

        // 2. Redis预扣减库存
        String stockKey = "stock:" + productId;
        Long stock = redisTemplate.opsForValue().decrement(stockKey);
        if (stock < 0) {
            // 恢复库存
            redisTemplate.opsForValue().increment(stockKey);
            throw new RuntimeException("库存不足");
        }

        // 3. 获取分布式锁
        String lockKey = "seckill:lock:" + productId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁
            if (!lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                throw new RuntimeException("获取锁失败");
            }

            // 4. 查询并更新数据库库存（乐观锁）
            Stock stoc = stockMapper.selectByProductId(productId);
            int result = stockMapper.decreaseStock(productId, stoc.getVersion());
            if (result == 0) {
                throw new RuntimeException("扣减库存失败");
            }

            // 5. 发送消息到MQ
            rabbitTemplate.convertAndSend("seckill.exchange", "seckill.order", 
                new OrderMessage(userId, productId));

            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("系统繁忙");
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public String blockHandler(Long userId, Long productId, BlockException ex) {
        return "当前请求人数过多，请稍后再试";
    }
}