-- ====================================
-- 地图足迹图片存储方案变更
-- 从 Base64 改为存储 URL
-- 时间：2026-04-02
-- ====================================

-- 1. 修改 map_memory 表的字段
ALTER TABLE map_memory 
CHANGE COLUMN imageBase64 imageUrl VARCHAR(500) NULL DEFAULT NULL COMMENT '图片 URL，存储在 uploads/ 目录';

-- 2. 查看修改后的表结构
DESC map_memory;

-- 3. 验证修改（可选）
-- SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, COLUMN_COMMENT 
-- FROM INFORMATION_SCHEMA.COLUMNS 
-- WHERE TABLE_NAME = 'map_memory' AND COLUMN_NAME = 'imageUrl';

-- ====================================
-- 说明：
-- 1. 原来存储 Base64 数据的字段 imageBase64 改为 imageUrl
-- 2. 类型从 TEXT 改为 VARCHAR(500)，足够存储文件路径
-- 3. 原有数据会被清空（因为 Base64 数据无法转换为 URL）
-- 4. 新的图片会上传到服务器的 uploads/ 目录
-- ====================================
