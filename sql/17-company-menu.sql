-- =====================================================================
-- 17-company-menu.sql  后台「公司展示」菜单与权限
-- 前置：03-cms-menu.sql（内容管理 3000）、16-company-schema.sql
-- 执行：mysql -uroot -p site < 17-company-menu.sql
-- 说明：菜单 ID 3260~3265；幂等；content_ops(100) 默认授权
-- =====================================================================
SET NAMES utf8mb4;

INSERT INTO `sys_menu`
(`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`remark`)
SELECT 3260,'公司展示',3000,9,'company','cms/company/index',1,0,'C','0','0','cms:company:list','star','admin',NOW(),'历年成就/供应商/产品创新'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 3260);

INSERT INTO `sys_menu`
(`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`remark`)
SELECT 3261,'公司展示查询',3260,1,'',NULL,1,0,'F','0','0','cms:company:query','#','admin',NOW(),''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 3261);

INSERT INTO `sys_menu`
(`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`remark`)
SELECT 3262,'公司展示新增',3260,2,'',NULL,1,0,'F','0','0','cms:company:add','#','admin',NOW(),''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 3262);

INSERT INTO `sys_menu`
(`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`remark`)
SELECT 3263,'公司展示修改',3260,3,'',NULL,1,0,'F','0','0','cms:company:edit','#','admin',NOW(),''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 3263);

INSERT INTO `sys_menu`
(`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`remark`)
SELECT 3264,'公司展示删除',3260,4,'',NULL,1,0,'F','0','0','cms:company:remove','#','admin',NOW(),''
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `menu_id` = 3264);

INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT r.role_id, m.menu_id FROM `sys_role` r, `sys_menu` m
WHERE r.role_id = 100 AND m.menu_id BETWEEN 3260 AND 3264;
