package leaf.system.biz.common.service;

import jakarta.servlet.http.Part;
import leaf.system.util.base.FileUtil;
import leaf.system.util.base.RdmUtil;
import leaf.system.util.base.StringUtil;
import leaf.system.biz.config.service.SysConfigService;
import leaf.system.core.SysLog;
import leaf.system.constant.SysConfigKeyConstant;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 系统-通用模块 服务类
 *
 * @author LiuYF
 * @since 2026-07-01
 */
@Service
public class SysCommonService {
    /**
     * 系统环境
     */
    @Autowired
    private Environment environment;

    @Autowired
    private SysConfigService configService;

    /**
     * 上传文件
     *
     * @param isOldName 是否使用上传文件原来的名称
     * @param file 上传文件
     * @return ApiResponse
     */
    public ApiResponse upload(boolean isOldName, boolean isTemp, Part file) {
        if (file == null) {
            return ApiResponse.error("请选择需要上传的文件");
        }

        // 上传文件名称
        String filename = file.getSubmittedFileName();
        // 上传文件后缀
        String suffix = FileUtil.getSuffix(filename);

        // 获取系统配置
        Map<String, String> configMap = configService.getConfigMap(
                SysConfigKeyConstant.LS_ALLOW_UPLOAD_FILE_SIZE,
                SysConfigKeyConstant.LS_ALLOW_UPLOAD_FILE_SUFFIX
        );

        // 获取允许上传文件大小和允许上传文件的后缀
        BigDecimal allowSize = StringUtil.eval(configMap.get(SysConfigKeyConstant.LS_ALLOW_UPLOAD_FILE_SIZE));
        String allowSuffix = configMap.get(SysConfigKeyConstant.LS_ALLOW_UPLOAD_FILE_SUFFIX);

        // 验证上传大小
        if (
                allowSize != null &&
                        // 正数：size > -1；0：size == -1；负数：size < -1
                        allowSize.compareTo(BigDecimal.valueOf(-1)) != 0 &&
                        allowSize.compareTo(new BigDecimal(file.getSize())) < 0
        ) {
            return ApiResponse.error("上传文件大小超出指定范围");
        }

        // 验证上传文件后缀
        if (allowSuffix != null && !".".equals(allowSuffix)) {
            List<String> suffixList = List.of(allowSuffix.split(","));

            if (!suffixList.contains(suffix)) {
                return ApiResponse.error("服务器不允许上传“." + suffix + "”格式的文件");
            }
        }

        // 文件上传路径
        String filepath = "upload/_ls/" + (isTemp ? ".temp/" : "") +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "/";
        // 文件前缀：文件后缀_时间戳_八位数随机数
        String prefix = suffix +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("-HH_mm_ss_SSS-")) +
                RdmUtil.num(8);

        if (isOldName) {
            filepath += prefix + "/" + filename;
        } else {
            filepath += prefix + "." + suffix;
        }

        // 静态资源目录觉得路径，默认 /resources/
        String resourcePath = System.getProperty("user.dir") + environment.getProperty("leaf.resource","/resources/");

        try {
            // 创建文件
            FileUtil.createFile(new File(resourcePath + filepath));
            // 写入文件
            file.write(resourcePath + filepath);
        } catch (IOException e) {
            SysLog.error("【系统-通用-上传文件】\n", SysLog.getException(e));
            return ApiResponse.error("上传失败");
        }

        return ApiResponse.success("/" + filepath);
    }
}
