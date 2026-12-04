/*
脚本：43级枫叶武器
备注：NojbMS开发组
 */

var weapons = [
	{id: 1302030, name: "枫叶剑", job: "全职业"},
	{id: 1412011, name: "枫叶斧", job: "战士"},
	{id: 1422014, name: "枫叶锤", job: "战士"},
	{id: 1432012, name: "枫叶枪", job: "战士"},
	{id: 1442024, name: "枫叶矛", job: "战士"},
	{id: 1382012, name: "枫叶杖", job: "法师"},
	{id: 1452022, name: "枫叶弓", job: "弓箭手"},
	{id: 1462019, name: "枫叶弩", job: "弓箭手"},
	{id: 1332025, name: "枫叶刃", job: "飞侠"},
	{id: 1472032, name: "枫叶拳", job: "飞侠"},
	{id: 1482021, name: "枫叶暴风爪", job: "海盗"},
	{id: 1492021, name: "枫叶暴风手枪", job: "海盗"}
];

var status = -1;

function start() {
	status = -1;
	action(1, 0, 0);
}

function action(mode, type, selection) {
	if (mode === -1) {
		cm.dispose();
		return;
	}

	if (mode === 1) {
		status++;
	} else {
		status--;
	}

	if (status === 0) {
		var text = "#e43级枫叶武器#n\r\n\r\n请选择要领取的武器：\r\n";
		for (var i = 0; i < weapons.length; i++) {
			text += "#L" + i + "#" + weapons[i].name + "（" + weapons[i].job + "）#l\r\n";
		}
		cm.sendSimple(text);
	} else if (status === 1) {
		var weapon = weapons[selection];
		cm.gainItem(weapon.id, 1);
		cm.sendOk("已领取：#b" + weapon.name + "#k ×1");
		cm.dispose();
	} else {
		cm.dispose();
	}
}
