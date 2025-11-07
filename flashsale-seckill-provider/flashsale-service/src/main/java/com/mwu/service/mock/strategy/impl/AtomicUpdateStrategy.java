package com.mwu.service.mock.strategy.impl;

import com.mwu.api.dto.SeckillMockRequestDTO;
import com.mwu.service.inner.SeckillExecutor;
import com.mwu.service.mock.strategy.GoodsKillStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.mwu.core.util.enums.SeckillSolutionEnum.ATOMIC_UPDATE;

/**
 * 
 *
 */
@Component
@Slf4j
public class AtomicUpdateStrategy implements GoodsKillStrategy {
    @Autowired
    private SeckillExecutor seckillExecutor;

    @Override
    public void execute(SeckillMockRequestDTO requestDto) {
        seckillExecutor.dealSeckill(requestDto.getSeckillId(), requestDto.getPhoneNumber(), ATOMIC_UPDATE.getName(), requestDto.getTaskId());
    }
}
