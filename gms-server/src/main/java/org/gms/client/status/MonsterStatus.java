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
package org.gms.client.status;

public enum MonsterStatus {
    WATK(0x1),
    WDEF(0x2),
    NEUTRALISE(0x2, true),
    PHANTOM_IMPRINT(0x4, true), // needs testing
    MATK(0x4),
    MDEF(0x8),
    ACC(0x10),
    AVOID(0x20),
    SPEED(0x40),
    STUN(0x80),
    FREEZE(0x100),
    POISON(0x200),
    SEAL(0x400),
    SHOWDOWN(0x800),
    WEAPON_ATTACK_UP(0x1000),
    WEAPON_DEFENSE_UP(0x2000),
    MAGIC_ATTACK_UP(0x4000),
    MAGIC_DEFENSE_UP(0x8000),
    DOOM(0x10000),
    SHADOW_WEB(0x20000),
    WEAPON_IMMUNITY(0x40000),
    MAGIC_IMMUNITY(0x80000),
    HARD_SKIN(0x200000), // just added
    NINJA_AMBUSH(0x400000),
    ELEMENTAL_ATTRIBUTE(0x800000), // just added
    VENOMOUS_WEAPON(0x1000000),
    BLIND(0x2000000), // just added
    SEAL_SKILL(0x4000000),
    INERTMOB(0x10000000),
    WEAPON_REFLECT(0x20000000, true),
    MAGIC_REFLECT(0x40000000, true);

    private final int i;
    private final boolean first;

    MonsterStatus(int i) {
        this.i = i;
        this.first = false;
    }

    MonsterStatus(int i, boolean first) {
        this.i = i;
        this.first = first;
    }

    public boolean isFirst() {
        return first;
    }

    public int getValue() {
        return i;
    }

    /**
     * 该状态在 v92 客户端 MobStat 掩码中的位偏移（对照 Vertisy v92 {@code MobStat}）。
     * v92 的 MobStat 掩码为 4 个 int（128 位），位偏移 0~31 属于第 0 组，32 起属于第 1 组。
     */
    public int getV92Shift() {
        switch (this) {
            case WATK: return 0;              // PAD
            case WDEF: return 1;              // PDR
            case MATK: return 2;              // MAD
            case MDEF: return 3;              // MDR
            case ACC: return 4;               // ACC
            case AVOID: return 5;             // EVA
            case SPEED: return 6;             // Speed
            case STUN: return 7;              // Stun
            case FREEZE: return 8;            // Freeze
            case POISON: return 9;            // Poison
            case SEAL: return 10;             // Seal
            case WEAPON_ATTACK_UP: return 12; // PowerUp
            case MAGIC_ATTACK_UP: return 13;  // MagicUp
            case WEAPON_DEFENSE_UP: return 14; // PGuardUp
            case MAGIC_DEFENSE_UP: return 15; // MGuardUp
            case DOOM: return 16;             // Doom
            case SHADOW_WEB: return 17;       // Web
            case WEAPON_IMMUNITY: return 18;  // PImmune
            case MAGIC_IMMUNITY: return 19;   // MImmune
            case SHOWDOWN: return 20;         // Showdown
            case HARD_SKIN: return 21;        // HardSkin
            case NINJA_AMBUSH: return 22;     // Ambush
            case VENOMOUS_WEAPON: return 24;  // Venom
            case BLIND: return 25;            // Blind
            case SEAL_SKILL: return 26;       // SealSkill
            case ELEMENTAL_ATTRIBUTE: return 28; // Dazzle（v92 无 ElementalAttribute，取最接近位）
            case WEAPON_REFLECT: return 29;   // PCounter
            case MAGIC_REFLECT: return 30;    // MCounter
            case INERTMOB: return 31;         // Disable
            case NEUTRALISE: return 33;       // BodyPressure（v92 由 BodyPressure 表示）
            case PHANTOM_IMPRINT: return 28;  // Dazzle（无完全等价位）
            default: return -1;
        }
    }

    public int getV92Set() {
        int shift = getV92Shift();
        return shift < 0 ? 0 : shift >> 5;
    }

    public int getV92Mask() {
        int shift = getV92Shift();
        return shift < 0 ? 0 : (1 << (shift & 31));
    }

    public boolean isV92MovementAffecting() {
        // Speed（缓速术）同样影响怪物移动：客户端在此状态后会多读一个“movement affecting” bool，
        // 少写这 1 字节会让客户端读越界并闪退（error 38）。
        return this == STUN || this == FREEZE || this == DOOM || this == SPEED;
    }
}