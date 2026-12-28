/*
 Navicat Premium Data Transfer

 Source Server         : localhost-MySQL82
 Source Server Type    : MySQL
 Source Server Version : 80028 (8.0.28)
 Source Host           : localhost:3307
 Source Schema         : leaf.system.vue

 Target Server Type    : MySQL
 Target Server Version : 80028 (8.0.28)
 File Encoding         : 65001

 Date: 28/12/2026 19:22:36
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `config_id` int NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` bigint NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` bigint NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `config_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置键',
  `config_value` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '配置值',
  `config_desc` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '配置描述',
  `config_type` tinyint NOT NULL DEFAULT 1 COMMENT '配置类型;1:文本;2:开关;3:文件;4:图片;',
  `access_level` tinyint NOT NULL DEFAULT 1 COMMENT '访问等级;1:不可访问;2:后台用户;3:前台用户;4:公开;',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, NULL, NULL, '2026-11-20 14:42:56', 1, '0', NULL, 'ls-defaultSystemGlobalConfig', '{\"language\":\"zh_CN\",\"colorIndex\":1,\"borderRadius\":6,\"fontSize\":14,\"componentSize\":\"middle\",\"menuMode\":\"Default\",\"menuTheme\":\"dark\",\"topTheme\":\"light\",\"menuWidth\":210,\"isOnlyOpenCurrentMenu\":true,\"isHeaderFixed\":true,\"enableMultiTab\":true,\"footerVisible\":true}', '默认系统全局配置', 1, 2, '');
INSERT INTO `sys_config` VALUES (2, NULL, NULL, NULL, NULL, '0', NULL, 'ls-systemCode', 'leaf-system', '系统标识符', 1, 1, NULL);
INSERT INTO `sys_config` VALUES (3, NULL, NULL, '2026-11-21 09:24:29', 1, '0', NULL, 'ls-backendName', 'Leaf 管理系统', '后台名称', 1, 3, '');
INSERT INTO `sys_config` VALUES (4, NULL, NULL, '2026-11-21 09:15:05', 1, '0', NULL, 'ls-backendLogo', '/upload/_ls/logo64x64.png', '后台logo', 4, 3, NULL);
INSERT INTO `sys_config` VALUES (5, '2025-10-04 14:41:55', 1, '2026-11-21 09:17:36', 1, '0', NULL, 'ls-backendFooterContent', '© 2023 Leaf 管理系统', '后台页脚内容', 1, 2, '');
INSERT INTO `sys_config` VALUES (6, NULL, NULL, '2026-11-20 11:29:53', 1, '0', NULL, 'ls-allowUploadFileSize', '1024*1024*5000', '允许上传文件大小(B)', 1, 1, '\'-1\'表示不限制大小');
INSERT INTO `sys_config` VALUES (7, NULL, NULL, '2026-11-20 11:30:24', 1, '0', NULL, 'ls-allowUploadFileSuffix', 'txt,zip,rar,jpg,jpeg,png,gif,webp,svg,ico,mp3,flac,mid,wma,mp4,swf,wmv,avi,doc,docx,xls,xlsx,csv,pptx,pdf,xml', '允许上传的文件后缀', 1, 1, '用于系统上传文件接口，\'.\'表示不限制后缀');
INSERT INTO `sys_config` VALUES (8, NULL, NULL, '2026-12-26 17:19:59', 1, '0', NULL, 'ls-enableBackendLoginValid', '1', '启用后台登录验证', 2, 3, '');
INSERT INTO `sys_config` VALUES (9, NULL, NULL, '2026-11-30 21:01:04', 1, '0', NULL, 'ls-backendLoginValidTime', '30*24*60*60', '后台登录有效时间(秒)', 1, 1, '30天');
INSERT INTO `sys_config` VALUES (10, NULL, NULL, '2026-11-26 16:45:53', 1, '0', NULL, 'ls-frontendLoginValidTime', '90*24*60*60', '前台登录有效时间(秒)', 1, 1, '90天');
INSERT INTO `sys_config` VALUES (11, NULL, NULL, '2026-12-02 14:47:43', 1, '0', NULL, 'ls-isShowNotPermissionComponent', '1', '是否显示无权限组件', 2, 1, '');
INSERT INTO `sys_config` VALUES (12, NULL, NULL, '2026-11-21 13:47:14', 1, '0', NULL, 'fileTest', '[\"/upload/_ls/20261121/xlsx-12_11_08_490-03001083.xlsx\",\"/upload/_ls/20261121/jpg-12_11_18_341-76779535.jpg\",\"/upload/_ls/20261121/jpg-12_11_18_342-84028182.jpg\",\"/upload/_ls/20261121/png-13_36_27_449-39936693.png\",\"/upload/_ls/20261121/png-13_42_11_904-44401733.png\",\"/upload/_ls/20261121/webp-13_45_12_889-79661445.webp\"]', '附件测试', 3, 1, NULL);
INSERT INTO `sys_config` VALUES (13, '2026-11-21 14:04:15', NULL, '2026-12-28 15:08:49', 1, '0', NULL, 'test', '1', '测试', 2, 3, NULL);

-- ----------------------------
-- Table structure for sys_data_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_data_config`;
CREATE TABLE `sys_data_config`  (
  `data_config_id` int NOT NULL AUTO_INCREMENT COMMENT '数据配置ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `config_key` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '键',
  `value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '配置值',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`data_config_id`) USING BTREE,
  UNIQUE INDEX `uk_sys_data_config_config_key`(`config_key` ASC) USING BTREE COMMENT '唯一索引: config_key'
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-数据配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_data_config
-- ----------------------------

-- ----------------------------
-- Table structure for sys_data_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_data_dict`;
CREATE TABLE `sys_data_dict`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '编码',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '名称',
  `is_enable` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否启用;0:否;1:是;',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-数据字典表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_data_dict
-- ----------------------------
INSERT INTO `sys_data_dict` VALUES (1, '2026-12-04 11:25:22', '1', '2026-12-08 15:19:47', '1', '0', NULL, 'SYS_TIMEDTASK_GROUP', '系统/定时任务/分组', '1', NULL);
INSERT INTO `sys_data_dict` VALUES (2, '2026-12-08 17:22:09', '1', '2026-12-08 17:32:30', '1', '0', NULL, 'SYS_MESSAGE_TYPE', '系统/系统消息/类型', '1', NULL);
INSERT INTO `sys_data_dict` VALUES (3, '2026-12-26 01:22:37', '1', '2026-12-26 01:23:14', '1', '0', NULL, 'SYS_UPDATELOG_PLATFORM', '系统/更新日志/平台', '1', NULL);

-- ----------------------------
-- Table structure for sys_data_dict_item
-- ----------------------------
DROP TABLE IF EXISTS `sys_data_dict_item`;
CREATE TABLE `sys_data_dict_item`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `dict_id` int NOT NULL COMMENT '字典ID',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '名称',
  `value` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '值',
  `is_enable` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否启用;0:否;1:是;',
  `expansion` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '扩展属性',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-数据字典项表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_data_dict_item
-- ----------------------------
INSERT INTO `sys_data_dict_item` VALUES (1, '2026-12-04 11:27:29', '1', '2026-12-08 15:23:57', '1', '0', NULL, 1, '默认', 'default', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (2, '2026-12-04 11:27:41', '1', '2026-12-04 12:47:18', '1', '0', NULL, 1, '系统', 'system', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (3, '2026-12-04 11:27:52', '1', '2026-12-04 12:47:21', '1', '0', NULL, 1, '用户', 'user', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (4, '2026-12-08 17:24:06', '1', '2026-12-08 17:24:20', '1', '0', NULL, 2, '系统通知', 'SYSTEM', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (5, '2026-12-08 17:26:01', '1', '2026-12-08 17:26:01', '1', '0', NULL, 2, '公告', 'ANNOUNCEMENT', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (6, '2026-12-08 17:27:29', '1', '2026-12-08 17:27:29', '1', '0', NULL, 2, '审批通知', 'APPROVAL', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (7, '2026-12-08 17:28:32', '1', '2026-12-08 17:28:32', '1', '0', NULL, 2, '任务提醒', 'TASK', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (8, '2026-12-26 01:24:20', '1', '2026-12-26 01:24:20', '1', '0', NULL, 3, '全部', 'all', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (9, '2026-12-26 01:24:43', '1', '2026-12-26 01:24:43', '1', '0', NULL, 3, 'web', 'web', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (10, '2026-12-26 01:24:53', '1', '2026-12-26 01:25:12', '1', '0', NULL, 3, 'PC端', 'pc', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (11, '2026-12-26 01:25:03', '1', '2026-12-26 01:25:03', '1', '0', NULL, 3, 'APP', 'app', '1', NULL, 0, '');
INSERT INTO `sys_data_dict_item` VALUES (12, '2026-12-26 01:25:51', '1', '2026-12-26 01:25:51', '1', '0', NULL, 3, '小程序', 'miniprogram', '1', NULL, 0, '');

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `parent_id` int NULL DEFAULT NULL COMMENT '父ID',
  `id_path` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'ID路径',
  `dept_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '部门名称',
  `manager_id` int NULL DEFAULT NULL COMMENT '负责人ID',
  `is_disable` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否禁用',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-部门表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept` VALUES (1, '2026-12-22 17:48:13', '1', '2026-12-25 10:06:16', '1', '0', NULL, NULL, '/1/', '科技有限公司', 1, '0', NULL, NULL);
INSERT INTO `sys_dept` VALUES (2, '2026-12-22 17:49:39', '1', '2026-12-25 10:14:33', '1', '0', NULL, 1, '/1/2/', '总部', 2, '0', 1, NULL);
INSERT INTO `sys_dept` VALUES (3, '2026-12-22 17:49:55', '1', '2026-12-24 11:43:09', '1', '0', NULL, 1, '/1/3/', '分部', NULL, '0', 2, NULL);
INSERT INTO `sys_dept` VALUES (4, '2026-12-22 17:51:07', '1', '2026-12-23 14:51:46', '1', '0', NULL, 2, '/1/2/4/', '产品部', NULL, '0', NULL, NULL);
INSERT INTO `sys_dept` VALUES (5, '2026-12-22 17:51:13', '1', '2026-12-23 14:51:47', '1', '0', NULL, 2, '/1/2/5/', '研发部', NULL, '0', NULL, NULL);
INSERT INTO `sys_dept` VALUES (6, '2026-12-22 17:52:18', '1', '2026-12-23 14:51:49', '1', '0', NULL, 2, '/1/2/6/', '行政部', NULL, '0', NULL, NULL);
INSERT INTO `sys_dept` VALUES (7, '2026-12-23 11:17:51', '1', '2026-12-23 14:51:50', '1', '0', NULL, 2, '/1/2/7/', '市场部', NULL, '0', NULL, NULL);
INSERT INTO `sys_dept` VALUES (8, '2026-12-23 11:18:01', '1', '2026-12-25 10:31:04', '1', '0', NULL, 2, '/1/2/8/', '测试总部', NULL, '0', NULL, NULL);
INSERT INTO `sys_dept` VALUES (9, '2026-12-23 15:02:28', '1', '2026-12-23 15:02:43', '1', '0', NULL, 3, '/1/3/9/', '市场部', NULL, '0', NULL, NULL);
INSERT INTO `sys_dept` VALUES (10, '2026-12-23 15:02:49', '1', '2026-12-23 15:02:49', '1', '0', NULL, 3, '/1/3/10/', '测试部', NULL, '0', NULL, NULL);

-- ----------------------------
-- Table structure for sys_login_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` int NOT NULL COMMENT '用户ID',
  `account` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账号',
  `login_time` datetime NULL DEFAULT NULL COMMENT '登录时间',
  `login_ip` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '登录IP',
  `login_ip_region` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '登录IP地区',
  `user_agent` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'user-agent',
  `result` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '结果1;成功:2:失败;',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-登录日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_login_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` int NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `parent_menu_id` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '父级菜单ID',
  `active_menu_id` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '激活菜单项',
  `menu_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单名称',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '菜单图标',
  `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'url',
  `component` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '组件',
  `link` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '链接',
  `type` tinyint NOT NULL DEFAULT 2 COMMENT '类型;1:菜单目录;2:菜单项;3:iframe;4:此页面;5:新页面;6:功能权限;',
  `permission_key` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '权限标识',
  `is_show` tinyint NOT NULL DEFAULT 0 COMMENT '是否显示',
  `page_cachable` tinyint NULL DEFAULT NULL COMMENT '开启页面缓存',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`menu_id`) USING BTREE,
  INDEX `idx_sys_menu_is_show`(`is_show` ASC) USING BTREE COMMENT '普通索引: is_show'
) ENGINE = InnoDB AUTO_INCREMENT = 78 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-菜单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, NULL, NULL, '2026-12-28 15:08:14', '1', '0', NULL, NULL, NULL, '首页', 'DashboardOutlined', '/backend/home', '/backend/home/index.vue', NULL, 2, NULL, 1, 1, 77, NULL);
INSERT INTO `sys_menu` VALUES (2, '2025-10-31 21:26:53', '1', '2026-08-29 11:54:32', '1', '0', NULL, NULL, NULL, '功能权限', '', '', NULL, NULL, 6, NULL, 0, NULL, 2, '');
INSERT INTO `sys_menu` VALUES (3, NULL, NULL, '2026-11-19 17:56:46', '1', '0', NULL, NULL, NULL, '开发', 'ToolOutlined', '', NULL, NULL, 1, NULL, 1, NULL, 3, NULL);
INSERT INTO `sys_menu` VALUES (4, NULL, NULL, '2026-11-19 17:56:11', '1', '0', NULL, NULL, NULL, '服务器管理', 'DatabaseOutlined', '', NULL, NULL, 1, NULL, 1, NULL, 4, '');
INSERT INTO `sys_menu` VALUES (5, NULL, NULL, '2026-12-25 23:50:11', '1', '0', NULL, NULL, NULL, '系统管理', 'SettingOutlined', '', NULL, NULL, 1, NULL, 1, NULL, 9, NULL);
INSERT INTO `sys_menu` VALUES (6, NULL, NULL, '2026-12-26 17:11:37', '1', '0', NULL, '3', NULL, '开发文档', 'AppstoreOutlined', '/backend/ls/developer/devDoc', '/backend/_ls/developer/devDoc/index.vue', NULL, 2, 'lspk:ls:devDoc:get', 1, 1, 5, NULL);
INSERT INTO `sys_menu` VALUES (7, NULL, NULL, '2026-05-27 19:43:43', '1', '0', NULL, '5', NULL, '菜单管理', 'BarsOutlined', '', NULL, NULL, 1, NULL, 1, NULL, 44, NULL);
INSERT INTO `sys_menu` VALUES (8, NULL, NULL, '2026-12-01 17:12:22', '1', '0', NULL, '7', NULL, '菜单列表', '', '/backend/ls/systemManage/menu', '/backend/_ls/systemManage/menu/index.vue', NULL, 2, 'lspk:ls:menu:get', 1, 1, 43, NULL);
INSERT INTO `sys_menu` VALUES (9, NULL, NULL, '2026-11-29 13:52:45', '1', '0', NULL, '8', '8', '菜单详情', '', '/backend/ls/systemManage/menu/:type/:id', '/backend/_ls/systemManage/menu/edit.vue', NULL, 2, NULL, 0, 0, 42, NULL);
INSERT INTO `sys_menu` VALUES (10, NULL, NULL, '2026-12-26 14:22:06', '1', '0', NULL, '7', NULL, '菜单树', '', '/backend/ls/systemManage/menu/tree', '/backend/_ls/systemManage/menu/tree.vue', NULL, 2, 'lspk:ls:menu:get', 1, 1, 41, NULL);
INSERT INTO `sys_menu` VALUES (11, NULL, NULL, '2026-11-25 11:40:00', '1', '0', NULL, '7', NULL, '菜单管理/修改', '', '', NULL, NULL, 6, 'lspk:ls:menu:update', 0, NULL, 40, NULL);
INSERT INTO `sys_menu` VALUES (12, NULL, NULL, '2026-08-29 12:00:46', '1', '0', NULL, '7', NULL, '菜单管理/添加', '', '', NULL, NULL, 6, 'lspk:ls:menu:add', 0, NULL, 39, NULL);
INSERT INTO `sys_menu` VALUES (13, NULL, NULL, '2026-08-29 12:00:50', '1', '0', NULL, '7', NULL, '菜单管理/删除', '', '', NULL, NULL, 6, 'lspk:ls:menu:delete', 0, NULL, 38, NULL);
INSERT INTO `sys_menu` VALUES (14, NULL, NULL, '2026-12-26 14:22:43', '1', '0', NULL, '7', NULL, '菜单管理/排序', '', '', NULL, NULL, 6, 'lspk:ls:menu:sort', 0, NULL, 37, NULL);
INSERT INTO `sys_menu` VALUES (15, NULL, NULL, '2026-11-25 11:40:16', '1', '0', NULL, '7', NULL, '菜单管理/是否显示', '', '', NULL, NULL, 6, 'lspk:ls:menu:update:isShow', 0, NULL, 36, NULL);
INSERT INTO `sys_menu` VALUES (16, NULL, NULL, '2026-12-26 14:04:34', '1', '0', NULL, '5', NULL, '角色管理', 'TeamOutlined', '/backend/ls/systemManage/role', '/backend/_ls/systemManage/role/index.vue', NULL, 2, 'lspk:ls:role:get', 1, 1, 61, NULL);
INSERT INTO `sys_menu` VALUES (17, NULL, NULL, '2026-12-26 13:54:17', '1', '0', NULL, '16', NULL, '角色管理/修改', '', '', NULL, NULL, 6, 'lspk:ls:role:update', 0, NULL, 60, NULL);
INSERT INTO `sys_menu` VALUES (18, NULL, NULL, '2026-12-26 13:54:24', '1', '0', NULL, '16', NULL, '角色管理/增加', '', '', NULL, NULL, 6, 'lspk:ls:role:add', 0, NULL, 59, NULL);
INSERT INTO `sys_menu` VALUES (19, NULL, NULL, '2026-12-26 13:54:29', '1', '0', NULL, '16', NULL, '角色管理/删除', '', '', NULL, NULL, 6, 'lspk:ls:role:delete', 0, NULL, 58, NULL);
INSERT INTO `sys_menu` VALUES (20, NULL, NULL, '2026-12-26 13:54:44', '1', '0', NULL, '16', NULL, '角色管理/配置权限', '', '', NULL, NULL, 6, 'lspk:ls:role:permission', 0, NULL, 57, NULL);
INSERT INTO `sys_menu` VALUES (21, NULL, NULL, '2026-12-26 13:55:15', '1', '0', NULL, '16', NULL, '角色管理/分配用户', '', '', NULL, NULL, 6, 'lspk:ls:role:addUser', 0, NULL, 56, NULL);
INSERT INTO `sys_menu` VALUES (22, NULL, NULL, '2026-12-26 13:55:22', '1', '0', NULL, '16', NULL, '角色管理/删除用户', '', '', NULL, NULL, 6, 'lspk:ls:role:deleteUser', 0, NULL, 55, NULL);
INSERT INTO `sys_menu` VALUES (23, NULL, NULL, '2026-12-28 15:47:27', '1', '0', NULL, '5', NULL, '用户管理', 'user-outlined', '/backend/ls/systemManage/user', '/backend/_ls/systemManage/user/index.vue', NULL, 2, 'lspk:ls:user:get', 1, 1, 76, NULL);
INSERT INTO `sys_menu` VALUES (24, NULL, NULL, '2026-11-25 11:40:06', '1', '0', NULL, '23', NULL, '用户管理/修改', '', '', NULL, NULL, 6, 'lspk:ls:user:update', 0, NULL, 75, NULL);
INSERT INTO `sys_menu` VALUES (25, NULL, NULL, '2026-08-29 11:53:25', '1', '0', NULL, '23', NULL, '用户管理/增加', '', '', NULL, NULL, 6, 'lspk:ls:user:add', 0, NULL, 74, NULL);
INSERT INTO `sys_menu` VALUES (26, NULL, NULL, '2026-08-29 11:53:48', '1', '0', NULL, '23', NULL, '用户管理/删除', '', '', NULL, NULL, 6, 'lspk:ls:user:delete', 0, NULL, 73, NULL);
INSERT INTO `sys_menu` VALUES (27, NULL, NULL, '2026-11-25 11:39:45', '1', '0', NULL, '23', NULL, '用户管理/是否禁用', '', '', NULL, NULL, 6, 'lspk:ls:user:update:isDisable', 0, NULL, 72, NULL);
INSERT INTO `sys_menu` VALUES (28, NULL, NULL, '2026-11-26 11:50:19', '1', '0', NULL, '23', NULL, '用户管理/重置密码', '', '', NULL, NULL, 6, 'lspk:ls:user:update:resetPwd', 0, NULL, 71, NULL);
INSERT INTO `sys_menu` VALUES (29, NULL, NULL, '2026-12-08 17:33:29', '1', '0', NULL, '5', NULL, '系统配置', 'ProfileOutlined', '/backend/ls/systemManage/config', '/backend/_ls/systemManage/config/index.vue', NULL, 2, 'lspk:ls:config:get', 1, 1, 50, NULL);
INSERT INTO `sys_menu` VALUES (30, NULL, NULL, '2026-11-29 13:52:26', '1', '0', NULL, '29', NULL, '系统配置详情', '', '/backend/ls/systemManage/config/:type/:id', '/backend/_ls/systemManage/config/edit.vue', NULL, 2, NULL, 0, 0, 49, NULL);
INSERT INTO `sys_menu` VALUES (31, NULL, NULL, '2026-11-28 17:07:28', '1', '0', NULL, '29', NULL, '系统配置管理/修改', '', '', NULL, NULL, 6, 'lspk:ls:config:update', 0, NULL, 48, NULL);
INSERT INTO `sys_menu` VALUES (32, NULL, NULL, '2026-11-28 17:07:25', '1', '0', NULL, '29', NULL, '系统配置管理/增加', '', '', NULL, NULL, 6, 'lspk:ls:config:add', 0, NULL, 47, NULL);
INSERT INTO `sys_menu` VALUES (33, NULL, NULL, '2026-11-28 17:07:21', '1', '0', NULL, '29', NULL, '系统配置管理/删除', '', '', NULL, NULL, 6, 'lspk:ls:config:delete', 0, NULL, 46, NULL);
INSERT INTO `sys_menu` VALUES (34, NULL, NULL, '2026-11-28 17:07:11', '1', '0', NULL, '29', NULL, '保存系统配置', NULL, NULL, NULL, NULL, 6, 'lspk:ls:config:save', 0, NULL, 45, NULL);
INSERT INTO `sys_menu` VALUES (35, NULL, NULL, '2026-12-28 14:38:34', '1', '0', NULL, '5', NULL, '系统日志', 'FileSearchOutlined', '/backend/_ls/systemManage/log', '/backend/_ls/systemManage/log/index.vue', NULL, 5, 'lspk:ls:log:get', 1, NULL, 18, NULL);
INSERT INTO `sys_menu` VALUES (36, NULL, NULL, '2026-12-28 14:26:00', '1', '0', NULL, '35', NULL, '日志/重命名', '', '', NULL, NULL, 6, 'lspk:ls:log:rename', 0, NULL, 17, NULL);
INSERT INTO `sys_menu` VALUES (37, NULL, NULL, '2026-12-28 14:26:05', '1', '0', NULL, '35', NULL, '日志/删除', '', '', NULL, NULL, 6, 'lspk:ls:log:delete', 0, NULL, 16, NULL);
INSERT INTO `sys_menu` VALUES (38, NULL, NULL, '2026-12-26 17:06:42', '1', '0', NULL, '4', NULL, '服务器监控', 'AlertOutlined', '/backend/ls/serverManage/server', '/backend/_ls/serverManage/server/index.vue', NULL, 2, 'lspk:ls:server:get', 1, 1, 11, NULL);
INSERT INTO `sys_menu` VALUES (39, NULL, NULL, '2026-12-26 17:07:28', '1', '0', NULL, '4', NULL, '缓存监控', 'VideoCameraOutlined', '/backend/_ls/serverManage/cache', '/backend/_ls/serverManage/cache/index.vue', NULL, 2, 'lspk:ls:cache:get', 1, 1, 10, NULL);
INSERT INTO `sys_menu` VALUES (40, NULL, NULL, '2026-12-26 17:08:06', '1', '0', NULL, '3', NULL, '代码生成', 'CodeOutlined', '/backend/ls/developer/codeGeneration', '/backend/_ls/developer/codeGeneration/index.vue', NULL, 2, 'lspk:ls:codeGeneration:get', 1, 1, 8, NULL);
INSERT INTO `sys_menu` VALUES (41, NULL, NULL, '2026-12-26 17:08:14', '1', '0', NULL, '40', NULL, '代码生成详情', '', '/backend/ls/developer/codeGeneration/:tableName', '/backend/_ls/developer/codeGeneration/edit.vue', NULL, 2, 'lspk:ls:codeGeneration:get', 0, 0, 7, NULL);
INSERT INTO `sys_menu` VALUES (42, NULL, NULL, '2026-12-26 17:08:20', '1', '0', NULL, '40', NULL, '代码生成/生成', '', '', '', NULL, 6, 'lspk:ls:codeGeneration:gen', 0, NULL, 6, NULL);
INSERT INTO `sys_menu` VALUES (43, NULL, NULL, '2026-12-26 14:42:18', '1', '0', NULL, '5', NULL, '定时任务', 'ApiOutlined', '/backend/ls/systemManage/timedTask', '/backend/_ls/systemManage/timedTask/index.vue', NULL, 2, 'lspk:ls:timedTask:get', 1, 1, 27, '');
INSERT INTO `sys_menu` VALUES (44, NULL, NULL, '2026-12-28 15:31:29', '1', '0', NULL, '43', NULL, '定时任务/修改', '', '', NULL, NULL, 6, 'lspk:ls:timedTask:update', 0, NULL, 26, '');
INSERT INTO `sys_menu` VALUES (45, NULL, NULL, '2026-12-26 14:39:08', '1', '0', NULL, '43', NULL, '定时任务/增加', '', '', NULL, NULL, 6, 'lspk:ls:timedTask:add', 0, NULL, 25, NULL);
INSERT INTO `sys_menu` VALUES (46, NULL, NULL, '2026-12-26 14:39:14', '1', '0', NULL, '43', NULL, '定时任务/删除', '', '', NULL, NULL, 6, 'lspk:ls:timedTask:delete', 0, NULL, 24, NULL);
INSERT INTO `sys_menu` VALUES (47, NULL, NULL, '2026-12-26 14:39:24', '1', '0', NULL, '43', NULL, '定时任务/执行', '', '', NULL, NULL, 6, 'lspk:ls:timedTask:exec', 0, NULL, 23, NULL);
INSERT INTO `sys_menu` VALUES (48, NULL, NULL, '2026-12-26 14:46:34', '1', '0', NULL, '43', NULL, '执行日志', '', '/backend/ls/systemManage/timedTaskLog/:id', '/backend/_ls/systemManage/timedTaskLog/index.vue', NULL, 2, 'lspk:ls:timedTask:log:get', 0, NULL, 22, '');
INSERT INTO `sys_menu` VALUES (49, '2025-10-04 14:17:28', '1', '2026-12-26 14:39:40', '1', '0', NULL, '48', NULL, '执行日志/删除', '', '', NULL, NULL, 6, 'lspk:ls:timedTask:log:delete', 0, NULL, 21, '');
INSERT INTO `sys_menu` VALUES (50, NULL, NULL, '2026-12-26 14:29:45', '1', '0', NULL, '5', NULL, '数据字典', 'BookOutlined', '/backend/ls/systemManage/dataDict', '/backend/_ls/systemManage/dataDict/index.vue', NULL, 2, 'lspk:ls:dataDict:get', 1, 1, 35, NULL);
INSERT INTO `sys_menu` VALUES (51, NULL, NULL, '2026-12-26 14:29:53', '1', '0', NULL, '50', NULL, '数据字典管理/修改', '', '', NULL, NULL, 6, 'lspk:ls:dataDict:update', 0, NULL, 34, NULL);
INSERT INTO `sys_menu` VALUES (52, NULL, NULL, '2026-12-26 14:29:59', '1', '0', NULL, '50', NULL, '数据字典管理/增加', '', '', NULL, NULL, 6, 'lspk:ls:dataDict:add', 0, NULL, 33, NULL);
INSERT INTO `sys_menu` VALUES (53, NULL, NULL, '2026-12-26 14:30:05', '1', '0', NULL, '50', NULL, '数据字典管理/删除', '', '', NULL, NULL, 6, 'lspk:ls:dataDict:delete', 0, NULL, 32, NULL);
INSERT INTO `sys_menu` VALUES (54, NULL, NULL, '2026-12-26 14:30:50', '1', '0', NULL, '50', NULL, '数据字典管理/数据字典项', '', '', NULL, NULL, 6, 'lspk:ls:dataDict:item:get', 0, NULL, 31, NULL);
INSERT INTO `sys_menu` VALUES (55, NULL, NULL, '2026-12-26 14:30:41', '1', '0', NULL, '54', NULL, '数据字典管理/数据字典项/修改', '', '', NULL, NULL, 6, 'lspk:ls:dataDict:item:update', 0, NULL, 30, NULL);
INSERT INTO `sys_menu` VALUES (56, NULL, NULL, '2026-12-26 14:30:46', '1', '0', NULL, '54', NULL, '数据字典管理/数据字典项/增加', '', '', NULL, NULL, 6, 'lspk:ls:dataDict:item:add', 0, NULL, 29, NULL);
INSERT INTO `sys_menu` VALUES (57, NULL, NULL, '2026-12-26 14:30:58', '1', '0', NULL, '54', NULL, '数据字典管理/数据字典项/删除', '', '', NULL, NULL, 6, 'lspk:ls:dataDict:item:delete', 0, NULL, 28, NULL);
INSERT INTO `sys_menu` VALUES (58, NULL, NULL, '2026-12-26 14:09:19', '1', '0', NULL, '5', NULL, '系统消息', 'BellOutlined', '/backend/ls/systemManage/message', '/backend/_ls/systemManage/message/index.vue', NULL, 2, 'lspk:ls:message:get', 1, 1, 54, NULL);
INSERT INTO `sys_menu` VALUES (59, NULL, NULL, '2026-12-26 14:09:32', '1', '0', NULL, '58', NULL, '系统消息/发布', NULL, NULL, NULL, NULL, 6, 'lspk:ls:message:add', 0, NULL, 53, NULL);
INSERT INTO `sys_menu` VALUES (60, '2026-01-18 13:10:53', '1', '2026-12-26 14:09:37', '1', '0', NULL, '58', NULL, '系统消息/修改', NULL, '', '', NULL, 6, 'lspk:ls:message:update', 0, NULL, 52, '');
INSERT INTO `sys_menu` VALUES (61, '2026-08-29 13:35:22', '1', '2026-12-26 14:09:43', '1', '0', NULL, '58', NULL, '系统消息/删除', NULL, '', '', NULL, 6, 'lspk:ls:message:delete', 0, NULL, 51, NULL);
INSERT INTO `sys_menu` VALUES (62, '2026-12-21 19:35:23', '1', '2026-12-26 13:41:24', '1', '0', NULL, '5', NULL, '部门管理', 'ApartmentOutlined', '/backend/ls/systemManage/dept', '/backend/_ls/systemManage/dept/index.vue', NULL, 2, 'lspk:ls:dept:get', 1, 1, 65, NULL);
INSERT INTO `sys_menu` VALUES (63, '2026-12-21 19:35:23', '1', '2026-12-26 13:41:30', '1', '0', NULL, '62', NULL, '部门管理/修改', NULL, '', '', NULL, 6, 'lspk:ls:dept:update', 0, NULL, 64, NULL);
INSERT INTO `sys_menu` VALUES (64, '2026-12-21 19:35:23', '1', '2026-12-26 13:41:35', '1', '0', NULL, '62', NULL, '部门管理/增加', NULL, '', '', NULL, 6, 'lspk:ls:dept:add', 0, NULL, 63, NULL);
INSERT INTO `sys_menu` VALUES (65, '2026-12-21 19:35:23', '1', '2026-12-26 13:41:40', '1', '0', NULL, '62', NULL, '部门管理/删除', NULL, '', '', NULL, 6, 'lspk:ls:dept:delete', 0, NULL, 62, NULL);
INSERT INTO `sys_menu` VALUES (66, '2026-12-21 19:35:23', '1', '2026-12-26 13:36:24', '1', '0', NULL, '5', NULL, '岗位管理', 'IdcardOutlined', '/backend/ls/systemManage/post', '/backend/_ls/systemManage/post/index.vue', NULL, 2, 'lspk:ls:post:get', 1, 1, 70, NULL);
INSERT INTO `sys_menu` VALUES (67, '2026-12-21 19:35:23', '1', '2026-12-26 13:36:57', '1', '0', NULL, '66', NULL, '岗位管理/修改', NULL, '', '', NULL, 6, 'lspk:ls:post:update', 0, NULL, 69, NULL);
INSERT INTO `sys_menu` VALUES (68, '2026-12-21 19:35:23', '1', '2026-12-26 13:37:03', '1', '0', NULL, '66', NULL, '岗位管理/增加', NULL, '', '', NULL, 6, 'lspk:ls:post:add', 0, NULL, 68, NULL);
INSERT INTO `sys_menu` VALUES (69, '2026-12-21 19:35:23', '1', '2026-12-26 13:37:13', '1', '0', NULL, '66', NULL, '岗位管理/删除', NULL, '', '', NULL, 6, 'lspk:ls:post:delete', 0, NULL, 67, NULL);
INSERT INTO `sys_menu` VALUES (70, '2026-12-21 19:35:23', '1', '2026-12-26 13:37:20', '1', '0', NULL, '66', NULL, '岗位管理/排序', NULL, '', '', NULL, 6, 'lspk:ls:post:sort', 0, NULL, 66, NULL);
INSERT INTO `sys_menu` VALUES (71, '2026-12-26 19:35:23', '1', '2026-12-26 16:56:20', '1', '0', NULL, '5', NULL, '更新日志', 'IdcardOutlined', '/backend/ls/systemManage/updateLog', '/backend/_ls/systemManage/updateLog/index.vue', NULL, 2, 'lspk:ls:updateLog:get', 1, 1, 15, NULL);
INSERT INTO `sys_menu` VALUES (72, '2026-12-26 19:35:23', '1', '2026-12-26 16:56:29', '1', '0', NULL, '71', NULL, '更新日志/修改', NULL, '', '', NULL, 6, 'lspk:ls:updateLog:update', 0, NULL, 14, NULL);
INSERT INTO `sys_menu` VALUES (73, '2026-12-26 19:35:23', '1', '2026-12-26 16:56:58', '1', '0', NULL, '71', NULL, '更新日志/增加', NULL, '', '', NULL, 6, 'lspk:ls:updateLog:add', 0, NULL, 13, NULL);
INSERT INTO `sys_menu` VALUES (74, '2026-12-26 19:35:23', '1', '2026-12-26 16:57:06', '1', '0', NULL, '71', NULL, '更新日志/删除', NULL, '', '', NULL, 6, 'lspk:ls:updateLog:delete', 0, NULL, 12, NULL);
INSERT INTO `sys_menu` VALUES (75, '2026-12-27 14:36:20', '1', '2026-12-27 14:51:11', '1', '0', NULL, '2', NULL, '修改个人信息', NULL, NULL, NULL, NULL, 6, 'lspk:ls:function:updatePersonalInfo', 1, NULL, 1, NULL);
INSERT INTO `sys_menu` VALUES (76, '2026-12-28 15:28:58', '1', '2026-12-28 15:31:10', '1', '0', NULL, '5', NULL, '登录日志', 'LoginOutlined', '/backend/ls/systemManage/loginLog', '/backend/_ls/systemManage/loginLog/index.vue', NULL, 2, 'lspk:ls:loginLog:get', 1, 1, 20, NULL);
INSERT INTO `sys_menu` VALUES (77, '2026-12-28 15:30:25', '1', '2026-12-28 15:46:52', '1', '0', NULL, '76', NULL, '登录日志/删除', NULL, NULL, NULL, NULL, 6, 'lspk:ls:loginLog:delete', 1, NULL, 19, NULL);

-- ----------------------------
-- Table structure for sys_message
-- ----------------------------
DROP TABLE IF EXISTS `sys_message`;
CREATE TABLE `sys_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` bigint NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` bigint NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型',
  `sender_id` int NULL DEFAULT NULL COMMENT '发送人ID',
  `send_time` datetime NULL DEFAULT NULL COMMENT '发送时间',
  `status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1' COMMENT '状态;1:正常;2:关闭;3:失败;4:草稿;5:待发送;6:发送中;',
  `visible_range` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '可见范围;1:全部用户;2:指定用户;',
  `read_count` int NOT NULL DEFAULT 0 COMMENT '浏览次数',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-消息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_message
-- ----------------------------
INSERT INTO `sys_message` VALUES (1, '2026-12-09 15:34:57', 1, '2026-12-19 10:22:11', 1, '0', NULL, 'helloword', '<h1>富文本布局示例</h1><p>这是一段普通正文。</p><h2>一、图片</h2><p style=\"text-align: center;\"><img src=\"/upload/_ls/logo64x64.png\" alt=\"\" data-href=\"\" style=\"width: 282.00px;height: 282.00px;\"></p><p>图：图片下方建议配简短说明</p><h2>二、标题层级</h2><h3>1. 三级标题示例</h3><h4>四级标题示例</h4><p>标题用于组织内容结构，建议不要跳级使用，保持层级清晰。</p><h2>三、文本样式</h2><p>支持 <strong>加粗文本</strong>、<em>斜体文本</em>、、<code>行内代码</code>、<a href=\"https://example.com\" target=\"_blank\">超链接示例</a> 等常见样式。</p><blockquote>这是一段引用内容。引用适合用来突出重要说明、他人观点或补充信息。</blockquote><h2>四、列表</h2><h3>无序列表</h3><ul><li>第一项内容</li><li>第二项内容<br> &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp;</li><li>第三项内容</li></ul><h3>有序列表</h3><ol><li>第一步：明确目标</li><li>第二步：整理素材</li><li>第三步：排版输出</li></ol><h2>五、表格</h2><table style=\"width: auto;\"><tbody><tr><th colSpan=\"1\" rowSpan=\"1\" width=\"auto\">元素</th><th colSpan=\"1\" rowSpan=\"1\" width=\"auto\">用途</th><th colSpan=\"1\" rowSpan=\"1\" width=\"auto\">建议</th></tr><tr><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">标题</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">组织内容</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">保持层级</td></tr><tr><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">列表</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">罗列要点</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">控制层级</td></tr><tr><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">表格</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">对比信息</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">不宜过宽</td></tr><tr><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">图片</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">辅助说明</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">配文字说明</td></tr></tbody></table><h2>六、代码块</h2><pre><code >def greet(name):\n    return f\"你好，{name}！\"\n\n\nprint(greet(\"富文本\"))</code></pre><h2>七、分割线</h2><hr/><h2>八、提示框</h2><p>提示：这是一条提示信息。</p><p>注意：这是一条注意事项。</p><p>警告：这是一条警告信息。</p><h2>九、结尾段落</h2><p>以上是一份完整的富文本内容示例，涵盖标题、正文、列表、表格、代码、引用、提示框、图片等常见元素。实际使用时可根据平台支持的语法进行删减或调整。</p>', 'SYSTEM', 1, '2026-12-09 15:34:57', '1', '1', 7);
INSERT INTO `sys_message` VALUES (2, '2026-12-09 15:41:23', 1, '2026-12-25 17:13:50', 1, '0', NULL, '系统消息测试1', '<p>系统消息测试</p><p style=\"text-align: center;\"><img src=\"/upload/_ls/logo64x64.png\" alt=\"\" data-href=\"\" style=\"\"></p><p>1</p><p>123<a href=\"\" target=\"\">111</a></p>', 'ANNOUNCEMENT', 1, '2026-12-09 15:41:23', '1', '1', 4);
INSERT INTO `sys_message` VALUES (3, '2026-12-19 09:16:53', 1, '2026-12-25 23:30:40', 1, '0', NULL, '系统消息测试2', '<p>系统消息测试2</p>', 'ANNOUNCEMENT', 1, '2026-12-19 09:16:53', '1', '1', 1);
INSERT INTO `sys_message` VALUES (4, '2026-12-19 09:17:20', 1, '2026-12-19 09:23:52', 1, '0', NULL, '系统消息测试3', '<p>审批通知</p>', 'APPROVAL', 1, '2026-12-19 09:17:20', '1', '1', 0);
INSERT INTO `sys_message` VALUES (5, '2026-12-19 09:17:41', 1, '2026-12-19 09:23:48', 1, '0', NULL, '系统消息测试4', '<p>任务提醒</p><p><img src=\"/upload/_ls/logo64x64.png\" alt=\"\" data-href=\"\" style=\"\"/></p>', 'TASK', 1, '2026-12-19 09:17:41', '1', '1', 3);
INSERT INTO `sys_message` VALUES (6, '2026-12-19 09:18:31', 1, '2026-12-19 09:23:03', 1, '0', NULL, '系统消息测试5', '<p>系统公告</p>', 'SYSTEM', 1, '2026-12-19 09:18:31', '1', '1', 0);
INSERT INTO `sys_message` VALUES (7, '2026-12-19 09:23:24', 1, '2026-12-25 23:30:31', 1, '0', NULL, '系统消息测试6', '<p>系统消息测试6</p>', 'ANNOUNCEMENT', 1, '2026-12-19 09:23:24', '2', '1', 0);
INSERT INTO `sys_message` VALUES (8, '2026-12-19 09:25:15', 1, '2026-12-25 23:30:36', 1, '0', NULL, '系统消息测试7', '<p>系统消息测试7</p>', 'ANNOUNCEMENT', 1, '2026-12-19 09:25:15', '1', '1', 6);
INSERT INTO `sys_message` VALUES (9, '2026-12-19 09:25:28', 1, '2026-12-25 23:30:27', 1, '0', NULL, '系统消息测试8', '<p>系统消息测试8</p>', 'SYSTEM', 1, '2026-12-19 09:25:28', '1', '1', 2);
INSERT INTO `sys_message` VALUES (10, '2026-12-19 09:25:39', 1, '2026-12-25 23:30:23', 1, '0', NULL, '系统消息测试9', '<p>系统消息测试9</p>', 'ANNOUNCEMENT', 1, '2026-12-19 09:25:39', '1', '1', 5);
INSERT INTO `sys_message` VALUES (11, '2026-12-19 09:25:53', 1, '2026-12-25 23:30:17', 1, '0', NULL, '系统消息测试10', '<p>系统消息测试10</p>', 'ANNOUNCEMENT', 1, '2026-12-19 09:25:53', '1', '1', 5);
INSERT INTO `sys_message` VALUES (12, '2026-12-19 09:26:42', 1, '2026-12-25 23:30:11', 1, '0', NULL, '系统消息测试11(指定用户)', '<table style=\"width: auto;\"><tbody><tr><th colSpan=\"1\" rowSpan=\"1\" width=\"auto\">姓名</th><th colSpan=\"1\" rowSpan=\"1\" width=\"auto\">性别</th><th colSpan=\"1\" rowSpan=\"1\" width=\"auto\">工号</th></tr><tr><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">张三</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">男</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">1</td></tr><tr><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">李四</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">男</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">2</td></tr><tr><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">王五</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">男</td><td colSpan=\"1\" rowSpan=\"1\" width=\"auto\">3</td></tr></tbody></table><p>系统消息测试11</p>', 'TASK', 1, '2026-12-19 09:26:42', '1', '2', 1);
INSERT INTO `sys_message` VALUES (13, '2026-12-23 12:31:41', 1, '2026-12-25 23:30:00', 1, '0', NULL, '系统消息测试12(指定用户)', '<p>系统消息测试12</p>', 'APPROVAL', 1, '2026-12-23 12:31:41', '1', '2', 0);

-- ----------------------------
-- Table structure for sys_message_range
-- ----------------------------
DROP TABLE IF EXISTS `sys_message_range`;
CREATE TABLE `sys_message_range`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `message_id` bigint NOT NULL COMMENT '消息ID',
  `receive_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '接收ID',
  `receive_type` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '接收类型;1:用户;2:角色;',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 36 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-消息-范围表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_message_range
-- ----------------------------

-- ----------------------------
-- Table structure for sys_message_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_message_user`;
CREATE TABLE `sys_message_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `message_id` bigint NOT NULL COMMENT '消息ID',
  `user_id` int NOT NULL COMMENT '用户ID',
  `read_count` int NOT NULL DEFAULT 0 COMMENT '浏览次数',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sys_message_user_message_id_user_id`(`message_id` ASC, `user_id` ASC) USING BTREE COMMENT '唯一索引: message_id, user_id'
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-消息-用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_message_user
-- ----------------------------

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_post`;
CREATE TABLE `sys_post`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `post_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '岗位名称',
  `is_disable` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否禁用',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-岗位表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_post
-- ----------------------------
INSERT INTO `sys_post` VALUES (1, '2026-12-21 20:13:50', '1', '2026-12-22 14:35:04', '1', '0', NULL, '董事长', '0', 17, NULL);
INSERT INTO `sys_post` VALUES (2, '2026-12-22 13:25:17', '1', '2026-12-22 14:34:57', '1', '0', NULL, '总经理', '0', 16, NULL);
INSERT INTO `sys_post` VALUES (3, '2026-12-22 13:25:29', '1', '2026-12-22 14:18:55', '1', '0', NULL, '副总经理', '0', 15, NULL);
INSERT INTO `sys_post` VALUES (4, '2026-12-22 13:25:39', '1', '2026-12-22 14:35:00', '1', '0', NULL, '部门总监', '0', 14, NULL);
INSERT INTO `sys_post` VALUES (5, '2026-12-22 13:25:46', '1', '2026-12-22 14:35:01', '1', '0', NULL, '部门经理', '0', 13, NULL);
INSERT INTO `sys_post` VALUES (6, '2026-12-22 13:25:53', '1', '2026-12-22 14:18:41', '1', '0', NULL, '部门主管', '0', 12, NULL);
INSERT INTO `sys_post` VALUES (7, '2026-12-22 14:38:01', '1', '2026-12-22 14:42:22', '1', '0', NULL, '财务', '0', 11, NULL);
INSERT INTO `sys_post` VALUES (8, '2026-12-22 14:38:55', '1', '2026-12-22 14:42:48', '1', '0', NULL, '人事', '0', 10, NULL);
INSERT INTO `sys_post` VALUES (9, '2026-12-22 14:40:06', '1', '2026-12-22 14:43:01', '1', '0', NULL, '行政', '0', 9, NULL);
INSERT INTO `sys_post` VALUES (10, '2026-12-22 14:40:13', '1', '2026-12-22 14:43:12', '1', '0', NULL, '产品经理', '0', 8, NULL);
INSERT INTO `sys_post` VALUES (11, '2026-12-22 14:40:21', '1', '2026-12-22 14:47:40', '1', '0', NULL, '项目经理', '0', 7, NULL);
INSERT INTO `sys_post` VALUES (12, '2026-12-22 14:40:28', '1', '2026-12-22 14:47:46', '1', '0', NULL, '架构师', '0', 6, NULL);
INSERT INTO `sys_post` VALUES (13, '2026-12-22 14:40:34', '1', '2026-12-22 14:42:50', '1', '0', NULL, '后端开发工程师', '0', 5, NULL);
INSERT INTO `sys_post` VALUES (14, '2026-12-22 14:40:46', '1', '2026-12-22 14:47:50', '1', '0', NULL, '前端开发工程师', '0', 4, NULL);
INSERT INTO `sys_post` VALUES (15, '2026-12-22 14:41:46', '1', '2026-12-22 14:47:53', '1', '0', NULL, '测试工程师', '0', 3, NULL);
INSERT INTO `sys_post` VALUES (16, '2026-12-22 14:41:51', '1', '2026-12-22 14:47:57', '1', '0', NULL, '运维工程师', '0', 2, NULL);
INSERT INTO `sys_post` VALUES (17, '2026-12-22 14:42:02', '1', '2026-12-22 14:46:03', '1', '0', NULL, '设计', '0', 1, NULL);

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` int NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` bigint NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` bigint NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `data_scope` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1' COMMENT '数据范围;1:全部;2:本部门及以下;3:本部门;4:本人;',
  `is_allow_login_backend` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否允许登录后台;0:否;1:是;',
  `is_disable` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否禁用;0:否;1:是;',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, NULL, NULL, '2026-11-26 11:48:16', 1, '0', NULL, '超级管理员', '1', '1', '0', NULL);
INSERT INTO `sys_role` VALUES (2, NULL, NULL, '2026-11-26 11:54:51', 1, '0', NULL, '高级开发工程师', '1', '1', '0', NULL);
INSERT INTO `sys_role` VALUES (3, NULL, NULL, '2026-11-26 16:44:38', 1, '0', NULL, '后台管理员', '1', '1', '0', NULL);
INSERT INTO `sys_role` VALUES (4, NULL, NULL, '2026-10-30 10:23:55', 1, '0', NULL, '项目经理', '1', '1', '0', NULL);
INSERT INTO `sys_role` VALUES (5, NULL, NULL, '2026-10-30 10:24:11', 1, '0', NULL, '测试工程师', '1', '1', '0', NULL);
INSERT INTO `sys_role` VALUES (6, NULL, NULL, '2026-10-30 10:24:37', 1, '0', NULL, '实施工程师', '1', '1', '0', NULL);
INSERT INTO `sys_role` VALUES (7, NULL, NULL, '2026-10-30 10:24:50', 1, '0', NULL, '运维工程师', '1', '1', '0', NULL);
INSERT INTO `sys_role` VALUES (8, NULL, NULL, '2026-12-22 09:25:09', 1, '0', NULL, '演示用户', '4', '1', '0', NULL);
INSERT INTO `sys_role` VALUES (9, NULL, NULL, '2026-10-30 10:27:59', 1, '0', NULL, '用户', '1', '1', '0', NULL);
INSERT INTO `sys_role` VALUES (10, NULL, NULL, '2026-12-08 14:53:01', 1, '0', NULL, '系统管理员', '1', '1', '0', NULL);

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `role_id` int NOT NULL COMMENT '角色ID',
  `menu_id` int NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE,
  INDEX `fk_sys_role_menu_sys_menu`(`menu_id` ASC) USING BTREE COMMENT '外键: sys_role_menu, sys_menu',
  CONSTRAINT `sys_role_menu_fk_1` FOREIGN KEY (`menu_id`) REFERENCES `sys_menu` (`menu_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `sys_role_menu_fk_2` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-角色-菜单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (3, 1);
INSERT INTO `sys_role_menu` VALUES (3, 3);
INSERT INTO `sys_role_menu` VALUES (3, 4);
INSERT INTO `sys_role_menu` VALUES (3, 5);
INSERT INTO `sys_role_menu` VALUES (3, 6);
INSERT INTO `sys_role_menu` VALUES (3, 7);
INSERT INTO `sys_role_menu` VALUES (3, 8);
INSERT INTO `sys_role_menu` VALUES (3, 9);
INSERT INTO `sys_role_menu` VALUES (3, 10);
INSERT INTO `sys_role_menu` VALUES (3, 16);
INSERT INTO `sys_role_menu` VALUES (3, 23);
INSERT INTO `sys_role_menu` VALUES (3, 29);
INSERT INTO `sys_role_menu` VALUES (3, 30);
INSERT INTO `sys_role_menu` VALUES (3, 35);
INSERT INTO `sys_role_menu` VALUES (3, 38);
INSERT INTO `sys_role_menu` VALUES (3, 39);
INSERT INTO `sys_role_menu` VALUES (3, 40);
INSERT INTO `sys_role_menu` VALUES (3, 41);
INSERT INTO `sys_role_menu` VALUES (3, 43);
INSERT INTO `sys_role_menu` VALUES (3, 48);
INSERT INTO `sys_role_menu` VALUES (3, 50);
INSERT INTO `sys_role_menu` VALUES (3, 58);
INSERT INTO `sys_role_menu` VALUES (3, 62);
INSERT INTO `sys_role_menu` VALUES (3, 66);
INSERT INTO `sys_role_menu` VALUES (3, 71);
INSERT INTO `sys_role_menu` VALUES (3, 76);

-- ----------------------------
-- Table structure for sys_timed_task
-- ----------------------------
DROP TABLE IF EXISTS `sys_timed_task`;
CREATE TABLE `sys_timed_task`  (
  `timed_task_id` int NOT NULL AUTO_INCREMENT COMMENT '定时任务ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` bigint NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` bigint NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '任务名称',
  `task_group` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '任务分组(数据字典)',
  `method_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '方法路径',
  `cron_expression` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Cron表达式',
  `status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '3' COMMENT '状态;1:启动;2:暂停;3:终止;',
  `misfire_policy` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '4' COMMENT '故障策略;1:默认;2:立即执行;3:执行一次;4:放弃执行;',
  `concurrent_execute` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '并发执行;0:否;1:是;',
  `is_log` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1' COMMENT '是否记录日志',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`timed_task_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-定时任务表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_timed_task
-- ----------------------------
INSERT INTO `sys_timed_task` VALUES (1, NULL, NULL, '2026-11-24 09:59:31', 1, '0', NULL, 'SysTimedTaskMethod.demo测试', 'system', 'leaf.system.biz.timedtask.method.SysTimedTaskMethod.demo(\n\'定时任务demo, 从第2秒开始，5秒执行一次\', \n1, false, 2000l, 3.14f, 316.50d, 2026-11-22 11:11:11\n, null)', '2/5 * * * * ? *', '2', '1', '0', '0', '定时任务demo1，从第2秒开始，5秒执行一次');
INSERT INTO `sys_timed_task` VALUES (2, '2025-10-12 20:41:49', 2, '2026-12-01 16:57:26', 1, '0', NULL, 'SysTimedTaskMethod.demo测试100年', 'system', 'leaf.system.biz.timedtask.method.SysTimedTaskMethod.demo(\n\'定时任务demo2, 对比现在已经过了100年了\', \n1, false, 2000l, 3.14f, 316.50d, 2026-11-22 11:11:11\n)', '0 8 23 12 11 ? 2126', '1', '2', '1', '1', '');
INSERT INTO `sys_timed_task` VALUES (3, '2025-10-12 20:41:49', 2, '2026-12-27 14:20:13', 1, '0', NULL, '清理指定天数之前的日志', 'system', 'leaf.system.biz.timedtask.method.SysTimedTaskMethod.clearLogBeforeDay(-1)', '0 0 0 ? * 7 *', '3', '4', '1', '1', '每个星期天0:00执行');

-- ----------------------------
-- Table structure for sys_timed_task_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_timed_task_log`;
CREATE TABLE `sys_timed_task_log`  (
  `timed_task_log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '定时任务日志ID',
  `timed_task_id` int NOT NULL COMMENT '定时任务ID',
  `method_path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '方法路径',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `time` bigint NOT NULL COMMENT '耗时（毫秒）',
  `status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '2' COMMENT '状态',
  `type` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类型;1:自动;2:手动;',
  `result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '结果',
  PRIMARY KEY (`timed_task_log_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-定时任务日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_timed_task_log
-- ----------------------------
INSERT INTO `sys_timed_task_log` VALUES (1, 2, 'leaf.test.SysTimedTaskTest.test01(\'测试定时任务2，从第8秒开始，10秒执行一次\', true, 2000L, 316.50D, 100)', '2025-10-15 22:06:01', '2025-10-15 22:06:01', 2, '1', '2', '{\"IsSuccess\":\"1\",\"data\":\"2025-10-15 22:06:01执行成功：leaf.test.SysTimedTaskTest.test01(测试定时任务2，从第8秒开始，10秒执行一次,true,2000,316.5,100)\"}');
INSERT INTO `sys_timed_task_log` VALUES (2, 1, 'leaf.test.SysTimedTaskTest.test01(\'测试定时任务1，从第3秒开始，五秒执行一次\', true, 2000L, 316.50D, 100)', '2025-10-16 16:37:54', '2025-10-16 16:37:55', 1002, '1', '1', '{\"IsSuccess\":\"1\",\"data\":\"2025-10-16 16:37:54执行成功：leaf.test.SysTimedTaskTest.test01(测试定时任务1，从第3秒开始，五秒执行一次,true,2000,316.5,100)\"}');
INSERT INTO `sys_timed_task_log` VALUES (3, 1, 'leaf.test.SysTimedTaskTest.test01(\'测试定时任务1，从第3秒开始，五秒执行一次\', true, 2000L, 316.50D, 100)', '2025-10-16 16:37:58', '2025-10-16 16:37:59', 1002, '1', '1', '{\"IsSuccess\":\"1\",\"data\":\"2025-10-16 16:37:58执行成功：leaf.test.SysTimedTaskTest.test01(测试定时任务1，从第3秒开始，五秒执行一次,true,2000,316.5,100)\"}');
INSERT INTO `sys_timed_task_log` VALUES (4, 1, 'leaf.system.biz.timedtask.method.SysTimedTaskMethod.demo(\n\'定时任务demo1，从第2秒开始，5秒执行一次\', \n1, false, 2000l, 3.14f, 316.50d, 2026-11-22 11:11:11\n)', '2026-11-22 22:52:03', '2026-11-22 22:52:03', 1, '1', '1', '{\"success\": true,\"data\":\"【系统-定时任务-方法】desc: 定时任务demo1，从第2秒开始，5秒执行一次\ntimedTaskId: 1\nisLog: false\nl: 2000\nf: 3.14\nd: 316.5\nt: 2026-11-22T11:11:11\n\",\"msg\":null,\"count\":null,\"code\":null,\"expand\":null,\"timestamp\":null}');
INSERT INTO `sys_timed_task_log` VALUES (5, 1, 'leaf.system.biz.timedtask.method.SysTimedTaskMethod.demo(\n\'定时任务demo1，从第2秒开始，5秒执行一次\', \n1, false, 2000l, 3.14f, 316.50d, 2026-11-22 11:11:11\n)', '2026-11-22 22:52:07', '2026-11-22 22:52:07', 4, '1', '1', '{\"success\": true,\"data\":\"【系统-定时任务-方法】desc: 定时任务demo1，从第2秒开始，5秒执行一次\ntimedTaskId: 1\nisLog: false\nl: 2000\nf: 3.14\nd: 316.5\nt: 2026-11-22T11:11:11\n\",\"msg\":null,\"count\":null,\"code\":null,\"expand\":null,\"timestamp\":null}');
INSERT INTO `sys_timed_task_log` VALUES (6, 1, 'leaf.system.biz.timedtask.method.SysTimedTaskMethod.demo(\n\'定时任务demo1，从第2秒开始，5秒执行一次\', \n1, false, 2000l, 3.14f, 316.50d, 2026-11-22 11:11:11\n)', '2026-11-22 22:52:12', '2026-11-22 22:52:12', 8, '1', '1', '{\"success\": true,\"data\":\"【系统-定时任务-方法】desc: 定时任务demo1，从第2秒开始，5秒执行一次\ntimedTaskId: 1\nisLog: false\nl: 2000\nf: 3.14\nd: 316.5\nt: 2026-11-22T11:11:11\n\",\"msg\":null,\"count\":null,\"code\":null,\"expand\":null,\"timestamp\":null}');
INSERT INTO `sys_timed_task_log` VALUES (10, 3, 'leaf.system.biz.timedtask.method.SysTimedTaskMethod.demo(280)', '2026-12-27 12:51:29', '2026-12-27 12:51:29', 22, '0', '2', '反射调用失败: demo');
INSERT INTO `sys_timed_task_log` VALUES (11, 3, 'leaf.system.biz.timedtask.method.SysTimedTaskMethod.clearLogBeforeDay(280)', '2026-12-27 12:52:01', '2026-12-27 12:52:01', 8, '1', '2', '清理完成：已删除早于 2026-03-22 的日志目录 2 个，日志文件 2 个');

-- ----------------------------
-- Table structure for sys_update_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_update_log`;
CREATE TABLE `sys_update_log`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `platform` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '平台(数据字典)',
  `version` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '版本号',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '内容',
  `type` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '2' COMMENT '类型;1:重大更新;2:功能更新;3:bug修改;4:优化;',
  `release_date` date NULL DEFAULT NULL COMMENT '发布日期',
  `is_released` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否发布',
  `is_force` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '是否强制更新',
  `min_version` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最低兼容版本',
  `url` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'url',
  `memo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-更新日志表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_update_log
-- ----------------------------
INSERT INTO `sys_update_log` VALUES (1, '2026-12-26 01:52:25', '1', '2026-12-27 13:01:01', '1', '0', NULL, 'all', '1.0.0', 'Leaf管理系统 1.0.0 版本正式发布，主要功能如下：\n1.首页\n2.用户管理\n3.岗位管理\n4.部门管理\n5.角色管理\n6.系统消息\n7.系统配置\n8.菜单管理\n9.数据字典\n10.更新日志\n11.系统日志\n12.定时任务\n13.服务器监控\n14.缓存监控\n15.代码生成\n16.开发文档\n17.个人中心\n18.系统设置', '1', '2026-12-26', '1', '0', NULL, NULL, '');
INSERT INTO `sys_update_log` VALUES (2, '2026-12-27 13:01:39', '1', '2026-12-27 13:36:11', '1', '0', NULL, 'all', '1.0.1', '1.前端样式调整\n2.后端添加 Vue History 路由回退，方式页面刷新404', '3', '2026-12-27', '1', '0', NULL, NULL, NULL);
INSERT INTO `sys_update_log` VALUES (3, '2026-12-28 19:05:07', '1', '2026-12-28 19:19:31', '1', '0', NULL, 'all', '1.0.2', '1.添加登录日志', '2', '2026-12-28', '1', '0', NULL, NULL, NULL);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `ls_create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `ls_create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `ls_update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `ls_update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `ls_deleted` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  `ls_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '版本号',
  `dept_id` int NULL DEFAULT NULL COMMENT '部门ID',
  `post_id` int NULL DEFAULT NULL COMMENT '岗位ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '名称',
  `account` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `personal_signature` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '个性签名',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `phone` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '电子邮箱',
  `real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `idcard` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '身份证号',
  `sex` tinyint NULL DEFAULT 3 COMMENT '性别;1:男;2:女3:未知;',
  `is_disable` tinyint NOT NULL DEFAULT 0 COMMENT '是否禁用',
  `login_ip` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '登录IP',
  `login_time` datetime NULL DEFAULT NULL COMMENT '登录时间',
  `token_version` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT 'token版本',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, NULL, NULL, NULL, NULL, '0', NULL, 1, 1, '超级棒棒糖', 'leafadmin', 'cbca95dde6a70e41869aacac0a4f29e6', '欢迎使用Leaf 管理系统', '/upload/_ls/logo64x64.png', '2023-10-18', '19366666666', '3186786629@qq.com', NULL, NULL, 1, 0, '127.0.0.1', '2026-12-27 13:18:50', '0');
INSERT INTO `sys_user` VALUES (2, NULL, NULL, '2026-12-23 13:40:13', '1', '0', NULL, 5, 12, 'dev', 'dev', '8d75b075455c8f599923cb7e2ea3a409', '密码 dev123', '/public/img/system/default_avatar.jpg', NULL, '', '', '', '', NULL, 0, '127.0.0.1', '2026-10-24 11:23:16', '0');
INSERT INTO `sys_user` VALUES (3, NULL, NULL, '2026-11-26 11:51:44', '1', '0', NULL, NULL, NULL, 'admin', 'admin', '90a182c4201ae1b5a4b8f6332c502af', '密码 admin', '/upload/_ls/_test/BiazfanxmamNRoxxVxka.png', '2023-10-01', '13666666666', '123@123.com', '张三', '123456789123456789', NULL, 0, '127.0.0.1', '2026-11-26 16:46:14', '0');
INSERT INTO `sys_user` VALUES (4, NULL, NULL, '2026-11-26 11:51:55', '1', '0', NULL, NULL, NULL, '项目经理通用', '项目经理通用', '74ec0488c69ce40fe47646048f3213d4', '密码 xmjlty', '/upload/_ls/_test/BiazfanxmamNRoxxVxka.png', NULL, '', '', '', '', NULL, 0, '0:0:0:0:0:0:0:1', '2025-06-19 11:43:33', '0');
INSERT INTO `sys_user` VALUES (5, NULL, NULL, '2026-11-26 11:52:07', '1', '0', NULL, NULL, NULL, '测试通用', '测试通用', '564306034d1649c9ea14565ec503c787', '密码 csty', '/upload/_ls/_test/BiazfanxmamNRoxxVxka.png', NULL, '', '', '', '', NULL, 0, '0:0:0:0:0:0:0:1', '2025-06-19 11:21:48', '0');
INSERT INTO `sys_user` VALUES (6, NULL, NULL, '2026-11-26 11:52:18', '1', '0', NULL, NULL, NULL, '实施通用', '实施通用', 'fd7c3f985be7a6a377f4b68314c2546f', '密码 ssty', '/upload/_ls/_test/BiazfanxmamNRoxxVxka.png', NULL, '', '', '', '', NULL, 0, '192.168.206.14', '2024-11-21 23:57:54', '0');
INSERT INTO `sys_user` VALUES (7, NULL, NULL, '2026-11-26 11:52:27', '1', '0', NULL, NULL, NULL, '运维通用', '运维通用', '5670c023e1c42574bd8ff7f4bf199995', '密码 ywty', '/upload/_ls/_test/BiazfanxmamNRoxxVxka.png', NULL, '', '', '', '', NULL, 0, '192.168.206.14', '2024-11-21 23:57:54', '0');
INSERT INTO `sys_user` VALUES (8, NULL, NULL, '2026-11-26 11:52:35', '1', '0', NULL, NULL, NULL, '演示用户', 'system', '40e05e945bd400766463ce709cc8e907', '密码 system', '/upload/_ls/20261030/png-10_05_38_369-05873044.png', '2999-12-31', '13666666666', '1234567891@qq.com', '张三', '123456789123456789', NULL, 0, '192.168.206.14', '2024-11-21 23:57:54', '0');
INSERT INTO `sys_user` VALUES (9, NULL, NULL, '2026-11-26 11:52:41', '1', '0', NULL, NULL, NULL, '用户', 'user', 'c083311370351da8cf80d0ccefececc3', '密码 user', '/upload/_ls/20261030/png-10_05_38_369-05873044.png', '1799-10-01', '13666666666', NULL, NULL, NULL, NULL, 0, NULL, NULL, '0');
INSERT INTO `sys_user` VALUES (10, NULL, NULL, '2026-11-26 11:58:35', '1', '0', NULL, NULL, NULL, 'LiuYF', 'lyf', 'ec4969ebc80498ecf804267de1f65586', '密码 lyf123', NULL, '1992-03-23', '19366666666', 'fengfengdev66@gmail.com', '', '', 1, 0, NULL, NULL, '0');
INSERT INTO `sys_user` VALUES (11, NULL, NULL, '2026-12-24 11:42:25', '1', '0', NULL, 2, 1, '张三', 'zhangsan', 'ec4969ebc80498ecf804267de1f65586', '密码 test', '/upload/_ls/20261128/jpg-20_22_09_505-07474045.jpg', '2025-06-03', '', '', '', '', 1, 0, '127.0.0.1', '2026-12-28 17:40:30', '5');
INSERT INTO `sys_user` VALUES (12, NULL, NULL, '2026-11-26 11:59:18', '1', '0', NULL, NULL, NULL, '李四', 'lisi', 'cee98be777f57ea72843467e022ddaf5', '密码 test', '/upload/_ls/20261030/png-10_05_38_369-05873044.png', NULL, '', '', '', '', 3, 1, NULL, NULL, '0');
INSERT INTO `sys_user` VALUES (13, '2026-09-10 09:44:42', '1', '2026-10-30 10:45:13', '1', '0', NULL, NULL, NULL, '王五', 'wangwu', 'ec4969ebc80498ecf804267de1f65586', '密码 test', '/upload/_ls/20261030/png-10_05_38_369-05873044.png', NULL, NULL, NULL, NULL, NULL, 2, 1, NULL, NULL, '0');
INSERT INTO `sys_user` VALUES (14, '2026-09-10 09:51:06', '1', '2026-11-26 11:59:34', '1', '0', NULL, NULL, NULL, 'test05', 'test05', 'ec4969ebc80498ecf804267de1f65586', '密码 test', '/upload/_ls/20261030/png-10_05_38_369-05873044.png', NULL, NULL, NULL, NULL, NULL, 1, 1, NULL, NULL, '1');
INSERT INTO `sys_user` VALUES (15, NULL, NULL, '2026-11-26 15:56:53', '1', '0', NULL, NULL, NULL, 'test06', 'test06', 'ec4969ebc80498ecf804267de1f65586', '密码 test', '/upload/_ls/20261030/png-10_05_38_369-05873044.png', NULL, NULL, NULL, NULL, NULL, 3, 0, NULL, NULL, '0');
INSERT INTO `sys_user` VALUES (16, '2026-10-30 10:05:40', '1', '2026-10-30 10:05:40', '1', '0', NULL, NULL, NULL, 'test07', 'test07', 'ec4969ebc80498ecf804267de1f65586', '密码 test', '/upload/_ls/20261030/png-10_05_38_369-05873044.png', NULL, NULL, NULL, NULL, NULL, 3, 0, NULL, NULL, '0');
INSERT INTO `sys_user` VALUES (17, '2026-10-30 10:05:50', '1', '2026-12-08 09:30:28', '1', '0', NULL, NULL, NULL, 'test08', 'test08', 'ec4969ebc80498ecf804267de1f65586', '密码 test', '/upload/_ls/20261030/png-10_05_38_369-05873044.png', '2026-12-08', NULL, NULL, NULL, NULL, 3, 0, NULL, NULL, '0');
INSERT INTO `sys_user` VALUES (18, '2026-10-30 10:05:56', '1', '2026-12-21 16:06:53', '1', '0', NULL, NULL, NULL, 'test09', 'test09', 'ec4969ebc80498ecf804267de1f65586', '密码 test', NULL, NULL, NULL, NULL, NULL, NULL, 3, 0, NULL, NULL, '1');

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `user_id` int NOT NULL COMMENT '用户ID',
  `role_id` int NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`, `role_id`) USING BTREE,
  INDEX `fk_sys_user_role_sys_role`(`role_id` ASC) USING BTREE COMMENT '外键: sys_user_role, sys_role',
  CONSTRAINT `sys_user_role_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `sys_user_role_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统-用户-角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1);
INSERT INTO `sys_user_role` VALUES (2, 2);
INSERT INTO `sys_user_role` VALUES (11, 3);
INSERT INTO `sys_user_role` VALUES (4, 4);
INSERT INTO `sys_user_role` VALUES (5, 5);
INSERT INTO `sys_user_role` VALUES (6, 6);
INSERT INTO `sys_user_role` VALUES (7, 7);
INSERT INTO `sys_user_role` VALUES (8, 8);
INSERT INTO `sys_user_role` VALUES (9, 9);

SET FOREIGN_KEY_CHECKS = 1;
