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

public enum RecvOpcode implements Opcode {
    CUSTOM_PACKET(0x3713),//13 37 lol // 自定义封包
    WINGS_HEARTBEAT(0x200), // 某国内极具影响力的天花板私服 自定义心跳保活包（客户端每 6 秒发送一次）

    LOGIN_PASSWORD(0x1), // 登录密码
    GUEST_LOGIN(0x2), // 游客登录
    SERVERLIST_REREQUEST(0x4), // 重新请求服务器列表
    CHARLIST_REQUEST(0x5), // 请求角色列表
    SERVERSTATUS_REQUEST(0x6), // 请求服务器状态
    ACCEPT_TOS(0x7), // 接受服务条款
    SET_GENDER(0x8), // 设置性别
    AFTER_LOGIN(0x9), // 登录后操作
    REGISTER_PIN(0xA), // 注册PIN码
    SERVERLIST_REQUEST(0xB), // 请求服务器列表
    PLAYER_DC(0xC), // 玩家断开连接
    VIEW_ALL_CHAR(0xD), // 查看所有角色
    PICK_ALL_CHAR(0xE), // 选择所有角色
    NAME_TRANSFER(0x10), // 名称转移
    WORLD_TRANSFER(0x12), // 世界转移
    CHAR_SELECT(0x13), // 角色选择
    WINGS_CHAR_SELECT(0x26), // 某国内极具影响力的天花板私服 客户端选角（实测 opcode，结构同 CHAR_SELECT）
    PLAYER_LOGGEDIN(0x14), // 玩家已登录
    CHECK_CHAR_NAME(0x15), // 检查角色名称
    CREATE_CHAR(0x16), // 创建角色
    CREATE_CHAR_IN_CS(0x17), // v92: 商城建角（未使用）
    DELETE_CHAR(0x18), // 删除角色
    PONG(0x19), // 心跳响应
    CLIENT_START_ERROR(0x1A), // 客户端启动错误
    CLIENT_ERROR(0x1B), // 客户端错误
    RELOG(0x1C), // 重新登录
    REGISTER_PIC(0x1E), // 注册图片
    CHAR_SELECT_WITH_PIC(0x1F), // 带图片的角色选择
    VIEW_ALL_PIC_REGISTER(0x20), // 查看所有注册图片
    VIEW_ALL_WITH_PIC(0x21), // 查看所有带图片
    CHANGE_MAP(0x2B), // 更改地图
    CHANGE_CHANNEL(0x2C), // 更改频道
    ENTER_CASHSHOP(0x2D), // 进入现金商店
    MOVE_PLAYER(0x2E), // 移动玩家
    CANCEL_CHAIR(0x2F), // 取消椅子
    USE_CHAIR(0x30), // 使用椅子
    CLOSE_RANGE_ATTACK(0x31), // 近战攻击
    RANGED_ATTACK(0x32), // 远程攻击
    MAGIC_ATTACK(0x33), // 魔法攻击
    TOUCH_MONSTER_ATTACK(0x34), // 触碰怪物攻击
    TAKE_DAMAGE(0x35), // 受到伤害
    GENERAL_CHAT(0x37), // 通用聊天
    CLOSE_CHALKBOARD(0x38), // 关闭黑板
    FACE_EXPRESSION(0x39), // 表情符号
    USE_ITEMEFFECT(0x3A), // 使用物品效果
    USE_DEATHITEM(0x3B), // 使用死亡物品
    MOB_BANISH_PLAYER(0x3E6), // TODO v92 未确认：占位，避免与 CLOSE_CHALKBOARD(0x38) 冲突
    MONSTER_BOOK_COVER(0x3F), // 怪物图鉴封面
    NPC_TALK(0x40), // NPC对话
    REMOTE_STORE(0x41), // 远程商店
    NPC_TALK_MORE(0x42), // 继续NPC对话
    NPC_SHOP(0x43), // NPC商店
    STORAGE(0x44), // 仓库
    HIRED_MERCHANT_REQUEST(0x45), // 请求雇佣商人
    FREDRICK_ACTION(0x46), // Fredrick操作
    DUEY_ACTION(0x47), // Duey操作
    USER_EFFECT_LOCAL(0x48), // v92: 本地玩家特效
    OWL_ACTION(0x49),   // v92: OWL_OPEN = 73，发送最常用的信息给客户端
    OWL_WARP(0x4A),     // 处理玩家传送到商店        handles player warp to store
    ADMIN_SHOP(0x4B), // v92: ADMIN_SHOP_REQUEST = 75
    GATHER_ITEM(0x4C), // v92: GATHER_ITEM = 76（背包“整理/收集”，客户端实测 0x4C）
    SORT_ITEM(0x4D), // v92: SORT_ITEM = 77（背包排序）
    ITEM_MOVE(0x4E), // 移动物品
    USE_ITEM(0x4F), // 使用物品
    CANCEL_ITEM_EFFECT(0x50), // 取消物品效果
    STATE_CHANGE_BY_PORTABLE_CHAIR_REQUEST(0x51), // v92: 便携椅上状态切换
    USE_SUMMON_BAG(0x52), // 使用召唤袋
    PET_FOOD(0x53), // 宠物食物
    USE_MOUNT_FOOD(0x54), // 使用坐骑食物
    SCRIPTED_ITEM(0x55), // 脚本物品
    USE_CASH_ITEM(0x56), // 使用现金物品
    DESTROY_PET_ITEM(0x57), // v92: 销毁宠物物品
    USE_CATCH_ITEM(0x58), // 使用捕捉物品
    USE_SKILL_BOOK(0x59), // 使用技能书
    USE_OWL_ITEM(0x5A), // v92: 使用雅典娜的猫头鹰（2310000，short 槽位 + int 道具 id）
    USE_TELEPORT_ROCK(0x5B), // 使用传送石
    USE_RETURN_SCROLL(0x5C), // 使用返回卷轴
    USE_UPGRADE_SCROLL(0x5D), // 使用升级卷轴
    DISTRIBUTE_AP(0x61), // 分配能力点
    AUTO_DISTRIBUTE_AP(0x62), // 自动分配能力点
    HEAL_OVER_TIME(0x63), // 持续治疗
    DISTRIBUTE_SP(0x65), // 分配技能点
    SPECIAL_MOVE(0x66), // 特殊移动
    CANCEL_BUFF(0x67), // 取消增益效果
    SKILL_EFFECT(0x68), // 技能效果
    MESO_DROP(0x69), // 金币掉落
    GIVE_FAME(0x6A), // 赠送声望
    CHAR_INFO_REQUEST(0x6C), // 请求角色信息
    SPAWN_PET(0x6D), // 生成宠物
    CANCEL_DEBUFF(0x6E), // 取消减益效果
    CHANGE_MAP_SPECIAL(0x6F), // 特殊更改地图
    USE_INNER_PORTAL(0x70), // 使用内部传送门
    TROCK_ADD_MAP(0x71), // 添加传送岩地图
    REPORT(0x74), // 报告
    QUEST_ACTION(0x76), // 任务操作
    USER_CALC_DAMAGE_STAT_SET_REQUEST(0x77), // v92: 用户伤害统计设置请求（客户端实测 0x77）
    GRENADE_EFFECT(0x78), // v92: THROW_GRENADE = 120
    SKILL_MACRO(0x79), // 技能宏
    USE_ITEM_REWARD(0x7B), // 使用物品奖励
    MAKER_SKILL(0x7C), // 制作器技能
    USE_TREASUER_CHEST(0x3DA), // TODO v92 未确认：0x73 在 v92 是 S2C，占位避免误解析
    USE_REMOTE(0x7F), // 使用遥控器
    USE_WATER_OF_LIFE(0x80), // v92: 生命之水
    ADMIN_CHAT(0x88), // 管理员聊天
    PARTYCHAT(0x89), // v92: 组队/好友/公会/联盟聊天（CP_GroupMessage）
    WHISPER(0x8A), // 密语
    SPOUSE_CHAT(0x8B), // 配偶聊天
    MESSENGER(0x8C), // 消息传递
    PLAYER_INTERACTION(0x8D), // 玩家互动
    PARTY_OPERATION(0x8E), // v92: PARTY_REQUEST = 142（保留旧名，包体待抓包复核）
    PARTY_RESULT(0x8F), // v92: 组队邀请结果
    GUILD_OPERATION(0x92), // 公会操作
    DENY_GUILD_REQUEST(0x93), // 拒绝公会请求
    ADMIN_COMMAND(0x94), // 管理员命令
    ADMIN_LOG(0x95), // 管理员日志
    BUDDYLIST_MODIFY(0x96), // 修改好友列表
    NOTE_ACTION(0x97), // 笔记操作
    USE_DOOR(0x99), // 使用门
    OPEN_GATE(0x9A), // v92: 机械师传送门
    CHANGE_KEYMAP(0x9C), // 更改键盘映射
    RPS_ACTION(0x9D), // 石头剪刀布操作
    RING_ACTION(0x9E), // 戒指操作
    WEDDING_ACTION(0xA1), // 结婚操作
    ITEM_VAC_ALERT(0xA2), // v92: 物品吸怪警报
    WEDDING_TALK(0x3E3), // TODO v92 未确认：v83 结婚对话占位，避免与 SPOUSE_CHAT(0x8B) 冲突
    WEDDING_TALK_MORE(0x3E2), // TODO v92 未确认：v83 结婚对话占位
    ALLIANCE_REQUEST(0xA4), // v92: 联盟操作请求（AllianceOperationHandler）
    ALLIANCE_OPERATION(0xA5), // 联盟操作
    EXPEDITION_REQUEST(0x90), // v92: 远征队请求
    FAMILY_REQUEST(0x91), // v92: 学院请求（+动作码 0x4D 邀请 / 0x4E 打开 / 0x4F 谱系 / 0x50 关闭 / 0x51 使用）
    SEPARATE_FAMILY_BY_SENIOR(0x3E1), // TODO v92 未确认：v83 学院包占位
    SEPARATE_FAMILY_BY_JUNIOR(0x3E0), // TODO v92 未确认：v83 学院包占位
    ACCEPT_FAMILY(0xAB), // v92: 接受学院邀请（int 邀请者 id + string + byte accept）
    CHANGE_FAMILY_MESSAGE(0x98), // 更改学院消息
    FAMILY_SUMMON_RESPONSE(0xAE), // v92: 学院召唤应答（string 学院名 + byte accept）
    BBS_OPERATION(0xB0), // 论坛操作
    ENTER_MTS(0xB1), // 进入MTS
    USE_SOLOMON_ITEM(0xB2), // 使用所罗门物品
    USE_GACHA_EXP(0xB3), // 使用扭蛋经验
    NEW_YEAR_CARD_REQUEST(0x3D9), // TODO v92 未确认：0x9F 在 v92 是 S2C，占位避免误解析
    CASHSHOP_SURPRISE(0x3DE), // TODO v92 未确认：占位，避免与 WEDDING_ACTION(0xA1) 冲突
    CLICK_GUIDE(0xB9), // 点击引导
    ARAN_COMBO_COUNTER(0xBA), // Aran连击计数器
    CASH_ITEM_GACHAPON_REQUEST(0xB6), // v92: 现金扭蛋请求
    MOB_CRC_KEY_CHANGED_REPLY(0xBB), // v92: 怪物 CRC 密钥变更应答
    ACCOUNT_MORE_INFO(0xBE), // v92: 账号补充信息请求
    FIND_FRIEND(0xBF), // v92: 查找好友
    MOVE_PET(0xC4), // 移动宠物
    PET_CHAT(0xC5), // 宠物对话
    PET_COMMAND(0xC6), // 宠物命令
    PET_LOOT(0xC7), // 宠物拾取
    PET_AUTO_POT(0xC8), // 宠物自动使用药水
    PET_EXCLUDE_ITEMS(0xC9), // 宠物排除物品
    MOVE_SUMMON(0xCC), // 移动召唤兽
    SUMMON_ATTACK(0xCD), // 召唤兽攻击
    DAMAGE_SUMMON(0xCE), // 召唤兽受到伤害
    BEHOLDER(0xCF), // Beholder（不明用途）
    MOVE_DRAGON(0xD3), // 移动龙
    QUICKSLOT_CHANGE(0xD5), // v92: 更改快捷栏（CP_QuickslotKeyMappedModified）
    MOVE_LIFE(0xDC), // 移动生命体
    AUTO_AGGRO(0xDD), // 自动仇恨
    MOB_DROP_PICKUP_REQUEST(0xDE), // v92: 怪物掉落物拾取请求
    MOB_HIT_BY_OBSTACLE(0xDF), // v92: 怪物被障碍物击中
    MOB_DAMAGE_MOB_FRIENDLY(0xE0), // 怪物对友好怪物造成伤害
    MOB_SELF_DESTRUCT(0xE1), // v92: 怪物自爆通知（服务端已按受伤/定时处理，忽略）
    MONSTER_BOMB(0xE4), // v92: 怪物炸弹结束（int oid），对应 MonsterBombHandler
    MOB_DAMAGE_MOB(0xE2), // 怪物对怪物造成伤害
    MOB_ESCORT_COLLISION(0xE5), // v92: 怪物护送碰撞
    MOB_REQUEST_ESCORT_INFO(0xE6), // v92: 怪物护送信息请求
    MOB_ESCORT_STOP_END_REQUEST(0xE7), // v92: 怪物护送停止请求
    NPC_ACTION(0xEA), // NPC动作
    ITEM_PICKUP(0xEF), // 捡起物品
    DAMAGE_REACTOR(0xF2), // 反应堆受到伤害
    TOUCHING_REACTOR(0xF3), // 触碰反应堆
    DENY_PARTY_REQUEST(0x3DC), // TODO v92 未确认：v92 改用 PARTY_RESULT(0x8F)，包体结构不同，占位
    PLAYER_MAP_TRANSFER(0x3DD), // TODO v92 未确认：Wings 客户端不发送该包，占位避免与 BEHOLDER(0xCF) 冲突
    REQUIRE_FIELD_OBSTACLE_STATUS(0xF4), // v92: 请求场景障碍物状态（客户端实测 0xF4）
    MAPLETV(0xFFFE),//Don't know // MapleTV（不知道）
    SNOWBALL(0xF8), // 雪球
    LEFT_KNOCKBACK(0xF9), // 左侧击退
    COCONUT(0xFA), // 椰子
    MATCH_TABLE(0xFB),//Would be cool if I ever get it to work :) // 匹配表（如果我能让它工作就好了 :））
    MONSTER_CARNIVAL(0xFF), // 怪物嘉年华
    PARTY_SEARCH_REGISTER(0x102), // 注册组队搜索
    PARTY_SEARCH_START(0x103), // 开始组队搜索
    PARTY_SEARCH_UPDATE(0x3DB), // TODO v92 未确认：0xDF 在 v92 是 MOB_HIT_BY_OBSTACLE，占位避免误解析
    CANCEL_INVITE_PARTY_MATCH(0x104), // v92: 取消组队匹配邀请（客户端实测 0x104）
    CHECK_CASH(0x10B), // 检查现金
    CASHSHOP_OPERATION(0x10C), // 现金商店操作
    COUPON_CODE(0x10D), // 优惠券代码
    LOGOUT_GIFT(0x12F), // v92: 登出礼物

    SET_HPMPALERT(0x1000), // 设置HP/MP警报
    ;

    private int code = -2;

    RecvOpcode(int code) {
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
