package com.mwu.service.common;


import com.mwu.service.entity.Seckill;
import com.mwu.service.repository.SeckillRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 
 *
 */
@Component
@Slf4j
public class RedisService {
    @Autowired
    private SeckillRepository seckillMapper;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private StringRedisTemplate stringRedisTemplate;


    public Seckill getSeckill(long seckillId) {
        String key = "seckill:" + seckillId;
        Seckill seckill = (Seckill) redisTemplate.opsForValue().get(key);
        if (seckill != null) {
            return seckill;
        } else {
            Optional<Seckill> seckillt = seckillMapper.findById(seckillId);
            if (seckillt.isEmpty()) {
                throw new RuntimeException("秒杀活动不存在！");
            }
            Seckill seckill1 = seckillt.get();
            putSeckill(seckill1);
            return seckill1;
        }
    }

    public void putSeckill(Seckill seckill) {
        String key = "seckill:" + seckill.getId();
        int timeout = 60;
        redisTemplate.opsForValue().set(key, seckill, timeout, TimeUnit.SECONDS);
    }

    public void removeSeckill(long seckillId) {
        String key = "seckill:" + seckillId;
        redisTemplate.delete(key);
        redisTemplate.delete(String.valueOf(seckillId));
    }

    /**
     * 设置秒杀活动已结束
     *
     * @param seckillId
     */
    public Boolean setSeckillEndFlag(long seckillId, String taskId) {
        return stringRedisTemplate.opsForValue().setIfAbsent("goodskill:seckill:end:notice" + seckillId + ":" + taskId, "1");
    }

    /**
     * 清除秒杀活动结束标识
     *
     * @param seckillId
     */
    public Boolean clearSeckillEndFlag(long seckillId, String taskId) {
        return stringRedisTemplate.delete("goodskill:seckill:end:notice" + seckillId + ":" + taskId);
    }

}
