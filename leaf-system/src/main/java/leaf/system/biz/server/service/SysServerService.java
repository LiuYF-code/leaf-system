package leaf.system.biz.server.service;

import com.sun.management.OperatingSystemMXBean;
import leaf.system.biz.server.domain.vo.SysServerVO;
import leaf.system.model.ApiResponse;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统-服务器监控模块 服务类
 *
 * @author LiuYF
 * @since 2026-11-21
 */
@Service
public class SysServerService {
    // 获取 OperatingSystemMXBean 实例
    private static final OperatingSystemMXBean OS_BEAN = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
    private static final Runtime RUNTIME = Runtime.getRuntime();

    /**
     * 获取服务器信息
     *
     * @return ApiResponse
     */
    public ApiResponse getServerInfo() {
        // 1. 服务器信息
        List<SysServerVO.Item> serverInfo = new ArrayList<>();
        InetAddress localHost = null;

        try {
            localHost = InetAddress.getLocalHost();
        } catch(UnknownHostException e) {
            return ApiResponse.error("获取服务器信息失败");
        }

        serverInfo.add(new SysServerVO.Item("服务器名称", localHost.getHostName()));
        serverInfo.add(new SysServerVO.Item("服务IP", localHost.getHostAddress()));
        serverInfo.add(new SysServerVO.Item("操作系统", System.getProperty("os.name") + " 版本：" + System.getProperty("os.version")));
        serverInfo.add(new SysServerVO.Item("系统架构", System.getProperty("os.arch")));

        // 2. Java 虚拟机信息
        List<SysServerVO.Item> javaVMInfo = new ArrayList<>();
        javaVMInfo.add(new SysServerVO.Item("Java名称", System.getProperty("java.runtime.name")));
        javaVMInfo.add(new SysServerVO.Item("Java版本", System.getProperty("java.version")));
        javaVMInfo.add(new SysServerVO.Item("Java安装路径", System.getProperty("java.home")));
        javaVMInfo.add(new SysServerVO.Item("项目路径", System.getProperty("user.dir")));

        // 3. 磁盘信息
        List<SysServerVO.Disk> diskInfo = new ArrayList<>();
        File[] roots = File.listRoots();

        for(File file : roots) {
            // 盘符路径
            String path = file.getPath();
            // 文件系统
            String type;

            try {
                type = Files.getFileStore(Paths.get(path)).type();
            } catch(IOException e) {
                type = "获取文件系统失败";
            }

            // 总大小
            double totalSize = (double) file.getTotalSpace() / 1024 / 1024 / 1024;
            // 剩余大小
            double remainSize = (double) file.getFreeSpace() / 1024 / 1024 / 1024;
            // 已使用大小
            double usedSize = totalSize - remainSize;
            // 使用百分比
            double usedPercentage = usedSize / totalSize * 100;
            diskInfo.add(new SysServerVO.Disk(
                    path,
                    type,
                    String.format("%.2f",totalSize),
                    String.format("%.2f", remainSize) + "GB",
                    String.format("%.2f",usedSize),
                    String.format("%.2f", usedPercentage) + "%"
            ));
        }

        SysServerVO result = new SysServerVO();
        result.setServerInfo(serverInfo);
        result.setJavaVMInfo(javaVMInfo);
        result.setDiskInfo(diskInfo);
        return ApiResponse.success(result);
    }

    /**
     * 获取CPU信息
     *
     * @return ApiResponse
     */
    public ApiResponse getCpuInfo() {
        // 返回值范围 [0.0, 1.0]
        double cpuLoad = OS_BEAN.getSystemCpuLoad();
//        // 以纳秒为单位
//        double userCpuTime = OS_BEAN.getProcessCpuTime();
        return ApiResponse.success(new CpuInfo(
                RUNTIME.availableProcessors(),
                String.format("%.2f",cpuLoad * 100)
        ));
    }

    /**
     * 获取内存信息
     *
     * @return ApiResponse
     */
    public ApiResponse getMemoryInfo() {
        // 总内存
        double totalMemory = (double) OS_BEAN.getTotalMemorySize() / 1024 / 1024 / 1024;
        // 剩余内存
        double freeMemory = (double) OS_BEAN.getFreeMemorySize() / 1024 / 1024 / 1024;
        // 已用内存
        double usedMemory = totalMemory - freeMemory;
        // jvm 最大内存
        double jvmMaxMemory = (double) RUNTIME.maxMemory() / 1024 / 1024;
        // jvm 总内存
        double jvmTotalMemory = (double) RUNTIME.totalMemory() / 1024 / 1024;
        // jvm 空闲内存
        double jvmFreeMemory = (double)RUNTIME.freeMemory() / 1024 / 1024;
        // jvm 已用内存
        double jvmUsedMemory = jvmTotalMemory - jvmFreeMemory;

        List<MemoryInfo> result = new ArrayList<>();
        result.add(new MemoryInfo("最大内存", null, String.format("%.2f", jvmMaxMemory) + " GB"));
        result.add(new MemoryInfo("总内存", String.format("%.2f", totalMemory) + " GB", String.format("%.2f", jvmTotalMemory) + " MB"));
        result.add(new MemoryInfo("已用内存", String.format("%.2f", usedMemory), String.format("%.2f", jvmUsedMemory) + " MB"));
        result.add(new MemoryInfo("剩余内存", String.format("%.2f", freeMemory), String.format("%.2f", jvmFreeMemory) + " MB"));
        result.add(new MemoryInfo("使用率", String.format("%.2f",usedMemory / totalMemory * 100) + " %", String.format("%.2f",jvmUsedMemory / jvmTotalMemory * 100) + " %"));
        return ApiResponse.success(result);
    }

    private record CpuInfo(
            // 核心数
            int coreCount,
            // 负载率
            String loadRate) {}

    private record MemoryInfo(
            // 名称
            String name,
            // 值
            String value,
            // jvm 值
            String jvmValue
    ) {}
}
