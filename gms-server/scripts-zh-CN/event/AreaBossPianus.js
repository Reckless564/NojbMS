/*
 -- NojbMS 事件脚本 --------------------------------------------------------------------------------
 鱼王（皮亚奴斯·右）刷新器
 说明：原服务端 230040420 地图的 life 为空，鱼王没有生成点，导致该 BOSS 永远不出现；
      此脚本按野外 BOSS 机制在服务器启动时生成，并在被击杀后按间隔重新出现。
 **/

const Point = Java.type('java.awt.Point');
const LifeFactory = Java.type('org.gms.server.life.LifeFactory');
const PacketCreator = Java.type('org.gms.util.PacketCreator');
const LoggerFactory = Java.type('org.slf4j.LoggerFactory');
var log = null;
var channel = null;
var isinit = false;

var MapID = 230040420;
var BossID = 8510000;
var BossName = "皮亚奴斯";
/**刷新时间，分钟;  Generation time in minutes*/
var BossTime = 120;
/**右侧鱼王刷新点（地图主平台 y=138）*/
var point = new Point(568, 133);
var BossNotice = "海底深处传来低沉的咆哮，鱼王皮亚奴斯在洞穴右侧现身了";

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
