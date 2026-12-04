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
package org.gms.net.server.handlers.login;

import lombok.extern.slf4j.Slf4j;
import org.gms.client.Client;
import org.gms.client.creator.novice.BeginnerCreator;
import org.gms.client.creator.novice.DualBladeCreator;
import org.gms.client.creator.novice.EvanCreator;
import org.gms.client.creator.novice.LegendCreator;
import org.gms.client.creator.novice.NoblesseCreator;
import org.gms.config.GameConfig;
import org.gms.constants.inventory.ItemConstants;
import org.gms.net.AbstractPacketHandler;
import org.gms.net.packet.InPacket;
import org.gms.util.I18nUtil;
import org.gms.util.PacketCreator;

@Slf4j
public final class CreateCharHandler extends AbstractPacketHandler {

    @Override
    public void handlePacket(InPacket p, Client c) {
        String name = p.readString();
        int job = p.readInt();
        int subJob = 0;
        if (c.hasWingsPacketPrefix()) {
            subJob = p.readShort();  // 某国内极具影响力的天花板私服 客户端在 job 之后额外发送 2 字节：子职业/特殊职业标记
        }
        int face = p.readInt();

        int hair = p.readInt();
        int hairColor = p.readInt();
        int skinColor = p.readInt();

        int top = p.readInt();
        int bottom = p.readInt();
        int shoes = p.readInt();
        int weapon = p.readInt();
        int gender = p.readByte();

        log.info("DEBUG CREATE name={} job={} subJob={} face={} hair={} hairColor={} skin={} top={} bottom={} shoes={} weapon={} gender={}",
                name, job, subJob, face, hair, hairColor, skinColor, top, bottom, shoes, weapon, gender);

        // 某国内极具影响力的天花板私服 v92 建角界面：job 0..4 = 骑士团 / 冒险家 / 战神 / 龙神 / 暗影双刀
        // 暗影双刀可能由 job=4 表示，也可能由 job=1 + subJob=1 表示，两种都兼容
        boolean dualBlade = job == 4 || (job == 1 && subJob == 1);

        // job 0..3 = 骑士团 / 冒险家 / 战神 / 龙神（NojbMS均有创建器与职业数据）
        // job 4 或 job=1+subJob=1 = 暗影双刀
        if (job < 0 || job > 4 || (job <= 2 && subJob != 0 && !dualBlade)) {
            log.warn("拒绝创建不支持职业群的角色：name={} job={} subJob={}", name, job, subJob);
            c.sendPacket(PacketCreator.serverNotice(1, I18nUtil.getMessage("CreateCharHandler.handlePacket.serverNotice.unsupportedJob")));
            c.sendPacket(PacketCreator.getLoginFailed(1));
            return;
        }

        // 各职业群开关：与暗影双刀一致，关闭时给出专属“暂未启用”提示
        boolean jobEnabled = dualBlade
                ? GameConfig.getServerBoolean("enable_dual_blade")
                : switch (job) {
                    case 0 -> GameConfig.getServerBoolean("enable_knights_of_cygnus");
                    case 1 -> GameConfig.getServerBoolean("enable_adventurers");
                    case 2 -> GameConfig.getServerBoolean("enable_the_lord_of_war");
                    case 3 -> GameConfig.getServerBoolean("enable_evan");
                    default -> false;
                };
        if (!jobEnabled) {
            log.warn("职业群未启用，拒绝创建角色：name={} job={} subJob={}", name, job, subJob);
            String jobname = I18nUtil.getMessage("CreateCharHandler.handlePacket.job." + (dualBlade ? 4 : job));
            String message = I18nUtil.getMessage("CreateCharHandler.handlePacket.serverNotice.disableJob", jobname);
            c.sendPacket(PacketCreator.serverNotice(1, message));
            c.sendPacket(PacketCreator.getLoginFailed(1));
            return;
        }

        // 龙神（job 3）的建角外观由客户端 EvanCharMale/Female 决定，只有发型/发色/肤色候选项，
        // 其余部件没有白名单数据，这里只对 0..2 做严格校验，避免误拒龙神。
        // 暗影双刀的外观/装备由客户端双刀建角界面决定（装备不在 MakeCharInfo 冒险家白名单内），同样跳过校验。
        if (job <= 2 && !dualBlade) {
        if (!ItemConstants.isNewCharDefaultFace(job, gender, face)) {
            log.warn(I18nUtil.getLogMessage("CreateCharHandler.handlePacket.warnFace"), job, gender, face);
            c.sendPacket(PacketCreator.deleteCharResponse(0, 9));
            return;
        }
        if (!ItemConstants.isNewCharDefaultHair(gender, hair)) {
            log.warn(I18nUtil.getLogMessage("CreateCharHandler.handlePacket.warnHair"), gender, hair);
            c.sendPacket(PacketCreator.deleteCharResponse(0, 9));
            return;
        }
        if (!ItemConstants.isNewCharDefaultHairColor(hairColor)) {
            log.warn(I18nUtil.getLogMessage("CreateCharHandler.handlePacket.warnHairColor"), hairColor);
            c.sendPacket(PacketCreator.deleteCharResponse(0, 9));
            return;
        }
        if (!ItemConstants.isNewCharDefaultSkinColor(skinColor)) {
            log.warn(I18nUtil.getLogMessage("CreateCharHandler.handlePacket.warnSkinColor"), skinColor);
            c.sendPacket(PacketCreator.deleteCharResponse(0, 9));
            return;
        }
        if (!ItemConstants.isNewCharDefaultTop(job, gender, top)) {
            log.warn(I18nUtil.getLogMessage("CreateCharHandler.handlePacket.warnTop"), job, gender, top);
            c.sendPacket(PacketCreator.deleteCharResponse(0, 9));
            return;
        }
        if (!ItemConstants.isNewCharDefaultBottom(job, gender, bottom)) {
            log.warn(I18nUtil.getLogMessage("CreateCharHandler.handlePacket.warnBottom"), job, gender, bottom);
            c.sendPacket(PacketCreator.deleteCharResponse(0, 9));
            return;
        }
        if (!ItemConstants.isNewCharDefaultShoes(job, shoes)) {
            log.warn(I18nUtil.getLogMessage("CreateCharHandler.handlePacket.warnShoes"), job, shoes);
            c.sendPacket(PacketCreator.deleteCharResponse(0, 9));
            return;
        }
        if (!ItemConstants.isNewCharDefaultWeapon(job, weapon)) {
            log.warn(I18nUtil.getLogMessage("CreateCharHandler.handlePacket.warnWeapon"), job, weapon);
            c.sendPacket(PacketCreator.deleteCharResponse(0, 9));
            return;
        }
        }

        int status;
        /**
         * 创建角色职业
         * 将禁止创建指定职业群的判断挪到此处进行统一判断，并且向客户端发出禁止创建的提示信息
         */
        switch (job) {
            case 0: // Knights of Cygnus #骑士团
                //先判断是否禁止创建该职业，再进行角色创建
                status = !GameConfig.getServerBoolean("enable_knights_of_cygnus") ? -3 : NoblesseCreator.createCharacter(c, name, face, hair + hairColor, skinColor, top, bottom, shoes, weapon, gender);
                break;
            case 1: // Adventurer #冒险家 / Dual Blade #暗影双刀（subJob 标记）
                if (dualBlade) {
                    status = !GameConfig.getServerBoolean("enable_dual_blade") ? -3 : DualBladeCreator.createCharacter(c, name, face, hair + hairColor, skinColor, top, bottom, shoes, weapon, gender);
                } else {
                    status = !GameConfig.getServerBoolean("enable_adventurers") ? -3 : BeginnerCreator.createCharacter(c, name, face, hair + hairColor, skinColor, top, bottom, shoes, weapon, gender);
                }
                break;
            case 2: // Aran #战神
                status = !GameConfig.getServerBoolean("enable_the_lord_of_war") ? -3 : LegendCreator.createCharacter(c, name, face, hair + hairColor, skinColor, top, bottom, shoes, weapon, gender);
                break;
            case 3: // Evan #龙神
                status = !GameConfig.getServerBoolean("enable_evan") ? -3 : EvanCreator.createCharacter(c, name, face, hair + hairColor, skinColor, top, bottom, shoes, weapon, gender);
                break;
            case 4: // Dual Blade #暗影双刀
                status = !GameConfig.getServerBoolean("enable_dual_blade") ? -3 : DualBladeCreator.createCharacter(c, name, face, hair + hairColor, skinColor, top, bottom, shoes, weapon, gender);
                break;
            default:
                c.sendPacket(PacketCreator.deleteCharResponse(0, 9));
                return;
        }

        if(status == -3) {
            String jobname = dualBlade ? I18nUtil.getMessage("CreateCharHandler.handlePacket.job.4") : I18nUtil.getMessage("CreateCharHandler.handlePacket.job." + job );
            String message = I18nUtil.getMessage("CreateCharHandler.handlePacket.serverNotice.disableJob", jobname);
            c.sendPacket(PacketCreator.serverNotice(1,message));    //由于未找到不弹窗结束客户端请求等待，所以先发出未知错误的提示，再发送弹窗提示，这样不会被未知错误窗口挡住
            c.sendPacket(PacketCreator.getLoginFailed(1));       //断开客户端请求，避免客户端假死
        } else if(status != 0) {
            c.sendPacket(PacketCreator.deleteCharResponse(0, 9));       //发送未知错误的弹窗提示
        }
    }
}