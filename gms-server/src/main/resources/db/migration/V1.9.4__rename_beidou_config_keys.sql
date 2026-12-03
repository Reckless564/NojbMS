-- 项目更名为 NojbMS：同步重命名 game_config 中的旧配置键
update game_config
set config_code = 'use_nojbms_beginner_map',
    update_time = current_timestamp
where config_code = 'use_beidou_beginner_map';
