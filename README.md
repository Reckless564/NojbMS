本仓库 fork 自 [BeiDouMS/BeiDou-Server](https://github.com/BeiDouMS/BeiDou-Server)，现更名为 NojbMS 继续维护。原项目基于 [Cosmic](https://github.com/P0nk/Cosmic) 的汉化与优化（向上追溯为 HeavenMS/OdinMS），按 AGPL-3.0 要求，原项目版权声明与授权协议全部保留。

# 名称由来
NojbMS 来源于某国内极具影响力的天花板私服的家族【今天不加班】，名称取自「No jia ban MapleStory」，即「不加班冒险岛」。

![NojbMS 名称由来](docs/images/nojb-origin.png)

# 项目简介
NojbMS 是专为 **某国内极具影响力的天花板私服** 客户端打造的私服服务端（MapleStory v92，GMS 协议），包含 Java Spring Boot + Netty 服务端（gms-server）与 Vue 3 管理后台（gms-ui）。

项目目标：**不修改客户端内任何 WZ 内容**，仅通过修复与优化服务端的协议实现、数据与脚本，使服务端与该客户端完美适配。

# 开发进展
开发进度与架构说明见 [CLAUDE.md](CLAUDE.md)。

# gms-server 服务端
- 已实现自动创建数据库，执行初始化sql脚本，只要保证mysql是启动的即可  
- 已开放api端口8686
- 已引入 swagger，默认关闭；需在 `application.yml` 中开启 `springdoc.api-docs.enabled` 与 `springdoc.swagger-ui.enabled`，开启后地址：http://localhost:8686/swagger-ui/index.html
- 接口由版本控制，如：v1 v2 v3。默认的swagger标签为name = ApiConstant.LATEST，默认的RequestMapping为："/" + ApiConstant.LATEST + "/xx"
- 接口如果增加新版本且接口不需要更新，只需要把ApiConstant.LATEST指向新版本即可。如果部分接口不兼容，需要把旧接口的Tag和RequestMapping都改成指定版本，如：ApiConstant.V1。其他的，只需要把ApiConstant.LATEST指向新版本即可。
- 支持多语言，脚本按语言读取不同目录：`scripts`（默认）、`scripts-zh-CN`（中文）；WZ 只有 `wz/` 一层，内容以客户端 WZ 为准
- 不支持MySQL8以下的版本

### 启动配置（环境变量）
服务端启动前需设置以下环境变量，否则无法连接数据库，管理后台也无法登录：
- `DB_PASSWORD`：MySQL 密码
- `JWT_SECRET`：管理后台 JWT 密钥，建议使用 UUID

数据库默认连接 `localhost:3306/nojbms`，账号 `root`。

一键启动脚本会自动加载仓库同级 `runtime\local.env`（不提交到仓库），格式如下：

```ini
DB_PASSWORD=你的数据库密码
JWT_SECRET=你的密钥
```

也可以用系统环境变量提供；独立执行 `java -jar` 时同样需要设置。

## 开发环境
- OpenJDK 21：https://jdk.java.net/archive/
- Intellij IDEA 2023.3及以上：https://www.jetbrains.com/idea/
- MySQL8：https://downloads.mysql.com/archives/community/（免安装管理工具：[NapMysqlTool](https://github.com/SleepNap/NapMysqlTool/releases/latest)）
- Maven：https://maven.apache.org/download.cgi
- git：https://git-scm.com/downloads
- DBeaver：https://dbeaver.io/download/ 或者 Navicat Lite：https://www.navicat.com/en/download/navicat-premium-lite

# gms-ui web端

## 开发环境部署

请根据自身实际情况选择性跳过已完成的步骤

**1 安装 NodeJS v20.15.0 （LTS 版）**

下载地址：https://nodejs.org/dist/v20.15.0/node-v20.15.0-x64.msi

**2 安装 Yarn**

```shell
npm install -g yarn
```

> 如提示npm命令不存在，可能是安装NodeJS时，安装程序配置的环境变量还没有生效，小白请使用重启大法

**3 初始化前端开发环境**

在命令行进入 gms-ui 目录，然后执行命令

```shell
yarn install
```

**4 启动开发环境**

```shell
yarn dev
```

## 备注
web中所有的图片均需要联网获取，感谢 https://maplestory.io 提供给的图片接口！  

# 构建与启动
Windows 下可直接双击仓库根目录的一键脚本：

| 用途 | 一键脚本 |
| --- | --- |
| 编译打包服务端 | `服务端-一键编译打包.bat` |
| 启动 / 关闭服务端 | `服务端-一键启动.bat` / `服务端-一键关闭.bat` |
| 编译打包管理后台 | `服务端ui-一键编译打包.bat` |
| 启动 / 关闭管理后台 | `服务端ui-一键启动.bat` / `服务端ui-一键关闭.bat` |

脚本实际逻辑位于 `scripts/`：`build-server.ps1`、`start-server.ps1`、`stop-server.ps1`、`build-ui.ps1`、`start-ui.ps1`、`stop-ui.ps1`。

服务端脚本默认使用仓库同级 `runtime\` 下的 JDK21、Maven 和 MySQL；目录不存在时会回退到系统 `JAVA_HOME`、`mvn`，以及已在 3306 运行的本机 MySQL。客户端路径通过环境变量 `NOJBMS_CLIENT_EXE` 配置，未配置时一键启动只拉起服务端。

# 客户端
配套客户端为 **某国内极具影响力的天花板私服**，服务端构建产物为 `gms-server/target/NojbMS.jar`。

适配原则：
- **不修改客户端 WZ 资源**（Character.wz、Map.wz、Skill.wz 等保持原版）；
- 以该客户端的实际封包结构与解析行为为准，修复服务端收发协议、字段与数据；
- 客户端可执行文件按原有 NojbMS 启动方式运行，所有适配均在服务端侧完成；
- 商店等列表类数据必须保证条目存在于客户端 WZ：客户端会为每个商品构建 ItemInfo，缺失会抛 `21000003` 并直接断线，服务端加载商店时会自动过滤这类数据。

# 更新记录

## 2026-12-05
- **v92 协议 / 战斗**：修复群攻只命中单个目标、魔法攻击包头偏移、怪物状态 opcode 与 4 组 MobStat 掩码、召唤物攻击、宠物移动、组队邀请结果等封包结构。
- **技能对齐**：轻舞飞扬「目标专精」、恶龙附身、磁石、冥想 / 精神力 / 集中精力（稳如泰山）、玛瑙的祝福、群体治愈冷却等按客户端 `Skill.wz` 描述修正。
- **商店**：打开商店时剔除客户端 WZ 中不存在的商品，修复普通 NPC 商店、任务道具商店、随身商店打开即被踢下线的问题；不再向所有商店统一追加飞镖 / 子弹。
- **毒雾**：持续伤害对全图怪物广播掉血动画与血条。
- **远程攻击**：与怪物贴身时无法进行远程攻击 / 技能（箭雨、箭爆发等范围技能豁免）。
- **帮助 NPC（9900001）**：新增任务道具商店（9900002）与随身商店（9900003）。
- **其他**：指令列表分页显示，修复 v92 客户端打开指令列表时闪退。

# 致谢
## 服务端源码支持
- [Cosmic](https://github.com/P0nk/Cosmic)
- [HeavenMS](https://github.com/ronancpl/HeavenMS)
- [BeiDouMS/BeiDou-Server](https://github.com/BeiDouMS/BeiDou-Server)

## 服务端数据补全支持
- [MapleHelper 枫叶助手](https://maplehelper.9art.world/)（作者 Hypoxa，第九艺术团队）
- [Hidden Street - Pre Big Bang](https://bbb.hidden-street.net/)
