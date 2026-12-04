/*
脚本：维泽特帽子
备注：NojbMS开发组
说明：发放全属性 999 的维泽特帽（1002140）
 */

var ITEM_ID = 1002140;
var STAT_VALUE = 999;

var status = -1;

function start() {
	status = -1;
	action(1, 0, 0);
}

function action(mode, type, selection) {
	if (mode !== 1) {
		cm.dispose();
		return;
	}

	status++;

	if (status === 0) {
		cm.sendYesNo("要领取 #b#t" + ITEM_ID + "##k 吗？\r\n\r\nSTR/DEX/INT/LUK、攻击、防御、HP/MP 等全部属性 #r999#k。");
	} else if (status === 1) {
		if (!cm.canHold(ITEM_ID)) {
			cm.sendOk("装备栏空间不足，请先清理背包。");
		} else if (giveStatHat()) {
			cm.sendOk("已领取：#b#t" + ITEM_ID + "##k ×1\r\n全部属性 #r999#k。");
		}
		cm.dispose();
	} else {
		cm.dispose();
	}
}

function giveStatHat() {
	var ItemInformationProvider = Java.type('org.gms.server.ItemInformationProvider');
	var equip = ItemInformationProvider.getInstance().getEquipById(ITEM_ID);
	if (equip == null) {
		cm.sendOk("道具不存在，请联系管理员。");
		return false;
	}

	equip.setStr(STAT_VALUE);
	equip.setDex(STAT_VALUE);
	equip.setInt(STAT_VALUE);
	equip.setLuk(STAT_VALUE);
	equip.setHp(STAT_VALUE);
	equip.setMp(STAT_VALUE);
	equip.setWatk(STAT_VALUE);
	equip.setMatk(STAT_VALUE);
	equip.setWdef(STAT_VALUE);
	equip.setMdef(STAT_VALUE);
	equip.setAcc(STAT_VALUE);
	equip.setAvoid(STAT_VALUE);
	equip.setSpeed(STAT_VALUE);
	equip.setJump(STAT_VALUE);

	cm.gainEquip(equip);
	return true;
}
