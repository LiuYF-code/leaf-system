package leaf.system.biz.server.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 系统-服务器监控模块-服务器 VO
 *
 * @author LiuYF
 * @since 2026-11-21
 */
@Getter
@Setter
public class SysServerVO {
    /**
     * 服务器信息
     */
    private List<Item> serverInfo;

    /**
     * Java 虚拟机信息
     */
    private List<Item> javaVMInfo;

    /**
     * 磁盘信息
     */
    private List<Disk> diskInfo;

    public record Item(
            // 名称
            String name,
            // 值
            String value) {}

    /**
     * 磁盘 record
     */
    public record Disk(
            // 盘符路径
            String path,
            // 文件系统
            String type,
            // 总大小
            String totalSize,
            // 剩余大小
            String remainSize,
            // 已使用大小
            String usedSize,
            // 使用百分比
            String usedPercentage) {}
}
