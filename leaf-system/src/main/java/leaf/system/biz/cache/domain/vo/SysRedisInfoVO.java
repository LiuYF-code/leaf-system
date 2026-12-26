package leaf.system.biz.cache.domain.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SysRedisInfoVO {
    /**
     * 基础信息
     */
    private ServerInfo serverInfo;

    /**
     * 统计信息
     */
    private StatsInfo statsInfo;

    /**
     * 内存信息
     */
    private MemoryInfo memoryInfo;

    /**
     * 数据库信息
     */
    private DatabaseInfo databaseInfo;
    /**
     * 基础信息
     *
     * @param redisVersion Redis版本
     * @param redisMode Redis运行模式: standalone、sentinel、cluster
     * @param role Redis角色
     * @param tcpPort 端口
     * @param processId 进程id
     * @param uptimeInSeconds 运行时间(秒)
     * @param uptimeHuman 运行时间描述
     * @param operatingSystem 操作系统
     * @param runId 运行ID
     * @param gccVersion GCC版本
     * @param configFile 配置文件
     */
    public record ServerInfo(
            String redisVersion,
            String redisMode,
            String role,
            Integer tcpPort,
            Long processId,
            Long uptimeInSeconds,
            String uptimeHuman,
            String operatingSystem,
            String runId,
            String gccVersion,
            String configFile) {}

    /**
     * 运行统计信息
     *
     * @param connectedClients 当前连接客户端数量
     * @param blockedClients 阻塞客户端数量
     * @param totalConnectionsReceived 累计接收连接数
     * @param totalCommandsProcessed 累计处理命令数
     * @param instantaneousOpsPerSec 当前每秒处理命令数
     * @param keyspaceHits 缓存命中次数
     * @param keyspaceMisses 缓存未命中次数
     * @param hitRate 缓存命中率
     * @param rejectedConnections 被拒绝的连接数
     * @param expiredKeys 过期 Key 数量
     * @param evictedKeys 淘汰 Key 数量
     * @param totalNetInputBytes 网络接收总字节数
     * @param totalNetOutputBytes 网络发送总字节数
     */
    public record StatsInfo(
            Long connectedClients,
            Long blockedClients,
            Long totalConnectionsReceived,
            Long totalCommandsProcessed,
            Long instantaneousOpsPerSec,
            Long keyspaceHits,
            Long keyspaceMisses,
            Double hitRate,
            Long rejectedConnections,
            Long expiredKeys,
            Long evictedKeys,
            Long totalNetInputBytes,
            Long totalNetOutputBytes) {}

    /**
     * 内存信息
     *
     * @param usedMemory 已使用内存（字节）
     * @param usedMemoryHuman 已使用内存（可读格式）
     * @param usedMemoryPeak 内存峰值（字节）
     * @param usedMemoryPeakHuman 内存峰值（可读格式）
     * @param maxMemory 最大内存限制（字节）
     * @param maxMemoryHuman 最大内存限制（可读格式）
     * @param memoryUsageRate 内存使用率（百分比）
     * @param memFragmentationRatio 内存碎片率
     * @param memAllocator 内存分配器
     */
    public record MemoryInfo(
            Long usedMemory,
            String usedMemoryHuman,
            Long usedMemoryPeak,
            String usedMemoryPeakHuman,
            Long maxMemory,
            String maxMemoryHuman,
            Double memoryUsageRate,
            Double memFragmentationRatio,
            String memAllocator) {}

    /**
     * 数据库信息
     *
     * @param databaseIndex 当前连接的数据库编号
     * @param keyCount Key 总数
     * @param expires 设置了过期时间的 Key 数量
     * @param avgTtlMillis 平均 TTL（毫秒）
     */
    public record DatabaseInfo(
            Integer databaseIndex,
            Long keyCount,
            Long expires,
            Long avgTtlMillis) {}
}
