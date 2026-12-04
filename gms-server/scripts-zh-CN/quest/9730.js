/*
 * 任务 9730：欺骗骗子?
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;
var texts = ["你不是人类吗？怎么会跑到这里来？你到底是来做什么？\\r\\n#L0##b你就是那个想要攻击人类村庄的家伙吧？我不会饶过你的！\\r\\n#L1#因为我想要助你一臂之力！\\r\\n#L2#其实...我...喜欢你！我是来跟你告白的！", "你想帮我？我完全无法相信你所说的话！看你一脸心机重的样子...\\r\\n#L0##b怎么可能！你看我纯真无邪的这双眼睛(眼睛闪亮亮)\\r\\n#L1#你说谁心机重啊！你才心机重~\\r\\n#L2#哦...其实很多人都这样说我...", "嗯...虽然我还是无法信任你，但就让我听听你说些什么话吧！\\r\\n#L0##b我听说...你需要可以变身成为人类的秘药，所以我帮你把东西找来了！\\r\\n#L1#其实...我是看怪物竟然能说话，感觉很新鲜所以才跑来跟你说话~\\r\\n#L2#我绝对不会容许你变身成为人类！", "哈哈！你说你拿到变身秘药...想要送给我啊？真的太感谢你了...你以为我会这样说吗？我凭什么相信那就是变身秘药？若你其实是想要陷害我呢？\\r\\n#L0##b哼！本来还想要卖药给你的，竟然被你识破了！没办法了...红水只要100冒险币，如何？要不要买？\\r\\n#L1#噗...你是怎么知道的？其实这是阻止你变身成为人类的变身花瓣！\\r\\n#L2#其实...我也是怪物！就靠这些药才变身成为人类的模样呢！所以我才希望你服下这些之后，可以成功变身。", "你说你也是怪物？难怪...我就觉得你的眼神不太一样！好！我就相信你吧！感谢你~"];

function end(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.dispose();
        return;
    }
    status++;
    if (status < 5) {
        qm.sendNext(texts[status]);
    } else {
        qm.forceCompleteQuest();
        qm.sendOk("#e欺骗骗子?#n\r\n\r\n辛苦了。");
        qm.dispose();
    }
}

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.dispose();
        return;
    }
    status++;
    if (status == 0) {
        qm.sendAcceptDecline("接取任务后将补发以下任务道具：\r\n· 道具 4031583 x10\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(4031583, 10); // quest-item-fix
        qm.sendOk("任务已开始，所需任务道具已放入背包。");
        qm.dispose();
    }
}
