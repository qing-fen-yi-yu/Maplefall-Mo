/*
 Navicat Premium Data Transfer

 Source Server         : 120.26.2.254
 Source Server Type    : MySQL
 Source Server Version : 80411
 Source Host           : 120.26.2.254:3306
 Source Schema         : fl_alert

 Target Server Type    : MySQL
 Target Server Version : 80411
 File Encoding         : 65001

 Date: 21/11/2026 09:57:38
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for alert_channel
-- ----------------------------
DROP TABLE IF EXISTS `alert_channel`;
CREATE TABLE `alert_channel`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `channel_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警渠道名称',
  `channel_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警渠道类型：飞书、钉钉、企业微信、邮件',
  `config_json` json NOT NULL COMMENT '渠道配置参数',
  `enabled` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否启用：0否，1是',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '告警渠道说明',
  `created_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '创建人用户ID',
  `updated_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '修改人用户ID',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '最后修改时间',
  `deleted` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '0未删除，1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_alert_channel_type_enabled`(`channel_type`, `enabled`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '告警渠道配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alert_channel
-- ----------------------------

-- ----------------------------
-- Table structure for alert_event
-- ----------------------------
DROP TABLE IF EXISTS `alert_event`;
CREATE TABLE `alert_event`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `event_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警事件业务ID，全局唯一',
  `fingerprint` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警指纹，用于去重',
  `rule_id` bigint(0) UNSIGNED NOT NULL COMMENT '告警规则ID',
  `service_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '产生告警的服务名称',
  `instance_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '产生告警的服务实例ID',
  `metric_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '触发告警的指标名称',
  `labels_json` json NULL COMMENT '指标标签及维度信息',
  `value` double NULL DEFAULT NULL COMMENT '告警发生时的实际指标值',
  `threshold` double NULL DEFAULT NULL COMMENT '告警规则阈值',
  `severity` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警级别：info/warn/err',
  `source` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PROMETHEUS' COMMENT '告警来源',
  `status` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '告警状态：0告警中，1已恢复，2已确认，3已关闭',
  `fired_at` datetime(3) NOT NULL COMMENT '告警首次触发时间',
  `resolved_at` datetime(3) NULL DEFAULT NULL COMMENT '告警恢复时间',
  `duration_ms` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '告警持续时长，单位毫秒',
  `last_seen_at` datetime(3) NULL DEFAULT NULL COMMENT '最近一次检测到该告警的时间',
  `count` int(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '告警累计出现次数',
  `trace_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '关联的链路ID',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '告警事件描述',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '记录创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '记录最后更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_alert_event_id`(`event_id`) USING BTREE,
  UNIQUE INDEX `uk_alert_event_fingerprint`(`fingerprint`) USING BTREE,
  INDEX `idx_alert_event_rule`(`rule_id`) USING BTREE,
  INDEX `idx_alert_event_service_instance`(`service_name`, `instance_id`) USING BTREE,
  INDEX `idx_alert_event_status_fired`(`status`, `fired_at`) USING BTREE,
  INDEX `idx_alert_event_fired_at`(`fired_at`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '告警事件记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alert_event
-- ----------------------------

-- ----------------------------
-- Table structure for alert_group
-- ----------------------------
DROP TABLE IF EXISTS `alert_group`;
CREATE TABLE `alert_group`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `group_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警分组名称',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '告警分组说明',
  `status` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '告警分组状态：0禁用，1正常',
  `created_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '创建人用户ID',
  `updated_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '最后修改人用户ID',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '最后修改时间',
  `deleted` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '0未删除，1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_alert_group_status`(`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '告警分组' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alert_group
-- ----------------------------
INSERT INTO `alert_group` VALUES (200000000000000001, '默认告警组', '系统默认告警规则组', 1, NULL, NULL, '2026-09-25 11:15:59.255', '2026-09-25 11:15:59.255', 0);

-- ----------------------------
-- Table structure for alert_notification
-- ----------------------------
DROP TABLE IF EXISTS `alert_notification`;
CREATE TABLE `alert_notification`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `event_id` bigint(0) UNSIGNED NOT NULL COMMENT '告警事件ID',
  `channel_id` bigint(0) UNSIGNED NOT NULL COMMENT '告警渠道ID',
  `channel_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '本次通知使用的渠道类型',
  `receiver` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '通知接收目标',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '通知标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '通知正文内容',
  `status` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '通知状态：0待发送，1发送中，2发送成功，3发送失败，4重试耗尽',
  `retry_count` int(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '当前已重试次数',
  `max_retry_count` int(0) UNSIGNED NOT NULL DEFAULT 3 COMMENT '最大允许重试次数',
  `next_retry_at` datetime(3) NULL DEFAULT NULL COMMENT '重试计划时间',
  `sent_at` datetime(3) NULL DEFAULT NULL COMMENT '通知成功发送时间',
  `error_message` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '最近一次发送失败的错误信息',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '记录创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '记录最后更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_alert_notification_event`(`event_id`) USING BTREE,
  INDEX `idx_alert_notification_status_retry`(`status`, `next_retry_at`) USING BTREE,
  INDEX `idx_alert_notification_channel`(`channel_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '告警通知发送记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alert_notification
-- ----------------------------

-- ----------------------------
-- Table structure for alert_rule
-- ----------------------------
DROP TABLE IF EXISTS `alert_rule`;
CREATE TABLE `alert_rule`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `rule_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警规则名称',
  `metric_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '监控指标类型',
  `expression` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警条件表达式',
  `duration_seconds` int(0) NOT NULL DEFAULT 0 COMMENT '条件持续满足多少秒后触发告警',
  `severity` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'warn' COMMENT '告警级别：info/warn/err',
  `group_id` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '所属告警分组ID',
  `enabled` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否启用该告警规则：0否，1是',
  `mute_enabled` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否启用静默时间：0否，1是',
  `mute_start` time(0) NULL DEFAULT NULL COMMENT '每日静默开始时间',
  `mute_end` time(0) NULL DEFAULT NULL COMMENT '每日静默结束时间',
  `repeat_interval_seconds` int(0) NOT NULL DEFAULT 1800 COMMENT '同一告警重复通知的时间间隔，单位秒',
  `max_repeat_count` int(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '最大重复通知次数，0表示不限制',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '告警规则说明',
  `created_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '创建人用户ID',
  `updated_by` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '最后修改人用户ID',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '最后修改时间',
  `deleted` tinyint(0) UNSIGNED NOT NULL DEFAULT 0 COMMENT '0未删除，1已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_alert_rule_group_enabled`(`group_id`, `enabled`) USING BTREE,
  INDEX `idx_alert_rule_metric_enabled`(`metric_type`, `enabled`) USING BTREE,
  INDEX `idx_alert_rule_severity`(`severity`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '告警规则表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alert_rule
-- ----------------------------

-- ----------------------------
-- Table structure for alert_rule_channel
-- ----------------------------
DROP TABLE IF EXISTS `alert_rule_channel`;
CREATE TABLE `alert_rule_channel`  (
  `id` bigint(0) UNSIGNED NOT NULL COMMENT '主键ID',
  `rule_id` bigint(0) UNSIGNED NOT NULL COMMENT '告警规则ID',
  `channel_id` bigint(0) UNSIGNED NOT NULL COMMENT '告警渠道ID',
  `enabled` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否启用：0否，1是',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '通知优先级',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_alert_rule_channel`(`rule_id`, `channel_id`) USING BTREE,
  INDEX `idx_alert_rule_channel_channel`(`channel_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '规则-渠道配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alert_rule_channel
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
