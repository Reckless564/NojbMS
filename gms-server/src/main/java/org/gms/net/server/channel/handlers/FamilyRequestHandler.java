package org.gms.net.server.channel.handlers;

import org.gms.client.Character;
import org.gms.client.Client;
import org.gms.client.Family;
import org.gms.client.FamilyEntry;
import org.gms.config.GameConfig;
import org.gms.net.AbstractPacketHandler;
import org.gms.net.packet.InPacket;
import org.gms.net.server.coordinator.world.InviteCoordinator;
import org.gms.net.server.coordinator.world.InviteCoordinator.InviteType;
import org.gms.util.HexTool;
import org.gms.util.PacketCreator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * v92 学院请求（C2S 0x91），单入口 + 动作码分发：
 * 0x4D int 目标角色 id：邀请学员
 * 0x4E 无载荷：打开学院信息
 * 0x4F int 角色 id：查看指定成员的学院谱系
 * 0x50 无载荷：关闭学院窗口（无需响应）
 * 0x51 int entitlement 序号：使用学院特殊能力
 */
public final class FamilyRequestHandler extends AbstractPacketHandler {
    private static final Logger log = LoggerFactory.getLogger(FamilyRequestHandler.class);

    private static final int ACTION_INVITE = 0x4D;
    private static final int ACTION_OPEN = 0x4E;
    private static final int ACTION_PEDIGREE = 0x4F;
    private static final int ACTION_CLOSE = 0x50;
    private static final int ACTION_USE = 0x51;

    @Override
    public void handlePacket(InPacket p, Client c) {
        if (p.available() < 1) {
            return;
        }
        int action = p.readUnsignedByte();
        if (!GameConfig.getServerBoolean("use_family_system")) {
            log.debug("Family request action=0x{} ignored: family system disabled", Integer.toHexString(action));
            return;
        }
        try {
            switch (action) {
                case ACTION_INVITE -> {
                    if (p.available() >= 4) {
                        handleInvite(c, p.readInt());
                    }
                }
                case ACTION_OPEN -> c.sendPacket(PacketCreator.getFamilyInfo(c.getPlayer().getFamilyEntry()));
                case ACTION_PEDIGREE -> {
                    if (p.available() >= 4) {
                        handlePedigree(c, p.readInt());
                    }
                }
                case ACTION_CLOSE -> {
                    // 客户端关闭学院窗口，无需响应
                }
                case ACTION_USE -> {
                    if (p.available() >= 4) {
                        FamilyUseHandler.handleUse(c, p.readInt(), p);
                    }
                }
                default -> {
                    log.info("DEBUG FAMILY unknown action=0x{} hex={}", Integer.toHexString(action),
                            HexTool.toHexString(p.getBytes()));
                    c.sendPacket(PacketCreator.enableActions());
                }
            }
        } catch (Exception e) {
            log.error("Family request action 0x{} failed", Integer.toHexString(action), e);
            c.sendPacket(PacketCreator.enableActions());
        }
    }

    private static void handleInvite(Client c, int targetId) {
        Character chr = c.getPlayer();
        Character addChr = c.getWorldServer().getPlayerStorage().getCharacterById(targetId);
        if (addChr == null) {
            c.sendPacket(PacketCreator.sendFamilyMessage(65, 0));
            return;
        }
        if (addChr == chr) {
            c.sendPacket(PacketCreator.enableActions());
            return;
        }
        if (addChr.getMap() != chr.getMap() || (addChr.isHidden() && chr.gmLevel() < addChr.gmLevel())) {
            c.sendPacket(PacketCreator.sendFamilyMessage(69, 0));
            return;
        }
        if (addChr.getLevel() <= 10) {
            c.sendPacket(PacketCreator.sendFamilyMessage(77, 0));
            return;
        }
        if (Math.abs(addChr.getLevel() - chr.getLevel()) > 20) {
            c.sendPacket(PacketCreator.sendFamilyMessage(72, 0));
            return;
        }
        if (addChr.getFamily() != null && addChr.getFamily() == chr.getFamily()) {
            c.sendPacket(PacketCreator.enableActions());
            return;
        }
        if (InviteCoordinator.hasInvite(InviteType.FAMILY, addChr.getId())) {
            c.sendPacket(PacketCreator.sendFamilyMessage(73, 0));
            return;
        }
        if (chr.getFamily() != null && addChr.getFamily() != null
                && addChr.getFamily().getTotalGenerations() + chr.getFamily().getTotalGenerations()
                > GameConfig.getServerInt("family_max_generations")) {
            c.sendPacket(PacketCreator.sendFamilyMessage(76, 0));
            return;
        }
        InviteCoordinator.createInvite(InviteType.FAMILY, chr, addChr, addChr.getId());
        addChr.getClient().sendPacket(PacketCreator.sendFamilyInvite(chr.getId(), chr.getName()));
        chr.dropMessage("The invite has been sent.");
        c.sendPacket(PacketCreator.enableActions());
    }

    private static void handlePedigree(Client c, int targetId) {
        Character chr = c.getPlayer();
        FamilyEntry entry = null;
        if (targetId == chr.getId()) {
            entry = chr.getFamilyEntry();
        } else {
            Family family = chr.getFamily();
            if (family != null) {
                entry = family.getEntryByID(targetId);
            }
            if (entry == null) {
                Character target = c.getWorldServer().getPlayerStorage().getCharacterById(targetId);
                if (target != null) {
                    entry = target.getFamilyEntry();
                }
            }
        }
        if (entry != null) {
            c.sendPacket(PacketCreator.showPedigree(entry));
        }
    }
}
