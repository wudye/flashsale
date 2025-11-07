// java
package com.mwu.service.mock.strategy.impl;

import com.mwu.api.dto.SeckillMockRequestDTO;
import com.mwu.service.inner.SeckillExecutor;
import com.mwu.service.mock.strategy.GoodsKillStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

import static com.mwu.core.util.enums.SeckillSolutionEnum.ATOMIC_UPDATE;

/**
 * 使用 Resilience4j RateLimiter 替换 Sentinel 限流
 */
@Component
@Slf4j
public class SentinelLimitStrategy implements GoodsKillStrategy {
    @Autowired
    private SeckillExecutor seckillExecutor;

    @Override
    @RateLimiter(name = "limit", fallbackMethod = "exceptionHandler")
    public void execute(SeckillMockRequestDTO requestDto) {
        seckillExecutor.dealSeckill(
                requestDto.getSeckillId(),
                requestDto.getPhoneNumber(),
                ATOMIC_UPDATE.getName(),
                requestDto.getTaskId()
        );
    }

    // fallback 方法签名必须与原方法参数一致并额外接收 Throwable
    public void exceptionHandler(SeckillMockRequestDTO requestDto, Throwable ex) {
        log.error("限流或执行失败 seckillId={} phone={} taskId={} err={}",
                requestDto != null ? requestDto.getSeckillId() : null,
                requestDto != null ? requestDto.getPhoneNumber() : null,
                requestDto != null ? requestDto.getTaskId() : null,
                ex == null ? "null" : ex.toString());
    }
}
