package com.mwu.service.handler;

import com.mwu.core.util.pojo.dto.SeckillWebMockRequestDTO;

/**
 * 请求处理类
 */
public interface PreRequestHandler {
    /**
     * @param request
     */
    void handle(SeckillWebMockRequestDTO request);
}
