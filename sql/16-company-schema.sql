-- =====================================================================
-- 16-company-schema.sql  公司展示（历年成就 / 上下游供应商 / 产品创新）
-- 前置：02-cms-schema.sql
-- 执行：mysql -uroot -p site < 16-company-schema.sql
-- =====================================================================
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `cms_company_item` (
  `item_id`      bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `type`         varchar(20)   NOT NULL                COMMENT '类型：achievement 历年成就 / partner 供应商 / innovation 产品创新',
  `year`         varchar(8)             DEFAULT NULL   COMMENT '年份（成就/创新）',
  `title`        varchar(128)  NOT NULL                COMMENT '标题 / 公司名称',
  `subtitle`     varchar(255)           DEFAULT NULL   COMMENT '副标题 / 合作领域',
  `description`  varchar(1000)          DEFAULT NULL   COMMENT '描述',
  `image`        varchar(255)           DEFAULT NULL   COMMENT '图片 / Logo',
  `link_url`     varchar(255)           DEFAULT NULL   COMMENT '外链（可选）',
  `partner_type` char(1)                DEFAULT NULL   COMMENT '供应商类型：1 上游 / 2 下游',
  `sort`         int           NOT NULL DEFAULT 0      COMMENT '显示排序',
  `status`       char(1)       NOT NULL DEFAULT '0'    COMMENT '状态（0 正常 1 停用）',
  `del_flag`     char(1)       NOT NULL DEFAULT '0'    COMMENT '删除标志（0 存在 2 删除）',
  `create_by`    varchar(64)            DEFAULT ''     COMMENT '创建者',
  `create_time`  datetime               DEFAULT NULL   COMMENT '创建时间',
  `update_by`    varchar(64)            DEFAULT ''     COMMENT '更新者',
  `update_time`  datetime               DEFAULT NULL   COMMENT '更新时间',
  `remark`       varchar(500)           DEFAULT NULL   COMMENT '备注',
  PRIMARY KEY (`item_id`),
  KEY `idx_company_type` (`type`, `status`, `sort`),
  KEY `idx_company_partner` (`partner_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='CMS公司展示项';
