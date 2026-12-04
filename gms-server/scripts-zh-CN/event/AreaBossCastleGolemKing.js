/*
 -- NojbMS 事件脚本 --------------------------------------------------------------------------------
 城堡石头人王 刷新器
 说明：该 BOSS 在服务端地图中没有 life 生成点，也没有刷新事件，导致永远不出现；
      此脚本按野外 BOSS 机制在服务器启动时生成，并在被击杀后按间隔重新出现。
 **/

const Point = Java.type('java.awt.Point');
const LifeFactory = Java.type('org.gms.server.life.LifeFactory');
const PacketCreator = Java.type('org.gms.util.PacketCreator');
const LoggerFactory = Java.type('org.slf4j.LoggerFactory');
var log = null;
var channel = null;
var isinit = false;

var MapID = 211080300;
var BossID = 8211004;
var BossName = "城堡石头人王";
/**刷新时间，分钟;  Generation time in minutes*/
var BossTime = 120;
var BossNotice = "城墙尽头传来巨石摩擦的轰鸣，城堡石头人王出现了";

const methodName = "start";

function init() {
    em.setProperty("bossMobId", BossID);
    em.setProperty("bossMapId", MapID);
    channel = em.getChannelServer().getId();
    log = LoggerFactory.getLogger(em.getName());
    scheduleNew();
}

function scheduleNew() {
    setupTask = em.schedule(methodName, 0);
}

function cancelSchedule() {
    if (setupTask != null) {
        setupTask.cancel(true);
    }
}

function start() {
    var map = em.getChannelServer().getMapFactory().getMap(MapID);
    var Timer = em.getBossTime(BossTime * 60 * 1000);

    if (map.getMonsterById(BossID) != null) {
        em.schedule(methodName, Timer);
        return;
    }
    const BossObj = LifeFactory.getMonster(BossID);
    if (BossObj == null) {
        log.error(`[事件脚本-野外BOSS] ${em.getName()} 无法加载怪物 ${BossID}，跳过本次刷新`);
        em.schedule(methodName, Timer);
        return;
    }
    var portal = map.getPortal("sp");
    var point = portal == null ? new Point(0, 0) : portal.getPosition();
    BossName = BossObj.getName() || BossName;
    try {
        map.spawnMonsterOnGroundBelow(BossObj, point);
        if (isinit) {
            log.info(`[事件脚本-野外BOSS] ${em.getName()} 已在频道 ${channel} 的 ${map.getMapName()}(${MapID}) ${point.x} , ${point.y}) 生成 ${BossName}(${BossID})，检测间隔：${Timer / 60 / 1000} 分钟`);
        } else {
            isinit = true;
        }
    } catch (e) {
        console.error(`[事件脚本-野外BOSS] ${em.getName()} 在频道 ${channel} 的 ${map.getMapName()}(${MapID}) ${point.x} , ${point.y}) 生成 ${BossName}(${BossID}) 时出错`, e);
    }
    map.broadcastMessage(PacketCreator.serverNotice(6, `[野外BOSS] ${BossName}  ${BossNotice}`));

    em.schedule(methodName, Timer);
}

// ---------- FILLER FUNCTIONS ----------

function dispose() {}

function setup(eim, leaderid) {}

function monsterValue(eim, mobid) {return 0;}

function disbandParty(eim, player) {}

function playerDisconnected(eim, player) {}

function playerEntry(eim, player) {}

function monsterKilled(mob, eim) {}

function scheduledTimeout(eim) {}

function afterSetup(eim) {}

function changedLeader(eim, leader) {}

function playerExit(eim, player) {}

function leftParty(eim, player) {}

function clearPQ(eim) {}

function allMonstersDead(eim) {}

function playerUnregistered(eim, player) {}