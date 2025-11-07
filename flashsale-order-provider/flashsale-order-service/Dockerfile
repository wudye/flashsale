FROM openjdk:21-jdk
COPY target/flashsale-order-service.jar /app/flashsale-order-service.jar

COPY --from=hengyunabc/arthas:latest /opt/arthas /opt/arthas
WORKDIR /app
CMD ["java", "-jar", "-Dspring.profiles.active=docker", "-Duser.timezone=GMT+08","-Xms128m","-Xmx400m","-XX:+HeapDumpOnOutOfMemoryError", "flashsale-mongo-service.jar"]