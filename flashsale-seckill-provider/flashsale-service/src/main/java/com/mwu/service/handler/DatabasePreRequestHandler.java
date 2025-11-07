package com.mwu.service.handler;

import com.mwu.core.util.pojo.dto.SeckillWebMockRequestDTO;
import com.mwu.service.entity.Seckill;
import com.mwu.service.entity.SuccessKilled;

import com.mwu.service.repository.SeckillRepository;
import com.mwu.service.repository.SuccessKillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class DatabasePreRequestHandler extends AbstractPreRequestHandler {
    @Autowired
    private SeckillRepository seckillMapper;
    @Autowired
    private SuccessKillRepository successKilledMapper;
    @Override
    public void handle(SeckillWebMockRequestDTO request) {
        Seckill entity = new Seckill();
        entity.setId(request.getSeckillId());
        entity.setNumber(request.getSeckillCount());
        seckillMapper.save(entity);

        // 清理已成功秒杀记录
        SuccessKilled example = new SuccessKilled();
        example.setSeckillId(request.getSeckillId());
        successKilledMapper.deleteBySeckillId(request.getSeckillId());
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
