在 Spring 框架中， proxyBeanMethods = false 是一个用于优化性能的配置选项，它直接影响了 Spring 容器对 @Configuration 类中 Bean 方法的处理方式。以下是详细的解释：

1. 默认行为（proxyBeanMethods = true）
   当 @Configuration 类未显式设置 proxyBeanMethods 或设置为 true 时：
   Spring 会为该类生成一个 CGLIB 代理。
   每次调用该类中的 @Bean 方法时，代理会确保返回的是同一个 Bean 实例（单例模式）。
   这是通过拦截方法调用并检查 Spring 容器中是否已存在该 Bean 来实现的。
   示例：

Java
插入
复制
新建文件
保存
应用代码
@Configuration
public class AppConfig {
@Bean
public ServiceA serviceA() {
return new ServiceA();
}

    @Bean
    public ServiceB serviceB() {
        return new ServiceB(serviceA()); // 调用 serviceA() 方法
    }
}
由于 proxyBeanMethods = true ， serviceB() 中调用 serviceA() 时，Spring 会返回容器中已存在的 ServiceA 实例，而不是创建一个新的。
2. 优化行为（proxyBeanMethods = false）
   当显式设置为 proxyBeanMethods = false 时：
   Spring 不会为该类生成代理。
   直接调用 @Bean 方法会像普通 Java 方法一样执行，每次调用都可能创建一个新的实例（除非手动控制单例）。
   这种模式下，Spring 容器的 Bean 依赖需要通过参数注入，而不是直接调用方法。
   示例：

Java
插入
复制
新建文件
保存
应用代码
@Configuration(proxyBeanMethods = false)
public class AppConfig {
@Bean
public ServiceA serviceA() {
return new ServiceA();
}

    @Bean
    public ServiceB serviceB(ServiceA serviceA) { // 通过参数注入依赖
        return new ServiceB(serviceA);
    }
}
这里 serviceB() 直接通过参数接收 ServiceA 的实例，而不是调用 serviceA() 方法。
3. 性能优化原理
   减少代理开销：
   生成 CGLIB 代理和拦截方法调用会带来一定的运行时开销。
   关闭代理后，Spring 容器直接调用方法，减少了动态代理的性能损耗。
   适用于无依赖调用的场景：
   如果 @Configuration 类中的 @Bean 方法之间没有相互调用（即 Bean 之间无依赖），关闭代理可以显著提升启动速度和运行时性能。
4. 使用场景
   推荐使用 proxyBeanMethods = false ：
   当 @Configuration 类中的 @Bean 方法之间没有相互调用时。
   例如，配置类仅用于定义独立的 Bean（如工具类、第三方库的配置）。
   不推荐使用 proxyBeanMethods = false ：
   当 @Bean 方法需要相互引用时（如 serviceB() 依赖 serviceA() ），必须保持 proxyBeanMethods = true ，否则会导致多次创建实例，破坏单例性。
5. 总结
   proxyBeanMethods = false 是一种性能优化手段，适用于无内部依赖的配置类。
   它通过避免生成代理，减少了 Spring 容器的运行时开销。
   使用时需确保 @Bean 方法之间没有直接调用，否则可能引发问题。
   最佳实践：

在 Spring Boot 2.2+ 中，如果配置类中的 Bean 之间无依赖，默认推荐设置 proxyBeanMethods = false 。
对于需要依赖其他 Bean 的配置类，保持默认的 proxyBeanMethods = true 。
