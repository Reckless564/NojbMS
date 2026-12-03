/*
    This file is part of the HeavenMS MapleStory Server
    Copyleft (L) 2016 - 2019 RonanLana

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
package org.gms.client.creator.novice;

import org.gms.client.Client;
import org.gms.client.Job;
import org.gms.client.creator.CharacterFactory;
import org.gms.client.creator.CharacterFactoryRecipe;
import org.gms.client.inventory.InventoryType;
import org.gms.config.GameConfig;
import org.gms.constants.id.ItemId;
import org.gms.constants.id.MapId;

/**
 * 暗影双刀创建器：创建 1 级新手（Job.BEGINNER + subJob=1），10 级后再由 NPC 转职为见习刀客。
 */
public class DualBladeCreator extends CharacterFactory {

    private static CharacterFactoryRecipe createRecipe(int map, int top, int bottom, int shoes, int weapon) {
        CharacterFactoryRecipe recipe = new CharacterFactoryRecipe(Job.BEGINNER, 1, map, top, bottom, shoes, weapon);
        // subJob=1 让客户端把该角色识别为暗影双刀
        recipe.setSubJob(1);
        giveItem(recipe, ItemId.BEGINNERS_GUIDE, 1, InventoryType.ETC);
        return recipe;
    }

    private static void giveItem(CharacterFactoryRecipe recipe, int itemid, int quantity, InventoryType itemType) {
        recipe.addStartingItem(itemid, quantity, itemType);
    }

    public static int createCharacter(Client c, String name, int face, int hair, int skin, int top, int bottom, int shoes, int weapon, int gender) {
        int iMapID = MapId.MUSHROOM_TOWN;
        if (GameConfig.getServerBoolean("use_nojbms_beginner_map")) {
            iMapID = MapId.NOJBMS_BEGINNER;
        }

        return createNewCharacter(c, name, face, hair, skin, gender, createRecipe(iMapID, top, bottom, shoes, weapon));
    }
}
