package com.mwu.order.api;

import com.mwu.order.entity.OrderDTO;
import org.springframework.cloud.client.circuitbreaker.NoFallbackAvailableException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;


@FeignClient(name = "flashsale-order", fallback = OrderServiceFallback.class)
public interface OrderService {

    @DeleteMapping("/deleteRecord")
    Boolean deleteRecord(@RequestParam("seckillId") long seckillId);


    @PostMapping("/saveRecord")
    Boolean saveRecord(@RequestBody OrderDTO orderDTO);


    @GetMapping("/count")
    long count(@RequestParam("seckillId") long seckillId);

}

//@Component
class OrderServiceFallbackFactory implements FallbackFactory<OrderServiceFallback> {

    @Override
    public OrderServiceFallback create(Throwable cause) {
        cause.printStackTrace();
        return new OrderServiceFallback();
    }
}

@Component
class OrderServiceFallback implements OrderService {
    public Boolean deleteRecord(long seckillId) {
        return false;
    }

    public Boolean saveRecord(OrderDTO orderDTO) {
        return false;
    }

    public long count(long seckillId) {
        throw new NoFallbackAvailableException("Boom!", new RuntimeException());
    }

}