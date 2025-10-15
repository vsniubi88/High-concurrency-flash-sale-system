package com.seckill.service;

public interface OrderService {
    void createOrder(Long userId, Long productId);
    void cancelOrder(Long orderId);
}