package com.seckill.config; // 放在config包下

import com.seckill.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component // 标记为Spring组件，确保被扫描
public class SeckillStartupRunner implements CommandLineRunner {

    @Autowired
    private ProductService productService;

    @Override
    public void run(String... args) throws Exception {
        // 项目启动后自动执行缓存预热
        productService.preloadCache();
        System.out.println("商品缓存预热完成");
    }
}