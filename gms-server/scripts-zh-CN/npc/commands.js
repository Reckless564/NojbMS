/* @Author Ronan
 * @Author Vcoc
        Name: Steward
        Map(s): Foyer
        Info: Commands
        Script: commands.js
*/

var status;

var common_heading = "@";
var staff_heading = "!";

// var levels = ["Common", "Donator", "JrGM", "GM", "SuperGM", "Developer", "Admin"];
var levels = ["通用", "贡献者", "小GM", "GM", "大GM", "开发者", "超级管理员"];
var commands;

// 指令列表较长，必须分页；同时 v92 客户端只会在 AskMenu(5) 类型对话中解析 #L...#l 选项，
// 把 #L 选项放进 Say(0) 对话会直接崩溃（无错误码弹窗），因此分页统一用 cm.sendSimple 发送。
// 每页控制在 700 字节以内，避免对话文本过长导致解码越界（error 38）。
var PAGE_MAX_BYTES = 700;
var NAV_PREV = 1001;
var NAV_NEXT = 1000;

var levelSel = 0;
var page = 0;

function writeHeavenMSCommands() {
    const CommandsExecutor = Java.type('org.gms.client.command.CommandsExecutor');
    commands = CommandsExecutor.getInstance().getCommandsNameDesc();
}

function byteLen(str) {
    var n = 0;
    for (var i = 0; i < str.length; i++) {
        n += (str.charCodeAt(i) < 128) ? 1 : 2;
    }
    return n;
}

function buildPages() {
    var lvComm = commands.get(levelSel).getLeft();
    var lvDesc = commands.get(levelSel).getRight();
    var lvHead = (levelSel < 2) ? common_heading : staff_heading;

    var pages = [];
    var cur = "";
    for (var i = 0; i < lvComm.size(); i++) {
        var line = "  #L" + i + "# " + lvHead + lvComm.get(i) + " - " + lvDesc.get(i) + "#l\r\n";
        if (byteLen(line) > PAGE_MAX_BYTES - 80) {
            line = "  #L" + i + "# " + lvHead + lvComm.get(i) + " - ...#l\r\n";
        }
        if (cur.length > 0 && byteLen(cur + line) > PAGE_MAX_BYTES) {
            pages.push(cur);
            cur = line;
        } else {
            cur += line;
        }
    }
    pages.push(cur);
    return pages;
}

function sendPage() {
    var pages = buildPages();
    if (page < 0) {
        page = 0;
    } else if (page >= pages.length) {
        page = pages.length - 1;
    }

    var sendStr = "该选项可用指令 #b" + levels[levelSel] + "#k (第 " + (page + 1) + "/" + pages.length + " 页):\r\n\r\n";
    sendStr += pages[page];
    if (pages.length > 1) {
        sendStr += "\r\n";
        if (page > 0) {
            sendStr += "  #L" + NAV_PREV + "# << 上一页#l\r\n";
        }
        if (page < pages.length - 1) {
            sendStr += "  #L" + NAV_NEXT + "# 下一页 >>#l\r\n";
        }
    }
    cm.sendSimple(sendStr);
}

function start() {
    status = -1;
    writeHeavenMSCommands();
    action(1, 0, 0);
}

function action(mode, type, selection) {
    if (mode == -1) {
        cm.dispose();
        return;
    }
    if (mode == 0 && type > 0) {
        cm.dispose();
        return;
    }
    if (mode == 1) {
        status++;
    } else {
        status--;
    }

    if (status <= 0) {
        var sendStr = "可使用的指令：\r\n\r\n#b";
        var maxLv = Math.min(cm.getPlayer().gmLevel(), levels.length - 1);
        for (var i = 0; i <= maxLv; i++) {
            sendStr += "#L" + i + "#" + levels[i] + "#l\r\n";
        }
        cm.sendSimple(sendStr);
    } else if (status == 1) {
        levelSel = selection;
        if (levelSel < 0) {
            levelSel = 0;
        } else if (levelSel >= levels.length) {
            levelSel = levels.length - 1;
        }
        page = 0;
        sendPage();
    } else {
        if (selection == NAV_NEXT) {
            page++;
            sendPage();
        } else if (selection == NAV_PREV) {
            page--;
            sendPage();
        } else {
            cm.dispose();
        }
    }
}
