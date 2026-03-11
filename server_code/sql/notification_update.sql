-- 通知发送记录表
-- 用于记录所有通知的发送状态、重试次数等信息

DROP TABLE IF EXISTS `tongzhijilu`;

CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户手机',
  `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型(1-预约成功通知,2-就诊前一天提醒,3-就诊当天提醒)',
  `jihuafasongshijian` datetime DEFAULT NULL COMMENT '计划发送时间',
  `shijifasongshijian` datetime DEFAULT NULL COMMENT '实际发送时间',
  `fasongzhuangtai` int(11) DEFAULT '0' COMMENT '发送状态(0-待发送,1-发送成功,2-发送失败)',
  `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
  `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数',
  `tongzhineirong` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知内容',
  PRIMARY KEY (`id`),
  KEY `idx_yuyuebianhao` (`yuyuebianhao`),
  KEY `idx_fasongzhuangtai` (`fasongzhuangtai`),
  KEY `idx_zhanghao` (`zhanghao`),
  KEY `idx_jihuafasongshijian` (`jihuafasongshijian`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知发送记录';

-- 添加菜单权限（可选，用于管理员后台访问通知记录管理）
-- 注意：以下INSERT语句需要根据实际menu表结构调整

-- 查询现有菜单最大id
-- SELECT MAX(id) FROM menu;

-- 插入通知记录管理菜单（假设最大id为100，请根据实际情况调整）
-- INSERT INTO `menu` (`id`, `addtime`, `menujson`) VALUES 
-- (101, NOW(), '[{"backMenu":[{"child":[{"appFrontIcon":"cuIcon-same","buttons":["新增","查看","修改","删除","重发","批量重发"],"menu":"通知发送记录","menuJump":"列表","tableName":"tongzhijilu"}],"menu":"通知管理"},{"child":[{"appFrontIcon":"cuIcon-same","buttons":["查看","统计"],"menu":"发送统计","menuJump":"列表","tableName":"tongzhijilu"}],"menu":"通知统计"}],"frontMenu":[],"hasBackLogin":"是","hasBackRegister":"否","hasFrontLogin":"否","hasFrontRegister":"否","roleName":"管理员","tableName":"users"}');
