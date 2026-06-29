CREATE DATABASE IF NOT EXISTS cabbage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cabbage;

-- ========== 部门测试数据（3级树形结构）==========
DELETE FROM `department`;

INSERT INTO `department` (id, name, code, level, parent_id, sort_order, leader, status)
VALUES (1,  '技术中心',   'TECH',        1, 0, 1, '张总',   1),
       (2,  '产品部',     'PRODUCT',     1, 0, 2, '李总',   1),
       (3,  '前端组',     'TECH-FE',     2, 1, 1, '王工',   1),
       (4,  '后端组',     'TECH-BE',     2, 1, 2, '赵工',   1),
       (5,  '测试组',     'TECH-QA',     2, 1, 3, '钱工',   1),
       (6,  '产品设计组', 'PRODUCT-DES', 2, 2, 1, '孙经理', 1),
       (7,  'React小组',  'TECH-FE-RE', 3, 3, 1, NULL,     1),
       (8,  'Vue小组',    'TECH-FE-VUE',3, 3, 2, NULL,     1),
       (9,  'Java小组',   'TECH-BE-JV', 3, 4, 1, NULL,     1),
       (10, 'Go小组',     'TECH-BE-GO', 3, 4, 2, NULL,     0);

-- ========== 用户测试数据 ==========
DELETE FROM `user`;

INSERT INTO `user` (id, username, age, email, role, dept_id)
VALUES (1, 'Jone',   18, 'test1@baomidou.com', 1, 1),
       (2, 'Jack',   20, 'test2@baomidou.com', 2, 3),
       (3, 'Tom',    28, 'test3@baomidou.com', 2, 4),
       (4, 'Sandy',  21, 'test4@baomidou.com', 1, 6),
       (5, 'Billie', 24, 'test5@baomidou.com', 2, 7);
