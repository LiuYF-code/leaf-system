package leaf.system.biz.log.service;

import leaf.system.biz.log.domain.dto.SysLogDTO;
import leaf.system.biz.log.domain.vo.SysLogVO;
import leaf.system.core.SysLog;
import leaf.system.model.ApiResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 系统-日志模块 服务类
 *
 * @author LiuYF
 * @since 2026-09-20
 */
@Service
public class SysLogService {
    /**
     * 获取日志
     *
     * @return ApiResponse
     */
    public ApiResponse getLog() {
        File logDir = new File(SysLog.logPath + "/log/");

        // 判断文件夹是否存在
        if (!logDir.exists()) {
            return ApiResponse.error("获取日志失败，文件夹不存在：" + SysLog.logPath + "/log/");
        }

        // 获取日志文件夹的第一个子文件夹列表
        File[] rootFiles = logDir.listFiles();

        if (rootFiles == null || rootFiles.length == 0) {
            return ApiResponse.success(new ArrayList<>());
        }

        List<SysLogVO> result = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 遍历 年文件夹 | 活跃文件
        for (int i = rootFiles.length - 1; i >= 0; i--) {
            File rootFile = rootFiles[i];
            String rootName = rootFile.getName();
            SysLogVO rootVO = SysLogVO.builder()
                    .name(rootName)
                    .type("dir")
                    .children(new ArrayList<>())
                    .build();

            // 如果不是文件夹，跳过此次循环
            if (!rootFile.isDirectory()) {
                if (rootFile.isFile()) {
                    rootVO.setType("file");
                    rootVO.setPath("/log/" + rootName);
                    rootVO.setUpdateTime(sdf.format(new Date(rootFile.lastModified())));
                    result.add(rootVO);
                }
                continue;
            }

            result.add(rootVO);
            File[] level2Files = rootFile.listFiles();

            if (level2Files == null || level2Files.length == 0) {
                continue;
            }

            // 遍历月文件夹
            for (int j = level2Files.length - 1; j >= 0; j--) {
                File level2File = level2Files[j];
                String level2Name = level2File.getName();
                SysLogVO level2VO = SysLogVO.builder()
                        .name(level2Name)
                        .type("dir")
                        .children(new ArrayList<>())
                        .build();

                // 如果不是文件夹，跳过此次循环
                if (!level2File.isDirectory()) {
                    if (level2File.isFile()) {
                        level2VO.setType("file");
                        level2VO.setPath("/log/" + rootName + "/" + level2Name);
                        level2VO.setUpdateTime(sdf.format(new Date(level2File.lastModified())));
                        rootVO.getChildren().add(level2VO);
                    }
                    continue;
                }

                rootVO.getChildren().add(level2VO);
                File[] level3Files = level2File.listFiles();

                if (level3Files == null || level3Files.length == 0) {
                    continue;
                }

                // 遍历日文件夹
                for (int k = level3Files.length - 1; k >= 0; k--) {
                    File level3File = level3Files[k];

                    // 如果不是文件夹，跳过此次循环
                    if (!level3File.isDirectory()) {
                        continue;
                    }

                    String level3Name = level3File.getName();
                    SysLogVO level3VO = SysLogVO.builder()
                            .name(level3Name)
                            .type("dir")
                            .children(new ArrayList<>())
                            .build();
                    level2VO.getChildren().add(level3VO);
                    File[] logs = level3File.listFiles();

                    if (logs == null || logs.length == 0) {
                        continue;
                    }

                    // 遍历所有日志文件
                    for (File log : logs) {
                        String logName = log.getName();
                        SysLogVO logVO = SysLogVO.builder()
                                .name(logName)
                                .type("file")
                                .path("/log/" + rootName + "/" + level2Name + "/" + level3Name + "/" + logName)
                                .updateTime(sdf.format(new Date(log.lastModified())))
                                .build();
                        level3VO.getChildren().add(logVO);
                    }
                }
            }
        }

        return ApiResponse.success(result);
    }

    /**
     * 删除
     *
     * @return ApiResponse
     */
    public ApiResponse delete(SysLogDTO dto) {
        if (StringUtils.isBlank(dto.getPath())) {
            return ApiResponse.error("请选择日志");
        }

        boolean success = new File(SysLog.logPath + dto.getPath()).delete();
        return success ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 重命名
     *
     * @return ApiResponse
     */
    public ApiResponse rename(SysLogDTO dto) {
        String oldPath = dto.getPath();

        if (StringUtils.isAnyBlank(dto.getName(), oldPath)) {
            return ApiResponse.error("名称不能为空");
        }

        String newPath = this.getFileDirByFilePath(oldPath) + dto.getName();
        boolean success = new File(SysLog.logPath + oldPath).renameTo(new File(SysLog.logPath + newPath));
        return success ? ApiResponse.success(newPath) : ApiResponse.error("操作失败");
    }

    /**
     * 清理指定天数之前的日志
     *
     * @param day 多少天之前
     * @return 清理信息
     */
    public String clearLogBeforeDay(int day) {
        if (day < 0) {
            return "清理天数不能小于 0";
        }

        java.time.LocalDate cutoffDate = java.time.LocalDate.now().minusDays(day);
        File logDir = new File(SysLog.logPath + "/log/");

        if (!logDir.exists() || !logDir.isDirectory()) {
            return "清理日志失败，文件夹不存在：" + logDir.getPath();
        }

        File[] yearDirs = logDir.listFiles();
        if (yearDirs == null) {
            return "清理日志失败，无法读取日志目录：" + logDir.getPath();
        }

        int deletedDateDirCount = 0;
        long deletedFileCount = 0;
        List<String> failedPaths = new ArrayList<>();
        java.util.Set<java.nio.file.Path> affectedMonths = new java.util.HashSet<>();
        java.util.Set<java.nio.file.Path> affectedYears = new java.util.HashSet<>();

        for (File yearDir : yearDirs) {
            // 只处理 yyyy/MM/dd 格式的归档日志，跳过 app 活跃日志目录和普通文件
            if (!yearDir.isDirectory() || !yearDir.getName().matches("\\d{4}")) {
                continue;
            }

            int year;
            try {
                year = Integer.parseInt(yearDir.getName());
            } catch (NumberFormatException e) {
                continue;
            }

            File[] monthDirs = yearDir.listFiles();
            if (monthDirs == null) {
                failedPaths.add(yearDir.getPath() + "（无法读取目录）");
                continue;
            }

            for (File monthDir : monthDirs) {
                if (!monthDir.isDirectory() || !monthDir.getName().matches("\\d{2}")) {
                    continue;
                }

                int month;
                try {
                    month = Integer.parseInt(monthDir.getName());
                } catch (NumberFormatException e) {
                    continue;
                }

                File[] dayDirs = monthDir.listFiles();
                if (dayDirs == null) {
                    failedPaths.add(monthDir.getPath() + "（无法读取目录）");
                    continue;
                }

                for (File dayDir : dayDirs) {
                    if (!dayDir.isDirectory() || !dayDir.getName().matches("\\d{2}")) {
                        continue;
                    }

                    int dayOfMonth;
                    try {
                        dayOfMonth = Integer.parseInt(dayDir.getName());
                    } catch (NumberFormatException e) {
                        continue;
                    }

                    java.time.LocalDate logDate;
                    try {
                        logDate = java.time.LocalDate.of(year, month, dayOfMonth);
                    } catch (java.time.DateTimeException e) {
                        continue;
                    }

                    if (!logDate.isBefore(cutoffDate)) {
                        continue;
                    }

                    java.nio.file.Path datePath = dayDir.toPath();
                    affectedMonths.add(monthDir.toPath());
                    affectedYears.add(yearDir.toPath());
                    long[] currentDeletedFiles = {0};

                    try {
                        java.nio.file.Files.walkFileTree(datePath, new java.nio.file.SimpleFileVisitor<java.nio.file.Path>() {
                            @Override
                            public java.nio.file.FileVisitResult visitFile(
                                    java.nio.file.Path file,
                                    java.nio.file.attribute.BasicFileAttributes attrs
                            ) throws java.io.IOException {
                                java.nio.file.Files.delete(file);
                                currentDeletedFiles[0]++;
                                return java.nio.file.FileVisitResult.CONTINUE;
                            }

                            @Override
                            public java.nio.file.FileVisitResult postVisitDirectory(
                                    java.nio.file.Path dir,
                                    java.io.IOException exc
                            ) throws java.io.IOException {
                                if (exc != null) {
                                    throw exc;
                                }
                                java.nio.file.Files.delete(dir);
                                return java.nio.file.FileVisitResult.CONTINUE;
                            }
                        });

                        deletedDateDirCount++;
                    } catch (java.io.IOException e) {
                        failedPaths.add(datePath + "（" + e.getMessage() + "）");
                    } finally {
                        deletedFileCount += currentDeletedFiles[0];
                    }
                }
            }
        }

        // 删除因清理日志而变空的月份、年份目录
        for (java.nio.file.Path monthPath : affectedMonths) {
            try {
                java.nio.file.Files.deleteIfExists(monthPath);
            } catch (java.nio.file.DirectoryNotEmptyException ignored) {
                // 月份中仍有未到期日志或其他文件，保留该目录
            } catch (java.io.IOException e) {
                failedPaths.add(monthPath + "（" + e.getMessage() + "）");
            }
        }

        for (java.nio.file.Path yearPath : affectedYears) {
            try {
                java.nio.file.Files.deleteIfExists(yearPath);
            } catch (java.nio.file.DirectoryNotEmptyException ignored) {
                // 年份中仍有其他月份或文件，保留该目录
            } catch (java.io.IOException e) {
                failedPaths.add(yearPath + "（" + e.getMessage() + "）");
            }
        }

        if (deletedDateDirCount == 0 && failedPaths.isEmpty()) {
            return "无需清理，未找到早于 " + cutoffDate + " 的日志";
        }

        StringBuilder message = new StringBuilder();
        if (deletedDateDirCount == 0) {
            message.append("日志清理失败");
        } else {
            message.append("清理完成：已删除早于 ")
                    .append(cutoffDate)
                    .append(" 的日志目录 ")
                    .append(deletedDateDirCount)
                    .append(" 个，日志文件 ")
                    .append(deletedFileCount)
                    .append(" 个");
        }

        if (!failedPaths.isEmpty()) {
            message.append("；失败 ")
                    .append(failedPaths.size())
                    .append(" 项：")
                    .append(String.join("；", failedPaths));
        }

        return message.toString();
    }

    /**
     * 通过文件路径获取文件目录
     *
     * @param filePath 文件路径
     * @return 文件目录
     */
    private String getFileDirByFilePath(String filePath) {
        String[] split = filePath.split("/");
        StringBuilder fileDir = new StringBuilder();

        if (split.length == 0) {
            return fileDir.toString();
        }

        for (int i = 0; i < split.length - 1; i++) {
            fileDir.append(split[i]).append("/");
        }
        return fileDir.toString();
    }
}
