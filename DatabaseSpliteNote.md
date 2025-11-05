# A) MySQL InnoDB Cluster + MySQL Router（官方 HA + 读写分离，推荐）
    基础设施步骤（可用 Docker/WSL2，命令为示意）：
    用 MySQL Shell 创建 InnoDB Cluster（3 节点）。
    用 MySQL Router 进行引导，它会暴露 R/W 端口 6446 与 R/O 端口 6447。
    应用侧只需直连 Router 的端口，Router 自动切主与读写分离。
    说明：下面代码分别是 Maven 依赖与 Spring DataSource 配置，指向 Router。
    <!-- language: xml -->
    <!-- `flashsale-spring-boot-starter/pom.xml`：仅保留 MySQL 驱动 -->
    <dependencies>
      <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.4.0</version>
        <scope>runtime</scope>
      </dependency>
    </dependencies>
    dependencies>
      <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.4.0</version>
        <scope>runtime</scope>
      </dependency>
    </dependencies>
    # language: yaml
    # `flashsale-spring-boot-starter/src/main/resources/application.yml`
    spring:
      datasource:
        url: jdbc:mysql://router-host:6446/flashsale?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC
        username: app_user
        password: app_pass
        driver-class-name: com.mysql.cj.jdbc.Driver
    # language: bash
    # 使用 MySQL Shell（示例，实际需先初始化各实例）
    mysqlsh root@node1:3306 --js -e "
    var c=dba.createCluster('ic1');
    c.addInstance('root@node2:3306');
    c.addInstance('root@node3:3306');"
    
    # 引导 MySQL Router（Windows 可改目录）
    mysqlrouter --bootstrap root@node1:3306 --directory /opt/mysqlrouter --user=mysqlrouter --force
    # Router 默认 R/W:6446, R/O:6447
    
    
    作为通用代理层：ProxySQL 最普及，部署面最广。
    作为官方 HA 集群：MySQL InnoDB Cluster+MySQL Router 在新项目里更主流，增长更快。
    PXC／Galera：存量多、在 Percona 用户中常见，但新建项目热度低于前两者。