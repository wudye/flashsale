package com.mwu.service.impl;


import com.fasterxml.jackson.annotation.OptBoolean;
import com.mwu.api.vo.SeckillVO;
import com.mwu.service.entity.Goods;
import com.mwu.service.entity.Seckill;
import com.mwu.service.repository.GoodsRepository;
import com.mwu.service.repository.SeckillRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <p>
 * 秒杀成功明细表 服务实现类
 * </p>
 *
 * 
 * 
 */
@Service

public class SuccessKilledServiceImpl {

    private final GoodsRepository goodsRepository;
    private final SeckillRepository repository;

    public SuccessKilledServiceImpl(GoodsRepository goodsRepository, SeckillRepository repository) {
        this.goodsRepository = goodsRepository;
        this.repository = repository;
    }

    public Page<SeckillVO> getSeckillList(int offset, int limit, String goodsName) {
        Pageable pageable = PageRequest.of(Math.max(0, offset), Math.max(1, limit));

        Optional<Goods> goods = goodsRepository.findByName(goodsName);
        if (goods.isEmpty()) {
            return Page.empty(pageable);

        }
        Integer goodsId = goods.get().getGoodsId();


        Page<Seckill> page = (goodsName == null || goodsName.isEmpty())
                ? repository.findAll(pageable)
                : repository.findByGoodsIdContains(goodsId, pageable);

        return page.map(entity -> {
            SeckillVO vo = new SeckillVO();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        });
    }


}
