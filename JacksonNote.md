除 com.alibaba.fastjson2 依赖；Spring Boot 默认已含 Jackson，必要时加 jackson-datatype-jsr310。
注解映射常用替换：
@JSONField(name="x") → @JsonProperty("x")
@JSONField(serialize=false) → @JsonIgnore
@JSONField(format="yyyy-MM-dd") → @JsonFormat(pattern="yyyy-MM-dd")
FastJSON 的 JSONObject/JSONArray → Jackson 的 ObjectNode/ArrayNode 或 Map/List。
API 替换：JSON.toJSONString(obj) → objectMapper.writeValueAsString(obj)；``JSON.parseObject(json, Class)→objectMapper.readValue(json, Class)`。
推荐在 ObjectMapper 上注册 JavaTime 模块并设置序列化选项，或通过 application.yml 配置 spring.jackson.*。

    // File: `pom.xml` (仅示例片段，移除 fastjson2 并可选添加 jsr310)
    用默认再显式引入。只要项目使用了 spring-boot-starter-web 或 spring-boot-starter-webflux，Spring Boot 已经通过 spring-boot-starter-json 带入并自动配置了 jackson-databind 与 jackson-datatype-jsr310。只有在以下情况才需要手动添加依赖：
    你的工程没有引入 Spring Boot 的 JSON starter（例如只用极简依赖）。
    需要锁定或覆盖 Jackson 的特定版本。
    在某些测试/模块中缺少该模块。
    <!-- xml -->
    <dependency>
      <groupId>com.fasterxml.jackson.core</groupId>
      <artifactId>jackson-databind</artifactId>
    </dependency>
    <dependency>
      <groupId>com.fasterxml.jackson.datatype</groupId>
      <artifactId>jackson-datatype-jsr310</artifactId>
    </dependency>
    
    
    // File: `src/main/java/com/mwu/dto/User.java`
    package com.mwu.dto;
    
    import com.fasterxml.jackson.annotation.JsonFormat;
    import com.fasterxml.jackson.annotation.JsonIgnore;
    import com.fasterxml.jackson.annotation.JsonProperty;
    
    import java.time.LocalDateTime;
    
    public class User {
    @JsonProperty("id")
    private Long id;
    
        @JsonProperty("name")
        private String name;
    
        @JsonIgnore
        private String password;
    
        @JsonProperty("created_at")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAt;
    
        // getters / setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }


    // File: `src/main/java/com/mwu/config/JacksonConfig.java`
    package com.mwu.config;
    
    import com.fasterxml.jackson.databind.ObjectMapper;
    import com.fasterxml.jackson.databind.SerializationFeature;
    import com.fasterxml.jackson.databind.DeserializationFeature;
    import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
    import org.springframework.context.annotation.Bean;
    import org.springframework.context.annotation.Configuration;
    
    @Configuration
    public class JacksonConfig {
    @Bean
    public ObjectMapper objectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    // 注册 JavaTime 模块
    mapper.registerModule(new JavaTimeModule());
    // 使用 ISO 日期字符串而非时间戳
    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    // 忽略未知字段（可选）
    mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    return mapper;
    }
    }
    
    
    // File: `src/main/java/com/mwu/util/JsonUtil.java`
    package com.mwu.util;
    
    import com.fasterxml.jackson.databind.ObjectMapper;
    import com.fasterxml.jackson.databind.node.ObjectNode;
    import com.mwu.dto.User;
    import org.springframework.stereotype.Component;
    
    @Component
    public class JsonUtil {
    private final ObjectMapper mapper;
    
        public JsonUtil(ObjectMapper mapper) {
            this.mapper = mapper;
        }
    
        // replace JSON.toJSONString(obj)
        public String toJson(Object obj) throws Exception {
            return mapper.writeValueAsString(obj);
        }
    
        // replace JSON.parseObject(json, User.class)
        public User fromJson(String json) throws Exception {
            return mapper.readValue(json, User.class);
        }
    
        // JSONObject -> ObjectNode 示例
        public ObjectNode parseToNode(String json) throws Exception {
            return (ObjectNode) mapper.readTree(json);
        }
    }
    
    
    // File: `src/main/resources/application.yml`
    spring:
    jackson:
    serialization:
    write-dates-as-timestamps: false
    default-property-inclusion: non_null
