# language: yaml
# 文件: application.yml
# rabbitmq
管理界面地址：http://localhost:15672（默认 guest/guest，生产环境请修改）。
在 Spring Boot 中，使用 Spring AMQP 或 Eventuate Tram RabbitMQ 模块，把连接参数指向 rabbitmq（容器内）或 localhost（宿主机）。下面给出最小配置与发送/接收示例。
spring:
    rabbitmq:
        host: rabbitmq
        port: 5672
        username: guest
        password: guest

