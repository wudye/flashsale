docker-compose --env-file .env up

https://medium.com/@mohsenmahoski/setting-up-sentinel-with-docker-compose-5cad962c7643

Redis Sentinel 详解与示例
Redis Sentinel 是 Redis 官方提供的高可用性（HA）解决方案，用于监控 Redis 主从集群的状态，并在主节点故障时自动进行故障转移（Failover）。以下是 Redis Sentinel 的核心功能和一个完整的示例。

1. Redis Sentinel 核心功能
   监控（Monitoring）
   Sentinel 会持续检查主节点和从节点的健康状态。

通知（Notification）
当 Redis 实例出现问题时，Sentinel 可以通过 API 或脚本通知管理员。

自动故障转移（Automatic Failover）
如果主节点不可用，Sentinel 会选举一个从节点升级为新的主节点，并让其他从节点复制新主节点。

配置提供（Configuration Provider）
客户端可以询问 Sentinel 当前的主节点地址，无需硬编码。

2. Redis Sentinel 示例
   以下是一个基于 docker-compose.yml 的 Redis Sentinel 集群示例，包含：

1 个主节点（ redis-master ）
2 个从节点（ redis-slave-1 和 redis-slave-2 ）
3 个 Sentinel 节点（ redis-sentinel-1 、 redis-sentinel-2 、 redis-sentinel-3 ）


每个 Sentinel 节点需要一个配置文件（ sentinel1.conf 、 sentinel2.conf 、 sentinel3.conf ），内容如下：

Plaintext


sentinel monitor mymaster redis-master 6379 2
监控名为 mymaster 的主节点（ redis-master:6379 ）， 2 表示至少需要 2 个 Sentinel 同意才能触发故障转移。
sentinel down-after-milliseconds mymaster 5000
主节点 5 秒无响应则标记为“主观下线”。
sentinel failover-timeout mymaster 10000
故障转移超时时间为 10 秒。
sentinel parallel-syncs mymaster 1
故障转移时，每次只允许 1 个从节点同步新主节点。



3. 启动与测试
   启动集群：

Bash
docker-compose up -d
检查主从状态：

Bash
docker exec -it redis-master redis-cli info replication
输出应显示 role:master 和 2 个从节点。

模拟主节点故障：

Bash
docker stop redis-master
观察 Sentinel 日志：

Bash
docker logs redis-sentinel-1
可以看到 Sentinel 选举新主节点的过程。

验证新主节点：

Bash
docker exec -it redis-slave-1 redis-cli info replication
如果 role 变为 master ，说明故障转移成功。

4. 总结
   Redis Sentinel 提供了高可用性，确保 Redis 集群在主节点故障时自动恢复。
   最少需要 3 个 Sentinel 节点 以避免脑裂问题。
   客户端应通过 Sentinel 获取主节点地址，而非直接连接主节点。
   通过这个示例，你可以快速搭建一个高可用的 Redis Sentinel 集群！

在 Redis Sentinel 的配置中，Sentinel 只需要监控 主节点（Master）的端口（6379），而无需直接监控从节点（Slave）的端口（6380 和 6381）。以下是详细解释：

1. Sentinel 的工作原理
   Redis Sentinel 的核心任务是监控 主节点 的健康状态，并在主节点故障时自动执行故障转移（Failover）。它的工作流程如下：

监控主节点：Sentinel 定期检查主节点（6379）是否存活。
发现从节点：Sentinel 会通过主节点自动获取所有从节点的信息（包括 6380 和 6381）。
故障转移：如果主节点不可用，Sentinel 会从从节点中选举一个新的主节点，并通知其他从节点切换复制目标。
2. 为什么不需要监控从节点端口？
   从节点信息由主节点提供
   Sentinel 通过主节点的 INFO REPLICATION 命令获取所有从节点的地址和端口（如 6380 和 6381）。因此，无需显式配置 Sentinel 监控从节点。

Sentinel 的职责是主节点的高可用
Sentinel 的核心目标是确保主节点的可用性。从节点的健康状态由主节点管理，Sentinel 只需确保主节点故障时能正确切换。

简化配置
如果 Sentinel 需要监控所有节点，配置会变得复杂且冗余。通过主节点自动发现从节点，可以大大简化 Sentinel 的配置。