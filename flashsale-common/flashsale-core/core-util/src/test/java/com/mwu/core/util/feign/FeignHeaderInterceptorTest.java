
package com.mwu.core.util.feign;
import feign.Feign;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class FeignHeaderInterceptorTest {

    /*
    它的含义如下：
@AfterEach：JUnit 5 注解，表示该方法会在每个 @Test 方法执行后自动运行一次。
tearDown()：用来做测试清理工作。
RequestContextHolder.resetRequestAttributes()：清空当前线程中通过 RequestContextHolder 保存的请求上下文（ThreadLocal 中的 ServletRequestAttributes）。
这样可防止上一个测试中设置的模拟请求头、会话等“泄漏”到下一个测试，避免测试间相互影响和偶发失败。
对比：@AfterAll 是所有测试结束后执行一次，而 @AfterEach 是每个测试后都执行
     */
    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void interceptor_should_forward_all_headers_from_current_request() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setResponseCode(200).setBody("ok"));
            server.start();

            // 构造“当前请求”并设置请求头
            MockHttpServletRequest mockReq = new MockHttpServletRequest();
            mockReq.addHeader("X-Req-Id", "123");
            mockReq.addHeader("Authorization", "Bearer abc");
            RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockReq));

            System.out.println("Current MockHttpServletRequest Headers: " + mockReq.toString());
            // 使用 feign-core 构建客户端并注册拦截器
            EchoApi api = Feign.builder()
                    .requestInterceptor(new FeignHeaderInterceptor())
                    .target(EchoApi.class, server.url("/").toString());

            System.out.println("MockWebServer URL: " + server.url("/").toString());

            // 触发调用
            String body = api.test();
            assertEquals("ok", body);

            // 断言 MockWebServer 收到的请求包含透传的请求头
            RecordedRequest received = server.takeRequest(2, TimeUnit.SECONDS);
            assertNotNull(received);
            assertEquals("123", received.getHeader("X-Req-Id"));
            assertEquals("Bearer abc", received.getHeader("Authorization"));
        }
    }
}
