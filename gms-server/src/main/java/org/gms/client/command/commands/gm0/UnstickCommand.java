package org.gms.client.command.commands.gm0;

import org.gms.client.Character;
import org.gms.client.Client;
import org.gms.client.command.Command;
import org.gms.util.I18nUtil;

/**
 * 解卡：重置所有可能导致角色卡死的服务端状态（换图标志、传送标志、移动入口、
 * 残留交互、动作状态），必要时补发 Wings 换图握手与“可行动”指令。
 * 全程不改变角色所在位置。
 */
public class UnstickCommand extends Command {
    {
        setDescription(I18nUtil.getMessage("UnstickCommand.message1"));
    }

    @Override
    public void execute(Client c, String[] params) {
        Character player = c.getPlayer();
        player.resetStuckState();
        player.dropMessage(5, I18nUtil.getMessage("UnstickCommand.message2"));
    }
}
