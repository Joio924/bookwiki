-- ============================================================
-- BookWiki：角色（管理员/普通用户）+ 收藏 + 分类体系重构
-- 执行一次即可：mysql --host=127.0.0.1 -uroot --default-character-set=utf8mb4 obwiki < role-and-category.sql
-- ============================================================
SET NAMES utf8mb4;

-- ---------- 1. 用户角色 ----------
ALTER TABLE `user` ADD COLUMN `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色：admin=管理员，user=普通用户';
-- 只有 admin 是管理员，其余都是普通用户
UPDATE `user` SET `role` = 'admin' WHERE `login_name` = 'admin';
UPDATE `user` SET `role` = 'user'  WHERE `login_name` <> 'admin';

-- ---------- 2. 收藏表 ----------
CREATE TABLE IF NOT EXISTS `favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint NOT NULL COMMENT '用户id',
  `ebook_id` bigint NOT NULL COMMENT '电子书id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_ebook` (`user_id`, `ebook_id`),
  KEY `idx_ebook` (`ebook_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电子书收藏';

-- ---------- 3. 分类体系重构 ----------
-- 旧分类是按"移动快慢/吃不吃肉"分的，和海洋生物知识库的语义不匹配，改成按类群划分。
DELETE FROM `category`;

INSERT INTO `category` (`id`, `parent`, `name`, `sort`) VALUES
  (100, 0,   '鱼类',           10),
  (101, 100, '软骨鱼类',       1),
  (102, 100, '硬骨鱼类',       2),
  (110, 0,   '海洋哺乳动物',   20),
  (111, 110, '鲸豚类',         1),
  (112, 110, '鳍足类',         2),
  (120, 0,   '海洋爬行动物',   30),
  (121, 120, '海龟类',         1),
  (130, 0,   '海洋鸟类',       40),
  (131, 130, '企鹅类',         1),
  (140, 0,   '海洋无脊椎动物', 50),
  (141, 140, '软体动物',       1),
  (142, 140, '甲壳动物',       2),
  (143, 140, '棘皮动物',       3),
  (144, 140, '腔肠动物',       4);

-- 13 本书按类群重新归属
UPDATE `ebook` SET `category1_id` = 100, `category2_id` = 101 WHERE `name` = '鲨鱼';
UPDATE `ebook` SET `category1_id` = 100, `category2_id` = 102 WHERE `name` IN ('沙丁鱼', '带鱼', '金枪鱼');
UPDATE `ebook` SET `category1_id` = 110, `category2_id` = 111 WHERE `name` = '虎鲸';
UPDATE `ebook` SET `category1_id` = 110, `category2_id` = 112 WHERE `name` = '海豹';
UPDATE `ebook` SET `category1_id` = 120, `category2_id` = 121 WHERE `name` = '海龟';
UPDATE `ebook` SET `category1_id` = 130, `category2_id` = 131 WHERE `name` = '企鹅';
UPDATE `ebook` SET `category1_id` = 140, `category2_id` = 141 WHERE `name` = '章鱼';
UPDATE `ebook` SET `category1_id` = 140, `category2_id` = 142 WHERE `name` IN ('帝王蟹', '皮皮虾');
UPDATE `ebook` SET `category1_id` = 140, `category2_id` = 143 WHERE `name` = '海星';
UPDATE `ebook` SET `category1_id` = 140, `category2_id` = 144 WHERE `name` = '海葵';

-- 兜底：没匹配到的书挂到"硬骨鱼类"，避免出现空分类
UPDATE `ebook` SET `category1_id` = 100, `category2_id` = 102 WHERE `category2_id` IS NULL OR `category2_id` NOT IN (SELECT `id` FROM `category`);
