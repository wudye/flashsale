package com.mwu.service.mock.strategy.impl;

import com.mwu.api.dto.SeckillMockRequestDTO;
import com.mwu.core.util.enums.Events;
import com.mwu.service.entity.Seckill;
import com.mwu.service.entity.SuccessKilled;

import com.mwu.service.mock.strategy.GoodsKillStrategy;
import com.mwu.service.repository.SeckillRepository;
import com.mwu.service.repository.SuccessKillRepository;
import com.mwu.service.util.StateMachineService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;


/**
 * 数据库原子性更新+canal 数据库binlog日志监听秒杀结果 秒杀策略
 *
 * 
 * 
 */
@Component
@Slf4j
public class AtomicWithCanalStrategy implements GoodsKillStrategy {

    @Resource
    private SeckillRepository seckillMapper;
    @Resource
    private SuccessKillRepository successKilledMapper;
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
            Optional<Seckill> seckill = seckillMapper.findById(seckillId);
            if (seckill.get().getNumber() > 0) {
                seckillMapper.reduceNumber(seckillId, new Date());
                SuccessKilled record = new SuccessKilled();
                record.setSeckillId(seckillId);
                record.setUserPhone(String.valueOf(userId));
                record.setStatus(1);
                record.setCreateTime(new Date());
                successKilledMapper.save(record);
            } else {
                stateMachineService.feedMachine(Events.ACTIVITY_CALCULATE, seckillId);
                if (log.isDebugEnabled()) {
                    log.debug("#execute 库存不足，无法继续秒杀！");
                }
            }
        }
    }
}
