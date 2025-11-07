package com.mwu.service.mock.strategy;

import com.mwu.api.dto.SeckillMockRequestDTO;

/**
 * 秒杀策略接口
 *
 * 
 */
public interface GoodsKillStrategy {

    /**
     * 执行秒杀
     *
     * @param requestDto 秒杀请求
     */
    void execute(SeckillMockRequestDTO requestDto);
}
