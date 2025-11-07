// java
package com.mwu.service.impl.dubbo;

import com.mwu.api.dto.*;
import com.mwu.api.service.GoodsService;
import com.mwu.api.service.SeckillService;
import com.mwu.api.vo.GoodsVO;
import com.mwu.api.vo.SeckillVO;
import com.mwu.core.util.enums.Events;
import com.mwu.core.util.exception.SeckillCloseException;
import com.mwu.core.util.pojo.dto.SeckillWebMockRequestDTO;
import com.mwu.core.util.util.MD5Util;
import com.mwu.order.api.OrderService;
import com.mwu.service.common.RedisService;
import com.mwu.service.common.enums.GoodsKillStrategyEnum;
import com.mwu.service.entity.Goods;
import com.mwu.service.entity.Seckill;
import com.mwu.service.entity.SuccessKilled;
import com.mwu.service.handler.PreRequestPipeline;
import com.mwu.service.mock.strategy.GoodsKillStrategy;
import com.mwu.service.repository.GoodsRepository;
import com.mwu.service.repository.SeckillRepository;
import com.mwu.service.repository.SuccessKillRepository;
import com.mwu.service.util.StateMachineService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@RestController
@Service
public class SeckillServiceImpl implements SeckillService {
    @Resource
    private OrderService orderService;
    @Resource
    private SuccessKillRepository successKilledRepository;
    @Resource
    private RedisService redisService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private List<GoodsKillStrategy> goodskillStrategies;
    @Resource
    private SeckillService seckillService;
    @Resource
    private GoodsService goodsService;
    @Resource(name = "taskExecutor")
    private ThreadPoolExecutor taskExecutor;
    @Resource
    private SeckillRepository seckillRepository;
    @Resource
    private StateMachineService stateMachineService;
    @Resource
    private PreRequestPipeline preRequestPipeline;
    @Resource
    private org.springframework.cloud.stream.function.StreamBridge streamBridge;
    @org.springframework.beans.factory.annotation.Value("${alipay.qrcodeImagePath:1}")
    private String qrcodeImagePath;

    @Autowired
    private GoodsRepository goodsRepository;
    @Override
    public Page<SeckillVO> getSeckillList(int pageNum, int pageSize, String goodsName) {
        String key = "seckill:list:" + pageNum + ":" + pageSize + ":" + goodsName;
        ValueOperations valueOperations = redisTemplate.opsForValue();
        Object pageCache = valueOperations.get(key);
        Page<SeckillVO> page;


        if (Objects.isNull(pageCache)) {


            int pageIndex = Math.max(0, pageNum - 1);
            Pageable pageable = PageRequest.of(pageIndex, Math.max(1, pageSize));


            Optional<Goods> goods = goodsRepository.findByName(goodsName);
            if (goods.isEmpty()) {
                return Page.empty(pageable);

            }
            Integer goodsId = goods.get().getGoodsId();
            Page<Seckill> seckillPage = (StringUtils.isBlank(goodsName))
                    ? seckillRepository.findAll(pageable)
                    : seckillRepository.findByGoodsIdContains(goodsId, pageable);

            List<SeckillVO> collect = seckillPage.getContent().stream().map(it -> {
                SeckillVO seckillVO = new SeckillVO();
                BeanUtils.copyProperties(it, seckillVO);
                GoodsVO byId = goodsService.findById(it.getGoodsId());
                if (Objects.nonNull(byId)) {
                    seckillVO.setPhotoUrl(byId.getPhotoUrl());
                }
                return seckillVO;
            }).collect(Collectors.toList());

            page = new PageImpl<>(collect, seckillPage.getPageable(), seckillPage.getTotalElements());
            valueOperations.set(key, page, 5, TimeUnit.MINUTES);
        } else {
            //noinspection unchecked
            page = (Page<SeckillVO>) pageCache;
        }
        return page;
    }

    @Override
    public ExposerDTO exportSeckillUrl(long seckillId) {
        Seckill seckill = redisService.getSeckill(seckillId);
        Date startTime = seckill.getStartTime();
        Date endTime = seckill.getEndTime();
        Date nowTime = new Date();
        if (nowTime.getTime() < startTime.getTime() || nowTime.getTime() > endTime.getTime()) {
            return new ExposerDTO(false, seckillId, nowTime.getTime(), startTime.getTime(), endTime.getTime());
        }
        String md5 = MD5Util.getMD5(seckillId);
        return new ExposerDTO(true, md5, seckillId);
    }

    @Override
    public void deleteSuccessKillRecord(long seckillId) {
        successKilledRepository.deleteBySeckillId(seckillId);
    }

    @Override
    public void execute(SeckillMockRequestDTO requestDto, int strategyNumber) {
        goodskillStrategies.stream()
                .filter(n -> n.getClass().getName().startsWith(Objects.requireNonNull(GoodsKillStrategyEnum.stateOf(strategyNumber)).getClassName()))
                .findFirst().ifPresent(n -> n.execute(requestDto));
    }

    @Override
    public long getSuccessKillCount(Long seckillId) {
        long count = successKilledRepository.countBySeckillId(seckillId);
        if (count == 0) {
            try {
                count = orderService.count(seckillId);
            } catch (Exception e) {
                log.error("mongo服务不可用，请检查！", e);
                throw e;
            }
        }
        return count;
    }

    @Override
    public void prepareSeckill(Long seckillId, int seckillCount, String taskId) {
        SeckillWebMockRequestDTO request = new SeckillWebMockRequestDTO();
        request.setSeckillId(seckillId);
        request.setSeckillCount(seckillCount);
        request.setTaskId(taskId);
        preRequestPipeline.handle(request);
    }

    @Override
    public int reduceNumber(SuccessKilledDTO successKilled) {
        int count = 0;
        try {
            count = seckillService.reduceNumberInner(successKilled);
        } catch (Exception e) {
            log.warn(e.getMessage());
        }
        return count;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int reduceNumberInner(SuccessKilledDTO successKilled) {
        SuccessKilled entity = new SuccessKilled();
        BeanUtils.copyProperties(successKilled, entity);
        successKilledRepository.save(entity);

        // 原来 UpdateWrapper 的条件更新 => 用 repository 的 @Modifying 更新
        int update = seckillRepository.reduceNumber(entity.getSeckillId(), entity.getCreateTime());
        if (update <= 0) {
            throw new SeckillCloseException("seckill is closed");
        } else {
            return update;
        }
    }

    @Override
    public SeckillResponseDTO getQrcode(String fileName) throws IOException {
        SeckillResponseDTO seckillResponseDto = new SeckillResponseDTO();
        if (qrcodeImagePath == null) {
            qrcodeImagePath = System.getProperty("user.dir");
        }
        try (FileInputStream inputStream = new FileInputStream(qrcodeImagePath + "/" + fileName + ".png")) {
            byte[] data = inputStream.readAllBytes();
            seckillResponseDto.setData(data);
        }
        return seckillResponseDto;
    }

    @Override
    public SeckillInfoDTO getInfoById(Serializable seckillId) {
        SeckillInfoDTO seckillInfoDTO = new SeckillInfoDTO();
        SeckillVO seckill = seckillService.findById(seckillId);
        GoodsVO goods = goodsService.findById(seckill.getGoodsId());
        BeanUtils.copyProperties(seckill, seckillInfoDTO);
        seckillInfoDTO.setGoodsName(goods.getName());
        return seckillInfoDTO;
    }

    @Override
    public boolean endSeckill(Long seckillId) {
        return stateMachineService.feedMachine(Events.ACTIVITY_END, seckillId);
    }

    @Override
    public boolean removeBySeckillId(Serializable id) {
        Long longId = (id instanceof Number) ? ((Number) id).longValue() : Long.valueOf(String.valueOf(id));
        seckillRepository.deleteById(longId);
        return true;
    }

    @Override
    public boolean save(SeckillVO seckill) {
        Seckill entity = new Seckill();
        BeanUtils.copyProperties(seckill, entity);
        seckillRepository.save(entity);
        return true;
    }

    @Override
    public SeckillVO findById(Serializable id) {
        Long longId = (id instanceof Number) ? ((Number) id).longValue() : Long.valueOf(String.valueOf(id));
        return seckillRepository.findById(longId)
                .map(entity -> {
                    SeckillVO vo = new SeckillVO();
                    BeanUtils.copyProperties(entity, vo);
                    return vo;
                }).orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateSeckill(SeckillVO seckill) {
        return save(seckill);
    }
}
