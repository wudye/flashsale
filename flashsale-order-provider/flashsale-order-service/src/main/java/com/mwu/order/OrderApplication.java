package com.mwu.order;

import com.mwu.order.entity.OrderDTO;
import com.mwu.order.service.OrderService;
import com.mwu.order.vo.SeckillMockSaveVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.function.Consumer;

@EnableDiscoveryClient
// canBasePackages 属性指定了组件扫描的基础包路径为 com.mwu.order 和 com.mwu.core，确保这些包下的 Spring Bean（如 @Component、@Service 等）能够被扫描并注册到 Spring 容器中。
@SpringBootApplication(scanBasePackages = {"com.mwu.order", "com.mwu.core"})
// 启用 Spring Data MongoDB 的支持，并指定了 MongoDB 仓库接口所在的包路径为 com.mwu.order.repository。这意味着 Spring 会自动扫描该包下的所有 @Repository 接口，并为其生成实现类，用于与 MongoDB 交互。
//@EnableMongoRepositories(basePackages = "com.mwu.order.repository")

@EnableFeignClients
@Slf4j
public class OrderApplication {

    @Autowired
    private OrderService orderService;
    public static void main(String[] args) {

        // 注册关闭钩子
        //调用 registerShutdownHook(true) 方法，确保在应用程序关闭时，Spring 上下文会正确销毁并释放资源。这是一个优雅关闭机制，通常用于清理资源或保存状态。
        new SpringApplicationBuilder(OrderApplication.class)
                .web(org.springframework.boot.WebApplicationType.SERVLET)
                .registerShutdownHook(true)
                .run(args);

    }

    @Bean
    public Consumer<SeckillMockSaveVo> seckillMongoSave() {
        return it -> {
            log.info("接收到消息:{}", it);
            OrderDTO orderDTO = new OrderDTO();
            orderDTO.setSeckillId(BigInteger.valueOf(it.getSeckillId()));
            orderDTO.setUserPhone(it.getUserPhone());
            orderDTO.setCreateTime(LocalDateTime.now());
            orderService.saveRecord(orderDTO);
        };
    }
}
