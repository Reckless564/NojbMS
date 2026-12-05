/*
 This file is part of the OdinMS Maple Story Server
 Copyright (C) 2008 Patrick Huy <patrick.huy@frz.cc>
 Matthias Butz <matze@odinms.de>
 Jan Christian Meyer <vimes@odinms.de>

 This program is free software: you can redistribute it and/or modify
 it under the terms of the GNU Affero General Public License as
 published by the Free Software Foundation version 3 as published by
 the Free Software Foundation. You may not use, modify or distribute
 this program under any other version of the GNU Affero General Public
 License.

 This program is distributed in the hope that it will be useful,
 but WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 GNU Affero General Public License for more details.

 You should have received a copy of the GNU Affero General Public License
 along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.gms.net.opcodes;

public enum SendOpcode implements Opcode {

    LOGIN_STATUS(0x0), // 登录状态
    GUEST_ID_LOGIN(0x1), // 游客ID登录
    ACCOUNT_INFO(0x2), // 账户信息
    SERVERSTATUS(0x3), // 服务器状态（CHECK_USER_LIMIT_RESULT）
    GENDER_DONE(0x4), // 性别设置结果（SET_ACCOUNT_RESULT）
    CONFIRM_EULA_RESULT(0x5), // EULA确认结果
    CHECK_PINCODE(0x6), // 检查PIN码
    UPDATE_PINCODE(0x7), // 更新PIN码

    VIEW_ALL_CHAR(0x8), // 查看所有角色
    SELECT_CHARACTER_BY_VAC(0x9), // 通过VAC选择角色

    SERVERLIST(0xA), // 服务器列表
    CHARLIST(0xB), // 角色列表
    SERVER_IP(0xC), // 服务器IP
    CHAR_NAME_RESPONSE(0xD), // 角色名称响应
    ADD_NEW_CHAR_ENTRY(0xE), // 添加新角色条目
    DELETE_CHAR_RESPONSE(0xF), // 删除角色响应
    CHANGE_CHANNEL(0x10), // 更改频道
    PING(0x11), // 心跳检测
    KOREAN_INTERNET_CAFE_SHIT(0x12), // 韩国互联网咖啡无关紧要的内容，忽略
    CHANNEL_SELECTED(0x14), // 频道已选择
    HACKSHIELD_REQUEST(0x15), // 可能是RELOG_RESPONSE，无所谓
    RELOG_RESPONSE(0x16), // 重新登录响应
    CHECK_CRC_RESULT(0x19), // CRC检查结果
    LAST_CONNECTED_WORLD(0x1A), // 上次连接的世界
    RECOMMENDED_WORLD_MESSAGE(0x1B), // 推荐世界消息
    CHECK_SPW_RESULT(0x1D), // SPW检查结果

    /*CWvsContext::OnPacket*/
    INVENTORY_OPERATION(0x1E), // 物品栏操作
    INVENTORY_GROW(0x1F), // 扩展物品栏
    STAT_CHANGED(0x20), // 状态改变
    GIVE_BUFF(0x21), // 施加增益效果
    CANCEL_BUFF(0x22), // 移除增益效果
    FORCED_STAT_SET(0x23), // 强制设置状态
    FORCED_STAT_RESET(0x24), // 强制重置状态
    UPDATE_SKILLS(0x25), // 更新技能
    SKILL_USE_RESULT(0x26), // 技能使用结果
    WINGS_QUERY_ACK(0x26), // 某国内极具影响力的天花板私服 适配器查询回包（与 0x26 复用）
    WINGS_HEARTBEAT_ACK(0x205), // 某国内极具影响力的天花板私服 心跳 0x200 的应答（官方链路实测为空包）
    WINGS_FIELD_EXTRA1(0x206), // 某国内极具影响力的天花板私服 字段握手包 1（官方每次 SET_FIELD 后必发，会话内恒定、仅含 cid）
    WINGS_FIELD_EXTRA2(0x207), // 某国内极具影响力的天花板私服 字段握手包 2（官方每次 SET_FIELD 后必发，会话内恒定、仅含 cid）
    WINGS_CHANNEL_HELLO(0x208), // 某国内极具影响力的天花板私服 频道连接握手（官方链路实测 payload=00）
    FAME_RESPONSE(0x27), // 声望响应
    SHOW_STATUS_INFO(0x28), // 显示状态信息
    OPEN_FULL_CLIENT_DOWNLOAD_LINK(0x29), // 打开完整客户端下载链接
    MEMO_RESULT(0x2A), // 备忘录结果
    MAP_TRANSFER_RESULT(0x2B), // 地图转移结果
    WEDDING_PHOTO(0x2B), // 结婚照片（ANTI_MACRO_RESULT在某些版本可能是这个）
    CLAIM_RESULT(0x2E), // 领取结果
    CLAIM_AVAILABLE_TIME(0x2F), // 领取可用时间
    CLAIM_STATUS_CHANGED(0x30), // 领取状态改变
    SET_TAMING_MOB_INFO(0x31), // 设置驯服怪物信息
    QUEST_CLEAR(0x32), // 任务完成
    ENTRUSTED_SHOP_CHECK_RESULT(0x33), // 委托商店检查结果
    SKILL_LEARN_ITEM_RESULT(0x34), // 学习技能物品结果
    GATHER_ITEM_RESULT(0x35), // 收集物品结果
    SORT_ITEM_RESULT(0x36), // 整理物品结果
    SUE_CHARACTER_RESULT(0x38), // 控诉角色结果
    TRADE_MONEY_LIMIT(0x3A), // 交易金钱限制
    SET_GENDER(0x3B), // 设置性别
    GUILD_BBS_PACKET(0x3C), // 公会公告板数据包
    CHAR_INFO(0x3E), // 角色信息
    PARTY_OPERATION(0x3F), // 组队操作
    BUDDYLIST(0x42), // 好友列表
    GUILD_OPERATION(0x44), // 公会操作
    ALLIANCE_OPERATION(0x45), // 联盟操作
    SPAWN_PORTAL(0x46), // 生成传送门
    SERVERMESSAGE(0x48), // 服务器消息
    INCUBATOR_RESULT(0x49), // 孵化器结果
    SHOP_SCANNER_RESULT(0x4A), // 商店扫描结果
    SHOP_LINK_RESULT(0x4B), // 商店链接结果

    MARRIAGE_REQUEST(0x4C), // 结婚请求
    MARRIAGE_RESULT(0x4D), // 结婚结果
    WEDDING_GIFT_RESULT(0x4E), // 结婚礼物结果
    NOTIFY_MARRIED_PARTNER_MAP_TRANSFER(0x4F), // 通知结婚伴侣地图转移

    CASH_PET_FOOD_RESULT(0x50), // 宠物食物结果
    SET_WEEK_EVENT_MESSAGE(0x51), // 设置周活动消息
    SET_POTION_DISCOUNT_RATE(0x52), // 设置药水折扣率

    BRIDLE_MOB_CATCH_FAIL(0x53), // 鞍具捕捉怪物失败
    IMITATED_NPC_RESULT(0x54), // 仿冒NPC结果
    IMITATED_NPC_DATA(0x55), // 仿冒NPC数据
    LIMITED_NPC_DISABLE_INFO(0x56), // 限时NPC禁用信息
    MONSTER_BOOK_SET_CARD(0x57), // 怪物图鉴设置卡片
    MONSTER_BOOK_SET_COVER(0x58), // 怪物图鉴设置封面
    HOUR_CHANGED(0x59), // 时间变化
    MINIMAP_ON_OFF(0x5A), // 小地图开关
    CONSULT_AUTHKEY_UPDATE(0x5B), // 咨询认证密钥更新
    CLASS_COMPETITION_AUTHKEY_UPDATE(0x5C), // 竞技场认证密钥更新
    WEB_BOARD_AUTHKEY_UPDATE(0x5D), // 网络论坛认证密钥更新
    SESSION_VALUE(0x5E), // 会话值
    PARTY_VALUE(0x5F), // 组队值
    FIELD_SET_VARIABLE(0x60), // 字段设置变量

    FAMILY_CHART_RESULT(0x63), // 学院图表结果
    FAMILY_INFO_RESULT(0x64), // 学院信息结果
    FAMILY_RESULT(0x65), // 学院结果
    FAMILY_JOIN_REQUEST(0x66), // 学院加入请求
    FAMILY_JOIN_REQUEST_RESULT(0x67), // 学院加入请求结果
    FAMILY_JOIN_ACCEPTED(0x68), // 学院加入接受
    FAMILY_PRIVILEGE_LIST(0x69), // 学院权限列表
    FAMILY_REP_GAIN(0x6A), // v92: 学院声望变化（int 增减值 + string 来源），客户端按正负显示
    FAMILY_NOTIFY_LOGIN_OR_LOGOUT(0x6B), // 通知学院成员登录或登出（byte + string）
    FAMILY_SET_PRIVILEGE(0x6C), // 设置学院权限/学院祝福
    FAMILY_SUMMON_REQUEST(0x6D), // v92: 学院召唤请求（string 学院名 + string 召唤者）

    NOTIFY_LEVELUP(0x6E), // 通知等级提升
    NOTIFY_MARRIAGE(0x6F), // 通知结婚
    NOTIFY_JOB_CHANGE(0x70), // 通知职业变更
    // SET_BUY_EQUIP_EXT(0x6C),  // 可能是额外的饰品插槽，用于其他版本？
    MAPLE_TV_USE_RES(0x72), // Maple TV使用结果（不是空白，是一个弹窗）
    AVATAR_MEGAPHONE_RESULT(0x73), // 头像喇叭结果（机器人无用）
    SET_AVATAR_MEGAPHONE(0x74), // 设置头像喇叭
    CLEAR_AVATAR_MEGAPHONE(0x75), // 清除头像喇叭
    CANCEL_NAME_CHANGE_RESULT(0x76), // 取消更改名字结果
    CANCEL_TRANSFER_WORLD_RESULT(0x77), // 取消转移世界结果
    DESTROY_SHOP_RESULT(0x78), // 销毁商店结果
    FAKE_GM_NOTICE(0x79), // 假GM通知（坏家伙）
    SUCCESS_IN_USE_GACHAPON_BOX(0x7A), // 成功使用扭蛋机箱
    NEW_YEAR_CARD_RES(0x7B), // 新年贺卡结果
    RANDOM_MORPH_RES(0x7C), // 随机变身结果
    CANCEL_NAME_CHANGE_BY_OTHER(0x7D), // 由他人取消更改名字
    SET_EXTRA_PENDANT_SLOT(0x3DD), // TODO v92 未确认：占位，避免与 FAKE_GM_NOTICE(0x79) 冲突
    SCRIPT_PROGRESS_MESSAGE(0x80), // 脚本进度消息
    DATA_CRC_CHECK_FAILED(0x81), // 数据CRC检查失败
    MACRO_SYS_DATA_INIT(0x8B), // 宏系统数据初始化

    /*CStage::OnPacket*/
    SET_FIELD(0x8C), // 设置字段
    SET_ITC(0x8D), // 设置ITC
    SET_CASH_SHOP(0x8E), // 设置现金商店

    /*CField::OnPacket*/
    SET_BACK_EFFECT(0x8F), // 设置背景特效
    SET_MAP_OBJECT_VISIBLE(0x90), // 设置地图对象可见性
    CLEAR_BACK_EFFECT(0x91), // 清除背景特效
    BLOCKED_MAP(0x92), // 被阻止的地图
    BLOCKED_SERVER(0x93), // 被阻止的服务器
    FORCED_MAP_EQUIP(0x85), // 强制地图装备
    MULTICHAT(0x95), // 多人聊天
    WHISPER(0x96), // 密语
    SPOUSE_CHAT(0x97), // 配偶聊天
    SUMMON_ITEM_INAVAILABLE(0x98), // 在此地图无法使用召唤物品

    FIELD_EFFECT(0x99), // 场景效果
    FIELD_OBSTACLE_ONOFF(0x9A), // 场景障碍物开关
    // 原来误写为 0x8C，与 SET_FIELD 撞码：换图时发送“障碍物列表=0”的 4 字节包，
    // 某国内极具影响力的天花板私服 客户端会把 0x8C 当成 SET_FIELD 解析并报 error 38（已到文件结尾）。
    // 官方换图/进图包序列末尾正是 0x9B len=4 的 00 00 00 00，v92 实为 0x9B。
    FIELD_OBSTACLE_ONOFF_LIST(0x9B), // 场景障碍物开关列表
    FIELD_OBSTACLE_ALL_RESET(0x9C), // 重置所有场景障碍物
    BLOW_WEATHER(0x9D), // 吹风天气效果
    PLAY_JUKEBOX(0x9E), // 播放点唱机

    ADMIN_RESULT(0x9F), // 管理员结果
    OX_QUIZ(0xA0), // QUIZ（OX问答）
    GMEVENT_INSTRUCTIONS(0xA1), // DESC（游戏事件说明）
    CLOCK(0xA2), // 时钟
    CONTI_MOVE(0xA3), // 连续移动
    CONTI_STATE(0xA4), // 连续状态
    SET_QUEST_CLEAR(0xA5), // 设置任务完成
    SET_QUEST_TIME(0xA6), // 设置任务时间
    SET_OBJECT_STATE(0xA8), // 设置物体状态
    STOP_CLOCK(0xA9), // 停止时钟
    ARIANT_ARENA_SHOW_RESULT(0xAA), // ARIANT竞技场显示结果
    PYRAMID_GAUGE(0xAB), // 金字塔计数器
    PYRAMID_SCORE(0xAC), // 金字塔分数
    QUICKSLOT_INIT(0xAD),//LP_QuickslotMappedInit // 快捷栏初始化（某国内极具影响力的天花板私服 v92 官方抓包：0xAD，1 字节 00）
    SPAWN_PLAYER(0xB1), // 生成玩家
    REMOVE_PLAYER_FROM_MAP(0xB2), // 从地图移除玩家
    CHATTEXT(0xB3), // 聊天文本（类型0）
    CHATTEXT1(0xB4), // 聊天文本（类型1）
    CHALKBOARD(0xB5), // 黑板
    UPDATE_CHAR_BOX(0xB6), // 更新角色盒子
    SHOW_CONSUME_EFFECT(0xB7), // 显示消耗效果
    SHOW_SCROLL_EFFECT(0xB8), // 显示卷轴效果

    SPAWN_PET(0xC3), // 生成宠物
    MOVE_PET(0xC6), // 移动宠物
    PET_CHAT(0xC7), // 宠物对话
    PET_NAMECHANGE(0xC8), // 更改宠物名字
    PET_EXCEPTION_LIST(0xC9), // 宠物异常列表（v92 参考表：PET_EXCEPTION_LIST_RESULT = 0xC9）
    PET_COMMAND(0xCA), // 宠物命令
    SPAWN_SPECIAL_MAPOBJECT(0xCB), // 生成特殊地图对象
    REMOVE_SPECIAL_MAPOBJECT(0xCC), // 移除特殊地图对象
    MOVE_SUMMON(0xCD), // 移动召唤兽
    SUMMON_ATTACK(0xCE), // 召唤兽攻击
    DAMAGE_SUMMON(0xCF), // 召唤兽受到伤害
    SUMMON_SKILL(0xD0), // 召唤兽技能
    SPAWN_DRAGON(0xD1), // 生成龙
    MOVE_DRAGON(0xD2), // 移动龙
    REMOVE_DRAGON(0xD3), // 移除龙
    MOVE_PLAYER(0xD5), // 移动玩家
    CLOSE_RANGE_ATTACK(0xD6), // 近战攻击
    RANGED_ATTACK(0xD7), // 远程攻击
    MAGIC_ATTACK(0xD8), // 魔法攻击
    ENERGY_ATTACK(0xD9), // 能量攻击
    SKILL_EFFECT(0xDA), // 技能效果
    CANCEL_SKILL_EFFECT(0xDB), // 取消技能效果
    DAMAGE_PLAYER(0xDC), // 玩家受到伤害
    FACIAL_EXPRESSION(0xDD), // 表情符号
    SHOW_ITEM_EFFECT(0xDE), // 显示物品效果
    SHOW_CHAIR(0xE0), // 显示椅子
    UPDATE_CHAR_LOOK(0xE1), // 更新角色外观
    SHOW_FOREIGN_EFFECT(0xE2), // 显示远程效果
    GIVE_FOREIGN_BUFF(0xE3), // 给予远程增益效果
    CANCEL_FOREIGN_BUFF(0xE4), // 取消远程增益效果
    UPDATE_PARTYMEMBER_HP(0xE5), // 更新组队成员HP
    GUILD_NAME_CHANGED(0xE6), // 公会名称改变
    GUILD_MARK_CHANGED(0xE7), // 公会标志改变
    THROW_GRENADE(0x3DC), // TODO v92 未确认：v83 手榴弹包占位，避免与 REMOVE_SPECIAL_MAPOBJECT(0xCC) 冲突
    CANCEL_CHAIR(0xE9), // 取消椅子
    SHOW_ITEM_GAIN_INCHAT(0xEB), // v92 CP_UserLocal 效果（USER_EFFECT_LOCAL），首个字节为效果类型
    DOJO_WARP_UP(0xEC), // 武道馆传送准备
    LUCKSACK_PASS(0xEE), // 幸运袋成功
    LUCKSACK_FAIL(0xEF), // 幸运袋失败
    MESO_BAG_MESSAGE(0xF0), // 金币背包消息
    UPDATE_QUEST_INFO(0xF4), // 更新任务信息
    ON_NOTIFY_HP_DEC_BY_FIELD(0xD4), // 通知字段减少HP
    PLAYER_HINT(0xF7), // 玩家提示
    MAKER_RESULT(0xFA), // 制作器结果
    KOREAN_EVENT(0xFC), // 韩国活动
    OPEN_UI(0xFD), // 打开UI
    LOCK_UI(0xFF), // 锁定UI
    DISABLE_UI(0x100), // 禁用UI
    SPAWN_GUIDE(0x101), // 生成引导者
    TALK_GUIDE(0x102), // 引导者对话
    SHOW_COMBO(0x103), // 显示连击
    COOLDOWN(0x112), // 冷却时间
    SPAWN_MONSTER(0x114), // 生成怪物
    KILL_MONSTER(0x115), // 击杀怪物
    SPAWN_MONSTER_CONTROL(0x116), // 控制生成怪物
    MOVE_MONSTER(0x117), // 移动怪物
    MOVE_MONSTER_RESPONSE(0x118), // 移动怪物响应
    MOB_STAT_SET(0x11A), // 应用怪物状态（v92 MobStatSet，旧 0xF2 在 v92 无对应，会导致客户端错位/怪物卡住）
    MOB_STAT_RESET(0x11B), // 取消怪物状态（v92 MobStatReset）
    RESET_MONSTER_ANIMATION(0x11C),//LOL? o.o // 重置怪物动画
    //Something with mob, but can't figure out00 // 与怪物有关，但无法确定
    DAMAGE_MONSTER(0x11E), // 怪物受到伤害
    ARIANT_THING(0xF9), // ARIANT相关操作
    SHOW_MONSTER_HP(0x122), // 显示怪物HP
    CATCH_MONSTER(0x123), // 捕捉怪物（v92: CATCH_MONSTER = 291，普通/带道具共用）
    SHOW_MAGNET(0x124), // 显示磁铁效果
    SPAWN_NPC(0x12F), // 生成NPC
    REMOVE_NPC(0x130), // 移除NPC
    SPAWN_NPC_REQUEST_CONTROLLER(0x131), // 请求控制NPC生成
    NPC_ACTION(0x132), // NPC动作
    SET_NPC_SCRIPTABLE(0x135), // 设置NPC可脚本化
    SPAWN_HIRED_MERCHANT(0x137), // 生成雇佣商人
    DESTROY_HIRED_MERCHANT(0x138), // 销毁雇佣商人
    UPDATE_HIRED_MERCHANT(0x139), // 更新雇佣商人
    DROP_ITEM_FROM_MAPOBJECT(0x13A), // 从地图对象掉落物品
    REMOVE_ITEM_FROM_MAP(0x13C), // 从地图移除物品
    CANNOT_SPAWN_KITE(0x10E), // 无法生成风筝
    SPAWN_KITE(0x13E), // 生成风筝
    REMOVE_KITE(0x110), // 移除风筝
    SPAWN_MIST(0x140), // 生成迷雾
    REMOVE_MIST(0x141), // 移除迷雾
    SPAWN_DOOR(0x142), // 生成门
    REMOVE_DOOR(0x143), // 移除门
    REACTOR_HIT(0x146), // 反应堆被击中
    REACTOR_SPAWN(0x148), // 生成反应堆
    REACTOR_DESTROY(0x149), // 销毁反应堆
    SNOWBALL_STATE(0x14A), // 雪球状态
    HIT_SNOWBALL(0x14B), // 击中雪球
    SNOWBALL_MESSAGE(0x14C), // 雪球消息
    LEFT_KNOCK_BACK(0x14D), // 左侧击退
    COCONUT_HIT(0x14E), // 击中椰子
    COCONUT_SCORE(0x14F), // 椰子得分
    GUILD_BOSS_HEALER_MOVE(0x150), // 公会长老移动
    GUILD_BOSS_PULLEY_STATE_CHANGE(0x151), // 公会长老滑轮状态改变
    MONSTER_CARNIVAL_START(0x152), // 怪物嘉年华开始
    MONSTER_CARNIVAL_OBTAINED_CP(0x153), // 获得怪物嘉年华CP
    MONSTER_CARNIVAL_PARTY_CP(0x154), // 怪物嘉年华队伍CP
    MONSTER_CARNIVAL_SUMMON(0x155), // 怪物嘉年华召唤
    MONSTER_CARNIVAL_MESSAGE(0x156), // 怪物嘉年华消息
    MONSTER_CARNIVAL_DIED(0x157), // 怪物嘉年华死亡
    MONSTER_CARNIVAL_LEAVE(0x158), // 离开怪物嘉年华

    ARIANT_ARENA_USER_SCORE(0x15A), // ARIANT竞技场用户得分
    SHEEP_RANCH_INFO(0x15B), // 羊牧场信息
    SHEEP_RANCH_CLOTHES(0x15C), // 羊牧场服装
    WITCH_TOWER_SCORE_UPDATE(0x12D),    // thanks lrenex // 巫师塔得分更新
    HORNTAIL_CAVE(0x15E), // 角龙头洞
    ZAKUM_SHRINE(0x15F), // 泽库姆神殿
    NPC_TALK(0x163), // NPC对话
    OPEN_NPC_SHOP(0x164), // 打开NPC商店
    CONFIRM_SHOP_TRANSACTION(0x165), // 确认商店交易
    ADMIN_SHOP_MESSAGE(0x133),//lame :P // 管理员商店消息
    ADMIN_SHOP(0x134), // 管理员商店
    STORAGE(0x168), // 仓库
    FREDRICK_MESSAGE(0x169), // Fredrick消息
    FREDRICK(0x16A), // Fredrick操作
    RPS_GAME(0x16B), // 石头剪刀布游戏
    MESSENGER(0x16C), // 消息传递
    PLAYER_INTERACTION(0x16D), // 玩家互动

    TOURNAMENT(0x16E), // 锦标赛
    TOURNAMENT_MATCH_TABLE(0x16F), // 锦标赛匹配表
    TOURNAMENT_SET_PRIZE(0x170), // 设置锦标赛奖品
    TOURNAMENT_UEW(0x171), // 锦标赛未知功能
    TOURNAMENT_CHARACTERS(0x172),//they never coded this :| // 锦标赛角色（他们从未实现这个功能）

    WEDDING_PROGRESS(0x173),//byte step, int groomid, int brideid // 结婚进度
    WEDDING_CEREMONY_END(0x174), // 结婚仪式结束

    PARCEL(0x175), // 礼包

    CHARGE_PARAM_RESULT(0x176), // 充值参数结果
    QUERY_CASH_RESULT(0x177), // 查询现金结果
    CASHSHOP_OPERATION(0x178), // 现金商店操作
    CASHSHOP_PURCHASE_EXP_CHANGED(0x3E0),   // TODO v92 未确认：占位，避免与 REACTOR_HIT(0x146) 冲突
    CASHSHOP_GIFT_INFO_RESULT(0x147), // 现金商店礼物信息结果
    CASHSHOP_CHECK_NAME_CHANGE(0x3E1), // TODO v92 未确认：占位，避免与 REACTOR_SPAWN(0x148) 冲突
    CASHSHOP_CHECK_NAME_CHANGE_POSSIBLE_RESULT(0x3E2), // TODO v92 未确认：占位，避免与 REACTOR_DESTROY(0x149) 冲突
    CASHSHOP_REGISTER_NEW_CHARACTER_RESULT(0x3E3), // TODO v92 未确认：占位，避免与 SNOWBALL_STATE(0x14A) 冲突
    CASHSHOP_CHECK_TRANSFER_WORLD_POSSIBLE_RESULT(0x3E4), // TODO v92 未确认：占位，避免与 HIT_SNOWBALL(0x14B) 冲突
    CASHSHOP_GACHAPON_STAMP_RESULT(0x3E5), // TODO v92 未确认：占位，避免与 SNOWBALL_MESSAGE(0x14C) 冲突
    CASHSHOP_CASH_ITEM_GACHAPON_RESULT(0x3E6), // TODO v92 未确认：占位，避免与 LEFT_KNOCK_BACK(0x14D) 冲突
    CASHSHOP_CASH_GACHAPON_OPEN_RESULT(0x3E7), // TODO v92 未确认：占位，避免与 COCONUT_HIT(0x14E) 冲突

    KEYMAP(0x185), // 键盘映射
    AUTO_HP_POT(0x186), // 自动使用HP药水
    AUTO_MP_POT(0x187), // 自动使用MP药水
    SEND_TV(0x18C), // 发送电视
    REMOVE_TV(0x18D), // 移除电视
    ENABLE_TV(0x18E), // 启用电视
    MTS_OPERATION2(0x18F), // MTS操作2
    MTS_OPERATION(0x190), // MTS操作
    MAPLELIFE_RESULT(0x15D), // MapleLife结果
    MAPLELIFE_ERROR(0x3DF), // TODO v92 未确认：占位，避免与 HORNTAIL_CAVE(0x15E) 冲突
    VICIOUS_HAMMER(0x19C), // 恶毒锤子
    VEGA_SCROLL(0x166), // VEGA卷轴

    UPDATE_HPMPAALERT(0x1000), // 更新HP/MP/EXP警报
    ;
    private int code = -2;

    SendOpcode(int code) {
        this.code = code;
    }

    @Override
    public int getValue() {
        return code;
    }

    @Override
    public String getName() {
        return this.name();
    }
}
