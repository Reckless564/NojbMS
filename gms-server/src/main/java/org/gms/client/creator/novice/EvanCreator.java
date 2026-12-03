/*
    This file is part of the HeavenMS MapleStory Server
    Copyleft (L) 2016 - 2019 RonanLana

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as
    published by the Free Software Foundation, either version 3 of the
    License, or (at your option) any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
*/
package org.gms.client.creator.novice;

import org.gms.client.Client;
import org.gms.client.Job;
import org.gms.client.creator.CharacterFactory;
import org.gms.client.creator.CharacterFactoryRecipe;
import org.gms.client.inventory.InventoryType;

/**
 * 龙神（Evan）角色创建器。
 * 与成熟 v92 服务端（Vertisy）一致：使用客户端建角包传来的默认外观装备
 * （Etc.wz/MakeCharInfo.img/EvanCharMale|EvanCharFemale 中的 top/bottom/shoes/weapon），
 * 出生地图为 900010000（Evan's Dream），并赠送 ETC 4161052（龙神指导书）。
 */
public class EvanCreator extends CharacterFactory {

    private static CharacterFactoryRecipe createRecipe(Job job, int level, int map, int top, int bottom, int shoes, int weapon) {
        return new CharacterFactoryRecipe(job, level, map, top, bottom, shoes, weapon);
    }

    public static int createCharacter(Client c, String name, int face, int hair, int skin, int top, int bottom, int shoes, int weapon, int gender) {
        CharacterFactoryRecipe recipe = createRecipe(Job.EVAN, 1, 900010000, top, bottom, shoes, weapon);
        recipe.addStartingItem(4161052, 1, InventoryType.ETC);
        return createNewCharacter(c, name, face, hair, skin, gender, recipe);
    }
}
