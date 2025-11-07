package com.mwu.service.handler;

import com.mwu.core.util.pojo.dto.SeckillWebMockRequestDTO;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
@Slf4j
@Setter
public class PreRequestPipeline {
    @Autowired
    private List<AbstractPreRequestHandler> prePreRequestHandlers;

    public void handle(SeckillWebMockRequestDTO request) {
        prePreRequestHandlers.stream().sorted(Comparator.comparing(Ordered::getOrder))
                .forEach(it -> {
                    try {
                        it.handle(request);
                    } catch (Exception e) {
                        log.warn("pre request handler error", e);
                    }
                });
    }

}
