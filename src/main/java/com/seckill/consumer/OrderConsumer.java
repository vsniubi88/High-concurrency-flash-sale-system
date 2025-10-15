package com.seckill.consumer;

import com.seckill.message.OrderMessage;
import com.seckill.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderConsumer {

    private final OrderService orderService;

    public OrderConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @RabbitListener(queues = "seckill.queue")
    public void handleOrder(OrderMessage message) {
        try {
            orderService.createOrder(message.getUserId(), message.getProductId());
            log.info("订单创建成功: userId={}, productId={}", message.getUserId(), message.getProductId());
        } catch (Exception e) {
            log.error("订单创建失败", e);
        }
    }

    @RabbitListener(queues = "seckill.delay.queue")
    public void handleDelayOrder(Long orderId) {
        try {
            orderService.cancelOrder(orderId);
            log.info("超时未支付，订单已取消: orderId={}", orderId);
        } catch (Exception e) {
            log.error("订单取消失败", e);
        }
    }
}