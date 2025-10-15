package com.seckill.service.impl;

import com.seckill.entity.Order;
import com.seckill.entity.Product;
import com.seckill.mapper.OrderMapper;
import com.seckill.mapper.ProductMapper;
import com.seckill.mapper.StockMapper;
import com.seckill.service.OrderService;
import com.seckill.util.SnowflakeIdGenerator;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final StockMapper stockMapper;
    private final RabbitTemplate rabbitTemplate;
    private final SnowflakeIdGenerator snowflakeIdGenerator;

    public OrderServiceImpl(OrderMapper orderMapper,
                          ProductMapper productMapper,
                          StockMapper stockMapper,
                          RabbitTemplate rabbitTemplate,
                          SnowflakeIdGenerator snowflakeIdGenerator) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.stockMapper = stockMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.snowflakeIdGenerator = snowflakeIdGenerator;
    }

    @Override
    @Transactional
    public void createOrder(Long userId, Long productId) {
        // 查询商品信息
        Product product = productMapper.getProductWithStock(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        // 创建订单
        Order order = new Order();
        order.setId(snowflakeIdGenerator.nextId());
        order.setUserId(userId);
        order.setProductId(productId);
        order.setPrice(product.getProductPrice());
        order.setStatus(0); // 未支付
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());
        
        orderMapper.insert(order);

        // 发送延迟消息，30分钟后检查订单状态
        rabbitTemplate.convertAndSend("seckill.exchange", "seckill.delay", order.getId(),
            message -> {
                message.getMessageProperties().setDelay(30 * 60 * 1000); // 30分钟
                return message;
            });
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId) {
        // 更新订单状态为已取消
        if (orderMapper.cancelOrder(orderId) > 0) {
            // 回补库存
            Order order = orderMapper.selectById(orderId);
            stockMapper.increaseStock(order.getProductId());
        }
    }
}