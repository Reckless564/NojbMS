/**
 * @description 示例脚本2-nextLevel实现
 * 注意，所有的输入的nextLevel都是字符串类型的，不一定是数字
 * @author 昨日小睡
 */

const EXCHANGE_ITEM = 2000005;
const MAPLE_LEAF = 4001126;

function start() {
    levelStart();
}

/**
 * @description 如果是sendSelectLevel，那么会根据玩家的选项自动路由到对应的level+selection方法
 */
function levelStart() {
    let text = "用以下物品可兑换 #r#t2000005##k #i2000005# 一瓶\r\n\r\n";
    text += "#L0#1000万金币#l\r\n";
    text += "#L1#1000赞助点券#l\r\n";
    text += "#L2#1万枫叶#l\r\n";
    text += "#L3#兑换码#l\r\n";
    cm.sendSelectLevel(text);
}

function level0() {
    if (cm.getMeso() < 10000000) {
        cm.sendOk("金币不足");
        cm.dispose();
    } else if (!cm.canHold(EXCHANGE_ITEM, 1)) {
        cm.sendOk("背包空间不足");
        cm.dispose();
    } else {
        cm.gainMeso(-10000000);
        successGain(1);
    }
}

function level1() {
    if (cm.getPlayer().getCashShop().getCash(1) < 1000) {
        cm.sendOk("赞助点券不足");
        cm.dispose();
    } else if (!cm.canHold(EXCHANGE_ITEM, 1)) {
        cm.sendOk("背包空间不足");
        cm.dispose();
    } else {
        cm.getPlayer().getCashShop().gainCash(1, -1000);
        successGain(1);
    }
}

/**
 * @description getInputNumberLevel 自定义下一步执行哪个level
 */
function level2() {
    let itemQuantity = cm.getItemQuantity(4001126);
    if (itemQuantity >= 10000) {
        cm.getInputNumberLevel("21", "请输入兑换数量", 1, 1, 999);
    } else {
        cm.sendOk("枫叶不足");
        cm.dispose();
    }
}

/**
 * @description 如果是getInputNumberLevel进来的，会自动把玩家输入的数字传入
 *
 * @param inputNum 玩家输入
 */
function level21(inputNum) {
    let itemQuantity = cm.getItemQuantity(MAPLE_LEAF);
    let cost = inputNum * 10000;
    if (itemQuantity < cost) {
        cm.sendOk("枫叶不足");
        cm.dispose();
    } else if (!cm.canHold(EXCHANGE_ITEM, inputNum)) {
        cm.sendOk("背包空间不足");
        cm.dispose();
    } else {
        cm.gainItem(MAPLE_LEAF, -cost);
        successGain(inputNum);
    }
}

function level3() {
    cm.getInputTextLevel("31", "请输入兑换码");
}

/**
 * @description 如果是getInputTextLevel进来的，会自动把玩家输入的字符串传入
 *
 * @param inputText 玩家输入
 */
function level31(inputText) {
    if ("NojbMS_YYDS" === inputText) {
        if (cm.canHold(EXCHANGE_ITEM, 1)) {
            successGain(1);
        } else {
            cm.sendOk("背包空间不足");
            cm.dispose();
        }
    } else {
        cm.sendOk("兑换码错误");
        cm.dispose();
    }
}

function successGain(quantity) {
    cm.gainItem(EXCHANGE_ITEM, quantity);
    cm.sendOk("兑换成功");
    cm.dispose();
}