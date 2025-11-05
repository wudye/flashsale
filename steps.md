# docker compose file
# config and eureka server setup
# flashsale-spring-boot-starter(test module and lib module can be used by other modules)
    模块就是用来声明 Spring Boot 自动配置类（Starter）
    自动配置类：用 @AutoConfiguration 声明的配置类，会基于类路径、配置属性等条件自动创建需要的 Bean，减少手写 @Configuration 的样板代码。
    Starter：一个 Maven 依赖（通常命名为 xxx-spring-boot-starter），聚合所需库与自动配置模块。应用只需引入 Starter 并写好 application.yml，相关 Bean 即自动可用。
    在自动配置模块中定义 @AutoConfiguration 类，使用条件注解（如 @ConditionalOnClass、@ConditionalOnMissingBean、@ConditionalOnProperty）暴露需要的 Bean。
    用 @ConfigurationProperties 定义属性绑定类，并在自动配置中通过 @EnableConfigurationProperties 启用。
    将自动配置类的全限定名注册到 'META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports'。
    在 pom 中加入 spring-boot-configuration-processor 以生成配置元数据。
    Starter 本身不应该有 @SpringBootApplication，也不直接启动应用。
# flashsale-common(test module and lib module can be used by other modules)
    存放通用的代码，如：工具类、枚举类、异常类、DTO类、VO类、DO类、Mapper类、Service类、Controller类、ServiceImpl类、MapperImpl类、Repository类、RepositoryImpl类、Entity类、EntityImpl类、Dao类、DaoImpl类、MapperXml类、MapperJava类、MapperJavaImpl类、MapperXmlImpl类、MapperJavaImpl类、MapperXml
    ## flashsale-core
    存放核心代码，如：核心业务逻辑、核心数据访问层、核心数据模型、核心数据服务、核心数据服务实现、核心数据访问层实现、核心数据模型实现、核心数据服务接口、核心数据访问层接口、核心数据模型接口、核心数据服务实现接口、核心数据访问层实现接口、核心数据模型实现接口、核心数据服务接口实现、核心数据访问层接口实现、核心数据模型接口实现
    ### core-jwt
    ### core-util
        BaseColEntity with Jpa audit and AuditorAware for createdBy and updatedBy
        add the spring security dependency to pom.xml
        implement AuditorAware to get the current user from SecurityContext
        test  the feign core lib
        test the header uti
            存储和访问当前线程的请求上下文。通过这一步，测试代码可以模拟一个 HTTP 请求的上下文环境
    ## flashsale-common-api
        存放公共的 API 接口代码，如：公共的 RESTful API 接口、公共的 RPC 接口、公共的 GraphQL 接口、公共的 gRPC 接口、公共的 Thrift 接口、公共的 Dubbo 接口、公共的 WebSocket 接口、公共的 SSE 接口、公共的 MQTT 接口、公共的 CoAP 接口、公共的 AMQP 接口、公共的 Kafka 接口、公共的 RabbitMQ 接口、公共的 ActiveMQ 接口、公共的 ZeroMQ 接口
    ## flashsale-common-service
        存放公共的服务代码，如：公共的缓存服务、公共的日志服务、公共的监控服务、公共的配置服务、公共的安全服务、公共的数据访问层服务、公共的数据模型服务、公共的数据服务、公共的数据服务实现、公共的数据访问层实现、公共的数据模型实现、公共的数据服务接口、公共的数据访问层接口、公共的数据模型接口、公共的数据服务
        use the core-util lib should set securityfilter in the web module to configure the security context for the current request