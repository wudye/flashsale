package com.mwu.autoconfigure.oauth2;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.security.oauth2.client.OAuth2ClientProperties;
import org.springframework.boot.autoconfigure.security.oauth2.client.OAuth2ClientPropertiesMapper;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 自定义OAuth2授权服务提供方配置
 * 支持gitee码云OAuth2.0授权方式
 *

 */
@Configuration(proxyBeanMethods = false)
//@ConfigurationProperties(prefix = "spring.security.oauth2.client.registration")
@EnableConfigurationProperties(OAuth2ClientProperties.class)
public class OAuth2LoginConfig {

    @Value("${spring.security.oauth2.client.registration.flashsale.client-id}")
    private String flashSaleClientId;

    @Value("${spring.security.oauth2.client.registration.flashsale.client-secret}")
    private String flashSaleClientSecret;

    @Value("${spring.security.oauth2.client.registration.github.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.github.client-secret}")
    private String clientSecret;

    /*
    minioClient 方法：
这是一个 Bean 工厂方法，用于创建并返回 MinioClient 实例。它通过 MinioProperties 获取 MinIO 的配置信息（如 endpoint 、 accessKey 和 secretKey ），并使用这些信息构建 MinioClient 。
     */
    @Bean
    public ClientRegistrationRepository clientRegistrationRepository(OAuth2ClientProperties properties) {
        properties.getRegistration().remove("github");
        properties.getRegistration().remove("flashsale");
        OAuth2ClientPropertiesMapper oAuth2ClientPropertiesMapper = new OAuth2ClientPropertiesMapper(properties);
        Collection<ClientRegistration> values = oAuth2ClientPropertiesMapper.asClientRegistrations().values();
        List<ClientRegistration> registrations = new ArrayList<>(values);
        registrations.add(giteeClientRegistration());
        registrations.add(goodskillClientRegistration());
        return new InMemoryClientRegistrationRepository(registrations);
    }

    private ClientRegistration giteeClientRegistration() {
        return ClientRegistration.withRegistrationId("github")
                .clientId(clientId)
                .clientSecret(clientSecret)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .scope("user_info")
                .authorizationUri("https://flashsale.com/oauth/authorize")
                .tokenUri("https://github.com/oauth/token")
                .userInfoUri("https://github.com/api/v5/user")
                .userNameAttributeName("id")
                .clientName("github")
                .build();
    }

    private ClientRegistration goodskillClientRegistration() {
        return ClientRegistration.withRegistrationId("flashsale")
                .clientId(flashSaleClientId)
                .clientSecret(flashSaleClientSecret)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .scope("resource:read")
                .authorizationUri("http://www.flashsale.com/oauth/authorize")
                .tokenUri("http://www.flashsale.com/oauth/token")
                .userInfoUri("http://www.flashsale.com/api/v5/user")
                .userNameAttributeName("id")
                .clientName("flashsale")
                .build();
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public void setFlashSaleClientId(String goodskillClientId) {
        this.flashSaleClientId = goodskillClientId;
    }

    public void setFlashSaleClientSecret(String goodskillClientSecret) {
        this.flashSaleClientSecret = goodskillClientSecret;
    }
}
