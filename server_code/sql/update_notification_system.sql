-- 数据库更新脚本
-- 用于更新医院管理系统的通知功能

-- 1. 为就诊通知表添加新字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `zhuangtai` VARCHAR(50) DEFAULT '待发送' COMMENT '通知状态：待发送、已发送、发送失败' AFTER `tongzhibeizhu`,
ADD COLUMN `chongshicishu` INT DEFAULT 0 COMMENT '重试次数' AFTER `zhuangtai`,
ADD COLUMN `zuihoufasongshijian` DATETIME DEFAULT NULL COMMENT '最后发送时间' AFTER `chongshicishu`,
ADD COLUMN `shibaiyuanyin` VARCHAR(500) DEFAULT NULL COMMENT '发送失败原因' AFTER `zuihoufasongshijian`;

-- 2. 创建通知发送记录表
CREATE TABLE IF NOT EXISTS `tongzhifasongjilu` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tongzhiid` BIGINT(20) DEFAULT NULL COMMENT '通知ID',
  `fasongjieguo` VARCHAR(50) DEFAULT NULL COMMENT '发送结果：成功、失败',
  `fasongshijian` DATETIME DEFAULT NULL COMMENT '发送时间',
  `cuowuxinxi` VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
  `beizhu` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知发送记录表';
