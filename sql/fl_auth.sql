/*
 Navicat Premium Data Transfer

 Source Server         : 120.26.2.254
 Source Server Type    : MySQL
 Source Server Version : 80411
 Source Host           : 120.26.2.254:3306
 Source Schema         : fl_auth

 Target Server Type    : MySQL
 Target Server Version : 80411
 File Encoding         : 65001

 Date: 21/11/2026 10:05:38
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT 'ID',
  `parent_id` bigint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '父级菜单或权限ID，0表示根节点',
  `type` tinyint(0) NOT NULL COMMENT '目录、菜单、按钮',
  `menu_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单或权限名称',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '前端路由路径或资源路径',
  `component` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '前端页面组件路径',
  `permission` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '后端接口权限标识或权限表达式',
  `icon` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '菜单图标标识',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '同级菜单或资源的排序号',
  `visible` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '前端是否显示：0否，1是',
  `status` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '资源状态：0禁用，1正常',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '最后修改时间',
  `deleted` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '0未删除，1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sys_menu_parent_sort`(`parent_id`, `sort`) USING BTREE,
  INDEX `idx_sys_menu_type_status`(`type`, `status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '菜单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (2108231305419702274, 0, 3, '当前登录用户', '/maple/user/me', NULL, '*:/maple/user/me', NULL, 1, 0, 1, '2026-10-09 00:21:26.921', '2026-11-21 10:04:00.102', 0);
INSERT INTO `sys_menu` VALUES (2108231305419702277, 0, 3, '修改本人资料', '/maple/user/update/myInfo', NULL, '*:/maple/user/update/myInfo', NULL, 2, 0, 1, '2026-10-09 00:21:26.923', '2026-11-21 10:04:00.270', 0);
INSERT INTO `sys_menu` VALUES (2108231305419702280, 0, 3, '修改本人密码', '/maple/user/password', NULL, '*:/maple/user/password', NULL, 3, 0, 1, '2026-10-09 00:21:26.925', '2026-11-21 10:04:00.163', 0);
INSERT INTO `sys_menu` VALUES (2108231305478422530, 0, 3, '根据角色获取菜单', '/maple/menu/get/byRole', NULL, '*:/maple/menu/get/byRole', NULL, 4, 0, 1, '2026-10-09 00:21:26.927', '2026-11-21 10:04:00.047', 0);
INSERT INTO `sys_menu` VALUES (2108231305478422533, 0, 3, '用户管理', '/maple/user/**', NULL, '*:/maple/user/**', NULL, 5, 0, 1, '2026-10-09 00:21:26.929', '2026-11-21 10:04:00.391', 0);
INSERT INTO `sys_menu` VALUES (2108231305478422535, 0, 3, '角色管理', '/maple/role/**', NULL, '*:/maple/role/**', NULL, 6, 0, 1, '2026-10-09 00:21:26.930', '2026-11-21 10:04:00.333', 0);
INSERT INTO `sys_menu` VALUES (2108231305478422537, 0, 3, '用户角色关联表', '/maple/userRole/**', NULL, '*:/maple/userRole/**', NULL, 7, 0, 1, '2026-10-09 00:21:26.931', '2026-11-21 10:04:00.212', 0);

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT 'ID',
  `role_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色编码，系统内唯一',
  `role_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '角色介绍',
  `status` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '角色状态：0禁用，1正常',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '最后修改时间',
  `deleted` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '0未删除，1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sys_role_code`(`role_code`) USING BTREE,
  INDEX `idx_sys_role_status_sort`(`status`, `sort`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (0, 'guilu01', '普通用户', '私は普通のユーザーです', 1, 0, '2026-10-07 21:20:44.273', '2026-10-07 21:20:44.273', 0);
INSERT INTO `sys_role` VALUES (2108231305419702273, 'admin', '超级管理员', NULL, 1, 10, '2026-10-09 00:21:26.918', '2026-10-12 13:53:05.881', 0);

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `id` bigint(0) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint(0) UNSIGNED NOT NULL COMMENT '角色ID',
  `menu_id` bigint(0) UNSIGNED NOT NULL COMMENT '菜单或权限ID',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `deleted` tinyint(0) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sys_role_menu`(`role_id`, `menu_id`) USING BTREE,
  INDEX `idx_sys_role_menu_menu`(`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2108231305478422539 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色-权限关系表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (2108231305419702275, 2108231305419702273, 2108231305419702274, '2026-10-09 00:21:26.922', 0);
INSERT INTO `sys_role_menu` VALUES (2108231305419702276, 0, 2108231305419702274, '2026-10-09 00:21:26.923', 0);
INSERT INTO `sys_role_menu` VALUES (2108231305419702278, 2108231305419702273, 2108231305419702277, '2026-10-09 00:21:26.924', 0);
INSERT INTO `sys_role_menu` VALUES (2108231305419702279, 0, 2108231305419702277, '2026-10-09 00:21:26.924', 0);
INSERT INTO `sys_role_menu` VALUES (2108231305419702281, 2108231305419702273, 2108231305419702280, '2026-10-09 00:21:26.926', 0);
INSERT INTO `sys_role_menu` VALUES (2108231305419702282, 0, 2108231305419702280, '2026-10-09 00:21:26.926', 0);
INSERT INTO `sys_role_menu` VALUES (2108231305478422531, 2108231305419702273, 2108231305478422530, '2026-10-09 00:21:26.928', 0);
INSERT INTO `sys_role_menu` VALUES (2108231305478422532, 0, 2108231305478422530, '2026-10-09 00:21:26.928', 0);
INSERT INTO `sys_role_menu` VALUES (2108231305478422534, 2108231305419702273, 2108231305478422533, '2026-10-09 00:21:26.929', 0);
INSERT INTO `sys_role_menu` VALUES (2108231305478422536, 2108231305419702273, 2108231305478422535, '2026-10-09 00:21:26.931', 0);
INSERT INTO `sys_role_menu` VALUES (2108231305478422538, 2108231305419702273, 2108231305478422537, '2026-10-09 00:21:26.932', 0);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT 'ID',
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '登录用户名，系统内唯一',
  `nickname` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户显示名称',
  `password_hash` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '密码摘要，禁止保存明文密码',
  `email` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户邮箱',
  `phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户手机号',
  `avatar_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户头像地址',
  `status` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '用户状态：0禁用，1正常',
  `super_admin` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否超级管理员：0否，1是',
  `last_login_at` datetime(3) NULL DEFAULT NULL COMMENT '最近一次登录时间',
  `last_login_ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '最近一次登录IP地址',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '最后修改时间',
  `deleted` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '0未删除，1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sys_user_username`(`username`) USING BTREE,
  UNIQUE INDEX `uk_sys_user_email`(`email`) USING BTREE,
  INDEX `idx_sys_user_status`(`status`) USING BTREE,
  INDEX `idx_sys_user_created_at`(`created_at`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (0, 'admin', '管理员', '$2a$10$s./3iT/2jGtF7UhmMDONsuYH7ZGuc7h2tK9XlGHwrV85PaVypXzfq', NULL, NULL, NULL, 1, 1, '2026-10-09 11:59:25.757', '127.0.0.1', '2026-10-09 00:21:26.797', '2026-10-12 13:17:00.115', 0);

-- ----------------------------
-- Table structure for sys_user_oauth
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_oauth`;
CREATE TABLE `sys_user_oauth`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `user_id` bigint(0) UNSIGNED NOT NULL COMMENT '系统用户ID',
  `provider` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '登录平台类型',
  `provider_user_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '第三方平台用户ID',
  `union_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '第三方平台统一用户标识',
  `open_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '第三方平台OpenID',
  `nickname` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '第三方平台用户昵称',
  `avatar_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '第三方平台用户头像地址',
  `access_token_cipher` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '加密保存的AccessToken',
  `refresh_token_cipher` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '加密保存的RefreshToken',
  `token_expires_at` datetime(3) NULL DEFAULT NULL COMMENT 'Token过期时间',
  `scope` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '第三方授权范围',
  `extra_json` json NULL COMMENT '第三方平台扩展信息',
  `last_login_at` datetime(3) NULL DEFAULT NULL COMMENT '最近一次通过该第三方账号登录时间',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '最后修改时间',
  `deleted` tinyint(0) NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sys_user_oauth_provider_user`(`provider`, `provider_user_id`) USING BTREE,
  INDEX `idx_sys_user_oauth_user`(`user_id`) USING BTREE,
  INDEX `idx_sys_user_oauth_union`(`provider`, `union_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '第三方登录绑定' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_oauth
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint(20) UNSIGNED ZEROFILL NOT NULL DEFAULT 00000000000000000000 COMMENT '主键ID',
  `user_id` bigint(0) UNSIGNED NOT NULL COMMENT '用户ID',
  `role_id` bigint(0) UNSIGNED NOT NULL COMMENT '角色ID',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `deleted` tinyint(0) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sys_user_role`(`user_id`, `role_id`) USING BTREE,
  INDEX `idx_sys_user_role_role`(`role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户-角色关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (02108231305377759235, 2108231305377759234, 0, '2026-10-09 00:21:26.912', 1);
INSERT INTO `sys_user_role` VALUES (02108231305478422539, 2108231305377759234, 2108231305419702273, '2026-10-09 00:21:26.933', 0);

SET FOREIGN_KEY_CHECKS = 1;
