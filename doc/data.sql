CREATE DATABASE IF NOT EXISTS cabbage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cabbage;

CREATE TABLE IF NOT EXISTS `user` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username`   VARCHAR(50)  NOT NULL COMMENT '用户名',
    `email`      VARCHAR(100) NOT NULL COMMENT '邮箱',
    `age`        INT          DEFAULT NULL COMMENT '年龄',
    `role`       TINYINT      NOT NULL DEFAULT 2 COMMENT '角色：1-管理员 2-普通用户',
    `created_at` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
