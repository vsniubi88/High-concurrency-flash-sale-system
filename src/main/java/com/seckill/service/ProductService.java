package com.seckill.service;

import com.seckill.dto.ProductDTO;

public interface ProductService {
    /**
     * 根据ID获取商品信息
     * @param id 商品ID
     * @return 商品DTO
     */
    ProductDTO getProductById(Long id);

    /**
     * 预热商品缓存
     */
    void preloadCache();
}