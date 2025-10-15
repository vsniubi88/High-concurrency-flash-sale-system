package com.seckill.controller;

import com.seckill.service.SeckillService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SeckillController {

    private final SeckillService seckillService;

    public SeckillController(SeckillService seckillService) {
        this.seckillService = seckillService;
    }

    @PostMapping("/seckill")
    public String seckill(@RequestBody SeckillRequest request) { // 用@RequestBody接收JSON
        try {
            boolean result = seckillService.seckill(request.getUserId(), request.getProductId());
            return result ? "秒杀成功" : "秒杀失败";
        } catch (Exception e) {
            return "秒杀失败：" + e.getMessage();
        }
    }
}