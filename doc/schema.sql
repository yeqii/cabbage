CREATE DATABASE IF NOT EXISTS cabbage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cabbage;

-- ========== 部门表 ==========
DROP TABLE IF EXISTS `department`;
CREATE TABLE `department` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name`       VARCHAR(50)  NOT NULL COMMENT '部门名称',
    `code`       VARCHAR(50)  NOT NULL COMMENT '部门编码',
    `level`      TINYINT      NOT NULL DEFAULT 1 COMMENT '层级：1-一级 2-二级 3-三级',
    `parent_id`  BIGINT       NOT NULL DEFAULT 0 COMMENT '父部门ID，0表示顶级',
    `sort_order` INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    `leader`     VARCHAR(50)  DEFAULT NULL COMMENT '负责人',
    `status`     TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    `created_at` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- ========== 用户表 ==========
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username`   VARCHAR(50)  NOT NULL COMMENT '用户名',
    `email`      VARCHAR(100) NOT NULL COMMENT '邮箱',
    `age`        INT          DEFAULT NULL COMMENT '年龄',
    `role`       TINYINT      NOT NULL DEFAULT 2 COMMENT '角色：1-管理员 2-普通用户',
    `dept_id`    BIGINT       DEFAULT NULL COMMENT '所属部门ID',
    `created_at` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
