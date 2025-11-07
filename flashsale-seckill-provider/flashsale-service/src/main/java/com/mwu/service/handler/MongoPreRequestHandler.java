package com.mwu.service.handler;

import com.mwu.core.util.pojo.dto.SeckillWebMockRequestDTO;
import com.mwu.order.api.OrderService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MongoPreRequestHandler extends AbstractPreRequestHandler {
    @Resource
    private OrderService orderService;

    @Override
    public void handle(SeckillWebMockRequestDTO request) {
        orderService.deleteRecord(request.getSeckillId());
    }

    @Override
    public int getOrder() {
        return 3;
    }
}
