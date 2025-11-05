<dependency> 标签中的 guava 是 Google 提供的一个核心 Java 库，全称为 Google Guava。它提供了许多实用的工具类和功能，用于简化 Java 开发中的常见任务，例如集合操作、缓存、字符串处理、并发编程等。

Guava 的主要功能
集合工具（Collections）：

提供不可变集合（ ImmutableList 、 ImmutableMap 等）。
增强的集合工具类（如 Multimap 、 BiMap 、 Table ）。
简化集合操作的实用方法（如 Lists 、 Sets 、 Maps 工具类）。
缓存（Caching）：

提供本地缓存实现（ CacheBuilder ），支持过期策略、大小限制等。
函数式编程（Functional Idioms）：

支持函数式风格的编程（如 Function 、 Predicate ）。
并发工具（Concurrency）：

提供线程安全的工具类（如 ListenableFuture ）。
字符串处理（Strings）：

提供字符串分割、连接、填充等工具（如 Joiner 、 Splitter ）。
I/O 工具（I/O Utilities）：

简化文件读写和流操作（如 ByteStreams 、 CharStreams ）。
数学工具（Math）：

提供数学运算的工具类（如 IntMath 、 LongMath ）。
注解（Annotations）：

提供常用的注解（如 @Nullable 、 @VisibleForTesting ）。
哈希与散列（Hashing）：

提供哈希算法工具（如 Hashing 类）。
事件总线（EventBus）：

简化发布-订阅模式的事件处理。
示例用法
1. 集合工具
   Java
   插入
   复制
   新建文件
   保存
   应用代码
   import com.google.common.collect.ImmutableList;
   import com.google.common.collect.Lists;

public class GuavaExample {
public static void main(String[] args) {
// 创建不可变列表
ImmutableList<String> colors = ImmutableList.of("Red", "Green", "Blue");

        // 使用 Lists 工具类
        List<String> names = Lists.newArrayList("Alice", "Bob", "Charlie");
    }
}
2. 缓存
   Java
   插入
   复制
   新建文件
   保存
   应用代码
   import com.google.common.cache.Cache;
   import com.google.common.cache.CacheBuilder;

public class CacheExample {
public static void main(String[] args) {
Cache<String, String> cache = CacheBuilder.newBuilder()
.maximumSize(100) // 最大缓存条目数
.build();

        cache.put("key1", "value1");
        String value = cache.getIfPresent("key1"); // 获取缓存值
    }
}
3. 字符串处理
   Java
   插入
   复制
   新建文件
   保存
   应用代码
   import com.google.common.base.Joiner;
   import com.google.common.base.Splitter;

public class StringExample {
public static void main(String[] args) {
// 字符串连接
String joined = Joiner.on(", ").join("A", "B", "C"); // 输出: "A, B, C"

        // 字符串分割
        Iterable<String> parts = Splitter.on(',').split("A,B,C"); // 输出: ["A", "B", "C"]
    }
}
版本说明
32.0.0-jre 是 Guava 的一个稳定版本，适用于 Java 8 及以上环境（JRE）。
如果需要 Android 支持，可以使用 32.0.0-android 版本。
为什么使用 Guava？
减少样板代码：Guava 提供了许多工具方法，可以显著减少重复代码。
高性能：Guava 的集合和缓存实现经过优化，性能优异。
可靠性：Google 内部广泛使用，经过严格测试。
如果你的项目需要处理集合、缓存、字符串或并发任务，Guava 是一个非常实用的选择！

