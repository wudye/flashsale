package com.mwu.core.util.feign;

import feign.RequestLine;

public interface EchoApi {
    @RequestLine("GET /test")
    String test();
}