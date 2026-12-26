package leaf.system.biz.cache.service;

import leaf.system.biz.cache.domain.vo.*;
import leaf.system.core.SysLog;
import leaf.system.model.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.*;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

/**
 * 系统-缓存模块-Redis 服务类
 *
 * @author LiuYF
 * @since 2026-11-30
 */
@Service
@RequiredArgsConstructor
public class SysRedisService {
    private final StringRedisTemplate stringRedisTemplate;

    @Value("${spring.redis.database}")
    private Integer databaseIndex;

    /**
     * 获取 Redis 监控信息
     *
     * @return ApiResponse
     */
    public ApiResponse getRedisMonitoringInfo() {
        SysRedisInfoVO result = new SysRedisInfoVO();
        Properties info = this.getRedisInfo();

        if (info == null) {
            return ApiResponse.error("获取Redis信息失败");
        }

        // 1. 基础信息
        Long uptime = getLong(info, "uptime_in_seconds");
        SysRedisInfoVO.ServerInfo serverInfo = new SysRedisInfoVO.ServerInfo(
                getString(info, "redis_version"),
                getString(info, "redis_mode"),
                getString(info, "role"),
                getInteger(info, "tcp_port"),
                getLong(info, "process_id"),
                uptime,
                formatDuration(uptime),
                getString(info, "os"),
                getString(info, "run_id"),
                getString(info, "gcc_version"),
                getString(info, "config_file")
        );

        // 2. 运行统计
        Long keyspaceHits = getLong(info, "keyspace_hits");
        Long keyspaceMisses = getLong(info, "keyspace_misses");
        SysRedisInfoVO.StatsInfo statsInfo = new SysRedisInfoVO.StatsInfo(
                getLong(info, "connected_clients"),
                getLong(info, "blocked_clients"),
                getLong(info, "total_connections_received"),
                getLong(info, "total_commands_processed"),
                getLong(info, "instantaneous_ops_per_sec"),
                keyspaceHits,
                keyspaceMisses,
                calculateHitRate(keyspaceHits, keyspaceMisses),
                getLong(info, "rejected_connections"),
                getLong(info, "expired_keys"),
                getLong(info, "evicted_keys"),
                getLong(info, "total_net_input_bytes"),
                getLong(info, "total_net_output_bytes")
        );

        // 3. 内存信息
        Long usedMemory = getLong(info, "used_memory");
        Long usedMemoryPeak = getLong(info, "used_memory_peak");
        Long maxMemory = getLong(info, "maxmemory");
        SysRedisInfoVO.MemoryInfo memoryInfo = new SysRedisInfoVO.MemoryInfo(
                usedMemory,
                getString(info, "used_memory_human"),
                usedMemoryPeak,
                getString(info, "used_memory_peak_human"),
                maxMemory,
                getString(info, "maxmemory_human"),
                calculateMemoryUsage(usedMemory, maxMemory),
                getDouble(info, "mem_fragmentation_ratio"),
                getString(info, "mem_allocator")
        );

        // 4. 数据库信息
        String databaseKey = "db" + databaseIndex;
        String databaseInfo = info.getProperty(databaseKey);
        Map<String, Long> databaseMap = this.parseDatabaseInfo(databaseInfo);
        SysRedisInfoVO.DatabaseInfo databaseInfoVO = new SysRedisInfoVO.DatabaseInfo(
                databaseIndex,
                databaseMap.getOrDefault("keys", 0L),
                databaseMap.getOrDefault("expires", 0L),
                databaseMap.getOrDefault("avg_ttl", 0L)
        );

        result.setServerInfo(serverInfo);
        result.setMemoryInfo(memoryInfo);
        result.setStatsInfo(statsInfo);
        result.setDatabaseInfo(databaseInfoVO);
        return ApiResponse.success(result);
    }

    /**
     * 获取 Redis INFO 信息
     * Redis INFO 返回的信息是 Properties 格式。
     */
    private Properties getRedisInfo() {
        if (stringRedisTemplate == null) {
            return null;
        }

        try {
            return stringRedisTemplate.execute(
                    (RedisCallback<Properties>) connection -> connection.serverCommands().info()
            );
        } catch (Exception e) {
            SysLog.error("【系统-缓存模块-Redis】 连接 Redis 失败");
            return null;
        }
    }

    /**
     * 解析数据库信息
     * 示例：
     * db0:keys=100,expires=20,avg_ttl=3600000
     */
    private Map<String, Long> parseDatabaseInfo(String databaseInfo) {
        Map<String, Long> result = new HashMap<>();

        if (databaseInfo == null || databaseInfo.isBlank()) {
            return result;
        }

        String[] items = databaseInfo.split(",");

        for (String item : items) {
            String[] entry = item.split("=", 2);

            if (entry.length != 2) {
                continue;
            }

            try {
                result.put(entry[0].trim(), Long.parseLong(entry[1].trim()));
            } catch (NumberFormatException ignored) {
                // 忽略异常字段
            }
        }
        return result;
    }

    /**
     * 计算缓存命中率
     */
    private Double calculateHitRate(Long hits, Long misses) {
        long hitCount = hits == null ? 0L : hits;
        long missCount = misses == null ? 0L : misses;
        long total = hitCount + missCount;

        if (total == 0) {
            return 0D;
        }
        return Math.round(hitCount * 10000D / total) / 100D;
    }

    /**
     * 计算内存使用率
     */
    private Double calculateMemoryUsage(Long usedMemory, Long maxMemory) {

        if (usedMemory == null
                || maxMemory == null
                || maxMemory <= 0) {
            return null;
        }
        return Math.round(usedMemory * 10000D / maxMemory) / 100D;
    }

    /**
     * 获取字符串
     */
    private String getString(Properties info, String key) {
        return info.getProperty(key);
    }

    /**
     * 获取 Long
     */
    private Long getLong(Properties info, String key) {
        String value = getString(info, key);

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 获取 Integer
     */
    private Integer getInteger(Properties info, String key) {
        Long value = getLong(info, key);
        return value == null ? null : value.intValue();
    }

    /**
     * 获取 Double
     */
    private Double getDouble(Properties info, String key) {
        String value = getString(info, key);

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 格式化运行时间
     */
    private String formatDuration(Long seconds) {
        if (seconds == null || seconds < 0) {
            return "--";
        }

        Duration duration = Duration.ofSeconds(seconds);
        long days = duration.toDays();
        long hours = duration.toHoursPart();
        long minutes = duration.toMinutesPart();
        long remainSeconds = duration.toSecondsPart();
        return days + "天 " + hours + "小时 " + minutes + "分钟 " + remainSeconds + "秒";
    }
}
