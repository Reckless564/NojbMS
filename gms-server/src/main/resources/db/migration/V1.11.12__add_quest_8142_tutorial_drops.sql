-- 新手任务「透德的打猎方法」(8142) 任务道具掉落修复
-- 相关任务 / 道具 / 怪物：
--   8142    : 透德的打猎方法
--   4000300 : 小白雪鬼的毛团
--   4000301 : 玩具鼓
--   9409000 : 小白雪鬼
--   9409001 : 打鼓兔子
--
-- 说明：
-- 1. v92 客户端的新手任务 8142 需要击杀 9409000/9409001 并拾取对应任务道具，
--    但 `drop_data` 表里这两个 v92 新怪物没有任何掉落记录，导致任务无法完成。
-- 2. `drop_data` 对 `(dropperid, itemid)` 有唯一索引，使用 ON DUPLICATE KEY UPDATE 保证可重复执行。
-- 3. 新手引导任务，掉率给 999999（必掉）。

INSERT INTO `drop_data` (`dropperid`, `itemid`, `minimum_quantity`, `maximum_quantity`, `questid`, `chance`)
VALUES
    (9409000, 4000300, 1, 1, 8142, 999999),
    (9409001, 4000301, 1, 1, 8142, 999999)
ON DUPLICATE KEY UPDATE
    `minimum_quantity` = VALUES(`minimum_quantity`),
    `maximum_quantity` = VALUES(`maximum_quantity`),
    `questid` = VALUES(`questid`),
    `chance` = VALUES(`chance`);
