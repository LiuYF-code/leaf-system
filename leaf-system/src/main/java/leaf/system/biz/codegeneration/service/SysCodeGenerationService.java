package leaf.system.biz.codegeneration.service;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import leaf.system.biz.devdoc.domain.dto.SysDBInfoDTO;
import leaf.system.biz.devdoc.domain.po.SysDBInfoPO;
import leaf.system.biz.devdoc.mapper.SysDevDocMapper;
import leaf.system.constant.KeyWordArray;
import leaf.system.util.base.ParamValidator;
import leaf.system.util.base.StringUtil;
import leaf.system.biz.codegeneration.domain.dto.SysCodeGenerationDownloadDTO;
import leaf.system.biz.codegeneration.domain.dto.SysCodeGenerationGenCodeDTO;
import leaf.system.biz.dataconfig.service.SysDataConfigService;
import leaf.system.util.HttpUtil;
import leaf.system.core.PebbleTemplateEngine;
import leaf.system.core.SysLog;
import leaf.system.config.SystemConfig;
import leaf.system.model.ApiResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 系统-代码生成模块 服务类
 *
 * @author LiuYF
 * @since 2026-07-09
 */
@Service
public class SysCodeGenerationService {
    private static final String DATA_CONFIG_KEY_PREFIX = "ls:codeGenConfig:";

    @Autowired
    private SysDevDocMapper devDocMapper;
    @Autowired
    private SysDataConfigService dataConfigService;

    /**
     * 获取数据库表格信息
     *
     * @param dto SysCodeGenerationDto
     * @return ApiResponse
     */
    public ApiResponse getDBTableInfo(SysDBInfoDTO dto) {
        // 处理排序
        if (
                StringUtils.isBlank(dto.getSortColum()) ||
                        !Arrays.asList("tableName", "createTime", "updateTime").contains(dto.getSortColum())
        ) {
            dto.setSortColum("tableName");
        }
        dto.setSortColum(StringUtil.humpToUnderline(dto.getSortColum()));

        if (!StringUtils.equals("asc", dto.getSortOrder())) {
            dto.setSortOrder("desc");
        }

        List<SysDBInfoPO> list = devDocMapper.getDBTableInfoList(dto);
        return ApiResponse.success(list);
    }

    /**
     * 获取数据库表格字段信息
     *
     * @param tableName 表名
     * @return ApiResponse
     */
    public ApiResponse getDBTableFieldInfo(String tableName) {
        // 主类包路径
        String mainClassPath = null;
        if (SystemConfig.MainClass != null) {
            mainClassPath = SystemConfig.MainClass.getPackage().getName();
        }
        List<SysDBInfoPO> fieldList = devDocMapper.getDBTableFieldInfo(List.of(tableName));

        // 分离名称和备注
        for (SysDBInfoPO field : fieldList) {
            String columnComment = field.get("columnComment");
            NameRemark nameRemark = this.getNameRemark(columnComment);
            field.put("columnComment", nameRemark.name());
            field.put("columnRemark", nameRemark.remark());
        }

        return ApiResponse.success(fieldList)
                .put("package", mainClassPath + ".biz." + tableName.replace("_", ""));
    }

    /**
     * 生成代码
     *
     * @param dto SysCodeGenerationGenCodeDto
     * @return ApiResponse
     */
    public ApiResponse generationCode(SysCodeGenerationGenCodeDTO dto) {
        // 参数验证
        String tableName = dto.getTableName();
        String tableComment = dto.getTableComment();
        String className = dto.getClassName();
        String apiRootPath = dto.getApiRootPath();
        String primaryKeyColumnName = dto.getPrimaryKey();
        String packageName = dto.getPackageName();
        List<SysCodeGenerationGenCodeDTO.ColumnList> columnInfoList = dto.getColumnList();

        ParamValidator validator = ParamValidator.create()
                .notBlank(tableName, "表名不能为空")
                .notBlank(tableComment, "表描述不能为空")
                .notBlank(className, "类名不能为空")
                .notBlank(apiRootPath, "接口根地址不能为空")
                .notBlank(primaryKeyColumnName, "主键字段名不能为空")
                .notBlank(packageName, "包名不能为空")
                .notEmpty(columnInfoList, "至少需要一个字段信息");

        if (validator.hasError()) {
            return ApiResponse.error(validator.getMessage());
        }

        // 参数处理
        // 表描述去掉最后一个字符
        tableComment = !tableComment.isEmpty() ? tableComment.substring(0, tableComment.length() - 1) : tableComment;
        // 类名（大驼峰）
        String classNameBigHump = className.substring(0, 1).toUpperCase() + className.substring(1);
        // 主键字段（小驼峰）
        String primaryKeyColumnSmallHump = this.handleJavaKeyword(StringUtil.underlineToHump(primaryKeyColumnName));

        // 准备数据上下文
        Map<String, Object> context = new HashMap<>();

        // 表名（下划线）
        context.put("tableName", tableName);
        // 表描述
        context.put("tableDesc", tableComment);
        // 包名
        context.put("packageName", packageName);
        // 类名（小驼峰）
        context.put("className", className);
        // 类名（大驼峰）
        context.put("classNameBigHump", classNameBigHump);
        // 接口根地址
        context.put("apiRootPath", apiRootPath);
        // 主键字段（下划线）
        context.put("primaryKeyColumnName", primaryKeyColumnName);
        // 主键字段（小驼峰）
        context.put("primaryKeyColumnSmallHump", primaryKeyColumnSmallHump);
        // api地址
        context.put("apiPath", dto.getApiPath());
        // 作者
        context.put("authorName", StringUtils.isNotBlank(dto.getAuthor()) ? dto.getAuthor() : "Leaf");
        // 当天日期
        context.put("currentData", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        // 处理字段信息
        int tableWidth = 240; // 基础宽度
        // 是否有编辑字段
        boolean hasEdit = false;
        // 是否有排序
        boolean hasSort = false;
        // 是否有逻辑删除
        boolean hasLogicDelete = false;

        // 字段信息列表
        List<Map<String, Object>> columnInfos = new ArrayList<>();
        context.put("columnInfoList", columnInfos);
        // 编辑字段列表
        List<Map<String, Object>> editList = new ArrayList<>();
        context.put("editList", editList);

        for (SysCodeGenerationGenCodeDTO.ColumnList columnInfo : columnInfoList) {
            // 字段（下划线）
            String columnUnderLine = columnInfo.getColumnName().toLowerCase();
            // 标题（字段描述）
            String columnTitle = columnInfo.getTitle();
            // 是否是主键
            boolean isPrimaryKey = primaryKeyColumnName.equals(columnUnderLine);

            Map<String, Object> columnInfoResult = new HashMap<>();
            columnInfos.add(columnInfoResult);
            // 是否是主键
            columnInfoResult.put("isPrimaryKey", isPrimaryKey);
            // 字段（下划线）
            columnInfoResult.put("columnUnderLine", columnUnderLine);
            // 字段（小驼峰）
            String columnSmallHump = handleJavaKeyword(StringUtil.underlineToHump(columnUnderLine));
            columnInfoResult.put("columnSmallHump", columnSmallHump);
            // 字段（大驼峰）
            columnInfoResult.put("columnBigHump", columnSmallHump.substring(0, 1).toUpperCase() + columnSmallHump.substring(1));
            // 标题（字段描述）
            columnInfoResult.put("columnTitle", columnTitle);
            // 是否搜索
            columnInfoResult.put("isSearch", columnInfo.getSearch());
            // 是否排序
            columnInfoResult.put("isSort", columnInfo.getSort());
            // 是否必填
            columnInfoResult.put("isNotNull", columnInfo.getNotNull());
            // 是否编辑
            columnInfoResult.put("isEdit", columnInfo.getEdit());
            // 是否是公共字段
            columnInfoResult.put("isPublicField", columnInfo.getPublicField());
            // 是否显示
            columnInfoResult.put("isVisible", columnInfo.getVisible());
            // 对齐
            columnInfoResult.put("align", columnInfo.getAlign());
            // 控件类型 1:输入框 2:密码框 3:日期选择器 4:日期时间选择器 5:选择器 6:开关
            columnInfoResult.put("controlType", columnInfo.getControlType());

            // 处理类型 和 长度
            NameRemark typeAndLength = this.getNameRemark(columnInfo.getColumnType());

            switch (typeAndLength.name) {
                case "tinyint":
                case "smallint":
                case "mediumint":
                case "int":
                case "bit":
                case "year":
                    columnInfoResult.put("columnType", "Integer");
                    break;
                case "bigint":
                    columnInfoResult.put("columnType", "Long");
                    break;
                case "decimal":
                    columnInfoResult.put("columnType", "BigDecimal");
                    break;
                case "float":
                    columnInfoResult.put("columnType", "Float");
                    break;
                case "double":
                    columnInfoResult.put("columnType", "Double");
                    break;
                case "date":
                    columnInfoResult.put("columnType", "LocalDate");
                    break;
                case "datetime":
                case "timestamp":
                    columnInfoResult.put("columnType", "LocalDateTime");
                    break;
                case "time":
                    columnInfoResult.put("columnType", "LocalTime");
                    break;
                case "blob":
                    columnInfoResult.put("columnType", "byte[]");
                    break;
                case "char":
                case "varchar":
                case "text":
                case "mediumtext":
                case "longtext":
                case "json":
                default:
                    columnInfoResult.put("columnType", "String");
            }

            columnInfoResult.put("columnLength", typeAndLength.remark == null ? "" : typeAndLength.remark);

            // 排序字段
            if (!isPrimaryKey && columnInfo.getSort()) {
                hasSort = true;
            }

            // 表格宽度累加
            if (isPrimaryKey) {
                tableWidth += 100;
            } else if (columnInfo.getVisible()) {
                Integer width = columnInfo.getWidth();
                if (width != null && width > 0 && width <= 500) {
                    tableWidth += width;
                    // 宽度
                    columnInfoResult.put("width", width);
                } else {
                    tableWidth += 100;
                    columnInfoResult.put("width", null);
                }
                tableWidth += 100;
            }

            // 编辑字段
            if (!isPrimaryKey && columnInfo.getEdit()) {
                hasEdit = true;
                editList.add(columnInfoResult);
            }

            // 逻辑删除
            if ("ls_deleted".equals(columnUnderLine)) {
                hasLogicDelete = true;
            }

            // 如果是必填项但不是编辑项，返回失败
            if (!isPrimaryKey && columnInfo.getNotNull() && !columnInfo.getEdit()) {
                return ApiResponse.error("只有可以编辑的字段才可设为必填");
            }
        }

        if (!hasEdit) {
            return ApiResponse.error("编辑至少需要选择一个字段");
        }

        // 保存到上下文
        // 是否有排序字段（主键除外）
        context.put("hasSort", hasSort);
        // 是否有逻辑删除
        context.put("hasLogicDelete", hasLogicDelete);
        // 表格宽度
        context.put("tableWidth", tableWidth);

        // 使用代码生成器生成代码
        // 生成各种代码
        List<Map<String, String>> result = new ArrayList<>();
        this.generateCodeFile(result, context, packageName, className, classNameBigHump, dto.getComponentPath(), dto.getApiPath());

        return ApiResponse.success(result)
                .put("menuName", tableComment + "管理");
    }

    /**
     * 获取配置
     *
     * @param tableName 表名
     * @return ApiResponse
     */
    public ApiResponse getConfig(String tableName) {
        if (StringUtils.isBlank(tableName)) {
            return ApiResponse.error("表名不能为空");
        }

        String key = DATA_CONFIG_KEY_PREFIX + tableName;
        return ApiResponse.success(dataConfigService.getDataConfig(key));
    }

    /**
     * 保存配置
     *
     * @param tableName 表名
     * @param content 配置内容
     * @return ApiResponse
     */
    public ApiResponse saveConfig(String tableName, String content) {
        if (StringUtils.isBlank(tableName)) {
            return ApiResponse.error("表名不能为空");
        }

        String key = DATA_CONFIG_KEY_PREFIX + tableName;
        boolean result = dataConfigService.saveDataConfig(key, content, "系统:代码生成配置:" + tableName);
        return result ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 删除配置
     *
     * @param tableName 表名
     * @return ApiResponse
     */
    public ApiResponse deleteConfig(String tableName) {
        if (StringUtils.isBlank(tableName)) {
            return ApiResponse.error("表名不能为空");
        }

        String key = DATA_CONFIG_KEY_PREFIX + tableName;
        return ApiResponse.success(dataConfigService.deleteDataConfig(key));
    }

    /**
     * 下载
     *
     * @param dto SysCodeGenerationDownloadDTO
     */
    public void download(SysCodeGenerationDownloadDTO dto) {
        HttpServletResponse response = HttpUtil.response();
        List<SysCodeGenerationDownloadDTO.GenCodeList> genCodeList = dto.getGenCodeList();

        if (CollectionUtils.isEmpty(genCodeList)) {
            return;
        }

        // 设置响应头
        response.setContentType("application/zip");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String fileName = URLEncoder.encode(
                "generated-code.zip",
                StandardCharsets.UTF_8
        ).replaceAll("\\+", "%20");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename*=UTF-8''" + fileName
        );

        // 直接写入响应流
        try (
                ServletOutputStream outputStream = response.getOutputStream();
                ZipOutputStream zipOutputStream = new ZipOutputStream(
                        new BufferedOutputStream(outputStream),
                        StandardCharsets.UTF_8
                )
        ) {
            for (SysCodeGenerationDownloadDTO.GenCodeList item : genCodeList) {
                if (item == null) {
                    continue;
                }

                String path = item.getPath();
                String filename = item.getFilename();
                String content = item.getContent();

                if (filename == null || filename.isBlank()) {
                    continue;
                }

                // 处理 ZIP 中的文件路径
                String zipPath = this.buildZipPath(path, filename);

                ZipEntry zipEntry = new ZipEntry(zipPath);
                zipOutputStream.putNextEntry(zipEntry);

                if (content != null) {
                    // 写入内容
                    zipOutputStream.write(
                            content.getBytes(StandardCharsets.UTF_8)
                    );
                }

                zipOutputStream.closeEntry();
            }
            zipOutputStream.finish();
        } catch (IOException e) {
            SysLog.error("【系统-代码生成-下载】\n", SysLog.getException(e));
        }
    }

    /**
     * 生成代码文件
     *
     * @param result 结果
     * @param context 上下文
     * @param packageName 包名
     * @param className 类名(小驼峰)
     * @param classNameBigHump 类名大驼峰
     * @param componentPath 组件地址
     * @param apiPath api地址
     */
    private void generateCodeFile(
            List<Map<String, String>> result,
            Map<String, Object> context,
            String packageName,
            String className,
            String classNameBigHump,
            String componentPath,
            String apiPath) {
        // 包地址
        String packagePath = packageName.replace(".", "/");

        // 1. 生成实体类代码
        String javaEntityCode = PebbleTemplateEngine.generate("ls/codetemplate/backend/entity.java.peb", context);
        result.add(this.createCodeFile("/后端/main/java/" + packagePath + "/domain", classNameBigHump + ".java", "java", javaEntityCode));

        String javaDTOCode = PebbleTemplateEngine.generate("ls/codetemplate/backend/dto.java.peb", context);
        result.add(this.createCodeFile("/后端/main/java/" + packagePath + "/domain/dto", classNameBigHump + "DTO.java", "java", javaDTOCode));

        String javaPOCode = PebbleTemplateEngine.generate("ls/codetemplate/backend/po.java.peb", context);
        result.add(this.createCodeFile("/后端/main/java/" + packagePath + "/domain/po", classNameBigHump + "PO.java", "java", javaPOCode));

        String javaVOCode = PebbleTemplateEngine.generate("ls/codetemplate/backend/vo.java.peb", context);
        result.add(this.createCodeFile("/后端/main/java/" + packagePath + "/domain/vo", classNameBigHump + "VO.java", "java", javaVOCode));

        // 2. 生成mapper代码
        String javaMapperCode = PebbleTemplateEngine.generate("ls/codetemplate/backend/mapper.java.peb", context);
        result.add(this.createCodeFile("/后端/main/java/" + packagePath + "/mapper", classNameBigHump + "Mapper.java", "java", javaMapperCode));

        String xmlMapperCode = PebbleTemplateEngine.generate("ls/codetemplate/backend/mapper.xml.peb", context);
        result.add(this.createCodeFile("/后端/main/resources/mapper/", classNameBigHump + "Mapper.xml", "xml", xmlMapperCode));

        // 4. 生成service代码
        String javaServiceCode = PebbleTemplateEngine.generate("ls/codetemplate/backend/service.java.peb", context);
        result.add(this.createCodeFile("/后端/main/java/" + packagePath + "/service", classNameBigHump + "Service.java", "java", javaServiceCode));

        // 5. 生成控制器代码
        String javaControllerCode = PebbleTemplateEngine.generate("ls/codetemplate/backend/controller.java.peb", context);
        result.add(this.createCodeFile("/后端/main/java/" + packagePath + "/controller", classNameBigHump + "Controller.java", "java", javaControllerCode));

        // 7. 生成package-info代码
        String javaPackageInfoCode = PebbleTemplateEngine.generate("ls/codetemplate/backend/package-info.java.peb", context);
        result.add(this.createCodeFile("/后端/main/java/" + packagePath, "package-info.java", "java", javaPackageInfoCode));

        // 7. 生成前端api代码
        String jsApiCode = PebbleTemplateEngine.generate("ls/codetemplate/frontend/api.js.peb", context);
        result.add(this.createCodeFile("/前端/" + apiPath, className + ".js", "js", jsApiCode));

        // 8. 生成前端config代码
        String jsConfigCode = PebbleTemplateEngine.generate("ls/codetemplate/frontend/config.js.peb", context);
        result.add(this.createCodeFile("/前端/" + componentPath + "js/", "config.js", "js", jsConfigCode));

        // 9. 生成前端edit弹窗代码
        String vueEditModelCode = PebbleTemplateEngine.generate("ls/codetemplate/frontend/editModel.vue.peb", context);
        result.add(this.createCodeFile("/前端/" + componentPath + "components/", "Edit.vue", "html", vueEditModelCode));

        // 10. 生成前端edit页面代码
        String vueEditCode = PebbleTemplateEngine.generate("ls/codetemplate/frontend/edit.vue.peb", context);
        result.add(this.createCodeFile("/前端/" + componentPath, "edit.vue", "html", vueEditCode));


        // 11 生成前端index页面代码
        String vueIndexCode = PebbleTemplateEngine.generate("ls/codetemplate/frontend/index.vue.peb", context);
        result.add(this.createCodeFile("/前端/" + componentPath, "index.vue", "html", vueIndexCode));
    }

    /**
     * 创建代码文件对象
     *
     * @param filename 文件名称
     * @param language 语言
     * @param content 内容
     * @return Map<String, String>
     */
    private Map<String, String> createCodeFile(String path, String filename, String language, String content) {
        Map<String, String> file = new HashMap<>();
        file.put("path", path);
        file.put("filename", filename);
        file.put("language", language);
        file.put("content", content);
        return file;
    }

    /**
     * 处理Java关键字
     *
     * @param fieldName 字段名
     * @return 处理后的字段名
     */
    private String handleJavaKeyword(String fieldName) {
        return Arrays.asList(KeyWordArray.JAVA).contains(fieldName) ? "_" + fieldName : fieldName;
    }

    // 构建压缩包路径
    private String buildZipPath(String path, String filename) {
        if (path == null || path.isBlank()) {
            return filename;
        }

        // Windows 路径统一成 /
        path = path.replace("\\", "/");
        // 去掉开头的 /
        path = path.replaceFirst("^/+", "");
        // 去掉结尾的 /
        path = path.replaceFirst("/+$", "");
        return path + "/" + filename;
    }

    /**
     * 匹配中英文括号
     */
    private static final Pattern BRACKET_PATTERN = Pattern.compile("[（(]([^（）()]*)[）)]");

    /**
     * 名称备注分离
     * <p>
     *     <ul>
     *         <li>括号规则：括号外为名称，括号内为备注</li>
     *         <li>分号规则：第一个中英文分号</li>
     *         <li>空格规则：第一个空白字符</li>
     *     </ul>
     * </p>
     *
     * @param value 原始内容
     * @return 分离结果
     */
    private NameRemark getNameRemark(String value) {
        if (value == null || value.trim().isEmpty()) {
            return new NameRemark("", "");
        }

        String source = value.trim();

        // 1. 括号规则：括号外为名称，括号内为备注
        Matcher matcher = BRACKET_PATTERN.matcher(source);
        if (matcher.find()) {
            String remark = matcher.group(1).trim();
            String name = (source.substring(0, matcher.start()) + source.substring(matcher.end())).trim();
            return new NameRemark(name, remark);
        }

        // 2. 分号规则：第一个中英文分号
        int semicolonIndex = this.firstIndexOf(source, ';', '；');
        if (semicolonIndex >= 0) {
            return new NameRemark(
                    source.substring(0, semicolonIndex).trim(),
                    source.substring(semicolonIndex + 1).trim()
            );
        }

        // 3. 空格规则：第一个空白字符
        Matcher spaceMatcher = Pattern.compile("\\s").matcher(source);
        if (spaceMatcher.find()) {
            return new NameRemark(
                    source.substring(0, spaceMatcher.start()).trim(),
                    source.substring(spaceMatcher.end()).trim()
            );
        }

        // 4. 没有备注
        return new NameRemark(source, "");
    }

    /**
     * 第一个匹配的索引
     *
     * @param value 需要匹配的字符串
     * @param chars 需要匹配的字符
     * @return 第一个匹配的索引
     */
    private int firstIndexOf(String value, char... chars) {
        int index = -1;
        for (char c : chars) {
            int current = value.indexOf(c);
            if (current >= 0 && (index < 0 || current < index)) {
                index = current;
            }
        }
        return index;
    }

    private record NameRemark(String name, String remark) {
    }
}
