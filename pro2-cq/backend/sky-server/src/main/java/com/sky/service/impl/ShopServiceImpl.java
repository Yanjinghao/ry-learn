package com.sky.service.impl;

import com.sky.service.ShopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class ShopServiceImpl implements ShopService {

    private static final String KEY = "SHOP_STATUS";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void setStatus(Integer status) {
        redisTemplate.opsForValue().set(KEY, status);
    }

    @Override
    public Integer getStatus() {
        Object value = redisTemplate.opsForValue().get(KEY);
        if (value == null) {
            return 0;
        }
        // 取出的可能是 Integer，也可能是别的数字类型，统一转成 Integer
        return Integer.valueOf(value.toString());
    }
}