-- --------------------------------------------------------
-- 主机:                           10.206.81.103
-- 服务器版本:                        8.0.37 - MySQL Community Server - GPL
-- 服务器操作系统:                      Linux
-- HeidiSQL 版本:                  12.0.0.6468
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- 导出  表 okr_system.okr_comment 结构
CREATE TABLE IF NOT EXISTS `okr_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '评论者',
  `target_user_id` bigint NOT NULL COMMENT '被评论的OKR所属用户',
  `period_id` bigint NOT NULL,
  `content` text NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `target_user_id` (`target_user_id`),
  KEY `period_id` (`period_id`),
  CONSTRAINT `okr_comment_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `okr_comment_ibfk_2` FOREIGN KEY (`target_user_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `okr_comment_ibfk_3` FOREIGN KEY (`period_id`) REFERENCES `okr_period` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评论表';

-- 正在导出表  okr_system.okr_comment 的数据：~9 rows (大约)
INSERT INTO `okr_comment` (`id`, `user_id`, `target_user_id`, `period_id`, `content`, `created_at`) VALUES
	(1, 1, 1, 1, 'OKR 目标管理法能够帮助对齐目标、暴露风险，下个阶段需要在公司范围内 100% 推广实施 @刘十 @段十三', '2025-04-01 00:00:00'),
	(2, 1, 1, 1, '目前为止核心业务向好，新试点业务发展不如预期，下个阶段需要更多资源和人力投入。', '2025-04-01 00:00:00'),
	(3, 2, 2, 1, '产品矩阵建设进展顺利，核心产品迭代按计划推进中。', '2025-04-01 00:00:00'),
	(4, 1, 2, 1, '产品 A 的路演测试结果很不错，继续推进客户拓展。', '2025-04-02 10:30:00'),
	(5, 3, 3, 1, '技术架构升级进度良好，容灾演练计划下周开始。', '2025-04-01 00:00:00'),
	(6, 3, 3, 1, '微服务架构落地进度符合预期，部署效率已提升 35%。', '2025-04-03 14:00:00'),
	(7, 4, 4, 1, '品牌影响力建设正在稳步推进，渠道拓展需要更多资源支持。', '2025-04-01 00:00:00'),
	(8, 5, 5, 1, '财务流程线上化正在推进，成本优化方案已制定。', '2025-04-01 00:00:00'),
	(9, 6, 6, 1, 'OKR 推广培训已全部完成，下一步重点关注审批流程优化。', '2025-04-01 00:00:00');

-- 导出  表 okr_system.okr_key_result 结构
CREATE TABLE IF NOT EXISTS `okr_key_result` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `objective_id` bigint NOT NULL,
  `title` varchar(500) NOT NULL,
  `progress` int DEFAULT '0',
  `weight` decimal(5,1) DEFAULT '0.0',
  `score` decimal(3,2) DEFAULT '0.00',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `objective_id` (`objective_id`),
  CONSTRAINT `okr_key_result_ibfk_1` FOREIGN KEY (`objective_id`) REFERENCES `okr_objective` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1005 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='关键结果表';

-- 正在导出表  okr_system.okr_key_result 的数据：~62 rows (大约)
INSERT INTO `okr_key_result` (`id`, `objective_id`, `title`, `progress`, `weight`, `score`, `created_at`, `updated_at`) VALUES
	(1, 1, 'A 产品营收 8000 万元，B 产品营收 2000 万元 @郑八 @肖八', 95, 50.0, 0.80, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(2, 1, '优化营业成本结构，较上周期下降 10% @赵六', 50, 25.0, 0.30, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(3, 1, '规范公司内部审批制度，降低总部管理成本 30% @刘十', 60, 25.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(4, 2, '新产品达到上线标准，完成路演测试 @肖八 @袁十一', 100, 33.3, 0.80, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(5, 2, '召开产品发布会，获得媒体和市场的认可 @沈十六', 100, 33.3, 0.80, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(6, 2, '第一期使用客户数量达 100 家公司，实现营收 200 万元 @郑八', 8, 33.3, 0.10, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(7, 3, '公司内上线飞书办公软件，实现全场景数字化办公，员工人效提升 30% 以上', 70, 33.3, 0.80, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(8, 3, '公司内推广 OKR 理念，中高层管理全员完成培训并通过考试，对团队管理有实际帮助', 100, 33.3, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(9, 3, '从国际顶尖企业招募的员工比例达到10%', 50, 33.3, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(101, 101, '完成 3 款核心产品的年度迭代规划', 90, 33.3, 0.80, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(102, 101, '核心产品用户满意度达 85 分以上', 75, 33.3, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(103, 101, '产品线月活用户增长 20%', 70, 33.4, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(104, 102, '需求评审周期缩短至 3 个工作日', 60, 50.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(105, 102, '产品上线准时率达 90%', 70, 50.0, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(106, 103, '产品 A 完成内测并修复所有 P0 缺陷', 100, 33.3, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(107, 103, '完成 3 场路演测试并收集反馈', 100, 33.3, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(108, 103, '产品 A 获得首批 50 家试用客户', 100, 33.4, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(201, 201, '核心系统可用性达 99.95%', 80, 33.3, 0.70, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(202, 201, '完成全链路容灾演练', 50, 33.3, 0.40, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(203, 201, 'P0 故障恢复时间 < 15 分钟', 65, 33.4, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(204, 202, '完成技术选型评审文档', 100, 50.0, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(205, 202, '微服务架构落地，部署效率提升 40%', 80, 50.0, 0.70, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(206, 203, '签约客户数达 100 家', 5, 50.0, 0.10, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(207, 203, '续费率达 80% 以上', 10, 50.0, 0.10, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(301, 301, '行业媒体报道次数 ≥ 10 次', 50, 50.0, 0.40, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(302, 301, '品牌搜索指数增长 50%', 70, 50.0, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(303, 302, '发布会到场嘉宾 200+', 100, 50.0, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(304, 302, '媒体报道覆盖 50+ 家', 100, 50.0, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(305, 303, '签约渠道合作伙伴达 20 家', 40, 50.0, 0.30, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(306, 303, '渠道贡献营收占比达 15%', 50, 50.0, 0.40, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(401, 401, '财务流程线上化率达 90%', 60, 50.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(402, 401, '月度财务报表出具时间缩短至 3 天', 50, 50.0, 0.40, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(403, 402, '运营成本同比降低 15%', 35, 50.0, 0.30, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(404, 402, '无效支出减少 20%', 45, 50.0, 0.40, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(501, 501, '营业成本同比下降 10%', 45, 50.0, 0.40, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(502, 501, '供应链效率提升 15%', 55, 50.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(503, 502, '核心指标看板覆盖率 100%', 80, 50.0, 0.70, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(504, 502, '数据异常告警响应时间 < 30 分钟', 70, 50.0, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(601, 601, '审批流程平均耗时减少 50%', 65, 50.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(602, 601, '总部管理成本降低 30%', 55, 50.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(603, 602, '中高层 OKR 培训覆盖率 100%', 100, 50.0, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(604, 602, 'OKR 填写完整率达 95%', 100, 50.0, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(701, 701, '完成全部功能开发并通过测试', 95, 50.0, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(702, 701, '性能测试达标，P99 延迟 < 200ms', 85, 50.0, 0.70, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(703, 702, '核心研发团队规模达 10 人', 60, 50.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(704, 702, '关键岗位到岗率 100%', 80, 50.0, 0.70, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(705, 703, '核心功能模块开发完成率 100%', 95, 50.0, 0.90, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(706, 703, '上线后 P0 缺陷数 < 5', 80, 50.0, 0.70, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(707, 704, '微服务拆分完成，部署频率提升 3 倍', 70, 50.0, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(708, 704, '容器化覆盖率 100%', 75, 50.0, 0.70, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(801, 801, '3 款产品 UI 改版设计稿交付', 80, 50.0, 0.70, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(802, 801, '用户交互满意度达 90 分', 70, 50.0, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(803, 802, '品牌 VI 手册更新完成', 70, 50.0, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(804, 802, '发布会宣传物料设计交付', 50, 50.0, 0.40, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(901, 901, '首屏加载时间 < 1.5s', 60, 50.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(902, 901, 'Lighthouse 性能评分达 90+', 70, 50.0, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(903, 902, '自动化测试覆盖率达 80%', 50, 50.0, 0.40, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(904, 902, 'CI/CD 流水线搭建完成，部署时间 < 10 分钟', 60, 50.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(1001, 1001, 'P0 故障恢复时间 < 15 分钟', 55, 50.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(1002, 1001, '故障演练每月 1 次', 65, 50.0, 0.50, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(1003, 1002, '核心服务监控覆盖率 100%', 75, 50.0, 0.70, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(1004, 1002, '告警准确率达 95%', 65, 50.0, 0.60, '2026-04-15 10:45:46', '2026-04-15 10:45:46');

-- 导出  表 okr_system.okr_objective 结构
CREATE TABLE IF NOT EXISTS `okr_objective` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `period_id` bigint NOT NULL,
  `title` varchar(500) NOT NULL,
  `progress` int DEFAULT '0',
  `weight` decimal(5,1) DEFAULT '100.0',
  `score` decimal(3,2) DEFAULT '0.00',
  `progress_log` text,
  `superior_obj_id` bigint DEFAULT NULL COMMENT '对齐的上级目标ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `superior_obj_id` (`superior_obj_id`),
  KEY `idx_objective_period_user` (`period_id`,`user_id`),
  KEY `idx_objective_period_superior` (`period_id`,`superior_obj_id`),
  CONSTRAINT `okr_objective_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `okr_objective_ibfk_2` FOREIGN KEY (`period_id`) REFERENCES `okr_period` (`id`),
  CONSTRAINT `okr_objective_ibfk_3` FOREIGN KEY (`superior_obj_id`) REFERENCES `okr_objective` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1003 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='目标表';

-- 正在导出表  okr_system.okr_objective 的数据：~28 rows (大约)
INSERT INTO `okr_objective` (`id`, `user_id`, `period_id`, `title`, `progress`, `weight`, `score`, `progress_log`, `superior_obj_id`, `created_at`, `updated_at`) VALUES
	(1, 1, 1, '目标 1：占据行业绝对领先地位，核心业务收入大幅增长，利润率维持行业第一', 75, 100.0, 0.60, 'A 产品营收 960 万，B 产品营收 480 万，利润率环比增长 20%', NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(2, 1, 1, '目标 2：占领行业先机，新试点业务跑通商业模式，成为营收点', 69, 100.0, 0.50, '客户招募效果差，第一期使用客户为 8 家，暂无营收', NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(3, 1, 1, '目标 3：提升公司整体工作效率与人员素质，达到国际顶尖公司水平 @刘十 @赵六', 73, 100.0, 0.70, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(101, 2, 1, '打造行业领先的产品矩阵，完成 3 款核心产品迭代', 80, 100.0, 0.70, NULL, 1, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(102, 2, 1, '建立高效的产品研发流程，需求交付周期缩短 30%', 65, 100.0, 0.50, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(103, 2, 1, '完成新产品 A 的从 0 到 1 上线及路演测试', 100, 100.0, 0.90, NULL, 2, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(201, 3, 1, '构建高可用技术架构，系统可用性达 99.9%', 70, 100.0, 0.60, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(202, 3, 1, '完成新产品技术选型与架构设计，支撑业务快速迭代', 85, 100.0, 0.80, NULL, 1, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(203, 3, 1, '第一期使用客户数量达 100 家公司，实现营收 200 万元', 8, 100.0, 0.10, NULL, 2, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(301, 4, 1, '建立品牌影响力，行业知名度提升 50%', 60, 100.0, 0.50, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(302, 4, 1, '召开产品发布会，获得媒体和市场认可', 100, 100.0, 0.90, NULL, 2, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(303, 4, 1, '拓展市场渠道，新签约渠道合作伙伴 20 家', 45, 100.0, 0.40, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(401, 5, 1, '完善财务管理体系，实现全流程数字化', 55, 100.0, 0.50, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(402, 5, 1, '优化成本结构，运营成本下降 15%', 40, 100.0, 0.30, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(501, 7, 1, '优化营业成本结构，较上周期下降 10%', 50, 100.0, 0.40, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(502, 7, 1, '建立运营数据监控体系，关键指标可视化', 75, 100.0, 0.70, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(601, 6, 1, '规范公司内部审批制度，降低总部管理成本 30%', 60, 100.0, 0.50, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(602, 6, 1, '推广 OKR 理念，中高层管理全员完成培训', 100, 100.0, 0.90, NULL, 3, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(701, 8, 1, '完成新产品从 0 到 1 研发，达到上线标准', 90, 100.0, 0.80, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(702, 8, 1, '组建 10 人核心研发团队，关键岗位到岗率 100%', 70, 100.0, 0.60, NULL, NULL, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(703, 8, 1, '完成新产品核心功能研发与上线', 88, 100.0, 0.80, NULL, 103, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(704, 8, 1, '新产品微服务架构落地与部署优化', 72, 100.0, 0.70, NULL, 202, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(801, 9, 1, '完成 3 款核心产品 UI 设计与交互优化', 75, 100.0, 0.70, NULL, 101, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(802, 9, 1, '品牌视觉升级与宣传物料设计', 60, 100.0, 0.50, NULL, 301, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(901, 10, 1, '核心产品前端性能优化，页面加载提速 40%', 65, 100.0, 0.60, NULL, 101, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(902, 10, 1, '搭建自动化测试与 CI/CD 流水线', 55, 100.0, 0.50, NULL, 102, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(1001, 11, 1, '优化核心服务稳定性，P0 故障恢复 < 15 分钟', 60, 100.0, 0.50, NULL, 201, '2026-04-15 10:45:46', '2026-04-15 10:45:46'),
	(1002, 11, 1, '搭建基础设施监控与告警体系', 70, 100.0, 0.70, NULL, 202, '2026-04-15 10:45:46', '2026-04-15 10:45:46');

-- 导出  表 okr_system.okr_period 结构
CREATE TABLE IF NOT EXISTS `okr_period` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `status` tinyint DEFAULT '1' COMMENT '1=进行中, 0=已归档',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='OKR周期表';

-- 正在导出表  okr_system.okr_period 的数据：~0 rows (大约)
INSERT INTO `okr_period` (`id`, `name`, `start_date`, `end_date`, `status`, `created_at`, `updated_at`) VALUES
	(1, '2025 Q1', '2025-01-01', '2025-03-31', 1, '2026-04-15 10:45:45', '2026-04-15 10:45:45');

-- 导出  表 okr_system.sys_department 结构
CREATE TABLE IF NOT EXISTS `sys_department` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `parent_id` bigint DEFAULT NULL COMMENT '上级部门ID，NULL=顶级部门',
  `leader_id` bigint DEFAULT NULL COMMENT '部门负责人用户ID',
  `sort_order` int DEFAULT '0' COMMENT '同级排序',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `parent_id` (`parent_id`),
  KEY `leader_id` (`leader_id`),
  CONSTRAINT `sys_department_ibfk_1` FOREIGN KEY (`parent_id`) REFERENCES `sys_department` (`id`),
  CONSTRAINT `sys_department_ibfk_2` FOREIGN KEY (`leader_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='部门表';

-- 正在导出表  okr_system.sys_department 的数据：~7 rows (大约)
INSERT INTO `sys_department` (`id`, `name`, `parent_id`, `leader_id`, `sort_order`, `created_at`, `updated_at`) VALUES
	(1, '总经办', NULL, 1, 1, '2026-04-15 13:18:44', '2026-04-15 13:18:44'),
	(2, '产品部', 1, 2, 1, '2026-04-15 13:18:44', '2026-04-15 13:18:44'),
	(3, '技术部', 1, 3, 2, '2026-04-15 13:18:44', '2026-04-15 13:18:44'),
	(4, '市场部', 1, 4, 3, '2026-04-15 13:18:44', '2026-04-15 13:18:44'),
	(5, '财务部', 1, 5, 4, '2026-04-15 13:18:44', '2026-04-15 13:18:44'),
	(6, '行政部', 1, 6, 5, '2026-04-15 13:18:44', '2026-04-15 13:18:44'),
	(7, '运营部', 1, 7, 6, '2026-04-15 13:18:44', '2026-04-15 13:18:44');

-- 导出  表 okr_system.sys_user 结构
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL COMMENT 'BCrypt',
  `display_name` varchar(50) NOT NULL,
  `avatar` varchar(10) NOT NULL,
  `role` varchar(50) NOT NULL,
  `color` varchar(20) NOT NULL,
  `superior_id` bigint DEFAULT NULL,
  `is_admin` tinyint(1) DEFAULT '0',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `dept_id` bigint DEFAULT NULL COMMENT '所属部门ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  KEY `superior_id` (`superior_id`),
  KEY `fk_user_dept` (`dept_id`),
  CONSTRAINT `fk_user_dept` FOREIGN KEY (`dept_id`) REFERENCES `sys_department` (`id`),
  CONSTRAINT `sys_user_ibfk_1` FOREIGN KEY (`superior_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- 正在导出表  okr_system.sys_user 的数据：~11 rows (大约)
INSERT INTO `sys_user` (`id`, `username`, `password`, `display_name`, `avatar`, `role`, `color`, `superior_id`, `is_admin`, `created_at`, `updated_at`, `dept_id`) VALUES
	(1, 'wangyi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王一', '王', 'CEO', '#3370ff', NULL, 1, '2026-04-15 10:45:45', '2026-04-15 13:18:44', 1),
	(2, 'xiaoba', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '肖八', '肖', '产品总监', '#52c41a', 1, 0, '2026-04-15 10:45:45', '2026-04-15 13:18:44', 2),
	(3, 'zhengba', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '郑八', '郑', '技术总监', '#fa8c16', 1, 0, '2026-04-15 10:45:45', '2026-04-15 13:18:44', 3),
	(4, 'shenshiliu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '沈十六', '沈', '市场总监', '#eb2f96', 1, 0, '2026-04-15 10:45:45', '2026-04-15 13:18:44', 4),
	(5, 'duanshisan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '段十三', '段', '财务总监', '#722ed1', 1, 0, '2026-04-15 10:45:45', '2026-04-15 13:18:44', 5),
	(6, 'liushi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '刘十', '刘', '行政总监', '#1890ff', 1, 0, '2026-04-15 10:45:45', '2026-04-15 13:18:44', 6),
	(7, 'zhaoliu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵六', '赵', '运营经理', '#13c2c2', 1, 0, '2026-04-15 10:45:45', '2026-04-15 13:18:44', 7),
	(8, 'yuanshiyi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '袁十一', '袁', '研发经理', '#2f54eb', 2, 0, '2026-04-15 10:45:45', '2026-04-15 13:18:44', 3),
	(9, 'zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', '张', '设计师', '#fa541c', 2, 0, '2026-04-15 10:45:45', '2026-04-15 13:55:51', 2),
	(10, 'lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四', '李', '前端工程师', '#a0d911', 2, 0, '2026-04-15 10:45:45', '2026-04-15 13:56:01', 2),
	(11, 'wangwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王五', '王', '后端工程师', '#fadb14', 3, 0, '2026-04-15 10:45:45', '2026-04-15 13:18:44', 3);

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
