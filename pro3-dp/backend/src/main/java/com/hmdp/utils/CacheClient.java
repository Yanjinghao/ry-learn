package com.hmdp.utils;

import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Component
public class CacheClient {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    // 把对象转成 JSON 写入 Redis，并设置过期时间
    public void set(String key, Object value, Long time, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(value), time, unit);
    }

    // 逻辑过期：过期时间放在 JSON 里，Redis 键本身不过期
    public void setWithLogicalExpire(String key, Object value, Long time, TimeUnit unit) {
        RedisData redisData = new RedisData();
        redisData.setData(value);
        redisData.setExpireTime(LocalDateTime.now().plusSeconds(unit.toSeconds(time)));
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(redisData));
    }

    // 带空值缓存的查询，解决缓存穿透
    public <R, ID> R queryWithPassThrough(String keyPrefix, ID id, Class<R> type,
                                          Function<ID, R> dbFallback, Long time, TimeUnit unit) {
        String key = keyPrefix + id;
        // 1. 查 Redis
        String json = stringRedisTemplate.opsForValue().get(key);
        // 2. 命中正常缓存
        if (StrUtil.isNotBlank(json)) {
            return JSONUtil.toBean(json, type);
        }
        // 3. 命中空字符串
        if (json != null) {
            return null;
        }
        // 4. 调用传进来的函数查数据库
        R r = dbFallback.apply(id);
        // 5. 数据库没有，缓存空字符串
        if (r == null) {
            stringRedisTemplate.opsForValue().set(key, "", RedisConstants.CACHE_NULL_TTL, TimeUnit.MINUTES);
            return null;
        }
        // 6. 写入缓存并返回
        set(key, r, time, unit);
        return r;
    }

    // 带互斥锁的查询，解决缓存击穿
    public <R, ID> R queryWithMutex(String keyPrefix, ID id, Class<R> type,
                                    Function<ID, R> dbFallback, Long time, TimeUnit unit) {
        String key = keyPrefix + id;
        String lockKey = RedisConstants.LOCK_SHOP_KEY + id;
        while (true) {
            // 1. 查 Redis，命中就直接返回
            String json = stringRedisTemplate.opsForValue().get(key);
            if (StrUtil.isNotBlank(json)) {
                return JSONUtil.toBean(json, type);
            }
            if (json != null) {
                return null;
            }
            // 2. 未命中，尝试加锁
            if (tryLock(lockKey)) {
                try {
                    // 3. 再查一次缓存，仍没有才查数据库并写缓存
                    return queryWithPassThrough(keyPrefix, id, type, dbFallback, time, unit);
                } finally {
                    // 4. 释放锁
                    unlock(lockKey);
                }
            }
            // 5. 没抢到锁，休眠 50 毫秒后重试
            ThreadUtil.sleep(50);
        }
    }

    private boolean tryLock(String key) {
        Boolean flag = stringRedisTemplate.opsForValue()
                .setIfAbsent(key, "1", RedisConstants.LOCK_SHOP_TTL, TimeUnit.SECONDS);
        return BooleanUtil.isTrue(flag);
    }

    private void unlock(String key) {
        stringRedisTemplate.delete(key);
    }
}