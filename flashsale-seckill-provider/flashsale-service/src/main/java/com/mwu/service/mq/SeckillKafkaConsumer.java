package com.mwu.service.mq;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mwu.api.dto.SeckillMockRequestDTO;
import com.mwu.service.inner.SeckillExecutor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * kafka秒杀请求监听器
 *
 * 
 * 
 */
@Slf4j
@Component
public class SeckillKafkaConsumer {
    @Autowired
    private SeckillExecutor seckillExecutor;
    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "goodskill-kafka")
    public void onMessage(Object data) {

        if (data instanceof ConsumerRecord record) {
            String userPhone = record.key() == null ? null : record.key().toString();
            String value = (String) record.value();
            if (StringUtils.hasText(value)) {
                try {
                    SeckillMockRequestDTO seckillMockRequestDTO = objectMapper.readValue(value, SeckillMockRequestDTO.class);
                    seckillExecutor.dealSeckill(
                            seckillMockRequestDTO.getSeckillId(),
                            userPhone,
                            "秒杀场景四(kafka消息队列实现)",
                            seckillMockRequestDTO.getTaskId()
                    );
                } catch (JsonProcessingException e) {
                    log.error("解析 Kafka 消息失败，value={}", value, e);
                }
            }
        } else {
            log.warn("未处理数据：{}", String.valueOf(data));
        }
    }



}
