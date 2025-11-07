package com.mwu.service.mock.strategy.impl;

import com.mwu.api.dto.SeckillMockRequestDTO;
import com.mwu.service.inner.SeckillExecutor;
import com.mwu.service.mock.strategy.GoodsKillStrategy;
import com.mwu.service.util.ZookeeperLockUtil;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.recipes.locks.InterProcessMutex;
import org.springframework.stereotype.Component;

import static com.mwu.core.util.enums.SeckillSolutionEnum.ZOOKEEPER_LOCK;

/**
 * 
 * 
 */
@Component
@Slf4j
public class ZookeeperLockStrategy implements GoodsKillStrategy {
    @Resource
    private ZookeeperLockUtil zookeeperLockUtil;
    @Resource
    private SeckillExecutor seckillExecutor;

    @Override
    @SneakyThrows
    public void execute(SeckillMockRequestDTO requestDto) {
        long seckillId = requestDto.getSeckillId();
        InterProcessMutex lock = zookeeperLockUtil.lock(seckillId);
        if (lock != null) {
            try {
                seckillExecutor.dealSeckill(seckillId, requestDto.getPhoneNumber(), ZOOKEEPER_LOCK.getName(), requestDto.getTaskId());
            } finally {
                lock.release();
            }
        }
    }
}
