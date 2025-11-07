// java
package com.mwu.service.impl.dubbo;

import com.mwu.api.dto.GoodsDTO;
import com.mwu.api.service.GoodsEsService;
import com.mwu.api.service.GoodsService;
import com.mwu.api.vo.GoodsVO;
import com.mwu.service.entity.Goods;
import com.mwu.service.repository.GoodsRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class GoodsServiceImpl implements GoodsService {
    @Resource
    private GoodsEsService goodsEsService;
    @Resource
    private GoodsRepository goodsRepository;

    @Override
    public void uploadGoodsPhoto(long goodsId, String fileUrl) {
        Goods goods = new Goods();
        goods.setGoodsId((int) goodsId);
        goods.setPhotoUrl(fileUrl);
        log.info(goods.toString());
        goodsRepository.save(goods);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addGoods(GoodsVO goods) {
        Goods entity = new Goods();
        BeanUtils.copyProperties(goods, entity);
        goodsRepository.save(entity);

        GoodsDTO goodsDto = new GoodsDTO();
        // 简单 ID 生成，若有更可靠方案请替换
        goodsDto.setId(System.currentTimeMillis());
        BeanUtils.copyProperties(goods, goodsDto);
        try {
            goodsEsService.save(goodsDto);
        } catch (Exception e) {
            log.warn("es服务不可用，请检查！", e);
        }
    }

    @Override
    public GoodsVO findById(Serializable id) {
        Integer intId;
        if (id instanceof Number) {
            intId = ((Number) id).intValue();
        } else {
            intId = Integer.valueOf(String.valueOf(id));
        }
        Goods byId = goodsRepository.findById(Long.valueOf(intId)).orElse(null);
        if (byId == null) return null;
        GoodsVO vo = new GoodsVO();
        BeanUtils.copyProperties(byId, vo);
        return vo;
    }

    @Override
    public List<GoodsVO> findMany() {
        return goodsRepository.findAll().stream()
                .map(e -> {
                    GoodsVO vo = new GoodsVO();
                    BeanUtils.copyProperties(e, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }
}
