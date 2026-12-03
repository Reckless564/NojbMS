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
package org.gms.constants.game;

public final class ExpTable {
    /**
     * 玩家升级所需经验（下标为当前等级，值 = 升到下一级所需经验）。
     * 数据来自 MapleHelper「Wzgs」经验表，1-209 级逐项对齐；210 级为上限，不再需要经验。
     */
    private static final long[] exp = {
        0L, 15L, 34L, 57L, 92L, 135L, 372L, 560L, 840L, 1242L, 1716L, 2360L, 3216L, 4200L, 5460L, 7050L, 8840L, 11040L,
        13716L, 16680L, 20216L, 24402L, 28980L, 34320L, 40512L, 47216L, 54900L, 63666L, 73080L, 83720L, 95700L,
        108480L, 122760L, 138666L, 155540L, 174216L, 194832L, 216600L, 240500L, 266682L, 294216L, 324240L, 356916L,
        391160L, 428280L, 468450L, 510420L, 555680L, 604416L, 655200L, 709716L, 748608L, 789631L, 832902L, 878545L,
        926689L, 977471L, 1031036L, 1087536L, 1147132L, 1209994L, 1276301L, 1346242L, 1420016L, 1497832L, 1579913L,
        1666492L, 1757815L, 1854143L, 1955750L, 2062925L, 2175973L, 2295216L, 2420993L, 2553663L, 2693603L, 2841212L,
        2996910L, 3161140L, 3334337L, 3517093L, 3709829L, 3913127L, 4127566L, 4353756L, 4592341L, 4844001L, 5109452L,
        5389449L, 5684790L, 5996316L, 6324914L, 6671519L, 7037118L, 7422752L, 7829518L, 8258575L, 8711144L, 9188514L,
        9692044L, 10223168L, 10783397L, 11374327L, 11997640L, 12655110L, 13348610L, 14080113L, 14851703L, 15665576L,
        16524049L, 17429566L, 18384706L, 19392187L, 20454878L, 21575805L, 22758159L, 24005306L, 25320796L, 26708375L,
        28171993L, 29715818L, 31344244L, 33061908L, 34873700L, 36784778L, 38800583L, 40926954L, 43169645L, 45535341L,
        48030677L, 50662758L, 53439077L, 56367538L, 59456479L, 62714694L, 66151459L, 69776558L, 73600313L, 77633610L,
        81879391L, 86375389L, 91108760L, 96101520L, 101367883L, 106922842L, 112782213L, 118962678L, 125481832L,
        132358236L, 139611467L, 147262175L, 155332142L, 163843443L, 172823012L, 182293713L, 192283408L, 202820538L,
        213935103L, 225658746L, 238024845L, 251068606L, 264827165L, 279339693L, 294647508L, 310794191L, 327825712L,
        345790561L, 364739883L, 384727628L, 405810702L, 428049128L, 451506220L, 476248760L, 502347192L, 529875818L,
        558913012L, 589541445L, 621848316L, 655925603L, 691870326L, 729784819L, 769770277L, 811960808L, 856452620L,
        903369003L, 952895838L, 1005114529L, 1060194805L, 1118293480L, 1179575962L, 1244216724L, 1312399800L,
        1384319309L, 1460180007L, 1540197871L, 1624600714L, 1713628833L, 1807535693L, 1906588648L, 2011069705L,
        2121276324L, 2237522266L, 2360138486L, 2489474075L, 2625897254L, 2769769423L, 2921581266L, 3081683919L,
        3250560197L, 3428690895L, Long.MAX_VALUE
    };
    private static final int[] equip = {1, 15, 19, 23, 35, 43, 98, 188, 237, 280, 304, 331, 571, 656, 840, 1060, 1193, 1467, 1784, 1976, 2357, 2791, 3052, 3560, 4128, 4469, 5123, 5844, 6276, 7093, 10000};
    private static final int[] pet = {1, 1, 3, 6, 14, 31, 60, 108, 181, 287, 434, 632, 891, 1224, 1642, 2161, 2793, 3557, 4467, 5542, 6801, 8263, 9950, 11882, 14084, 16578, 19391, 22547, 26074, 30000, 2147483647};
    private static final int[] mount = {1, 24, 50, 105, 134, 196, 254, 263, 315, 367, 430, 543, 587, 679, 725, 897, 1146, 1394, 1701, 2247, 2543, 2898, 3156, 3313, 3584, 3923, 4150, 4305, 4550, 5600};

    public static long getExpNeededForLevel(int level) {
        if (level <= 0) {
            return exp[1];
        }
        return level >= exp.length ? Long.MAX_VALUE : exp[level];
    }

    public static int getTamenessNeededForLevel(int level) {
        return pet[level];
    }

    public static int getMountExpNeededForLevel(int level) {
        return mount[level];
    }

    public static int getEquipExpNeededForLevel(int level) {
        return equip[level];
    }

    /**
     * 获取坐骑最高等级
     */
    public static int getMountMaxLevel() {
        return mount.length;
    }


}
