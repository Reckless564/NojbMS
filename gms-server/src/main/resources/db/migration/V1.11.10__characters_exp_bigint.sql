-- 等级上限开放到 210 后，200 级以上的升级经验会超过 INT 范围，经验改用 BIGINT 存储
ALTER TABLE characters MODIFY COLUMN exp BIGINT NOT NULL DEFAULT 0;
