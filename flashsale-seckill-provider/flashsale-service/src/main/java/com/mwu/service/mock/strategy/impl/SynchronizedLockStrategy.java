package com.mwu.service.mock.strategy.impl;

import com.mwu.api.dto.SeckillMockRequestDTO;
import com.mwu.api.dto.SeckillMockResponseDTO;
import com.mwu.core.util.enums.Events;
import com.mwu.core.util.enums.States;
import com.mwu.service.entity.Seckill;
import com.mwu.service.entity.SuccessKilled;


import com.mwu.service.mock.strategy.GoodsKillStrategy;
import com.mwu.service.repository.SeckillRepository;
import com.mwu.service.repository.SuccessKillRepository;
import com.mwu.service.util.StateMachineService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static com.mwu.core.util.enums.SeckillSolutionEnum.SYCHRONIZED;
import static com.mwu.service.common.constant.CommonConstant.DEFAULT_BINDING_NAME;

/**
 * 
 * 
 */
@Component
@Slf4j
public class SynchronizedLockStrategy implements GoodsKillStrategy {
    @Autowired
    private SeckillRepository seckillMapper;
    @Autowired
    private SuccessKillRepository successKilledMapper;
    @Autowired
    private StreamBridge streamBridge;
    @Resource
    private StateMachineService stateMachineService;

    private final ConcurrentHashMap<Long, Object> seckillIdList = new ConcurrentHashMap<>();

    @Override
    public void execute(SeckillMockRequestDTO requestDto) {
        Long seckillId = requestDto.getSeckillId();
        String userId = requestDto.getPhoneNumber();
        // 此处已优化，锁单个商品而不是整个方法
        Object seckillMonitor = seckillIdList.get(seckillId);
        if (seckillMonitor == null) {
            Object value = new Object();
            seckillIdList.put(seckillId, value);
        }
        synchronized (seckillIdList.get(seckillId)) {
            Optional<Seckill> seckillt = seckillMapper.findById(seckillId);
            if (seckillt.isEmpty()) {
                throw new RuntimeException("秒杀活动不存在！");
            }
            Seckill seckill = seckillt.get();
            if (seckill.getNumber() > 0) {
                seckillMapper.reduceNumber(seckillId, new Date());
                SuccessKilled record = new SuccessKilled();
                record.setSeckillId(seckillId);
                record.setUserPhone(String.valueOf(userId));
                record.setStatus(1);
                record.setCreateTime(new Date());
                successKilledMapper.save(record);
            } else {
                if (stateMachineService.checkState(seckillId, States.IN_PROGRESS)) {
                    stateMachineService.feedMachine(Events.ACTIVITY_CALCULATE, seckillId);
                    streamBridge.send(DEFAULT_BINDING_NAME, MessageBuilder.withPayload(
                                    SeckillMockResponseDTO
                                            .builder()
                                            .seckillId(seckillId)
                                            .status(true)
                                            .note(SYCHRONIZED.getName())
                                            .taskId(requestDto.getTaskId())
                                            .build())
                            .build());
                }
                if (log.isDebugEnabled()) {
                    log.debug("库存不足，无法继续秒杀！");
                }
            }
        }
    }
}
