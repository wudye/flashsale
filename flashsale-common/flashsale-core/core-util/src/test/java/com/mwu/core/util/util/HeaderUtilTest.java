package com.mwu.core.util.util;

import com.mwu.core.util.enums.CommonConstants;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class HeaderUtilTest {

    @Mock
    private HttpServletRequest request;

    /*
    这行代码将前面创建的 ServletRequestAttributes 设置到 RequestContextHolder 中。
    RequestContextHolder 是 Spring 的工具类，用于存储和访问当前线程的请求上下文。通过这一步，测试代码可以模拟一个 HTTP 请求的上下文环境，使得在测试中调用依赖请求上下文的代码时不会抛出异常。
     */
    @BeforeEach
    public void setUp() {
        // Mock the RequestAttributes being set in the RequestContextHolder
        ServletRequestAttributes attributes = new ServletRequestAttributes(request);
        RequestContextHolder.setRequestAttributes(attributes);
    }

    @Test
    public void testGetUserIdFromHeader() {
        // Set up the expected user ID in the mock request object
        String expectedUserId = "12345";
        // 模拟当调用 request.getHeader 时返回预期的用户 ID 当调用 request.getHeader(CommonConstants.USER_ID_HEADER) 时，返回 expectedUserId
        // 的值。CommonConstants.USER_ID_HEADER 是一个常量，表示请求头中用户 ID 的键名，而 expectedUserId 是测试中期望的用户 ID 值
        when(request.getHeader(CommonConstants.USER_ID_HEADER)).thenReturn(expectedUserId);

        // Call the method under test
        String userId = HeaderUtil.getUserId();


        System.out.println("HeaderUtilTest.testGetUserIdFromHeader userId=" + userId);
        // Assert the expected result
        assertEquals(expectedUserId, userId);
    }

    @Test
    public void testGetUserIdFromHeaderWhenMissing() {
        // Prepare the scenario where the header is missing
        when(request.getHeader(CommonConstants.USER_ID_HEADER)).thenReturn(null);

        // Call the method under test
        String userId = HeaderUtil.getUserId();
        System.out.println("HeaderUtilTest.testGetUserIdFromHeaderWhenMissing userId=" + userId);

        // Assert that an empty string is returned when the header is missing
        assertNull(userId);
    }

    @Test
    public void testGetUserIdWhenNoRequestAvailable() {
        // Clear request attributes to simulate no request being available
        RequestContextHolder.setRequestAttributes(null);

        // Call the method under test
        String userId = HeaderUtil.getUserId();
        System.out.println("HeaderUtilTest.testGetUserIdWhenNoRequestAvailable userId=" + userId);

        // Assert that an empty string is returned when no request is available
        assertEquals("", userId);
    }
}