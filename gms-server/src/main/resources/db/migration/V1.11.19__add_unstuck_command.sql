-- 新增玩家解卡指令：聊天框输入 @解卡（或 @unstuck）即可传送到当前地图最近的出生点
INSERT INTO command_info (syntax, level, enabled, clazz, default_level) VALUES ('解卡', 0, 1, 'UnstickCommand', 0);
INSERT INTO command_info (syntax, level, enabled, clazz, default_level) VALUES ('unstuck', 0, 1, 'UnstickCommand', 0);
