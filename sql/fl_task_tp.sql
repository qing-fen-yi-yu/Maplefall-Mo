/*
 Navicat Premium Data Transfer

 Source Server         : 120.26.2.254
 Source Server Type    : MySQL
 Source Server Version : 80411
 Source Host           : 120.26.2.254:3306
 Source Schema         : fl_task_tp

 Target Server Type    : MySQL
 Target Server Version : 80411
 File Encoding         : 65001

 Date: 21/11/2026 09:58:07
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for task_definition
-- ----------------------------
DROP TABLE IF EXISTS `task_definition`;
CREATE TABLE `task_definition`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `task_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务名称',
  `task_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务类型',
  `handler` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务处理器标识',
  `cron_expression` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Cron表达式',
  `status` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '任务状态：0禁用，1启用',
  `priority` int(0) NOT NULL DEFAULT 0 COMMENT '优先级，数值越大优先级越高',
  `timeout_seconds` int(0) UNSIGNED NOT NULL DEFAULT 300 COMMENT '超时时间，单位秒',
  `retry_count` int(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '最大重试次数',
  `retry_interval_seconds` int(0) UNSIGNED NOT NULL DEFAULT 30 COMMENT '重试间隔，单位秒',
  `concurrent_policy` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ALLOW' COMMENT '并发策略',
  `misfire_policy` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'FIRE_NOW' COMMENT '错过触发策略',
  `params_json` json NULL COMMENT '任务参数',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '任务描述',
  `created_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '创建人ID',
  `updated_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '更新人ID',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  `deleted` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '0未删除，1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_task_definition_status_priority`(`status`, `priority`) USING BTREE,
  INDEX `idx_task_definition_type`(`task_type`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '任务定义' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of task_definition
-- ----------------------------

-- ----------------------------
-- Table structure for task_execution
-- ----------------------------
DROP TABLE IF EXISTS `task_execution`;
CREATE TABLE `task_execution`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `execution_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '执行ID，全局唯一',
  `task_id` bigint(0) UNSIGNED NOT NULL COMMENT '任务ID',
  `group_id` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '任务组ID',
  `service_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '服务名',
  `instance_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '实例ID',
  `trigger_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '触发类型：CRON/MANUAL/API/RETRY/SYSTEM',
  `scheduled_at` datetime(3) NULL DEFAULT NULL COMMENT '计划触发时间',
  `start_time` datetime(3) NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime(3) NULL DEFAULT NULL COMMENT '结束时间',
  `duration_ms` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '执行耗时，单位毫秒',
  `status` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '执行状态：0待执行，1执行中，2成功，3失败，4已取消，5超时',
  `retry_count` int(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '当前重试次数',
  `worker` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '执行工作节点',
  `request_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求ID',
  `trace_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '链路追踪ID',
  `error_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '错误码',
  `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '错误信息',
  `result_summary` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '结果摘要',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_task_execution_id`(`execution_id`) USING BTREE,
  INDEX `idx_task_execution_task_start`(`task_id`, `start_time`) USING BTREE,
  INDEX `idx_task_execution_group_start`(`group_id`, `start_time`) USING BTREE,
  INDEX `idx_task_execution_status_start`(`status`, `start_time`) USING BTREE,
  INDEX `idx_task_execution_service_instance`(`service_name`, `instance_id`) USING BTREE,
  INDEX `idx_task_execution_request_id`(`request_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '任务执行信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of task_execution
-- ----------------------------

-- ----------------------------
-- Table structure for task_group
-- ----------------------------
DROP TABLE IF EXISTS `task_group`;
CREATE TABLE `task_group`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `group_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务组名称',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '任务组描述',
  `status` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '任务组状态：0禁用，1启用',
  `execution_mode` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'SEQUENTIAL' COMMENT '执行模式：SEQUENTIAL串行，PARALLEL并行',
  `created_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '创建人ID',
  `updated_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '更新人ID',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  `deleted` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '0未删除，1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_task_group_status`(`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '任务组' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of task_group
-- ----------------------------
INSERT INTO `task_group` VALUES (300000000000000001, '默认任务组', '系统默认任务组', 1, 'SEQUENTIAL', NULL, NULL, '2026-09-25 11:15:59.262', '2026-09-25 11:15:59.262', 0);

-- ----------------------------
-- Table structure for task_group_relation
-- ----------------------------
DROP TABLE IF EXISTS `task_group_relation`;
CREATE TABLE `task_group_relation`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `group_id` bigint(0) UNSIGNED NOT NULL COMMENT '任务组ID',
  `task_id` bigint(0) UNSIGNED NOT NULL COMMENT '任务ID',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '组内执行顺序',
  `dependency_task_id` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '前置依赖任务ID，为空表示无依赖',
  `continue_on_failure` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '失败后是否继续：0否，1是',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_task_group_relation`(`group_id`, `task_id`) USING BTREE,
  INDEX `idx_task_group_relation_task`(`task_id`) USING BTREE,
  INDEX `idx_task_group_relation_dependency`(`dependency_task_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '任务组-任务关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of task_group_relation
-- ----------------------------

-- ----------------------------
-- Table structure for thread_pool_config
-- ----------------------------
DROP TABLE IF EXISTS `thread_pool_config`;
CREATE TABLE `thread_pool_config`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `pool_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '线程池名称',
  `service_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '所属微服务名称',
  `instance_config` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `executor_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '线程池实现类型',
  `core_pool_size` int(0) NOT NULL COMMENT '核心线程数',
  `max_pool_size` int(0) NOT NULL COMMENT '最大线程数',
  `queue_capacity` int(0) NOT NULL COMMENT '任务队列容量',
  `keep_alive_seconds` int(0) NOT NULL DEFAULT 60 COMMENT '非核心线程空闲存活时间，单位秒',
  `allow_core_thread_timeout` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否允许核心线程超时：0否，1是',
  `rejected_policy` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '任务拒绝策略',
  `enabled` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否启用该线程池配置：0否，1是',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '线程池配置说明',
  `created_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '创建人用户ID',
  `updated_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '更新人用户ID',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '最后更新时间',
  `deleted` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '0未删除，1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_thread_pool_config`(`service_name`, `pool_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '动态线程池配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of thread_pool_config
-- ----------------------------

-- ----------------------------
-- Table structure for thread_pool_config_snapshot
-- ----------------------------
DROP TABLE IF EXISTS `thread_pool_config_snapshot`;
CREATE TABLE `thread_pool_config_snapshot`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `config_id` bigint(0) UNSIGNED NOT NULL COMMENT '线程池配置ID',
  `version` int(0) UNSIGNED NOT NULL COMMENT '线程池配置版本号',
  `core_pool_size` int(0) NOT NULL COMMENT '核心线程数',
  `max_pool_size` int(0) NOT NULL COMMENT '最大线程数',
  `queue_capacity` int(0) NOT NULL COMMENT '任务队列容量',
  `keep_alive_seconds` int(0) NOT NULL COMMENT '非核心线程空闲存活时间，单位秒',
  `allow_core_thread_timeout` tinyint(0) UNSIGNED NOT NULL COMMENT '是否允许核心线程超时：0否，1是',
  `rejected_policy` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '任务拒绝策略',
  `change_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置变更类型',
  `changed_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '执行更改的用户ID',
  `changed_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '配置变更时间',
  `config_json` json NULL COMMENT '线程池配置快照JSON',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_thread_pool_snapshot_config_version`(`config_id`, `version`) USING BTREE,
  INDEX `idx_thread_pool_snapshot_changed_at`(`changed_at`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '线程池配置快照表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of thread_pool_config_snapshot
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
