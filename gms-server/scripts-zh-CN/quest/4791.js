/* 任务 4791：领取存储的经验（经验存储系统） */
function start(mode, type, selection) {
    qm.sendOk("经验存储系统尚未在本服开放。\r\n\r\n当前等级上限为 210 级；该功能需要服务端支持，暂时无法使用。");
    qm.dispose();
}

function end(mode, type, selection) {
    qm.sendOk("经验存储系统尚未在本服开放。");
    qm.dispose();
}
