# Vitess 是针对 MySQL 的分布式数据库中间层：把多个 MySQL 实例组合成一个可分片、可扩展的逻辑数据库。核心组件：vtctld（管理面）、
    vttablet（每个 MySQL 节点的代理/注册）、vtgate（应用侧的网关，MySQL 协议，负责路由）、外部拓扑存储（如 etcd）。
    分片概念：用 keyspace + shards（例如两 shard 实现按 seckill_id % 2 切分）；路由通过 VSchema 中的 
    vindex（如 xxhash）决定目标 shard。应用只连接 vtgate（单一 JDBC URL），无需关心底层分片与副本。
    优点：透明路由、集中查询规划、在线扩容/重分片支持；缺点：需学习运维、数据迁移需按 shard 分配数据、复杂查询跨 shard 成本。