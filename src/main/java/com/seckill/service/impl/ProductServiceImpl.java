package com.seckill.service.impl;

import com.seckill.dto.ProductDTO;
import com.seckill.entity.Product;
import com.seckill.mapper.ProductMapper;
import com.seckill.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public ProductServiceImpl(ProductMapper productMapper, RedisTemplate<String, Object> redisTemplate) {
        this.productMapper = productMapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public ProductDTO getProductById(Long id) {
        String key = "product:" + id;
        // 先查Redis缓存
        Object cachedValue = redisTemplate.opsForValue().get(key);  // 修改这里，先获取为Object
        if (cachedValue instanceof ProductDTO) {  // 添加类型检查
            return (ProductDTO) cachedValue;
        }

        // 缓存未命中，查询数据库
        Product product = productMapper.getProductWithStock(id);
        if (product == null) {
            return null;
        }

        // 转换为DTO
        ProductDTO productDTO = new ProductDTO();
    
        // 存入Redis，设置30分钟过期
        redisTemplate.opsForValue().set(key, productDTO, 30, TimeUnit.MINUTES);
    
        return productDTO;
    }


  @Override
  public void preloadCache() {
      // 预热ID为1的商品数据到Redis
      ProductDTO productDTO = getProductById(1L);
      if (productDTO != null) {
          String key = "product:1";
          redisTemplate.opsForValue().set(key, productDTO, 30, TimeUnit.MINUTES);
      }
  }

}