# Tactical Team AutoJS 实机验收记录

## 2026-12-24 · 战术手册、首次对白与进度树

NeoForge 1.21.1 / JDK 21，最终 `clean build verifyHotDebug` 通过，112 项单测通过，主包 1220713 B。AutoJS 1.0.2 独立 Rhino，28641，`status` 确认 client 和集成服 server。两个新建单人生存平坦世界 `tt-guide-test-2412a/b`，均启用后台模式，入世界前后和关闭界面后检查鼠标未抓取、GLFW NORMAL、静音、不因失焦暂停。

- 首轮 client 用 `KeyMapping.click(mc.options.keyUse.getKey())` 开平板，读取 `getLinkedDocument()`、点击 DOM。顶栏及专题入口能跳到初次组队、地图、协作、指令和无人机章节，Esc 返回原页。切换中文后检查手册、对白开关及 `Screen.getTooltipFromItem`，无人机显示 120 秒、48 格、标准侦察，两个物品提示均带当前键位。重新打开、解绑再编入不重复首次对白。L 键打开原版进度树。107 次调用中 1 次在重载后界面出现前提前读 DOM，待界面出现后重试成功。首轮发现英文长对白截断，修改换行后重新构建、重启复验。
- 最终轮 server 用 `item replace` 和新建真实 EntityMaid「Mira」作为夹具。开平板、建队、点击编入后分别出现本人和 Mira 的对白，854×480 截图确认两行完整；调用 `screen.mouseMoved` 后等待 750 ms 检查灰色页签和 1 级支援按钮的自绘提示，支援旁 ! 直达 Support & rescue。V 标记，TeamWire `go` 后状态为 arrived；区域发现返回 ok；分配后 B 就绪，`pulse` 返回 ok。对测试女仆施加游戏内伤害进入倒地，玩家完成 `rescue`，再用无人机放飞召回。server `getOrStartProgress(...).isDone()` 依次读到 root、tablet、open、team、bind、arrive、mark、pulse、support、rescue、drone、flight 全部 12 项完成。最终轮 `isError=false`、`ok=true`，diagnostics 仅后台模式信息。
- 未测多人、专服、实体键鼠、纯手工合成和其他分辨率。使用原版配方书解锁提示，未替换原版进度 UI。两次均 `mc.stop()` 正常退出。

## 2026-12-24 · 战术平板物品入口

NeoForge 1.21.1 / JDK 21，`clean build verifyHotDebug` 通过，111 项单测通过。AutoJS 1.0.2 独立 Rhino，28641，`status` 确认 client 和单人集成服 server，新建生存世界 `acceptance-tablet-item-2412a`。入世界前后 `AutoJS.background(true)`，鼠标未抓取、GLFW NORMAL、静音、失焦不暂停。100 次 status / eval_js 回读 `isError=false`、`ok=true`，diagnostics 仅后台模式信息。

- client `mc.options.keyMappings` 仅 6 项归队按键；`keyboardHandler.keyPress` 模拟 H，空手和手持平板均不打开，已开队册也不关闭。server `item replace` 给平板，client `KeyMapping.click(mc.options.keyUse.getKey())` 打开 Roster，DOM `cmd0.click()` 后 server `Snapshot.build(p)` 回读队伍 ID 非空，Esc 关闭，重新使用进入 Field map。旁观持平板使用显示只读提示。
- 主手无人机、副手平板，`keyShift.setDown(true)` 后使用，未起飞，`bench` 进入 DroneBench，Esc 返回地图，`flight` 放飞，使用键召回。无平板也可放飞和召回。首次脚本将空界面解码后的 None 与字符串比较，另有标记探针漏调 `Markers.describe`、重复点返回 `duplicate`；修正读数并换方向后，V 返回 `mark/ok`，两端均 2 个标记，召回后 `DroneView.camera()` 为空。未测物理按键、手工合成、多人或专服。以下 H 键记录均属历史版本。

## 2026-12-24 · tt-field-test-24（战术终端视觉改版）

NeoForge 1.21.1，JDK 21，`clean build verifyHotDebug`，111 个测试通过。AutoJS 1.0.2，独立 Rhino，28641，`status` 确认 client 和集成服 server。单客户端 854×480，两次启动均开启 `AutoJS.background(true)`，入世界前后检查未抓取、GLFW NORMAL、静音且不因失焦暂停。以下 eval_js 结果 isError=false、ok=true，diagnostics 仅后台模式信息。[实机截图](field-ui.jpg)

- server 在隔离平地世界生成两名女仆，`tame` 后命名 Mira、Yuki，用 `fill` 铺木板及水面；client `TeamWire.send` 建队、编入和分组。中文、英文卡片可见玩家与两个不同的实际模型，滚动裁剪正常。`Screen.mouseClicked` 脚本未触发页签，改用 Apricity `Element.click()` 检查控件事件，不代表系统鼠标测试。
- client 轮盘模拟右扇区 `mouseMoved`，中央显示「守护」，人数 2。server 降低 Mira 生命并调用 `Comms.say`，client 回读「Mira / 晨星组」及「保持队形，准备出发。」。切换隐藏及恢复，小队文档 0→1，退出后 0。顶栏进入整备并返回，使用键放飞、召回，飞行文档 1→0，截取展开与折叠的操作提示。
- 调整模型取景、设置页间距后重新构建并重启，选中 Mira，检查角色卡角标、手持物、HUD 预览。设置内容高 294.1，容器高 310；共享地图比例 8→16→32→8 m，实测地表与方向箭头可见。未验证多人同步、第三方特殊模型、干扰或热成像。

## 2026-12-24 · tt-hud-outline-24（去除 HUD 文字底板）

NeoForge 1.21.1，JDK 21，`clean build verifyHotDebug`，110 项测试通过。AutoJS 1.0.2 独立 Rhino，28641，`status` 确认 client / 集成服 server，854×480。入世界前后 `AutoJS.background(true)`，鼠标未抓取、GLFW NORMAL、静音、失焦不暂停。首轮脚本直接引用 `Java.loadClass` 丢失接收者，改用函数调用后通过；下列检查 isError=false、ok=true，diagnostics 无异常。

- client 建队后用 `TeamWire.state().merge` 临时注入名单、倒地、标记、观察及字幕样例，检查实际绘制，不代表多人同步测试。「保持队形」的 `getBoundingClientRect()` 仍为 (436,384.8)–(524,418)。
- server `item replace` 给予无人机，client `KeyMapping.click` 触发使用键。飞行、隐藏、恢复、资源重载、召回时飞行文档数 1→0→1→1→0；重载后旧文档仍在使用，退出世界后小队及飞行文档均为 0。未覆盖锁敌及干扰告警。
- `mc.setScreen(new CommandWheel())` 检查提示。修改资源后 `reloadResourcePacks()` 仍读到旧布局，重新构建并重启后 `#hint` 顶部/底部为 44/68，不再覆盖经验条。[实机图](hud-outline.jpg)依次为小队、轮盘上部、飞行。

## 2026-12-23 · tt-hud-vanilla（平板不干预原版 HUD）

NeoForge 1.21.1 / Temurin 21，`clean build verifyHotDebug` 通过，110 项单测无失败、错误或跳过。AutoJS 1.0.2 独立 Rhino，端口 28641，`status` 确认 client 和进入隔离世界后的 server；首条 client eval 均启用 `AutoJS.background(true)`，鼠标未抓取、GLFW NORMAL、静音、不因失焦暂停。eval 均 ok，无 isError 或异常 diagnostics。

server 用 `Comms.say` 发「保持队形」，client 在空手、主手平板平视、低头 19° 和 52° 读取 `#caption.getBoundingClientRect()`，四次均为 (436,384.8)–(524,418)，位于 960×540 设计视口下方居中。主手切入时原版物品名可短暂与字幕重叠。截图确认准星、生命值、饥饿值、快捷栏在读图和右键抬起时仍可见，随后进入共享地图。恢复英文并退出。单客户端 854×480，[实机图](tablet-hud.jpg)。

## 2026-12-23 · tt-hud-focus（动态 HUD，以下原版图层淡出与字幕上移行为已撤回）

NeoForge 1.21.1 / Temurin 21，`clean build verifyHotDebug` 成功，110 项单测，0 错误、失败或跳过。AutoJS 1.0.2 独立 Rhino 28641；`status` 确认 client、入世界后双 side，首条 client eval 均 `AutoJS.background(true)`，鼠标未抓取、GLFW NORMAL、静音、不因失焦暂停。eval 均 ok，无 isError 或异常 diagnostics。单人隔离世界 `tt-hud-focus`，854×480，原 HUD 模式 full，未装载具。

- server `item replace` 给平板，H 创建队伍后 `RosterActions.apply` 编入 Mira、Yuki。client `setXRot` 在 0°、19°、50°、0° 观察 `#points` 不透明度 1→0.54→0→1；常态名单为空，准星附近显示 `Mira · 7m`，移开后 `◇◇`。切物品和资源重载后恢复，平板窗口打开后小队文档数为 0。
- server `setHealth(12)`、`Comms.say`，读图时顶部显示受伤和通信，字幕 opacity 1→0.63→0，3 秒后无残留。`hurt` 触发倒地，HUD 显示 20s 和救援进度，右键打开平板显示待救援 1，`Downed.revive` 后清除。玩家生命 4/20 时保留血条。恢复英文、生命值并正常退出。未验证多人、载具、其他分辨率或第三方 HUD。

## 2026-12-23 · tt-pitch-01（手持平板俯仰）

NeoForge 1.21.1 / JDK 21，`clean build verifyHotDebug` 通过，108 tests，0 失败或跳过。AutoJS 1.0.2 独立 Rhino，端口 28641；`status` 确认 client 和入世界后的 server，首条 client eval 均 `AutoJS.background(true)`，鼠标未抓取、GLFW NORMAL、静音、失焦不暂停。所有 eval 均 ok，无 isError 或异常 diagnostics。

单人隔离世界 `tt-pitch-01`，server 用 `item replace` 放置平板及副手火把，client 通过 `setXRot` 观察双手 −30°、0°、27°、55°、90° 和单手 0°、27°、60°：平视和上望时机身在下缘，向下看逐步转正，55° 与 90° 的双手姿态一致。切中文、编入两名女仆，连续低头、抬头、再低头，回到 12° 后调用 `KeyMapping.click(mc.options.keyUse.getKey())`，断言标题为「共享地图」。已恢复英文并正常退出。实机窗口 854×480，其他宽高比仅做姿态单测。下方早期手持预览不代表本次俯仰曲线。

## 2026-12-23 · tablet-record（标题统一与实机录制）

NeoForge 1.21.1，JDK 21，`clean build verifyHotDebug` 107 tests 全部通过。AutoJS 1.0.2 独立 Rhino，28641，`status` 确认 client / 集成服 server，入世界前后 `AutoJS.background(true)`，鼠标未抓取、GLFW NORMAL、静音、失焦不暂停。试录 `tt-tablet-record` 的缓冲区写入探针失败，改用 STB 写帧成功，客户端后因运行超时退出。正式录制使用新世界 `tt-tablet-record2`，建队页初次读取过早，待控件加载后重试成功。server 设置场景和两名在编女仆；client 触发 V、`KeyMapping.click(mc.options.keyUse.getKey())`、地图比例、分配与页签切换。正式采集 820 帧，无 isError，ok=true，无异常 diagnostics；退出前恢复英文。成片 854×480，30 fps，714 帧可解码。手持和窗口均显示「战术平板」。下方[四帧预览](tablet-lift.jpg)已更新为此次录制画面。

## 2026-12-23 · tablet-lift（第一人称仪表盘与抬起）

NeoForge 1.21.1 / JDK 21，最终 `clean build verifyHotDebug` 通过，107 项测试，0 失败、错误或跳过。AutoJS 1.0.2 端口 28641，独立 Rhino；`status` 确认入世界前 client、入世界后 client/server。两次均新建隔离世界，首条 client eval 为 `AutoJS.background(true)`，鼠标未抓取，GLFW 212993、静音、失焦不暂停。第二次启动时端点就绪前连接被拒，随后重试成功。执行的 eval 均 ok、无 isError 或异常 diagnostics。未改窗口、EULA 或旧存档。

- 初版 `tt-tablet-lift`：单手、副手、双手和低头截图；发现平视时原版血条压住底栏，调整握持位置后重建。最终 `tt-tablet-lift2`：server 通过 `item replace` 给平板，client `mc.gameMode.useItem(p,hand.MAIN_HAND)` 返回 CONSUME，中途改选快捷栏，超过 650 ms 仍无界面；切回后 `KeyMapping.click(mc.options.keyUse.getKey())` 约 200 ms 尚无界面，随后打开无队编成。
- server 设置水面、栈道等地表并编入 Mira、Yuki，client 重载为中文，V 标点。使用键触发时 `Util.getMillis()` 107653，107883 和 108053 截图仍为手持过渡，108567 已为 TeamBookScreen，标题断言为「共享地图」。[四帧实机图](tablet-lift.jpg)。副手火把、`setMainArm(LEFT)` 验证持握侧镜像；恢复 RIGHT 和英文后正常退出。仅 854×480 单人集成服、游戏内回调与截图，非物理鼠标、逐帧时长或多人验证。

## 2026-12-23 · tablet-keys（快捷键收拢）

NeoForge 1.21.1，JDK 21，`clean build verifyHotDebug` 通过，105 tests，0 失败或跳过。AutoJS 1.0.2 / Rhino 28641，`status` 进世界前 client、进入隔离世界 `tt-tablet-keys` 后 client 和 server。首条 client eval 均开启 `AutoJS.background(true)`，鼠标未抓取、GLFW 212993、静音、失焦不暂停。有效 eval 均 ok，无 isError 或异常 diagnostics。

- client：过滤 `mc.options.keyMappings` 的 `key.tacticalteam.`，断言 7 项，回读 G、V、B、H、]、N、X。server 给无人机，客户端选中后通过 `keyboardHandler.keyPress` 依次触发 J、[、U、Z，无界面、无飞行，H 打开平板。无队点击 `hudMode` 三次，常显→精简→隐藏→常显；`bench` 打开整备并返回同一平板。
- 建队后点击 `flight`，`DroneView.camera()` 回读实体 30，N 切换夜视，飞行 HUD 显示原版使用键召回。H 打开平板点击 Recall 后镜头为空，按钮 Cooldown，冷却后恢复放飞。切中文、编入两名女仆、V 建标、分配至 Mira，协作页显示等待确认；[四页截图](tablet-overview.jpg)。恢复英文并正常退出。未装载具，未测车内实际岗位、多人和专服。

## 2026-12-23 · tablet-01（战术平板）

NeoForge 1.21.1 / 21.1.234，Temurin 21，`clean build verifyHotDebug` 成功，105 项单测通过，含投影和三档比例测试。AutoJS 1.0.2，28641 独立 Rhino，单客户端集成服，新建隔离平坦世界 `tt-tablet-01`，未装载具。原窗口 854×480，[四页实机截图](tablet-overview.jpg)。

- `status` 确认进世界前 client、之后双 side。`AutoJS.background(true)`，入世界前后、关界面和整备返回时检查 `isMouseGrabbed=false`、GLFW `212993`（NORMAL）、音量 0、`pauseOnLostFocus=false`。80 次调用含 2 次 status，78 次 eval 中 75 次成功（无 isError、ok=true，diagnostics 为空或后台提示）；3 次探针错误为未绑定 Java.loadClass、音量 set 参数不匹配、手持初始书时读取空界面，均已纠正重测。
- server：`RecipeManager.byKey(...).value()` 的 `matches` 与 `assemble` 对 3×3 配方返回 true、`1 tacticalteam:tactical_tablet`。client：选中平板后 `mc.gameMode.useItem(mc.player, MAIN_HAND)` 返回 SUCCESS；无队显示建队，点击创建后重开直达地图。DOM `scale.click()` 三次断言 8→16→32→8。`keyboardHandler.keyPress` 触发 V 建立草方块点位，地图回读 `+◆1`、1/16；点分配后协作页出现 `草方块 · Yuki · 等待确认`，30 s。两名测试女仆中仅 Yuki 编入，另一名超距拒绝。
- 主手无人机时 H 打开编成，设置页点击 `bench` 进入 DroneBench，`onClose()` 后回到同一个 TeamBookScreen 的设置页。`setSelected` 和 `reloadResourcePacks` 验证中英文切换，恢复 en_us。切旁观后地图显示只读且无 `cmd0`。正常 `mc.stop()`。未测多人、专服、载具岗位和全量分辨率；非物理鼠标操作。

## 2026-12-22 · drone-apricity（机载 HUD 与整备界面）

NeoForge 21.1.234 / JDK 21，`clean build verifyHotDebug` 成功，103 项测试通过。AutoJS 1.0.2，28641 独立 Rhino，单客户端集成服新世界 `acceptance-flight-aui-01`，未装载具。进世界前后启用后台模式并核验鼠标与 GLFW NORMAL，原始 854×480 截图在 `acceptance-runs/drone-apricity/`。有效 eval 的 `isError=false, ok=true`，无异常诊断。

- client 中文资源加载后触发 U，按 960×540 fit 映射 `mc.screen.mouseClicked` 到升级与选装行。`getLinkedDocument().getElementById("bench").getContext("2d").getFont()` 返回 `bold 15px Microsoft YaHei`，`java.awt.Font` 实际族名为微软雅黑。server `DroneKit.read(p.getMainHandItem())` 返回 bits=3188310。U 与点击底部返回均关闭菜单。
- Z 放飞，模拟跳跃上升，实体 776 在 (-3.5,72.66,-1.25) 回读 3 个目标。X/B/X 使 `TeamWire.state()` 的同步槽位进入 ready，发令后为 fired。N 切换夜视与白热，滚轮切换 2 倍。F1 隐藏后再恢复，client `mc.reloadResourcePacks()` 后再次截图确认 HUD 与目标仍在，红石块上放避雷针后 `alert()` 为 -10 并出现干扰提示。Z 回收，机载 HUD 消失、原版栏和归队提示恢复，玩家仍在 (-3.5,64,-2.5)。未覆盖其他分辨率、无微软雅黑系统和多人环境。

## 2026-12-22 · drone-02（战役式侦察与载荷）

NeoForge 21.1.234 / JDK 21，`clean build verifyHotDebug` 成功，103 项测试、零失败/错误/跳过。AutoJS 1.0.2，独立 Rhino，28641 单客户端与集成服，不装载具模组。`acceptance-drone-02` 初拍，调整白热阈值、雷达与仪表后在新普通世界 `acceptance-drone-03` 复测。下列为 `eval_js` 的有效脚本操作与回读摘要，均 `isError=false, ok=true`，仅后台模式有预期诊断。截图目录 `acceptance-runs/drone-02/`，`Screenshot.takeScreenshot(mc.getMainRenderTarget())`，854×480，未更改窗口和分辨率。

- client 使用 `AutoJS.background(true)`，进世界前后检查鼠标未捕获、GLFW NORMAL；中文资源加载后按 U，`mc.screen.mouseClicked` 选择机体升级及 EMP，server `DroneKit.read(p.getMainHandItem())` 返回 bits=3188310。图 01。刷新的过渡帧未采用。
- server 在测试世界摆设营地、掠夺者；client 右键放飞、跳跃上升，实体 798 在 (-3.5,72.66,-1.25) 识别 3 个目标，N 切换夜视及白热，向 `DroneView.scroll` 传入 `MouseScrollingEvent` 验证 2 倍变焦。图 02–05。初拍热源只在部分受光面高亮，已修正后重拍。
- server 设 (0,66,4) 红石块和上方避雷针，client `d.alert()`=-5，图 06；攻击键释放 EMP 后 `d==null` 且物品进入冷却。为在 30 秒内验证停机，server 清掉该次物品冷却，干扰装置保留，Z 重新起飞实体 800，alert=0，再按 Z 成功回收。
- 首轮测试的出生点偏移，后续本地识别仍在但旧队伍标记过期时 X 未分配，未算通过。待标记清空后固定玩家 (-3.5,64,-2.5)，Z 放飞实体 802，回读三条新标记；client 准星瞄准对应 UUID 的掠夺者，按 X / B / X，`TeamWire.state()` 的 signals.status 从 wait 到 ready，signalPhase=fired，result=ok。图 07。X 依赖有效共享标记，不是每个本地指示都可分配。
- 各载荷间重置测试物品冷却。声响触发后机体保留，waitTicks=94（未测实际寻路）。闪光令测试僵尸减速、虚弱各剩 89 tick；爆破后生命 20 → 8.602。首次医疗未救起目标；重新清空镜头至目标间方块并等待后，绑定女仆 841，在倒地状态使用医疗，server `Downed.isDown` true → false、生命 1 → 6，机体消耗。最后在近处放置掠夺者，实体 848 暴露值 48，图 08，Z 召回恢复本体。
- 未验证专服、多客户端、所有技能组合、第三方渲染器或完整放电周期。上述均为开发实例测试，不代表发行包的完整验收。

## 2026-12-22 · drone-01（独立侦察无人机）

NeoForge 21.1.234 / JDK 21，未装载具模组。`clean build verifyHotDebug` 成功，101 个测试通过。AutoJS 1.0.2 独立 Rhino，28641，Dev 单客户端集成服，新平坦世界 `acceptance-drone-01`。进世界前后核对后台模式、鼠标释放及 GLFW NORMAL。以下为 `eval_js` 操作与回读摘要：

- server 主手放入 `TacticalTeamNeoForge121.DRONE_KIT.get().getDefaultInstance()`；client `KeyMapping.click(mc.options.keyUse.getKey())` 无队起飞。`keyUp` 与 `keyJump` 同时 `setDown(true)` 约 1.35 秒后释放，`DroneView.camera()` 实体 7 停在 (7.5, -52.45, 9.86)，相机 (7.5, -52.27, 9.86)，玩家仍在 (7.5, -60, 2.5)。
- client `TeamWire.send("create",null,"")` 建队，俯角 90° 触发 V 按下及释放，`TeamWire.state().get("marks")` 返回 Grass Block (7.5, -60, 9.8594)。再次使用后 server `lvl.getEntity(7)==null` 且物品冷却，client 相机恢复至眼位，前进输入使玩家 Z 增至 4.62。
- 首次放置障碍与玩家碰撞箱重叠，触发 SWIMMING 姿态，作废。改放在 (7,-59,6)，站立姿态使用后镜头为空；移除障碍后成功起飞。持续前进时无人机 Z=48.90、玩家 Z=4.77；越过 48 格后恢复本体视角，返航后服务端冷却比例 0.595。上述有效断言 `isError=false, ok=true`，无异常诊断。
- 未覆盖多人、专服、完整耗电、损毁及跨维度场景。

## 2026-12-22 · p2-01（无队引导、双语反馈与四页队册）

NeoForge 21.1.234 / JDK 21，AutoJS 1.0.2 独立 Rhino。主端 Dev（英文，28641，集成服）、队员 SquadMate（中文，28642），游戏仅监听本机回环 28643。两个独立 `runClient` 通过 `acceptance-runs/p2-01/isolated.gradle` 启动，第二端加 `-Pp2Guest`。最终平坦世界 `acceptance-p2-final`；`launch.py` 复用 P1 通信驱动，`check.py` 和 `pages.py` 使用 H 键回调、DOM 点击、TeamWire 发包和服务器回读。独立实例未安装可选载具。原始记录在同目录 `scripts/`、`evidence/`，h 为主端或集成服，g 为队员端。

- 无队无统计或无效面板，锁定页签停留在编成页。队长创建、发邀请，队员看到剩余秒数、接受与拒绝按钮，拒绝后只剩创建；再邀请时不残留上次拒绝文案，接受后两端 team 相同。队长直接退出收到 `leader_must_transfer_or_disband`，英文显示 Transfer leadership or disband first；队员改阵收到 `not_leader`，中文显示仅队长可操作。
- `h-fixtures` 为两人、三名在编女仆、两处标记。各端依次检查四页标题、内容、选中状态、导航矩形不重叠且无第五页，并用 H 关闭重开。队长地图分配，停留在协作页，队员确认后同一界面由 Awaiting confirmation 变为 Ready，与服务器 `h-ready` 一致；发送后显示冷却。设置改为纵列，队员端和服务器 `h-formation` 同步，HUD 左→右→左。界面证据 `0-book-0..3.png`、`1-book-0..3.png`、`0-updated.png` 等共 14 张，854×480，英文部分页右上角有原版成就通知，统计值以 DOM 为准。未扩大到全分辨率。
- 初版证据在 `initial/`；初版再邀请仍显示上次拒绝成功，已改代码并重建。第二端一次因临时 options.txt 的 tutorialStep 重复未启动，修正隔离配置后成功。最终 146 次 eval、3 次 status，全部 `ok=true/isError=false`，5 条 diagnostics 为后台释放提示。标题、入世、开关界面及退出检查鼠标未抓取、GLFW NORMAL、静音且失焦不暂停。两端正常退出。成品包无调试依赖启动为单独的日志检查，见 [交付记录](FINAL_STATUS.md)，不是该双端测试的运行环境。

## 2026-12-22 · p1-01（双客户端协作、重连与载具接替）

NeoForge 21.1.234 / JDK 21，AutoJS 1.0.2 独立 Rhino，Dev 客户端及集成服（28641）、SquadMate 客户端（28642）。`acceptance-runs/p1-01/isolated.gradle` 以 `-I` 启动两个独立 runClient，第二端加 `-Pp1Guest`。两端只在各自测试目录安装 Limitless Vehicle 0.6.3，主端测试服 `vehicleGunners=true`。世界 `acceptance-p1-01`，仅监听游戏回环地址 127.0.0.1:28643。非 FakePlayer、非专服、非物理输入。操作驱动与 `scripts/`、`evidence/` 原始记录见 `acceptance-runs/p1-01/`；h 为主端或集成服，g 为第二端，文件同名前缀的 ~n 为后续调用。各场景依赖夹具和自然冷却时间，不是连续无等待的一键测试。

- **情报**：`h-discover` 服务端主动支援生成五类标记（含 7 颗钻石），两端 `marks` 一致；首次手动救援返回 busy，实际已被另一只 NoAI 女仆先占，`h-aid-approach` 将其移入范围后完成，HP 6。`h-scan-chest` 命中箱子，资源 ID 正确。最终 `book.py` 使用主端 TeamWire 发送支援，`h-book-list` / `g-book-list` 两端英文地图 DOM 均含 Down、Ally、Entity、Resource、Place，手动救援后 HP 6，Down 恢复为 Ally，标记 ID、目标和到期时间不变。未做全分辨率视觉回归。
- **同步**：客户端建队、邀请与接受，服务器夹具预置两枚徽记。`cooperate.py` 双端实发三点分配、越权拒绝、取消自有女仆点、重新分配、重复确认与撤回、不就绪及非队长拒绝。仅两点确认，`signals` 双端最后记录相同，tick 3426 两点同时生效，第三点未参与，版本 0→1，截止 3626；立即重发 cooldown，下一轮旧会话 stale_session，取消最后一点清空。
- **补给**：`h-supply` 无伤员 no_target 不消耗，禁自然回血，存在两只更远伤员时队员 HP 10→14，槽 0 面包 3→2，槽 2 苹果 4 不变，接收者背包仍空；tick 2001→3201 冷却，再发无变化。`h-supply-tie` 无食物 no_supply，等距离按 UUID 选中女仆，HP 18→20，不超上限，消耗一份。未验证满背包和第三玩家。
- **救援**：`h-claim~1` 同 tick 第二玩家先救女仆，主端竞争 busy，同一人重复不重置。第二端分别在进度 12（救援者）、11（倒地目标）通过客户端离开，服务端 tick 4680、4858 均回读离线、helper 空、进度 0。重连 tick 4771、4930 仍为原截止 5063、5243。主端通过网络重新救援，`h-settled`、`h-settled~1` 对应目标各恢复 HP 6，双方 busy 均 false。首轮 `g-disconnect` 调用重载歧义，未断线，已改用正常离开世界流程并用新目标复测。
- **机枪手**：M1A2 由 SquadMate 驾驶，Dev 队长代授权被拒 not_owner。Dev 同车通过原生 `ClientVehicleChangeSeat` 请求 1 号位。`h-pending` 无安全落脚点先停火，yielding 保持原座；恢复安全地面后 `h-handed-off` 女仆 HP 20、Dev 接替，双端 `client-seats` 一致。Dev 返回普通座，女仆补位 standby，旧许可 stale_station。`revoke.py` 验证驾驶者真实断线再上车、改岗、解绑、换主后均无旧授权。首次 generic 伤害未击毁载具（原授权重复请求 stale_station），不作为损毁证据；`h-wreck` 以零车体血量夹具触发原生损毁，乘客清空，`h-wreck-result` 授权和岗位清除，旧请求 driver_required。此次缺弹，验证授权状态而非射击；射击另见 mg-01。未覆盖所有车型、部件损伤、同时争座或全部异常组合。
- 315 次 eval、5 次 status；319 份 `ok=true/isError=false`，一次上述断线脚本错误，11 条 diagnostics 为后台释放提示。两端入世、重连及退出检查均为鼠标未抓取、GLFW NORMAL、静音、失焦不暂停。收尾无倒地、无强加载区块；两个 runClient 正常退出。测试目录已清理，不更改历史矩阵累计数。

## 2026-12-22 · p0-02（离线跟随、换队长、编成撤权）

NeoForge 21.1.234 / JDK 21，AutoJS 1.0.2 独立 Rhino，单客户端集成服。`acceptance-runs/p0-02/` 内 `isolated.gradle` 仅将 `fixture/` 接入本次开发鼠标保护源码集。FakePlayer 的 UUID 在线查询由测试夹具注册/移除，无第二客户端、网络断线或专服。一个 Dev、一个模拟主人各带两只启用 AI 的真实女仆；脚本移动主人，女仆自行导航。最终新平坦世界 `acceptance-p0-02-final`，和平，禁自然刷怪。`run.py` 启动检查并建世界，`cases.py` 的 setup、formations、transfer 后执行 `regroup.py`、`cleanup_cases.py`。原始脚本及返回见 `scripts/`、`evidence/`。

- 初版检查记录在 `before-navigation/`。纵列末位误差 1.88 格、再次横排有 1.50 格，未通过自设 1.35 格连续三次采样检查。跟随导航改为寻到槽位所在格后重建重启，复验不放宽阈值。`021-*` 横排、纵列、扇形分别在 tick 230、296、364 通过，末次四只最大偏差分别为 0.60、0.46、0.53 格。
- `030–039`：队长转交撤销原队长对另一主人女仆的驻留及锚点，主人守护仍开，旧队长再发令 `not_permitted`。模拟新队长离线，已有集合挂起、新集合 `leader_offline`，在线成员仍可守护和取消移动。同 tick 解绑再编入不继承驻留。在线成员面向 90° 时两只按 0° 跟随（tick 434），模拟队长恢复在线后四只按 90° 跟随（tick 478）。
- `041–044`：转交后的新队长分别发全队纵列、横排、扇形集合；比对发令及队长移动转向后四个目标，途中不漂移，随后恢复分主人跟随（tick 1372、1501、1629）。未覆盖历史场景的每种障碍或每个到达瞬间。
- `050–053`：同 tick 修改实体主人后旧令 `not_bound`，新主人须重编，旧主人再请求守护/移动分别为 `not_owner`、`not_permitted`。离队、重新加入、踢出、解散后核对命令、锚点、守护、所有权，最终队伍、锚点和强加载区块均为 0。`060–063` 移除模拟在线记录并退出。
- 最终 131 次 eval、3 次 status，均 `isError=false`、`ok=true`，两条 diagnostics 为后台释放提示。入世前后和退出前检查鼠标未抓取、GLFW NORMAL、主音量 0、失焦不暂停。两次客户端均正常退出，未动原游戏目录。此次规则验证不更新 73 项历史计数。

## 2026-12-21 · mg-01（可选机枪手，单人专项）

NeoForge 21.1.234，JDK 21，AutoJS 1.0.2 / 独立 Rhino，client 和集成服 server，`acceptance-runs/mg-01/`。`check.py`、`cases.py`、`live.py`、`fire.py` 及 `scripts/`、`evidence/` 保存操作和返回。隔离实例 `run-mg-01`，28641，入世界前后后台模式、光标释放、主音量 0、失焦不暂停。最终测试世界 `acceptance-mg-03`，`vehicleGunners=true`，Limitless Vehicle 0.6.3，单人 + 三名在编女仆。使用服务端夹具、TeamWire、GLFW 回调，不是物理键鼠或多人测试。

- `seated-*~1`：ATV Coyoto、ZTZ99A、ZTL11、M1A2，指定机枪手优先于自动分配，同级按编成顺序，换车保留守护但回到未授权待命。未守护拒绝、守护开启、单独授权、重复及过期请求拒绝、单人/全员停火、空弹状态均有回读。`crew-page-final.png`、`crew-hud-final.png`、`crew-zh-standby.png` 为英文队册/HUD 和中文队册。
- M1A2：`target~1` 由脚本预设 40 发、TaskAttack、冻结 AI 并设置尸壳目标，不等同自然索敌。`wall-blocked` tick 868 有墙保持 40；移墙后 `firing~2/3` tick 880/888 为 29/21，`cease-live~2/3` tick 908/924 停火为 20，`later` tick 1264 仍为 20。`cow`、`protected` 中立牛挡线时重新授权，弹药保持 20。验证的是原生弹药和实际目标血量变化，未独立监听全部开火事件。
- `handoff`、`handoff-result`：由同一个驾驶玩家调用原生 changeSeat，接替后女仆已离车，HP 20，授权清空；清理人工目标后重新登位未继承授权。`next-role`、`pruned` 验证解绑后岗位记录移除、另一指定女仆补位待命。未覆盖真实第二玩家竞争、危险让座重试、全部异常生命周期和自然战斗；MG01–MG07 整项仍待测。
- `acceptance-mg-vanilla` 移除隔离载具 Jar 后重启，复用 `fleet-01/vanilla.py` 场景，`base-setup` 确认无载具模组，`base-boat` 为 `[true,2,true]`，`base-left` 为 `[false,0,true]`。未测已装且关闭、新旧存档完整矩阵或专服。
- 历史：第一轮 `reset` 夹具未定义 b，后续首次生成载具暴露继承方法被抽象覆盖导致 AbstractMethodError，改用接口继承，重建重启。第二轮无敌目标被拒，邻座碰撞箱误挡眼部射线；最终改为眼部可视、实际枪口防误伤并要求战斗任务。四轮合计 304 份返回，`reset.json` 为失败探针，第一轮崩溃与早期断言不算通过。后续三轮正常退出，临时游戏目录清理。

## 2026-12-21 · fleet-01（通用载具乘降专项）

NeoForge 21.1.234，MC 1.21.1，Limitless Vehicle 0.6.3、AutoJS 1.0.2 独立 Rhino，单人集成服，客户端后台释放鼠标、服务端核对状态。证据在 `acceptance-runs/fleet-01/`，最终世界 `acceptance-fleet-final`，平坦和平、seed 20261221。脚本创建真实载具、3 名已驯服且有 AI 的女仆和 3 级队伍，通过服务端 `player.startRiding` 驾驶，女仆由跟随系统自主接近和乘坐。不是物理键鼠、自行解锁或实际行驶测试。

- `matrix-*~1` 为最终构建默认 21 款座表；`final-*` 为各车实际乘客、座位 ID、女仆状态、血量与主人。Hiace、MRZR4、HTF5980、AH-6、冲锋舟各 3 名女仆乘坐；Dump Truck、LAV150、ZTZ99A、M1A2、ZTL11、J36 各 1 名，其余等位。摩托车、ATV Coyoto、BGM-71 TOW、CSSA5、LAV-AD、J10C、Rafale、AH-64D、Z10 均无普通乘客座，女仆不登乘；四旋翼无人机仅验不可用状态，未测试遥控操作。
- `final-ztz99a` / `refill-final`：驾驶员不变、机枪位空，普通乘员解绑后另一名女仆补乘。`final-air-check` / `final-air-land`：AH-6 由脚本抬离地面并让驾驶员退出，3 人均保留乘坐等待降落；放回地面后全部脱离并恢复跟随，不等同真实飞行。`final-exit`：Hiace 按 J 回调后 HUD 常显且全员跟随。`final-wreck` / `wreck-reject` / `boat-call`：摧毁后支援返回 no_boat，移走残骸换空船可立即标记，UUID 一致。
- 无载具回归：移除隔离实例的载具 Jar 副本后重新启动，`mods~2` 与 `base-setup` 确认 `ywzj_vehicle` 不在模组列表。`acceptance-fleet-vanilla` 实测原版船：`base-boat` 主人驾驶、女仆同船、共 2 名乘客，`base-left` 主人下船后乘客 0、女仆已脱离且存活。三轮共 287 次 eval、9 次 status，1 次初轮 HUD 探针错误；均保持后台释放并正常退出，临时运行目录清理。
- `acceptance-fleet-loaded` 为修复前试验：`tank-refill` 暴露解绑后原生 AI 重新占武器座，非最终结果。`hud-before` 读取非公开字段失败，HUD 以最终 PNG 核查。首次 JUnit 直接加载 Movement 因实体访问转换失败，改测不加载女仆类的几何方法后通过。未覆盖专服、其他玩家驾驶或第三方扩展包。

## 2026-12-21 · ywzj-01（冲锋舟专项，部分通过）

[截图索引](../acceptance-runs/ywzj-01/index.html) · NeoForge 21.1.234 / MC 1.21.1，独立运行目录、单人集成服 `acceptance-ywzj-01`，AutoJS 1.0.2 独立 Rhino，client 交互和截图、server 创建夹具及回读。实际加载工作区提供的 Limitless Vehicle 0.6.3（SHA-256 `0494ea7c0da8d55c46024d161a0de7cc2865ccbd60df98a8d0c77e3894e3f25d`）。136 次 eval、3 次 status 均 `ok=true` 且无 isError；两次 diagnostics 为后台释放提示。27 张 PNG 含早期探针及遮挡画面，详见 `acceptance-runs/ywzj-01/`。

- 019–020 客户端发包后标记对应船 UUID。初次跨 tick 比较有浮力造成的 Y 变化，022-physics 同 tick 直接调用支援前后对照坐标、旋转、速度相等。014 的向量字段序列化有误，不用作坐标依据。046 有人时拒绝 `no_boat`。
- 039、065、068、074、076 核对座位与乘客，三只 AI 女仆自动登船；两只鸡占位时 Sora 等位，腾空第 4 座后同一实体自动补乘。Shift 未离船；J 离船同时切换 HUD。首轮单侧码头玩家落水，057 将玩家移回岸边。第二轮增加对侧码头，088、092 全员脱离、恢复跟随。101 以 generic 伤害触发原生摧毁，103 乘客清空，无女仆死亡。109–111 **异常**：残骸仍被当作空船标记，冷却到 9893。112 再次伤害移除残骸，113 将两个 null 误判为同车，116–117 重新按实体和 isPassenger 核实全部脱离、标记消失。
- 未验证真实多人与非主人驾驶、其他载具或专服；不更改 73 项计数。正常退出后清理本次独立运行目录，原 30 个存档及专服 EULA 未动。

## 2026-12-21 · p0-01（自动发现挂起和恢复）

NeoForge 1.21.1、AutoJS 1.0.2 + 独立 Rhino，`127.0.0.1:28641`，单客户端集成服。`acceptance-runs/p0-01/test.py` 新建 `acceptance-p0-01`（平坦、生存、seed 20261221），将出生点设在测试区；两只真实驯服在编的 `NoAI` 女仆，分别归 Dev 和不在在线名单中的 NeoForge FakePlayer。由命令让 Dev 切到下界，再在主世界两只女仆附近分别放钻石、绿宝石掉落物。每次 server 采样都断言实体存活、区块已加载、归属正确、掉落物在 6 格内、主世界强加载集合为空。

- `020-away-*`：tick 233–454，10 次 `Markers.points` 全为 0。`030-return` 通过命令返回主世界，`040-home-*`：tick 495–714，10 次均为同一个 Dev 署名的钻石标记，无绿宝石标记。各窗口跨过两个 100 tick 扫描周期。`050-home.png` 仅作客户端 HUD 佐证。
- 34 次 eval、3 次 status，均 `isError=false`、`ok=true`；两条 diagnostics 为 `AutoJS.background(true)` 释放鼠标提示。标题、入世、跨维、返回和退出前均 `grabbed=false`、GLFW NORMAL、静音、不失焦暂停。正常退出，选项、HUD 配置与 EULA 哈希不变。脚本、原始 JSON、截图与构建和运行日志见 `acceptance-runs/p0-01/`。
- 离线分支为模拟身份，不是第二客户端真实断线。未重验 A09、B10–B12、F03，不改变 73 项计数。

## 2026-12-21 · phase2-03（第二阶段收尾）

本轮按用户确认，允许 AutoJS 后台、模拟玩家及豁免 G07，未改变窗口分辨率。NeoForge 1.21.1、AutoJS 1.0.2、独立 Rhino，`127.0.0.1:28641`，Dev 集成服，新建 `acceptance-phase2-03`，平坦、生存、普通难度、seed 20261221，禁自然刷怪、昼夜变化、天气和失眠，玩家抗性保护。`acceptance-runs/phase2-03/` 下保留驱动、脚本、JSON、原始 PNG、构建和运行日志。没有真实第二客户端。

- **鼠标保护**：首轮已启用 background，但关闭队册后 `F06-release` 检测到重新抓取，立即再次 background 释放。`mouse-methods` 诊断因 Rhino 受限失败，未用作业务断言。显式加载上游 `autojs.mixins.json` 因普通类与 Mixin 同包而启动失败，未入世界；残留进程退出后重建。改为仅开发客户端加载 `mouseGuard`，从 `injection-check.txt`、`reinjection-check.txt` 和运行时检查确认 grabMouse 入口拦截。后续检查均为 grabbed=false、GLFW NORMAL；游戏内回调、DOM 和渲染缓冲截图，不使用系统鼠标。一次重启因 Windows 内存不足在主菜单前中断，限制该轮 JVM 堆后成功重进。保留异常记录，不把它们算成正常运行。
- **B08 / F06**：NeoForge `FakePlayerFactory.getMinecraft` 身份通过领域邀请和 RosterActions 接受、编入 M2。模拟玩家通过 Orders 守护 M1，Dev 通过 TeamWire 守护 M2，均拒绝 `not_owner`；主人成功。结合 `phase2-01` 的原生战斗验证。模拟玩家不在在线名单，唯一伤员 M2 距 Dev 2 格且区块已加载，分享返回 `no_target`，面包、冷却、血量不变；模拟发起者 `player_offline`。三项支援成功、冷却拒绝及自然经过 1200 tick 后再成功；逐次前后区块 2601、强加载集合空、实体数与船 UUID 不变。两次成功分享各消耗 1 份，M1 各恢复 4 HP。非真实断线重连。跨维度无目标另见 `phase2-01/F06-cross-safe`。
- **B15**：`portals.py` 先用命令布置两侧门和落脚平台。`cross.py` 两轮分别测 go 和 regroup，同维传送至门内、将进门冷却置零，跨维实际由门触发；四次维度变化 tick 5615/5748、5886/6018，均读到门冷却 10。下界发令后各自 suspended，返回主世界后原 UUID 唯一、恢复 follow，未把下界固定坐标当主世界目标；强加载集合不变。非自然步行进门。
- **G04**：全局限流截止 0；守护单项截止 6582，6576 时仅右瓣灰，松开 seq 6 不变，冷却后再次切换成功，紧接重发 `guard_cooldown`，hold 可执行。截图 `G04-wheel.png`，四方向及中心取消沿用 `phase2-01`。
- **G05**：J 回调 full→compact→hidden，重启保持 hidden，真实 M1 的 `AIChatScreen` 打开关闭（未发消息）及 Husk 锁定 Dev（1.34 格）时仍隐藏。四轮旧 HUD 六点命中测试均为 0，恢复 full 显示 M1 和 M2。见 `G05-*`。
- **G08**：854×480、GUI 2。首次语言切换有加载层遮挡，英文救援首次过早读取 1 HP，随后实测 6 HP。仅使用等待资源层消失的 `en2-*`、`zh2-*`、`zh-rescue/zh-revive` 原图和回读，英→中→英无需客户端重启，四页、轮盘、字幕、标记、救援文案与长文本省略均核对；76 对资源键另有单测。G07 未补测，不计入通过。

归档统计：`phase2-03/` 内 452 条 eval 脚本和返回、11 个 status、44 张 PNG（含加载画面及早期尝试），一次诊断脚本失败。临时世界已清理，原有 30 个存档保留，HUD 设置已按测试前备份恢复，options.txt 与 EULA 哈希未变。最终退出前 `final-cursor` 仍为 `grabbed=false, normal=true`。

## 2026-12-21 · phase2-02（无界面续测）

本次未启动游戏、未发送 AutoJS 请求，未生成新实机截图。无独立图形输入环境及真实 P2，专服 `eula=false`。`phase2-01` 旧证据离线复核：36 张分辨率图可读，12 组的 48 个页签中心命中正确，但不能补回缺失的 HUD 快照或 720p 的实际 4 倍组合。新增 `scripts/acceptance/phase2-{client,server}.js` 仅用于独立环境前后回读，尚未在 Rhino 实测。见 `ACCEPTANCE.md` 续测条件。无新实机通过项。

## 第二阶段单人验收 · 2026-12-21（9 通过 / 3 待测 / 4 阻塞）

证据目录 `acceptance-runs/phase2-01/`，包括 `scripts/`、`evidence/`、PNG、构建记录和三次客户端日志。NeoForge 1.21.1 / AutoJS 1.0.2 / 独立 Rhino / 127.0.0.1:28641；Dev 单客户端、集成服，新建平坦世界 `acceptance-phase2-01`，seed 20261221，普通难度、生存，布置夹具并关闭自然刷怪和昼夜变化。启动时先检查 status，首条及进入世界首条 client eval 为 `AutoJS.background(true)`，主音量 0、失焦不暂停。三次均正常保存退出，最后一次未另存退出前 status。归档 683 对脚本及结果、8 个 status、60 张根目录 PNG。691 个保留 JSON 均有 `isError/ok/diagnostics`，未见 eval 错误；不代表驱动断言全部成功。`matrix.py` 执行时 HUD 快照与截图返回用了相同标签，留存的是截图返回，不能当成独立布局快照。归档后已区分快照和截图标签，未重跑。退出后复核 options.txt 与 HUD 配置与测试前逐字节一致，清理仅限本轮新建隔离世界。

- 依次使用 230772、230967、231579 B 三个构建（`before-repath/`、`repath1/`、`build/`）。B09、B15、成长和支援首次取证来自首包；重进、锚点及战后返回跨构建复查；G01/G02/G04/G07 来自最后一包。不是最终包完整复测。H01/H02 截图为 `artifact.py` 展示实际构建和元数据检查输出的窗口截图，非游戏画面。其后仅增加两个测试，主包哈希未变。
- B06：原驻留未持久化，先补存储和维度检查；初轮女仆击败 Husk 后仍偏移 3.86 格，次轮重进早期偏离锚点且战后最远偏移 2.78 格，保留失败窗口。最终逐 tick 维护驻留、启动期阻止已驻留女仆先跟随，重新开档读到相同锚点 `(8.5,-60,10.5)`，`B06c` 攻击任务自主击杀后 42 次采样均距锚点约 0.75 格。B08 单人守护开关未清除目标，非主人未测。B09 取消、空闲拒绝、错误 UUID、未加载射线、跨维挂起与死亡清理见矩阵。B15 通过命令跨维度，未走真实传送门。
- F01/F02/F05：首次救援驱动误置到 2.62 格，断言停止，女仆超时死亡，后续 `rev1` 返回 not_down；解绑后换真实 M1，重新定位并救援成功。徽记 0→1→3→7，重复到达、同步未再增加；三个区域首访 tick 1815/10565/10631 和徽记重进保持。F06 首次及冷却结束重试各消耗一份面包、船 UUID 不变；下界无目标不扣资源。未独立验证离线和支援前后区块数。
- G01/G02 直接调用 `Comms.say`，以两侧队列和协作页为准。G04 方向为游戏内回调，验证的是全局限流期、非独立选项冷却。G07 三分辨率 12 组请求，四页签 DOM 命中检查及截图；1280×720 请求 4 实得 3。G05、G08 本轮缺图形复验，`view.py` 未执行，禁止用旧图代替。收到不影响本机鼠标的约束后未再启动游戏或操控桌面，非交互窗口站创建被系统拒绝。

以下为历史检查点，当前状态以 `ACCEPTANCE.md` §2 为准。

## 第一阶段回归 · 2026-12-21（不改变矩阵通过数）

`acceptance-runs/phase1-01/`：NeoForge 1.21.1，AutoJS 1.0.2 独立 Rhino，127.0.0.1:28641，单人 Dev + 集成服务器，新建 `acceptance-phase1-01`（平坦、和平、生存，seed 20261221）。两次启动均先 status，首条及入世界首条 client eval 为 `AutoJS.background(true)`，主音量 0、失焦不暂停；两次正常停服。124 条 eval + 6 条 status 均归档 `isError/ok/diagnostics`，无失败，8 张 PNG。保留 ApricityUI 的 SKILL.md 资源路径日志；设置与 EULA 文件哈希未变。构建历史见 `build/`，前两轮测试类路径、EntityMaid 访问转换问题已分别修正，最终 `final.log` 和 11 份 XML 对应 77 项通过。

- B07/B08/B09：真实绑定的 EntityMaid，TeamWire 集合后取消，tick 2193 服务器 `hold/cancelled/guard=true`，再次取消 `no_movement`，重发集合后恢复跟随。`033-combat` 通过受控牛目标和攻击记忆直接调用 Movement.step，开关守护两次均保留目标，不代表自然战斗或持枪验证。H 键回调和队册 DOM 点击实测前往中取消，`093-go.png` → `096-hold.png`，服务端 `go` → `hold`。
- D 组：公开 Markers.add 建点；重复确认仍 ready，撤回后空触发不消耗冷却，最后一点取消结束本轮，携带旧会话 ID 的确认被拒。tick 2312 单点触发，版本 1、执行 1 次、冷却至 2512，冷却内重试不消耗下一轮确认。该轮到期 2918，3181 回读 expired、0 点、执行 0、冷却不变，日志一条超时通知（`067-expiry.png` 截取时通知已消失）；`083-controls.png`/`086-ready.png` 验证重开新会话后队册确认、撤回入口，DOM 点击取消并回读。
- F02：获得同步徽记后，主世界两区域首次记录 tick 2313 和 3187，传送往返 4 次计数仍为 2，重启同一存档时间戳和信号版本保持，临时会话为空（106–108）。G02：直接调用 Comms.say 同类 One/Two/One 仅保留 One、Two 各一条（097）。
- 限制：单客户端、非 OS 物理输入，不覆盖真实多人、专服、跨维度实机、全部异常或全量发布验收。以下为历史归档。

> 本文件记录 2026-12-14 在 `neoforge-1.21.1` 上通过 AutoJS MCP 端点执行的一次单客户端冒烟验证。它不是 73 项完整验收，也不把未执行项写成通过。
>
> 作者：MerrySnow。执行者：子代理（Kimi Code CLI subagent）。报告整理：子代理。
>
> **最新状态（2026-12-17）**：73 项（A-H 唯一）中 **20 通过**（A01、A08、B03、B07、B13、B14、B16、B17、B18、C04、C05、C06、E01、E02、E04、E05、E06、E08、F04、G06）、**49 待测**、**4 阻塞**（A02、A07、B04、C01）、**0 失败**。B16 由 `acceptance-runs/b16-sit-02/` 坐下/重进/起立实测、主代理裁决通过（§44 的 b16-01 未通过记录保留为历史），见 §63；E04 第二轮由 `acceptance-runs/e04-interrupt-01/` 通过，见 §61；E08 由 `acceptance-runs/e08-guard-01/` 通过，见 §60。E05 由 `acceptance-runs/e05-timeout-01/` 超时死亡实测后主代理裁决通过，见 §59；E06 由 `acceptance-runs/e06-totem-01/` 玩家目标实测后主代理裁决通过，见 §56；E02 由 `acceptance-runs/e02-auto-01/` 实测后主代理裁决通过，见 §55；E01 由 `acceptance-runs/e01-fx-02/` 修复后单人影音/粒子回归实测、主代理按原 E01（只要求 P1 与 M1）裁决通过，见 §54。C06 地图边缘由 `acceptance-runs/c06-edge-01/`（原补测）与 `acceptance-runs/c06-feedback-01/`（修复后回归）共同覆盖后，主代理按原矩阵改记通过（真实 V/TeamWire 指向已加载越界石块返回 `out_of_bounds`、中英文 HUD `Outside world bounds`/`位置超出世界边界`、普通空中与望远镜未加载射线 `no_target` 不强制加载、标记 count/ids 不变、重进 4 标记一致；服务端仅改 `Markers.java` + 新增 `MarkersPickTest.java` 5 用例，`clean build verifyHotDebug` 成功、46 tests 全过、jar 217282 B），见 §48。G06 由 `acceptance-runs/g06-hudscale-01/` 按原矩阵实测改记通过（normal/small/large 逐档 config/class/rect、6 个设置按钮中心 hitTest 命中、Mode compact/hidden/full 与 Markers on/off/on 交互、19 快照 0 越界/重叠、文字完整、每档 5 次 rect 稳定、large 停服重登保持、恢复全局设置原值），见 §46。B18 由 acceptance-runs/boat-42b 复测后改记通过（实际满座 [Dev,Yuki]、单候补 Sora 干岸 wait_seat 16 采样无传送/叠座、HUD Boat full · 1 waiting、队册解绑 Yuki 后同一 Sora 自动补乘 [Dev,Sora] 且提示消失；不同候补交替/第二真人/航行未覆盖，矩阵不要求航行），见 §42。B04 经 `acceptance-runs/b04-25/` 单人实测后仍记阻塞（既有隔离世界 `acceptance-regroup-38b` 单人 Dev：Mira 设 dusk、解绑 Sora 后 M4 编入默认 `dawn`、女仆数 2→3、未复制 dusk；正常停服重登后 M4 仍 dawn、3/3，世界女仆 4 只无重复；单人验证结果保留，M4 为 server 世界生成的真实 EntityMaid；但原矩阵 B04 前置明确为 P2 的未编入女仆，只有 Dev 的 b04-25 不能替代真实第二玩家，缺真实第二玩家），见 §43。B17 由 `acceptance-runs/boat-41/` 实测并复核 `boat-07` 后改记通过（原矩阵：上船成为乘客并随船移动、下船到安全岸点、不复制/消失、原版船被破坏后安全退出；销毁后女仆首帧落干岸，随后短时随玩家进入浅水，最终三只干岸健康；PNG 仅第一人称世界视角，状态来自 JSON 回读），见 §41；`boat-06` 的存档已有乘客重登落水失败记录保留为历史。B07 由 `acceptance-runs/regroup-38b/` 的新独立世界实测改记通过（真实 W 远离 35.16 格、真实 G 轮盘 regroup、353 样本/137 tick、AABB 0 重叠、最小中心距 2.040、继续跟随 10.789 格/267 样本），见 §38；其“不可达者失败并保留原状态、不穿墙/传送/掉落”分支由 `regroup-40` 补齐（封闭墙、约 309 tick 超时恢复 hold、拆墙后到达），见 §39；两轮均基于修复后代码。`signal-22` 为同步（D01/D02/D03/D05/D07/D08）提供单人部分证据：2 槽仅 A 确认时只触发 A、未确认 B 跳过、冷却内拒绝不消耗准备点、空槽 `not_ready` 不新开冷却；因是单人且徽记已满级（badges=7，award(bit4) 幂等）不能证明徽记增量，上述项状态不变。`regroup-24`（修复前、NoAI 女仆）、`regroup-24b`/`regroup-38`（旧存档、过渡期重叠）与旧失败记录均为历史，不作当前依据。`g08-ui-01` 仅验证 TeamBookScreen 本地化切片（en_us/zh_cn 小队空态与 6 个 HUD 设置选项的 13 个本地化值），**G08 整项仍待测**，见 §45（该节为 G06 通过前历史记录）。`g05-hud-01`（`acceptance-runs/g05-hud-01/`）为 G05 提供 AutoJS 部分证据（新建隔离世界，J 正常路径 full→compact→hidden→full，hidden 时无 HUD DOM 且 6 点 AUI hitTest/点击无命中，恢复 full 内容逐项一致，hidden 非默认停服重登保持，安全非致命牛攻击时 hidden 保持，ChatScreen/TeamBookScreen 代理仍 hidden；真实 NPC/女仆对话与 OS 物理键盘未测），**G05 整项仍待测、矩阵状态未改（当时 12/57/4/0；C06 通过后当前 13/56/4/0）**，见 §47。以下历史小节中的旧统计（67/6/0、71/2/0、69/2/2、70/2/1/0、68/2/1/2、64/2/1/6、63/2/2/6、63/2/1/7、62/2/1/8、61/3/1/8、60/3/1/9、60/3/1/10、59/3/0/11、58/4/0/11、57/4/0/12、17/52/4/0、18/51/4/0、19/50/4/0）均为各阶段历史值，仅作历史；当前以本行与 §63 为准（§63 为 `b16-sit-02` B16 坐下/重进/起立实测通过归档、B16 改记通过；§61 为 `e04-interrupt-01` E04 第二轮通过归档；§60 为 `e08-guard-01` E08 防循环实测通过归档；§59 为 `e05-timeout-01` E05 超时死亡实测通过归档、E05 改记通过；§56 为 `e06-totem-01` E06 实测通过归档、E06 改记通过；§55 为 `e02-auto-01` E02 实测通过归档、E02 改记通过；§54 为 `e01-fx-02` E01 修复后单人影音/粒子回归归档、E01 改记通过；§53 为 `e01-player-rescue-01` 修复前单人子场景归档、当时 E01 待测属历史；§52 为 `h02-metadata-01` H02 当前 jar 元数据静态核验归档、未启动游戏/AutoJS、缺 `H02_mod_metadata_artifact.png`、H02 保持待测且计数不变；§51 为 `c01-point-01` 单人点位标记子场景归档、不改变 C01 阻塞与计数；§50 为 `c03-resource-01` 单人资源标记子场景归档、不改变 C03 待测与计数；§49 为 C02 单人子场景归档、C02 仍待测；§48 为 C06 通过归档、§47 为 G05 部分证据通过 C06 前历史）。

## 1. 运行元信息

| 项 | 值 |
|---|---|
| 作者 | MerrySnow |
| 执行者 | 子代理（Kimi Code CLI subagent） |
| 日期 | 2026-12-14 |
| target | `targets/neoforge-1.21.1` |
| Minecraft / NeoForge | 1.21.1 / 21.1.234 |
| mod 版本 | `1.0.0-SNAPSHOT` |
| JDK | 21（`ci.java=21`） |
| AutoJS | 1.0.2 |
| 脚本引擎 | Rhino 2101.2.7-build.81；KubeJS 未安装 |
| 端点 | `http://127.0.0.1:28641`；MCP `/mcp`；探活 `/health` |
| 运行形态 | `runClient` 单人客户端 + 集成服务器；世界 `New World` |
| 世界设置 | 新建界面显示 `Game Mode: Survival`、`Difficulty: Normal`、`Allow Commands: OFF`；种子未记录 |
| 玩家 | `Dev` / `380df991-f603-344c-a090-369bad2a924a`（仅 1 人） |
| 窗口 / GUI | 854×480；`guiScale:0`（auto）；`lang:en_us` |
| 音频 / 焦点 | `soundCategory_master:0.0`；`pauseOnLostFocus:false` |
| 后台执行 | `AutoJS.background(true)` 于 20:24:52 开启；退出前未调用 `background(false)` |
| 第二次复验 | 2026-12-14 21:21–21:27，当前版本单客户端烟测，见 §9 |
| roster-01 补充 | 2026-12-15，`acceptance-runs/roster-01`；建队、三女仆编入、formation row、HUD，见 §10 |
| hud-02 补充 | 2026-12-15，`acceptance-runs/hud-02`；HUD 设置/隐藏/左右/重登/标记，见 §11 |
| movement-03 补充 | 2026-12-15，`acceptance-runs/movement-03`；移动坐标/标记/同步反馈，见 §12 |
| rescue-04 补充 | 2026-12-15，`acceptance-runs/rescue-04`；救援/同步/补给，见 §13 |
| boat-05 补充 | 2026-12-15，`acceptance-runs/boat-05`；B17/B18 实际上下船、F04 呼船，见 §14 |
| boat-06 补充 | 2026-12-15，`acceptance-runs/boat-06`；B17 船随动/乘员状态/空位补乘实测、B18 满座等待间接观察、存档已有乘客重登后未安全下船，见 §15 |
| boat-07 补充 | 2026-12-15，`acceptance-runs/boat-07`；新建同船存档重启后重登复验，原存档最初并非同船，见 §16 |
| survey-09 补充 | 2026-12-15，`acceptance-runs/survey-09`；探查视角高度/时间/坐标/冷却/停止实测与异常记录，见 §18 |
| comms-08 补充 | 2026-12-15，`acceptance-runs/comms-08`；通信确认/到达/失败、同类去重、优先级顺序与 HUD/队册截图，见 §17 |
| locale-10 补充 | 2026-12-15，`acceptance-runs/locale-10`；中文界面/G05 J 键/重登隐藏/H01-H03 静态证据核查，见 §19 |
| display-11 补充 | 2026-12-15，`acceptance-runs/display-11`；G07 分辨率/缩放矩阵、轮盘禁用/取消、中文小分辨率，见 §20 |
| wheel-12 补充 | 2026-12-15，`acceptance-runs/wheel-12`；高低分辨率轮盘中心取消/hold/regroup、构建日志/hash/元数据 29 项核对，见 §21 |
| markers-13 补充 | 2026-12-15，`acceptance-runs/markers-13`；C04 过期边界/重登不复活、C05 16 上限/mark_limit/删后补建，均通过，见 §22 |
| tracking-14 补充 | 2026-12-15，`acceptance-runs/tracking-14`；C02 实体随动/销毁、C03 空箱标记/移除、C05 16 网格补拍，多人及卸载恢复未测，见 §23 |
| callboat-17 补充 | 2026-12-15，`acceptance-runs/callboat-17`；F04/F06 呼船：干地 `no_safe_water` 无冷却、水面同 UUID 船移动 6.4 格、1200 tick 冷却、标记对应船 UUID、上船后 `no_boat`；**首条 client eval 误发 `BG` 报错、`background(true)` 非首条，协议不符，不记通过**，见 §24 |
| callboat-17b 合规复测 | 2026-12-15，`acceptance-runs/callboat-17b`；首条 client eval 即 `AutoJS.background(true)`（`ok:true`）、固定 28641、主音量 0.0；同一 boat `0021974d...`、船数 2、乘客 0、玩家—船 0.57 格、`call_boat` 1200 tick、client/server `entityUuid` 一致；当时仅标记 F04 呼船有效效果；F04 最终通过见 §31 |
| callboat-17c/17d 合规补充 | 2026-12-15，`acceptance-runs/callboat-17c`、`callboat-17d`；17c 载客船 `no_boat` 不消耗不生成；17d 核验玩家池与第二池各 9/9 真实水源，同一 boat2 移动 raw 6.9719 格（run-notes 记 6.992）、玩家距离 12.993→7.084、船数 2→2、乘客 0、1200 tick（client 1035；PNG 52 s，无 12 s 读数）；17b/17c/17d 首条合规，17 的 `BG` 失败保留；17d 全部脚本失败与异常保留；当时 F04 仍待测；后续 callboat-18 一次性通知见 §31 |
| feedback-18 补充 | 2026-12-15，`acceptance-runs/feedback-18`；C04/C05 复核通过：C04 两端差实测 1/3 tick（**≤5 tick/250ms 为事后设定比较口径，非原矩阵明文/保证**）、服务端每 tick 无 gap、重登不复活；C05 公开 API 填 16、真实 V 第 17 个 `mark_limit`、旧 ID 不变、HUD `Waypoint limit reached (16)`、地图 16/16 编号 1-16；与 markers-13 删除补建共同证据（**非替换**）；保留首次 C04 失败窗口与首次 SquadHud 构建失败（修复后 build 成功），见 §27 |
| roster-15 补充 | 2026-12-15，`acceptance-runs/roster-15`；A01 空队创建/重复建队、B03 分组切换、A08 三人上限/解绑换入、B04 M4 默认 dawn（缺重进），见 §28 |
| chunk-16 补充 | 2026-12-15，`acceptance-runs/chunk-16`；C02 实体标记随动/卸卸载 suspended/重载 active/击杀移除，缺多人/同类不串/重进，见 §29 |
| bounds-19 补充 | 2026-12-15，`acceptance-runs/bounds-19`；C06 边界内 ok/越界 out_of_bounds/未加载 unloaded 不强制加载、地图截图，缺远坐标/地图反馈/闪烁/重进，见 §30 |
| callboat-18 补充 | 2026-12-15，`acceptance-runs/callboat-18`；F04 干地呼船成功、同 UUID 船移、1200 tick、一次性通知 PNG `chat_early.png` 核验，结合 17b/c/d 使 F04 通过，见 §31 |
| signal-20 补充 | 2026-12-15，`acceptance-runs/signal-20`；单人 3 点同 tick 250962、重发 cooldown/HUD、第二组 3 点自然过期 HUD；首组采样失败与截图写后脚本异常，不当作多人，见 §32 |
| sneak-21b 补充 | 2026-12-15，`acceptance-runs/sneak-21b`；B13 修复诊断轮：server 潜行闪烁/active 仅 2/67、触板、退出卡住、`Silent:1b` 存档污染；保留原始证据，见 §33 |
| sneak-21c 补充 | 2026-12-15，`acceptance-runs/sneak-21c`；B13 修复重测：服务端五项全过、压力板未触发/耕地不变、恢复/重登/无 Silent 通过，但客户端 isSilent=false 与速度 0.303x 当时按约 0.5x 记 **失败**（历史保留），见 §33 |
| sneak-21e 补充 | 2026-12-15，`acceptance-runs/sneak-21e`；B13 修复静音首次客户端不同步后复验：141 样本双端 `quietSynced/silent/CROUCHING/sneak` 141/141、server `active` 141/141、压力板 0/21、耕地不变、速度 0.303x 满足原文“移速降低”、恢复/重登无持久污染，**B13 改记通过**，见 §34 |
| obstacle-22 补充 | 2026-12-15，`acceptance-runs/obstacle-22`；B14 障碍恢复：2 格高墙阻挡、132 条 server 采样 300 tick 无进展 `failed`、墙 132/132 完好且不穿墙/瞬移、无抖动与自动重试、拆墙重发 `arrived`（距离 1.4357≤2），初轮 `teleportTo` 探针中止仅作失败探针保留，**B14 改记通过**，见 §35 |
| regroup-38b 补充 | 2026-12-16，`acceptance-runs/regroup-38b`；B07 新独立世界 `acceptance-regroup-38b`：真实 W 远离 35.16 格、真实 G 轮盘（合成 `mouseMoved`）regroup、353 样本/137 tick、AABB 0 重叠/最小中心距 2.040、arrived seq6 去重、继续跟随 10.789 格/267 样本，**B07 改记通过**，见 §38 |
| regroup-40 补充 | 2026-12-16，`acceptance-runs/regroup-40`；B07 不可达分支：单只真实 NoAI=false 女仆，封闭 3x3/2 格高墙内 hold，leader 墙外 regroup，127 采样墙 127/127 完好且未穿墙/传送/掉落，约 309 tick 超时恢复 hold 原状态（距锚点 0.849、guard=false、badges 未增），client 仅一条 `failed` seq10，拆墙后重发到达 fan 槽位并转 follow，见 §39 |
| signal-22 补充 | 2026-12-16，`acceptance-runs/signal-22`；单人 `New World` 2 槽仅 A ready：pulse 只触发 A（`lastPulse` 1 条、tick=287085、syncUntil=+200）、B 跳过不阻塞，冷却内重发 `cooldown` 且不消耗 ready，cancel 后空槽 `not_ready` 不新开冷却，badges 已满级 7 无法证明增量；D01/D02/D03/D07/D08 仅得部分证据、状态不变，见 §40 |
| boat-41 补充 | 2026-12-17，`acceptance-runs/boat-41`；B17：真实上船/驾驶 4.048 格/下船干岸/再登船、原版 18 次攻击销毁船后女仆首帧落干岸 `(-92.5,69,83.5)`、随后随玩家短时入浅水、最终三只干岸 hp20 follow，女仆 3 无重复、船 0；截图仅世界视角，状态来自 JSON；**B17 改记通过**；B18 补 wait_seat/同成员补位证据当时仍待测，见 §41 |
| boat-42b 补充 | 2026-12-17，`acceptance-runs/boat-42b`；B18 复测：实际满座 `[Dev,Yuki]`，单一候补 Sora 干燥石岸 16 采样 `wait_seat`/无车/无传送叠座，HUD `Boat full · 1 waiting`；队册解绑 Yuki 后同一 Sora 自动补乘 `[Dev,Sora]`、提示消失；原版 `BoatAccess` 二座与运行时两人满座；**B18 改记通过**，见 §42 |
| b04-25 补充 | 2026-12-17，`acceptance-runs/b04-25`；B04 新女仆继承默认分组：既有隔离世界 `acceptance-regroup-38b` 单人 Dev，Mira 设 dusk、解绑 Sora 后真实 M4 编入默认 `dawn`、女仆数 2→3、未复制 dusk；正常停服重登后 M4 仍 `dawn`、3/3、世界女仆 4 只无重复；单人验证结果保留，但原前置明确为 P2，仅 Dev 不能替代真实第二玩家，**B04 保持阻塞**，见 §43 |
| c06-edge-01 补充 | 2026-12-17，`acceptance-runs/c06-edge-01`；C06 原补测（新隔离世界 `acceptance-c06-edge-01`）：真实 V 四方向边界内建标（计数 1→4、id/坐标一致）、Field map 4/16 与 4 编号 pin 均在 chart 内、Remove 状态同步、带 4 个有效标记正常停服重登 id/坐标/until 一致；超远/未加载以公开 `Markers.add` 诊断（有限超界/超高 `out_of_bounds`、界内未加载 `unloaded`、NaN/Inf `invalid_position`、不钳制不加载）；暴露真实越界 V/TeamWire 仅 `no_target` 缺越界提示、闪烁无帧级证据，见 §48 |
| c06-feedback-01 补充 | 2026-12-17，`acceptance-runs/c06-feedback-01`；C06 修复后回归（新隔离世界 `acceptance-c06-feedback-01`）：仅改 `Markers.java` + 新增 `MarkersPickTest` 5 用例，`clean build verifyHotDebug` 成功、46 tests 全过、jar 217282 B；真实 V/TeamWire 已加载越界石块返回 `out_of_bounds` 且 count/ids 不变，HUD 英文 `Outside world bounds`/中文 `位置超出世界边界`；普通空中 `no_target`、望远镜 93.5 格进入未加载区块仍 `no_target` 且 `hasChunkAt/chunkNow=false`、loadedChunks 961→961；临时 border/方块/视距/语言/HUD/options/EULA 恢复，正常停服；**C06 改记通过**，见 §48 |
| c02-entity-01 补充 | 2026-12-17，`acceptance-runs/c02-entity-01`；C02 单人实体标记子场景（新隔离世界 `acceptance-c02-entity-01`，仅 Dev）：真实 V 键绑定 Cow A UUID、tp 移动后同 id/UUID/until 与位置更新、移动同类 Cow B 不串标、`/kill` A 后 server/client/地图删标且 `expiredAt/expired` 不增长、7 张 PNG、72 条 eval/status JSON（0 `isError`/`ok=false`）、设置恢复、无物理键盘；**C02 原矩阵未满足（缺真实 P2、区块卸载重载、退出重进、真实移动/击杀、NoAI fixture），C02 仍待测**，见 §49 |
| c03-resource-01 补充 | 2026-12-17，`acceptance-runs/c03-resource-01`；C03 单人资源标记子场景（新隔离世界 `acceptance-c03-resource-01`，仅 Dev，`tracking-14` 已有空箱 baseline）：真实 V 创建 chest 资源标记，server/client `kind=resource`/`resourceId=minecraft:chest`/`count=0` 一致，地图 `1/16`；地图行点击/Assign/Remove 不自动打开容器、不转移物品，inventory/chest 不变，Assign 仅信号；再次真实 V 后正常按键破坏 chest，server/client/地图自动删标无 ghost；fixture/掉落物/背包/配置/options/EULA/world border 恢复，正常停服；105 eval + 2 status 三字段齐全，5 条探针脚本错误原样保留；**未做耗尽/数量变化（fixture 初始有 cobblestone×12/iron_ingot×4）与真实 P2 可见/交互、退出重进，C03 仍待测**，见 §50 |
| c01-point-01 补充 | 2026-12-17，`acceptance-runs/c01-point-01`；C01 单人点位标记子场景（新隔离世界 `acceptance-c01-point-01`，仅 Dev）：真实 GLFW V 键在草方块空地创建点位标记，server/client `id=1863a181-564c-4021-b1e9-381d28bdc56a` 与 kind=place/name/坐标/维度 `minecraft:overworld`/author/until/state 等完整字段一致，队册 Field map `1/16`、唯一行与唯一 pin `1` 一致；同一目标重复真实 V 返回 `duplicate`、feedback `Already marked here`，不增 ID/行/pin；DOM 点击地图 `Remove` 后 server/client/map/world 均无标记（无 ghost/过期残留）；队长 DOM `Disband`（二次确认）后 client team 空、server teams=0/markers 持久键 `markers.<team>` 清除，对旧标记 `Markers.apply(unmark)` 返回 `not_in_team`；非队长 leave 单人无法验证；9 张 PNG（主序列/所有权 8 张 + 初步探针 1 张保留）、117 eval + 2 status 三字段齐全（116 eval ok + 1 条探针脚本 `ReferenceError: CompoundTag` 原样保留）；**缺真实 P2 前置/队内可见/非队员不可见/删除后双方同步/退出重进，C01 仍阻塞、不宣称通过，计数保持 13/56/4/0**，见 §51 |
| EULA | `targets/neoforge-1.21.1/run/eula.txt` 内容为 `false`；未修改、未代接受 |

运行配置补充：第一次烟测（20:24–20:33）运行时，工作区曾把 AutoJS/Rhino 作为 `implementation` 直接放到主 classpath；该临时配置已在第二次烟测前恢复为 target-local 边界，详见 §9。当前 `gradle/target-conventions/hot-debug.gradle` 将 AutoJS/Rhino 放回 `hotDebugRuntime`，只有 target 显式设置 `debug_autojs_runtime_classpath=true` 时才接入 NeoForge `runtimeClasspath`；`neoforge-1.21.1` 设置了该属性，`debug_kubejs=` 为空。两次烟测本身没有改业务源码/UI；`targets/neoforge-1.21.1/src/main/java/com/merrysnow/tacticalteam/net/TeamWire.java` 的 mtime 为 20:49（在两次烟测之间），本报告没有改动它。本报告只追加文档，未删除任何截图。

## 2. 结论摘要

- 实际覆盖：协议层建队/解散、未知动作拒绝、点位标记创建、支援未解锁拒绝、H 队册 AUI 文档与 DOM、G 轮盘打开/关闭，以及 2026-12-14 的三张 PNG；2026-12-15 roster-01 又覆盖队册建队、三女仆编入、formation `row` 和 HUD 截图（§10）。
- 未覆盖：真实第二玩家、女仆指令/上限/救援、专用服务器、干净安装、完整构建矩阵、完整 73 项。
- 2026-12-15 roster-01 严格复核后（当时）：A07/C01 仍记“阻塞”（无真实第二玩家）；A01/F05/G03/G04 已有实现但证据不完整，由“阻塞”改记“待测”；其余 67 条待测；当时合计 71 待测 / 2 阻塞 / 0 通过（boat-05 后见 §14）。
- 2026-12-15 hud-02 补充 HUD 设置（compact/hidden/small/right/restore）、重登后队伍/三女仆/row 持久化、V 标记截图与过期观察；G05/G06/G03/C04 仍有缺项，当时状态保持 71 待测 / 2 阻塞 / 0 通过（§11）。
- 2026-12-15 movement-03 补充 hold/regroup/go 坐标、标记与 Map/Assign、assign/ready/pulse 同步反馈、badges 1→5、四页截图和轮盘 Hold；同步两张截图完全相同，不能证明触发；轮盘选择用合成 `mouseMoved` 回调，不是 OS 鼠标。均不记通过，当时状态 71/2/0（§12）。
- 2026-12-15 rescue-04 补充女仆救女仆的倒地/进度/恢复、assign/ready/pulse 反馈、分享补给两次与自然恢复对照；E01/E02 的玩家/女仆角色不匹配，D/F 项仍缺 server 同 tick、P2/P3、冷却拒绝等，当时状态仍 71/2/0（§13）。
- 2026-12-15 boat-05 归档 B17/B18 实际上下船与 F04 呼船：F04 只新增 Oak Boat 标记、船只数量不变，占位时 `no_boat`，不生成新船；B17 Sora 下车落浅水、HUD 仍显示 follow；B18 boat1 被 Yuki/Mira 抢座、满座点击客户端返回 SUCCESS 但 server 未上车且无明确拒绝提示。B17/B18 记“失败”（功能失败，不是环境阻塞），当时合计 **69 待测 / 2 阻塞 / 2 失败 / 0 通过**（§14）。
- 2026-12-15 boat-06 归档 HUD/船/重登异常：B17 只认可船随动、乘员状态（aboard/wait_seat）与空位补乘实测；存档已有乘客重登后离开船时未走安全下船路径，Sora 落水且留在水中，B17 仍记“失败”（安全下船期望不满足）；B18 满座等待仅能用 server 乘客状态间接确认，缺满载时全员位置与客户端明确拒绝，改记“待测”。当前合计 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**（§15）。
- 2026-12-15 boat-07 真实重登复验：原存档首次打开时 Dev 未骑乘、Sora 未在船上（不是“最初就同船”）；另行正常上船形成同船状态，正常停服保存后重启客户端打开同一存档，server 回读 Dev+Sora 仍同乘 boat2；Shift 离船后 Sora 立即及 10 秒后均在干岸草地、HUD `follow`。仅确认已覆盖的重登保留与安全下船子步骤，船被破坏等仍空白，B17 保留历史失败，合计不变 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**（§16）。
- 2026-12-15 comms-08 归档通信证据：hold/go 由客户端脚本 `TeamWire.send` 驱动（非真实键盘/轮盘），server `Comms.describe` 与 client `TeamWire.state().getList("comm")` 回读确认/到达/失败；同类 confirm 100 tick 内去重（同 seq/until），窗口后新 seq；失败 priority3 排在到达/确认 priority2 前，队册行顺序一致。仅三类消息、无倒地/闲聊、无 P2，G01/G02 仍待测，合计保持 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**（§17）。
- 2026-12-15 survey-09 归档探查视角实测：自动测量段 36 个采样显示探查高度 12.0、相机位于玩家眼睛上方 12 格、玩家坐标不变，持续 400 tick（20 s），到期后恢复玩家视角，冷却从结束 tick 起 1200 tick；V 标记/冷却重试/主动结束有记录；初始登录溺水、首次手动探查过期、脚本异常与设置传送已记为异常。探查不替代任何矩阵项，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**（§18）。
- 2026-12-15 locale-10 归档中文界面与 HUD/构建静态核查：游戏内切 `zh_cn` 后队册 4 页、设置、地图、协作、轮盘、HUD、标记与无效前往反馈均为中文，已恢复 `en_us`；J 键（`keyboardHandler.keyPress` 回调）验证 compact/hidden 切换及 hidden 跨重启保持；已读现有 jar 核对 H01-H03 静态证据（元数据/无调试条目/39 tests），但缺构建日志、产物截图与无 AutoJS/Rhino/KubeJS 干净实例，H01-H03 仍不记通过；G05/G08 保留缺项为待测，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**（§19）。
- 2026-12-15 display-11 归档分辨率/缩放矩阵：12 组（1280×720、1920×1080、2560×1440 × 请求 GUI scale 1–4）各 4 张截图共 48 张，另有轮盘禁用/恢复与中文小分辨率 4 张；HUD、队册页签、Coordination 滚动、Document.hitTest tab2、轮盘居中/取消均有记录。**1280×720 请求 scale 4 被 MC 自身夹限为实际 3（GUI 427×240），与请求 3 相同，不能当作 scale 4 验证**；物理鼠标点击未生效（仅 DOM hitTest+click）、字体清晰仅截图观察；G04/G07/G08 保留缺项为待测，计数仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**（§20）。
- 2026-12-15 wheel-12 归档高低分辨率轮盘与构建核对：2560×1440 scale1（GUI 2560×1440、wheelScale 4）与 1280×720 scale3（GUI 427×240、wheelScale 1）下中心取消保持 screen none/seq 与 result/action 不变；左移 hold 与下移 regroup 均使 seq +1、client result ok、三只女仆状态分别 arrived/hold 与 follow/follow。构建日志 `BUILD SUCCESSFUL`/EXIT_CODE=0/15s、主 jar 178399 B sha256 `692ee773...`/77 条目、metadata 29/29 项 match；仍为开发实例，非干净安装，G04/H01-H03 保留待测，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**（§21）。
- 2026-12-15 markers-13 使 **C04/C05 通过**：C04 以 `Markers.add` 创建 `until+1200 tick` 标记，截止前 server/client/地图均 1，截止后 server `expiredAt`/`expired=1`、client 与地图均 0，重登仍 0 且无幽灵控件；C05 16/16 创建后第 17 个返回公开 API `mark_limit`、数量与 id 集合不变，删除 1 个后补建成功、client 同步 16。公开 API 结果码按既有“明确反馈”计，未额外要求 HUD 弹窗。当前合计 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**（§22）。
- 2026-12-15 tracking-14 归档 C02/C03 单机证据：Cow `5a75564b...` 的真实 V 键实体标记 `acd53846...` 在 teleport 后同一 id/UUID/until、server/client 坐标同步更新，击杀后两边归零；空 chest 的 V 键资源标记 `1e396f99...`（`resourceId=minecraft:chest`）在移除方块后两边归零；C05 16 网格补拍 16/16。**多人/P2 可见性、chunk 卸载/重载按 UUID 恢复、重进一致性均未测**，C02/C03 仍待测；C04/C05 保持通过，合计 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**（§23）。
- 2026-12-15 callboat-17 归档呼船真实结果（团队等级 3，badges 7）：干地 ±10 无水，点击 `Call nearby boat` 返回 `no_safe_water`，三项冷却 0、无标记、server extra `{}`；在 server 真实 3×3 水源水盆把既有 boat2 `0021974d...` 移到玩家 6.4 格，返回 `ok`，船总数 2→2、乘客 0、`call_boat` until 190897（请求 189697，1200 tick）、Oak Boat 标记 `98e9daf1...` 的 server `entityUuid=0021974d...`；Dev 真人上船后再次请求返回 `no_boat`、extra `{}`、不生成船、不产生冷却。**但该次第一条 client eval 是误发 `BG` 并 `ReferenceError` 报错，`background(true)` 不是首条，违反项目 AutoJS 首条脚本协议，本次不记通过、不作为严格验收证据**；F04/F06 仍待测，合计不变 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**（§24）。
- 2026-12-15 callboat-17b 合规复测补正 §24 的首条脚本偏差：`status-boot` 后第一条 client eval 原文即 `AutoJS.background(true)`，`isError=false`、`ok=true`；端口 28641，主音量 0.0、`pauseOnLostFocus=false`。呼船前按实际预置核对：Dev 以 Shift 下船、boat2 `0021974d-404e-4081-b7e6-9fee6c850444` 在旁约 0.57 格且乘客 0、世界船数 2（boat1 在远处 z70.5）、等级 3 三项 `unlocked`、extra `{}`；H→tab2→DOM click `cmd2` 后 `result=ok`、`action=support`，server extra `{call_boat:193252L}`，船数仍 2、同一 boat2、乘客 0、玩家—船 0.57 格，client/server 标记 `d1d8126f-7763-464a-8b0c-2a01a8cd46a7` 的 `entityUuid` 均为 `0021974d...`。`17b` 只证明既有空船的有效呼船效果（标记+冷却），**不证明从远处移船**（呼船前后船均约 0.57 格）；且仅 `verifyHotDebug`（861ms）、无 clean build/测试，PNG 只显示冷却 47 s、无矩阵名截图与完整 UI 反馈。**只标记 F04 呼船有效效果证据已取得，不能声称全部 F04 通过**；F04/F06 仍待测，合计不变 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**（§25）。
- 2026-12-15 callboat-17c/17d 合规补充（17b/17c/17d 首条 client eval 均为 `AutoJS.background(true)` 且 `status` 先行；**17 的首条 `BG` 协议失败原样保留在 §24**）：17c 载客船（Dev 在 boat2）等待 1244 tick（≥1200）、冷却 0 后 DOM 点击返回 `no_boat`，三项 cooldown 0、extra `{}`、船数 2、boat2 乘客 1、无标记/无新船/无冷却；17d 核验玩家池与第二池各 9/9 真实水源方块，同一 boat2 `0021974d...` 从 pre-click `(5.47186,106.52071,25.52331)` 实移到 `(-1.5,106.42739,25.5)`，raw `preToT0=6.9719` 格（run-notes 写 6.992，已注明差异；setup 位移 7.0），船—玩家距离 12.993→7.084（减少 5.909），船数 2→2、乘客 0、boat1 未动，server `{call_boat:206092L}`（请求 204892，**1200 tick**）、client `cooldown=1035`（now 205057）、PNG 显示 **52 s**（run-notes 文字 53 s；**未发现 12 s 冷却读数，不将 12 s 写成实测**）；17d 全部脚本失败与异常（静音首版 `Java.lang.Double` TypeError、首/二次点击异常与 21/27 脚本问题、24 编码损坏、36 无按钮、池中心碰撞/水流漂移等）保留见 §26。**F04 仍需明确的一次性成功通知/确认截图才可考虑通过，本节不提前通过**；F04 仍待测，合计不变 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**（§26）。
- 2026-12-15 feedback-18 复核 C04/C05 通过结论：C04 以公开 `Markers.add` 建单标记、双线程并发轮询，T1B（until 226916）server 首次 0 tick 226916（前 tick 仍 1）、client 首次 0 快照 now 226917，差 **1 tick**；T2（until 228434）server 首次 0 tick 228434（前 tick 仍 1）、client 首次 0 快照 now 228437，差 **3 tick**；**≤5 服务器 tick（250ms）是事后设定的比较口径，非原矩阵明文/保证**；截止前存在、过期后两端 0、地图行/按钮消失、重登不复活（`evidence/c04_t1b|t2/poll_summary.json`、`evidence/50..57`、`client_c04_relogin_map_0of16.png`）。C05 公开 `Markers.add` 填 16（16/16 ok、16 唯一 ID），真实 GLFW V 键第 17 个 client `seq=3/result=mark_limit/action=mark/count=16`、server `mark_limit`、`idsUnchanged=true`、旧 16 ID 不变，HUD `#notice` 实时 `Waypoint limit reached (16)`，地图 16/16、编号 1-16（`evidence/20/21/22/23/24/26/27/31/32`、`client_c05_hud_notice_final.png`、`client_c05_map_16of16.png`）；**markers-13 的删除 1 个→15→补建→16 证据保留，与 feedback-18 共同支撑通过，非替换**。保留首次 C04 失败窗口（`evidence/c04_t1/`）与首次 SquadHud 构建失败（`evidence/build.log`），修复后 `clean build verifyHotDebug` 成功（`evidence/build-rebuilt.log`，`BUILD SUCCESSFUL in 4s`）。本节当时 68 待测 / 2 阻塞 / 1 失败 / 2 通过；后续见 §28–§31 当前为 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（§27）。
- 2026-12-15 roster-15 使 **A01/B03/A08 通过**（新建隔离世界 `acceptance-roster-15`：DOM click 建队+重复 `already_in_team`/团队数 1、M1 分组切 dusk→dawn 且 M2/M3 不变、M4 bind `maid_limit` 且原 3 只不变、解绑 M1 后 M4 编入 count 3 且默认 dawn）；B04 缺重进保持仍待测。chunk-16 补 C02 chunk 卸载 `suspended`→返回 `active` 同 UUID/id/until、击杀移除，但缺多人/同类不串/重进仍待测；bounds-19 补 C06 边界内/外/未加载（`out_of_bounds`/`unloaded` 不强制加载），缺超远坐标/地图反馈/闪烁/重进仍待测。callboat-18 结合 17b/c/d 补足 F04：同 UUID 既有空船被调用、船数不变、载客/无目标不消耗、1200 tick、`chat_early.png` 显示且仅显示一条 `Call nearby boat -2, 106, 25`，**F04 通过**；C04/C05 保持通过（C04 ≤5 tick 为事后口径；C05 保留 markers-13 删除补建+feedback-18 上限 HUD 共同证据）。当时合计 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（§28–§31；B13 前）。
- 2026-12-15 signal-20 归档单人 3 点同步子场景：3 个标记 assign 给 Yuki/TestA/TestB 并 ready，单次 pulse 使 server/client `lastPulse` 三条 tick 同为 **250962**（syncUntil 251162）、HUD `Pulse sent · 3 points`；立即重发 client `result=cooldown`、HUD `Support is cooling down`、server 字段不变；第二组 3 标记自然过期 `expiredAt=255580/expired=3`、3 条 signals lost、HUD `3 waypoints expired`（`HUD_expired.png`）。首组过期 HUD 采样失败（早于到期/notice 空，40 图后被覆盖），`52-expired-hud-png` 写图成功后因 `f.size()` 报错 `isError=true`，PNG 已落盘；单人不当作 2 名真实玩家，D01/D02/D03/D07/D08 仍待测，计数不变 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（§32）。
- 2026-12-15 sneak-21b/21c 归档 B13 潜行历史失败：21b 诊断轮出现 server active/silent/pose 闪烁、压力板触发、退出卡住与 `saveWithoutId` `Silent:1b` 污染。21c 修复重测服务端 S1/A2 `active/sneak/CROUCHING/isSilent/ign` 均 63/63 与 144/144，潜行未触板、耕地不变、松开恢复、重登无 Silent 与 gamerules 恢复；但客户端 `isSilent=false` 63/63、144/144（server true），实测潜行/站立速度 1.600/5.279=**0.303x**（当时按约 0.5x 推导记失败），客户端 active 恒 false。**当时 B13 记失败**（功能失败，非环境阻塞，§33 原样保留）。2026-12-15 sneak-21e 修复静音首次客户端不同步后复验：141 样本 server `quietSynced/silent/CROUCHING/sneak/active` 141/141，client `quietSynced/silent/CROUCHING/sneak/mirrored` 141/141；压力板重叠 0/21、耕地保留 farmland、移速 0.303x 慢于站立、退出两侧恢复、saveWithoutId 服务端无 Silent、重登无持久污染（client `Silent=true` 为内存镜像不持久化）。按 B13 原矩阵原文“移速降低”判定（未固定 0.5 数值），**B13 改记通过**；当前合计 **63 待测 / 2 阻塞 / 1 失败 / 7 通过**（§34）。
- 2026-12-16 regroup-38b 使 **B07 通过**：新独立世界 `acceptance-regroup-38b`，Dev 为唯一真人玩家，3 只真实 `NoAI=false`/tame/owner=Dev 女仆；真实 W 走到距女仆 43.701/45.743/45.416 格，真实 G 轮盘（指向为合成 `mouseMoved`，非 OS 光标）选 regroup；353 采样连续覆盖 137 tick、AABB 0 重叠、最小中心距 2.040，到达转 follow；再真实 W 走 10.789 格，267 采样连续覆盖 75 tick 仍 follow；server arrived 仅 seq 6 一条，client 瞬时消息未取得（缺口）。旧 `regroup-24`/`regroup-38` 为历史（§38）。
- 2026-12-17 boat-41 使 **B17 通过**（复核 boat-07）：单人 + 3 只真实女仆隔离世界，真实上船 `[Dev,Yuki]`、W 驾驶 4.048 格、LeftShift 下船首帧干岸、再登船；原版 18 次攻击销毁船 `boatCount=0`，女仆销毁后首帧落干岸 `(-92.5,69,83.5)`，随后随落水玩家短时入浅水（无伤害），最终三只干岸 hp20 follow、女仆 3 无重复；三张 PNG 仅第一人称世界视角，无清晰女仆/状态面板，`aboard/wait_seat/follow` 来自 JSON；B18 补 wait_seat/同成员补位仍待测（§41）。
- 2026-12-17 boat-42b 使 **B18 通过**：单人 + 3 只真实女仆在隔离世界 `acceptance-regroup-38b`，Mira 先 `hold` 使唯一候补为 Sora；实际满座 `[Dev,Yuki]`（`hasFreeSeat=false`、2 人），Sora 干燥石岸 16 采样 `wait_seat`/`vehicle=null`、maxStep 0.2014、无车/无传送/叠座，HUD 截图显示 `Boat full · 1 waiting`；队册解绑原乘客 Yuki 后同一 Sora 自动补乘，server 乘客 `[Dev,Sora]`、提示消失（`B18_boat_full_refill_client.png`）；矩阵“出现空位后可正常上船”满足，不同候补交替/第二真人/航行位移未覆盖，B18 记通过（§42）。
- 2026-12-17 b04-25 单人验证 **B04 保持阻塞**：既有隔离世界 `acceptance-regroup-38b` 单人 Dev，先将 Mira 设 `dusk` 并解绑 Sora 腾出名额（count 2：Mira=dusk、Yuki=dawn），server 世界生成真实 `EntityMaid` M4 `187cd180...`（tame/owner=Dev、NoAI=true）后编入，server/client 均 count 3、M4 `group=dawn`、Mira `dusk`、Yuki `dawn`（未复制 dusk）；队册截图 `B04_new_maid_group_client.png` 显示 3/3 与 M4 行；正常 `mc.stop()` 重启同一世界重进后 server/client 仍 count 3、M4 `dawn`、Mira `dusk`、Yuki `dawn`，世界女仆 4 只 UUID 无重复，重登截图 `B04_new_maid_group_relogin_client.png`；`003-mute` 失败探针保留、`verifyHotDebug` 成功（b04-25 未归档 clean build 日志）。单人验证结果保留，但原矩阵 B04 前置明确为 P2 的未编入女仆，仅 Dev 单客户端不能替代真实第二玩家，缺真实第二玩家记阻塞；§28 roster-15 的 B04 部分保留为前置历史（§43）。
- 2026-12-17 c06-edge-01/c06-feedback-01 使 **C06 通过**：`c06-edge-01` 新隔离世界真实 V 四方向建标、Field map 4/16 四方向 pin 均在 chart 内、Remove 同步、4 个有效标记正常停服重登一致，超远/未加载以公开 `Markers.add` 诊断（`out_of_bounds`/`unloaded`/`invalid_position`，不钳制不加载），暴露真实越界 V/TeamWire 仅 `no_target` 缺越界提示；`c06-feedback-01` 新隔离世界回归，服务端仅改 `Markers.java`（`pickFailure`）并新增 `MarkersPickTest` 5 用例，`clean build verifyHotDebug` 成功、46 tests 全过（jar 217282 B、89 条目、sha256 `48a357f8…`），真实 V/TeamWire 指向已加载越界石块返回 `out_of_bounds`、count/ids 不变、HUD 英文 `Outside world bounds`/中文 `位置超出世界边界`，普通空中 `no_target`，望远镜沿射线 93.5 格进入未加载区块仍 `no_target`、`hasChunkAt/chunkNow=false`、`loadedChunks 961→961`；临时 border/方块/视距/语言/HUD/options/EULA 恢复、各轮正常 `mc.stop()` 保存退出。限制：单人集成服务器；地图不闪烁仅 3 次采样 chart 区像素差 0 与 DOM 稳定，无帧级插桩；超远/未加载坐标无真实 UI 输入入口；`c06-edge-01` 2 条与 `c06-feedback-01` 3 条脚本探针错误及新世界内角色死亡/复活原样保留（§48）。
- 本报告不声称 73 项通过，也不把协议层成功或 DOM click 等同于完整验收通过。
- 2026-12-14 21:21–21:27 的“当前版本复验”保留在 §9；2026-12-15 roster-01 证据见 §10 和 `acceptance-runs/roster-01/`。
- 第二次烟测前已恢复 hot-debug 的 target-local 边界，并完成 `clean build`：39 tests、0 failures、0 errors、0 skipped。该结果只作为构建/单测证据，不作为运行通过，也不改变验收矩阵状态。

> 当前矩阵以 §63 的 **20 通过 / 49 待测 / 4 阻塞 / 0 失败** 为准（§63 `b16-sit-02` 按原矩阵 B16 坐下/重进/起立使 B16 改记通过；§61 `e04-interrupt-01` 第二轮使 E04 改记通过，其 19 通过 / 50 待测 / 4 阻塞 / 0 失败为 B16 通过前历史；§60 `e08-guard-01` 按原矩阵 E08 使 E08 改记通过，其 18 通过 / 51 待测 / 4 阻塞 / 0 失败为 E04/B16 通过前历史；§59 `e05-timeout-01` 按原矩阵 E05 超时死亡使 E05 改记通过，其 17 通过 / 52 待测 / 4 阻塞 / 0 失败为 E08/E04/B16 通过前历史；§56 `e06-totem-01` 按原矩阵 E06 玩家目标使 E06 改记通过，其 16 通过 / 53 待测 / 4 阻塞 / 0 失败为 E05 通过前历史；§55 `e02-auto-01` 按原 E02 使 E02 改记通过，其 15 通过 / 54 待测 / 4 阻塞 / 0 失败为 E06 通过前历史；§54 `e01-fx-02` 按原 E01 使 E01 改记通过，其 14 通过 / 55 待测 / 4 阻塞 / 0 失败为 E02 通过前历史；§53 `e01-player-rescue-01` 为修复前单人子场景归档、当时 E01 待测属历史；§51 的 13 通过 / 56 待测 / 4 阻塞 / 0 失败 为 E01 通过前历史，§51 `c01-point-01` 仅为 C01 单人点位标记子场景归档，C01 原矩阵未满足、仍阻塞，不改变计数；§50 `c03-resource-01` 仅为 C03 单人资源标记子场景归档，C03 原矩阵未满足、仍待测，不改变计数；§49 `c02-entity-01` 仅为 C02 单人子场景归档，C02 原矩阵未满足、仍待测，不改变计数；§48 `c06-edge-01`/`c06-feedback-01` 按原矩阵使 C06 改记通过；§48 为 C06 通过归档，§47 的 12 通过 / 57 待测 / 4 阻塞 / 0 失败为 C06 通过前历史值，§43/§44/§45 的 11 通过 / 58 待测 / 4 阻塞 / 0 失败为 G06 通过前历史值）；§47 `g05-hud-01` 仅补 G05 部分证据，G05 整项仍待测、§47 归档时矩阵与计数不变（12 通过 / 57 待测 / 4 阻塞 / 0 失败）；§46 `g06-hudscale-01` 按原矩阵使 G06 改记通过；§45 `g08-ui-01` 仅验证本地化切片，G08 整项仍待测，不改变矩阵状态，§42 的 59/3/0/11 是 b04-25（B04 记阻塞）前的历史值，§41 的 60/3/0/10 是 boat-42b（B18 通过）前的历史值，§38–§40 的 60/3/1/9 是 boat-41（B17 通过）前的历史值，§37 的 61/3/1/8 是 regroup-38b 前的历史值，§35 与 §34 的 62/2/1/8、63/2/1/7 是 A02 升级阻塞与 obstacle-22 前的历史值，§33 的 63/2/2/6 是 21e 前的历史失败记录，§28–§32 的 64/2/1/6 是 B13 前的历史值，§22–§27 的 68/2/1/2 是 roster-15/callboat-18 前的历史值，§15–§21 的 70/2/1/0 是 markers-13 前的历史值，§14 的 69/2/2 是 boat-06 前的历史值，§9–§13 中出现的 71/2/0 是 boat-05 前的历史值。历史小节中的旧统计/旧待测结论仅作历史；最新通过 A01、B03、A08、B07、B13、B14、B16、B17、B18、C04、C05、C06、E01、E02、E04、E05、E06、E08、F04、G06，无失败条目（boat-06 的 B17 失败记录保留为历史；§44 的 b16-01 失败归档保留为历史），阻塞 A02、A07、B04、C01，其余 49 项待测。

为什么只有这些条目通过：A01（roster-15 新建隔离世界、DOM click 建队、重复 `already_in_team` 不产生第二队、server 回读、队册/HUD 截图）、B03（M1 dusk→dawn 与 select 集合、M2/M3 不变）、A08（第 4 只 `maid_limit` 明确反馈、原 3 只不变、解绑后可换入、server 回读）均满足原矩阵明文，未把物理鼠标当作额外前提；F04（boat-05 空船/载客、callboat-17/17b/17c/17d 同 UUID 实移/载客 `no_boat`/无目标不消耗/1200 tick，callboat-18 `chat_early.png` 一次性通知且 mid/late 无重复）满足全部既有期望；C04/C05 满足既有期望（C04 的 ≤5 tick 是事后比较口径，不是原矩阵保证；C05 保留 markers-13 删除补建与 feedback-18 上限 HUD 共同证据，未替换）；C06 满足原矩阵既有期望（`c06-edge-01` 新世界真实 V 键 4 方向创建与 4/16 地图、DOM 采样与重进 4 标记一致；修复前真实 V/TeamWire 越界目标返回 `no_target` 且仅显示 `No eligible target`，缺 `out_of_bounds` 提示；修复后仅改 `Markers.java` 并新增 `MarkersPickTest` 5 用例，`c06-feedback-01` 新世界真实 V/TeamWire 越界返回 `out_of_bounds` 且中英文 HUD `Outside world bounds`/`位置超出世界边界`、普通空中 `no_target`、Spyglass 未加载射线 `no_target` 不强制加载，标记 count/ids 不变；公开 API 超远诊断、非物理输入、无逐帧闪烁仪器等限制见 §48）；B13（sneak-21e 141 样本双端姿态/静音同步、server active 141/141、压力板 0/21、耕地保留、速度 0.303x 满足原文“移速降低”、恢复/重登无持久污染）满足全部既有期望（21b/21c 历史失败保留）；B14（obstacle-22 300 tick 无进展判失败、墙 132/132 完好且不穿墙/瞬移、无无限抖动与自动重试循环、拆墙重发到达距离 1.4357≤2）满足原矩阵原文（不额外要求 `nav.isStuck=true`；初轮 `teleportTo` 探针中止仅作失败探针保留）；B17 由 boat-41 按原文（上船随船、安全下岸、不复制/消失、船毁安全退出）通过（boat-06 历史失败保留）；B18 由 boat-42b 按原文（满座拒绝、留岸边不消失/不传送/不叠座、空位后正常上船、提示明确）通过；B04 虽由 b04-25 取得单人证据（M4 未显式设组默认 dawn、女仆数 2→3、正常停服重进保持、未复制其他女仆分组），但原前置明确为 P2 的未编入女仆，仅 Dev 单客户端不能替代真实第二玩家，记阻塞。其余不记通过：C02 缺真实 P2、实体区块卸载重载、退出重进一致性（`c02-entity-01` 仅单人子场景，见 §49）；C03 缺多人/P2 交互/耗尽（`c03-resource-01` 仅单人子场景、未做资源耗尽/数量变化与退出重进，见 §50）；A07/B04/C01 缺真实第二玩家记阻塞：C01 虽由 `c01-point-01` 取得单人子场景证据（新隔离世界真实 GLFW V 键创建空地点位、server/client/地图同 ID 完整字段、同目标重复 V `duplicate` 不增 ID、DOM 点击地图 Remove 后 server/client/地图/世界消失、队长 DOM Disband 后 `markers.<team>` 清除且旧标记 unmark `not_in_team`），但原矩阵前置明确 T1 有 P1、P2，期望包含 P2 查看、队内可见、非队员不可见、删除后双方消失及退出重进，仅 Dev 单人无法替代真实第二玩家，**C01 保持阻塞、不宣称通过**（见 §51）；F05/G03/G04/G05 等证据不完整/未测（G05 仅安全非致命牛攻击与 ChatScreen/TeamBookScreen 界面代理，真实 NPC/女仆对话与 OS 物理键盘未测），记待测；E01 由 `e01-fx-02` 修复后单人影音/粒子回归补充（双方各一次挥手+6 粒子、重复请求无重播、提示各一次、60 tick/30%/1200 tick、物品所有权保持），主代理按原 E01（只要求 P1 与 M1）裁决通过，实测日志异常与边界见 §54；E02 由 `e02-auto-01` 新隔离世界真实绑定女仆 M1 实测（M1 从 6.099 格自动趋近到 2.398 格、连续 60 tick 进度、玩家 HP 6.0/20、guard=2416、重进保持、down/rescue 提示 server/client 各一次，009/204 探针失败原样保留、171 误读已纠正），主代理裁决通过，见 §55；E06 由 `e06-totem-01` 实测（新隔离世界单人 Dev + 真实绑定 M1，单次致命伤后 P1 主/副手图腾 2→1、HP 1.0、吸收 8.0、无敌 20→0、无独立物品冷却、原版图腾统计 0→1 激活一次、未倒地无会话，P1 自救 `invalid_target`、未倒地 M1 救援 `not_down`、M1 未受致命伤）满足原矩阵玩家目标，主代理裁决通过，见 §56；E05 由 `e05-timeout-01` 超时死亡实测满足原矩阵并主代理裁决通过，见 §59；E04 第二轮由 `e04-interrupt-01`、E08 由 `e08-guard-01` 实测通过，见 §61/§60；B16 由 `b16-sit-02` 实测满足原矩阵（真实潜行右键坐下/起立、坐姿时 go 不打断 Resting→Failed、正常停服重进 server 姿态/位置/碰撞正常、起立后 go 移动 4.644 格 arrived），主代理裁决通过，见 §63（§44 的 b16-01 未通过归档保留为历史）。

## 3. 启动、端点与运行设置

### 3.1 启动

在 target 目录使用 JDK 21 启动：

```powershell
cd D:\work\TacticalTeam\TacticalTeam\targets\neoforge-1.21.1
.\gradlew.bat runClient --console=plain
```

最终 Mod List 包含：ApricityUI 1.3.2、AutoJS 1.0.2、Rhino 2101.2.7-build.81、SimpleBedrockModel 2.6.4、Tactical Team 1.0.0-SNAPSHOT、TACZ 1.2.0-hotfix2、Touhou Little Maid 1.5.4。KubeJS 未安装，AutoJS 使用自带 Rhino 内核。

### 3.2 health

- 20:24:31 `GET http://127.0.0.1:28641/health` → `ok`
- 20:35:06 `GET http://127.0.0.1:28641/health` → `ok`

### 3.3 status

`status` 是 MCP 工具调用，不是 `eval_js`，因此没有 `isError/ok` 字段。

20:24:31（主菜单，世界尚未加载）原始返回：

```json
{"serverInfo":{"name":"autojs","title":"AutoJS","version":"1.0.2"},"endpoints":{"bindAddress":"127.0.0.1","port":28641,"mcpPath":"/mcp","url":"http://127.0.0.1:28641/mcp"},"sides":[{"side":"server","registered":false,"available":false,"state":"this game instance has no such side"},{"side":"client","registered":true,"available":true,"state":"client side running AutoJS's own Rhino kernel (KubeJS is not installed), so KubeJS globals, events and script files are not available here"}],"limits":{"evalTimeoutMs":15000,"maxResultChars":100000,"tokenRequired":false,"logEval":true},"note":"eval_js runs a snippet on the chosen side's main thread through KubeJS. Registering event handlers, recipes, tags or commands from a snippet silently does nothing (KubeJS writes the refusal to logs/kubejs/<side>.log instead of raising), registry objects cannot be registered at runtime, and globals defined by a snippet are discarded on reload."}
```

20:26:20（世界加载后）原始返回：

```json
{"serverInfo":{"name":"autojs","title":"AutoJS","version":"1.0.2"},"endpoints":{"bindAddress":"127.0.0.1","port":28641,"mcpPath":"/mcp","url":"http://127.0.0.1:28641/mcp"},"sides":[{"side":"server","registered":true,"available":true,"state":"server side running AutoJS's own Rhino kernel (KubeJS is not installed), so KubeJS globals, events and script files are not available here"},{"side":"client","registered":true,"available":true,"state":"client side running AutoJS's own Rhino kernel (KubeJS is not installed), so KubeJS globals, events and script files are not available here"}],"limits":{"evalTimeoutMs":15000,"maxResultChars":100000,"tokenRequired":false,"logEval":true},"note":"eval_js runs a snippet on the chosen side's main thread through KubeJS. Registering event handlers, recipes, tags or commands from a snippet silently does nothing (KubeJS writes the refusal to logs/kubejs/<side>.log instead of raising), registry objects cannot be registered at runtime, and globals defined by a snippet are discarded on reload."}
```

20:32:58 最终 `status` 与 20:26:20 相同：server/client 均 `registered:true`、`available:true`，均为 Rhino 内核。`server` 侧是单人世界的集成服务器，不是专用服务器。

### 3.4 background

`status` 之后的第一条 client eval（20:24:52）：

```json
{"ok":true,"side":"client","elapsedMs":3,"type":"undefined","value":"undefined","diagnostics":["AutoJS background debug mode on: mouse released, no screen opened, the world keeps ticking"]}
```

20:35:32 的复跑探针再次执行 `AutoJS.background(true)`，返回同样的 `ok:true` 和 diagnostics。退出前没有调用 `AutoJS.background(false)`；后台模式随 `mc.stop()` 和进程退出结束。

### 3.5 静音与失焦

第一次用 JS number 调用 `OptionInstance.set` 失败（脚本写法问题，不是 mod 失败）：

```json
{"ok":false,"side":"client","elapsedMs":44,"error":"EvaluatorException: Can't find method net.minecraft.client.OptionInstance.set(number). (autojs-eval#1)","stack":["TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.DefaultErrorReporter.runtimeError(DefaultErrorReporter.java:67)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.Context.reportRuntimeError(Context.java:93)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.Context.reportRuntimeError(Context.java:133)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.Context.reportRuntimeError1(Context.java:105)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.NativeJavaMethod.call(NativeJavaMethod.java:341)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.Interpreter.interpretLoop(Interpreter.java:988)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.Interpreter.interpret(Interpreter.java:372)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.InterpretedFunction.call(InterpretedFunction.java:72)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.Context.callSync(Context.java:1142)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.Context.doTopCall(Context.java:1159)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.InterpretedFunction.exec(InterpretedFunction.java:83)","TRANSFORMER/rhino@2101.2.7-build.81/dev.latvian.mods.rhino.Context.evaluateString(Context.java:464)","TRANSFORMER/autojs@1.0.2/com.sighs.autojs.neoforge.rhino.RhinoRuntime.eval(RhinoRuntime.java:58)","TRANSFORMER/autojs@1.0.2/com.sighs.autojs.neoforge.rhino.RhinoEngine.eval(RhinoEngine.java:47)","TRANSFORMER/autojs@1.0.2/com.sighs.autojs.engine.EngineSideBackend.lambda$eval$0(EngineSideBackend.java:32)","TRANSFORMER/autojs@1.0.2/com.sighs.autojs.neoforge.backend.AbstractGameThreadBackend.lambda$submit$0(AbstractGameThreadBackend.java:38)","... 25 more frames"]}
```

改用 `java.lang.Double` 后成功（20:25:13）：

```json
{"ok":true,"side":"client","elapsedMs":7,"type":"string","value":"{\"volume\":\"0.0\",\"pauseOnLostFocus\":false}"}
```

`run/options.txt` 对应值为 `soundCategory_master:0.0`、`pauseOnLostFocus:false`、`guiScale:0`、`lang:en_us`。退出后音量仍为 0.0，未恢复默认。

### 3.6 退出

20:33:08 主运行以 `mc.stop()` 正常退出（世界已保存）；20:35:32–20:36:24 的复跑探针重新打开 `New World`，读取一次 server Snapshot 后再次 `mc.stop()`。退出后端口 28641 关闭（20:40:37 `curl` 返回 `Failed to connect`）。

## 4. Eval 清单

日志检索口径：游戏归档日志会重编号，`2026-12-14-N.log.gz` 的 `N` 不是运行序号，`latest.log` 也会随下次启动变化。本节及 §5 只按时间段和 eval 内容核对：主运行 20:24–20:33、第一次退出探针 20:34、20:35 复探针 20:35–20:36、第二次烟测 21:21–21:27。

`isError` 是 MCP 返回的外层错误标记；`ok` 是 `text` 内层 JSON 的字段。`diagnostics` 只有两条 `background(true)` 有；失败 eval 返回 `error`/`stack`，没有 `diagnostics` 字段。

### 4.1 主验收段（20:24:52–20:33:08）

| # | 时间 | side | 脚本目的 | isError | ok | diagnostics | 关键返回 |
|---|---|---|---|---|---|---|---|
| 2 | 20:24:52 | client | 开启 AutoJS 后台调试 | false | true | `["AutoJS background debug mode on: mouse released, no screen opened, the world keeps ticking"]` | `value=undefined` |
| 3 | 20:25:02 | client | 设置主音量 0（number 调用） | true | false | —（error/stack） | `EvaluatorException: OptionInstance.set(number) not found` |
| 4 | 20:25:13 | client | 用 Double 重试静音并保存 | false | true | — | `volume=0.0, pauseOnLostFocus=false` |
| 5 | 20:25:23 | client | 读取 `where`/`ui`/`snapshot` | false | true | — | `TitleScreen`，窗口 854×480 |
| 6 | 20:25:32 | client | 枚举标题界面控件类名（`getClass`） | true | false | —（error/stack） | `TypeError: Cannot find function getClass` |
| 7 | 20:25:42 | client | 枚举标题界面按钮文本 | false | true | — | `Singleplayer`、`Multiplayer`、`Mods`… |
| 8 | 20:25:52 | client | 模拟点击 `Singleplayer` | false | true | — | `CreateWorldScreen` |
| 9 | 20:26:09 | client | 模拟点击 `Create New World` | false | true | — | `LevelLoadingScreen` |
| 11 | 20:26:59 | client | 发送 `create` 建队 | false | true | — | `sent create` |
| 12 | 20:26:59 | server | 回读建队后的 Snapshot | false | true | — | `team=94b7772e…`、`players=1`、`maids=0` |
| 13 | 20:27:13 | client | 探测 AutoJS 截图 API | false | true | — | `undefined / undefined / function` |
| 14 | 20:28:59 | client | 发送 `refresh` | false | true | — | `sent refresh` |
| 15 | 20:28:59 | client | 回读 ClientState | false | true | — | `result=ok`、`seq=2`、`team=94b7772e…`、`players=1`、`maids=0` |
| 16 | 20:30:28 | client | 发送未知动作 `bogus_action` | false | true | — | `sent bogus_action` |
| 17 | 20:30:28 | client | 回读拒绝码 | false | true | — | `result=invalid_action`、`seq=3` |
| 18 | 20:30:39 | client | 发送 `mark` 并读取准星目标 | false | true | — | `grass_block`、`[-6,107,14]`、`distance=11.5` |
| 19 | 20:30:39 | client | 回读标记 | false | true | — | `marks=1`、`id=675cbf31…` |
| 20 | 20:30:51 | client | 发送 `support`/`discover` | false | true | — | `sent support discover` |
| 21 | 20:30:51 | client | 回读支援状态 | false | true | — | `result=locked`、三项 `unlocked:0b` |
| 22 | 20:31:05 | client | 发送 `disband` | false | true | — | `sent disband` |
| 23 | 20:31:05 | server | 回读解散后的 Snapshot | false | true | — | `team=""`、`players=0`、`maids=0` |
| 24 | 20:31:05 | client | 回读解散后的 ClientState | false | true | — | `result=ok`、`team=""`、`marks=0` |
| 25 | 20:31:19 | client | 截图 `before.png` | false | true | — | `exists=true`、`size=417355` |
| 26 | 20:31:29 | client | 模拟 H 键按下 | false | true | — | `H pressed` |
| 27 | 20:31:29 | client | 模拟 H 键松开并读 screen | false | true | — | `TeamBookScreen` |
| 28 | 20:31:52 | client | 读取 AUI Document/DOM | false | true | — | `documentPresent=true`、`disposed=false`、空队 DOM |
| 29 | 20:32:03 | client | 截图 `roster.png` | false | true | — | `exists=true`、`size=233430` |
| 30 | 20:32:17 | client | 模拟 ESC 关闭队册 | false | true | — | `esc sent` |
| 31 | 20:32:17 | client | 模拟 G 键按下 | false | true | — | `G pressed` |
| 32 | 20:32:17 | client | 读轮盘 screen | false | true | — | `CommandWheel` |
| 33 | 20:32:25 | client | 截图 `wheel.png` | false | true | — | `exists=true`、`size=348946` |
| 34 | 20:32:25 | client | 模拟 G 键松开并读 screen | false | true | — | `screen=none` |
| 36 | 20:33:08 | client | `mc.stop()` 正常退出 | false | true | — | `stopping` |

### 4.2 收尾/复跑探针（20:34:32–20:36:24）

| # | 时间 | side | 脚本目的 | isError | ok | diagnostics | 关键返回 |
|---|---|---|---|---|---|---|---|
| 37 | 20:34:32 | client | 第一次复跑探针退出 | false | true | — | `stopping probe` |
| 41 | 20:35:32 | client | 复跑探针开启后台调试 | false | true | `["AutoJS background debug mode on: mouse released, no screen opened, the world keeps ticking"]` | `value=undefined` |
| 42 | 20:35:40 | client | 复跑点击 `Singleplayer` | false | true | — | `SelectWorldScreen` |
| 43 | 20:35:58 | client | `openWorld("New World")` | false | true | — | `opening New World` |
| 45 | 20:36:24 | server | 复跑回读 Snapshot | false | true | — | `team=""`、`players=0`、`maids=0`、`now=8732` |
| 46 | 20:36:24 | client | 复跑探针退出 | false | true | — | `stopping final` |

### 4.3 失败 eval 说明

只有 #3 和 #6 是 `isError:true`，都是 Rhino 脚本写法问题，不是 mod 业务失败：

- #3：`OptionInstance.set(number)` 找不到方法；改用 `java.lang.Double` 后 #4 成功。
- #6：Rhino 不暴露 `getClass()`；去掉后 #7 成功。

## 5. 关键证据

以下 `value` 为返回 `text` 中 `value` 字段解析后的内容；原始 `text` 未修改。脚本原文按 §4 的日志检索口径，在 `run/logs/` 归档中按时间段和 eval 内容核对：主运行 20:24–20:33、第一次退出探针 20:34、20:35 复探针 20:35–20:36；不引用 `latest.log` 或归档序号。

### 5.1 空队：建队、刷新、解散、复跑

建队后 server Snapshot（#12）：

```json
{"snbt":"{badges:0,candidates:[],formation:\"fan\",invite:\"\",leader:\"380df991-f603-344c-a090-369bad2a924a\",maids:[],nearby:[],now:925L,players:[{hp:20.0f,id:\"380df991-f603-344c-a090-369bad2a924a\",max:20.0f,name:\"Dev\",online:1b,same:1b,x:-5.5d,y:106.0d,z:2.5d}],self:\"380df991-f603-344c-a090-369bad2a924a\",support:[{action:\"discover\",cooldown:0L,unlocked:0b},{action:\"share_supply\",cooldown:0L,unlocked:0b},{action:\"call_boat\",cooldown:0L,unlocked:0b}],team:\"94b7772e-8113-4f42-9993-6de3736bdbf9\",until:0L}","team":"94b7772e-8113-4f42-9993-6de3736bdbf9","players":1,"maids":0}
```

解读：队伍 `94b7772e-8113-4f42-9993-6de3736bdbf9` 已创建；`leader` 与 `self` 都是 `380df991-f603-344c-a090-369bad2a924a`；`players` 只有该玩家；`maids` 为空；`formation=fan`；`badges=0`；三项支援均 `unlocked:0b`、`cooldown:0L`；`invite` 为空。

client 刷新回读（#15）：

```json
{"result":"ok","action":"refresh","seq":2,"team":"94b7772e-8113-4f42-9993-6de3736bdbf9","players":1,"maids":0}
```

解散后 server Snapshot（#23）：

```json
{"result_team":"","team_empty":false,"players":0,"maids":0,"snbt":"{badges:0,candidates:[],formation:\"\",invite:\"\",leader:\"\",maids:[],nearby:[],now:5829L,players:[],self:\"380df991-f603-344c-a090-369bad2a924a\",support:[{action:\"discover\",cooldown:0L,unlocked:0b},{action:\"share_supply\",cooldown:0L,unlocked:0b},{action:\"call_boat\",cooldown:0L,unlocked:0b}],team:\"\",until:0L}"}
```

注意：`team_empty:false` 是脚本写法问题（对 Java String 用了 `team.length===0`，取到的是方法引用而不是长度），不是状态矛盾。实际字段 `result_team` 为 `""`，SNBT 中 `team:""`、`players:[]`、`maids:[]`。

client 解散回读（#24）：

```json
{"result":"ok","action":"disband","team":"","marks":0}
```

复跑探针在重新打开 `New World` 后回读（#45）：

```json
{"team":"","players":0,"maids":0,"now":8732}
```

这说明解散后的空队状态在本次复跑中仍然为空；但它不是正式的 A06/A12 重启持久化测试，因为复跑探针没有重新建队、没有第二玩家，也没有执行完整停服/启动流程。

### 5.2 非法动作

发送未知动作 `bogus_action`（#16），client 回读（#17）：

```json
{"result":"invalid_action","action":"bogus_action","seq":3}
```

这只证明未知动作被拒绝，不是 A07“越权操作”的证据；A07 需要 P1/P2/P3 的真实角色关系。

### 5.3 标记

准星目标（#18）：

```json
{"look":{"reach":48.0,"type":"block","block":"minecraft:grass_block","pos":[-6.0,107.0,14.0],"face":"north","distance":11.5}}
```

标记回读（#19）：

```json
{"result":"ok","action":"mark","marks":1,"mark":"{author:\"380df991-f603-344c-a090-369bad2a924a\",dimension:\"minecraft:overworld\",id:\"675cbf31-6929-4fb6-833e-c7be7fcf39f3\",kind:\"place\",name:\"Grass Block\",same:1b,until:6486L,x:-5.5d,y:107.62000000476837d,z:14.0d}"}
```

标记字段：`author` 为 P1，`dimension=minecraft:overworld`，`id=675cbf31-6929-4fb6-833e-c7be7fcf39f3`，`kind=place`，`name=Grass Block`，`until=6486L`，坐标 `(-5.5, 107.62, 14.0)`。本次只验证了 P1 创建；没有 P2 可见性、非队员不可见、删除、TTL 到期或上限测试。解散时 client `marks` 回到 0，是解散清理的结果，不是 TTL 结果。

### 5.4 支援锁定

发送 `support`/`discover`（#20），client 回读（#21）：

```json
{"result":"locked","action":"support","support":"[{action:\"discover\",cooldown:0L,unlocked:0b},{action:\"share_supply\",cooldown:0L,unlocked:0b},{action:\"call_boat\",cooldown:0L,unlocked:0b}]"}
```

`badges=0` 时 `discover` 返回 `locked`，三项支援均 `unlocked:0b`。本次只尝试了 `discover`，没有尝试 `share_supply`/`call_boat`，也没有取得徽记或提升等级，因此没有验证逐级解锁和 60 秒冷却。

### 5.5 H 队册 AUI DOM

H 键按下/松开后 screen 为 `com.merrysnow.tacticalteam.client.TeamBookScreen@261052ac`（#27）。AUI 文档与 DOM 回读（#28）：

```json
{"screen":"com.merrysnow.tacticalteam.client.TeamBookScreen@261052ac","documentPresent":true,"disposed":false,"players":"—","maids":"—","badges":"—","formation":"阵型 · —","listHtml":"<div class=\"empty\">暂无队伍 / NO TEAM</div>"}
```

`documentPresent=true`、`disposed=false`；`players/maids/badges` 均为 `—`；`formation` 为 `阵型 · —`；列表为空态 `暂无队伍 / NO TEAM`。DOM 查询发生在 20:31:52，队伍已在 20:31:05 解散，所以这是空队状态，不是建队后的状态。

截图 `roster.png` 显示左侧四个页签（队伍/TEAM、地图/MAP、协作/SYNC、设置/SETUP）、顶部“队伍状态”、三张卡片均为 `—`、中间“暂无队伍 / NO TEAM”。本次没有逐页遍历，也没有第二玩家/3 只女仆/2 个标记的数据。

### 5.6 G 轮盘

G 键按下后 screen 为 `com.merrysnow.tacticalteam.client.CommandWheel@3a00cdcb`（#32）：

```json
{"screen":"com.merrysnow.tacticalteam.client.CommandWheel@3a00cdcb","where":"in a GUI screen: Command wheel (CommandWheel)"}
```

截图 `wheel.png` 显示四个瓣：上方 `Go to`、右侧 `Guard`、下方 `Regroup`、左侧 `Hold`；中心为 `×`；底部为 `Release to cancel`。松开 G 后（#34）：

```json
{"screen":"none","where":"playing in minecraft:overworld at -6,106,2, no screen open"}
```

轮盘关闭后没有残留遮罩。本次没有指向任一瓣执行命令，没有验证 client 预测与 server 执行一致，也没有验证冷却项置灰；轮盘打开时队伍已解散，没有可执行目标。轮盘文案为英文，队册为中文，这是观察到的现状，不作为通过/失败结论。

### 5.7 第一次烟测的三个 PNG

| 文件 | 完整路径 | 大小（bytes） | 分辨率 | 模式 | sha256 | 内容 |
|---|---|---:|---|---|---|---|
| `before.png` | `D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/screenshots/before.png` | 417355 | 854×480 | RGBA | `e6e8c8baf5b5aecc021d05357b166a4d03e8bdc817b979cde2ea6e73d576d5f9` | 第一人称世界画面；无队伍 HUD；右上角教程 toast “Move with W, A, S and D / Jump with Space” |
| `roster.png` | `D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/screenshots/roster.png` | 233430 | 854×480 | RGBA | `57c2abb462d24537a0fb9c5527a04172527daa3cef1fed6a8c204bebc65d8583` | `TeamBookScreen`；四个页签；空态“暂无队伍 / NO TEAM”；players/maids/badges 均为 `—` |
| `wheel.png` | `D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/screenshots/wheel.png` | 348946 | 854×480 | RGBA | `4b89e24e6cfa5c124e7267e7c53ae9d91ba7eda0a20b005020c3f0050481492d` | `CommandWheel`；四瓣 Go to/Guard/Regroup/Hold；中心 `×`；底部“Release to cancel” |

三张图均由 `net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())` + `NativeImage.writeToFile(精确路径)` 写出。AutoJS 1.0.2 没有 `AutoJS.takeScreenshot`（#13 返回 `undefined|undefined|function`），所以没有使用该 API。截图未删除、未修改。

## 6. 未覆盖与阻塞

- **EULA**：`targets/neoforge-1.21.1/run/eula.txt` 内容为 `false`。本次没有改成 `true`，没有代用户接受，没有写入任何 EULA 同意。客户端 + 集成服务器在 `eula=false` 下运行；专用服务器未启动，H05 干净安装未测试。
- **无真实第二玩家**：server Snapshot 的 `players` 只有 `Dev`（`380df991-f603-344c-a090-369bad2a924a`）。没有第二账号、第二客户端、NPC、召唤物或复制客户端。A02–A12 的多人项、D 组同步、C01/C08 的队内可见性、G03 的双人数据等都没有覆盖。
- **女仆未测**：`maids=0`、`nearby=[]`，没有女仆实体。A08/A09 的编成上限、B 组指令/跟随/阵型/载具、E 组救援、F03/F04 的补给/空船等都没有覆盖。
- **救援未测**：没有构造倒地/濒死状态，E01–E08 全部未执行。
- **专用服务器未测**：本次 `server` 侧是单人世界的集成服务器，不是 dedicated server；A12、H05 及任何需要独立服务端权威状态的项都没有覆盖。
- **第一次烟测未执行 clean build**：H01–H05 未作为验收项执行。`build/libs` 中 20:10 的 jar 是第一次烟测准备阶段的产物，不作为 H01 证据。第二次烟测前的 `clean build`/39 tests 见 §9，它只作为构建/单测证据，不作为运行通过。
- **其他未覆盖**：重复建队、邀请/接受/过期、队长转交、退队、权限矩阵、标记删除/TTL/上限/地图边缘/旁观、同步准备/同 tick/冷却、徽记成长、支援逐级解锁与 60 秒冷却、HUD 显隐/缩放/分辨率、中英文切换、干净安装。以上均保持“待测”。
- **运行限制**：`AutoJS.background(false)` 未在退出前调用；主音量保持 0.0，未恢复默认；KubeJS 未安装，`kubejs_log`/KubeJS 事件不可用；轮盘英文、队册中文的混排未处理。

## 7. `docs/ACCEPTANCE.md` 状态映射

> **历史快照（截至 2026-12-15 roster-01 后，并非当前）**：下表仅保留当时（roster-01 取证时）的映射与数字，不是当前验收矩阵状态；当前状态以文首最新状态行与 §63 为准（20 通过 / 49 待测 / 4 阻塞 / 0 失败）。表中的“当时状态”不得当作当前状态引用。

2026-12-14 的旧状态与 2026-12-15 roster-01 后的当时状态如下；旧 67 待测 / 6 阻塞 / 0 通过保留为历史，roster-01 后为 71 待测 / 2 阻塞 / 0 通过。

| 条目 | 2026-12-14 旧状态 | 当时状态（2026-12-15 roster-01 后） | 复核结论 | 证据 |
|---|---|---|---|---|
| A01 空队创建 | 阻塞 | 待测 | roster-01 的队册已有 `Create squad`；DOM `Element.click()` 建队成功，但不是物理鼠标；未重复建队。实现存在、取证不完整，记待测，不记通过、不记外部阻塞 | §10；`acceptance-runs/roster-01/evidence/12-dom-click-create.json`、`13-team-created.json` |
| A07 越权操作 | 阻塞 | 阻塞 | 无真实第二玩家；`invalid_action` 不是越权证据 | §5.2 |
| C01 点位标记 | 阻塞 | 阻塞 | 仅 P1 创建成功；无 P2 可见性/删除测试，缺真实第二玩家 | §5.3 |
| F05 支援解锁顺序 | 阻塞 | 待测 | 仅等级 0 的 `discover` 返回 `locked`；无徽记/等级。实现存在、取证不完整，记待测，不记通过、不记外部阻塞 | §5.4 |
| G03 队册 4 页 | 阻塞 | 待测 | roster-01 只看了 Roster 与 Command settings；Map/Coordination 未逐页，P2 实时更新未测。实现存在、取证不完整，记待测，不记通过、不记外部阻塞 | §10；`empty-roster.png`、`full-roster.png`、`settings.png` |
| G04 轮盘 | 阻塞 | 待测 | 仅打开/四瓣/关闭；未指向任一瓣、未验证执行与冷却。实现存在、取证不完整，记待测，不记通过、不记外部阻塞 | §5.6 |

旧 A01 结论记录的是 2026-12-14 当时队册没有创建按钮；roster-01 的队册已有 `Create squad`，因此按新证据重新评估，但 DOM click 仍不是物理鼠标，A01 不记通过。boat-05 后 B17/B18 记失败；boat-06 后 B17 仍失败、B18 改待测；markers-13 后 C04/C05 通过，当前合计 68 待测 / 2 阻塞 / 1 失败 / 2 通过，见 §22；feedback-18 复核 C04/C05 仍通过、C05 证据替换为 feedback-18，计数不变，见 §27。

## 8. 复现要点

1. target 目录用 JDK 21 执行 `.\gradlew.bat runClient --console=plain`；确认 Mod List 含 AutoJS 1.0.2 与 Rhino 2101.2.7-build.81。
2. `GET http://127.0.0.1:28641/health` 应为 `ok`；`status` 应显示 client/server 两侧 `available:true`（世界加载后 server 才可用）。
3. `status` 后第一条 client eval 必须是 `AutoJS.background(true)`；本次在 20:24:52 执行并返回 diagnostics。
4. 每条 eval 用 MCP `tools/call`/`eval_js`，检查外层 `isError` 与内层 `ok`；失败项保留 `error`/`stack`。
5. server 侧用 `Snapshot.build(AutoJS.player())` 回读；client 侧用 `ClientState.state()` 回读；UI 用 `getLinkedDocument()`/DOM 查询。
6. 截图用 MC `Screenshot.takeScreenshot` + `NativeImage.writeToFile`；不要用不存在的 `AutoJS.takeScreenshot`。

## 9. 当前版本复验（2026-12-14 21:21–21:27）

> 本节是第二次、当前版本的单客户端烟测，作为“非矩阵冒烟证据”追加。§1–§8 的旧证据、旧截图和旧结论全部保留；本节记录 2026-12-14 当时状态（67 待测 / 6 阻塞 / 0 通过），roster-01 后见 §10。

### 9.1 运行窗口与环境

- 21:21 开始准备；游戏日志从 21:22:40 启动，21:27:41 由 `mc.stop()` 正常退出；`runClient` 结束为 `BUILD SUCCESSFUL in 5m 17s`、`EXIT=0`，存档完成，28641 端口关闭。
- target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；KubeJS 未安装；端点 `127.0.0.1:28641`；`run/eula.txt` 仍为 `eula=false`，未修改、未代接受；未启动专用服务器。
- `verifyHotDebug` 成功，解析出 `AutoJS-neoforge-1.21.1-1.0.2.jar` 和 `rhino-2101.2.7-build.81.jar`。
- 启动后 `GET /health` 返回 `ok`。主菜单 `status` 中 server 侧 `available:false`（“this game instance has no such side”），client 侧 `available:true`；世界加载后 server/client 均 `registered:true`、`available:true`，均为 Rhino 内核；`final-status.json` 与后者一致。

### 9.2 第一条 eval：background 与静音

日志证明 21:23:25.510 的第一条 client eval 是 `AutoJS.background(true)`：

```text
21:23:25.510 [AutoJS-Mcp/INFO] [AutoJS/Eval/]: [client] AutoJS.background(true)
21:23:25.515 [Render thread/INFO] [AutoJS/Rhino/]: AutoJS background debug mode on: mouse released, no screen opened, the world keeps ticking
```

`01-background.json` 记录：

```json
{"ok":true,"side":"client","elapsedMs":0,"type":"undefined","value":"undefined","diagnostics":["AutoJS background debug mode on: mouse released, no screen opened, the world keeps ticking"]}
```

说明：该文件的 `isError` 为 `null`，因为第一次保存时提取脚本没有给缺失的 `isError` 补默认值；原始成功返回没有 `isError` 字段，`ok:true`。日志已证明 21:23:25 的第一条 eval 就是 `background(true)`；21:24:04 用同一脚本复跑并成功把 `01-background.json` 落盘。退出前没有再调用 `background(false)`。

静音第一次用 JS number 失败：

```json
{"ok":false,"side":"client","elapsedMs":31,"error":"EvaluatorException: Can't find method net.minecraft.client.OptionInstance.set(number). (autojs-eval#1)"}
```

改用 `java.lang.Double.valueOf(0.0)` 后成功，`03b-mute.json` 返回 `value:"0.0"`、`ok:true`、`isError:false`。这次脚本只 `set` 并回读，没有显式 `options.save()`；`run/options.txt` 中 `soundCategory_master:0.0` 仍是上一轮已写入的值。

### 9.3 Mod List 与 TeamWire 专服隔离

启动日志的 Mod List：

```text
ApricityUI 1.3.2 (apricityui)
AutoJS 1.0.2 (autojs)
Minecraft 1.21.1 (minecraft)
NeoForge 21.1.234 (neoforge)
Rhino 2101.2.7-build.81 (rhino)
SimpleBedrockModel 2.6.4-neoforge-mc1.21.1 (simplebedrockmodel)
Tactical Team 1.0.0-SNAPSHOT (tacticalteam)
Timeless & Classics Guns: Zero 1.2.0-hotfix2 (tacz)
Touhou Little Maid 1.5.4-neoforge+mc1.21.1 (touhou_little_maid)
```

没有 KubeJS。client eval `02c-modlist.json` 的 `AutoJS.mods()` 也返回同样的 9 个 id：

```text
apricityui, autojs, minecraft, neoforge, rhino, simplebedrockmodel, tacticalteam, tacz, touhou_little_maid
```

`02-modlist` 与 `02b-modlist` 是同一探测的中间结果（`AutoJS.mods()` 返回 Java 数组，直接 `JSON.stringify` 只得到类型名；`02b` 确认是 `[object JavaArray]`），以 `02c` 为准。

TeamWire 的专服隔离是源码级检查，不是专服运行验证。`TeamWire.register` 在非 client 侧注册的是空的 clientbound handler：

```java
if (FMLEnvironment.dist.isClient()) {
    registrar.playToClient(STATE_TYPE, State.CODEC, TeamWire::onState);
} else {
    registrar.playToClient(STATE_TYPE, State.CODEC, (payload, context) -> { });
}
```

因此专用服务器仍注册通道用于协商，但不会把 `TeamWire::onState` 注册为 clientbound 处理器；`ClientState` 只在该客户端分支被引用。serverbound 的 `onAction` 只调用 `Dispatch.handle`。本次运行日志中没有 TeamWire/Tactical Team 的注册失败或异常；仅有的 ERROR 是 ApricityUI 打包内 `SKILL.md` 无效路径的既有噪音，另有开发环境 mixin refmap WARN。`16-snapshot.json` 的 `dist` 为 `"CLIENT"`，说明本次仍是集成服务器，不是 dedicated server；专服运行路径没有实测。

### 9.4 refresh 与 invalid_action

server 直接调用 `Dispatch.handle(..., "refresh", ...)`（`05-server-refresh.json`）：

```json
{"player":"Dev","action":"refresh","dispatched":true}
```

client `TeamWire.state()` 回读（`05b-client-readback.json`，原始 `value`，保留 SNBT 的 `L`/`0b` 后缀）：

```text
{action:"refresh",badges:0,candidates:[],comm:[],down:[],formation:"",invite:"",lastPulse:[],leader:"",maids:[],marks:[],nearby:[],now:9583L,players:[],pulseAt:0L,result:"ok",self:"380df991-f603-344c-a090-369bad2a924a",seq:1L,signals:[],support:[{action:"discover",cooldown:0L,unlocked:0b},{action:"share_supply",cooldown:0L,unlocked:0b},{action:"call_boat",cooldown:0L,unlocked:0b}],syncUntil:0L,team:"",until:0L}
```

server 发送未知动作（`06-server-invalid.json`）：

```json
{"player":"Dev","action":"bogus_action","dispatched":true}
```

client 回读（`06b-client-invalid-readback.json`）：

```json
{"action":"bogus_action","result":"invalid_action","seq":2}
```

`invalid_action` 只证明未知动作被拒，不是权限矩阵或多人验收证据；本次仍只有 `Dev` 一个玩家。

### 9.5 H 队册与 AUI DOM

H 键按下/松开后打开 `com.merrysnow.tacticalteam.client.TeamBookScreen@722debf5`（`08-h-release.json`）。AUI 文档与 DOM 回读（`09-aui-document.json`）：

```json
{"screen":"com.merrysnow.tacticalteam.client.TeamBookScreen@722debf5","documentPresent":true,"disposed":false,"players":"—","maids":"—","badges":"—","formation":"阵型 · —","listHtml":"<div class=\"empty\">暂无队伍 / NO TEAM</div>"}
```

`documentPresent:true`、`disposed:false`；`players/maids/badges` 均为 `—`；`formation` 为 `阵型 · —`；列表为空态 `暂无队伍 / NO TEAM`。这是空队状态，没有队员、女仆、徽记或标记数据。关闭队册后 `11-close-book.json` 返回 `screen:"none"`。

### 9.6 G 轮盘

G 键按下后打开 `com.merrysnow.tacticalteam.client.CommandWheel@7574fa0`（`13-g-open.json`）：

```json
{"screen":"com.merrysnow.tacticalteam.client.CommandWheel@7574fa0","where":"in a GUI screen: Command wheel (CommandWheel)"}
```

松开 G 后（`15-g-release.json`）：

```json
{"screen":"none","where":"playing in minecraft:overworld at -6,106,2, no screen open"}
```

轮盘关闭后无残留遮罩。本次没有指向任一瓣执行命令，没有验证 client 预测与 server 执行一致，也没有验证冷却项置灰；当前队伍为空，没有可执行目标。

### 9.7 截图与证据目录

本次新增两张截图，旧 `before.png`/`roster.png`/`wheel.png` 未删除、未覆盖：

| 文件 | 完整路径 | 大小（bytes） | 分辨率 | 模式 | sha256 | 内容 |
|---|---|---:|---|---|---|---|
| `current-roster.png` | `D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/screenshots/current-roster.png` | 233430 | 854×480 | RGBA | `60c0a91dc8edf261841ab5aaf466e5d1788728fa5fdad3caf10e05880050e524` | 队册“暂无队伍 / NO TEAM”、四个页签、空卡片；21:26 写入 |
| `current-wheel.png` | `D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/screenshots/current-wheel.png` | 341772 | 854×480 | RGBA | `8af0ef9c7a3262f18919c5a1920802dbcb55ca41432e30604f356fe120cacbb0` | G 轮盘 Go to/Guard/Regroup/Hold、中心 `×`、底部 `Release to cancel`；21:26 写入 |

`current-roster.png` 与旧 `roster.png` 字节数相同（都是 233430），但 sha256 不同（旧图 `57c2abb...`，新图 `60c0a91...`），修改时间为本次 21:26；不能按字节数把它当成旧图复用。`current-wheel.png` 与旧 `wheel.png` 的字节数和 sha256 都不同。

eval 证据目录：

```text
D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/autojs-evidence/current-2026-12-14/
```

共 23 个 JSON：`01-background.json`、`02-modlist.json`、`02b-modlist.json`、`02c-modlist.json`、`03-mute.json`、`03b-mute.json`、`04-openworld.json`、`05-server-refresh.json`、`05b-client-readback.json`、`06-server-invalid.json`、`06b-client-invalid-readback.json`、`07-h-press.json`、`08-h-release.json`、`09-aui-document.json`、`10-roster-png.json`、`11-close-book.json`、`12-g-press.json`、`13-g-open.json`、`14-wheel-png.json`、`15-g-release.json`、`16-snapshot.json`、`17-quit.json`、`final-status.json`。每个 eval 文件保留 `isError`、`ok`、`diagnostics`、`error`、`stack`、`value` 和原始 `raw`。

关键 eval 的 `isError/ok`：

| 文件 | side | isError | ok | 关键返回 |
|---|---|---|---|---|
| `01-background.json` | client | `null`（无错误字段） | true | `undefined`，diagnostics 为 background 开启 |
| `02c-modlist.json` | client | false | true | 9 个 mod，含 autojs/rhino，无 kubejs |
| `03-mute.json` | client | true | false | `OptionInstance.set(number)` 失败 |
| `03b-mute.json` | client | false | true | `0.0` |
| `04-openworld.json` | client | false | true | `opening` |
| `05-server-refresh.json` | server | false | true | `Dev`/`refresh`/`dispatched:true` |
| `05b-client-readback.json` | client | false | true | `result:"ok"`、`seq:1`、`team:""` |
| `06-server-invalid.json` | server | false | true | `Dev`/`bogus_action`/`dispatched:true` |
| `06b-client-invalid-readback.json` | client | false | true | `invalid_action`、`seq:2` |
| `07-h-press.json` | client | false | true | `H pressed` |
| `08-h-release.json` | client | false | true | `TeamBookScreen@722debf5` |
| `09-aui-document.json` | client | false | true | `documentPresent:true`、`disposed:false`、空队 DOM |
| `10-roster-png.json` | client | false | true | `exists:true`、`size:233430` |
| `11-close-book.json` | client | false | true | `screen:"none"` |
| `12-g-press.json` | client | false | true | `G pressed` |
| `13-g-open.json` | client | false | true | `CommandWheel@7574fa0` |
| `14-wheel-png.json` | client | false | true | `exists:true`、`size:341772` |
| `15-g-release.json` | client | false | true | `screen:"none"` |
| `16-snapshot.json` | server | false | true | overworld、tick 2858、1 名玩家 |
| `17-quit.json` | client | false | true | `stopping` |
| `final-status.json` | — | — | — | server/client 均 available，Rhino |

`16-snapshot.json` 的 `AutoJS.snapshot()`：

```json
{"side":"server","dist":"CLIENT","where":"in world minecraft:overworld at -6,106,2, no container open","tick":2858,"playerCount":1,"motd":"Dev - New World","dimension":"minecraft:overworld","dayTime":11591,"raining":false,"thundering":false,"difficulty":"NORMAL","player":"Dev","playerPos":"-6,106,2","playerHealth":"20.0/20.0"}
```

### 9.8 构建、单测与 hot-debug 边界

第二次烟测前已把 hot-debug 恢复为 target-local 边界：

- `gradle/target-conventions/hot-debug.gradle` 不再把 AutoJS/Rhino 作为全局 `implementation`；`coordinates` 恢复为 `["com.sighs.autojs:AutoJS-${projectDir.name}:${autojsVersion.get()}", rhino.get()]`，它们重新进入 `hotDebugRuntime`。
- 新增 opt-in 属性 `debug_autojs_runtime_classpath`（默认 false）。只有 NeoForge `moddev` 且 target 显式设为 true 时，才把 `hotDebugRuntime` 接到 `runtimeClasspath`，不再同时挂 `additionalRuntimeClasspathConfiguration`，避免同一 Rhino 出现两条路径（此前的 `rhino`/`rhino.build._81` 重复模块错误）。
- 只有 `targets/neoforge-1.21.1/gradle.properties` 设置 `debug_autojs_runtime_classpath=true`；其他 target 不设置，走原逻辑。`debug_kubejs=` 保持为空。
- `verifyHotDebug` 仍解析 AutoJS/Rhino，输出两个 jar；`clean build` 为 `BUILD SUCCESSFUL`，9 个 task，包含 `compileJava`、`jar`、`sourcesJar`、`test`。
- 测试结果为 39 tests、0 failures、0 errors、0 skipped（`FormationTest` 11、`RescueTimerTest` 10、`RosterTest` 17、`TacticalTeamCommonTest` 1；`build/test-results/test` 的 XML 时间戳为 2026-12-14T13:16:28Z）。
- 构建检查：`compileClasspath` 不含 AutoJS/Rhino；`runtimeClasspath` 各一份；最终 jar 不含 `autojs`/`rhino`/`kubejs`/`jarjar` 条目，`META-INF/neoforge.mods.toml` 不声明调试 mod，生成的 POM 为 `<dependencies/>`。

**这些是构建/单测和配置边界证据，不是 AutoJS 运行通过；以上为 2026-12-14 当时状态（67 待测 / 6 阻塞 / 0 通过），roster-01 后见 §10。**

### 9.9 结论与限制

本次当前版本烟测实际完成的检查项：`background(true)` 为第一条 client eval、静音回读 0.0、Mod List 含 AutoJS/Rhino 且无 KubeJS、refresh/invalid_action 往返、H 队册 AUI 文档与空态 DOM、G 轮盘打开/关闭、两张当前版本 PNG、正常退出并保存世界。证据保存在 `run/autojs-evidence/current-2026-12-14/`。

它仍然不能改变验收矩阵：只有 `Dev` 一个玩家、`team:""`、`players:[]`、`maids:[]`，没有第二真实玩家、没有女仆、没有徽记/标记数据；没有执行任一轮盘瓣；没有 dedicated server；`eula=false` 未代接受。因此 A01/A07/C01/F05/G03/G04 仍是“阻塞”，其余 67 项仍是“待测”，0 项“通过”。本次没有把构建/单测结果写成运行通过，也没有把无队空态写成完整功能通过。

注：以上 67 待测 / 6 阻塞 / 0 通过是 2026-12-14 当时状态；2026-12-15 roster-01 严格复核后见 §7/§10（71 待测 / 2 阻塞 / 0 通过）。

## 10. roster-01 实机补充证据（2026-12-15）

> 本节以 `acceptance-runs/roster-01/` 的真实证据为准，补充队册建队、三女仆编入、formation `row` 和 HUD 记录。§1–§9 的旧证据和 2026-12-14 的 67 待测 / 6 阻塞 / 0 通过保留为历史；本节按严格口径更新相关条目，当前汇总为 71 待测 / 2 阻塞 / 0 通过。

### 10.1 运行与证据目录

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；KubeJS 未安装；端点 `127.0.0.1:28641`；世界 `New World`；只有 `Dev` 一个玩家。
- `run-notes.json` 记录：`verifyHotDebug` 为 `BUILD SUCCESSFUL`，解析出 AutoJS 与 Rhino 两个 jar；本次记录只有 client + 集成服务器，没有 dedicated server 证据。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/roster-01/`。包含 `evidence/` 37 个 JSON（含 `status-menu.json`、`status-world.json`）、`scripts/` 35 个脚本、`run-notes.json`，以及 `empty-roster.png`、`full-roster.png`、`settings.png`、`hud.png`。
- `status-menu.json`：主菜单 server 侧 `available:false`，client 侧 Rhino 可用；`status-world.json`：世界加载后 server/client 均 `available:true`，均为 Rhino 内核。

### 10.2 建队

- `empty-roster.png`（48794 B，854×480）：队册 Roster 页显示 `No active squad` 和 `Create squad` 按钮；`10-dom-empty.json` 读到 `cmd0`“Create squad”，四个页签为 `01 Roster`、`02 Field map`、`03 Coordination`、`04 Command settings`。
- `12-dom-click-create.json` 执行 `d.getElementById("cmd0").click()`，返回 `{"method":"AUIDOM.Element.click","clickedId":"cmd0","beforeText":"Create squad","eventPath":"DOMclick-notMouse"}`。
- **`Element.click()` 不是物理鼠标**：它直接触发元素绑定的 click 监听器；没有 `MouseEvent`、没有鼠标坐标、没有 `Screen.mouseClicked`。`run-notes.json` 的 `clickMethod` 明确记录了这一点。因此这是一条 DOM 级 UI 证据，不是物理鼠标验收。
- `13-team-created.json`：`team=45ebd6b0-b1af-4b32-a208-9b0c7cb89c05`、`leader=380df991-f603-344c-a090-369bad2a924a`、`result=ok`、`action=create`、`maids=0`、`nearby=3`；DOM 变为 Dev + Sora/Yuki/Mira 三行，按钮为 Bind/Disband。
- 没有重复建队，也没有 A01 要求的 `A01_empty_team_client.png`；建队后 0 女仆状态没有单独截图。A01 仍不记通过。

### 10.3 三女仆编入

- `07-spawn-maids.json`：server 侧生成/复用三只女仆，`reused:false`、`alive:true`，Sora `dad95415-668c-4fce-8b81-5613ffb3270e`、Yuki `a27f2abf-8aec-4ed1-a3a0-50229082c46c`、Mira `fd68f211-553b-4dbc-92db-04997c340c70`；脚本同时 `setTame(true,true)`/`setOwnerUUID(P1)`。
- `08-maids-verify.json`：三只均 `owner=P1`、`tame=true`、`hp=20.0`，距玩家约 0.83/4.28/4.85 格。
- 绑定均通过 DOM `Element.click()`：
  - `14-bind-sora.json` 点击 Sora 行按钮 `cmd1`；
  - `16-bind-yuki.json` 点击 Yuki 行按钮 `cmd4`；
  - `18-bind-mira.json` 点击 Mira 行按钮 `cmd6`。
- 回读：`15-after-sora.json` `maids=1`、`nearby=2`；`17-after-yuki.json` `maids=2`、`nearby=1`；`19-after-mira.json` `maids=3`、`nearby=0`。
- `20-teamdata-server.json`：server `TeamData` 回读 `team=45ebd6b0...`、`leader=P1`、`formation=fan`、`players=1`、`maids=3`，三只 `owner=P1`、`group=dawn`。
- `21-client-maids.json`：client 回读三只名字 Sora/Yuki/Mira、`owner=P1`、`group=dawn`、`formation=fan`。
- `full-roster.png`（55289 B，854×480）：队册显示 Dev 与 Sora/Yuki/Mira，三个 `Select`/`Dawn → Dusk`/`Unbind` 按钮，nearby 为空。
- 这只证明“3 只编入 + 默认 dawn + owner P1”；A08 的第 4 只上限拒绝、B01/B02 的 `scope=dawn/dusk` 命令范围都没有测，不能记通过。

### 10.4 formation row

- `23-tab3-click.json` 通过 DOM 点击 `tab3` 打开 Command settings；`24-settings-dom.json` 读到 `Team/Dawn/Dusk` 与 `Fan/Row/Column` 按钮。
- `25-settings.png`（53290 B，854×480）是点击前的设置页；`26-formation-row-click.json` 点击 `cmd4`（Row），`method=AUIDOMclick`。
- `27-formation-verify.json`：client `result=ok`、`action=formation`、`formation=row`。
- `28-formation-server.json`：server `formation=row`、`maids=3`。
- `29-tab0-click.json` 回到 Roster；`30-tab0-verify.json`：标题 Roster、`formation="Row"`、`hasBind=false`、`rows=5`。
- 这只证明阵型状态从 `fan` 切到 `row` 并被 server/client 回读；B10 要求的相对槽位、朝向、移动 10 格、障碍降级都没有测，不能记通过。

### 10.5 HUD

- `31-close-book.json` 用 H 键关闭队册；`32-world-after-close.json` 返回 `screen:"none"`、`where:"playing in minecraft:overworld at -6,106,1, no screen open"`。
- `33-hud-png.json` 写出 `hud.png`（242492 B，854×480）。画面显示 `SQUAD ONLINE 1 P / 3 M`、`BADGES 0`，Sora/Yuki/Mira 三行 `follow`。
- 这只是 HUD 基线截图；G05 的三种显隐模式、重进保持、战斗/对话，G06 的缩放档位都没有测，不能记通过。

### 10.6 脚本失败与限制

- `04-world-check` 第一次尝试是脚本语法错误：`EcmaError: SyntaxError: Unexpected token: N`；失败返回被同名成功重跑覆盖，`04-world-check.json` 是成功结果，不是失败原文。
- `06-ground-probe` 是脚本失败：`EcmaError: ReferenceError: "net" is not defined.`；Rhino 需要 `Java.loadClass`，`06b-ground-probe.json` 是成功重跑。`06-ground-probe.json` 保留为 `isError:true`。
- `09-h-open` 的 `ok:true` 但 `value={"screen":"none"}`：同一 eval 内读取早于下一 client tick，`10-dom-empty.json` 随后确认 `TeamBookScreen` 与文档存在。这是读取时序造成的假阴性，不是队伍册失败。
- 所有点击均为 `Element.click()`，不是物理鼠标；三只女仆是 server eval 生成/复用后绑定，不是自然驯服流程。
- `run-notes.json` 还记录 `run/saves/New World/data/tacticalteam_roster.dat` 中存在 team UUID、三只女仆 UUID 和 formation row；这是 run-notes 的持久化记录，本次没有独立重新加载验证。

### 10.7 严格逐项结论

| 条目 | roster-01 证据 | 结论 | 当时状态（截至 2026-12-15 roster-01，历史快照，非当前） |
|---|---|---|---|
| A01 空队创建 | `Create squad` DOM click → team 45ebd6b0...、0 女仆（20 回读 1 玩家）；非物理鼠标；未重复建队；无 A01 截图 | 实现存在，取证不完整；不记通过、不记外部阻塞 | 待测 |
| A08 每玩家 3 女仆上限 | 3 只编入成功；未测第 4 只拒绝/移除后再编入 | 只覆盖前置，未覆盖上限 | 待测 |
| B01/B02 晨星/晚星组 | 三只均 `group=dawn`；未下达 `scope=dawn/dusk` 命令 | 只观察到默认分组 | 待测 |
| B10 阵型 row | formation `fan → row`，client/server 均回读 row；未测相对槽位/移动/障碍 | 只覆盖状态切换 | 待测 |
| G03 队册 4 页 | Roster/Command settings 两页；Map/Coordination 未逐页；无 P2 实时更新 | 页面数据部分可见，未完整遍历 | 待测 |
| G05 HUD 显隐 | `hud.png` 基线：1P/3M、BADGES 0、三只 follow；未测模式切换 | 只有基线截图 | 待测 |
| F05 支援解锁顺序 | 旧证据仅等级 0 `locked`；本次无新证据 | 实现存在，取证不完整 | 待测 |
| G04 轮盘 | 旧证据仅打开/关闭；本次无新证据 | 实现存在，取证不完整 | 待测 |
| A07 越权操作 | 无第二玩家 | 外部条件不满足 | 阻塞 |
| C01 点位标记 | 仅 P1 创建；无 P2 可见性/删除 | 外部条件不满足 | 阻塞 |

本次没有任何条目达到“全部期望满足”，因此 **0 通过**；A01/F05/G03/G04 从旧的“阻塞”改为“待测”，A07/C01 仍为“阻塞”，其余 67 项本次无新增证据、保持“待测”，没有把未取证项记为通过或外部阻塞；合计 **71 待测 / 2 阻塞 / 0 通过**。

## 11. hud-02 HUD 设置/隐藏/左右/重登/标记补充（2026-12-15）

> 本节只归档 `acceptance-runs/hud-02/` 的现有数据，不新增通过项；§1–§10 保留，状态仍为 71 待测 / 2 阻塞 / 0 通过。**本节及 11.2/11.5 中 G06 的“待测/不记通过”与仅覆盖 normal/small 的描述均为 G06 通过前的前态（2026-12-15 hud-02 历史记录），不代表当前状态；G06 已由 g06-hudscale-01 按原矩阵实测通过，见 §46。**

### 11.1 运行与重登

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；端点 `127.0.0.1:28641`；世界 `New World`；`run-notes.json` 记录 `verifyHotDebug clean build` 成功。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/hud-02/`，包含 `evidence/` 92 个 JSON、`scripts/` 91 个脚本、`run-notes.json` 和 8 张 PNG。
- 重登：`04-relogin-team.json` server 回读 `team=45ebd6b0-b1af-4b32-a208-9b0c7cb89c05`、`formation=row`、三只女仆（Sora/Yuki/Mira）均 `group=dawn`；`07-client-state.json` client 回读同一 team、`row` 和三只名字。run-notes 记录这是重登后的持久化结果。**这只证明队伍/女仆/阵型重登保留，没有证明 HUD 模式在重登后保留。**

### 11.2 HUD 设置、模式、左右

- `11-settings-png.json` 与 `54-settings-retake.json` 的 Command settings 页显示：`Team/Dawn/Dusk`、`Fan/Row/Column`、`Mode: full`、`Size: normal`、`Side: left`、`Markers: on`、`Captions: on`；默认配置为 `MODE=full SIZE=normal SIDE=left MARKERS=on SUBTITLES=on`。
- compact：`66-compact-retake.json` 的配置 `MODE=compact SIDE=left SIZE=normal`；`hud-compact.png` 只显示顶部 `TEAM / LV.0 1P/3M` 条，不显示三只女仆行。
- hidden：`72-hidden-retake.json` 的配置 `MODE=hidden SIDE=left SIZE=normal`；`hud-hidden.png` 无队伍 HUD，也无 WaypointHud 标记；run-notes 明确记录 hidden 同时移除两者。
- full：`56-default-retake.json` 的 `hud-default.png`（432906 B）显示左上完整 HUD、三只 `Follow` 和多个方向标记；`60-vmarker-retake.json` 的 `hud-vmarker.png`（433989 B）在同一 HUD 上多出中心 `14m` 标记。
- small：`78-small-retake.json` 的配置 `MODE=full SIZE=small SIDE=left`；`hud-small.png`（440401 B）为左上小尺寸 HUD。
- right：`84-right-retake.json` 的配置 `MODE=full SIZE=normal SIDE=right`；`hud-right.png`（434129 B）HUD 移到右上。
- 恢复：`88-restore-read.json` 回到 `Mode: full / Size: normal / Side: left / Markers: on / Captions: on`；`90-final-read.json` 的最终配置为 `MODE=full SIZE=normal SIDE=left MARKERS=on SUBTITLES=on`，`screen:"none"`，`tutorial:"NONE"`，`volume:0.0`。
- **点击方式**：Mode/Size/Side 的切换均通过 ApricityUI DOM `b.click()`（证据里 `method:"AUIDOMclick"`），不是物理鼠标；H 键只用于打开/关闭队册，HUD 显隐快捷键未验证。

### 11.3 标记截图与过期观察

- `16-v-press.json` 通过真实 V 键路径发送标记；`15-look.json` 指向 `minecraft:grass_block` `[-6,107,14]`；`17-marker-state.json` 返回 `result=ok`、`action=mark`、`name=Grass Block`、`same=true`；`18/60` 写出 `hud-vmarker.png`（最终 433989 B）。
- `57-marker-check.json` 后来回读 `marks=0`、`result=ok`；run-notes 说明该 V 标记在 60 秒 TTL 后过期，并在 `58-60` 通过 V 键重新创建后重拍。**这是“创建 + 过期观察”，不是 C04 要求的 60 秒前/后边界回读**；没有幽灵点击区域、重登不复活和两端消失时间差的证据。

### 11.4 脚本失败与截图重拍

- `49-toast-api.json` 是唯一 `isError:true`：`WrappedException: ... no such class: net.minecraft.client.gui.components.toasts.ToastManager`；探针用错类名，1.21.1 使用 `ToastComponent`/`Minecraft.getToasts()`。不是 HUD 失败。
- run-notes 记录：原版 tutorial toast 在设置 `tutorialStep=NONE` 后仍残留，用 `Minecraft.getToasts().clear()` 清除后重拍；所有最终 PNG 都不含 tutorial toast。`24/30/36/42` 等早期 JSON 记录的是重拍前尺寸，最终文件以 11.5 表为准。
- 最终 PNG：

| 文件 | 完整路径 | 大小（B） | 分辨率 | 内容 |
|---|---|---:|---|---|
| `roster-full.png` | `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/hud-02/roster-full.png` | 64901 | 854×480 | 队册 Roster，1P/3M/LV.0/Row，Dev + Sora/Yuki/Mira |
| `settings-tab3.png` | `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/hud-02/settings-tab3.png` | 65041 | 854×480 | Command settings，含 HUD Mode/Size/Side/Markers/Captions |
| `hud-default.png` | `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/hud-02/hud-default.png` | 432906 | 854×480 | 左上完整 HUD、三只 Follow、方向标记 |
| `hud-vmarker.png` | `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/hud-02/hud-vmarker.png` | 433989 | 854×480 | 完整 HUD + 中心 14m 标记 |
| `hud-compact.png` | `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/hud-02/hud-compact.png` | 446521 | 854×480 | 仅顶部 TEAM 条，无女仆行 |
| `hud-hidden.png` | `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/hud-02/hud-hidden.png` | 440596 | 854×480 | 无队伍 HUD、无 WaypointHud 标记 |
| `hud-small.png` | `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/hud-02/hud-small.png` | 440401 | 854×480 | SIZE=small、SIDE=left |
| `hud-right.png` | `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/hud-02/hud-right.png` | 434129 | 854×480 | SIDE=right，HUD 在右上 |

### 11.5 对照矩阵的具体判定

- **G05 HUD 显隐 = 待测，不记通过**：compact/full/hidden 三模式均有配置和截图，恢复 full 后内容完整；但“隐藏后无残留可点击区域”没有命中测试；H 键只测了开关队册，HUD 显隐快捷键未验证；“重进保持”只验证了队伍/女仆/row，没有在非默认 HUD 模式下重登；“战斗/对话不强制弹回”未测。
- **G06 HUD 缩放 = 待测，不记通过**：只覆盖 `Size: normal` 与 `Size: small`；截图可见布局，但没有逐档点击命中、文字截断、重进保持和闪烁检测；不能记通过。
- **G03 队册 4 页 = 待测，不记通过**：`roster-full.png`/`settings-tab3.png` 覆盖 Roster 与 Command settings 两页，仍缺 Map/Coordination 两页和 P2 实时更新；4 页完整、无第 5 页未取证。
- **C04 标记过期 = 待测，不记通过**：有 V 标记创建、`hud-vmarker.png` 和 60 秒后 `marks=0` 的过期观察；但没有 60 秒前/后边界回读、无幽灵点击区域、重登不复活和两端消失时间差，不能按 C04 完整判定。
- **C01 点位标记 = 阻塞**：hud-02 的 V 键 Grass Block 标记补充了创建，但仍无真实第二玩家验证 P2 可见/删除，外部条件不满足。
- **G07/G08**：hud-02 没有分辨率矩阵和中英文证据，保持原状态。

本次没有新增“通过”条目；A01/F05/G03/G04 仍为待测，A07/C01 仍为阻塞，其余保持待测，合计 **71 待测 / 2 阻塞 / 0 通过**。

## 12. movement-03 移动/标记/同步补充（2026-12-15）

> 本节只归档 `acceptance-runs/movement-03/` 的现有数据，不新增通过项；§1–§11 保留，状态仍为 71 待测 / 2 阻塞 / 0 通过。

### 12.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；端点 `127.0.0.1:28641`；世界 `New World`；`run-notes.json` 记录 `verifyHotDebug` 成功。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/movement-03/`，包含 `evidence/` 73 个 JSON、`scripts/` 72 个脚本、`run-notes.json` 和 4 张 PNG：`wheel-hold.png` 359176 B、`map-tab1.png` 86903 B、`signals-tab2.png` 88812 B、`signals-pulse.png` 88812 B，均 854×480。
- **两张同步截图完全相同**：`signals-tab2.png` 与 `signals-pulse.png` 都是 88812 B，sha256 均为 `8e771eedfbfa0949c7e038fce2b53433dae6143a67452254fc93a66ca799d331`。`69-signals-clean-png.json` 在同一 eval 内连续写出这两张同状态截图，只能证明画面一致，不能证明 pulse 被触发、闪光或同 tick 结算。
- run-notes 记录测试世界在 y=105 铺设 31×11 草地通道并延伸到 z=26，仅改测试世界的方块。

### 12.2 移动坐标

- hold：`16-hold-state.json` 三只均 `order=hold`、`status=arrived`：Sora `(-3.116,106,1.284)`、Yuki `(-4.803,106,-0.852)`、Mira `(-8.476,107,-0.844)`。
- 玩家移动：`18/19/20` 从 `(-5.901,106,1.855)` 到 `(-5.3,106,11.7)`，水平距离 9.863，`yaw=-2.8500018` 不变；run-notes 说明是 `AutoJS.move(1,0,false,false)` 真实客户端移动，不是传送。
- 移动后 hold：`21-hold-after-move.json` 玩家在 `(-5.3,106,11.7)`；Sora `(-2.12,106,1.62)` 距玩家 10.57，Mira `(-8.32,107,-0.95)` 距 13.0，Yuki `(-4.72,106,-0.8)` 距 12.52。三只没有跟随玩家。
- regroup：`25-regroup-state.json` `result=ok`、`action=regroup`；`26-regroup-after.json` Sora `(-1.78,107,7.49)` 距 5.48，Mira `(-7.18,105,8.55)` 距 3.67，Yuki `(-5.41,106,9.62)` 距 2.08。
- go：`29-lookat-go2.json` 指向 `Grass Block [-5,105,17]`、`face=up`；`33-go-state.json` `result=ok`、`action=go`、`badges=1`；`36-go-final.json` server 最终 Yuki `(-5.66,106,19.01)`、Mira `(-3.62,106,18.24)`、Sora `(-5.22,106,19.41)`；`35-go-client-maids.json` client 三只均 `order=hold`、`status=arrived`。
- `28-lookat-go.json` 是脚本失败：纯 JS 对象被 `AutoJS.lookAt` 拒绝（`needs an entity, a BlockPos or {x,y,z}`）；`29` 改用 `AutoJS.pos` 成功。
- 以上只覆盖一次短距离移动/驻留/集合/前往；没有 server `command.type=GO/STAY/ASSEMBLE`、2 格距离断言、成员权限拒绝、不可达/穿墙/瞬移、威胁自卫、重进或新锚点。

### 12.3 标记与 Map

- `37-v-mark.json` 通过 V 键发送标记；`38-mark-state.json` 出现两枚 `Stick` 标记（`53d39267...`、`a88f43e4...`）；`41-map-png.json` 首次 Map 有三行（Stick、Grass Block、Stick）；`42` 点击 Grass Block 行的 Assign，`43` 返回信号 `b6aeabf0-e713-4925-8e21-9dab75192bc9`、成员 Sora `dad95415...`、`status=wait`。
- `50-signals-pulse-png.json` 第一次 pulse 时该信号槽显示 `lost`；run-notes 说明原 Grass Block 标记已到 60 秒 TTL，随后用第二枚 V 标记重做。
- 第二枚标记 `9405971f-7467-445e-999f-b43b2cb8e12f` 为 Grass Block，约 `(-4.72,106,17.07)`；`57-map2-png.json` 的最终 `map-tab1.png`（86903 B）只剩这一行；`58/59` 重新 Assign，`61/62` ready，`63/64` pulse，`67/68` 取消 lost 槽，最终 `signals=1`、`syncUntil=37747`。
- `map-tab1.png` 显示 Field map 的 Grass Block `-5·106·17` 和 Assign/Remove；`signals-tab2.png` 显示 Coordination 的 Grass Block ready、Toggle ready、Send pulse、Cancel all。**只有 P1**，没有 P2 可见/删除、60 秒边界回读或重登不复活证据。

### 12.4 同步反馈与徽记

- `43-assign-state.json`：`result=ok`、`action=assign`、Sora `status=wait`；`47-ready-state.json`：`action=ready`、`status=ready`；`49-pulse-state.json`：`action=pulse`、`pulseAt=35729`、`syncUntil=35929`、`now=35761`（第一次 pulse，随后因标记 TTL 出现 lost）。
- 第二次：`59` assign Grass Block `wait`；`62` ready；`64-pulse2-state.json`：`result=ok`、`action=pulse`、`pulseAt=37547`、`syncUntil=37747`、`now=37561`、`badges=5`。
- 但 `signals-tab2.png` 与 `signals-pulse.png` 完全相同（见 §12.1），没有闪光/提示/同 tick 截图的差异；也没有 server 会话阶段、执行次数、版本号、自动伤害为 0 的证据。**不能用这两张图证明同步被触发。**
- 徽记：go 后 `badges=1`（bit 1），pulse 后 `badges=5`（bit 1|4），run-notes 说明 pulse 奖励 bit 4 并解锁两个 support Request 按钮；没有首次救援 bit 2、重复事件、3 徽记上限或重进保持的证据。

### 12.5 轮盘与鼠标回调限制

- `09-g-press.json` 打开 `CommandWheel@7a3953b4`；`10-wheel-mouse-left.json` 记录 `glfwSetCursorPos` 后 cursor `[347,240]`，但 `12-wheel-index.json` 的 `index=null`、`dx/dy=null`，左扇区没有被选中；`11-wheel-left-png.json` 的首张轮盘截图没有 hot sector。
- 随后 `13-wheel-left-direct.json` 调用打开轮盘 screen 自身的 `mouseMoved(width/2-60, height/2)` 回调，`14` 重拍 `wheel-hold.png`，`15` 松开 G，`16` 得到 hold 状态。`wheel-hold.png` 显示 Hold 高亮、中心 `04` 和 `Release to confirm`。
- **这是合成鼠标回调，不是 OS 光标/物理鼠标**：`12` 的私有 index 不可观测，GLFW 光标定位没有让轮盘选中左扇区，最终依赖 screen 的 `mouseMoved` 回调。它只证明轮盘 UI 的 Hold 路径，不证明真实鼠标选择。
- 没有中心区松开取消、冷却项置灰、client 预测与 server 执行一致的证据；G04 不能记通过。

### 12.6 对照矩阵的具体判定

- **B05 前往 = 待测**：有 `go` 结果、目标 [`-5,105,17`] 和最终三只坐标；但没有 server `command.type=GO`、≤2 格距离断言、成员权限拒绝、不可达/穿墙/瞬移检查。
- **B06 驻留 = 待测**：有三只 `hold/arrived`、玩家移动 9.86 格后三只仍在原位置附近、未跟随；但玩家只移动 9.86 格（要求 50 格外）、无 server `command.type=STAY`/锚点字段、无威胁/自卫、无重进、无新锚点。
- **B07 集合 = 待测**：有 `regroup` 结果和三只距玩家 2.08/3.67/5.48；但初始未分散到 30 格以上，未验证围绕不重叠、不可达失败、伤害。
- **C01 点位标记 = 阻塞**：V 标记、Map Assign/Remove 和 Coord 信号补充了创建；仍无真实第二玩家验证 P2 可见/删除，外部条件不满足。
- **C04 标记过期 = 待测**：第一次信号槽 `lost` + `marks=0` 只是 TTL 观察；无 60 秒前/后边界回读、幽灵点击区、重登不复活和两端时间差。
- **D01 1 点准备 = 待测**：有 assign/ready/pulse 客户端结果和 pulseAt/syncUntil；但无 server 会话/同 tick 标记/执行次数/伤害，且两张同步截图完全相同不能证明触发；D02/D03/D07/D08 本次没有对应证据，保持待测。
- **F01 徽记成长 = 待测**：仅观察到 go→bit1（badges=1）和 pulse→bit4（badges=5）；无 bit2 救援、重复事件不增长、3 徽记上限和重进保持。
- **G03 队册 4 页 = 待测**：Roster、Field map、Coordination、Command settings 四页现已都有截图；但仍只有 Dev 一个玩家，P2 修改后的实时更新未测，翻页无错位/无第 5 页未验证；不记通过，不记外部阻塞。
- **G04 轮盘 = 待测**：Hold 扇区高亮和 hold 状态有证据；但选择依赖合成 `mouseMoved` 回调，不是 OS 鼠标；无中心取消、冷却、server 一致性。
- 本次没有新增“通过”条目；状态仍 **71 待测 / 2 阻塞 / 0 通过**。

## 13. rescue-04 救援/同步/补给补充（2026-12-15）

> 本节以 `acceptance-runs/rescue-04/` 本轮实际数据为准，不使用历史汇总替代本轮结果；§1–§12 保留，状态仍为 71 待测 / 2 阻塞 / 0 通过。

### 13.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；端点 `127.0.0.1:28641`；世界 `New World`；`run-notes.json` 记录 `verifyHotDebug clean build` 成功，测试前有 `world-backups/rescue-04-New World` 备份。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/rescue-04/`，包含 `evidence/` 92 个 JSON（含 `rescue-samples/` 17 个、`rescue-samples-2/` 14 个采样）、`scripts/` 56 个脚本、`run-notes.json` 和 6 张 PNG：`signals-locked.png` 88938 B、`signals-ready.png` 88345 B、`support-cooldown.png` 88942 B、`downed.png` 402414 B、`rescue-progress.png` 428284 B、`recovered.png` 412303 B，均 854×480。
- 失败/限制：`23-drop-yuki` 和 `37-clear-drop-column` 是脚本失败（`invalid return`、`"net" is not defined`），均有 `23b/37b` 成功重跑；第一次倒地截图未取景，run 2 重拍；第一次脉冲截图时旧标记 TTL 过期显示 lost。

### 13.2 救援（女仆救女仆）

- 触发：将 Mira（run 1）或 Yuki（run 2）传送到 `(10.5,130,0.5)` 上方，用原版坠落伤害触发 `MaidDeathEvent`，由 `Downed` 取消死亡并进入倒地。helper 均为 Sora `dad95415-668c-4fce-8b81-5613ffb3270e`。
- Run 1（Mira `fd68f211...`，17 个采样，原始 `rescue-samples/` 保留，sampler summary 被 run 2 覆盖）：tick 44990 出现 `down`（hp 1.0、badges 5、until 45384、progress 0）；progress 采样 0→56；tick 45120 恢复，`down` 清空、hp 6.0（20 的 30%）、badges 7。
- Run 2（Yuki `a27f2abf...`，14 个采样，`rescue-sampling-summary.json`）：tick 47830 出现 `down`（hp 1.0、badges 7、until 48228、progress 0）；progress 采样 0→50；tick 47950 恢复，hp 6.0、badges 7。
- 截图：`downed.png` 显示 `Yuki +0% 20s`、Sora/Mira Follow；`rescue-progress.png` 显示 `Yuki +32% 16s`、helper Sora 4m；`recovered.png` 显示三只恢复 Follow。
- 已满足：倒地/濒死进入、约 20 秒 `until`、helper 女仆 Sora、进度推进、恢复 20 的 30%（6.0）、首次救援增加 bit 2（5→7）、第二次救援 badges 仍 7。
- 缺项：**E01 要求 P1 在 2.5 格内救 M1，E02 要求 M1 救 P1；本轮是女仆 Sora 救女仆 Mira/Yuki，角色不匹配**；没有 server 会话阶段/截止时间字段、2.5 格/3 秒的精确断言、60 秒防循环窗口、物品/背包/所有权不变、动画/提示次数、超时死亡、图腾、中断、重登、防循环复测。

### 13.3 同步

- 标记 `bfffa7d3-dfac-488c-8209-afbda0ada74d`（Grass Block，约 `-4.69,106,17.01`）经 V 键创建、Map `Assign`；`14-assign-state` signal `wait`；`18-ready-state` `ready`；`20-pulse-state` `result=ok`、`action=pulse`、`pulseAt=42477`、`syncUntil=42677`、`now=42490`、`badges=5`。
- UI 反馈：`signals-locked.png` 显示 Grass Block `wait`、Call nearby boat `Locked`；`signals-ready.png` 显示 `Pulse sent · Cooldown 10 s`、Call nearby boat `Locked`；`support-cooldown.png` 显示 `bfffa7d3… · lost`、Share supplies 51 s、Call nearby boat `Request`（标记 TTL 过期，旧槽 lost）。
- 已满足：客户端 assign/ready/pulse 返回 ok，有 `pulseAt/syncUntil` 和 10 秒 UI 冷却提示。
- 缺项：没有 server 会话阶段/版本号/执行次数/同 tick 标记/伤害为 0 的回读，没有同 tick 多点闪光截图；**不能证明同 tick 触发**。D01/D02/D03/D07/D08 均未达到完整要求。

### 13.4 分享补给与自然恢复

- 解锁状态：`30-support-before.json` 中 `discover`/`share_supply` `unlocked:true`、`call_boat` `unlocked:false`；`39-status.json`（badges 7）中三项均 `unlocked:true`；`47-support-cooldown2-png.json` 中 Call nearby boat 为 `Request`。
- 第一次分享：`32-share-click.json` 点击 DOM 的 `Share supplies Request`（`cmd5`）；`33-share-state.json` `result=ok`、`action=support`、`share_supply.cooldown=1168`；`31-bread-before` bread 3 → `34-share-after` bread 2；Yuki hp 14→19（观测 +5）；`35-support-cooldown` 曾显示 Share supplies 47 s、Call nearby boat Locked（后一次截图覆盖为 `support-cooldown.png` 51 s/Request）。
- 第二次分享（冷却结束后）：`44-share2-click.json` 再次 DOM 点击 Share supplies Request；`45-share2-after.json` `result=ok`、`share_supply.cooldown=1182`；`43-bread-before2` bread 2 → `46-bread-after2` bread 1；Mira hp 8→14（观测 +6）；最终 `support-cooldown.png` 显示 Share supplies 51 s、Call nearby boat Request；`52-final.json` 三项 cooldown 均 0。
- **自然恢复与补给的区分**：补给消耗可确认（bread 3→2→1，两次 `result=ok`，目标 HP 上升）；但 run-notes 明确观测 +5/+6 **包含受伤到补给之间的自然恢复**，补给自身的精确治疗量（run-notes 提到 +4）无法从本次观测隔离。另有旁证：run 2 恢复时 Yuki 6、Mira 15，`52-final` 变为 Yuki 8、Mira 16，期间无补给操作，说明存在自然恢复。因此不能把 +5/+6 全部归因于补给。
- 缺项：没有 P2/P3 真实玩家、非队员拒绝、冷却内再次分享拒绝、重复分享、满包/上限、提示次数、双方背包守恒/所有权记录；F03/F05/F06 均未达到完整要求。

### 13.5 徽记

- `04-state` badges 5；run 1 救援后 `rescue-samples` 末 sample badges 7（5→7，新增 bit 2）；run 2 救援前后均 7（第二救援未再增加）；`39-status`、`52-final` 均 badges 7。
- 已满足：bit 1（到达）、bit 2（救援）、bit 4（同步）组合成 7，HUD 显示 LV.3；第二次救援不再增加。
- 缺项：没有重复到达/重复同步的再次确认、server 事件记录、重进前后一致；F01 不记通过。

### 13.6 对照矩阵的具体判定

| 条目 | 已满足条件 | 缺项 | 判定 |
|---|---|---|---|
| E01 玩家救女仆 | 倒地/20s/进度/恢复 30%/bit2 | helper 是女仆 Sora 不是 P1；无 server 会话、2.5 格/3 秒断言、防循环、物品/动画/提示 | 待测 |
| E02 女仆救玩家 | 女仆 rescue 路径、恢复 30% | victim 是女仆不是 P1；无 P1 倒地、无防循环/提示次数 | 待测 |
| E03–E07 | 无（本轮未覆盖互救/中断/超时/图腾/重登） | 全部未测 | 待测 |
| E08 防循环 | 第二次救援 badges 未增加 | 未在 60 秒窗口内复测、无截止 tick | 待测 |
| D01 1 点准备 | client assign/ready/pulse ok，pulseAt/syncUntil，UI 冷却 10s | 无 server 会话/版本号/执行次数/同 tick 标记/伤害 0/双玩家 | 待测 |
| D02/D03/D07/D08 | 仅 1 点 pulse 与 UI 10s 冷却 | 无 2/3 点、同 tick 并发、冷却内拒绝/服务端剩余/重进 | 待测 |
| F01 徽记成长 | badges 5→7，bits 1\|2\|4，第二次救援仍 7 | 无重复到达/重复同步、server 事件记录、重进保持 | 待测 |
| F03 分享补给 | bread 3→2→1，support ok，HP 上升，冷却 1168/1182 | 观测含自然恢复，精确补给治疗量未隔离；无 P2/P3、冷却内拒绝、满包/上限、提示次数 | 待测 |
| F05 支援解锁顺序 | badges5 时 discover/share 解锁、call_boat 锁定；badges7 时三项 Request | 无逐级升级过程、未解锁拒绝/每项独立 60 秒冷却 | 待测 |
| F06 支援冷却与安全 | share_supply 冷却 1168/1182、UI 51s、最终 0 | 无冷却内重复触发拒绝、跨维度/离线/无目标、消耗/实体检查 | 待测 |

本次没有新增“通过”条目；A07/C01 仍为阻塞，其余保持待测，合计 **71 待测 / 2 阻塞 / 0 通过**。

## 14. boat-05 上下船/满座/呼船补充（2026-12-15）

> 本节以 `acceptance-runs/boat-05/` 本届实际数据为准；B17/B18 为功能失败（不是环境阻塞），F04 证据不完整。§1–§13 保留，但其中的 71/2/0 是 boat-05 前的历史汇总。

### 14.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；端点 `127.0.0.1:28641`；世界 `New World`；`run-notes.json` 记录 `verifyHotDebug BUILD SUCCESSFUL`、`runClient exit 0`。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-05/`，包含 `evidence/` 93 个 JSON、`scripts/` 79 个脚本、`run-notes.json` 和 6 张 PNG：`F04_call_empty_boat_client.png` 78249 B、`B17_boat_board_client.png` 286065 B、`B18_boat_full_client.png` 285730 B、`B17_boat_drive_client.png` 226632 B、`B17_boat_disembark_client.png` 178161 B、`B17_boat_reboard_client.png` 205509 B，均 854×480。
- 测试世界水盆 `x[-8,2] z[33,37]`、水深 y104-105、岸 y106；两只空 Oak Boat：boat1 `75cd3e2c-3334-404a-bdb0-e288252c9ad9`、boat2 `0021974d-404e-4081-b7e6-9fee6c850444`；未强制让女仆上车。

### 14.2 F04 呼叫附近空船（标记，不是实际乘船）

- 空船时：`12-before-call` support 冷却 0、markCount 0；`14-call-boat` DOM 点击 `Call nearby boat Request`；`15-call-state` `result=ok`、`action=support`、`call_boat.cooldown=1189`，只新增标记 `eaa1ffa0-08e8-448f-bcad-688a2fa11cc0`（`Oak Boat`，-3,34）；`13/16` server boat count 1→1（未生成新船）；`17-f04-png` 的 `F04_call_empty_boat_client.png` 显示 `Call nearby boat 59 s`。
- 有乘客时：boat1 有 Yuki/Mira 2 名乘客；`45-call-occupied` 再点击后 `46-call-occupied-state` 返回 `result=no_boat`、`action=support`、`call_boat.cooldown=0`，marks 仍为三枚 Stick、没有新增 Oak Boat 标记；`47-boat-count2` 仍 count 1、passengers 2；`39-support-now` 冷却 0。
- **区分**：F04 的“呼叫”只表现为在既有空船位置新增 Oak Boat 标记并设置冷却；它不生成新船，也不是 B17/B18 的玩家/女仆实际乘船。
- 判定：F04 **待测**。已满足空船 ok、船数不变、占位 no_boat 不消耗/不加标记；缺 server 支援 id/状态/冷却回读（只有 client TeamWire state）、精确 1 名乘客与独立无空船场景、完整 60 秒冷却验证。

### 14.3 B17 上下船

- 上船：`51b-mount-boat2` 正常 right-click interact 返回 SUCCESS；`54-board-server` boat2 乘客 `[Dev, Sora]`（Sora 经跟随逻辑自动上船）；`boat-sampling-summary` 12 个采样显示 boat2 z33.1→37.31、Sora z33.64→36.91，Sora 是乘客。
- 驾驶：`58/59` `AutoJS.move` 后 boat2 z37.31，乘客仍 `[Dev, Sora]`；`60-drive-png` 写出 `B17_boat_drive_client.png`。
- HUD 误报：`53-board-client` 与截图显示 Sora 在骑乘中仍为 `status=follow`、`order=follow`，从未显示 aboard；`B17_boat_board_client.png` 和 `B17_boat_reboard_client.png` 的 HUD 也是 Sora/Yuki/Mira 全部 Follow。
- 下车：真实 Shift 键因 `AutoJS.move` 占用键盘输入未下车；`67/68` 通过原版 `ServerboundPlayerInputPacket` shift=true/false 包下车。`69-dismount-check3` server `playerVehicle=null`、boat2 空、玩家在 `(-4.77,106,38.73)` 岸上；`70-after-dismount` Sora 在 `(-2.71,105.48,35.69)` 浅水，不是安全干岸；`71-dismount-png` 为 `B17_boat_disembark_client.png`。
- 再上船：`72/73` 正常 right-click 后 `[Dev, Sora]`，仍是同一只 Sora，没有不同候补女仆。
- 未验证：船被破坏时安全退出（`36/37` 12 次快速攻击后 boat1 仍存在）；跨维度/重登。
- 判定：B17 **失败**。下船到安全岸点不满足（Sora 落浅水），且 HUD 状态误报为 follow；不是环境阻塞。

### 14.4 B18 船满座与抢座

- 自动抢船/抢座：`28-mount-check`/`41-full-attempt-check`/`54-board-server` 显示 boat1 在玩家上船前已有 Yuki、Mira 两只女仆乘客，玩家 `playerVehicle=null`；这与 B18 前置“船上有 P1 与 M2”不符，run-notes 称原因未确定（可能 TLM AI 或 Movement 路径）。
- 满座尝试：`40-full-player-attempt` 玩家 right-click 满座 boat1，客户端 interact 返回 `SUCCESS`；`41-full-attempt-check` server `playerVehicle=null`、乘客仍 `[Yuki, Mira]`，无叠座/传送；但没有明确客户端拒绝提示。
- boat2 满座：`51b/52b/54` boat2 为 `[Dev, Sora]`；没有第三只空闲女仆做“移走 1 人后由不同女仆补位”，`72/73` 再上船仍为同一只 Sora。
- 未验证：不同候补女仆的单座替换、座位数记录、其他满座边界。
- 判定：B18 **失败**。客户端返回 SUCCESS 而 server 未接受座位且无明确提示；抢座前置不满足；不是环境阻塞。

### 14.5 状态汇总

- B17 **失败**（功能失败：下船落浅水、HUD 误报）；B18 **失败**（功能失败：抢座、客户端 SUCCESS 假象/提示不明确、单座替换未验证）；F04 **待测**（标记/船数/占位行为有证据，缺 server 支援状态等）。F04 的“呼船只标记现有船未移动”按矩阵没有明文要求船移动，记录为行为观察，不据此单独判失败。
- boat-05 实际记录了 4 个失败现象：F04 呼船只新增 Oak Boat 标记未移动、B18 boat1 被 Yuki/Mira 抢座、B18 满座客户端 SUCCESS 但 server 未上船、B17 Sora 下船落浅水且 HUD 仍 follow。按矩阵条目归并后只有 B17/B18 两项失败（F04 仍待测），不是把 4 个现象各算一项。
- A07/C01 仍 **阻塞**（无真实第二玩家）；A01/F05/G03/G04 仍 **待测**；其余保持 **待测**。boat-05 时合计 **69 待测 / 2 阻塞 / 2 失败 / 0 通过**；boat-06 后见 §15，为 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**；没有 73 项通过。旧 71/2/0 是 boat-05 前的历史汇总。

## 15. boat-06 船随动/满座/重登下船补充（2026-12-15）

> 本节只归档 `acceptance-runs/boat-06/` 的现有证据；§1–§14 保留为历史。strict 口径：B17 只认可船随动、乘员状态、空位补乘实测；B18 满座等待仅能用 server 乘客状态间接确认，缺满载全员位置/客户端明确拒绝，记待测。当前合计 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

### 15.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；端点 `127.0.0.1:28641`；世界 `New World`（沿用 boat-05 水盆/岸、同队 badges 7、三只女仆）；无源码修改、无 EULA 改动、未新生成实体；使用既有 boat1 `75cd3e2c-3334-404a-bdb0-e288252c9ad9` 与 boat2 `0021974d-404e-4081-b7e6-9fee6c850444`。
- 会话读取自 boat-05 存档时玩家已在 boat2、Sora 在船上；玩家离开后通过正常交互重新上船，进入空位补给/跟随上船流程。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-06/`，含 `evidence/` 68 个 JSON（含 `boat-samples/` 8 个采样与 `boat-sampling-summary.json`）、`scripts/` 65 个脚本、`run-notes.json` 和 4 张 PNG，均 854×480：
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-06/boat_full_hud.png`（198049 B）
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-06/boat_refill_hud.png`（221180 B）
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-06/dry_shore_dismount.png`（272541 B）
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-06/signal_ui.png`（91936 B）
- 所有检查 `isError=false`、`ok=true`、无 diagnostics；退出 `screen:"none"`、`volume:0.0`，`stop()` 正常保存退出、exit code 0、28641 关闭。

### 15.2 B17 上下船（仅认可的实测）

- **船随动**：`boat-sampling-summary.json` 8 个采样（约 0.4 s）显示 boat2 z 37.3→34.66，乘客 Yuki z 36.91→34.31 随船移动，乘客列表 `[Dev, Yuki]`，`playerVehicle=0021974d-...`；client 状态 Yuki 保持 `aboard`、Sora/Mira `wait_seat`（`boat-samples/sample-001..008.json`）。
- **乘员状态**：`06-status.json` 重登后 `Sora=aboard, Yuki=wait_seat, Mira=wait_seat`；`15-reboard-status.json`、`23-refill-status.json` 状态为 `Yuki=aboard`、`Sora/Mira=wait_seat`，与 server 乘客列表一致（`16-reboard-server.json`、`24-refill-server.json` 均为 `["Dev","Yuki"]`）。不再把 HUD 状态简单等同 follow。
- **空位补乘**：玩家与 Yuki 离开 boat2 后，玩家正常 right-click 空 boat2（`22-reboard-empty.json` 返回 `SUCCESS`），Yuki 经跟随逻辑补乘，server `24-refill-server.json` 乘客 `[Dev,Yuki]`；`boat_refill_hud.png` 记录该 HUD 状态。
- 其他：`07-unauth-boat1-check.json` 显示空 boat1 无乘客且附近 Mira 距 1.96 未擅自上船；`33-dry-check.json`、`28-dry2.json` 记录新登船后玩家离船时 Yuki/Mira 在干岸草地（feet/head air、非流体），`dry_shore_dismount.png` 为对应截图。按本轮口径这些不扩展为 B17 完整通过。

### 15.3 B18 满座等待（仅间接确认，待测）

- `run-notes.json` 与 `23/24` 记录 boat2 满座 `[Dev, Yuki]` 时 Sora、Mira 报告 `wait_seat`，`boat_full_hud.png` 显示满座/等待 HUD；server 乘客状态仅能间接说明船满（[Dev, Yuki]）且第三、四只未在乘客列表，缺少满载时全员位置回读与客户端明确拒绝提示。
- 未做不同候补女仆单座替换、座位数记录与明确拒绝文本验证；严格按“证据不完整/未执行完整”记 **待测**，不记失败、不记外部阻塞。

### 15.4 存档已有乘客重登后未安全下船（问题记录）

- run-notes `relogin_edge_anomaly`：重登时玩家与 Sora 直接载入 boat2，但 Sora 缺少 `Movement lease.autoVehicle` 记录；玩家离船后 Sora 未走 `dismountToShore` 路径，落在水中 `(-2.8,105.56,35.73)`；`13-shore-check.json` 记录 `feetFluid=true`、ground `Water`。随后 `wait_seat` 期间她仍在水中 `(-2.39,104.6,35.04)`（`33-dry-check.json`：block `[-3,104,35]`、feet/head 非空气、feet/head 为流体、ground `Stone`）。新上船后由跟随补乘的 Yuki 在离船时则到干岸草地，说明问题局限于存档已有乘客重登场景。
- 这也是 B17 “下船到安全岸点”期望仍不满足的依据；B17 记 **失败**（功能失败，非环境阻塞）。船被破坏时安全退出仍未验证。

### 15.5 其他观察与限制

- 驾驶后键盘 Shift 被 `AutoJS.move` 安装的 `AutoJSInput` 截获，离船使用 `mc.player.input.shiftKeyDown` / `ServerboundPlayerInputPacket` 通道（`30/31`），不是 OS 键盘物理按键；未编辑 server 骑乘/位置字段。
- 同步 UI：`37-marks` 首枚 V 标记落在船实体（Oak Boat）上后 `lost`；第二枚 Grass Block 标记经 tab1 Assign（成员 Yuki `a27f2abf-...`）、ready、pulse 成功（`62-pulse-state.json`：`result=ok`、`pulseAt=80231`、`syncUntil=80431`），`63-signal-ui-png.html` 显示 `Pulse sent · Cooldown 10 s` 与旧的 lost 行；`signal_ui.png` 为截图。仅归档，不改变 D/F 项状态。
- 状态统计：B17 **失败**（1 条）；B18 由失败改 **待测**；F04 保持待测；A07/C01 仍 **阻塞**；A01/F05/G03/G04 与其余仍 **待测**。合计 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**，无 73 项通过。

## 16. boat-07 重登复验补充（2026-12-15）

> 本节只归档 `acceptance-runs/boat-07/` 的现有 JSON 与截图，不新增通过条目；保留 B17 历史失败，仅确认本轮已覆盖的重登保留与安全下船子步骤，未测船破坏等不算全过。合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

### 16.1 运行与证据核实

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；端点 `127.0.0.1:28641`；世界 `New World` 既有存档；无 server 位置/乘客字段编辑、无 EULA 修改、无专用服务器。`run-notes.json` 记录 `clean build + verifyHotDebug` 成功（39 tests、0 failures；`evidence/build.log` 为 `BUILD SUCCESSFUL`）。两次 `runClient` 日志为 `evidence/runclient.log` 与 `evidence/runclient-relogin.log`，均正常保存退出。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-07/`，`evidence/` 26 个编号 JSON + `status-*.json` 等状态文件 + 2 个运行日志 + `build.log`；`scripts/` 17 个脚本、`mcp_call.py` 与 `relogin-reused-scripts.json`（含重登复用脚本清单）；4 张 PNG 均 854×480：
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-07/initial_reload_state.png`（303809 B，`06-initial-png.json`）
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-07/pre_relogin_ride.png`（173588 B，`12-pre-relogin-png.json`）
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-07/reload_same_boat.png`（183803 B，`18b-reload-png.json`）
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-07/after_dismount.png`（224367 B，`25-after-dismount-png.json`）
- JSON 核实：编号证据均 `isError=false`、`ok=true`、`diagnostics=null`（`01/14-background` 例外为 `diagnostics` 后台调试开启）；两次启动首条 client eval 均为 `AutoJS.background(true)`，静音回读 `volume=0.0`。注意 `26-stop.json` 的返回值文本沿用了 `stopping pre-relogin`，只是脚本文案，退出日志已正常保存。

### 16.2 原存档状态（并非最初同船）

- `04-initial-state.json`：首次启动打开既有存档时 Dev 在 `(-5.2,106.09,34.11)`、`vehicle=null`，boat2 `0021974d-404e-4081-b7e6-9fee6c850444` 乘客 `[]`，Sora 在 `(-5.94,106,38.83)`、`vehicle=null`；`05-initial-status.json` 显示 Sora/Yuki/Mira 均 `status=follow`。因此原存档最初不是“Dev 与 Sora 同船”，不能直接作为重登同船复验。

### 16.3 新建同船存档→停服→重启重登复验

- 形成同船：`07-board.json` 正常 right-click boat2 返回 `SUCCESS`；`08-after-board-server.json` 乘客 `[Dev,Sora]`，Sora `vehicle=0021974d-...`，Yuki/Mira 未乘船；`09-after-board-status.json` Sora `aboard`、Yuki/Mira `wait_seat`。`10-pre-relogin-check.json` 与 `11-pre-relogin-hud.json` 记录 restart 前同船状态（Sora `(-5.0,105.71,33.29)`，乘客含 Dev(player) 与 Sora(maid)），`pre_relogin_ride.png` 为停服前截图。
- 停服与重启：`13-stop.json` 调用 `mc.stop()` 保存退出（`runclient.log` 正常保存），新进程启动后重开同一 `New World`（`14–16`；`runclient-relogin.log`）。“新建同船存档”指通过正常上船形成同船状态后正常保存，不是手工编辑 NBT。
- 重登保留：`17-reload-check.json` 回读 Dev `vehicle=0021974d-...`、boat2 乘客 `[Dev(player), Sora(maid)]`，Sora `vehicle=0021974d-...`、坐标 `(-5.0,105.71,33.29)`、block `[-5,105,33]`、feet Water/fluid true、head Air、ground Water；`18-reload-hud.json` Sora `order=follow status=aboard`，Yuki/Mira `wait_seat`；`reload_same_boat.png` 为对应截图。`initial_reload_state.png` 为首次启动时非同一状态的记录。
- 安全下船：`19-shift-press.json` 用 `mc.player.input.shiftKeyDown=true` + `mc.options.keyShift.setDown(true)`（`KeyboardInput`，不是物理 OS Shift；未编辑 server 骑乘/位置字段），`20-shift-release.json` 返回 `vehicle=null`。`21-post-dismount-check.json` 玩家 `vehicle=null`、boat2 乘客 `[]`；Sora `(-3.62,106,30.62)`、block `[-4,106,30]`、feetAir/headAir true、feetFluid/headFluid false、ground `Grass Block` solid、`noCollision=true`，`22-post-dismount-hud.json` Sora `follow`。10 秒后 `23-sora-10s-check.json` Sora 在 `(-3.44,106,30.62)`，仍为干岸草地、feet/head 空气且无流体；`24-sora-10s-hud.json` Sora `follow`；`after_dismount.png` 为截图。Yuki/Mira 仍留在水盆 `follow`（Yuki `(-3.47,104.6,35.04)`、Mira `(-4.01,104.6,33.5)`，feet/head 流体 true）。

### 16.4 判定与限制

- 本轮只确认两个已覆盖子步骤：新建同船存档重启后重登仍同船；重登后 Shift 离船 Sora 落到安全干岸并在 10 秒后保持。对于 boat-06 的“存档已有乘客重登未安全下船”，本轮结果相反（run-notes 推测重登可能重建 lease 或新上船路径不同），不据此否定 boat-06 的历史异常记录。
- 未测：船被破坏时安全退出、船被破坏后女仆/玩家不复制不消失、跨维度、不同候补女仆满座补位、完整座位数/拒绝提示，以及物理 OS Shift（本轮为客户端输入字段路径）；也未覆盖驾驶中重登。因此 B17 **不记通过**，保留历史 **失败**；B18/F04 及其他条目状态不变。合计 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

## 17. comms-08 通信优先级/去重补充（2026-12-15）

> 本节只归档 `acceptance-runs/comms-08/` 的现有证据，不新增通过条目；G01/G02 仍待测；§1–§16 保留历史，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

### 17.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；KubeJS 未安装；端点 `127.0.0.1:28641`；世界 `New World` 既有存档（team `45ebd6b0-b1af-4b32-a208-9b0c7cb89c05`、badges 7、三只女仆）；只有 `Dev` 一个玩家。`run-notes.json` 记录 `verifyHotDebug clean build BUILD SUCCESSFUL (exit 0)`。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/comms-08/`，含 `evidence/` 65 个 JSON（64 个编号 JSON，含两个 `44-go2-poll`，另 `status-menu.json`）、`scripts/` 64 个脚本、`run-notes.json` 和 6 张 854×480 PNG：`hud-confirm-bright.png` 200801 B、`book-comms-confirm-bright.png` 54207 B、`hud-arrived-bright.png` 284599 B、`book-comms-arrived-bright.png` 80601 B、`hud-failed-bright.png` 288970 B、`book-comms-priority-bright.png` 84470 B。
- 编号 eval 均 `isError=false`、`ok=true`；`01-background.json` 的 `diagnostics` 为后台调试开启（正常）；`63-quit.json` 正常 `stop()` 退出、存档保存，`62-close.json` 回读 `screen:"none"`、`volume:0.0`。

### 17.2 输入方式：脚本驱动与真实键盘的区别

- `hold`/`go` 等动作均由 client eval 直接调用 `TeamWire.send(action, null, "all")` 注入，**不是物理键盘输入、不是 G 轮盘按键选择、也不是命令持久按键事件**；`go` 的瞄准由 `AutoJS.lookAt` 或直接 `player.setXRot(-80.0)` 脚本设置，不是鼠标移动。
- H 打开/关闭队册使用 `mc.keyboardHandler.keyPress(window, GLFW_KEY_H, 0, PRESS/RELEASE, 0)`；这是脚本直接调用 GLFW 按键回调，**不是 OS 物理键盘事件**。页签/音色切换使用 ApricityUI DOM `Element.click()`（`method:"AUIDOMclick"`），**不是物理鼠标/`Screen.mouseClicked`**。
- 因此 comms-08 全部为脚本驱动路径；run-notes 所称“real key events”仅指上述 `keyboardHandler.keyPress` 回调，不能等同于真实键盘验收。

### 17.3 去重具体回读

- 首次空 value `hold`：`12/13/14` 返回 `result:"invalid_scope"`、`action:"hold"` 与 `failed` 通知（`priority:3`、`seq:4`、`until:86605`，`now:86517`），随后等待其过期。
- `16-hold1-all` 后 server `17`（`now:87128`）comm 为 `confirm`/`tt.comm.confirm`/`priority:2`/`seq:5`/`until:87218`；`15` 在 `now:87114` 时 comm 为空。
- 立即重复 `18-hold2`：server `19`（`now:87143`）仍只有同一条 `seq:5`/`until:87218`，没有第二条；client `20`（`now:87145`、`result:"ok"`、`action:"hold"`）也是同一 `seq:5`/`until:87218`。即 15 tick 间隔内重复同类被去重，未产生新条目。
- 之后 `25`（`now:88252`）comm 为 `[]`；`26-hold3` 后 server `27`（`now:89156`）出现新的 `confirm`/`seq:8`/`until:89244`，client `28`（`now:89155`）一致。即超过 100 tick 窗口后再次接收新条目。

### 17.4 优先级与同类顺序具体回读

- 第一次 `go` 到达：`32` 瞄准 Grass Block `[-7,105,31]`（`face=up`）；`33-35` 后 server `34`（`now:90149`）comm 顺序为 `arrived`（`priority:2`、`seq:11`、`until:90240`）在前、`confirm`（`priority:2`、`seq:10`、`until:90235`）在后；client `35`（`now:90145`、`result:"ok"`、`action:"go"`）为同一顺序，maids 为 Mira `arrived/hold`、Sora/Yuki `go/go`。
- 第二次 `go` 到达：`43-45` 后 server `45`（`now:91666`）为 `arrived`（`seq:15`、`priority:2`、`until:91760`）在前、`confirm`（`seq:14`、`priority:2`、`until:91759`）在后；client `44-go2-poll-02`（`now:91665`）顺序一致；队册 `49-book-arrived-png` 的 comm 行为 `["Made it!","On my way!"]`。
- 失败优先：`51-look-sky` 将 pitch 设为 `-80.0`；`52` 发送 `go`/`all` 后 server `53`（`now:91706`）comm 顺序为 `failed`（`text:"tt.comm.failed"`、`priority:3`、`seq:16`、`until:91796`）、`arrived`（`priority:2`、`seq:15`、`until:91760`）、`confirm`（`priority:2`、`seq:14`、`until:91759`）；client `54`（`now:91705`、`result:"invalid_target"`、`action:"go"`）顺序与 server 一致，三只 maids 为 `arrived/hold`。
- 队册 `58-book-priority-png` 的 DOM 行顺序为 `["Let's try again!","Made it!","On my way!"]`（前面为三行 support），HUD/队册优先级呈现：`failed(3) > arrived(2) > confirm(2)`；同优先级中较新的 `arrived(seq:15)` 排在 `confirm(seq:14)` 前。

### 17.5 音色、异常与未验项

- Tone：`08-tone-before` 初始配置文件没有 `TONE` 键、按钮 `Tone: calm`（默认 calm）；`09-tone-click` 通过 AUI DOM 点击 `cmd11`（`method:"AUIDOMclick"`）从 `Tone: calm` 变为 `10-tone-after` 的 `Tone: bright`、`TONE=bright`。截图在 bright 下拍摄。`60-tone-calm-click` 再 DOM 点击两次（bright→gentle→calm），`61-tone-restored` 回读 `labels:["Tone: calm"]`、配置 `TONE=calm`。
- 异常：`12-hold1` 空 value 造成 `invalid_scope` 与 `failed`（`seq:4`），等待过期后重测；`24-book-confirm-png` 首次截图在 100 tick 条目过期后只显示三行 support，重触发后 `29-book-confirm-png2` 显示 `On my way!`（`hud-confirm-bright.png` 也为重拍后 200801 B）；Tone 配置持久化在 `config/tacticalteam-hud.properties`，已恢复 `TONE=calm`。
- 未验项：G01/G02 仍为 **待测**，不记通过、不记失败/阻塞。只触发 `confirm`/`arrived`/`failed` 三类，**未触发 `down` 倒地或 `chatter` 闲聊**，故倒地/失败相对闲聊的紧急优先与不被覆盖未验证；没有五类消息短窗口顺序、倒地重复触发、关键消息不丢失的完整测试。去重仅有同类 confirm 连续两次（window 内）与 >100 tick 后新条目；**未做连续 3 次、未测合并计数、未测不同内容不合并、未测 5 秒边界精确时刻、未测不吞高优先级消息**。无真实第二玩家、无多人 server 事件序列与 client 条数独立一致性核对；`comm` 队列截断/多条优先级淘汰未覆盖。

## 18. survey-09 探查视角补充（2026-12-15）

> 本节只归档 `acceptance-runs/survey-09/` 的现有 JSON 与截图；探查视角在 73 项矩阵中无独立条目，不改变任何条目状态，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

### 17.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；端点 `127.0.0.1:28641`；世界 `New World` 单人、队伍 badges 7、三只女仆；`run-notes.json` 记录 `verifyHotDebug clean build` 成功。未启动专用服务器；无源码改动。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/survey-09/`，`evidence/` 101 个 JSON（含 36 个 `41-sample-*.json` 与 `survey-summary.json`）、`scripts/` 99 个脚本、`run-notes.json` 和 5 张 PNG，均 854×480：
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/survey-09/survey_active.png`（654355 B）
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/survey-09/survey_mid.png`（654278 B）
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/survey-09/survey_vmarker.png`（654088 B）
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/survey-09/survey_exit.png`（91295 B）
  - `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/survey-09/survey_cooldown_ui.png`（46957 B）
- 退出 `screen:"none"`、`volume:0.0`，`stop()` 正常保存退出。

### 17.2 实测数据（高度/时间/坐标）

- 触发路径：`H` 打开队册 → tab1 Field map DOM 点击 `Survey view`（`15/30-survey-click.json`，`method=AUIDOMclick`；`29-map-dom.json` 显示按钮与“32 block radius · 20 seconds”文案）。
- 自动测量段（`31–45`）：
  - 起点：client tick `103266`，server tick `103274`；`until=103666`；`height=12.0`；`dim=minecraft:overworld`；`cooldown=104866`（从结束 tick 起 1200 tick = 60 s）。
  - 玩家固定未动：`x=-5.072269474821531, y=106.0, z=28.76289963854711`；玩家眼睛 `eyeY=107.62000000476837`；yaw 180、pitch 55、FIRST_PERSON。
  - 探查相机：`(-5.072269474821531, 119.62000000476837, 28.76289963854711)`，即高于玩家眼睛 `12.0` 格；server `surveyEye` 与 client camera 一致；server `range=41.0804464153608`。
  - 36 个采样（`41-sample-01..36.json`）：sample 1–35（tick 103306–103656）`until=103666`、`height=12.0`、camera Y 恒为 `119.62`；sample 36（tick 103676）`until=0`、`height=0.0`、camera 回到玩家眼睛 `107.62`。观察到的持续时间 400 tick（20 s），自然退出比 `until` 晚 10 tick；退出时冷却剩余 1190 tick。
- V 标记（`37–40`）：调查期间 V 键创建 Grass Block 标记 `cd6cc89a-7dc8-41aa-af6d-bf3a99201054`，坐标 `(-5.07226947482153, 111.0, 22.726563594227308)`；距玩家眼睛 6.92、距探查相机 10.52（水平 6.04），HUD 显示 `10 m` 与探查相机距离一致；client/server 回读一致，`survey_vmarker.png` 记录。
- 冷却重试（`46–54`）：tick 103687 重发 `survey` 返回 `result=cooldown`、`action=survey`、`until=0`，UI 显示 `Cooldown 58 s`（`51-cooldown-ui.json`、`survey_cooldown_ui.png`）；`54-retry-result.json` 在 now 105226 读到 `result=cooldown`、`cooldown=104866`（见 §18.4 异常）。
- 主动结束（`55–61`）：再次 `survey` 后 server `until=106750, height=12.0, cooldown=107950`；DOM 点击 `End survey · 19 s` 返回 `ok` / `action=survey_stop`，server/client 回读 `until=0, height=0.0`，cooldown `107595`；`screen:"none"`。

### 17.3 未验证项

- 探查观察半径 32 格仅见 UI 文案，未做边界命中/越界排除验证；`range` 字段含义与 32 格半径关系未核对。
- 屋顶/遮挡高度限制（run-notes 明确“roof height limit was not tested”）、仅已加载区域/不强制加载区块、团队共享可见性、多人同步、跨维度、冷却自然到期后完整再次触发流程（仅见主动停止前后新一次 survey 的 server 状态，未单独断言成功后冷却到期边界）均未完整验证。
- 探查不影响原有矩阵条目；不把本节证据写成任何 A–H 项通过。

### 17.4 记录异常

- 初始登录时玩家生成在浅水盆内并在测试前溺水死亡（`05-baseline-client` 初始 y=104、`07-respawn`），随后用 `respawn()` 并由 server `teleportTo(-5,106,28.5)`、yaw 180、pitch 55、第一人称、清除 toast；该传送仅作测试设置，所有探查测量在设置之后进行。
- 第一次手动探查（`16/17`，`until=97280`）因交互调用延迟在相机读取/截图前到期；`18-active-camera` 仍为玩家视角、`19-active-png` 非有效探查画面，`21` 标记回读时 `until=0`；这些原始证据保留，最终测量只采用 `103266–103666` 自动段。
- `14-map-survey-dom.json` 为 `isError=true`：对 153 字符字符串调用 `substring(0,200)` 触发 `StringIndexOutOfBoundsException`；`14b` 去掉截断后成功。
- 基线相机坐标读取时 Rhino 返回 `FieldAndMethods`（`05-baseline-client`）；后续改用 `String(Vec3)` 解析，调查期间验证等于玩家眼睛 +12。
- `54-retry-result.json` 在 `now=105226`（已超过 `cooldown=104866`）仍读到 `result=cooldown`；`55/56` 之后新一次 `survey` 进入 active，表明 `54` 更可能是未刷新客户端状态，但本轮未单独证明冷却到期边界响应。

## 19. locale-10 中文界面/HUD/构建静态核查补充（2026-12-15）

> 本节只归档 `acceptance-runs/locale-10/` 的现有 JSON、截图与只读 jar 核查；对照 G05/G08 逐项保留缺项，H01-H03 只记录已核实的静态证据，缺环境不记通过。合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

### 19.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；端点 `127.0.0.1:28641`；世界 `New World` 单人、badges 7、三只女仆；两次启动（同存档重启验证 hidden 保持）；`run-notes.json` 记录 `verifyHotDebug clean build BUILD SUCCESSFUL (exit 0)`；`eula` 未改、无专用服务器。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/locale-10/`，`evidence/` 68 个 JSON（66 个编号/重试 eval + 2 个 `status-menu-*.json`）、`scripts/` 66 个脚本、`run-notes.json` 和 12 张 PNG，均 854×480：`zh_roster.png` 49276 B、`zh_settings.png` 47907 B、`zh_map.png` 47833 B、`zh_collab.png` 67464 B、`zh_invalid_go.png` 80695 B、`zh_wheel.png` 239755 B、`zh_hud.png` 243699 B、`zh_hud_compact.png` 243097 B、`zh_hud_hidden.png` 247150 B、`restart_hidden.png` 247150 B、`restart_full_zh.png` 242315 B、`final_en_full.png` 243063 B。
- 编号 eval 除 `47-after-j2.json` 外均 `isError=false`、`ok=true`；`47` 为脚本枚举 Document id 的 `TypeError`，`47b/47c` 改用计数重试成功。`01/50-background` 为两次启动首条 client eval，`volume=0.0`。

### 19.2 G05 HUD 显隐逐项核查（仍待测）

- 已覆盖：`42-overlay-before.json` `MODE=full`、overlay 1、allCount 2；`43-j1.json` 经 `mc.keyboardHandler.keyPress(..., GLFW_KEY_J, PRESS/RELEASE)` 触发（脚本 GLFW 回调，不是 OS 物理键盘），`44` 变为 `MODE=compact`、overlay 1、allCount 2，`zh_hud_compact.png`（243097 B）显示精简 HUD；`46-j2` 再按 J，`47b/47c` 为 `MODE=hidden`、overlay 0、allCount 1，`zh_hud_hidden.png`（247150 B）无 HUD。
- 重登保持：`49-quit1` 正常保存退出；第二进程打开同一世界，`53-restart-hidden.json` 为 `MODE=hidden`、overlay 0、allCount 1、`lang=zh_cn`，`restart_hidden.png` 一致；`56-j-restore` 再按一次 J，`57` 恢复 `MODE=full`、overlay 1、allCount 2，`restart_full_zh.png` 显示完整中文 HUD（`归队 / LV.3`、`1 人 · 3 女仆`、`跟随`、字幕“无法完成”）。
- 实际缺项：隐藏后“无残留可点击区域”只验证了 overlay 数为 0，没有命中/点击区域测试；快捷键走脚本 GLFW 回调查询而非 OS 物理按键；战斗中/对话中不强制弹回未测；因此 G05 仍 **待测**（三模式、J 回调切换与 hidden 跨重启保持已补证）。

### 19.3 G08 中英文逐项核查（仍待测）

- 切换方式：`05-lang-switch.json` 设 `mc.options.languageCode="zh_cn"`、`getLanguageManager().setSelected("zh_cn")`、`options.save()`、`reloadResourcePacks()`（游戏内资源重载，未改 OS locale）；`06-lang-check.json` 回读 selected/optionCode 均为 `zh_cn`，`book=小队名册`、`hudKey=切换小队面板显示模式`、`statusFollow=跟随`、`confirm=收到`、`supportBoat=呼叫附近空船`。
- 中文界面：`zh_roster.png`（队册标题小队编成/4 页签/1 人/3 女仆/横排，DOM 见 `08`）、`zh_settings.png`（指挥设置按钮全体/晨星组/晚星组/扇形/横排/纵列/显示: 常显/大小: 中/位置: 左/标记: 开/字幕: 开/语气: 冷静，DOM 见 `11`）、`zh_map.png`（共享地图观察范围/共享点位，DOM 见 `14`）、`zh_collab.png`（协作信号/同步点草方块·Sora·等待确认/操作成功/三项支援 Request，`24/25`）、`zh_invalid_go.png`（pitch -80 发送 go 返回 `invalid_target`，队册反馈“目标无效，请重新选择”，`30/32`）、`zh_wheel.png`（`36` CommandWheel，标签前往/守护/集合/驻留、中心全体 count 3、底部松开确认，取消后 `39` screen none）、`zh_hud*.png` 与 `restart_full_zh.png` 中文 HUD。V 标记 `eac76fec-eef2-4a43-abaf-fcb2e2c57a50` 名称为“草方块”（`19`）。
- 恢复英文：`59-lang-restore.json` 设回 `en_us` 并请求重载；`60` 回读 selected/optionCode `en_us`、`book=Team roster`、`hudKey=Cycle squad HUD`；`final_en_full.png`（243063 B，`63`）为英文 HUD。无缺失键/raw key 扫描；未覆盖救援提示中英文文案，未验证长文本换行/省略不溢出，英文侧仅 HUD 截图未逐页遍历；因此 G08 仍 **待测**。

### 19.4 H01-H03 已满足的静态证据与缺项（均不记通过）

- 只读核查现有产物（`targets/neoforge-1.21.1/build/libs/`，文件时间 2026-12-15 12:23，与 locale-10 启动时间对应）：主 jar `Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` 177177 B，sha256 `bb6f20e8794c3ed9f4189d74a5c662754865fa45bed74101f4b8c6d948fa37bd`；sources jar 72724 B，sha256 `397cae0c59ffca1cc06f8ac61ba95356bb06326ee62f5b1efa227de4d4fe1533`；测试结果 XML 为 FormationTest 11、RescueTimerTest 10、RosterTest 17、TacticalTeamCommonTest 1，共 39 tests、0 failures/0 errors/0 skipped；`run-notes.json` 记录 `verifyHotDebug clean build BUILD SUCCESSFUL (exit 0)`。
- H01 已满足的实际证据：构建成功记录、`build/libs` jar 存在、jar 内含 common `com/merrysnow/tacticalteam/core/{Formation,RescueTimer,Roster}` 类、测试 39 项全过。缺失：未保存构建日志/退出码捕获与警告审查，未生成 `H01_build_artifact.png`，无本轮产物清单截图；H01 仍 **待测**。
- H02 已满足的实际证据：从 jar 读取 `META-INF/neoforge.mods.toml`：`modLoader="javafml"`、`loaderVersion="[4,)"`、`modId="tacticalteam"`、`version="1.0.0-SNAPSHOT"`、`displayName="Tactical Team"`、`license="MIT"`、authors/description 与根 `gradle.properties` 一致；依赖为 `neoforge [21.1,)`、`minecraft [1.21.1,1.21.2)`、`touhou_little_maid [1.5.4-neoforge,)`、`tacz [1.2.0-hotfix2,)`、`apricityui [1.3.2,)`；无 universal 混装、无调试依赖声明。缺失：`H02_mod_metadata_artifact.png` 未生成，未保留 metadata 逐字段对比记录文件；H02 仍 **待测**。
- H03 已满足的实际证据：jar 清单搜索 `autojs|rhino|kubejs|jarjar` 无命中，metadata 不声明调试依赖；开发运行配置（`debug_autojs_runtime_classpath=true` 等）未进入发布 metadata。缺失：locale-10 在装有 AutoJS/Rhino 的开发实例中运行，未准备未安装 AutoJS/Rhino/KubeJS 的干净实例，也没有干净实例加载日志与 `H03_no_debug_deps_artifact.png`；缺环境不记通过，H03 仍 **待测**。

### 19.5 记录异常与结论

- `47-after-j2.json` 为 `isError=true`：枚举 ApricityUI `Document` id 时触发 `TypeError: Cannot find function id`，`47b/47c` 改为计数重试成功。
- `61-final-en-png.json` 首次英文全屏截图 23669 B 抓到资源重载中的 Mojang loading 画面；等待约 5 秒重拍 `63-final-en-png2.json` 为 243063 B（`final_en_full.png`）有效英文 HUD。
- 结论：G05/G08 保留缺项为 **待测**；H01-H03 仍 **待测**，不因静态 jar 证据或缺干净实例记通过；其余条目状态不变，合计 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

## 20. display-11 分辨率/缩放与中文小分辨率补充（2026-12-15）

> 本节只归档 `acceptance-runs/display-11/` 的现有 JSON 与截图；按实际记录判断 G07，1280×720 请求 GUI scale 4 实际为 3 是 Minecraft 自身夹限，不能当作 scale 4 验证；G04/G07/G08 仍保留缺项为待测，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

### 20.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；端点 `127.0.0.1:28641`；世界 `New World` 单人、badges 7、三只女仆；两次启动（第二次重拍中文小分辨率截图）；`run-notes.json` 记录 `verifyHotDebug clean build BUILD SUCCESSFUL (exit 0)`，未改 EULA、无专用服务器。
- 窗口/缩放方式：`Window.setWindowed(w,h) + Minecraft.resizeDisplay()`、`Options.guiScale().set(Integer) + resizeDisplay()`，未改 OS 显示分辨率、未调用窗口焦点；读取 `mc.getWindow()` 的实际 framebuffer/windowLogical/guiScale。
- 证据目录：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/display-11/`，12 组×4 PNG 共 48 张（`{w}x{h}_s{scale}_{hud,book,coord,wheel}.png`，分辨率 1280×720/1920×1080/2560×1440 与文件名一致）＋额外 4 张：`dusk_wheel_disabled.png` 390524 B、`all_restored_wheel.png` 388355 B、`zh_small_tabs.png` 112581 B、`zh_small_coord.png` 110087 B，全部 1280×720/1920×1080/2560×1440 对应实际尺寸；`evidence/` 主目录 311 个 eval/状态 JSON + `matrix-summary.json`，并保留 `evidence/autoscale_failed_attempt/` 230 个失败首轮原始文件；`scripts/` 对应脚本与失败首轮脚本。除 `07/09-hit-test` 为业务未命中（`isError=false`）、`92-zh-small-dom` 与 `111-wait-1..15` 共 16 个脚本失败外，其余 `isError=false`、`ok=true`；退出正常 `stop()`，`screen:none`、`volume:0.0`。

### 20.2 G07 实际矩阵（逐组）

| 窗口 | 请求 scale | 实际 scale | GUI 缩放尺寸 | 备注 |
|---|---:|---:|---|---|
| 1280×720 | 1 | 1 | 1280×720 | 正常 |
| 1280×720 | 2 | 2 | 640×360 | 正常 |
| 1280×720 | 3 | 3 | 427×240 | 正常 |
| 1280×720 | 4 | **3** | 427×240 | **MC 自身夹限：framebuffer 高度/240=3，选项变 3；与请求 3 相同，不能当作 scale 4 验证** |
| 1920×1080 | 1 | 1 | 1920×1080 | 正常 |
| 1920×1080 | 2 | 2 | 960×540 | 正常 |
| 1920×1080 | 3 | 3 | 640×360 | 正常 |
| 1920×1080 | 4 | 4 | 480×270 | 正常 |
| 2560×1440 | 1 | 1 | 2560×1440 | 正常 |
| 2560×1440 | 2 | 2 | 1280×720 | 正常 |
| 2560×1440 | 3 | 3 | 854×480 | 正常 |
| 2560×1440 | 4 | 4 | 640×360 | 正常 |

- 已覆盖子场景（`matrix-summary.json` 与各组 JSON）：12 组 framebuffer/windowLogical 与请求分辨率一致；HUD overlay=1、文档 rect `14..297 × 14..133`、teammate/HP 行完整（`hudinfo`）；队册 4 页签在 960×540 文档内（`tabsInView=true`）、列表无溢出；Coordination `scrollW 656 <= clientW 664`、行/按钮不出界；`Document.hitTest` tab2 中心返回 `id=tab2/tag=BUTTON`，DOM click 后标题变 `Coordination`；轮盘打开尺寸等于 guiScaled、顶部扇区高亮居中，中心取消 + G 松开后 screen none 且 `seq 0→0`；12 组切换与恢复无崩溃。
- 缺项（G07 仍 **待测**）：1280×720 请求 scale 4 实际被 MC 夹限为 3，未获得真正的 scale 4 证据；物理鼠标点击未生效（`07/09-hit-test` 的 `screen.mouseClicked`/ClientHooks 返回 false、标题仍 `Roster`，只验证了 DOM hitTest + DOM click）；G 键为 `keyboardHandler.keyPress` 回调、轮盘指向为合成 `mouseMoved`，非 OS 物理输入；每组的交互只覆盖 tab2/Coordination，未逐页遍历其余页签与全部按钮；字体清晰仅截图目视，无量化/OCR 检查；2560×1440 scale 1 轮盘固定像素半径显得很小但居中可辨，记录为观察非裁剪失败。

### 20.3 其他相关子场景与缺项

- G04 轮盘补充：1280×720 scale2 下 `H → tab3` DOM 点击 `Dusk` 后范围按钮 `Team="" / Dawn="" / Dusk="active"`（`64/65`）；`dusk_wheel_disabled.png` 显示四扇区深灰、中心 ×、`Dusk / 0`、`Release to cancel`；G 打开于 GUI 640×360，合成 `mouseMoved` 指向顶部后松开，screen none 且 `seq 0→0`、result/action 仍空（`67–72`，无包发送）。恢复 `Team` active 后 `all_restored_wheel.png` 显示 `Team / 3` 与可用 `Go to`，中心取消 + G 松开仍 `seq 0→0`（`73–83`）。仍缺：冷却选项置灰、OS 物理输入、server 执行一致与真实扇区执行；G04 仍待测。
- G08 中文小分辨率补充：1280×720 请求 scale4 实际 3（GUI 427×240）下切 `zh_cn`（`110/112`），`zh_small_tabs.png`（112581 B，`114`）显示小队编成/4 页签 rect `x45..205 y109..319.8` 在 960×540 文档内；`115/116` 切协作信号，标题协作信号、`scroll [656,664,239.4,354]`、行/按钮在视口内，`zh_small_coord.png`（110087 B，`117`）；`118/119` 关闭并恢复 `en_us`。补上中文小分辨率子场景；G08 仍缺缺失键/raw key 扫描、救援提示、长文本溢出验证与英文逐页遍历，仍待测。
- 异常记录：首轮矩阵用 `OptionInstance.set(number)` 触发 `EvaluatorException`，12 组全跑在自动缩放；原始失败证据/脚本保留在 `evidence|scripts/autoscale_failed_attempt/`，改用 `GUI scale` Integer 与 `options.guiScale().set(Integer.valueOf(scale))` 重跑成功。物理鼠标 `screen.mouseClicked`/ClientHooks 在 AUI 上不激活按钮（`07/09`，返回 false、标题不变），改用 `Document.hitTest` + DOM click。1280×720 请求 4 实际 3（MC 夹限，`22-scale-set4-clamp.json`）。首次中文小分辨率抓取撞上资源异步重载：`92` 为 `getLinkedDocument` null 的 TypeError，`111-wait-1..15` 为 `I18n` 未定义，截图曾抓到 loading 画面；重启等待重载后重拍有效 `zh_small_tabs.png`/`zh_small_coord.png`。首次启动实际耗时超过 15 分钟命令超时但游戏仍存活，全部操作完成，`stop()` 返回 BUILD SUCCESSFUL exit 0。

## 21. wheel-12 高低分辨率轮盘与构建核对补充（2026-12-15）

> 本节只归档 `acceptance-runs/wheel-12/` 的现有 JSON、构建产物证据与截图；轮盘选择仍为合成 `mouseMoved` 回调，构建在开发实例中完成，**不构成干净安装**；G04/H01-H03 保留缺项为待测，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

### 21.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10（`D:/program/jdk-21`）；AutoJS 1.0.2；Rhino 2101.2.7-build.81；端点 `127.0.0.1:28641`；世界 `New World`；两次启动中的主运行启动后首条 eval 为 `AutoJS.background(true)`、`volume=0.0`；未改 EULA、无专用服务器。`evidence/` 64 个 JSON（含 `wheel-results.json`、`build-metrics.json`、`metadata-compare.json`、`build.log`、manifest/metadata 原文）、`scripts/` 55 个脚本、6 张 PNG；编号 eval 全部 `isError=false`、`ok=true`；`32-quit` 正常退出并恢复 `en_us`、854×480、guiScale 0/auto→2、`MODE=full`、volume 0。
- 截图（`acceptance-runs/wheel-12/`）：`wheel_2560x1440_s1_cancel.png` 865067 B、`wheel_2560x1440_s1_hold.png` 859679 B、`wheel_2560x1440_s1_regroup.png` 862417 B（均 2560×1440）；`wheel_1280x720_s3_cancel.png` 364263 B、`wheel_1280x720_s3_hold.png` 358413 B、`wheel_1280x720_s3_regroup.png` 359148 B（均 1280×720）。

### 21.2 高低分辨率轮盘：中心取消、hold、regroup

- 输入方式：G 键为 `mc.keyboardHandler.keyPress/keyRelease` 的 `GLFW_KEY_G` 回调（不是 OS 物理键盘）；鼠标定位为 `mc.screen.mouseMoved(x,y)` 合成回调（不是 OS 光标）。
- 2560×1440，GUI scale 1（实际 windowLogical/framebuffer 2560×1440、guiScaled 2560×1440、`wheelScale` 计算为 4）：
  - 中心取消：`03_screen_cancel` CommandWheel 2560×1440，`04_move_cancel` offset `[1360,720]`、center `[1280,720]`、mult 4；G 释放后 `07_after_cancel` screen none、`seq 0→0`、result/action 仍空、三只女仆仍 `follow/follow`；`wheel_2560x1440_s1_cancel.png`。
  - Hold：`10_screen_hold` 打开，`11_move_left` 指向左扇区，释放后 `14_after_hold` `seq 0→1`、`result=ok`、`action=hold`，三只女仆均 `arrived/hold`；`wheel_2560x1440_s1_hold.png`。
  - Regroup：`17` 打开，`18_move_down` 指向下扇区，释放后 `21_after_regroup` `seq 1→2`、`result=ok`、`action=regroup`，三只女仆均 `follow/follow`；`wheel_2560x1440_s1_regroup.png`。
- 1280×720，GUI scale 3（windowLogical/framebuffer 1280×720、guiScaled 427×240、`wheelScale` 计算为 1）：
  - 中心取消：CommandWheel 427×240，offset `[233,120]`、center `[213,120]`、mult 1；释放后 `seq 2→2`、result/action 仍 `ok/regroup` 不变、screen none；`wheel_1280x720_s3_cancel.png`。
  - Hold：左移 offset `[163,120]`，释放后 `seq 2→3`、`result=ok`、`action=hold`，三只 `arrived/hold`；`wheel_1280x720_s3_hold.png`。
  - Regroup：下移 offset `[213,170]`，释放后 `seq 3→4`、`result=ok`、`action=regroup`，三只 `follow/follow`；`wheel_1280x720_s3_regroup.png`。
- 仍未验证：OS 物理鼠标/键盘输入；冷却中选项置灰且不可执行；server 端命令执行/冷却回读（只有 client `TeamWire.state()` 与女仆状态，无 server `command`/执行记录）；其他两扇区（前往/守护）执行。G04 仍 **待测**。

### 21.3 构建日志、hash 与元数据逐项核对

- 构建命令 `./gradlew verifyHotDebug clean build --console=plain --no-daemon`；`evidence/build.log` 显示 `BUILD SUCCESSFUL in 14s`、`EXIT_CODE=0`、`START=2026-12-15T13:14:21+08:00`、`END=2026-12-15T13:14:36+08:00`、`DURATION_SECONDS=15`（`build-metrics.json` 记录 `java_home=D:/program/jdk-21`、`exit_code=0`）；任务含 `verifyHotDebug`（AutoJS 1.0.2 + Rhino 2101.2.7-build.81）、`clean`、`compileJava`、`jar`、`sourcesJar`、`test`、`build`；日志有编译 deprecation 注记与 Gradle 9 兼容告警，但未被当作错误；无 `jarJar` 源。
- 产物核对：`targets/neoforge-1.21.1/build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` 178399 B、sha256 `692ee7734292b99c8844215ce000c1e3b065e48a5f4212296e669cd31110bca3`、mtime `2026-12-15T13:14:34.956090`、77 条目（`main-jar-manifest.txt` 可复核；现场只读 sha256sum 一致）；sources jar 73294 B。manifest 条目搜索 `autojs|rhino|kubejs|jarjar` 无命中。
- 元数据逐项核对（`evidence/metadata-neoforge.mods.toml`、`metadata-MANIFEST.MF`、`metadata-compare.json/.txt`，共 29 项 `all_match=true`）：`modLoader=javafml`、`loaderVersion=[4,)`、`license=MIT`、`modId=tacticalteam`、`version=1.0.0-SNAPSHOT`、`displayName=Tactical Team`、`authors=MerrySnow`、`description=Cooperative squad management for maid companions`、`mixins.config=tacticalteam.mixins.json`；5 个依赖 `neoforge/minecraft/touhou_little_maid/tacz/apricityui` 的 type=`required`、versionRange 分别为 `[21.1,)` / `[1.21.1,1.21.2)` / `[1.5.4-neoforge,)` / `[1.2.0-hotfix2,)` / `[1.3.2,)`、ordering=`NONE`、side=`BOTH`，与根/目标 `gradle.properties`、`ci.properties` 及模板常量一致；无调试依赖声明、无 universal 装载器混装。
- 判定与限制：这些构建/产物/metadata 证据补足 H01/H02 的构建日志、hash 与逐字段对比，但 H01/H02 仍缺 `H01_build_artifact.png`/`H02_mod_metadata_artifact.png` 产物截图，H03 仍缺未安装 AutoJS/Rhino/KubeJS 的干净实例加载证据；本轮运行仍在开发实例（含 AutoJS/Rhino），**不是干净安装**，H01-H03/H05 均不记通过，仍待测。
- 异常记录：元数据对比首次误用目标属性名 `neoforge_version_range`（实际为 `neoforge_121_version_range`）导致假不匹配，按 `build.gradle` 修正映射后最终 29/29 全部 MATCH；鼠标偏移为合成 `screen.mouseMoved` 回调，非物理 OS 鼠标，但确实经过 `CommandWheel` 输入/渲染与 `TeamWire` 包路径。

## 22. markers-13 C04/C05 逐条验收（2026-12-15）

> 本节以 `acceptance-runs/markers-13/` 的脚本原始 JSON 与 PNG 为准；公开 API 结果码按既有“明确反馈”计，不额外要求 HUD 弹窗。C04/C05 全部既有期望满足，**记通过**；当前合计 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**。

### 22.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21；AutoJS 1.0.2 端点 `127.0.0.1:28641`；世界 `New World` 单人；`01-background` 返回 `ok:true` 后台 diagnostics，`02-mute` 回读 0.0；清空既有标记后测试；`evidence/` 82 个 JSON、`scripts/` 81 个脚本、根级说明 2 份与 4 张 PNG（均 854×480）：`C04_before_expiry_client.png` 65887 B、`C04_mark_expiry_client.png` 65495 B、`C04_relogin_no_revive.png` 65487 B、`C05_mark_limit_client.png` 68301 B。编号/脚本 JSON 除 `C04_relogin_dom`、`C04b_relogin_dom`、`C04_tab1_relogin`、`C04b_tab1_relogin` 为客户端读屏时序失败外，均 `isError=false`、`ok=true`。

### 22.2 C04 标记过期（通过）

- 创建：server tick 158140 调用公开 `Markers.add(player, Vec3, "place", "C04-Expire")` 返回 `ok`，id `a10c7b07-1368-4766-bd7a-4a3bd0fe7ff2`，位置 `(-8.5,106,20.5)`，`until=159340`（+1200 tick，60 s）。
- 截止前：server tick 159248（距截止 92 tick）`count=1`、until 159340；client tick 159273 `count=1`；`C04b_before_dom` 为 1/16，含 `C04-Expire` 行和 Assign/Remove；`C04_before_expiry_client.png`。
- 截止后：server tick 159395 `count=0`；`describe` 返回 `expiredAt=159340`、`expired=1`、`expiredId=a10c7b07...`；client tick 159393 `count=0`；`C04b_after_dom` 为 0/16，仅 Survey 控制行，无标记行/Assign/Remove；`C04_mark_expiry_client.png`。
- 重登不复活：断开回 TitleScreen 后重开同一世界；server tick 159430 `count=0`、client `count=0`；截图 `C04_relogin_no_revive.png` 无幽灵标记行/控件；`C04b_relogin_dom` 因此时 screen 为 null 读取失败，但 server/client 回读与 PNG 一致。
- 异常：首次 C04 尝试读取窗口过紧（server 154790 仍 1、client 154812 已 0），原始 `C04_*` 保留；正式数据用 `C04b_*`（截止前 92 tick、后 55 tick）重测。两项均未要求 HUD 弹窗；公开 API `expiredAt` 与前后回读满足既有权威证据要求。

### 22.3 C05 标记上限（通过）

- 16 上游：server tick 152098 公开 `Markers.add` 创建 C05-01..C05-16（4×4 网格 x=-8,-3,2,7、z=14,19,24,29，y=106），16/16 `ok`；`countAfter16=16`、`ids16` 为 16 个唯一 id；client tick 152112 `count=16` 且 id/名称一致；地图 16/16（DOM 17 行含 Survey 行），`C05_mark_limit_client.png`。
- 第 17 个：`C05-17` 返回公开 API 拒绝码 **`mark_limit`**（非 HUD 弹窗；按既有“明确反馈”记录），`countAfter17=16`、`ids17` 与 `ids16` 完全一致，无淘汰、无数量超限；client 保持 16。
- 删除后补建：`remove` 首个 id `9ffdd968-53c6-4ff3-80fd-7bd16ccd8b20` 返回 `ok`、数量 15；补建 `C05-REPLACEMENT` 返回 `ok`、数量 16；client tick 152152 `count=16`，新 id `73f4c102-72ce-4c5b-9305-3f113dad2259`，原 15 个 id 保持不变。
- 结论：第 17 个拒绝、明确反馈、不淘汰、原 16 不变、删后补建、client 计数一致均满足，C05 记通过。

### 22.4 计数与边界

- C04/C05 从待测改为通过：待测 70→68，通过 0→2；A07/C01 仍阻塞（2），B17 仍失败（1）。合计 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**，不是 73 项全通过。
- 未新增条件：未要求 C04/C05 的 HUD toast/弹窗；仅采用既有公开 API 结果、server/client 回读、地图 DOM 与 PNG。

## 23. tracking-14 C02/C03 单机补充（2026-12-15）

> 本节只归档 `acceptance-runs/tracking-14/` 的现有原始 JSON 与 PNG；C02/C03 的多人可见性与卸载/重载恢复未测，保持 **待测**；C04/C05 保持 **通过**；合计仍 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**。未触碰 roster-15。

### 23.1 运行与证据

- target `neoforge-1.21.1`；JDK 21；AutoJS 28641；世界 `New World` 单人；`01-background` 为首条 client eval（`ok:true` 后台 diagnostics）、`02-mute` 回读 0.0；`evidence/build.log` 记录 build exit 0；结束 markers=0、正常退出、EULA 未改。证据目录 `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/tracking-14/`：`evidence/` 54 个 JSON 与 `build.log`（含 `status-menu.json`）、`scripts/` 53 个脚本、`tracking-14_notes.md` 和 7 张 854×480 PNG：`V_entity_initial.png` 313246 B、`V_entity_moved.png` 310329 B、`V_entity_destroyed.png` 313568 B、`V_chest_initial.png` 381009 B、`V_chest_removed.png` 382666 B、`C05_grid16_client.png` 78274 B、`C05_grid16_bottom.png` 79999 B。编号 eval 均 `isError=false`、`ok=true`。

### 23.2 C02 实体标记（仍待测）

- 测试实体 Cow `5a75564b-6cb6-4685-9fb6-66cde9e1daec`（server 召唤，alive=true）；真实 V 键创建 `acd53846-9db1-4919-a9b8-e5efe269e007`，server `describe` 为 `kind=entity`、`entityUuid=5a75564b...`、`until=171928`、pos `(-5.0,106.7,24.0)`，client 同 id/UUID/until/pos（`13-entity-initial-server`、`14-entity-initial-client`）。
- 移动：teleport 至 `(-1,106,20)` 并 `setNoAi` 固定；`17-entity-moved-server` 同一 id/UUID/until 不变、pos `(-1.0,106.7,20.0)`；`18-entity-moved-client` 同步一致。
- 销毁：`20-entity-kill` 后 `21-entity-destroyed-server` points 0、`22-entity-destroyed-client` marks 0，`V_entity_destroyed.png`。
- 缺项（不记通过）：**未测 2 名玩家/P2 可见性；未测 chunk 卸载/重新加载后的按 UUID 恢复；未测退出重进一致；无同类型第二只实体验证不串标；移动为 setNoAi+teleport 测试路径。** 注：首次人工实体追踪被延迟拖过 60 秒 TTL，移动回读时标记已消失，原始 JSON 保留，随后自动脚本重测成功。

### 23.3 C03 资源标记（仍待测）

- 在 `(2,106,20)` 放置空 chest，真实 V 键创建 `1e396f99-db03-459a-8a79-31be4eca5767`，server `describe` 为 `kind=resource`、`resourceId=minecraft:chest`、`until=171986`，server/client count 1 且 pos 一致（`27/28`）。
- 移除 chest 方块（`30-chest-remove`）后 `31/32` server/client 均 count 0、无幽灵标记，`V_chest_removed.png`。
- 缺项（不记通过）：**未测多人/P2 共享可见；未测 P2 交互仅显示信息、不自动打开容器/转移物品；未测资源耗尽/数量；未测 chunk 卸载/重载与重进一致性。** 单人 P1 的资源标识、创建、破坏后失效已覆盖。

### 23.4 C05 补拍与计数

- `C05_grid16_create.json`/`C05_grid16_client.json`：server/client 均 16；`C05_grid16_dom.json` 显示 16/16、pin 10..16 为两位数字；`C05_grid16_scroll.json` scrollHeight 951.8；`C05_grid16_client.png`/`C05_grid16_bottom.png`。仅补显示证据，不改变 markers-13 的 C05 **通过**；C04 无新证据，保持 **通过**。
- C02/C03 均因多人及卸载/重载恢复缺失保持 **待测**；未新增验收条件。计数不变：**68 待测 / 2 阻塞 / 1 失败 / 2 通过**。

## 24. callboat-17 F04/F06 呼船真实结果归档（2026-12-15）

> **⚠ 首条脚本协议不符（醒目标注）**：本次第一条 client eval 是误发 `BG`，返回 `isError:true`、`ok:false`、`EcmaError: ReferenceError: "BG" is not defined`；`runclient.log` 时间为 15:52:39，随后 15:52:39 执行静音 eval，15:52:43 才执行 `AutoJS.background(true)`。因此 `background(true)` **不是首条 client eval**（实际为第 3 条），不符合 `docs/ACCEPTANCE.md` §1.3 第 5 条的项目 AutoJS 首条脚本协议。**本次不记通过，也不作为严格验收证据；以下只归档真实功能结果、原始返回与脚本 JSON，保留 `acceptance-runs/callboat-17/` 现状，不改源码、不重跑游戏或构建。**

### 24.1 运行、证据与协议偏差

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；KubeJS 未安装；端点 `127.0.0.1:28641`；世界 `New World` 单人，仅 `Dev`；既有队伍 `45ebd6b0-b1af-4b32-a208-9b0c7cb89c05`，`badges=7`、**团队等级 3**（`04-state.json`：`level:3`）；集成服务器，无 dedicated server；`run/eula.txt` 仍为 `eula=false`，未修改、未代接受；`32-stop` 正常 `mc.stop()` 保存退出。
- 构建与测试：`evidence/build.log` 为 clean build + `verifyHotDebug`，`BUILD SUCCESSFUL in 14s`，任务含 `compileJava`/`test`/`verifyHotDebug`（AutoJS 1.0.2、Rhino 2101.2.7-build.81）；本轮测试 XML 合计 **39 tests、0 failures、0 errors、0 skipped**（`TacticalTeamCommonTest` 1、`FormationTest` 11、`RescueTimerTest` 10、`RosterTest` 17，timestamp `2026-12-15T07:51:55Z`）；`runclient.log` 结束为 `BUILD SUCCESSFUL in 4m 48s`、`EXIT=0`。
- 证据目录 `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/callboat-17/`：`evidence/` 38 个 JSON（含 `status-boot`/`status-ingame`、首次 `BG` 的重建记录、失败重试原文）、`scripts/` 33 个文件（32 个 `.js` + `mcp_call.py`）、`build.log`/`runclient.log` 与 2 张 PNG。PNG 为实际文件名与实测值，均 854×480：`callboat_success_client.png` 35181 B、sha256 `2e6c04956eed12b179510735cfcfa8fdcc46e083c242ee0b6e88ca8f5b720a5d`；`callboat_noBoat_riding_client.png` 40671 B、sha256 `d300fa419aff041ae1e2e2688fb6a339c204e2c290f382e6d2668e0a5af58f44`。
- **未生成矩阵要求的 `F04_call_empty_boat_client.png` / `F06_support_cooldown_safety_client.png`**；本报告只引用上述真实文件名，不改名、不伪造、不以旧图顶替。
- 协议偏差的原始记录：`01-background.json` 在后续成功复跑时被覆盖，首条 `BG` 的终端摘要另存为 `01-background-first-attempt.reconstructed.json`，明确 `reconstructed:true`，原始 raw 响应已不可得；`runclient.log` 仍保留 15:52:39 `BG`、15:52:39 静音、15:52:43 `AutoJS.background(true)` 的顺序。另保留脚本失败原文：`11-result-dry`（`StringIndexOutOfBoundsException`）、`11b-result-dry`（`Cannot convert NaN to int`）、`12-server-dry`（`TypeError: Cannot find function has`），成功重试为 `11c-result-dry` / `12b-server-dry`；这些是脚本写法问题，不是 mod 业务失败。

### 24.2 干地：`no_safe_water`，无冷却

- 设置：`05-move-player.json` 将 Dev 放到 `(-5.5,106,20.5)`；`06-dry-scan.json` 对玩家周围 ±10 的 21×21×21 全部采样，`waterWithin10=0`、`sourceWithin10=0`，脚下 `Grass Block`；附近两只船均为空，距玩家 13.86/13.20 格。
- 请求路径：H 打开 `TeamBookScreen`（`08-open-book` 同 tick 读屏为 null，`09-tab2` 确认 `screen=TeamBookScreen`、`tab2=true`），在 Coordination 页对行 `Call nearby boatRequest` 的 `cmd2` 执行 AUI DOM `click()`（`10-dom-click-call.json`），经 `TeamWire` 发送支援请求；**这是 DOM 点击，不是物理鼠标**。
- client 回读 `11c-result-dry.json`：`result=no_safe_water`、`action=support`、`now=189499`，`discover`/`share_supply`/`call_boat` 三项均 `cooldown=0`、`marks=[]`。
- server 回读 `12b-server-dry.json`：`support.45ebd6b0...` 的 extra 为 `{}`、`containsCallBoat=false`、`until=0`；船数仍 2（boat2 `0021974d...` 仍在 `(-3.5,106,20.5)`、乘客 0，boat1 `75cd3e2c...` 未变）。
- 结论：干地请求被明确拒绝为 `no_safe_water`，**未产生冷却、未新增标记、未移动或生成船**。

### 24.3 真实水面：同一既有船 UUID 移到玩家 6.4 格

- 水面：`14-build-water.json` 在 `x[-3,-1] z[24,26] y106` 建 3×3 水源方块水盆、y105 为 Stone、上方空气；9 格全部 `water=true`、`source=true`、`below=Stone`、`aboveEmpty=true`。这是 server 真实流体方块，不是干地伪造；测试世界已被修改。
- 预置：`13-move-other-boat` 把 boat1 `75cd3e2c...` 移到 `(-5.5,106,70.5)`，使 24 格内只剩 boat2；`15-pre-success.json` 玩家 `(-5.5,106,20.5)`、boat2 `0021974d...` 在 `(-3.5,106,20.5)`、距离 2.0、乘客 0、tick 189694。
- 请求：`16-click-success.json` 再次对同一 `cmd2` 执行 DOM click。
- client `17-result-success.json`：`result=ok`、`action=support`、`now=189889`、`call_boat.cooldown=1008`；新增标记 `98e9daf1-e542-49ac-a944-aa7ea3910b1b`，`name=Oak Boat`、`x=-1.5`、`z=25.5`。
- server `18-server-success.json`：tick 189900，`extra={call_boat:190897L}`、`containsCallBoat=true`、`boatCallUntil=190897`；boat2 仍为同一 UUID `0021974d-404e-4081-b7e6-9fee6c850444`，位置 `(-1.5,106.52,25.5)`、乘客 0。
- `19-marker-world.json`（tick 190738）：标记 `98e9daf1...` 为 `kind=entity`、`entityUuid=0021974d-404e-4081-b7e6-9fee6c850444`、`until=190897`、`state=active`；**船总数 2**（boat2 同 UUID、乘客 0；boat1 在 `(-5.5,106,70.5)`、乘客 0）。玩家与船的水平/斜距为 `sqrt(4²+0.52²+5²)≈6.42`，即约 **6.4 格**。
- 冷却：请求发生在 tick 189697（`15-pre` 189694 后的首次点击），`190897-189697=1200`，即 **1200 tick（60 s）**；首次 client 回读在 `now=189889` 得 1008，符合已流逝约 9.6 s，**未做 <1 s 采样**。
- 截图 `callboat_success_client.png`（35181 B）：Coordination 页显示 `Call nearby boat 8 s`，HUD `1 P 3 M LV. 3 Row`；该图拍摄时已接近冷却结束，不能用它证明起始冷却值，冷却值以 `18/19` 的 until 与请求 tick 计算为准。

### 24.4 真人上船后：`no_boat`，不生成、不冷却

- 上船：`21-close-book` 关队册；`22-move-near-boat` 将玩家传送到 `(-3.5,106,25.5)`（tick 191109）；`23-board.json` 调 `gameMode.interact` 对 boat2 返回 `SUCCESS`（距离 2.18，**不是 OS 物理右键**）；`24-board-check.json`（tick 191117）server `playerVehicle=0021974d...`、乘客 `[Dev(player)]`。
- 冷却已过：`25-client-before-noBoat.json`（now 191239）`call_boat.cooldown=0`、`marks=[]`。
- 请求：`26` H 打开队册、`27` `tab2=true`、`28-click-noBoat` 对 `cmd2` 执行 DOM click。
- client `29-result-noBoat.json`（now 191399）：`result=no_boat`、`action=support`，三项 `cooldown=0`、`marks=[]`。
- server `30-server-noBoat.json`（tick 191407）：extra 为 `{}`、`containsCallBoat=false`、`until=0`；**船总数仍 2**，boat2 同 UUID `(-1.5,106.52,25.5)`、乘客 1，`playerVehicle` 仍为 boat2；boat1 乘客 0。**未生成新船、未产生冷却、未新增标记。**
- 截图 `callboat_noBoat_riding_client.png`（40671 B）：Coordination 页显示 `No empty boat nearby`，三项支援均为 `Request`，HUD `1 P 3 M LV. 3 Row`，回读 `volume=0.0`；玩家在船上。

### 24.5 矩阵定位与状态

- **F04（支援 3：呼叫附近空船）= 待测**：真实结果覆盖了“只调用既有空船、同 UUID 6.4 格移动、船数 2→2、乘客 0、1200 tick until、标记 entityUuid 对应船、上船后 `no_boat` 且不消耗/不生成”的核心路径；但首条 eval 协议不符，且缺 <1 s 冷却采样、冷却内拒绝、非玩家乘客占位独立场景、OS 物理鼠标，不能记通过。
- **F06（支援冷却与安全）= 待测**：干地 `no_safe_water` 与上船 `no_boat` 均 `cooldown=0`、extra `{}`，覆盖“无目标不消耗”；仍缺 60 秒内重复触发拒绝、跨维度/离线/无目标独立场景、server 支援 id/状态与消耗检查。
- **F05（解锁顺序）= 待测**：本轮团队等级 3，三项支援均为 `Request`/`unlocked:true`；没有等级 0→1→2→3 的逐级过程与未解锁拒绝，不能替代 F05。
- **C04（标记过期）= 保持通过（markers-13）**：本轮 Oak Boat 标记的 `until=190897` 是标记 TTL/冷却同值，但没有截止前/后边界回读、无重登不复活；且它是 `kind=entity` 标记，**不能作为 C04 新证据**，C04 不因本轮改变。
- B17/B18 不受影响（B17 失败、B18 待测）；A07/C01 仍阻塞。**重新统计：68 待测 / 2 阻塞 / 1 失败 / 2 通过**（C04/C05 通过），与 §22–§23 一致，本次不新增通过、失败或阻塞。

### 24.6 限制与保留

- **协议限制是本次不记通过的首要原因**，不是功能失败；功能结果按原始返回保留，供后续合规复测参考。
- 其他限制：冷却 1200 由 until 与请求 tick 计算，未在请求后 <1 s 采样；client 标记未在过期前读到 `targetUuid`（`hasTargetUuid=false`），船身份由标记 id/名称/坐标与 server `entityUuid` 共同证明；UI 点击均为 AUI DOM `click()`，上船为 `gameMode.interact` 客户端交互，均非 OS 物理输入；仅团队等级 3、单人、集成服务器，无 P2、无 dedicated server、非干净安装；测试世界保留 boat1/boat2 移动与 3×3 水盆修改。
- 本轮文档整理只读归档，**未改源码、未运行游戏、未构建**。

## 25. callboat-17b 合规首条 background 复测与 F04 呼船有效效果（2026-12-15）

> 本节只归档 `acceptance-runs/callboat-17b/` 的原始 JSON 与 PNG，用于补正 §24 callboat-17 的首条脚本协议偏差。§24 的 `BG` 错误及“不记通过、不作严格验收证据”的结论**原样保留，不因 17b 删除、覆盖或改写**；17b 是独立合规复测，只把 F04 的“呼船有效效果”标记为证据已取得，F04/F06 仍待测。

### 25.1 运行、合规首条与证据

- 运行元信息：2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2；Rhino 2101.2.7-build.81；KubeJS 未安装；端点 `127.0.0.1:28641`（`runclient.log`：`MCP port overridden to 28641 by AUTOJS_PORT`）；世界 `New World` 同一存档，单人 `Dev`；EULA 未改动，正常 `mc.stop()` 保存退出。
- 合规首条：`status-boot.json` 在首条 eval 前保存（16:06:37.747），随后第一条 client eval 原文即 `AutoJS.background(true)`（`01-background.json`，16:06:37.907，`isError=false`、`ok=true`、`diagnostics=["AutoJS background debug mode on: mouse released, no screen opened, the world keeps ticking"]`）；第二条 client eval 才设置主音量，回读 `{"master":0.0,"pauseOnLostFocus":false}`（`02-mute.json`）；`03-openworld` 之后进入同一存档，`status-ingame.json` 补记 server/client 双方可用。
- 历史 17 的协议错误仍保留：§24 与 `acceptance-runs/callboat-17/run-notes.json` 记录 15:52:39 首条 `BG` → `ReferenceError`、15:52:39 静音、15:52:43 才 `background(true)`；17b 的首条 `background(true)` 是对该偏差的合规补正，不改变 17 的原始记录与“不记通过”结论。
- 构建边界：17b 只执行 `verifyHotDebug`（`BUILD SUCCESSFUL in 861ms`），**未做 clean build 或测试**；`runclient.log` 结束 `BUILD SUCCESSFUL in 1m 16s`、`EXIT=0`。不得把本次 verifyHotDebug 或客户端启动当作构建/单测证据。
- 证据目录 `acceptance-runs/callboat-17b/`：`evidence/` 16 个 JSON（`01`–`14` 与 `status-boot`/`status-ingame`）、`scripts/` 13 个 `.js` + `mcp_call.py`、根目录 `callboat_success_client.png` 与 `run-notes.json`。

### 25.2 实际预置与请求路径

- `04-state.json`（tick 191759）：队伍 `45ebd6b0-b1af-4b32-a208-9b0c7cb89c05`、`badges=7`、等级 3；船数 2，boat2 `0021974d-404e-4081-b7e6-9fee6c850444` 在 `(-1.5,106.52,25.5)`、乘客 1（Dev 在船上），boat1 `75cd3e2c-3334-404a-bdb0-e288252c9ad9` 空船在 `(-5.5,106.0,70.5)`；extra `{}`。
- 下船：`05/06-dismount` 用 `options.keyShift` 与 `input.shiftKeyDown` 的按下/释放（合成键状态，非 OS 物理 Shift）；`07-after-dismount.json`（tick 191921）server `playerVehicle=null`，boat2 乘客 0，玩家 `(-1.5,107.09,25.5)`，船数仍 2。
- 请求路径：`08-open-book` 以 `keyboardHandler.keyPress/keyRelease` 回调按 H（合成键盘，非 OS 物理按键），`09-tab2` 为 `TeamBookScreen` 且 `tab2`，`10-click-call`（脚本 `scripts/10-click-call.js`）对行 `Call nearby boatRequest` 的 `cmd2` 执行 AUI DOM `click()`，经 `TeamWire` 发送支援请求（DOM 点击，非物理鼠标）；结果与服务端回读见 `evidence/11-result.json`、`evidence/12-server.json`。
- 实际预置核对：世界船数 2，呼船前 boat2 在玩家旁约 0.57 格且为空船（boat1 在 `(-5.5,106.0,70.5)` 远处）、等级 3 三项支援 `unlocked:true`、extra `{}` 冷却就绪；符合 F04 前置“附近有既有空船、支援 3 已解锁且冷却就绪、记录船只数量”。

### 25.3 结果核对

- client `11-result.json`（`now=192191`）：`result=ok`、`action=support`；`call_boat` 的 `cooldown=1061`、`unlocked=true`；新增标记 `d1d8126f-7763-464a-8b0c-2a01a8cd46a7`，`name=Oak Boat`、`kind=entity`、`entityUuid=0021974d-404e-4081-b7e6-9fee6c850444`、`pos=(-1.5,106.78,25.5)`、`until=193252`。
- server `12-server.json`（tick 192201）：extra `{call_boat:193252L}`、`containsCallBoat=true`、`boatCallUntil=193252`；**船总数 2**，boat2 仍为同一 UUID `0021974d-404e-4081-b7e6-9fee6c850444`、`(-1.5,106.49,25.5)`、**乘客 0**；boat1 仍为 `75cd3e2c...`、`(-5.5,106.0,70.5)`、乘客 0；玩家 `(-1.5,107.057,25.5)`、`playerVehicle=null`；server 标记 id/名称/kind/`entityUuid`/`until` 与 client 一致，`state=active`。
- 一致性：同一 boat UUID、船数 2→2（未生成新船）、乘客 0、client/server 标记 `entityUuid` 均为 `0021974d...`，server extra 与 client 冷却指向同一截止 tick `193252`。
- 位置：玩家—船距 `107.057−106.49=0.567`，即 **0.57 格**；但呼船前（`07`：玩家 107.09、船 106.52）也约 0.57 格，故 17b **只证明既有空船的有效呼船效果（标记+冷却），不能证明把船从远处移动了 0.57 格**。
- 冷却：由 `until=193252` 与配置 1200 tick 推算请求 tick `192052`，落在点击前快照 tick 191921 与首次回读 192191 之间；首次回读距请求 139 tick，得 1061，与 1200−139 一致。**未做请求后 <1 s 采样**，1200 tick 由 until 与请求 tick 推算，不是起始冷却的直接采样。
- 截图：`acceptance-runs/callboat-17b/callboat_success_client.png`，65599 B、854×480、sha256 `0479caea6a3c30ef397f33aa684e1bb023f6ebf70043e2db48de55abf32d915f`；Coordination 页显示 `Call nearby boat 47 s`、HUD `1 P 3 M LV. 3 Row`，`13-png` 回读 `screen=TeamBookScreen`、`volume=0.0`。**该图只显示冷却倒计时，未拍到明确的一次性成功提示/确认，也没有矩阵要求的 `F04_call_empty_boat_client.png` 文件名。**

### 25.4 矩阵定位与重新统计

- **F04（支援 3：呼叫附近空船）= 仍待测，只新增“呼船有效效果证据已取得”备注**：17b 以合规首条脚本证明同一既有空船 UUID 被调用、船数 2→2、乘客 0、标记 `entityUuid` 对应船、1200 tick 冷却、client/server 一致。仍缺：本次最小复测未重做“有乘客时不调用”“无目标不消耗”独立场景；无冷却内重复触发拒绝（属 F06）；**UI 完整反馈不足**（仅冷却 47 s 倒计时，未拍到明确的一次成功反馈）；**标准取证不足**（未使用矩阵名截图、DOM 点击非 OS 物理输入、无 <1 s 冷却采样、未读 server 支援 id/状态）。**不能声称全部 F04 通过**。
- **F06（支援冷却与安全）= 仍待测**：17b 的 extra `{call_boat:193252L}` 与 client 1061/until 193252 再次印证 `call_boat` 1200 tick 冷却；仍缺冷却内重复触发拒绝、跨维度/离线、server 支援 id/状态/消耗检查。
- B17/B18 不受影响（B17 失败、B18 待测）；A07/C01 仍阻塞；C04/C05 保持通过（本轮未新增 C04/C05 证据）。
- **重新统计：68 待测 / 2 阻塞 / 1 失败 / 2 通过（合计 73）**；17b 不新增通过、失败或阻塞，与 §22–§24 的 68/2/1/2 一致。历史值不变：§15–§21 的 70/2/1/0、§14 的 69/2/2、§9–§13 的 71/2/0 仍为各阶段历史。
- 限制：单人、集成服务器、同一 `New World` 存档、等级 3、非干净安装；仅 `verifyHotDebug`，未做 clean build/测试；Shift/H/鼠标点击均为脚本回调或 DOM，不是 OS 物理输入；测试世界未新建地形，仅因下船出现玩家/乘员状态与船体浮动变化。

## 26. callboat-17c/17d 合规补充：载客拒绝、双水池、移船与冷却（2026-12-15）

> 本节归档 `acceptance-runs/callboat-17c/`、`callboat-17d/`，并复核 `callboat-17b/`。**17 的首条 eval 协议失败（误发 `BG` → `ReferenceError`）完整保留在 §24，不删除、不覆盖、不改写；17b、17c、17d 均合规：`status-boot`/`status-ingame` 先行，第一条 client eval 原文均为 `AutoJS.background(true)`（`isError=false`、`ok=true`、diagnostics 含 background 开启）**。17b/17c/17d 的 F04 结果仍**不记通过**：**F04 仍需明确的一次性成功通知/确认截图才可考虑通过**，本节不提前通过。合计仍 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**。

### 26.1 运行、合规首条与证据

- 17b（复核 §25）：首条 client eval 16:06:37 为 `AutoJS.background(true)`；`evidence/` 16 JSON、`scripts/` 14 文件（13 `.js` + `mcp_call.py`）、PNG 65599 B sha256 `0479caea...`；仅 `verifyHotDebug` 861ms，`runclient.log` `EXIT=0`。
- 17c：2026-12-15；首条 client eval 16:19:31 为 `AutoJS.background(true)`，`status-boot`/`status-ingame` 先于 eval；端点 28641；世界 `New World` 单人 `Dev`；队伍 `45ebd6b0...`、`badges=7`、**等级 3**；集成服务器，无 dedicated server；EULA 仍 `false`；`verifyHotDebug` 822ms（无 clean build/测试），`runclient.log` `BUILD SUCCESSFUL in 4m 17s`、`EXIT=0`；`evidence/` 18 JSON、`scripts/` 14 文件（13 `.js` + `mcp_call.py`）、PNG `callboat_occupied_noBoat_client.png` 32713 B、854×480、sha256 `0de2488c8c0c8bb8a84ef02a31f4f74f922b486d07675d28fb4529b323b31ee1`；编号 eval 均 `isError=false`、`ok=true`（`01-background` 带 background diagnostics）。
- 17d：2026-12-15；首条 client eval 16:28:12 为 `AutoJS.background(true)`，`status` 先于 eval；端点 28641；同一 `New World`、单人 `Dev`、`badges=7`、**等级 3**、EULA `false`；`evidence/` 42 JSON、`scripts/` 31 文件（30 `.js` + `mcp_call.py`）、PNG `callboat_success_client.png` 70071 B、854×480、sha256 `6037ee5c409de16149023f592146bbf0a7896dc3a264a3e6574c5bb6bb97c686`；`runclient.log` `BUILD SUCCESSFUL in 8m 25s`（日志末尾无 `EXIT=0` 行，`run-notes` 记正常退出并保存世界）；**17d 证据中无 verifyHotDebug/clean build 日志**，不得把启动当构建/单测证据。
- 17d 首脚本失败不隐去：第二条 eval（16:28:19）静音脚本误写 `Java.lang.Double.valueOf(0.0)`（`Java.lang` 未定义）→ `isError=true` TypeError；16:28:28 改用 `Java.loadClass("java.lang.Double")` 成功，`02-mute.json` 为成功重跑，**失败原文被覆盖，只保留在 `run-notes.json`**。此外 `27-click-call-capture.json` 保留 `isError=true` 原文（见 §26.5）。
- 输入方式与限制：17b/17c/17d 的下船/上船为 `options.keyShift`/`input.shiftKeyDown` 或 `gameMode.interact` 客户端 API，H 为 `keyboardHandler` 回调、请求为 AUI DOM `cmd2.click()`，**均非 OS 物理键鼠**；均为单人、集成服务器、等级 3、非干净安装。

### 26.2 两个真实安全水池证据

- 玩家池（17 建立、17b 使用、17d 复核）：`x[-3,-1] z[24,26] y106`；`09-verify-pools.json` 的 `poolPlayer.ok=true`，9/9 格均 `water=true`、`source=true`、`solidBelow=true`、`aboveEmpty=true`、`above2Empty=true`。
- 第二池（17d 建立、复核）：`x[4,6] z[24,26] y106`；`08-build-second-pool.json` 记录 36 项变更：9 格 `Water→Water`、6 格 `Yellow Terracotta→Stone`、3 格 `Grass Block→Stone`、18 格 `Air→Air`，即 y106 水格原已存在、y105 池底改为 Stone；`09-verify-pools.json` 的 `poolSecond.ok=true`，9/9 格同样满足 `water/source/solidBelow/aboveEmpty/above2Empty`。
- 两池均为 server 真实水源方块；水池周边盆地存在非源流动水，会推动游泳玩家和空船（见 §26.5）。17b 的呼船发生在玩家池旁 `(-1.5,106.52,25.5)`（17b 自身无池核验 JSON，由 17d `09` 补核）；17d 的 boat2 最终从第二池实移到玩家池。

### 26.3 17c 载客船拒绝

- 预置 `04-state.json`（tick 194450）：玩家 `Dev` `(-1.5,106,25.5)` 未骑乘；船数 2，boat2 `0021974d-404e-4081-b7e6-9fee6c850444` 在 `(-1.5,106.52,25.5)`、乘客 0，boat1 `75cd3e2c-3334-404a-bdb0-e288252c9ad9` 在 `(-5.5,106,70.5)`、乘客 0；extra `{}`、`call_boat` 0。
- 上船 `05-board.json`：从 0.52 格调用 `gameMode.interact(MAIN_HAND)` 返回 `SUCCESS`（非 OS 物理右键、无传送）；`06-board-check.json`（tick 194667）server `playerVehicle=0021974d...`，boat2 乘客 `[Dev]`、pax 1，boat1 pax 0，船数 2。
- 等待与请求：`07-wait-start` tick 194934；sleep 62 s 后 `08-after-wait` tick 196178，delta **1244 tick ≥1200**，期间 extra 仍 `{}`、until 0、playerVehicle/乘客不变、船数 2；`09-client-before-click` now 196176 三项 `cooldown=0`；`10/11/12` 经 H 打开 `TeamBookScreen`、tab2、DOM click `Call nearby boatRequest`（`cmd2`）。
- 结果：client `13-result.json`（now 196456）`result=no_boat`、`action=support`，三项 `cooldown=0`、`marks=[]`；server `14-server-after.json`（tick 196465）extra `{}`、`containsCallBoat=false`、`until=0`，船数仍 2，boat2 同 UUID `(-1.5,106.52,25.5)`、乘客 1 `[Dev]`，boat1 pax 0，`playerVehicle` 仍 boat2；**未生成新船/实体、未新增标记、未产生冷却**。
- 截图 `callboat_occupied_noBoat_client.png` 32713 B：Coordination 页显示 `No empty boat nearby`、三项 `Request`、HUD `1 P 3 M LV. 3 Row`；`15-png` 回读 `screen=TeamBookScreen`、`volume=0.0`；`16-stop` 正常退出。17c 无新增脚本失败。

### 26.4 17d 移船、距离、数量与冷却

- 下船与预置：`04-state` tick 197199 玩家在 boat2 上；`05/06` 合成 Shift 下船；`07` tick 197546 玩家 `(-1.5,107.09,25.5)`、`playerVehicle=null`、boat2 乘客 0；`10-setup-boat` 将 boat2 从 `(-1.5,106.52,25.5)` 设为 `(5.5,106.52,25.5)`（测试预置 setPos，pax 0），距玩家 7.02；`11-pre-call` tick 198325 boat 已漂到 `(5.4456,106.521,25.545)`、距玩家 6.97、extra `{}`、until 0。
- 首次尝试（未达目标，保留）：`12` client cooldown 0；`13/14` H+tab2；`15` DOM click；`16-result` now 198807 `ok`、cooldown 957、标记 `3973885b-f526-4bbb-83de-87fb4cf147db`（Oak Boat、`entityUuid=0021974d...`、until 199764）；`17-server-after` tick 198810 extra `{call_boat:199764L}`、boat2 同 UUID 位于 `(1.713,106,32.882)`、pax 0、船数 2、玩家 `(-1.5,106,25.5)`、距离 8.05。原因：玩家位于玩家池中心，`24-safe-water-scan` 显示 `(-2,106,25)` `boxHitsPlayer=true`、`noCollision=false`，安全水面排除玩家占位池心，呼船落到远处安全水格并消耗冷却；**不是玩家池旁移船**。
- 第二次尝试（含脚本 bug）：`18` tick 200223 extra `{}`；`19` client cooldown 0；`20` 重置 boat2 到 `(5.5,106.52,25.5)`；`21-click-call-capture` 因返回表达式 bug 仅返回 `{"clicked":...,"noButton":true}`（仍已点击并消耗冷却）；`22` tick 200950 extra `{call_boat:202022L}`、boat2 仍在 `(1.713,106,32.882)` pax 0、船数 2、玩家 `(-1.5,106,25.5)`、距离 8.05；`23` now 200947 cooldown 1075。
- 中间失败/探测：`24-safe-water-scan` 的 `playerPos` 编码损坏为 Rhino `FieldAndMethods` 转储（候选列表仍可读，未用于最终结论）；`25` 将玩家移到池边 `(-2.75,106,25.5)`；`26/26b` 最终预置 tick 204889 将 boat2 设到 `(5.5,106.52,25.5)`、pax 0、船数 2，玩家在干岸 `(-6.5,106,20.5)`、距船 13.010；`27-click-call-capture` **`isError=true` `EcmaError: ReferenceError: "bs" is not defined`**，未点击，`28-inspect-blocks` extra 仍 `{}`；`29/30` 试探干岸/候选点；`31` 将玩家传到干岸 `(-6.5,106,20.5)`。
- 最终请求与实移（raw）：`32-final-click-capture` tick 204892 pre：boat2 `(5.471861418368821,106.52071375110432,25.523310764275156)`、pax 0、total 2、extra `{}`、until 0、marks `[]`，命中 `cmd2`；同一 tick t0：extra `{call_boat:206092L}`、until 206092，boat2 **同一 UUID** `0021974d-404e-4081-b7e6-9fee6c850444` 到 `(-1.5,106.42738549804687,25.5)`、block `[-2,106,25]`、pax 0、total 2，玩家 `(-6.5,106,20.5)`、距离 7.08397；server 标记 `994ffba0-defa-4d80-9dfd-97f7d20c73b6`（Oak Boat、kind entity、`entityUuid=0021974d...`、until 206092、state active）；t2 tick 204894 船在 `(-1.5,106.44837,25.5)`、距离 7.08527、pax 0、total 2。raw `dispFromSetup=7.0`、`preToT0=6.971900388607887`；**`run-notes.json` 文字写 6.992 与 raw 不一致，本报告保留两值并以 raw 6.9719 为主**。
- 后续回读：`33-client-result` now 205057 `result=ok`、`action=support`、`call_boat.cooldown=1035`、其余两项 0，client 标记同 id/`entityUuid`/until 206092；`35-server-after` tick 205069 extra `{call_boat:206092L}`、boat2 同 UUID `(-1.5,106.524,25.5)`、pax 0、`playerVehicle=null`、船数 2、boat1 仍 `(-5.5,106,70.5)` pax 0、距离 7.117；`36-click-cooldown` now 205457 `clicked:null`（冷却期无 `Request` 按钮）；`37` now 205467 cooldown 625；`38` tick 205474 extra/until 206092 未变、boat 未变；`39-stop` 正常退出。
- 汇总：同一 boat2 UUID；raw 位移 **6.9719 格**（setup 位移 7.0；run-notes 6.992，差异已保留）；玩家—船距离 **12.993→7.084（减少 5.909）**，后续 7.117；**船数 2→2**（无新船）、boat2 乘客 0、boat1 未动；标记 server/client `entityUuid` 均为 boat2；server until 206092 − 请求 204892 = **1200 tick**；client 首次回读 1035（now 205057，距请求 165 tick，与 1200−165=1035 一致）；PNG `acceptance-runs/callboat-17d/callboat_success_client.png` 70071 B、sha256 `6037ee5c...`，画面为 Coordination、`Call nearby boat 52 s`（**run-notes 文字写 53 s，PNG 实拍为 52 s，以 PNG 为准**）、该行无 `Request` 按钮、HUD `1 P 3 M LV. 3 Row`。
- **关于“12 秒冷却”**：17d 全部 JSON 的 `call_boat.cooldown` 读数为 957（now 198807）、1075（now 200947）、1035（now 205057）、625（now 205467），没有 240 tick（12 s）读数；server 为 1200 tick，PNG 显示 52 s。**现存证据不支持 12 s 冷却，故不将 12 s 写成实测值**；仅按 1200 tick、1035、625、52 s 归档。

### 26.5 17d 全部脚本/测试失败与异常（不隐去）

- 首版静音脚本：16:28:19 `Java.lang.Double`（undefined）→ `isError=true` TypeError；16:28:28 正确重跑成功并覆盖 `02-mute.json`，失败原文仅在 `run-notes.json`。
- 首次呼船尝试（15–17）：`result=ok` 且消耗 1200 tick 冷却（until 199764），但玩家占池心导致安全水面排除池心，船落到 `(1.713,106,32.882)`、距玩家 8.05，**未实现向玩家池移动**；原始 `16/17` 保留。
- 第二次尝试（20–23）：`21` 返回表达式 bug（仅返回 `clicked/noButton`）仍点击并消耗冷却至 202022，船仍落 `(1.713,106,32.882)`、距玩家 8.05；`22/23` 保留。
- `24-safe-water-scan`：`playerPos` 输出为 Rhino `FieldAndMethods` 转储（编码损坏），候选列表未用于最终结论。
- `27-click-call-capture`：`isError=true`、`ReferenceError: "bs" is not defined`，未点击；`28` extra 仍 `{}`。原文保留。
- `36-click-cooldown`：因冷却期无 `Request` 按钮 `clicked:null`，**未捕获协议层冷却拒绝文案**；仅 `37`/`38` 显示 cooldown 625、until 206092 未变。
- 最终请求方式偏差：因玩家在池心会与船目标碰撞且流动水推人，最终让玩家站干岸 `(-6.5,106,20.5)`（非池心）；`30-sim-candidates` 的 dry20 仅玩家池心 `(-2,106,25)` 在 10 格内、距离 7.089；玩家距船 7.1 格，第二池中心与玩家池中心水平相距 7.0；已明确报告。
- 第二池构建：y106 的 9 格原已是 Water，y105 的 Grass Block/Yellow Terracotta 改为 Stone；池验证通过但确为测试世界方块修改。
- 水流漂移：boat 预置 `(5.5,106.52,25.5)` 后漂到 pre-click `(5.47186,106.52071,25.52331)`；最终 setup tick 204889 与 pre-click tick 204892 紧邻；raw 位移 6.9719 与 setup 位移 7.0、run-notes 文字 6.992 三者不一致，已保留。
- 日志与退出：`runclient.log` 有 ApricityUI external debugger `java.net.BindException: Address already in use`（127.0.0.1:25321）与既有 `SKILL.md` 无效路径噪音，不是 `call_boat` 失败；日志末尾为 `BUILD SUCCESSFUL in 8m 25s`，无 `EXIT=0` 行，`run-notes` 记正常退出、保存世界、端口关闭。`13-open-book` 同 tick 读屏为 null，`14-tab2` 随即确认 `TeamBookScreen`，属读取时序。
- 17d 无 verifyHotDebug/clean build 日志；17b/17c 只有 `verifyHotDebug`（861ms/822ms），均无 clean build/单测。本轮仅文档整理，未改源码、未运行游戏或构建。

### 26.6 矩阵定位与重新统计

- **F04（支援 3：呼叫附近空船）= 仍待测**：17c 补了“有乘客时不调用、`no_boat` 不消耗不生成”；17d 补了双真实水池、同一 UUID raw 6.9719 格实移、距离 12.993→7.084 减少、船数 2→2、乘客 0、1200 tick/PNG 52 s、标记 `entityUuid` 对应船；17b/17c/17d 首条均合规。但 **F04 仍需明确的一次性成功通知/确认截图才可考虑通过**：17b/17d PNG 只有冷却 47 s/52 s，未拍到成功率/确认提示；未生成矩阵要求的 `F04_call_empty_boat_client.png`；17d 最终玩家站在干岸而非池心、DOM 点击非 OS 物理鼠标、无 <1 s 冷却采样，且 raw 位移/冷却与 run-notes 文字有差异。**不提前通过，F04 仍待测。**
- **F06（支援冷却与安全）= 仍待测**：17d 的 1200 tick 与 36 的“冷却期无按钮”再次印证冷却存在，但 36 `clicked:null` 不是协议拒绝，仍缺冷却内重复触发拒绝文案/状态、跨维度、离线、server 支援 id/状态/消耗检查。
- **F05 = 待测**（仅等级 3，无逐级解锁）；**C04/C05 保持通过**（本轮无 C04/C05 新证据）；**B17 失败、B18 待测、A07/C01 阻塞**（无真实第二玩家）。
- 17 的首条 `BG` 协议失败保留在 §24，**17 仍不记通过、不作严格验收证据**；17b/17c/17d 的合规不反过来改写 17。**重新统计：68 待测 / 2 阻塞 / 1 失败 / 2 通过（合计 73）**，无新增通过/失败/阻塞。
- 限制：单人、集成服务器、同一 `New World`、等级 3、非干净安装；测试世界保留 17/17d 的两处 3×3 水盆、boat 位置设置/移动与玩家传送；所有输入为脚本 API/合成回调。

## 27. feedback-18 C04/C05 复核与异常记录（2026-12-15）

> 本节以 `acceptance-runs/feedback-18/` 的原始 JSON、脚本与 PNG 为准；C04 两端消失差实测 1/3 服务器 tick、服务端每 tick 无 gap 采样，**≤5 服务器 tick（250ms）是事后设定的比较口径，不是原矩阵明文，也不是产品保证**；C05 本轮公开 API 填 16 + 真实 GLFW V 第 17 个 `mark_limit`、HUD `Waypoint limit reached (16)`、地图 16/16 编号 1-16，与 §22 markers-13 删除补建证据**共同支撑通过，不替换 markers-13**。C04/C05 保持 **通过**；本节当时合计 68 待测 / 2 阻塞 / 1 失败 / 2 通过，后续见 §28–§31 为 64 待测 / 2 阻塞 / 1 失败 / 6 通过；仅文档归档，未改源码、未构建游戏。

### 27.1 运行与首条

- 2026-12-15；target `neoforge-1.21.1`；JDK 21（temurin-21.0.10）；AutoJS 28641 回环；世界 `New World` 单人（集成服务器，无 framebuffer）；854×480、GUI scale 2.0（guiScale 自动=0，GUI 427×240）、en_us、主音量 0.0、pauseOnLostFocus=false。`evidence/status-boot.json` 先于任何 eval 保存；首条 client eval 严格 `AutoJS.background(true)`（`evidence/01-background.json`：`ok=true`、`isError=false`、diagnostics 含 background on），第二条静音回读 `master=0.0`（`evidence/02-mute.json`）。
- 证据目录 `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/feedback-18/`：`scripts/`（含 `01..57`、`c04_poll.py`、`c04_trial.py`、`mcp_call.py`）、`evidence/` 原始 JSON（含 `c04_t1/`、`c04_t1b/`、`c04_t2/` 采样 JSONL 与 `poll_summary.json`）、`evidence/build.log`、`evidence/build-rebuilt.log`、`evidence/runclient.log`、`run-notes.md`/`run-notes.json`。

### 27.2 C04 标记过期（通过，口径明确）

- 方法：清空后用公开 `Markers.add` 创建单个 C04 标记并记录 `until`；两个 Python 线程以 3ms 下限无固定周期并发调用 eval_js，server 读 `Snapshot.build+Markers.describe`、client 读 `TeamWire.state()`；服务端采样覆盖连续每个 tick（`poll_summary.json`：`distinctTicks == tickMax-tickMin+1`、`gapsOver1=[]`）。
- 有效第 1 次（C04-T1B）：`until=226916`；server 首次 `marks=0` tick **226916**（前一 tick 226915 仍 1，`expiredAt=226916`/`expired=1`）；client 首次 `marks=0` 快照 now **226917**（cTick 226916）；差 **1 tick**；样本 server 705 / client 475、errors=0（`evidence/c04_t1b/poll_summary.json`）。
- 有效第 2 次（C04-T2）：`until=228434`；server 首次 `marks=0` tick **228434**（前一 tick 228433 仍 1）；client 首次 `marks=0` 快照 now **228437**（cTick 228437）；差 **3 ticks**；样本 server 700 / client 487、errors=0（`evidence/c04_t2/poll_summary.json`）。
- 两次差 1/3 服务器 tick（≤5 tick/250ms 为事后设定的比较口径，非原矩阵明文或保证）；清前存在、截止前 server/client 存在、过期后两端 0、地图标记行/Assign/Remove 消失（relogin DOM：`0 / 16`、仅 Survey 控制行与 `Press V in the world to share a point`）、重登不复活（server tick 229309 count 0、client count 0；`evidence/50-relog-disconnect.json`、`50b-title-check.json`、`51-reopen.json`、`52-after-relog-server.json`、`53-after-relog-client.json`、`56-after-relog-dom.json`、`57-after-relog-png.json`）。截图 `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/feedback-18/client_c04_relogin_map_0of16.png`（73005 B，854×480，sha256 `d6ecea1c58f9476574754d5d9bc573d82cd44839d3329d83d6d1696a1871cdc6`）。全部 C04 期望成立，记通过。
- **原始失败窗口保留为异常**：首次 C04-T1（`until=224539`）轮询启动晚于过期（首样本 tick 224565），未捕获跃迁、`lastOneBeforeZero=null`，原始数据保留在 `evidence/c04_t1/`（`poll_summary.json`、`poll_server.jsonl`、`poll_client.jsonl`、`poll_stdout.json`）与 `evidence/40-c04-setup1.json`，不计入结果，后续补做 T1B/T2 两次完整试验。

### 27.3 C05 标记上限（通过，与 markers-13 共同证据）

- 公开 API 填 16：清除旧点（含中途误按 V 产生的 1 个 Yellow Terracotta 标记，`evidence/20-c05-fill16-final.json` cleared 公开 `unmark` 返回 ok）后，用公开 `Markers.add(player, Vec3, "place", name)` 填充 16 个不重复合法可达点（C05-01..16，y=106 空位、下方实心、距玩家眼 3.26–15.12 格、最小两两距离平方 26.0），16/16 返回 `ok`；server 16 个唯一 ID（`evidence/22-c05-server-compact.json`），client `TeamWire.state()` 16 个同名同 ID（`evidence/21-c05-client16.json`、`26-c05-client-ids.json`）。
- 第 17 个：玩家视角对准新方块 `minecraft:yellow_terracotta` (-12,105,39) 顶面（距离 17.2 格、非已有标记且与全部标记 >5 格，`evidence/11-c05-aim2.json`），真实 GLFW V 键 press/release（`evidence/23-c05-vkey-final.json`）：client snapshot `seq=3`、`result=mark_limit`、`action=mark`、`count=16`（`evidence/24-c05-notice-final.json`）；server `Markers.apply("mark")` 返回 **`mark_limit`**、`idsUnchanged=true`、16 个旧 ID 与 client/server 完全一致（`evidence/27-c05-server-after-v-final.json`）；无淘汰、无超限。
- HUD 与地图：HUD `overlays/squad_hud.html #notice` 文本实时为 **`Waypoint limit reached (16)`**（`evidence/24-c05-notice-final.json`，`client_c05_hud_notice_final.png` 283666 B 可见），地图界面同时显示 `16 waypoint limit reached. Remove one first.`；H 键 + tab1 地图文本 `16 / 16`，16 个标记行编号 1..16 对应 C05-01..16，pin 文本含 1..16（DOM `rowCount=17` 含 Survey 控制行，`evidence/31-c05-map-dom.json`），截图 `client_c05_map_16of16.png`（76153 B，854×480）。
- 早期无效尝试与异常：07-c05-fill16（2 个 `duplicate` 仅得 14 个，超长截断）、08/09/10/20 的 Vec3 字段访问截断由完整紧凑回读 22/27 取代；中途误按 V 产生的 1 个标记已公开 unmark 清除后重做完 C05（最终 seq 3 为 `mark_limit`）。全部 C05 要求满足，记通过；markers-13 的删除/补建证据保留，与 feedback-18 上限/HUD 证据共同构成通过依据，**不是替换**。

### 27.4 构建失败与修复（异常记录）与截图/JSON 索引

- **首次 SquadHud 构建失败（保留）**：初次 `clean build verifyHotDebug` 因 `SquadHud.java:63` 引用未定义的 `target`/`text` 编译失败（`evidence/build.log`，exit 1，`BUILD FAILED in 3s`，错误 `找不到符号 变量 target ... text(target, "notice", ...)`）；主代理修复为 `document.getElementById/setTextContent` 后重新执行成功（`evidence/build-rebuilt.log`，`BUILD SUCCESSFUL in 4s`，10 tasks executed，exit 0，verifyHotDebug 解析 AutoJS 1.0.2 与 Rhino 2101.2.7-build.81）。首次失败日志保留为异常，不删除。
- 其他异常：早期 Rhino Vec3 字段内联访问序列化 `FieldAndMethods` 导致 07/08/09/10/20 超长截断（以 22/27 完整紧凑回读为准，ID 在 20/22/26/27 一致）；地图截图 854×480 仅显示顶部若干行，但 16 行/编号/pins 已由 DOM 程序化核验（row 16/C05-16 存在，`evidence/31-c05-map-dom.json`）。
- 截图索引（`acceptance-runs/feedback-18/`，均 854×480）：`client_c05_hud_notice_final.png` 283666 B（HUD notice `Waypoint limit reached (16)`，`evidence/25-c05-notice-png.json`）；`client_c05_map_16of16.png` 76153 B（地图 `16 / 16`、编号 1-16，`evidence/32-c05-png-map.json`）；`client_c04_relogin_map_0of16.png` 73005 B（重登地图 `0 / 16` 无标记行，`evidence/57-after-relogin-png.json`）；另有早期 `client_c05_notice_visible.png` 287420 B（`evidence/19-c05-notice-png2.json`）。
- JSON 索引：`evidence/20-c05-fill16-final.json`、`21-c05-client16.json`、`22-c05-server-compact.json`、`23-c05-vkey-final.json`、`24-c05-notice-final.json`、`26-c05-client-ids.json`、`27-c05-server-after-v-final.json`、`31-c05-map-dom.json`、`c04_t1b/poll_summary.json`、`c04_t2/poll_summary.json`、`c04_t1/poll_summary.json`（保留失败）、`40-c04-setup1.json`、`50..57` 重登链、`build.log`（保留失败）、`build-rebuilt.log`（修复成功）。
- 状态统计（本节当时）：C04/C05 通过（2）、B17 失败（1）、A07/C01 阻塞（2）、其余 68 待测，合计 68 待测 / 2 阻塞 / 1 失败 / 2 通过；后续 roster-15/callboat-18 见 §28–§31，当前为 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**。仅修改两份文档，未改代码、未构建游戏。

## 28. roster-15 A01/B03/A08/B04 归档（2026-12-15）

> 本节只归档 `acceptance-runs/roster-15/`。按原矩阵明文，不增设物理鼠标等前提：A01/B03/A08 全部既有期望满足，记 **通过**；B04 缺重进保持，仍待测。当时合计 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（B13 前）。

### 28.1 运行与证据

- 日期 2026-12-15；target `neoforge-1.21.1`；JDK 21.0.10；AutoJS 1.0.2（28641）；`verifyHotDebug clean build exit 0, 16 seconds`；首条 client eval `AutoJS.background(true)`、主音量 0.0；新建隔离世界 `acceptance-roster-15`（seed 20261215，Survival/NORMAL，allowCommands=true，Dev，10 个 mod），`New World` 未触碰，EULA 未改。根目录 `A01/B03/A08 .js/_server.json/_client.png/_notes.md`、`A01_empty_team_hud.png`、`A08_maid_limit_after_swap.png` 与 `evidence/` 55 个文件（54 个 JSON 含 `world_config.json`、另有 `build.log`）、`scripts/` 52 个脚本。
- 失败保留：首次 `TeamWire.send` 传 String UUID 触发 `EvaluatorException Can't find method send(string,string,string)`，改 `java.util.UUID` 重试且 server 未变更；首次 world-info 用错 gamerule key/难度 API 修正后成功。

### 28.2 A01 空队创建（通过）

- `10-empty-dom.json` 空态 `No active squad` + `Create squad`（cmd0）；`11-click-create.json` 为 `AUIDOMclick`，`12/13` 返回/回读 `result=ok/action=create`、team `5499a27f-7e7f-4b28-baa9-90d90e12ffbc`、leader=P1、players=1、maids=0，server `teamCount=1`；`15/16/17` 重复 `create` 返回 `already_in_team`，server 仍 `teamCount=1`、同 team id、players=1、maids=0；截图 `A01_empty_team_client.png`（43906 B）、`A01_empty_team_hud.png`（286508 B）。DOM `Element.click()` 非物理鼠标，但原矩阵只要求打开队册执行创建/重复创建并由 server 回读，未要求物理鼠标；全部满足，记通过。

### 28.3 B03 个人分组切换（通过）

- 三只真实女仆 M1/M2/M3（uuid `c0ed4a9e...`、`2b08f632...`、`1c096fd6...`）编入默认 dawn；`25/26` 设 M2/M3 dusk：server groups M1=dawn、M2/M3=dusk；`select` all=[M1,M2,M3]、oneM1=[M1]、dawn=[M1]、dusk=[M2,M3]。`27/28` M1→dusk：groups 全 dusk、dawn=[]、dusk=三只，M2/M3 仍 dusk；`29/30` M1→dawn：恢复 M1=dawn、M2/M3=dusk 及对应 select 集合；`31/34` client 同步 M1 dawn、M2/M3 dusk；`33-b03-png` 队册 3/3，M1 `Dawn → Dusk`、M2/M3 `Dusk → Dawn`，固定提示行 `Limit: 3 companions per player…` 非错误反馈；截图 `B03_group_switch_client.png`（45338 B）。全部既有期望满足，记通过。

### 28.4 A08 每玩家 3 女仆上限（通过）

- 真实 EntityMaid M1/M2/M3/M4（均为 `EntityMaid`、tame=true、owner=Dev）；先编入 M1/M2/M3，server count=3、id 集合不变（`23b/24b`）。`37/38/39` M4 `bind` → client `result=maid_limit/action=bind`，server 仍 3 只且 id 完全相同，`40-a08-limit-png` 反馈 `Limit: 3 companions per player`，截图 `A08_maid_limit_client.png`（52601 B）；`41/42` 对 M4 `hold` scope=one → `not_bound`、未入队；`43/44/45/46` 解绑 M1 后 bind M4 → `ok`，server 最终 M2/M3/M4 共 3 只（M2/M3 group=dusk、M4 group=dawn），client 同步，`47` 反馈 `Companion added`，截图 `A08_maid_limit_after_swap.png`（52241 B）。原矩阵为每玩家上限，单人 Dev 即该玩家上限测试；全部满足，记通过。

### 28.5 B04 新女仆继承默认分组（待测）

- 上述 A08 最后一次 bind：M4 未显式设组却为 `group=dawn`，同队已有 M2/M3 为 dusk，说明 M4 默认 dawn、不复制其他女仆分组；女仆数在解绑后 2→3，client 同步。**缺项：未执行“重进后再回读”验证 M4 group 与队伍女仆数持久化（矩阵明文要求），且无独立 `B04_new_maid_group_client.png` 命名截图（仅复用 A08_maid_limit_after_swap.png）。** 仍待测，不记通过。

## 29. chunk-16 C02 卸载/重载归档（2026-12-15）

> 本节只归档 `acceptance-runs/chunk-16/`。C02 已补 chunk 卸载/重载与击杀移除，但原矩阵多人前置、不串同类型实体、重进一致仍缺，保持 **待测**。

- 运行：`New World` 单人；`verifyHotDebug clean build exit 0, 16s`；首条 `AutoJS.background(true)`、静音 0.0；游戏命令建立 A `(999,201,999)` 与 B `(1399,201,999)` 两处 11×11 石台（相距 400 格），`forceload` 测试前移除；结束 `97-final` marks=0、`98-quit` 正常保存退出。`evidence/` 90 个文件（含 `build.log`、`chunk16_summary.json`）、`scripts/` 87 个脚本、7 张 854×480 PNG：`A_initial_mark.png` 152436 B、`A_cow_moved.png` 156384 B、`B_suspended.png` 152250 B、`B_suspended_client.png` 52629 B、`A_return_loaded.png` 53270 B、`A_return_hud.png` 163901 B、`A_entity_destroyed.png` 153338 B。
- 正式序列（65–96）：Cow `c0b0429c-6586-4b21-b6d5-037aa73c2abc`；真实 V 键实体标记 `c8f36467-4296-46db-9eae-11c30f453bc3`，`65/67`：kind=entity、entityUuid 正确、until=186700、pos `(1001.5,201.7,999.5)`、server/client state=active。移动 `69/70` 后同 id/UUID/until、pos `(1003.5,201.7,1000.5)`；同时出现独立自动 Raw Beef 资源标记 `069007cb-75bc-4796-a237-0ab1c14e39b2`（非实体标记）。玩家到 B `72–74`：server `aChunkLoaded=false`、cow 不可见、`points=0`，但 `Markers.describe` 保留 `c8f...` `state=suspended`（id/until/entityUuid/pos 不变）；client marks 同步 suspended，但 `clientAChunk=true`（客户端旧区块保留异常，记录并使用 server 权威）。返回 A `79–81`：server chunk loaded、cow 可见、`c8f...` 恢复 `state=active`、id/until/pos 一致，client 同步。击杀 `87–90`：`c8f...` 从 server describe 与 client 消失（仅剩独立 Raw Beef 资源标记，`95` 前清理/总 marks=0），`A_entity_destroyed.png` 记录。
- 早期尝试 12–57/63–64 因 first cow/命中 Stone 等偏差保留为原始记录，不作为正式实体标记结论。
- 判定：覆盖“绑定 UUID 并随移动、死亡后移除、卸载保留并在重载后恢复 state active”；**仍缺：多人/P2 可见（原前置 T1 有 2 名玩家）、无第二只同类 Cow 验证不串标、退出重进一致性**。C02 维持待测。

## 30. bounds-19 C06 边界归档（2026-12-15）

> **前态历史（2026-12-15 bounds-19 归档）：** 本节只归档 `acceptance-runs/bounds-19/` 并恢复 C06 标题；C06 当时有未满足项，保持 **待测**。后续经 `c06-edge-01` 补测与 `c06-feedback-01` 修复后回归，C06 已按原矩阵改记 **通过**，见 §48；本节仅为前态历史，不作当前状态引用。

- 运行：`neoforge-1.21.1`、JDK 21（temurin-21.0.10）、AutoJS 28641、单人 `New World`、854×480、GUI scale 2.0、en_us、音量 0、pauseOnLostFocus=false；`clean build verifyHotDebug` `BUILD SUCCESSFUL in 4s`；`status` 先行、首条 `AutoJS.background(true)`、二次静音，第二轮重启同样合规。`evidence/` 含 00–38 等 JSON、`build.log`、两轮 runclient 日志；根 `C06_mark_map_edge_client.png` 65407 B、`C06_mark_map_edge.js`、`C06_mark_map_edge_notes.md`、`C06_mark_map_edge_server.json`。
- 边界：原 WorldBorder center `(0,0)`、size `59999968.0`、min/max ±`2.9999984E7`，viewDistance/simulationDistance 12；临时 border center `(-9.5,22.5)`、size 128（minX -73.5/maxX 54.5/minZ -41.5/maxZ 86.5）。
- 结果：边界内 `Markers.add(-10.5,108,21.5)` → `ok`、id `f87753d8-7ab3-4cee-947e-0550f920dbff`；边界外 `(70.5,106,22.5)` `insideBorder=false` → `out_of_bounds`、count 1→1、id 不变（不钳制）；边界内未加载 `(-55.5,112,22.5)`（viewDistance 2、`hasChunkAt=false/getChunkNow=false`、loadedChunks 990）→ `unloaded`，调用前后 `hasChunkAt/getChunkNow=false`、loadedChunks 990、marks 0→0（未强制加载）。Field map 截图 `C06_mark_map_edge_client.png` 显示 `1/16`、`C06-Inside -10·108·22`；最终 border/视距恢复、marks=0、正常保存退出；客户端日志仅既有 ApricityUI SKILL 路径噪音。
- 缺项/限制（不记通过）：`Markers.add` 直接公开 API 不经 TeamWire，地图 feedback 不显示 `out_of_bounds`/`unloaded`；截图聊天叠加 `[C06] Markers.add: outside=out_of_bounds ...` 左缘遮挡且非模组 UI 提示；未单独测试“超远坐标”；未观测/对比地图无闪烁与不越界绘制；未带有效标记做重进一致性验证（首轮重启时 C06-Inside 已过 TTL）。首轮 600s 工具超时后临时 border 被保存、第二轮恢复并退出。C06 当时仍待测（前态；后续见 §48）。

## 31. callboat-18 与 17b/c/d：F04 一次性通知通过（2026-12-15）

> 本节归档 `acceptance-runs/callboat-18/` 并结合 callboat-17b/17c/17d；F04 满足原矩阵全部既有期望（含一次性通知 PNG），记 **通过**；F06 仍待测；callboat-17 首条 `BG` 失败历史保留、不用于通过依据。当时合计 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（B13 前）。

### 31.1 运行与合规

- 17b：`verifyHotDebug 861ms`（无 clean build），首条 `AutoJS.background(true)`，世界 `New World` 单人、等级 3、EULA 未改；`evidence/` 16 JSON、14 脚本文件、`callboat_success_client.png` 65599 B。
- 17c：首条 `AutoJS.background(true)`，同世界等级 3；`evidence/` 18 JSON、14 脚本文件、`callboat_occupied_noBoat_client.png` 32713 B。
- 17d：首条 `AutoJS.background(true)`，同世界等级 3；无 verifyHotDebug/clean build 日志；`evidence/` 42 JSON、31 脚本文件、`callboat_success_client.png` 70071 B；runclient 日志末尾无 `EXIT=0` 行、run-notes 记正常退出保存，已保留；首版静音脚本 `Java.lang.Double` TypeError 失败原文仅在 run-notes（02-mute 成功重跑覆盖）。
- 18：`verifyHotDebug` only（无 clean build），首条 `AutoJS.background(true)`（`01-background`）、二次静音 0.0；`evidence/` 45 JSON + 4 PNG（854×480）：`chat_early.png` 322089 B、`chat_mid.png` 325180 B、`chat_late.png` 326932 B、`callboat_success_chat_client.png` 74521 B；结束 `41-stop` 正常保存退出、28641 关闭；`scripts/` 27 脚本；未改源码/文档/UI。
- 协议历史：17 首条 client eval 为误发 `BG`（ReferenceError），`background(true)` 非首条，保留于 §24-26；17b/17c/17d/18 均合规，不反过来改写 17。

### 31.2 空船成功、移船、冷却与数量

- 17b：空船 boat2 `0021974d-404e-4081-b7e6-9fee6c850444` 在旁 0.57 格、乘客 0；DOM click `Call nearby boat` 后 `result=ok/action=support`，client cooldown 1061（until 193252），server extra `{call_boat:193252L}`（请求推算 192052，1200 tick），船数 2→2、同 UUID 乘客 0、标记 `d1d8126f...` entityUuid=boat2；截图只显示 `Call nearby boat 47 s`。
- 17d：玩家池与第二池各 9/9 真实 water+source+solidBelow+aboveEmpty；同一 boat2 从 pre `(5.47186,106.52071,25.52331)` 实移到 `(-1.5,106.42739,25.5)`：raw 位移 6.9719 格（setup 7.0、run-notes 6.992 差异保留），玩家距离 12.993→7.084、船数 2→2、乘客 0、boat1 未动；server until 206092（请求 204892，1200 tick）、client cooldown 1035、marker `994ffba0...` entityUuid=boat2；PNG 显示 `Call nearby boat 52 s`（run-notes 53 s 以 PNG 为准）；无 12 s 读数，不写 12 s。17d 全部失败/偏差保留：首/二次点击因玩家占池心落到 `(1.713,106,32.882)`、21 返回表达式 bug、24 编码损坏、27 `ReferenceError: "bs"` isError=true 未点击、36 冷却期无按钮 `clicked:null`（未捕获协议拒绝文本）、水流漂移/最终改站干岸等。
- 18：干地 boat2 置于 `(-9.5,106,20.5)`（四格 Air、下方 Grass、无流体；池中心距 7.9），DOM click cmd2 成功：请求 tick 213669、server extra `{call_boat:214869L}`（1200 tick）、boat2 同 UUID 移到 `(-1.5,106.51,25.5)`、船数 2→2（boat1 `75cd3e2c...` 远处 `(-5.5,106,70.5)` 不变）、乘客 0、标记 `a1a2b964-0731-44fa-be4c-ec1c492d52f8` 的 client/server entityUuid=boat2；重复尝试在冷却后再次成功，两次均有完整 server/client 状态。干地放置首次 `(-5.5,106,20.5)` 因水池渗水不是干地被否决并保留，未作干地证据。
- 载客/无目标：17c 载客 boat2（pax=1）DOM click 后 `no_boat`、三项 cooldown 0、marks []、server extra `{}`/until 0、船数 2、boat2 同 UUID pax1、boat1 pax0、无新船/标记，PNG 显示 `No empty boat nearby`；17 干地 `no_safe_water` 不消耗/不冷却；boat-05 载客 2 也 `no_boat` 不消耗。

### 31.3 client 反馈一次（PNG 核验）

- 18 `chat_early.png`（322089 B）在请求后 173 tick（server tick 213842）显示且仅显示 **一条** HUD 聊天行 `Call nearby boat -2, 106, 25`（坐标对应 boat2 移入方块 `(-2,106,25)`，为成功通知文本）；`chat_mid.png`（221 tick）与 `chat_late.png`（290 tick）该行已随 HUD 200 tick 淡出，无重复行。程序化聊天队列不可访问（`getRecentChat` 仅命令历史 size 0、`storeState().messages` 不可读、反射被限制），客户端/服务端日志无该消息行；因此以 PNG 为一次性通知证据并保留限制。首次成功（tick 210372）聊天因 TeamBookScreen 打开被遮挡，`callboat_success_chat_client.png` 仅显示冷却 60 s；第二次成功（tick 213669）用于通知截图。
- 矩阵截图名 `F04_call_empty_boat_client.png` 由 boat-05 真实截图提供（78249 B）；本轮 PNG 按原名引用（`callboat-18/chat_early.png` 等），不改名不伪造。物理鼠标、OS 物理键盘、<1 s 冷却采样不属原矩阵明文，不额外增设条件。

### 31.4 判定

- F04 全部既有期望满足：仅调用附近既有空船、不生成新船（同 UUID 实移、船数不变）、空船生效一次、有乘客不调用、无目标/无安全水不消耗、冷却 1200 tick（60 s）、client 一次反馈（PNG），server 冷却/船 UUID/乘客/船数回读一致；**F04 记通过**。
- F06 仍待测（冷却内重复触发拒绝、跨维度/离线、server 支援 id/状态/消耗检查等未覆盖）；F05 待测；C04/C05 保持通过；B17 失败、B18 待测、A07/C01 阻塞。
- 当前统计（含 roster-15/chunk-16/bounds-19 后）：A01/B03/A08/F04/C04/C05 通过 **6**；A07/C01 阻塞 **2**；B17 失败 **1**；其余 64 项待测；当时合计 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（B13 前）（73 项）。

## 32. signal-20 三点同 tick/重发冷却/过期 HUD 归档（2026-12-15）

> 本节只归档 `acceptance-runs/signal-20/` 的原始 JSON、脚本与 PNG；单客户端 `Dev` + 3 只女仆不当作 2 名真实玩家，D01/D02/D03/D07/D08 仅补子场景、均保持待测；当时计数 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（B13 前）。

### 32.1 运行与证据

- `neoforge-1.21.1`、JDK 21、AutoJS 28641、`New World` 单人（未改其他世界）；`verifyHotDebug clean build exit 0, 17s`（`evidence/build.log`）；`01-background` 首条 client eval `AutoJS.background(true)`、`02-mute` 0.0；EULA 未改、正常保存退出。`evidence/` 56 文件（含 `build.log`、`status-menu.json`）、`scripts/` 54 脚本、`run-notes.json`、`signal20_notes.md`、`signal20_summary.json`、`expiry_result.json` 与 3 张 854×480 PNG：`HUD_pulse.png` 161467 B（sha256 `91cba66a...`）、`HUD_pulse_duplicate.png` 162229 B（`4e9c2e7e...`）、`HUD_expired.png` 115148 B（`3a92b118...`）。
- 队伍准备：T1 `45ebd6b0-b1af-4b32-a208-9b0c7cb89c05` badges=7/level3；before `04b-pre-state`：Yuki entity=true，Sora/Mira entity=false；TeamWire unbind Sora/Mira，server 生成两只真实已驯服 `EntityMaid` TestA `b1945124-ca15-4cde-b6ec-bc300f6a8d63`、TestB `f7e4b330-14ff-41c7-9f8e-cf65ba71e7c0`（owner=Dev, tame=true），TeamWire bind；after `10b-after-rebind`：Yuki/TestA/TestB 三只均 entity=true/alive=true。

### 32.2 三点同 tick 与重发冷却

- 公开 `Markers.add` 创建 Sig-1 `ec554658-7499-43e2-9acf-a67b31b24e5e` `(-7.5,106,24.5)`、Sig-2 `5669439a-fcb6-4c23-be59-e4a0dad920d5` `(-1.5,106,24.5)`、Sig-3 `652ec5f7-d484-4924-a969-d6a70c8d0f07` `(-7.5,106,30.5)`，均 `ok`、until=252139（`22-create-three`）；三次 `TeamWire.send("assign", UUID, "")` 后 server/client signals 各 3 条、member=Yuki/TestA/TestB、status=wait（`24/25`）；`ready` 后三条 status=ready（`27/28`）。
- 单次 pulse（`29`）：client `result=ok/action=pulse`；server `30-pulse-server` 与 client `31-pulse-client` 均 `pulseAt=250962`、`syncUntil=251162`、`lastPulse` 三条 tick 全为 **250962**；client HUD `#notice="Pulse sent · 3 points"`（`32-pulse-hud-png`），PNG `HUD_pulse.png`。
- 立即重发（`33-pulse-dup`）：client `35-dup-client` `result=cooldown`、`action=pulse`、`pulseAt=250962`、`syncUntil=251162`、`lastPulse` 三条仍 250962、signals 三条仍 ready；server `34-dup-server` 与首次完全一致（now 250977）；client HUD `#notice="Support is cooling down"`（`36-dup-hud-png`），PNG `HUD_pulse_duplicate.png`。未发生第二次执行/新增 pulse 记录。

### 32.3 第二组过期 HUD、采样失败与脚本异常

- 首组采样失败：`37-expiry-poll`/`38-expired-client`/`39-expired-server` 在 tick 250971–250984 采集时仍 marks=3、signals ready（早于 until 252139），`40-expired-hud-png` 写出的 `HUD_expired.png` 并非过期帧（后文件被 52 覆盖）；`43-check-expiry` 到 tick 254371 才读到 marks=0、`expiredAt=252139`、`expired=3`、`expiredId=652ec5f7...`，但 **HUD `notice=""`**，首组过期 HUD 通知未被采样到（notes 记录交互延迟导致过期通知错过）。旧标记过期元数据 `expiredAt=248835/expired=1` 亦曾遗留并保留。
- 第二组重测：`46-create-fresh` 用公开 `Markers.add` 新建 3 个同位置标记 `84669347-f4a3-4933-932b-06463e09c6b6`、`0e99e1c0-959f-4951-91bd-eb22bffeb488`、`576db981-c938-4d8f-b117-1863b04a0095`（until=255580），`47/48` assign/ready（未再 pulse）；142 次轮询后在 255580 捕获 `49/50/51`：client/server `marks=0`、`expiredAt=255580`、`expired=3`、`expiredId=576db981...`，三条 signals 均 `lost`，client HUD `#notice="3 waypoints expired"`；PNG `HUD_expired.png`（115148 B）有效。
- 截图后脚本异常：`52-expired-hud-png` 写文件后执行 `f.size()` 报 `TypeError: Cannot find function size in object ...HUD_expired.png`，`isError=true`、`ok=false`、无 `value`；PNG 已由 `img.writeToFile(f)` 成功落盘，保留失败原文不隐去。首组未覆盖“同组三点 pulse 后自然过期”（过期组为第二组），记录为缺项。
- 其他异常：`04-pre-state` 未定义 `Integer` 报错，改 Java `Integer.bitCount` 后成功；`09-bind-test` 参数 side=maids 报错，修正重发 `09b` 绑定成功；手工 Sig-3 距 Sig-1 4 格被判 `duplicate`，移至 `z=30.5` 后成功。

### 32.4 矩阵判定

- 单人不当作多人：本轮仅有 1 名真实玩家 `Dev`，3 个 ready 点由 3 只女仆持有、无 P2 真实确认/同步竞态/取消部分点/乱序/版本号与执行次数/伤害事件数为 0 证据。D01（1 点）、D02（2 点）、D03（3 点）、D07（同 tick）、D08（冷却）只补“三点 server/client 同 tick 250962、重发 cooldown 不变、第二组过期 HUD”子场景，全部保持 **待测**。
- 未新增通过/失败/阻塞；当时统计：**64 待测 / 2 阻塞 / 1 失败 / 6 通过**（B13 前）（通过仍为 A01、B03、A08、F04、C04、C05）。

## 33. sneak-21b/21c B13 潜行严格失败归档（2026-12-15，历史）

> 本节为历史失败记录（21b/21c 原文全部保留、不改写）：本节只归档 `acceptance-runs/sneak-21b/`、`acceptance-runs/sneak-21c/` 的原始 JSON、脚本与 PNG。当时 **B13 记失败**（客户端 `isSilent=false`，速度比 0.303x 按约 0.5x 推导不符），同时记录服务端通过项与恢复/存档通过项；当时合计 **63 待测 / 2 阻塞 / 2 失败 / 6 通过**。B13 后由 `sneak-21e` 修复静音首次客户端不同步后复验通过，见 §34。

### 33.1 运行与证据

- 环境：`neoforge-1.21.1`、JDK 21、AutoJS 28641 回环、隔离档 `acceptance-roster-15`、EULA `eula=false` 未改；`verifyHotDebug clean build` exit 0：21b 15s、21c 17s；`status` 先行、首条 client eval `AutoJS.background(true)`、主音量回读 0.0、`pauseOnLostFocus=false`、`lang=en_us`、`guiScale=0`；无专服、未改源码/文档。使用方法：y=150 单格走廊（floor y=149, fences x=99/101）、石压力板 `(100,150,112)`、耕地 `(100,149,114)`、命令方块计数 `hits/maidOn/maidPow`；真实 `KeyboardHandler.keyPress/keyRelease` 驱动 GLFW LeftShift/W（非输入字段写值/非 `AutoJS.move`），server 验证玩家潜行 CROUCHING/sneak=true、松开恢复；M3/M4 TeamWire hold(one) 场外，M2 编入 follow，M1 未编入对照。
- 证据：21b `evidence/` 588 文件（含 `build.log`）、`scripts/` 587 脚本、根 `B13_sneak.js` 19100 B、`B13_sneak_notes.md`、`B13_sneak_server.json` 295587 B、`B13_sneak_client.png` 109430 B（854×480）；21c `evidence/` 884 文件、`scripts/` 883 脚本、`B13_sneak.js` 25153 B、`B13_sneak_notes.md`、`B13_sneak_server.json` 26161 B、`B13_sneak_client.png` 120477 B、`B13_sneak_relogin_client.png` 126909 B（均 854×480）。路径 `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/sneak-21b/`、`.../sneak-21c/`。

### 33.2 21b 诊断轮（失败与污染）

- 首次诊断启动 labels 01–97 发现闪烁/状态残留后正常退出重载，权威重跑 labels 200+；顺序改为先站立基线 B、再潜行 A、最后对照 C；重跑前发现耕地为探索遗留 dirt，用 `/setblock` 恢复 `farmland[moisture=7]` 后开始。
- B 站立：server/client M2 全程 `sneak=false/silent=false/STANDING/active=false`；过板 `maidOn=3/maidPow=3/hits=38`，耕地 moisture=7，速度 Dev 4.302 b/s、M2 4.447 b/s。
- A 潜行：server M2 `sneak=true` 67/67，但 `active=true`/`isIgnoringBlockTriggers=true` 仅 2/67、`silent=true`/`CROUCHING` 仅 13/67；client `sneak=true` 67/67、`silent=true` 仅 1/67、`CROUCHING` 10/67、`active=true` 3/67（闪烁/不一致）；过板 `maidOn=15/maidPow=15/hits=78`（触板）；耕地保持 farmland（moisture 7→6 自然衰减）；速度 server 1.256/client 1.250 b/s（Dev 潜行 1.301）。退出后 server/client M2 `sneak=true` 卡住未恢复，`active=false/silent=false/STANDING/ignoringTriggers=false`。
- 存档污染：server `M2.saveWithoutId(tag)` 11/67 采样输出 `Silent:1b`（如 `221-A-006` tick 59114，`isSilent=true` 而 active=false），client 1/67（`221-A-035` tick 59209，完整 NBT 已存 evidence）；仅少数 active=true 窗口（如 `221-A-001`）mixin `overrideSavedSilent` 移除 Silent。notes 根因分析：`Entity.equals` 按网络 id 在单人集成服 client/server 相等，`QuietFollow.STATES` 为两侧共享 JVM 静态 WeakHashMap，client `EntityTickEvent.Post` 取到 server 状态后因非 ServerLevel 调用 `restore` 清掉 server 状态，`Movement.setQuiet(true)` 每 Orders tick（5 tick）重激活，造成 active 闪烁、退出不恢复与 Silent 写入 NBT。首轮 client 采样 `getEntity(UUID)` 报错改遍历 `entitiesForRendering`；所有失败样本保留。

### 33.3 21c 修复重测（服务端/恢复/存档通过项）

- 方法：Python 密集轮询 server+client 约 1–2 样本/tick、每次含 `saveWithoutId` 的 Silent 检查；临时设 `randomTickSpeed=0/doMobSpawning=false/commandBlockOutput=false`，测试后恢复 `3/true/true`。
- S0 站立静态追赶基线：M2 全程 `sneak=false/silent=false/STANDING/active=false/ign=false`（23/23）；过板 `powered=true` 8 样本、`hits=9/maidOn=4/maidPow=4`；耕地 moisture=7 未变；稳态速度 5.279 b/s。
- S1 潜行静态追赶（Dev 真实 Shift 站定，M2 从 z=107.5 走至 114.3 穿板/耕地，Dev 不在板上）：密集 63 样本 server `active=true/sneak=true/CROUCHING/isSilent=true/isIgnoringBlockTriggers=true` **63/63**；client `pose=CROUCHING/sneak=true` 63/63，但 `isSilent=false` 63/63、`active=false`；压力板 `powered=true` **0/63**、`hits=0/maidOn=12/maidPow=0`；耕地 moisture=7 63/63 未变；server/client `saveWithoutId` 无 Silent 63/63；稳态速度 1.600 b/s（S0 的 0.303x）。松开 Shift 后 settle：两端均 `sneak=false/silent=false/STANDING/active=false/ign=false`；退出后稳态速度恢复 5.29 b/s；saveWithoutId 无 Silent。
- A2 走廊潜行（Dev 真实 Shift+W 从 z=108.5→121.05，M2 z=106.44→116.01）：密集 144 样本（tick 68524–68719）server 五项 `active/sneak/isSilent/pose=CROUCHING/ign` 全部 **144/144**；client `sneak=true/pose=CROUCHING` 144/144，但 `isSilent=false` 144/144；M2 重叠板 24 样本 `powered=true` 计 0（`maidOn=21/maidPow=0`），共 31 个 powered 样本与 `hits=39` 来自 Dev 本人；耕地始终 `farmland[moisture=5]`（短暂恢复 randomTickSpeed 时 7→5，随后冻结，未变 dirt）；两端 saveWithoutId 无 Silent 144/144；松开 W/Shift 后两端恢复了状态。
- C 未编入 M1 对照（真实 Shift+W）：113 样本 server/client 全程 `sneak=false/silent=false/STANDING/active=false`；过板 `powered=true` 36 样本、`hits=58/maidOn=3/maidPow=3`；耕地 moisture=7 未变，形成有效对照。
- 重新登录核存档：正常 `mc.stop` 退出（28641 关闭）后再启动（`status`→`AutoJS.background(true)`→音量 0.0）打开同档：server/client M2 均 `sneak=false/silent=false/STANDING/active=false/ign=false`、`saveWithoutId` 均无 Silent；压力板 `powered=false`、耕地 `moisture=5` 持久化；gamerules 恢复 `randomTickSpeed=3/doMobSpawning=true/commandBlockOutput=true`；M2 读档位置 `(100.5933,150,117.1387)` 较退出前 `(100.5002,150,117.5067)` 略有跟随位移（读档后继续 follow）；最终再次正常退出，28641 无监听、options/eula 未变。

### 33.4 严格判定与失败项

- **失败项**：① 客户端 `isSilent=false` 在 S1 63/63 与 A2 144/144（server `isSilent=true`）；姿态/sneak 客户端同步但 silent 未同步，21b 亦见闪烁/退出卡住/存档污染，属既有期望“M1 同步潜行姿态、无半潜行或卡动作”不满足。② 实测潜行/站立速度 1.600/5.279 = **0.303x**（代码因子约 0.5*0.55=0.275、约 0.55x；未达约 0.5x），速度不符。③ 客户端 `active()` 恒 false（实现仅 ServerLevel），记录为偏差。
- 其他异常：首次脚本 `setup_world()` 双重 ev 报错中止（仅停车/hold，无测试数据）；首轮 S0/S1 时 Dev 未传送仍在 z=128.6355，S1/S0 仍为有效静态追赶但非计划位置；首轮走廊 A（`223-A-*`）因 Dev 未传送在端墙仅 1 样本无效，已保留并由 A2 取代。
- 判定：**B13 记失败**（功能失败，非环境阻塞）；服务端潜行状态（active/sneak/CROUCHING/isSilent/ign）、压力板未被潜行 M2 触发、耕地不变、速度较站立降低（虽比值不符）、松开恢复、重登无 Silent 与 gamerules 恢复等通过项仅作已覆盖子步骤记录，不抵消失败。B17 仍失败；A07/C01 阻塞；A01/B03/A08/F04/C04/C05 通过；其余 63 项待测，合计 **63 待测 / 2 阻塞 / 2 失败 / 6 通过**。

## 34. sneak-21e B13 修复复验通过归档（2026-12-15）

> 本节只归档 `acceptance-runs/sneak-21e/`。本轮是修复静音首次客户端不同步后的复验：**B13 依原矩阵原文改记通过**；最早 21b/21c 历史失败（§33）原样保留，不改写。A-H 共 73 唯一：**63 待测 / 2 阻塞 / 1 失败 / 7 通过**（通过 A01、B03、A08、B13、C04、C05、F04；阻塞 A07、C01；失败 B17）。

### 34.1 运行与环境

- `neoforge-1.21.1`、JDK 21（`C:\Users\28217\.jdks\temurin-21.0.10`）执行 `clean build verifyHotDebug` exit 0 / BUILD SUCCESSFUL，`verifyHotDebug` 解析 AutoJS 1.0.2 与 Rhino 2101.2.7-build.81（`evidence/build.log`）；AutoJS 回环 28641（非专服）、隔离档 `acceptance-roster-15`；`evidence/` 340 条 eval 全部 `isError=false/ok=true` 且含 diagnostics，汇总 `B13_sneak_summary.json`，PNG `B13_sneak_client.png`（120086 B）、`B13_sneak_relogin_client.png`（111388 B），notes `B13_sneak_notes.md`。
- 启动：`status` 先行（server 尚未注册、client 可用，`evidence/001-status-boot.json`），第一条 client eval 严格为 `AutoJS.background(true)`（`scripts/002-background.js`，ok/无 error，diagnostics 为 background on）；下一条设 MASTER 0.0 并回读 `volume=0.0`（`evidence/003-mute.json`）；`run/options.txt` 为 `soundCategory_master:0.0`、`pauseOnLostFocus:false`、`lang:en_us`、`guiScale:0`；未改源码/UI/文档/EULA（`eula=false` 未变）。打开隔离档后 server/client 均可用（`evidence/005-status-ingame.json`）。
- 场景与输入：Roster 队伍 `5499a27f-7e7f-4b28-baa9-90d90e12ffbc`，M2 `2b08f632-bc51-4969-ad43-30fd00dab406`（EntityMaid，group=dusk，owner=Dev）在队 follow，M1 `c0ed4a9e-6cd6-476b-8d04-96fd2dcd381d` 不在队作对照（noAi 停 `(97.5,150,103.5)`），M3/M4 hold 场外；走廊压力板 `(100,150,112)`、耕地 `(100,149,114)`、命令方块计数 `hits/maidOn/maidPow`；测试期间 gamerules 临时 `randomTickSpeed=0/doMobSpawning=false/commandBlockOutput=false`，结束恢复 `3/true/true`；真实 `KeyboardHandler.keyPress` 按 GLFW LeftShift/W 驱动 Dev，Dev 传送 `(100.5,150,108.5)`。

### 34.2 141 端侧样本与同步

- 141 个 server+client 成对样本（>=64），tick 77077–77277，约 10.02 s；Dev z 108.5294→121.4384，M2 z 106.6876→115.7344。
- **服务端 M2 141/141**：`quietSynced=true`、`silent=true`、`pose=CROUCHING`、`sneak=true`、`active=true`、`isIgnoringBlockTriggers=true`。**注意 `active` 仅服务端字段**（实现仅 ServerLevel），不与客户端字段混同。
- **客户端 M2 141/141**：`quietSynced=true`、`silent=true`、`pose=CROUCHING`、`sneak=true`、`mirrored=true`；此前的客户端 `isSilent=false` 问题已消失（21c 为 63/63、144/144 false）。
- M1 未编入对照：server/client `sneak/silent/active/CROUCHING` 均 0/141。
- 机制观察：TLM `EntityMaid.baseTick()` 每 tick 调 `onMaidSleep()`，`MaidQuietSaveMixin` 在 HEAD 对 `quietSynced && !isSleeping()` 取消（未修前非睡眠会 `setSilent(false)`）；未注入计数探针，结论基于实际每 tick 调用路径下的 141 连续回读。client `restoreSilent` 内部标记恢复后未清零是观察项，其 `silent=false/mirrored=false` 且不写存档。

### 34.3 压力板与耕地

- 压力板：M2 与压力板体积重叠 **21 样本期间 `powered=true` 0/21**，`maidPowMax=0`；全程 `powered=true` 26 样本（`hitsMax=39`、`maidOnMax=15`）来自 Dev 自己经过压力板及其延迟，M2 到达时 Dev 已在 z>=116。
- 耕地：M2 与耕地方块重叠 11 样本，全程 `Block{minecraft:farmland}[moisture=5]`，未变 dirt；退出 final 仍 `farmland[moisture=5]`。

### 34.4 移速与 B13 判定依据

- 实测潜行/站立速度 **1.600/5.279 = 0.303x**（比站立更慢）。
- 原矩阵 B13 期望原文为“移速降低”，**未固定 0.5 或任何具体倍数**。此前测试代理按“约 0.5x”推导 21c 失败，该数值不是矩阵要求；按原文实事求是，0.303x 已满足移速降低。结合 141/141 双端姿态/静音同步、压力板 0/21、耕地保持 farmland、退出恢复、重登无持久污染，B13 全部既有期望满足，**唯一分类：通过**。

### 34.5 恢复、存档与重登

- 松开 W/LeftShift 后 14 轮 settle（间隔 0.12 s），前 2 轮过渡，后 12 轮稳定：server/client M2 `sneak=false/silent=false/pose=STANDING/quietSynced=false`，server `active=false/ign=false`、client `mirrored=false`，`saveWithoutId` 无 `Silent`；prelogout 双端同状态且 `saveHasSilent=false`。
- 存档 Silent：潜行 141 样本 server `saveWithoutId` 无 `Silent` **0/141**；client 141/141 含 `Silent=true` **为客户端内存实体 NBT 镜像，不持久化**（与 21d 观察一致）；settle 稳定 12 样本与 prelogout 双端均无 `Silent`。
- 正常 `mc.stop()` 退出：runClient exit 0、28641 监听关闭（`evidence/runclient.log`）。
- 重登：再次启动（`status`→首条 client eval `AutoJS.background(true)`→音量回读 0.0）打开同档（`evidence/_relogin_summary.json`）：server/client M2 `sneak=false/silent=false/STANDING/quietSynced=false/active=false/ign=false/mirrored=false/saveHasSilent=false`；压力板 `powered=false/maidPow=0`；耕地仍 `farmland[moisture=4]`（重启后 randomTickSpeed=3 自然衰减 1 级）；gamerules 恢复 `3/true/true`，无持久 Silent 污染；client 音量 0.0；再次正常退出 exit 0、28641 关闭；options `soundCategory_master:0.0/pauseOnLostFocus:false/eula=false` 未变。
- 脚本异常保留：首次重登脚本 `run_relogin.py` 在 `r103-003-openworld` eval 已成功（`isError=false/ok=true`）后因 Python 把纯字符串 value 当 JSON 解析抛异常，改用 `run_relogin_continue.py` 完成，原脚本与 r103 结果保留（见 `evidence/_relogin_continue_console.log`）；其余无失败 eval。

### 34.6 计数

- B13 由失败改 **通过**；B17 仍失败；A07/C01 阻塞；其余 63 项待测；A-H 全 73 唯一：**63 待测 / 2 阻塞 / 1 失败 / 7 通过**。

## 35. obstacle-22 B14 障碍恢复通过归档（2026-12-15）

> 本节只归档 `acceptance-runs/obstacle-22/`。**B14 依原矩阵原文改记通过**：15 秒（300 tick）无进展判失败、墙完好不穿墙/瞬移、无无限抖动且无自动重试循环、拆墙重发到达均实测满足；不额外要求 `nav.isStuck=true`。A-H 全 73 唯一：**62 待测 / 2 阻塞 / 1 失败 / 8 通过**（通过 A01、B03、A08、B13、B14、C04、C05、F04；阻塞 A07、C01；失败 B17）。

### 35.1 运行、协议与证据

- `neoforge-1.21.1`、JDK 21（`C:/Users/28217/.jdks/temurin-21.0.10`）执行 `clean build verifyHotDebug --console=plain`，exit 0 / `BUILD SUCCESSFUL in 3s`，`verifyHotDebug` 解析 AutoJS 1.0.2 与 Rhino 2101.2.7-build.81（`evidence/build.log`）；AutoJS 28641 回环（非专服），`eula=false` 未改，未开专服；单人 `New World`（既有队伍 `45ebd6b0-b1af-4b32-a208-9b0c7cb89c05`、badges=7、Yuki `a27f2abf-8aec-4ed1-a3a0-50229082c46c`，只正常保存关闭）。
- 协议：启动前 `options.txt` 已为 `soundCategory_master:0.0`、`pauseOnLostFocus:false`；`status` 先行保存（`evidence/000-status-boot.json`），第一条 client eval 严格为 `AutoJS.background(true)`（`evidence/001-background.json`，`isError=false/ok=true`，diagnostics 为 background 开启），第二条设主音量并回读 `master=0.0`（`evidence/002-mute.json`）；进世界后双端可用（`evidence/004-status-ingame.json`）。
- 产物：`B14_obstacle_recovery.js`、`B14_obstacle_recovery_server.json`、`B14_obstacle_recovery_notes.md`、`B14_obstacle_recovery_client.png`（283587 B，854×480，故障期走廊/2 格高墙/Yuki 与 HUD `Yuki Failed`/`Unable to complete`）、`B14_obstacle_recovery_arrived_client.png`（389111 B，854×480，到达俯视与 HUD `Yuki Arrived`）；`evidence/` 含 `build.log`、`runclient.log`、`_run_summary.json`、252 个 `e*.json`（全部 `isError=false/ok=true`，每条含 `diagnostics` 字段——null 或数组——及未修改 `raw`）；`scripts/` 含逐 eval 源码与 `run_main.py`、`mcp_call.py`。

### 35.2 测试场、正常可达与障碍失败

- 测试场：游戏内命令铺设 1 宽 `stone_bricks` 走道 `(-6,105,3..19)`、两侧 2 格高墙与北端封口，南口在建墙时封住（`evidence/e006-015-original-blocks.json` 留有原方块快照）；障碍为 `(-6,106/107,9)` 两格高 `stone_bricks`，上方空气。目标 B 由 `(-5.5,106,6.5,yaw 180,pitch 39)` 命中 `(-6,105,4) UP`（goal `(-5.5,106,4.5)`），建墙后同一命中仍成立（目标未被墙遮挡）。
- 正常可达：先下 `go` 到达 B（`(-5.5006,106,6.1125)`、`hold/arrived`、距 goal 1.61≤2，client 同步 arrived/confirm），再下 `go` 回 A（`(-5.5068,106,10.664)`、`hold/arrived`、距 goal 1.84）。
- 障碍失败：封墙后下 `go`（`TeamWire.send("go", Yuki, "one")`），受理 tick 271283（`e050-045` 回读 `order=go/status=moving`），server 逐 tick 采样 **132 条**（tick 271284–271580，跨 296 tick；client 44 条配对）。状态 `moving→go→failed`，**failed 于 tick 271580（300 tick 连续无进展到期判定失败）**，随后 `order=hold/status=failed`；client 期间 `result=ok/action=go`，failed 后读到 comm `failed(priority=3,seq=15,text=tt.comm.failed)` 与 maid `hold/failed`。
- 不穿墙/瞬移、无抖动与重试上限：Yuki 从 `z=10.8917` 仅移动到墙前 `z=10.462`（`minZ=10.462`、`maxZ=11.1`，墙占 z=9 方块 `[9,10]`），从未进入墙格或另一侧；`wallCells` 132/132 保持 `stone_bricks`；最大位移 `0.1542` 格/tick，无瞬移、无往返抖动；failed 后单次尝试终止、无自动重试循环，重试次数受上限约束。观测 `nav.isStuck=false`、`nav.isDone=true`（原版对不可达目标返回最近可达部分路径，走完即 done，订单仍按 300 tick 无进展判 failed），**原矩阵未要求 `nav.isStuck=true`，不额外增设前提**。

### 35.3 拆墙恢复、失败探针区分与退出

- 拆墙 `setblock -6 106/107 9 air`（`evidence/e230/e231` 核验两格 air）后以同一命中重新下 `go`：Yuki 从 `(-5.4398,106,10.462)` 到 `(-5.5024,106,5.9357)`（z 变化 -4.5263），`order=hold/status=arrived`，距 goal 1.4357≤2；badges 前后均 7（该队已达上限）；client 新增 `arrived` comm `seq=17,priority=2,text=tt.comm.arrived`（恢复前无此新消息）。
- **初次失败探针与正式复测区分**：首轮脚本在 pick 前因 Rhino 下 `teleportTo` 5 参重载不存在而中止，改用游戏 `tp` 命令并还原地块后重跑完整流程。该中止记录仅作为失败探针保留，**不参与 B14 行为判定**；正式验收结果为第二轮完整流程及上述全部 eval JSON。
- 恢复与退出：清路并按快照恢复原方块（`evidence/e250-092-restore-verify.json` 逐格一致），Dev 复位 `(-9.5,106,22.5)`；`mc.stop()` 正常保存，runClient `EXIT=0`、`BUILD SUCCESSFUL`、28641 关闭（`evidence/runclient.log`），EULA 仍 `eula=false`、音量 0.0。

### 35.4 判定与计数

- 按 B14 原矩阵“不卡死、不无限抖动；15 秒无进展则判定失败；拆墙后重新下‘前往’恢复并到达；无穿墙/瞬移；重试次数有上限”逐项满足，且 server 状态、连续位置采样、最终距离、墙格完好、失败/到达 comm 与截图一致，`isError=false` 无刷屏异常；`nav.isStuck=false` 不作为额外失败条件，**B14 记通过**。
- B14 由待测改 **通过**；B17 仍失败；当时 A07/C01 阻塞；其余62项待测；A-H全73唯一：**62待测/2阻塞/1失败/8通过**（该计数为A02升级阻塞前历史值，后续见§37、§38）。

## 附录 A：关键脚本原文

以下为实际执行的脚本原文（未改写）。完整 39 条按 §4 的时间段口径（主运行 20:24–20:33、第一次退出探针 20:34、20:35 复探针 20:35–20:36）在 `run/logs/` 归档中核对，不依赖 `latest.log` 或归档序号。

### A.1 后台、静音、界面探测

```js
AutoJS.background(true)
```

```js
var mc = Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var SS = Java.loadClass("net.minecraft.sounds.SoundSource"); var D = Java.loadClass("java.lang.Double"); var opt = mc.options.getSoundSourceOptionInstance(SS.MASTER); opt.set(new D(0.0)); mc.options.save(); JSON.stringify({volume: String(opt.get()), pauseOnLostFocus: mc.options.pauseOnLostFocus})
```

```js
var mc = Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var s = mc.screen; var out=[]; for (var i=0;i<s.children().size();i++){ var c=s.children().get(i); out.push(String(c.getMessage ? c.getMessage().getString() : String(c))); } JSON.stringify({typeofClient: typeof Client, screen: String(s), children: out})
```

```js
var mc = Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var CH = Java.loadClass("net.neoforged.neoforge.client.ClientHooks"); var s = mc.screen; var b=null; for (var i=0;i<s.children().size();i++){ var c=s.children().get(i); if (c.getMessage && String(c.getMessage().getString()).indexOf("Singleplayer")>=0) b=c; } if(!b) throw "no button"; var x=b.getX()+b.getWidth()/2.0, y=b.getY()+b.getHeight()/2.0; var pre=CH.onScreenMouseClickedPre(s,x,y,0); var h=s.mouseClicked(x,y,0); CH.onScreenMouseClickedPost(s,x,y,0,h); JSON.stringify({pre:pre, handled:h, now:String(mc.screen), children:(function(){var o=[];for(var j=0;j<mc.screen.children().size();j++){var d=mc.screen.children().get(j);o.push(d.getMessage?d.getMessage().getString():String(d));}return o;})()})
```

### A.2 建队、刷新、非法动作

```js
var TW = Java.loadClass("com.merrysnow.tacticalteam.net.TeamWire"); TW.send("create", null, ""); "sent create"
```

```js
var Snap = Java.loadClass("com.merrysnow.tacticalteam.server.Snapshot"); var p = AutoJS.player(); var t = Snap.build(p); JSON.stringify({snbt: t.toString(), team: t.getString("team"), players: t.getList("players", 10).size(), maids: t.getList("maids", 10).size()})
```

```js
var TW=Java.loadClass("com.merrysnow.tacticalteam.net.TeamWire"); TW.send("refresh",null,""); "sent refresh"
```

```js
var CS=Java.loadClass("com.merrysnow.tacticalteam.client.ClientState"); var t=CS.state(); JSON.stringify({result:t.getString("result"), action:t.getString("action"), seq:t.getLong("seq"), team:t.getString("team"), players:t.getList("players",10).size(), maids:t.getList("maids",10).size()})
```

```js
var TW=Java.loadClass("com.merrysnow.tacticalteam.net.TeamWire"); TW.send("bogus_action",null,""); "sent bogus_action"
```

```js
var CS=Java.loadClass("com.merrysnow.tacticalteam.client.ClientState"); var t=CS.state(); JSON.stringify({result:t.getString("result"), action:t.getString("action"), seq:t.getLong("seq")})
```

### A.3 标记与支援

```js
var TW=Java.loadClass("com.merrysnow.tacticalteam.net.TeamWire"); TW.send("mark",null,""); JSON.stringify({look: JSON.parse(AutoJS.look(48))})
```

```js
var CS=Java.loadClass("com.merrysnow.tacticalteam.client.ClientState"); var t=CS.state(); var m=t.getList("marks",10); JSON.stringify({result:t.getString("result"), action:t.getString("action"), marks:m.size(), mark:m.size()>0?m.getCompound(0).toString():""})
```

```js
var TW=Java.loadClass("com.merrysnow.tacticalteam.net.TeamWire"); TW.send("support",null,"discover"); "sent support discover"
```

```js
var CS=Java.loadClass("com.merrysnow.tacticalteam.client.ClientState"); var t=CS.state(); JSON.stringify({result:t.getString("result"), action:t.getString("action"), support:t.getList("support",10).toString()})
```

### A.4 解散

```js
var TW=Java.loadClass("com.merrysnow.tacticalteam.net.TeamWire"); TW.send("disband",null,""); "sent disband"
```

```js
var Snap=Java.loadClass("com.merrysnow.tacticalteam.server.Snapshot"); var p=AutoJS.player(); var t=Snap.build(p); var team=t.getString("team"); JSON.stringify({result_team:team, team_empty: team.length===0, players:t.getList("players",10).size(), maids:t.getList("maids",10).size(), snbt:t.toString()})
```

```js
var CS=Java.loadClass("com.merrysnow.tacticalteam.client.ClientState"); var t=CS.state(); JSON.stringify({result:t.getString("result"), action:t.getString("action"), team:t.getString("team"), marks:t.getList("marks",10).size()})
```

### A.5 H 队册与 G 轮盘

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var G=Java.loadClass("org.lwjgl.glfw.GLFW"); mc.keyboardHandler.keyPress(mc.getWindow().getWindow(), G.GLFW_KEY_H, 0, G.GLFW_PRESS, 0); "H pressed"
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var G=Java.loadClass("org.lwjgl.glfw.GLFW"); mc.keyboardHandler.keyPress(mc.getWindow().getWindow(), G.GLFW_KEY_H, 0, G.GLFW_RELEASE, 0); JSON.stringify({screen:String(mc.screen), where:AutoJS.where()})
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var s=mc.screen; var d=s.getLinkedDocument(); JSON.stringify({screen:String(s), documentPresent: d!=null, disposed: d!=null?d.isDisposed():null, players: d!=null?d.getElementById("players").getTextContent():"", maids: d!=null?d.getElementById("maids").getTextContent():"", badges: d!=null?d.getElementById("badges").getTextContent():"", formation: d!=null?d.getElementById("formation").getTextContent():"", listHtml: d!=null?d.getElementById("list").getInnerHTML():""})
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var G=Java.loadClass("org.lwjgl.glfw.GLFW"); mc.keyboardHandler.keyPress(mc.getWindow().getWindow(),G.GLFW_KEY_G,0,G.GLFW_PRESS,0); "G pressed"
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); JSON.stringify({screen:String(mc.screen), where:AutoJS.where()})
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var G=Java.loadClass("org.lwjgl.glfw.GLFW"); mc.keyboardHandler.keyPress(mc.getWindow().getWindow(),G.GLFW_KEY_G,0,G.GLFW_RELEASE,0); JSON.stringify({screen: mc.screen==null?"none":String(mc.screen), where:AutoJS.where()})
```

### A.6 截图与退出

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var S=Java.loadClass("net.minecraft.client.Screenshot"); var F=Java.loadClass("java.io.File"); var img=S.takeScreenshot(mc.getMainRenderTarget()); var f=new F("D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/screenshots/before.png"); img.writeToFile(f); var r={exists:f.exists(), size:f.length(), where:AutoJS.where()}; img.close(); JSON.stringify(r)
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var S=Java.loadClass("net.minecraft.client.Screenshot"); var F=Java.loadClass("java.io.File"); var img=S.takeScreenshot(mc.getMainRenderTarget()); var f=new F("D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/screenshots/roster.png"); img.writeToFile(f); var r={exists:f.exists(), size:f.length(), screen:String(mc.screen)}; img.close(); JSON.stringify(r)
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var S=Java.loadClass("net.minecraft.client.Screenshot"); var F=Java.loadClass("java.io.File"); var img=S.takeScreenshot(mc.getMainRenderTarget()); var f=new F("D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/screenshots/wheel.png"); img.writeToFile(f); var r={exists:f.exists(), size:f.length(), screen:String(mc.screen)}; img.close(); JSON.stringify(r)
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); mc.stop(); "stopping"
```

### A.7 复跑探针

```js
AutoJS.background(true)
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); var CH=Java.loadClass("net.neoforged.neoforge.client.ClientHooks"); var s=mc.screen; var b=null; for(var i=0;i<s.children().size();i++){var c=s.children().get(i); if(c.getMessage&&String(c.getMessage().getString()).indexOf("Singleplayer")>=0) b=c;} var x=b.getX()+b.getWidth()/2.0,y=b.getY()+b.getHeight()/2.0; CH.onScreenMouseClickedPre(s,x,y,0); var h=s.mouseClicked(x,y,0); CH.onScreenMouseClickedPost(s,x,y,0,h); JSON.stringify({now:String(mc.screen), children:(function(){var o=[];for(var j=0;j<mc.screen.children().size();j++){var d=mc.screen.children().get(j);o.push(d.getMessage?d.getMessage().getString():String(d));}return o;})()})
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); mc.createWorldOpenFlows().openWorld("New World", null); "opening New World"
```

```js
var Snap=Java.loadClass("com.merrysnow.tacticalteam.server.Snapshot"); var t=Snap.build(AutoJS.player()); JSON.stringify({team:t.getString("team"), players:t.getList("players",10).size(), maids:t.getList("maids",10).size(), now:t.getLong("now")})
```

```js
var mc=Java.loadClass("net.minecraft.client.Minecraft").getInstance(); mc.stop(); "stopping final"
```

## 36. 同步自愿参与逻辑修正（2026-12-16）

- 按产品设计 §10 “真人自愿确认，不强制任何人参与”，`Signals.pulse` 不再因任何一个未确认但有效的 slot 阻塞所有已确认点；本次触发集合仅包含刷新后仍有效、已确认、同维且已加载的点。未确认/丢失/无效点不会发粒子或写入 `lastPulse`；没有任何就绪点仍返回 `not_ready`。冷却、队长权限及成功后徽记保留。
- 当时仅执行 JDK 21 `clean build verifyHotDebug`，`BUILD SUCCESSFUL`，39 项单元测试通过，AutoJS 依赖解析成功。**运行时未测试**：同步验收子代理启动时遇 provider connection error，未连接游戏/28641，也未写测试证据。不能据此声称部分确认点实机可触发。本节统计为当时历史值，最终验证与统计以 §37、§38 为准。
- 待执行 AutoJS：创建至少两个已分配点，一个确认、一个未确认；队长 pulse 应只触发已确认点，同 tick 写入；重复 pulse 冷却拒绝且数据不变；零确认点 not_ready 且不耗冷却；记录 `isError/ok/diagnostics`、server/client lastPulse 与截图。单客户端女仆场景不能替代真实第二玩家项目。
- 当前 73 项验收矩阵在本节当时为 **62 待测 / 2 阻塞 / 1 失败 / 8 通过**；D01–D08 仍待实机验收。该章节只记录实现与构建，不改变矩阵通过数；当前统计见 §38。

## 37. 邀请拒绝入口与当前状态（2026-12-16）

- 新增 `Roster.decline(actor, now)`：有效邀请被拒绝后仅消费该玩家邀请，玩家保持无队，不改女仆所有权或编成；无邀请返回 `no_invite`，到期返回 `invite_expired`。`RosterActions` 增加 `decline` 路由；无队邀请页显示“接受邀请”“拒绝邀请”两个入口。策划案 §4.2/§15.1、验收矩阵 A02 和 README 已同步。
- 拒绝邀请的两项 JUnit 用例（正常拒绝后仍无队/不能再接受；到期拒绝并清理）已随本轮构建执行；JDK 21 `clean build verifyHotDebug` 成功，41 tests、0 failures、0 errors、0 skipped。最终主 jar 211316 bytes、SHA256 `5abbd9875f397db3d80b6c8f93eb0594e91e2df593df8d78460bbfefd92a557f`；jar 内无 AutoJS/Rhino/KubeJS 文件。该证据来自 `targets/neoforge-1.21.1/build/test-results/test/` 与 `build/libs/`，本轮完整控制台日志未归档。
- **邀请接受/拒绝 UI 尚未实机测试**：测试子代理多次在启动前 provider connection error，且当前仅单客户端集成服务器、无真实第二玩家；不使用假玩家代替。因此 A02 记外部阻塞，README 亦注明。拒绝实现通过编译/单测不等于多人网络验收通过。
- 本节当时矩阵 73 项：8 通过、61 待测、3 阻塞（A02/A07/C01）、1 失败（B17）。同日 B07 由 `regroup-38b` 复验通过，当前统计见 §38；其他多人、专服及未执行验收仍不得宣称完成。


## 38. regroup-38b B07 集合通过归档（2026-12-16）

> 本节归档 `acceptance-runs/regroup-38b/`。**B07 依原矩阵（前置“地形可达”）改记通过**：新独立世界、3 只真实 `NoAI=false` 女仆、真实 W 远离 35.16 格、真实 G 轮盘 regroup、353 样本/137 tick 无缺口、AABB 0 重叠、到达槽位距离 ≤2 并顺序转 follow、继续行走 10.789 格仍 follow。旧 `regroup-24`（NoAI、修复前）、`regroup-38`（旧存档、过渡期 AABB 重叠）与旧失败记录原样保留为历史，不用于本次通过。A-H 全 73 唯一：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**（通过 A01、B03、A08、B07、B13、B14、C04、C05、F04；阻塞 A02、A07、C01；失败 B17）。

### 38.1 运行、构建与协议

- `neoforge-1.21.1`、JDK 21（`C:/Users/28217/.jdks/temurin-21.0.10`）执行 `./gradlew clean build verifyHotDebug --console=plain`：exit 0、`BUILD SUCCESSFUL in 4s`、10 tasks；`test` 41 tests / 0 failures / 0 errors / 0 skipped（`targets/neoforge-1.21.1/build/test-results/test`），`verifyHotDebug` 解析 AutoJS 1.0.2 与 Rhino 2101.2.7-build.81（`evidence/build.log`）。主 jar 211448 B、sha256 `7c04cbc6...`，sources jar 86463 B。
- AutoJS 28641 回环（非专服）；`status` 先行（`evidence/001-status-boot.json`），首条 client eval 严格为 `AutoJS.background(true)`（`002-background`，isError=false/ok=true、diagnostics 为 background on），第二条静音回读 `before=0.0/master=0.0/pauseOnLostFocus=false`（`003-mute`）；`eula=false` 未改，退出前未调用 `background(false)`。
- 单人客户端 `Dev` 为唯一真人玩家（`players=1`），无第二玩家、无脚本/NPC 假玩家。

### 38.2 新独立世界、三只真实女仆与场地

- 新建独立世界 `acceptance-regroup-38b`（seed 20261215、Survival/NORMAL、allowCommands=true、en_us、854×480、GUI scale 0，`004`）；未打开/修改 `New World`、`acceptance-roster-15`、`acceptance-regroup-24`。
- 初始 server 回读 `teams=[]`、`teamCount=0`、`maidsInSnapshot=0`（`010`），无队伍/女仆污染；3 只真实 `EntityMaid`：Yuki `c5ee0495-75eb-4976-a202-c82bd10ab8f1`、Mira `9f6cd70f-e85e-4e55-8170-3404bed9127f`、Sora `487bcb87-d7f3-449b-a315-6c927c90aee9`，均 `NoAI=false`、`tame=true`、`owner=Dev`、`alive=true`（`009`；最终 `035` 世界内恰好 3 只且仍 NoAI=false）。
- 经正常 `TeamWire.send("create")` 建队 `acc05a6a-2ea1-4737-8177-56e26d0a7a52`（leader=Dev、formation 默认 fan），`bind` 依次编入三只；server 回读 3 只、group=dawn、formation=fan（`012`/`014`），无 `maid_limit`/`not_bound`。
- **场地说明**：自然出生点附近有水面与台阶，无连续 30+ 格天然直线通道。为使“Dev 真实 W 步行”与女仆寻路可重复，在本次独立新世界内用游戏命令 `fill -142 68 78 -74 68 88 minecraft:stone`、`fill -142 69 78 -74 75 88 minecraft:air` 铺设测试通道，并把 Dev 置于 `(-130.5,69,83.5)`、yaw -90。这是**游戏内安全地面布置（世界内容）**，不是源码、文档、UI 或内部状态的伪造，也不触碰其他存档。
- 为使三只保持各自槽位侧向不交叉，hold 后在 server 侧将其分别传送到 `Yuki(-137.5,69,83.5)`、`Mira(-139.5,69,80.5)`、`Sora(-139.5,69,86.5)` 并再次 `hold all`（`019` 回读 hold/hold）；属安置调整，如实记录。

### 38.3 真实行走与 G 轮盘 regroup

- 真实输入：client 以 `mc.keyboardHandler.keyPress(window, GLFW_KEY_W, 0, GLFW_PRESS/RELEASE, 0)` 实际按下/松开 W（`020`、`021-walk-*`、`022`）；Dev 从 `x=-129.794` 走到 `-94.632`，水平位移 **35.16 格**，y 恒 69、onGround=true。
- 集合前 server 回读（`023`，tick 5227）：三只仍 hold/hold，距 Dev **43.701/45.743/45.416 格**（>30），AABB 互不重叠。
- 轮盘：真实 G 键 `keyboardHandler.keyPress` 打开 `com.merrysnow.tacticalteam.client.CommandWheel`（427×240、wheelScale=1，`024`/`025b`）；随后用**合成 `screen.mouseMoved` 回调（明确非 OS 物理光标）**指向下方扇区 `x=213.5, y=170.0`（sector=2=regroup，`026` 原样记录 `method: synthetic screen.mouseMoved callback (NOT OS physical cursor)`），截图 `B07_assemble_wheel.png`（143923 B，854×480，Regroup 高亮、`Team / 3`、`Release to confirm`）；G release 触发（`028`），client 回读 `result=ok/action=regroup/seq=7`（`031`）。
- 槽位：leader 静止于 `(-94.16,69,83.424)`、yaw=-90；按公开 `Formation.offset("fan", index, 3, yaw)` 计算 Yuki `(-97.16,83.424)`、Mira `(-99.16,81.424)`、Sora `(-99.16,85.424)`，`distinctGoals=3`。Snapshot 不暴露内部 `goal`，槽位是公开算法目标并随 tick 复核，未反射读取私有字段。

### 38.4 353 采样收拢、AABB 与 arrived 去重

- 353 次 server eval 连续覆盖 **tick 6509–6645 全部 137 个 tick**（相邻差仅 0/1，最大 1），无 tick 缺口（`evidence/_gather_samples.json`、`030-sample-*`）；首帧即 `regroup/moving`。
- 到达：Yuki 于 tick 6615 转 follow（距其槽位 1.70、距 leader 4.699）；Mira/Sora 于 tick 6620 转 follow（距槽位 1.159/1.148、距 leader 6.425/6.464），三只首个 follow 帧槽位距离均 ≤2（`ARRIVE_SQR=4`）；此后 order 只出现 `follow`，无残留 `regroup`。
- AABB：353 采样中任意两女仆 3D AABB 重叠 **0 次**（`overlaps=[]`），最小两两中心距 **2.040 格**（宽 0.6，约 1.44 格间隙）；未观察到推挤异常（三只保持各自槽位并顺序转 follow），y 恒 69 无掉落。
- 通讯：server `Comms.describe` 在 89 个采样可见 arrived 行，始终只有 **1 条**（`seq=6`、`until=6715`、priority=2、`tt.comm.arrived`），每样本最多 1 行，5 秒去重合并成立；client 在 100 tick 生命周期之后（now=6890）读取 `comm=[]`，**到达瞬间的 client 原始消息未获得**，按缺口保留，不伪称。B07 不要求 comm 去重，此缺口不影响本项判定。

### 38.5 继续跟随 10.789 格

- 再次真实 W：`x=-94.63 → -83.37`，**10.789 格**；267 次 server eval 覆盖 **tick 7338–7412 全部 75 个 tick**（差仅 0/1），无缺口（`_follow_samples.json`、`033-follow-*`）。
- 全部采样三只 `order=follow/status=follow`；3D AABB 重叠 **0 次**，最小中心距 2.668 格；最终相对 leader：Yuki `(-4.225,+0.076)`、Mira `(-6.145,-1.924)`、Sora `(-6.243,+2.076)`，对应 fan 槽位 `(-3,0)`/`(-5,-2)`/`(-5,+2)`，各落后约 1.1–1.2 格且左右分开，未堆叠；y 恒 69。

### 38.6 退出、探针失败与截图/索引

- 退出：`mc.stop()` 正常，日志 `All chunks are saved`、runClient `BUILD SUCCESSFUL in 7m 30s`、`EXIT=0`（`evidence/runclient.log`），28641 无 LISTEN；`run/options.txt` 仍 `soundCategory_master:0.0`、`pauseOnLostFocus:false`，`eula.txt` 仍 false；其他存档目录 mtime 未变；新世界正常存盘保留。
- 探针失败原样保留：`006-terrain-scan`（Rhino 不能直接访问 `Heightmap.MOTION_BLOCKING_NO_LEAVES`，`007` 改方块状态扫描成功）、`025-wheel-screen`（Rhino 不支持 `getClass()`，`025b` 改 `String(screen)` 成功）；`evidence/` 732 条 eval raw 均含 `isError`、`ok`、`diagnostics`（可为 null）。
- 文件：`B07_assemble.js`（732 eval 合并，1231777 B）、`B07_assemble_server.json`（6282 B，汇总）、`B07_assemble_notes.md`、`B07_assemble_wheel.png`（143923 B）、`B07_assemble_client.png`（176203 B，854×480，HUD 三只 `Follow`）；`evidence/` 736 个 JSON、`scripts/` 734 个文件。
- 截图命名：矩阵名称为 `B07_command_assemble_client.png`，本轮实际文件 `B07_assemble_client.png`，按原名索引、不改名；轮盘图同按原名。

### 38.7 判定与限制

- 按 B07 原矩阵（前置“地形可达”）逐项：3 只从 30 格以上收拢、到达围绕队长、槽位互异、AABB 零重叠、无堆叠/掉落、到达后恢复跟随且继续跟随，均满足；`isError/ok/diagnostics`、server 回读与截图一致，**B07 改记通过**。
- 限制：单人、单客户端、集成服务器（非专服）；平坦可达通道，不可达者分支未构造；测试通道为世界布置；client 到达瞬间 comm 未采样。旧 `regroup-24`（NoAI/修复前）、`regroup-38`（旧存档、tick 280223 过渡期一次 AABB 重叠、采样中段缺口）与旧失败记录保留为历史，不参与本次通过。`B07_assemble_notes.md` 原文保守写明“不宣称整项 B07 通过”（不可达分支、推挤/伤害未单独测量）；本归档按前置“地形可达”与维护者判定记通过，限制如实保留。
- 计数：B07 改记 **通过**，此前 `regroup-24b`/`regroup-38` 的失败/缺口记录转入历史；B17 仍失败；A02/A07/C01 阻塞；其余 60 项待测；A-H 全 73 唯一：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**。

## 39. regroup-40 B07 不可达超时恢复归档（2026-12-16）

> 本节归档 `acceptance-runs/regroup-40/`，补齐 §38 未构造的 B07 分支：**不可达者失败并保留原状态**、**无穿墙/传送/掉落**、到达后恢复跟随。单只真实 `NoAI=false` 女仆先 `hold` 于封闭 3x3、2 格高墙内，leader 墙外下 `regroup`；约 309 tick 超时后恢复 hold 原状态，墙 127/127 采样完好，失败通知仅一条，拆墙重发正常到达 fan 槽位并转 follow。**B07 保持通过（证据由 §38 与本节共同构成）**，均基于修复后代码。A-H 全 73 唯一：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**（通过 A01、B03、A08、B07、B13、B14、C04、C05、F04；阻塞 A02、A07、C01；失败 B17）。

### 39.1 运行与协议

- `neoforge-1.21.1`、JDK 21（`C:/Users/28217/.jdks/temurin-21.0.10`）、Gradle 8.14.4；本轮**未重新构建**：启动前 `build/classes/.../Orders.class`（16:01）新于 `Orders.java`（15:57），即最新 Orders 快照修复的 clean build 产物；未改源码。
- 单人 `runClient` + 集成服务器（**非专用服务器**）；AutoJS 1.0.2 绑定 `127.0.0.1:28641` 回环，`/health` 返回 `ok`；`status` 先行（`evidence/001-status-boot.json`），首条 client eval 严格为 `AutoJS.background(true)`（`002-background`）。
- 静音与焦点：读回 `before=0.0`、`after=0.0`、`pauseOnLostFocus=false`；首次写入 `003-mute` 因 Rhino `OptionInstance.set(number)` 无匹配重载报 `EvaluatorException`（探针失败保留），改 `Double.valueOf(0.0)` 的 `003b-mute` 成功。`eula.txt` 为 `false` 未改；退出前未调用 `background(false)`。

### 39.2 隔离世界、单只真实女仆与封闭墙

- 新建世界 `acceptance-regroup-40`（seed 20261215、Survival/NORMAL、allowCommands、en_us），初始 server 回读 `teams=[]`/`maids=0`；一只真实 `EntityMaid` Yuki `6a5fe9f2-e3a4-4989-a90b-527be6d68778`，`NoAI=false`、`tame=true`（`EntityMaid.tame(Player)`）、`owner=Dev`、`alive=true`；经正常 `TeamWire.send("create")` 建队 `72ec0aa6-bd24-45fc-b0da-5f949960ca05`（fan）并 `bind`，server 回读 1 只、group=dawn，无 `maid_limit`/`not_bound`。
- 场地：在该新世界内 `fill -140 67 76 -120 67 90 stone` + `fill ... air` 铺平清空，`tp` Dev 就位。属世界内容布置，不使用 `Entity` 直接改位置/路径/Roster/NBT 伪造状态；女仆位置全部来自正常 AI 寻路。
- `hold all` 后锚点回读 `(-125.396,68,83.514)`、`order=hold/status=arrived/guard=false/badges=0/NoAI=false`。以锚点脚下方块中心 `(-126,83)` 建封闭 **3x3 内部、2 格高** `stone_bricks` 墙（16 根立柱 × y=68/69，共 32 格，`052-build-wall`），建墙后 16 格全部 `stone_bricks|stone_bricks`（`054` `allBricks=true`；建墙前同区域为 air）。
- Dev 位于墙外 `(-121.5,68,83.5)`、yaw 90（面向 -X），距墙 2 格、距 Yuki 3.896 格；墙外下 `regroup`（`scope=all`，client `TeamWire.send("regroup")`，tick≈3927）。

### 39.3 失败阶段：寻路受阻、约 309 tick 超时、恢复 hold

- 采样：127 次 server eval，覆盖 tick **3928–4267** 共 127 个不同 tick，全部 10-tick 边界齐全（`missing_10_tick_buckets=[]`），相邻采样最大间隔 3 tick；每次记录坐标/order/status/guard/AABB/nav 路径节点/墙格状态。
- 女仆真实寻路：由锚点走向墙内侧，最远到 `x=-124.3`（墙格 x=-124 内面），`last_regroup_pos=(-124.35,68,83.87)`，相对锚点位移 1.105；全阶段 `y=68.0` 恒定、`inWallCell=false`、墙格采样 127/127 保持 `stone_bricks` → **未穿墙、未传送、未跌落**；nav 出现 1–3 节点路径，`nav.stuck` 全程 false（300 tick 无进展由服务端 `stalledTicks` 判定，不依赖 `nav.isStuck`）。
- 超时：首个 `regroup` 帧 tick 3928、最后一个 `regroup` 帧 tick 4234，**tick 4237 首次出现 `order=hold`**（约 **309 tick**，≈300 tick 停滞判定）。恢复的是此前 hold 快照：`order=hold`、`status=arrived`（`failRegroup` 直接 restorePrevious，不产生瞬态 `failed` order）、`guard=false`；位置 `(-124.596,68,83.798)`，**距原 hold 锚点 0.849 格**（在 ≤2 停止容差内）。
- 不 award：失败阶段全部采样 `badges=0`。通知：client `TeamWire.state()` 失败后立即回读，`comm` **仅一条** `failed`（`priority=3`、`seq=10`、`until=4335`），之后到成功阶段仍为同一 seq，未重复。

### 39.4 拆墙重发：到达 fan 槽位并转 follow

- `fill` 将墙格恢复 air（`058-open-wall`，实测改变 32 格），`059` 回读 16 根立柱 32 格全部 `minecraft:air|minecraft:air`；Yuki 仍在 pen 内 `(-124.615,68,83.795)`。
- 同位置再次 `regroup`：tick 4296 转 `order=follow`；最终 server `order=follow/status=follow`、位置 `(-118.543,69,83.504)`，距 leader **2.96 格**（fan 单槽 back=3，goal 为 leader+3 → x=-118.5）；y=69 为平台边界（x=-120）外自然地面高度，非跌落。client 同刻新增 `arrived`(seq 12) 与 `confirm`(seq 11)，`badges` 仍 0。

### 39.5 截图、探针失败与清理

- 截图 `B07_regroup40_client.png`（418529 B，854×480，tick≈4322，HUD 显示 Yuki `Follow`）。画面中前方残余 `stone_bricks` 是第一轮探针（`phase.py`，环心 -134）留下的东侧墙 x=-131，**不是本轮被测 pen**（x=-126 已在 `058` 全部移除）；聊天行 `Successfully filled 32 block(s)` 正是 058 开门。该残留与测试结构随后由 `065-restore-air` 清除，`066-restore-scan` 对 x=-140..-120 / y=68..78 全区域扫描 `nonAir=0`。
- 首轮探针失败原样保留、不参与行为判定：`003-mute`（重载不匹配）、`019-pre-regroup`（生成采样脚本语法错误）、首轮失败阶段采样环心取错（`033-*`）且 `failRegroup` 无瞬态 `failed` order 导致未捕获超时；正式结果为 `phase2.py`（`050–069`）。
- 退出：`mc.stop()` 正常，runClient `BUILD SUCCESSFUL`、`EXIT=0`，28641 无 LISTEN（仅 TIME_WAIT）；`options.txt` 仍 `soundCategory_master:0.0`、`pauseOnLostFocus:false`，`eula.txt` 仍 `false`；隔离世界正常存盘；未改源码/文档/UI/EULA，未对旧存档执行任何操作。

### 39.6 判定、限制与证据

- 与 §38 合并正好覆盖 B07 原矩阵四处期望：38b 证明 3 只从 30 格以上收拢、槽位互异、AABB 零重叠、无堆叠/掉落、到达后恢复并继续跟随；40 证明不可达者失败并恢复 hold 原状态（order/status/guard/锚点 0.849 格）、无穿墙/传送/掉落、墙完好、failed 通知仅一条、不 award，拆墙后正常到达并转 follow。**B07 保持通过**。
- 限制：单人、单只女仆、集成服务器（非专服）；服务端 Snapshot 无 `goal`/`anchor` 字段，锚点一致性以“恢复 hold + 位置回到锚点 0.849 格（≤2 容差）+ 位置/朝向不再变化”间接验证，未反射读私有字段；服务端 Snapshot 无 `comm` 标签，通知次数改用 client `TeamWire.state().getList("comm")` 回读；平台铺设保留在隔离世界内，墙格已恢复 air。
- 历史保留：`regroup-24`/`regroup-24b`（NoAI、修复前逻辑、过渡期一次 AABB 重叠失败）与 `regroup-38` 原样保留，不抹除；38b/40 均基于修复后代码，两轮也都未做多人测试，不得称多人验证。
- 文件：`B07_regroup40.js`（350 条 eval 合并，1006281 B）、`B07_regroup40_server.json`（4276 B）、`B07_regroup40_notes.md`、`B07_regroup40_client.png`（418529 B）；`evidence/` 350 条 eval JSON（逐条含 `isError`/`ok`/`diagnostics`）+ 采样/汇总/锚点 JSON 与 `runclient.log`、`driver.out`；`scripts/` 含 `mcp_util.py`、`driver.py`（首轮探针，失败保留）、`phase.py`（探针）、`phase2.py`（正式执行）与逐 eval `.js`。
- 计数：B07 通过（38b+40 共同证据）；B17 仍失败；A02/A07/C01 阻塞；其余 60 项待测；A-H 全 73 唯一：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**。

## 40. signal-22 部分确认点同步（1/2 ready）部分证据归档（2026-12-16）

> 本节归档 `acceptance-runs/signal-22/`（`docs/ACCEPTANCE.md` §34 为其矩阵侧摘要）。单人 `New World`、2 个同步槽仅 A 确认时 pulse：已确认 A 独立同 tick 触发、未确认 B 跳过且不阻塞，冷却内重发 `cooldown` 不消耗准备点，取消后空槽 `not_ready` 不新开冷却。**不改变矩阵状态**：D01/D02/D03/D07 前置要求 2 名真实玩家，D08 仍缺冷却结束后执行与重进，均保持待测；A02/A07/C01 仍阻塞。A-H 全 73 唯一：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**。

### 40.1 运行与协议

- `neoforge-1.21.1`、JDK 21（`C:/Users/28217/.jdks/temurin-21.0.10`）、Gradle 8.14.4；仅跑 `./gradlew verifyHotDebug --console=plain`（exit 0、`BUILD SUCCESSFUL in 929ms`，解析 `AutoJS-neoforge-1.21.1-1.0.2.jar` 与 `rhino-2101.2.7-build.81.jar`，`evidence/build.log`），**未重新构建、未改源码/文档/UI**。
- 单人 `runClient` + 集成服务器（**非专用服务器**）；AutoJS 1.0.2 绑定 `127.0.0.1:28641`（`run/config/autojs.json`：`enabled=true, unrestricted=true, bindAddress=127.0.0.1, port=28641, token=""`），`/health` 200；16:39:52 启动、16:42:35 退出（`runclient.log`：`BUILD SUCCESSFUL in 2m 53s`、`ThreadedAnvilChunkStorage: All dimensions are saved`）。
- `status` 先行（`001-status-boot`，世界未开时 server side 未注册）；首条 client eval 严格为 `AutoJS.background(true)`（`002-background`，isError=false/ok=true）；静音回读 `before=0.0 / after=0.0 / pauseOnLostFocus=false`（`003-mute`）；未调用 `background(false)`；`eula.txt` 始终 `false`，未代接受。
- 每条 eval 的原始返回（含 `isError`、`ok`、`diagnostics`）存 `evidence/`，合并为 `B22_signal22.js`（49 条 eval 原文）。

### 40.2 世界、队伍与单人局限

- 打开既有世界 `New World`（未新建、未操作其他存档）：team `45ebd6b0-b1af-4b32-a208-9b0c7cb89c05`、leader=Dev（`380df991...`）、`badges=7`、`formation=row`、初始 `marks=0`（`010-server-initial`）。
- 3 只真实 `EntityMaid`：Yuki `a27f2abf-8aec-4ed1-a3a0-50229082c46c`、Mira `ab66c734-75f7-41d1-85b4-caba005d6f60`、Sora `fa518352-873f-46e7-8489-3574ab7e14ac`，均 `NoAI=false`、`tame=true`、`owner=Dev`、同维度存活。
- **单人 Dev + 女仆自愿参与**：`players=1`，无第二玩家、无脚本/NPC 假玩家，不声称真人 P2 协作，也不能替代 A02/A07/C01 等多人项。

### 40.3 标记、槽位与触发路径

- 公开 `Markers.add(player, Vec3, "place", name)`（服务端）在 Dev 前方平地建 `Sig-22-A` `04ab89ee-89e7-490b-b7b2-b675173677fa` `(-2.5,97,-26.5)`、`Sig-22-B` `02667859-f751-4027-888f-2cb1cd041a92` `(1.5,97,-21.5)`，返回 `ok`；两标记间距 6.32 格（>4 格去重阈值），`until=288201`、`state=active`（`021`/`022`）。
- 正常网络接口 `TeamWire.send("assign", UUID, "")`：A→Yuki、B→Mira，均 `status=wait`（`030`–`033`）；仅对 A 发 `ready`（`034`），server/client 回读 A=`ready`、B=`wait`（`035`/`036`，`assertions.pre_signals=[[true,"ready"],[false,"wait"]]`），**没有 ready B**。
- 触发为 leader 客户端 `TeamWire.send("pulse", null, "")`（Dispatch→`Signals.pulse` 正常路径），未写内部 NBT、未直写 session/状态。
- 观察：初始 `lastPulse` 仍带 signal-20 遗留的 3 条记录（`ec554658...`/`5669439a...`/`652ec5f7...`，tick 250962）；本次 pulse 后 `lastPulse` 变为**仅 A/287085**，即按本次执行重写，而非追加历史。

### 40.4 已确认 A 独立触发、未确认 B 跳过

- server `Signals.describe`（`050-server-pulse`）：`pulseAt=287085`、`syncUntil=287285`（=pulseAt+200，`assertions.syncUntil_minus_pulseAt=200`）、`lastPulse` **仅 1 条** `{id: Sig-22-A, tick: 287085}`，tick 与 `pulseAt` 严格相等；B 不出现在 `lastPulse`，`signals` 仍 A=ready、B=wait（B 无会话记录）。
- client `TeamWire.state()`（`051-client-pulse`）：`result=ok`、`action=pulse`、`pulseAt=287085`、`syncUntil=287285`、同一 `lastPulse`，HUD `Pulse sent · 1 point`（`B22_signal_client.png`）。
- 判定要点：已确认槽触发一次且同 tick、未确认槽既不阻塞已确认点也不参与执行/入列——这正是 D01/D02/D07 中“未确认点不阻止已确认点”的单人侧证据；因无 2 名真实玩家，不据此改状态。

### 40.5 粒子与徽记（辅助/不可证）

- 粒子：pulse 后 3 帧（约 100 ms 间隔）仅出现**一个**大尺寸 FLASH 精灵（`B22_pulse_flash_1/2.png`），`flash_3` 与 `B22_signal_client.png` 同帧已消散；`mc.particleEngine.countParticles()` 287084=80、287089=83、287091=80、287093=81（`040`/`043`/`045`/`047`）。HUD 钉 A `6m`、B `11m`，差异图单一亮区位置更符合 A（若以 B 为中心右缘应到约 x=700，实测约 x=530）。**归属以 server `lastPulse`（仅 A）为主、截图为辅**；精灵大且部分被地形遮挡，未使用私有字段。
- 徽记：成功 pulse 前后 server/client `badges` 均 **7**（`035`/`050`/`051`），冷却（`061`/`062`）与 `not_ready`（`081`/`082`）后仍 7。`Roster.award(player, 4)` 在 bit 4 已置位时是幂等 no-op，**本轮无法观察 award 增加，不能证明徽记增量**；仅确认成功与失败路径都未改变徽记，不把“无变化”写成 award 成功。

### 40.6 冷却拒绝与无槽拒绝

- 冷却：成功 pulse 后 tick 287146 再次 `pulse`（`060-pulse-dup`），仍在 `syncUntil=287285` 内。server（`061`）`pulseAt=287085`、`syncUntil=287285`、`lastPulse` 与成功时完全一致（未重写、未追加），`badges=7`；client（`062`）`result=cooldown`、`action=pulse`、HUD `Support is cooling down`（`B22_duplicate_cooldown.png`）；`signals` 仍 A=ready/B=wait → **拒绝不消耗准备点**（`assertions.dup_server_unchanged=true`）。
- 无槽：leader `cancel`（`070`）后 server `signals=[]`，`pulseAt/syncUntil/lastPulse` 保留（`071`，`assertions.after_cancel_signals=[]`）；等 tick 287307 越过 `syncUntil`（`072`，`noneReady_tick_after_cooldown=47`）再 `pulse`（`080`）：server（`081`）数据不变、未新开冷却、未清历史，`badges=7`；client（`082`）`result=not_ready`、HUD `Waiting for confirmation`（`B22_none_ready.png`，`noneReady_server_unchanged=true`）。

### 40.7 退出、探针与文件

- 退出：`099-status-before-stop` 后 `mc.stop()`（`100-stop`），28641 无 LISTEN；`run/options.txt` 仍 `soundCategory_master:0.0`、`pauseOnLostFocus:false`，`run/eula.txt` 仍 `false`；仅 `New World` 本次正常保存（16:42），其他存档 mtime 未变。世界残留 `Sig-22-A/B`（TTL 288201）会在下次进入后自然过期（会话已取消、槽位为空）；Dev 未移动、朝向被设为面向测试标记。
- 探针/异常原样保留：`005-poll-world-00/01` 为世界加载中 server side 未注册时的轮询 eval（`isError=true`，无 ok/diagnostics），`005-poll-world-02/03`、`005-world-up` 为加载成功回读；首轮 `phase.py` 因选点扫描过窄（只按正前 7/11 格固定偏移）返回 `NO_GROUND` 中止，未产生世界写入（标记在选点后才创建），改网格扫描 144 个候选点后重跑，该中止 eval 已被第二轮同名证据覆盖，两次轮询失败保留。单人集成服务器与客户端共用进程/帧缓冲、无独立服务端画面接口，按 `docs/ACCEPTANCE.md` §1.4 以 JSON 为服务端权威证据、PNG 为客户端证据，未伪造服务端截图。`051` 等 JSON 中 HUD 间隔点 `·` 在 MCP 文本返回里变成替换字符属编码问题，截图显示 `Pulse sent · 1 point`，以截图为准。
- 文件：`B22_signal22.js`（49 条 eval 合并，45992 B）、`B22_signal22_server.json`（18808 B，initial/prePulse/prePulseClient/pulse/pulseClient/duplicate/duplicateClient/cancelled/noneReady/noneReadyClient/final/finalClient/markers 双端回读）、`B22_signal22_notes.md`；PNG（854×480）：`B22_signal_client.png` 313259 B、`B22_pulse_flash_1.png` 308559 B、`B22_pulse_flash_2.png` 312416 B、`B22_pulse_flash_3.png` 313259 B、`B22_pre_pulse.png` 315030 B、`B22_pre_pulse_ready.png` 314870 B、`B22_duplicate_cooldown.png` 313352 B、`B22_none_ready.png` 313516 B；`evidence/` 55 个 JSON（含 `assertions.json`）与 `build.log`、`runclient.log`；`scripts/` 49 个 `.js`、`mcp_util.py`、`phase.py`。
- 判定：D01/D02/D07 的“仅已确认点同 tick 触发、未确认点跳过不阻塞”、D08 的“冷却内拒绝且不消耗准备点、无槽 `not_ready` 不新开冷却”已有单人实测；D03 的 3 点乱序/取消部分点、D04/D05 的成员级丢失与逐个取消后重新发起、D06 超时、D08 冷却结束执行与重进剩余冷却仍未覆盖。计数不变：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**。

## 41. boat-41 B17 上下船/原版船毁通过归档与 boat-07 复核（2026-12-17）

> 本节归档 `acceptance-runs/boat-41/`，并复核 `acceptance-runs/boat-07/`。按原矩阵 B17（前置：水边、船有空位、M1 跟随 P1；期望：上船后成为乘客并随船移动；下船到安全岸点；不复制、不消失；船被破坏时安全退出）**B17 由失败改记通过**；`boat-06` 的存档已有乘客重登落水失败记录原样保留为历史。B18 仅补满座 `wait_seat` 与同成员补位证据，因未验证不同候补成员替换、无独立拒绝提示，**保持待测**。A-H 全 73 唯一：**60 待测 / 3 阻塞 / 0 失败 / 10 通过**（通过 A01、B03、A08、B07、B13、B14、B17、C04、C05、F04；阻塞 A02、A07、C01）。

### 41.1 构建与环境

- `neoforge-1.21.1`、JDK 21（temurin-21.0.10，Gradle 8.14.4）；`./gradlew clean build verifyHotDebug --console=plain` **BUILD SUCCESSFUL in 57s**、exit 0（`evidence/build.log`）；`evidence/build_info.json`：jar `build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` **215141 B**、SHA-256 `3ca41b791d64931235b17a49858adebf4d4f276efdf79bf6f6e14e6fe7cacca0`、**41 tests / 0 failures / 0 errors / 0 skipped**；sources jar 87416 B（主 target `build/libs/`）。
- 单人 `runClient` + 集成服务器（**非专用服务器**）；AutoJS 1.0.2 绑定 `127.0.0.1:28641` 回环，`/health` ok、无连接错误；`status` 先行（`001`），首条 client eval 严格为 `AutoJS.background(true)`（`002`），静音回读 `master=0.0`、`pauseOnLostFocus=false`（`003`），退出前未 `background(false)`；`run/eula.txt` 为 `false` 未改。

### 41.2 世界、临时布置与输入

- 复用本人隔离世界 `acceptance-regroup-38b`（未动 `New World`、`acceptance-roster-15`、`acceptance-regroup-24`、`acceptance-regroup-40`）；初始队伍 `acc05a6a...`、3 只真实女仆 Yuki `c5ee0495...`、Mira `9f6cd70f...`、Sora `487bcb87...` 均 `NoAI=false`、owner=Dev、hp=20，船数 0（`006`）。
- 临时在石质通道挖 1 格深 49 格水池（`x=-92..-86,z=80..86,y=68` 水源、池底 y67 石头、y69 空气；`007` 49/49 回读）并邻接干岸石面；测试期临时 PEACEFUL 与饱和效果，结束 `075-cleanup-restore` 恢复原始 lane（y66/67/69 air、y68 stone，清理后附近水域 0）、难度 NORMAL、清效果。
- 正式测试船 `a61666c2-1397-4109-b05e-44510df6e012`（Oak Boat），`AutoJS.summon` 落于水面 `(-86.5,68.523,83.5)`，`underWater=false`、脚下水源、损坏 0（`032`/`033`）。玩家操作均为真实 GLFW 键（W 驾船/行走、LeftShift 下船、W+Space 跳出浅水）与对精确船 UUID 的原版 `gameMode.interact`/`attack`；未直写骑乘、女仆坐标或 NBT。

### 41.3 上船、行驶、下船与再登船

- 上船：Dev 干岸 `gameMode.interact` 返回 `SUCCESS`（`034-board-boat`）；tick 22285 船乘客 `[Dev,Yuki]`（Yuki 自动登船），Yuki `follow/aboard`、Mira/Sora `wait_seat`（`_board2_polls.json`、`035`）。
- 行驶：真实 W 使船 `x=-86.724→-90.772`（**4.048 格**），乘客 `[Dev,Yuki]`、Yuki `aboard` 并随船位移（`_drive_polls.json`、`039`/`041`）。
- 玩家下船：真实 LeftShift 后 poll0（tick 23133）Dev `vehicle=null`、船乘客 `[]`；Yuki `follow/disembark`、`vehicle=null`，落于 `(-92.343,69,83.5)` block(-93,69,83)，feet/head 空气、feetFluid/headFluid=false、ground Stone 实心、noCollision=true、hp=20（`043`）。随后因 Dev 面朝池边、follow 目标在池内，tick 23157 Yuki 移到 `(-91.513,69.086,83.5)`（block(-92,69,83)、ground Water、noCollision=false、hp=20），无伤害/未死亡（`044`）。
- 再登船：Dev 再次 `gameMode.interact` 返回 `SUCCESS`（`047`）；tick 25047 乘客恢复 `[Dev,Yuki]`、Yuki `aboard`、Mira/Sora `wait_seat`（`_reboard_polls.json`、`049`/`050`）。

### 41.4 原版操作销毁船：首帧干岸、浅水过渡、最终干岸健康

- 销毁：仅对精确测试船 UUID 作 3 批共 18 次原版 `gameMode.attack`（`059`/`060`），tick 27611 船实体消失，全图 `boatCount=0`；未攻击其他实体。
- **销毁后首帧**（`058`/`_destroy_sequence2.json`）：Yuki `vehicle=null`，位置 `(-92.5,69,83.5)` block(-93,69,83)，feetAir/headAir=true、feetFluid/headFluid=false、ground Stone 实心、noCollision=true、hp=20——`onBoatLeaveLevel` 的安全岸点传送生效；同帧快照 status 仍为旧值 `aboard`，后续 tick 转 `follow`。
- 同帧 Dev 落水 `(-91.513,68.523,83.5)`（block(-92,68,83)，feetFluid=true）；follow 随后将 Yuki 拉入浅水（`posts` 末条 tick 27648 两者均在水中），无伤害/未死亡。Dev 用真实 W+Space 跳出到西侧干岸 `(-92.338,69.096)` 并转向东侧使队形槽位落在西侧干岸，三只全部回到干岸。
- 最终回读（tick 31059，`076-final-server-state`/`077-final-hud`）：Dev `(-92.585,69,84.22)` feetFluid=false、ground Stone；Yuki `(-95.54,69,84.593)`、Mira `(-98,69,82.68)`、Sora `(-96.33,69,86.56)`，三只均 `order=follow/status=follow`、`vehicle=null`、hp=20、alive=true、`NoAI=false`、feet/head 无流体、ground Stone 实心、noCollision=true、onGround=true；世界女仆实体 3、`duplicateMaidUUIDs=[]`、船数 0。

### 41.5 截图实际内容（不可当作状态面板）

- 三张 PNG 均 854×480：`B17_boat_board_client.png`（224815 B，夜景水面/标记钉）、`B17_boat_refill_client.png`（222141 B，石面视角带原版 `Press Left Shift to Dismount` 提示与受击红闪）、`B17_boat_dismount_client.png`（130818 B，俯视石面视角带清理命令聊天行）。
- 三张**实际只展示第一人称世界视角**，画面中无清晰可辨的船上女仆实体，也无小队状态面板；`aboard`/`wait_seat`/`follow` 的 HUD 证据来自 client JSON 回读（`036-full-hud-snapshot`、`050-refill-hud`、`077-final-hud`）与 server 回读，不把 HUD 快照称作截图面板。

### 41.6 boat-07 复核与历史保留

- `boat-07`（2026-12-15）：原存档首次打开并非 Dev+Sora 同船（`originalSaveMismatch`）；另行正常上船形成同船存档、正常 `mc.stop()` 重启重登后保持 `[Dev,Sora]` 同乘，Shift（客户端输入字段路径，非物理 OS 键）离船后 Sora 立即及 10 秒后均在干岸草地（feetFluid=false、ground Grass Block），Yuki/Mira 仍在水中 follow（不影响 B17 的 M1 安全下岸判定）。
- `boat-06` 历史失败（重登时已在 boat2 的 Sora 缺 `Movement lease.autoVehicle`，玩家离船后未走 `dismountToShore`，落水 `(-2.8,105.56,35.73)`，`feetFluid=true`、ground Water）与 `boat-05` 抢座/假象记录原样保留，不删除、不改写。

### 41.7 B18 补充（保持待测）

- 满座 `[Dev,Yuki]` 时 Mira、Sora server 与 client 状态均 `wait_seat`、`vehicle=null`、hp=20，未消失/传送/叠座（`_board2_polls.json`、`036`）。
- 空位出现后 Dev 再次登船、Yuki 自动补位 `[Dev,Yuki]`（tick 25047），最终三只 follow/follow——补位成员始终是同一只 Yuki，**不是不同候补女仆的单座替换**；未捕获独立满座拒绝 UI 文案/提示（`explicitNoticeCaptured=false`，`B18.explicitNoticeCaptured=false`），故 B18 保持待测。

### 41.8 异常、探针与文件

- 探针/异常原样保留：`013` 用 `minecraft:oak_boat` 无对应实体类型（`isError=true`）；`013b` Boat 无 `getHealth`（船已生成，旧测试船 `fab8f869...` 因生成在水层内 UNDER_WATER/outOfControl 且临时加深池 y67 漏水下坠至 y62.5，setup 清理时仅对该测试船 `/kill <uuid>` 移除，不参与 B17/B18）；`066` Rhino 不支持 `Map.put`（`066b` 改用普通对象去重成功）；等待分析期间 Dev 被僵尸击杀（`00:07:33`），经原版 `ServerboundClientCommandPacket PERFORM_RESPAWN` 复活并 `/tp` 回测试岸，未操作其他实体；后台 `runClient` shell 触发 600s 工具超时但进程保持存活，最终 `mc.stop()` 正常保存（`All chunks are saved`、`BUILD SUCCESSFUL in 20m 6s`、28641 无监听；日志无 `EXIT=` 行未伪造）。
- 证据：`B17_boat_board.js`（426340 B，321 条 eval 原文合并）、`B17_boat_board_server.json`（10690 B，B17/B18/anomalies/verdict 汇总）、`B17_boat_board_notes.md`；PNG 三张见 41.5；`evidence/` 335 个 JSON（321 条 eval 均含 raw/`isError`/`ok`/`diagnostics`，3 条探针失败已列）与 `build.log`、`build_info.json`、`runclient.log`、`_initial_full.json`、`_board2_polls.json`、`_drive_polls.json`、`_reboard_polls.json`、`_destroy_sequence2.json`；`scripts/` 321 个 `.js` 与 `mcp_util.py`、`make_summary.py`。清理后池恢复石面、无积水、难度 NORMAL；其他存档 mtime 未变；未改源码/文档/EULA。
- 判定与计数：B17 按原矩阵（上船成为乘客并随船移动、下船到安全岸点、不复制/不消失、船被破坏安全退出）全部满足，**由失败改记通过**；中间态（下船后/船毁后女仆被 follow 带入浅水）如实记录，无伤害；仍为单人、集成服务器、脚本布置水池，不能替代多人/专服验证。B18 保持待测；A02/A07/C01 仍阻塞；其余 60 项待测；A-H 全 73 唯一：**60 待测 / 3 阻塞 / 0 失败 / 10 通过**。


## 42. boat-42b B18 船满座/队册解绑自动补乘通过归档（2026-12-17）

> 本节归档 `acceptance-runs/boat-42b/`（`docs/ACCEPTANCE.md` §36 为其矩阵侧摘要）。**按原矩阵 B18 改记通过**：实际满座 `[Dev,Yuki]`，单一候补 Sora 在干燥石岸 `wait_seat`、无车、无传送/叠座，HUD 显示 `Boat full · 1 waiting`；经队册解绑原乘客 Yuki 后同一 Sora 自动补乘 `[Dev,Sora]`、提示消失；原版 `BoatAccess` 二座与运行时两人满座一致。boat-05/06/07 的抢座、客户端 SUCCESS 假象与重登落水等早期异常保留为历史，不删不改事实。A-H 全 73 唯一：**59 待测 / 3 阻塞 / 0 失败 / 11 通过**（通过 A01、B03、A08、B07、B13、B14、B17、B18、C04、C05、F04；阻塞 A02、A07、C01）。

### 42.1 构建与环境

- `neoforge-1.21.1`、JDK 21（temurin-21.0.10，Gradle 8.14.4）；`./gradlew clean build verifyHotDebug --console=plain` **BUILD SUCCESSFUL in 4s**、exit 0（`evidence/build.log`）；`evidence/build_info.json`：jar `build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` **215515 B**、SHA-256 `887100133f6ae5810119a35ac772621ad694d791566e743e30371e93fce8f25d`、**41 tests / 0 failures / 0 errors / 0 skipped**；verifyHotDebug 解析 AutoJS 1.0.2 + Rhino 2101.2.7-build.81。
- 单人 `runClient` + 集成服务器（**非专用服务器**）；AutoJS 1.0.2 绑定 `127.0.0.1:28641` 回环，`/health` ok、无连接错误；`status` 先行（`001-status-boot`），首条 client eval 严格为 `AutoJS.background(true)`（`002-background`），静音回读 master=0.0、`pauseOnLostFocus=false`（`003-mute`），退出前未 `background(false)`；`run/eula.txt` 为 `false` 未改。

### 42.2 世界、单一候补与测试船

- 复用本人隔离世界 `acceptance-regroup-38b`；初始队伍 `acc05a6a-2ea1-4737-8177-56e26d0a7a52`，3 只真实女仆 Yuki `c5ee0495...`、Sora `487bcb87...`、Mira `9f6cd70f...` 均 `NoAI=false`、owner=Dev、hp=20、船数 0（`006-initial-state`）。
- 临时浅池 49 格水源（`x=-82..-76,z=80..86`，池底 y67 石、y69 空气，49/49 回读，周围石质干岸）；临时白天/PEACEFUL/停止刷怪并给饱和；结束全部恢复（池回填、dayTime/difficulty/gamerules 初始值、无残留物品）。
- 仅留一名候补：先对 Mira 发 `hold`（`008-hold-mira`），`012` 回读 Mira `hold/arrived` 干岸石面 `(-88.305,69,84.313)`、feetFluid=false、ground Stone 实心、hp=20，不参与 `wait_seat`；M1=Sora 开船前在干岸石面 `(-88.536,69,81.137)`（feet/head 无流体、ground Stone 实心、onGround），Yuki 也在干岸；Dev 真实 W 走到干岸。
- 测试船 `695464fe-2ba0-4c74-bf91-2d2370793503`（Oak Boat）池面生成落水 `(-81,68.522,83)`、`underWater=false`、0 乘客（`013`/`014`）；`016-board-boat` 对精确船 UUID 执行 `mc.gameMode.interact` 返回 **SUCCESS**；未直写骑乘、女仆坐标或 NBT。

### 42.3 满座阶段与 HUD 提示

- 采样 `_full_polls.json`（18 次，tick 44127–44174；`017-board-poll-*`）：tick 44132 起乘客 `[Dev,Yuki]`，`BoatAccess.hasFreeSeat=false`、`passengerCount=2`；Oak Boat 容量 2、ChestBoat 1 由原版 `BoatAccess` 源码，运行时 2 人满座一致。
- **M1=Sora**（满座末尾 tick 44174）：`order=follow/status=wait_seat`、`vehicle=null`、`(-85.124,69,82.445)` block(-86,69,82)、feet/head 无流体、ground Stone 实心、onGround、hp=20；`wait_seat` 16 个采样最大单次位移 0.2014 格，无传送/跳跃，始终干燥石岸、未入水、无叠座。
- 第 3 只 Mira `hold/arrived`、vehicle=null、干岸石面，不产生 `wait_seat` 计数（唯一候补）。
- `018-full-hud`：AUI 文档数 1、rect 283×135.8；HUD 行 `Yuki On board / Sora Waiting for seat / Mira Arrived`、`1P / 3M`；截图 `B18_boat_full_client.png`（159519 B）**人工确认可见 `Boat full · 1 waiting`**（DOM 经 eval 返回时中点被替换为替换符，以截图为准确认，不作界面缺陷）。

### 42.4 队册解绑原乘客、同一 Sora 自动补乘与提示消失

- 真实 H 键开队册（`020`/`021`），screen=`TeamBookScreen` title Roster；DOM 行 Dev、Yuki/Sora/Mira 均带 Unbind（3/3 满）；`023` server 玩家仍在该船、乘客 2、Yuki aboard、Sora wait_seat、Mira hold arrived。
- 在 AUI DOM 对 **Yuki（原乘客）** 点击 `Unbind`（`024`）→ `Confirm?`（`025`）→ `Confirm?`（`026`）；未写骑乘/位置。`027` tick 45234：玩家仍为同一测试船 UUID、`hasFreeSeat=true`、乘客 `[Dev]`；Yuki 自动下船落干岸 block(-83,69,82) `(-82.5,69,82.5)`、vehicle=null、feetFluid=false、ground Stone 实心、hp=20、alive；Sora `status=to_boat` 干岸石面；Mira hold 干岸。
- 关闭队册，`_refill_polls.json`（10 次，tick 45247–45272；`030-refill-poll-*`）：乘客 `[Dev,Sora]`（**原岸上等待的同一 M1 Sora 自动补乘**，UUID 与 M1 一致；产品本身自动补乘，不需要另发独立上船指令），`hasFreeSeat=false`、pax=2；Sora `follow/aboard`、vehicle=同一船、hp=20；Mira hold/arrived 干岸；Yuki 解绑后在干岸石面、vehicle=null、hp=20。
- `031-refill-hud`：DOM `#notice=""`；rows `SoraOn boardMiraArrived`、count `1P / 2M`；截图 `B18_boat_full_refill_client.png`（156860 B）**人工确认无 `Boat full` 提示**，仅 Sora On board / Mira Arrived；提示随候补清零消失。

### 42.5 离船、异常恢复、现场与设置

- 正常离船：真实 GLFW LeftShift（`033`/`035`），tick 46447 `playerVehicle=null`、船乘客 `[]`；Dev 落池水面上方，随后真实 W+Space 跳回西侧干岸；Sora 曾短暂入池水后自行回干岸 follow。
- 中间异常（保留）：离船后空测试船经原版 Boat tick 自动把未编成的 Yuki 收为乘客（`044`）；随后对精确测试船 UUID 做原版攻击 3 批 18 次（tick 47918 船消失），Yuki 回无载具；经 H 队册对 Yuki 点击 `Bind` 恢复 3 名原成员（Sora/Mira/Yuki），再发 `TeamWire.send("regroup", null, "all")` 清 Mira hold 并回 follow（`056`/`057` 三只干岸石面 follow/follow）。
- 恢复场景/设置（`058` tick 49074）：池区回填 `y67 air / y68 stone / y69 air`，水域 0；dayTime=32489、NORMAL、doDaylightCycle/doMobSpawning/doWeatherCycle=true、raining=false、无残留物品。
- 最终状态（tick 49080，`060`–`062`）：队伍原 3 成员集合恢复（顺序 Sora/Mira/Yuki），三只均 `follow/follow`、owner=Dev、group=dawn、NoAI=false、tame=true、alive=true、hp=20、vehicle=null、feet/head 无流体、ground Stone 实心、onGround；世界女仆 3 无重复；船 0；HUD `TEAM / LV.1`、`1P / 3M`、rows `SoraFollowMiraFollowYukiFollow`、notice 空；截图 `B18_boat_full_final_client.png`（141380 B）。客户端设置 master=0.0、pauseOnLostFocus=false、lang=en_us、screen=none；options/eula/HUD 配置与初始一致，其他存档 mtime 未变；`mc.stop()` 正常退出（`All chunks are saved`、`BUILD SUCCESSFUL in 6m 24s`、`EXIT=0`、28641 关闭）。
- 证据：103 条 eval 全部 `isError=false/ok=true` 且含 `diagnostics`；`B18_boat_full.js`（103 eval 合并，114992 B）、`B18_boat_full_server.json`（25629 B 汇总）、`B18_boat_full_notes.md`、两张矩阵 PNG（`B18_boat_full_client.png` 159519 B、`B18_boat_full_refill_client.png` 156860 B）+ 恢复 PNG `B18_boat_full_final_client.png`；`evidence/` 113 JSON（103 eval raw + status/汇总/build_info/log）、`scripts/` 103 `.js` + `mcp_util.py`。

### 42.6 判定、局限与历史保留

- B18 原期望逐条满足：满座拒绝（M1 留岸 `wait_seat`、无车）；M1 不消失、不传送（16 采样 maxStep 0.2014、干岸实心、hp=20）、不叠座；出现空位后可正常上船（同一 Sora 自动补乘 `[Dev,Sora]`、`hasFreeSeat=false`、`aboard`）；提示明确（满座 `Boat full · 1 waiting` 截图，补乘后提示消失截图）。船座位数以原版 `BoatAccess` 二座 + 运行时两人满座验证，矩阵“出现空位后可正常上船”满足，**B18 记通过**。
- 未覆盖：不同候补女仆交替、第二真实玩家、航行位移（矩阵 B18 不要求航行）；自动补乘为产品既有行为，无独立上船指令属正常路径。
- 历史保留：`boat-05` 抢座/客户端 SUCCESS 假象、`boat-06` 满座仅间接观察与存档已有乘客重登落水、`boat-07` 重登子场景等早期异常原样保留为历史，不删除、不改写事实。
- 计数：B18 记 **通过**；A02/A07/C01 仍阻塞；其余 59 项待测；A-H 全 73 唯一：**59 待测 / 3 阻塞 / 0 失败 / 11 通过**。

## 43. b04-25 B04 新女仆默认分组/重进保持单人验证归档（B04 保持阻塞）（2026-12-17）

> 本节归档 `acceptance-runs/b04-25/`（`docs/ACCEPTANCE.md` §37 为其矩阵侧摘要）。**B04 保持阻塞**：原矩阵 B04 前置明确为 P2 有一只在线、同维度、距 P2 8 格内、已驯服但未编入的女仆 M4；本次仅有 `acceptance-regroup-38b` 单人 Dev 记录，不能替代 P2，缺真实第二玩家。单人验证结果保留：Mira 设 `dusk`、解绑 Sora 后新生成真实 M4 编入默认 `group=dawn`、队册女仆数 2→3、未复制 dusk；正常停服重启同一世界重进后 M4 仍 `dawn`、count 3、Mira `dusk`、Yuki `dawn`，世界女仆 4 只 UUID 无重复。§28 roster-15 的 B04 部分（缺重进）保留为前置历史。A-H 全 73 唯一：**58 待测 / 4 阻塞 / 0 失败 / 11 通过**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、F04；阻塞 A02、A07、B04、C01）。

### 43.1 运行、协议与构建

- `neoforge-1.21.1`、JDK 21（`D:/program/jdk-21`）、AutoJS 1.0.2、Rhino 2101.2.7-build.81、无 KubeJS；`verifyHotDebug` exit 0、`BUILD SUCCESSFUL in 7s`，解析 `AutoJS-neoforge-1.21.1-1.0.2.jar` 与 `rhino-2101.2.7-build.81.jar`（`evidence/verifyHotDebug.log`）。b04-25 目录**未归档 clean build 控制台日志**；当时历史构建产物（非当前 jar）`targets/neoforge-1.21.1/build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` 为 215750 B、SHA-256 `f4ba4b21b2f78ef71ad132cf947e34eb572ee8ca5abadafd02b6d3c867e02b81`、87 条目，`jar tf` 搜索 `autojs|rhino|kubejs|jarjar` 无命中；`build/test-results/test/` 为 41 tests / 0 failures / 0 errors / 0 skipped（`TacticalTeamCommonTest` 1、`FormationTest` 11、`RescueTimerTest` 10、`RosterTest` 19，时间戳 2026-12-17T01:27:42Z）。
- 单人 `runClient` + 集成服务器（非专用服务器）；AutoJS 绑定 `127.0.0.1:28641` 回环，`/health` 200；`status` 先行（`001-status-boot.json`），首条 client eval 严格为 `AutoJS.background(true)`（`002-background.json`，isError=false/ok=true、diagnostics 为 background on）；`003-mute.json` 因 Rhino 全局 `java` 未定义失败（原样保留），`003b-mute.json` 用 `Java.loadClass("java.lang.Double").valueOf(0.0)` 成功并回读 master 0.0、pauseOnLostFocus=false、guiScale=0、lang=en_us；重登（`101`/`102`/`103`）同样 status 先行、首条为 `AutoJS.background(true)`、音量回读 0.0/false；退出前未调用 `background(false)`；`run/eula.txt` 保持 `false` 未改。
- 世界：既有隔离世界 `acceptance-regroup-38b`（未新建世界，未打开/修改 `New World` 或其他存档）；开场 server tick 49410（`006`）：team `acc05a6a-2ea1-4737-8177-56e26d0a7a52`、formation `fan`、badges 2、players=1（Dev `380df991-f603-344c-a090-369bad2a924a`），3 只真实 `EntityMaid` 均编入且 `group=dawn`、NoAI=false：Sora `487bcb87-d7f3-449b-a315-6c927c90aee9`、Mira `9f6cd70f-e85e-4e55-8170-3404bed9127f`、Yuki `c5ee0495-75eb-4976-a202-c82bd10ab8f1`。

### 43.2 新女仆默认 dawn 与女仆数 +1

- 设组与腾位：`TeamWire.send("group", Mira, "dusk")` 后 server（`012-after-mira-dusk.json`）count 3、Sora dawn、Mira dusk、Yuki dawn，`select dawn=[Sora,Yuki]`、`dusk=[Mira]`；`TeamWire.send("unbind", Sora, "")` 后 server（`014-after-unbind-sora.json`）count 2、Mira dusk、Yuki dawn，`select dawn=[Yuki]`、`dusk=[Mira]`；client（`015-client-after-unbind.json`）`result=ok/action=unbind`、count 2 同步。
- 生成并编入真实 M4：server world `addFreshEntity` 生成真实 `EntityMaid` M4 `187cd180-d8a5-4995-b858-9aaaaebfd7ce`（`016-spawn-m4.json`：tame=true、owner=Dev、NoAI=true、alive=true、`(-81.41,69,83.826)`、距 Dev 2.062 格、overworld，非 NBT/内部状态编辑）；`TeamWire.send("bind", M4, "")` 后 server（`018-server-after-bind.json`）tick 50348、count 3、Mira dusk、Yuki dawn、M4 dawn（owner=Dev），`select dawn=[Yuki,M4]`、`dusk=[Mira]`，`Snapshot.build` maids 三项同值；client（`019-client-after-bind.json`）`result=ok/action=bind`、count 3、Mira dusk、Yuki dawn、M4 dawn。
- 队册证据：真实 H 键（`keyboardHandler.keyPress` GLFW 回调，非 OS 物理键盘）打开队册（`020`），DOM（`021-roster-png.json`）行 `Mira · 20 HP … Dusk → Dawn …`、`Yuki … Dawn → Dusk`、`M4 … Dawn → Dusk`、`My companions 3 / 3`、反馈 `Companion added`；截图 `B04_new_maid_group_client.png`（44194 B，854×480，实际文件与 DOM `size=44194` 一致）。
- 判定：M4 未显式设组即 `group=dawn`，队册女仆数 2→3（3/3 上限内），同队唯一 dusk 女仆 Mira 仍为 dusk，M4 未复制其他女仆分组。

### 43.3 正常停服重启重进保持

- 退出：`mc.stop()`（`023-stop.json`）正常保存，`runclient.log` 末尾 `All dimensions are saved`、`BUILD SUCCESSFUL in 2m 12s`（无 `EXIT=` 行，未伪造）。
- 重登：重新启动 `runClient` 并打开同一世界（`104-open-world.json`）。server tick 50617（`106-relogin-server.json`）同 team、formation fan、badges 2、count 3：Mira dusk、Yuki dawn、M4 `187cd180...` dawn（owner=Dev），`select dawn=[Yuki,M4]`、`dusk=[Mira]`，Snapshot maids 同值；世界女仆实体 4 只（Yuki/Mira/未编入 Sora/M4），UUID 无重复。client（`108-relogin-client.json`）同 team、count 3、Mira dusk、Yuki dawn、M4 dawn。
- 重登队册：真实 H 键（`109`）与 DOM（`110-relogin-roster-png.json`）行与首次完全一致、`My companions 3 / 3`，截图 `B04_new_maid_group_relogin_client.png`（63018 B，854×480，DOM `size=63018`）。再次 `mc.stop()`（`112-stop.json`）正常退出，`runclient-relogin.log` 末尾 `All dimensions are saved`、`BUILD SUCCESSFUL in 56s`。

### 43.4 判定、限制与文件

- 原矩阵 B04 前置与期望：前置明确为 P2 有一只在线、同维度、距 P2 8 格内、已驯服但未编入的女仆 M4；期望为 M4 默认 `group=dawn`（未显式设置时）、队册女仆数加 1、重进保持、不复制其他女仆的分组。本次 server/client 回读与两张队册截图一致，单人验证结果保留；但只有 Dev 的 b04-25 不能替代 P2，缺真实第二玩家，**B04 记阻塞（不记通过）**。§28 roster-15 的 B04 证据（M4 默认 dawn 但无重进、无独立命名截图）原样保留为前置历史，不再作为唯一依据。
- 限制与偏差：仅单客户端 Dev（原矩阵 B04 前置明确为 P2，不能用女仆主人语义或单人 Dev 替代，未做真实第二玩家交互，故 B04 记阻塞）；隔离世界 `acceptance-regroup-38b` 为既有验收测试世界（曾用于 B07/B17/B18，非 pristine），初始已有 3 只编入女仆与 badges=2，故先设 Mira dusk、解绑 Sora 腾位；Sora 解绑后保持未编入（世界仍有 4 只实体）；M4 由 server 世界生成（真实实体，非假玩家/NPC 代测，NoAI=true）；`003-mute` 失败探针保留；b04-25 未归档 clean build 日志，只归档 `verifyHotDebug.log`。
- 文件：`B04_new_maid_group.js`、`B04_new_maid_group_server.json`（逐条 raw 值 + isError/ok/diagnostics + evidence 路径）、`B04_new_maid_group_notes.md`、`B04_new_maid_group_client.png`（44194 B）、`B04_new_maid_group_relogin_client.png`（63018 B）、`runclient.log`、`runclient-relogin.log`；`evidence/` 37 JSON + `verifyHotDebug.log`，`scripts/` 逐 eval `.js` 与 Python 驱动脚本。
- 计数：B04 记 **阻塞**（单人验证结果保留）；A02/A07/C01 仍阻塞；其余 58 项待测；A-H 全 73 唯一：**58 待测 / 4 阻塞 / 0 失败 / 11 通过**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、F04；阻塞 A02、A07、B04、C01）。

## 44. b16-01 B16 坐下尝试归档（未通过，B16 保持待测）（2026-12-17）

> 本节归档 `acceptance-runs/b16-01/`。**B16 不判通过，保持待测**：原矩阵要求再次坐下后正常退出重进并检查无坐姿/碰撞残留；本轮在重进检查前因夜间敌对生物袭击导致 Dev 死亡、测试世界状态被改变而安全中止，重进步骤完全未执行。全局统计不变：**A-H 全 73 唯一，11 通过 / 58 待测 / 4 阻塞 / 0 失败**。

- **已真实验证**（单人 `runClient` + 集成服务器，既有隔离世界 `acceptance-regroup-38b`，仅测试、未改源码/EULA）：
  - 真实潜行右键坐下：真实 GLFW LeftShift + `crosshairPickEntity` 命中 Mira `9f6cd70f...` + 客户端 `gameMode.interact` 返回 `SUCCESS`（主手 `oak_boat`）；server/client 回读 `sitting=true`、`orderedToSit=true`、`Sitting=true`、`pose=STANDING`、`colliding=0`，位置保持 `(-86.8865,69,84.1557)`。
  - 静置样本：`035-sit-sample-00..09` 10 次双端配对（tick 54863–54923）坐姿全程保持、`colliding=0`、`maxStep=0`、包围盒唯一、无位移。
  - `go` 响应：客户端 `TeamWire.send("go", Mira, "one")` 后 server `order=go/status=moving`，随后 12 个连续样本 `order=go/status=rest`、`sitting=true`、位置不变，HUD `Mira Resting`、notice `Acknowledged`（`B16_sit_go_client.png`）；之后回读 `order=hold/status=failed` 仍 `sitting=true`（未捕捉 rest→failed 逐 tick 过渡，中间有 654 tick 采样空档）。移动指令未打断坐姿。
  - 起立与再坐下：再次真实潜行右键 `SUCCESS` 后双端 `sitting=false`、`Sitting` 清除；后经真实潜行右键再次坐下 `SUCCESS`，双端 `sitting=true`、`Sitting=true`、`colliding=0`，第二段静置 `067-sit2-sample-00..09` 10 次配对全程保持、`maxStep=0`（`B16_sit_client.png`、`B16_sit_client_close.png`）。
- **未验证**：正常重进、重进后坐姿持久/清理、碰撞/包围盒残留、重进前后一致，均完全未测。
- **异常与安全停止**：第二段截图后只读观察等待时，日志 `Dev was killed`（09:57:11）；客户端停在 `DeathScreen`，Dev `hp=0`、9 格物品栏全空、`removed=KILLED`，Oak Boat 掉落实体位于 `(-77.6333,69,84.1487)`；夜晚 `NORMAL` 且有 Zombie（32 格内 5 只）。女仆位置/状态受事件影响：Mira 仍 `sitting=true` 但坐标变为 `(-84.9564,69,82.0669)`，Yuki 落入水中 `(-85.6223,62.0068,92.5769)`，M4/Sora 位置变化，三只队伍女仆 snapshot 为 `follow/no_owner`；`B16_death_screen.png` 为死亡画面。测试人未重生、未清理现场、未拾取掉落、未击杀僵尸、未挪动怪物或女仆、未继续游戏内操作；仅 `mc.stop()` 正常保存退出（`All chunks are saved`、`BUILD SUCCESSFUL in 13m 6s`、`EXIT=0`，28641 关闭）。`acceptance-regroup-38b` 因此保留死亡/掉落/夜怪/女仆位移等现场；其他存档 mtime、`eula.txt` 与配置未变。
- **异常 eval**：`evidence/` 160 份 eval JSON 全部含 `isError`/`ok`/`diagnostics`，其中 **4 个失败探针**（非 B16 业务结果）：`003-mute-probe-error.json`（Rhino 过载，后改 `Double.valueOf` 重做）、`077-death-diag.json` 与 `078-death-cause-diag.json`（缺 `getLastHurtByPlayer`/`getDeathTime` 方法）、`082-incident-client-probe-error.json`（不支持 spread，后以 `082b-incident-client.json` 重试）。
- **文件**：脚本 `acceptance-runs/b16-01/scripts/`（160 个逐 eval `.js` + `mcp_util.py` + `build_summary.py`）；eval `acceptance-runs/b16-01/evidence/`（160 份 eval JSON、稳定性/go 汇总、`runclient-1.log`）；汇总 `B16_sit_server.json`、记录 `B16_sit_notes.md`；截图 `B16_sit_client.png`、`B16_sit_client_close.png`、`B16_sit_go_client.png`、`B16_death_screen.png`。
- **判定**：B16 保持待测；统计不变 **11 通过 / 58 待测 / 4 阻塞 / 0 失败**。

## 45. g08-ui-01 G08 本地化切片实测归档（仅切片，G08 整项仍待测）（2026-12-17）

> 本节归档 `acceptance-runs/g08-ui-01/`。**仅验证 TeamBookScreen 本地化切片**（小队空态与 6 个 HUD 设置选项的 13 个中英文本地化值）；**G08 整项保持待测，不记通过**：G08 矩阵其余页面、全部 HUD、轮盘、通信、标记、救援文案、长文本换行/省略/溢出等未完整覆盖。无源码、矩阵状态或 EULA 修改；未打开或修改既有存档。全局统计不变：**A-H 全 73 唯一，11 通过 / 58 待测 / 4 阻塞 / 0 失败**。

### 45.1 运行、端点、协议与构建

- `neoforge-1.21.1`、JDK 21（Microsoft OpenJDK 21.0.10）、Gradle 8.14.4、AutoJS 1.0.2、Rhino 2101.2.7-build.81、未安装 KubeJS；`./gradlew verifyHotDebug --console=plain` exit 0、`BUILD SUCCESSFUL in 769ms`，解析 `AutoJS-neoforge-1.21.1-1.0.2.jar` 与 `rhino-2101.2.7-build.81.jar`（`evidence/verifyHotDebug.log`）。本轮未重建；当前构建 jar `targets/neoforge-1.21.1/build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` 为 215435 B、SHA-256 `3f760374afd59ccd8be7489e88fd9737a2d04bb5bea5d212c69066f6624adc3a`（与上一轮构建一致）；测试 **41 tests / 0 failures / 0 errors / 0 skipped**。
- 端点 `http://127.0.0.1:28641/mcp`，`/health` 返回 ok；`status` 先行（`evidence/001-status-boot.json`）；status 后首条 client eval **严格为 `AutoJS.background(true)`**（`evidence/002-background.json`，`ok=true`、`isError=false`、diagnostics 为 `AutoJS background debug mode on: mouse released, no screen opened, the world keeps ticking`）；全程未调用 `AutoJS.background(false)`，background 始终开启。
- 静音：`evidence/003-mute.json` 因 Rhino 全局 `java` 未定义失败（原样保留）；`evidence/003b-mute.json` 改用 `Java.loadClass("java.lang.Double").valueOf(0.0)` 设置 `SoundSource.MASTER` 并保存，回读 `master=0.0`、`pauseOnLostFocus=false`、`guiScale=0`、`lang=en_us`；整轮保持静音。
- 新建隔离世界 `acceptance-g08-ui-01`（`createFreshLevel`）：seed 20261217、Survival / Normal、hardcore false、allowCommands false、generateFeatures true、bonusChest false；唯一玩家 Dev（`380df991-f603-344c-a090-369bad2a924a`）。仅新建并操作该世界，既有存档（`acceptance-regroup-38b`、`New World` 等）未打开或改动；`run/eula.txt` 保持 `false` 未修改。

### 45.2 en_us 空态、建队与 13 个英文设置值

- 真实 H 键绑定（`keyboardHandler.keyPress/keyRelease`）打开 `TeamBookScreen`；server 回读 `teamFound=false`，client 空队、players=0、maids=0；DOM 标题 `Roster`，列表 `<div class="empty">No active squad</div><div class="center"><button id="cmd0" class>Create squad</button></div>`；截图 `G08_en_empty_client.png`（53089 B，854×480，SHA-256 `de2d81ae3d19235d8f32118a9103eef4c904f8129d6b51e996b51b9c3c95c4a4`）。
- DOM 点击 `cmd0`（`Create squad`）建队：team `b3a63bd5-de6e-4b9a-b286-4ccdfe868e04`；client/server 均 leader Dev、1 成员、0 女仆；client `result=ok`、`action=create`；server `teamFound=true`。
- DOM 点击 `tab3`（Settings）进入设置页（标题 `Settings`）；6 个 HUD 选项按钮经 DOM 点击逐项遍历全部取值并在每次点击后回读 DOM，且全部恢复原值。13 个英文显示值：`Always show`、`Compact`、`Hidden`、`Medium`、`Small`、`Large`、`Left`、`Right`、`On`、`Off`、`Calm`、`Bright`、`Gentle`；无 `tt.hud.value.*` 原始键、无不预期标签，15 个循环状态全部与期望本地化标签一致（`On`/`Off` 为 `I18n.get("tt.hud.value.on/off")` 的英文结果而非内部 token）。证据 `evidence/settings_en_cycle_summary.json`；截图 `G08_en_settings_client.png`（56544 B，854×480，SHA-256 `0a6201f56c85ae1fc4bc376c72de0c2860442afe41a3304c4cbf1b416b92ca26`）。

### 45.3 zh_cn 实时切换、13 个中文值与空态

- 实时切换（无客户端重启）：`options.languageCode="zh_cn"; getLanguageManager().setSelected("zh_cn"); options.save(); reloadResourcePacks()`，回读 selected/optionCode `zh_cn`，`I18n.get("tt.empty.team")`=`暂无队伍`。
- `zh_cn` 下关闭/重开队册：页签 `01 小队编成`、`02 共享地图`、`03 协作信号`、`04 指挥设置`，标题 `指挥设置`。
- 6 个 HUD 选项按钮逐项遍历全部取值并全部恢复原值；13 个中文显示值：`常显`、`精简`、`隐藏`、`中`、`小`、`大`、`左侧`、`右侧`、`开`、`关`、`冷静`、`活泼`、`温柔`；无原始键/不预期标签。证据 `evidence/settings_zh_cycle_summary.json`、`evidence/settings_zh_initial.json`；截图 `G08_zh_settings_client.png`（55991 B，854×480，SHA-256 `d9afea0d2935e54a43e346155fde3526dbd55fbcd8674fee4829c30a6aea94cd`）与 `G08_zh_settings_tabs_client.png`（58465 B，854×480，SHA-256 `3bd8cafabd1221f4c4acae076b5b1db55138c8cd602285fc959c96a8e28a52a3`，重开后中文页签）。
- 中文空态：回 roster 页 DOM 点击 Disband（`cmd0`）两次：首次标签 `确定？`、反馈 `再次点击以确认操作`；第二次解散，client 空队、`result=ok`/`action=disband`，server `teamFound=false`；DOM 标题 `小队编成`、`暂无队伍` / `创建小队`；截图 `G08_zh_empty_client.png`（54162 B，854×480，SHA-256 `292ec178d8207026f09a6277edf11e3049ee70e6ebed49aec004b864fadb8026`）。
- 恢复英文：`selected`/`optionCode` 回读 `en_us`，重开队册标题 `Roster`、空态 `No active squad` / `Create squad`；截图 `G08_en_empty_restored_client.png`（52993 B，854×480，SHA-256 `4b728f47f660481edc68e13a5a98ea8a81034d03d0f3e767844376b72f373c32`）。

### 45.4 设置恢复、正常退出、eval 统计与判定

- 所有 HUD 设置恢复原值：`evidence/settings_en_cycle_summary.json`、`evidence/settings_zh_cycle_summary.json` 记录 `allCyclesRestored=true`，退出后 `config/tacticalteam-hud.properties` 为 `MODE=full`、`SIZE=normal`、`SIDE=left`、`MARKERS=on`、`SUBTITLES=on`、`TONE=calm`（正常写入更新了文件时间戳）；`options.txt` 为 `lang:en_us`、`soundCategory_master:0.0`、`pauseOnLostFocus:false`、`guiScale:0`。
- 正常退出：`mc.stop()`（`evidence/141-stop-client.json`），`runclient.log` 末尾 `BUILD SUCCESSFUL in 7m 5s`、exit code 0、`All dimensions are saved`；停止后 28641 无 LISTEN；`eula.txt` 仍为 `false`（mtime 未变）；唯一新增存档为 `run/saves/acceptance-g08-ui-01`，其他存档未触碰。
- 逐 eval JSON：`evidence/` 共 **119 个 eval JSON**，每个均含 `isError`/`ok`/`diagnostics`，其中 **2 个有意探针/脚本错误原样保留**并有成功重试：`evidence/003-mute.json`（`ReferenceError: "java" is not defined` → `003b-mute.json` 成功）、`evidence/013-empty-en-dom.json`（`TypeError: g is not a function` → `013b-empty-en-dom.json` 成功）。另有一次本地 Python 汇总脚本报错，已修复并重跑生成最终 summary，无遗留错误。
- 真实截图（均位于 `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/g08-ui-01/`，全部 854×480）：`G08_en_empty_client.png`（53089 B）、`G08_en_empty_restored_client.png`（52993 B）、`G08_en_settings_client.png`（56544 B）、`G08_zh_empty_client.png`（54162 B）、`G08_zh_settings_client.png`（55991 B）、`G08_zh_settings_tabs_client.png`（58465 B）；共 6 张。
- 文件：`G08_ui_localization_notes.md`、`run-notes.json`、`runclient.log`、`evidence/`（119 eval JSON + `settings_en_cycle_summary.json`、`settings_zh_cycle_summary.json`、`settings_zh_initial.json`、`empty_en_readback.json`、`empty_zh_readback.json`、`verifyHotDebug.log` 等）、`scripts/`（119 个逐 eval `.js` 与驱动脚本）。
- **判定**：仅 TeamBookScreen 本地化切片通过（英文/中文空态、创建/解散、6 个 HUD 设置选项 13 个中英文值遍历与恢复、实时切换、设置原值恢复）；**G08 整项仍待测，不记通过**；矩阵状态与统计不变 **11 通过 / 58 待测 / 4 阻塞 / 0 失败**。

## 46. g06-hudscale-01 G06 HUD 缩放实测通过归档（2026-12-17）

> 本节归档 `acceptance-runs/g06-hudscale-01/`；按原矩阵 G06（HUD 缩放：normal/small/large 逐档、不重叠不越界、点击命中与视觉一致、文字不截断、重进保持、无闪烁）实测全部满足，**G06 改记通过**。仅单人集成服务器、854×480、`guiScale:0`（GUI 427×240）、`en_us`，如实边界见 46.6。`§45` 的 G08 本地化切片记录原样保留且 **G08 整项仍待测**；`§11` 的 G06 待测描述为前态历史。全局统计更新为 **A-H 全 73 唯一：12 通过 / 57 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、F04、G06；阻塞 A02、A07、B04、C01）。本轮未改源码、EULA、其他存档与 `model` 参数；构建产物与测试数字无变化。

### 46.1 运行环境、构建信息与协议

- `targets/neoforge-1.21.1`、JDK 21（`D:/program/jdk-21` 用于 Gradle）、AutoJS 1.0.2、Rhino 2101.2.7-build.81、无 KubeJS；端点 `http://127.0.0.1:28641/mcp`；`verifyHotDebug` 成功（`evidence/verifyHotDebug.log`，`BUILD SUCCESSFUL in 727ms`，解析 `AutoJS-neoforge-1.21.1-1.0.2.jar` 与 `rhino-2101.2.7-build.81.jar`）。
- **本轮未重新构建**：构建产物与测试数字同前（当前 jar `targets/neoforge-1.21.1/build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` 215435 B、SHA-256 `3f760374afd59ccd8be7489e88fd9737a2d04bb5bea5d212c69066f6624adc3a`，测试 **41 tests / 0 failures / 0 errors / 0 skipped**），未改动 `hot-debug.gradle` 或任何 `model` 参数。
- 启动前无游戏进程、28641 无监听；`status` 先行（`evidence/001-status-boot.json`、重登 `evidence/300-status-relogin-boot.json`），status 后首条 client eval 严格为 `AutoJS.background(true)`（`evidence/002-background.json`、`evidence/301-background-relogin.json`，`ok=true`、`isError=false`，diagnostics 为 background 开启提示）；全程保持 background，未调用 `AutoJS.background(false)`。
- 静音回读（`evidence/003-mute.json`、`evidence/302-mute-relogin.json`）：主音量 `0.0`、`pauseOnLostFocus=false`、`guiScale=0`、`lang=en_us`，整轮保持静音。
- 世界：用 `createFreshLevel` 新建隔离世界 `acceptance-g06-hudscale-01`（seed 20261217，Survival/Normal，单人 Dev）；未打开或改动 `New World`、`acceptance-regroup-38b` 等既有世界（`saves-before.txt` 核对）。`run/eula.txt` 全程 `eula=false`，只读核对、未接受/未修改（`evidence/eula-before.txt`）。
- HUD 行数据夹具：server 侧在新建世界生成 3 只 Tamed `EntityMaid`（Sora/Yuki/Mira，owner=Dev），经 HUD 队册 DOM 点击 Bind（`cmd0/cmd4/cmd6`）编入，client `maids=3`、`nearby=0`；非自然 gameplay 获取，仅作夹具（如实边界）。
- 协议偏差保留：`evidence/030-probe-layout.json` 为探针脚本函数声明顺序错误（`TypeError: info is not a function`），`030b-probe-layout.json` 修正后成功；`evidence/305-poll-00.json` 为重登后世界尚未注册到 server side 的即时轮询（随后 `305-poll-01/02` 成功），非产品失败。其余全部 eval 均含 `isError`/`ok`/`diagnostics`。

### 46.2 逐档缩放（normal / small / large）

设置页（TeamBookScreen tab3 Settings）6 个 HUD 选项按钮为 `cmd6..cmd11`（Mode / Size / Side / Markers / Captions / Tone）。每档在设置页用 `Document.hitTest(center)` 核验中心命中，并核验全部 6 个按钮 `hitId == id`、`hitTag == BUTTON`（`hitTestAllSixHudButtonsMatch=true`），再用 DOM `Element.click()` 切换并回读标签、config 与 HUD DOM（项目认可的 UI 控件路径，非 OS 物理鼠标）。

| 档位 | 设置按钮标签 | config.properties | `#hud` class | HUD rect（文档坐标，视口 960×540；scale 0.4444 → GUI 427×240，fb 854×480） | 名字文字高度 | 名字→状态水平间隙 |
|---|---|---|---|---|---|---|
| normal | `Size: Medium` | `SIZE=normal` | `left normal` | `14,14 → 297,133`（h=119） | 16.8 px | 8.0 px |
| small | `Size: Small` | `SIZE=small` | `left small` | `14,14 → 297,123.4`（h=109.4，无通知时；带过期通知时 b=137.8） | 14.4 px | 8.0 px |
| large | `Size: Large` | `SIZE=large` | `left large` | `14,14 → 297,147.4`（h=133.4；带字幕行时 b=167.8；带换行通知时 b=188.2） | 20.4 px | 8.0 px |

- 逐档循环：normal → DOM 点击 Size → small → 点击 Size → large；标签、config、class 与档位同步一致。`#hud` 宽度 3 档均为 283 文档像素（`width:16em` 按 ApricityUI 根 16px 计算），高度与字号随档位变化（行高 14.4/16.8/20.4 = 1.2em，对应 12/14/17px）。
- 布局校验（脚本几何断言，3 档 × 各状态 + 重登/恢复共 **19 个 HUD 快照**）：**0 处越界/重叠**——HUD 及子元素均在视口内、按 scale 映射后均在 GUI 范围；header/notice/rows/成员均在 HUD 内；成员垂直不重叠；`name` 右边界不越过 `state` 左边界（间隙 8.0）；`notice` 与 `rows` 不重叠；文字（Sora/Yuki/Mira、`Follow`、过期/附近通知、字幕行）完整可见，无截断（截图确认）。
- 动态内容：small 带过期通知（`1 waypoint expired`）、large 带附近标记换行通知（`A similar waypoint is nearby`，两行）仍在容器内不越界/不重叠。

### 46.3 逐档交互与点击/视觉一致

每档执行同一组关联控件交互：

- **Mode**：full → DOM 点击 Mode → compact：overlay 仍为 1、class 仍 `left <tier>`、`rows` 清空（只留 header），截图 `G06_hud_compact_<tier>_client.png`。
- **Mode 隐藏**：compact → 点击 Mode → hidden：关闭队册后 `overlayCount=0`、`screen=none`，截图 `G06_hud_hidden_<tier>_client.png` 中无 HUD、无标记 glyph（WaypointHud 同隐藏）。
- **Mode 恢复**：hidden → 点击 Mode → full：overlay 恢复为 1，`rows` 与 3 个成员恢复，rect 回到该档基准值（normal b=133、small b=123.4、large b=147.4）。
- **Markers**：V 键创建标记（normal/small/large 各档触发，截图 `G06_hud_marker_<tier>_client.png`）→ DOM 点击 Markers 切 `off`：config `MARKERS=off`，截图 `G06_hud_markeroff_<tier>_client.png` 中标记 glyph（如 `◆/^ 1m`）消失而 HUD 保留 → 再点击切回 `on`，config `MARKERS=on`。
- **点击命中与视觉一致**：每档 6 个设置按钮中心 `hitTest` 均返回自身 id（`cmd6..cmd11`）；点击后按钮文案与 config 同步变化（Size 标签 Medium→Small→Large，`SIZE=normal→small→large`）；HUD class、rect、文字与截图一致。
- 说明：V 键路径先用真实视角下看（XRot=50）后触发，`045-v-press` 默认视角 `no_target` 保留为历史探针；large 档触发时因附近已有标记显示换行通知，small 档期间旧标记 60 秒过期显示过期通知，均验证动态通知增行时布局正常。

### 46.4 稳定性/闪烁与重进保持（SIZE=large）

- **稳定性/闪烁**：每档基准与重登后各 5 次、间隔 0.2s 采样 HUD rect/class，**每档 5/5 完全一致**（normal b=133、small b=137.8、large b=147.4、relogin b=147.4），无跳动；全部 18 张真实截图由 `Screenshot.takeScreenshot` 写出、均 854×480 非空有效；AUI 日志 `resourceFailures=0 resourceRestarts=0`，运行日志无渲染错误/崩溃/Reported exception（仅保留既有启动噪音）。
- 重进保持：选档 large 后关闭队册确认 `screen=none`、`overlayCount=1`、class `left large`、config `SIZE=large`，拍摄 `G06_hud_scale_client.png`；`252-stop-client-large` 调用 `mc.stop()` 正常停服（日志 `Stopping!`、保存 overworld/nether/end、`All dimensions are saved`、`BUILD SUCCESSFUL in 5m 16s`，`runclient-session1.log`）。
- 重新启动客户端：`300-status-relogin-boot` → 首条 `301-background-relogin`（`AutoJS.background(true)`）→ `302-mute-relogin` → `304-open-same-world` 用 `createWorldOpenFlows().openWorld("acceptance-g06-hudscale-01", ...)` 重进同一世界；回读 `SIZE=large` 保持，HUD `overlayCount=1`、`hudCount=1`、`memberCount=3`、class `left large`、rect `14,14→297,147.4` 与退出前完全一致；team `636fd534-2460-44f2-903c-db531b3d9626`、maids=3 保持；`screen=none`，无重复 HUD/残留碰撞；截图 `G06_hud_relogin_large_client.png`（`G06_relogin_summary.json`）。

### 46.5 恢复全局设置原值与正常退出

- 重进后通过设置页 DOM 点击 Size（`Size: Large` → `Size: Medium`），config 回到 `SIZE=normal`；核对 6 项 HUD 选项标签 `Mode: Always show / Size: Medium / Side: Left / Markers: On / Captions: On / Tone: Calm`，其余值未偏离。
- 最终 HUD：class `left normal`、rect `14,14→297,133`，与测试开始 normal 基准完全一致（`G06_hud_scale_restored_client.png`、`G06_scale_measurements.json`）。
- 最终属性逐项比较 `configRestoredExactly=true`：`MARKERS=on MODE=full SIDE=left SIZE=normal SUBTITLES=on TONE=calm`（与 `evidence/hud-config-original.txt` 键值一致；注释时间戳因正常持久化更新为 10:45:15）。
- 最终 `499-stop-client-final` 正常 `mc.stop()` 退出：日志 `All dimensions are saved`、`BUILD SUCCESSFUL in 1m 15s`（`runclient.log`）；`eula.txt` 仍为 `false`，28641 关闭，既有存档未触碰。

### 46.6 证据、截图索引与诚实边界

- 证据目录 `acceptance-runs/g06-hudscale-01/`：`G06_hudscale_notes.md`、`run-notes.json`（结构化汇总）、`evidence/` 共 **206 条 eval JSON + 2 条 status JSON（合 208 个带 `label` JSON，均含 `isError`/`ok`/`diagnostics` 三字段）**，另有汇总 `G06_scale_measurements.json`/`G06_scale_measurements_partial.json`、`G06_relogin_summary.json`、`G06_hud_scale_client_shot.json`、`eula-before.txt`、`hud-config-original.txt`、`saves-before.txt`、`verifyHotDebug.log`；`scripts/` 为全部逐 eval `.js` 与 Python 驱动脚本（`mcp_util.py`、`phase_boot.py`、`phase_setup.py`、`phase_sizes.py`、`phase_relogin_boot.py`、`phase_relogin_verify.py`）；`runclient-session1.log`、`runclient.log`；**18 张 PNG**。
- 截图索引（均位于 `acceptance-runs/g06-hudscale-01/`，全部 854×480，真实截图）：
  - 矩阵指定名：`G06_hud_scale_client.png`（276660 B，SIZE=large 退出前实拍）。
  - 三档基准与状态：`G06_hud_normal_client.png`（303221 B）、`G06_hud_small_client.png`（298189 B）、`G06_hud_large_client.png`（276766 B）。
  - compact：`G06_hud_compact_normal_client.png`（302452 B）、`G06_hud_compact_small_client.png`（305518 B）、`G06_hud_compact_large_client.png`（281980 B）。
  - hidden：`G06_hud_hidden_normal_client.png`（308644 B）、`G06_hud_hidden_small_client.png`（300702 B）、`G06_hud_hidden_large_client.png`（283360 B）。
  - marker：`G06_hud_marker_normal_client.png`（295281 B）、`G06_hud_marker_small_client.png`（300114 B）、`G06_hud_marker_large_client.png`（279383 B）。
  - markeroff：`G06_hud_markeroff_normal_client.png`（301017 B）、`G06_hud_markeroff_small_client.png`（300130 B）、`G06_hud_markeroff_large_client.png`（277103 B）。
  - 重登/恢复：`G06_hud_relogin_large_client.png`（270006 B）、`G06_hud_scale_restored_client.png`（274877 B）。
  - 各图字节与 SHA-256 见 `run-notes.json` 的 `screenshots` 数组。
- **诚实边界**：
  1. 仅单人 Dev、854×480 窗口、`guiScale 0`（GUI 427×240）、`en_us`；分辨率/guiScale 矩阵与语言长文本属 G07/G08，未在本轮覆盖。
  2. 点击通过 `Document.hitTest` 中心命中 + DOM `Element.click()` 验证，**未使用 OS 物理鼠标**；H/V 键通过 `keyboardHandler.keyPress` GLFW 回调，非 OS 物理键盘。
  3. 成员使用 Sora/Yuki/Mira 短名与短通知/字幕，**未做超长玩家名/本地化文本截断压力测试**。
  4. 闪烁仅有每档 5 次 rect 稳定性采样 + 截图/日志观察，**无逐帧录像或帧级 flicker 指标**，静态截图不能完全排除瞬时闪烁。
  5. HUD 行数据由 server 侧在新世界生成的 3 只真实女仆经 UI Bind 构成夹具，非自然 gameplay 获取。
  6. 单人 `runClient` + 集成服务器，无 dedicated server；G08 整项仍待测（§45），构建产物与测试数字无变化。
- 判定与计数：G06 按原矩阵记 **通过**；A02/A07/B04/C01 仍阻塞；其余 57 项待测；A-H 全 73 唯一：**12 通过 / 57 待测 / 4 阻塞 / 0 失败**。

## 47. g05-hud-01 G05 HUD 显隐 AutoJS 部分补测归档（G05 整项仍待测，2026-12-17）

> 本节归档 `acceptance-runs/g05-hud-01/`，依据该目录 `G05_hud_visibility_notes.md`、`run-notes.json` 与 `evidence/` 原始记录。**本轮仅补充 G05 的 AutoJS 部分证据，不裁决 G05 通过、不修改矩阵状态、不新增通过项**：新建隔离世界、J 正常路径 full→compact→hidden→full、hidden 时无 HUD DOM 且 6 点 AUI hitTest/点击无命中、恢复 full 内容逐项一致、选中 hidden 后正常停服重登保持、安全非致命牛攻击时 hidden 保持、ChatScreen/TeamBookScreen 对话类界面代理下仍 hidden 均已实测；但**真实 NPC/女仆对话未验证**（mod 与测试世界不存在可安全制造的 NPC 对话系统）、**OS 物理键盘 J 未验证**（使用 `keyboardHandler.keyPress/keyRelease` 正常键绑定回调而非物理键盘输入）、危险/倒地战斗态未测。因此 **G05 整体保持待测**，A-H 全 73 唯一统计维持 **12 通过 / 57 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、F04、G06；阻塞 A02、A07、B04、C01）。本轮未改源码、代码、EULA、任何存档、矩阵或其他无关文件，未改动 `model` 参数。

### 47.1 运行环境、世界与 AutoJS 协议

- target `targets/neoforge-1.21.1`（NeoForge 1.21.1 / JDK 21，Microsoft OpenJDK 21.0.10）、Gradle 8.14.4、AutoJS 1.0.2 + Rhino 2101.2.7-build.81（无 KubeJS），端点固定 `http://127.0.0.1:28641/mcp`、`/health` ok；`JAVA_HOME=D:/program/jdk-21 ./gradlew verifyHotDebug --console=plain` exit 0、`BUILD SUCCESSFUL in 756ms`，解析 `AutoJS-neoforge-1.21.1-1.0.2.jar` 与 `rhino-2101.2.7-build.81.jar`（`evidence/verifyHotDebug.log`）；本轮未重新构建，复用既有已构建产物。
- 启动前无 Minecraft/AutoJS 客户端进程（仅既有 Gradle daemon）、28641 无 LISTEN、`run/eula.txt` 为 `eula=false`；记录 HUD 全局配置原值 `MODE=full, SIZE=normal, SIDE=left, MARKERS=on, SUBTITLES=on, TONE=calm`（`evidence/hud-config-original.txt`）与 `options.txt` 原值 `lang:en_us, soundCategory_master:0.0, pauseOnLostFocus:false, guiScale:0, fullscreen:false`；`run/saves` 原不含 `acceptance-g05-hud-01`（`evidence/saves-listing-before.txt`）。
- 只通过 `createFreshLevel` **新建隔离世界 `acceptance-g05-hud-01`**（seed 20261217，Survival / Normal，hardcore=false，allowCommands=false，单人 `Dev`）；未打开、修改或删除任何既有存档。测试团队 `c19bd017-8059-416b-a5a0-00e19c330113` 经 H 键打开队册、DOM 点击 `cmd0` 建队（players=1、maids=0）；server 侧在新世界生成 3 只 Tamed `EntityMaid` 夹具（Sora / Yuki / Mira，owner=Dev），经队册 DOM 点击 Bind 编入（maids 1→2→3、nearby 3→0），关闭队册后 overlay=1、members=3。
- 协议：`status` 先行（`evidence/001-status-boot.json` 确认 client side 可用、server side Normal 启动时未注册）；status 后首条 client eval 严格为 `AutoJS.background(true)`（`evidence/002-background.json`，`isError=false, ok=true`，diagnostics `AutoJS background debug mode on: mouse released, no screen opened, the world keeps ticking`）；进入世界后首条 client eval 同为 `AutoJS.background(true)`（`evidence/008-background-inworld.json`）。第二次启动重登：`200-status-relogin` → 首条 client eval `201-background-relogin` 严格 `AutoJS.background(true)` → 重开同一新世界后首条 client eval `206-background-inworld-relogin` 同样为 `AutoJS.background(true)`。**全程保持 background，从未调用 `AutoJS.background(false)`**；`003-mute` / `202-mute-relogin` 回读 `master=0.0, pauseOnLostFocus=false` 并全程保持静音。

### 47.2 J 正常路径 full → compact → hidden → full 与内容恢复

`mc.keyboardHandler.keyPress(window, GLFW_KEY_J, 0, GLFW_PRESS, 0)` + `GLFW_RELEASE` 走 `CommandWheel.input` 的 `HUD.consumeClick()`→`HudOptions.MODE.next()` 正常键绑定路径（非合成 `consumeClick`，但仍非 OS 物理键盘）。

| 状态 | 配置 | overlay 文档数 | 全部 AUI 文档 | `#hud` class / 文档坐标 rect | 内容 |
|---|---|---|---|---|---|
| full 基线 `101` | `MODE=full` | 1 | 2（`devtools/toast.html`, `overlays/squad_hud.html`） | `left normal` / `14,14→297,133` | `TEAM / LV.0`、`1P / 3M`、members=3：`Sora Follow` / `Yuki Follow` / `Mira Follow` |
| compact `105` | `MODE=compact` | 1 | 2 | `left normal` / `14,14→297,48.4` | 仅头部 `TEAM / LV.0`、`1P / 3M`；members=0，rows 空 |
| hidden `108`/`109` | `MODE=hidden` | 0 | 1（仅 `devtools/toast.html`） | HUD DOM 不存在 | 全文档无 `#hud/#team/#count/#rows/.member` |
| restored full `112` | `MODE=full` | 1 | 2 | `left normal` / `14,14→297,133` | 与基线逐项比较 team、team 文本、count 文本、rows 文本、member 文本/数量、hud class/rect、overlayCount **全部一致（true）** |

- 截图：`G05_hud_full_client.png`（237784 B）、`G05_hud_compact_client.png`（235443 B）、`G05_hud_hidden_client.png`（231088 B）、`G05_hud_restored_full_client.png`（233976 B）；目视确认 full 左上完整三行 Follow、compact 仅顶部条、hidden 无队伍 HUD 与方向标记、restored full 恢复三行内容。

### 47.3 hidden 无 DOM、6 点 AUI hitTest 与 mouse event ghost 验证

- `108`/`109`：`MODE=hidden`、`overlays/squad_hud.html` 文档数 0；遍历 `ApricityUI.getAllDocument()` 全部文档均无 `#hud`、`#team`、`#count`、`#rows`、`.member`（`hudDomAnywhere=false`、`hudDomCount=0`、`memberElemCount=0`）。
- 原位置 6 点验证：以 full 基线 `#hud` 内 6 个采样点（文档坐标换算 GUI 坐标，覆盖 center 及 header/rows 区域）：
  - 基线 `103`：每点在 `overlays/squad_hud.html` 上 `Document.hitTest` 命中 `DIV`（`#hud` / `#rows`，文本含 `SoraFollow` / `SoraFollowYukiFollowMiraFollow`）。
  - hidden `109`：同 6 点在任何文档均不命中 `overlays/squad_hud.html` 或任何 HUD 元素，仅 `devtools/toast.html` 返回 `BODY`（文本空）；`interceptsMouseEventsAt=false`，`MouseEvent.tiggerEvent` 的 `mousedown`/`mouseup`/`click` 返回全部 false。隐藏前后 `screen=none`。
- 边界：以上验证的是 AUI 命中/事件派发层无残留可点击 target，**未使用 OS 物理鼠标点击**；可见状态 body `pointer-events:none`，AUI dispatch 本身亦不拦截原生点击，本节不宣称 OS 物理鼠标取证。

### 47.4 hidden 非默认模式停服重登保持与重登后 J 恢复 full

- `114` J full→compact；`116` J compact→hidden（选中非默认 `MODE=hidden`，`117`/`118`：overlay=0、all=1、HUD DOM 不存在、6 点 ghost 测试无命中/false）。
- `150-stop-session1-normal` 调用 `mc.stop()` 正常停服：日志 `Stopping!`…`All dimensions are saved`、`BUILD SUCCESSFUL in 4m 10s`，无残留监听（仅 TIME_WAIT）。
- 第二次启动同一世界：`203-config-title` 与 `210` 均回读 `MODE=hidden`，其余五项仍为原值；`overlayCount=0`、全部文档仅 `devtools/toast.html` 1 个（`allCount=1`），HUD DOM 不存在（`hudDomAnywhere=false`）；`211` 同 6 点 ghost/点击命中测试无 HUD 文档/元素命中，仅 toast BODY，intercepts false、AUI dispatch 全部 false；`screen=none`；截图 `G05_hud_relogin_hidden_client.png`（337207 B），画面无 HUD/标记。
- `213` 重登后按一次 J 正常路径：hidden→full；`214` 回读 `MODE=full`、overlay=1、all=2、rect `14,14→297,133`、`TEAM / LV.0`、`1P / 3M`、3 个 members `Sora/Yuki/Mira Follow`，与第一次启动 full 基线逐项比较 9/9 true；截图 `G05_hud_relogin_full_client.png`（304578 B）与矩阵指定名 `G05_hud_visibility_client.png`（304028 B，重登后恢复 full 实拍）。

### 47.5 hidden 下安全非致命战斗不强制弹回

- hidden 状态下在新世界 server 侧生成 `setNoAi(true)` 的 `EntityType.COW`（自定义名 `G05CombatCow`，满血 10.0，位于玩家前 2.025 格），不会反击、不引入玩家死亡风险。
- client 侧转向该牛并调用 `mc.gameMode.attack(mc.player, cow)` 一次（`121b`）；server 回读 `122b`：牛 `health 10.0→9.0`（`alive=true`）、`hurtTime=0`（采样时已衰减），确认战斗命中实际发生；玩家 `health=20.0`、`alive=true`、`playerHurtTime=0`、`food=20`，无受伤/死亡，牛未被击杀。
- 战斗后 `123b`/`124b`：`MODE=hidden`、overlay=0、all=1、HUD DOM 不存在、6 点 ghost 测试仍无 HUD 命中/false、`screen=none`；截图 `G05_hud_hidden_combat_client.png`（229324 B，画面无 HUD）。
- 边界：仅验证普通近战攻击（安全目标、非致命）；未制造玩家倒地、低血量或被敌对生物攻击等危险战斗态（避免死亡风险，属未覆盖范围）。

### 47.6 对话类界面代理仍 hidden（真实 NPC/女仆对话未测）

- 本 mod 与测试世界不存在可安全制造的 NPC 对话系统（源码与运行均无对话机制；未添加 NPC 或对话 mod）；因此**真实 NPC/女仆对话状态未验证，是 G05 保持待测的缺口**。
- 以可安全制造的最接近界面代理验证 hidden 不弹回 full：`130b` H 键打开 `TeamBookScreen`（`screen=TeamBookScreen`，config `MODE=hidden`，overlay=0）；`132b` 关闭后 `133b`：`screen=none`、`MODE=hidden`、overlay=0、HUD DOM 不存在。`134b` `mc.setScreen(new ChatScreen(""))` 打开原版聊天界面（`screen=ChatScreen`，config `MODE=hidden`，overlay=0，HUD DOM 无）；`136b` 截图 `G05_hud_hidden_chatscreen_client.png`（226561 B）；`137b` 关闭后 `138b`/`139b`：`screen=none`、`MODE=hidden`、overlay=0、HUD DOM 不存在，6 点 ghost 命中测试无 HUD/全部 false。
- 结论仅限代理：**ChatScreen/TeamBookScreen 开关前后仍 hidden，不代称真实对话验证通过**。

### 47.7 设置恢复、EULA、退出清理与截图/JSON/eval/脚本清单

- 退出前 `220` 回读 HUD 配置 `MODE=full, SIZE=normal, SIDE=left, MARKERS=on, SUBTITLES=on, TONE=calm`，与 `evidence/hud-config-original.txt` 逐键完全一致（`configRestoredExactly=true`；`hud-config-after.txt` 注释时间戳因正常持久化更新，属性值一致）。`221b` 选项回读 `master=0.0, pauseOnLostFocus=false, lang=en_us, guiScale=0, fullscreen=false, hideGui=false`，与 `options.txt` 磁盘一致。玩家最终 `health=20.0, alive=true, food=20, screen=none`。
- `250-stop-session2-final` 正常 `mc.stop()`：日志 `All dimensions are saved`、`BUILD SUCCESSFUL in 52s`；端口 28641 无 LISTEN，无客户端 Java 进程残留（仅既有 Gradle daemon）。`run/eula.txt` 全程 `eula=false`，sha256 前后均为 `6d979ea41b639501cf7ce48accd113862aeaa0ef8b29730eb9aac83699b71f08`（11 B，mtime 未变），未修改、未代接受、未出现 EULA 界面。`run/saves` 新增且仅新增 `acceptance-g05-hud-01`（`evidence/saves-listing-after.txt`），既有存档目录与时间戳未变，从未打开或操作。
- **截图（9 张，均位于 `acceptance-runs/g05-hud-01/`，854×480）**：矩阵指定名 `G05_hud_visibility_client.png`（304028 B，sha256 `dd6007a5…`）；`G05_hud_full_client.png`（237784 B）、`G05_hud_compact_client.png`（235443 B）、`G05_hud_hidden_client.png`（231088 B）、`G05_hud_restored_full_client.png`（233976 B）、`G05_hud_hidden_combat_client.png`（229324 B）、`G05_hud_hidden_chatscreen_client.png`（226561 B）、`G05_hud_relogin_hidden_client.png`（337207 B）、`G05_hud_relogin_full_client.png`（304578 B）；完整字节与 sha256 见 `run-notes.json` 的 `screenshots`。
- **JSON/eval 清单**：`evidence/` 共 **89 个带编号 JSON = 87 条 eval + 2 条 status（`001-status-boot.json`、`200-status-relogin.json`）**，全部含 `isError` / `ok` / `diagnostics` 三字段（`missing fields: []`）；87 条 eval 中 83 条 `isError=false, ok=true`，**4 条脚本探针错误原样保留**（非产品失败）：
  1. `005-saves-before`：未定义 `java` 全局 → `ReferenceError: "java" is not defined`；`005b-saves-before` 改 `Java.loadClass` 成功。
  2. `120-combat-spawn`：Rhino 不接受 Java `10.0F` 浮点后缀 → 语法错误；重试 `120b`。
  3. `120b-combat-spawn`：`new Cow(lvl)` 构造器不存在 → `EvaluatorException`；`120c-combat-spawn` 改 `EntityType.COW.create(lvl)` 成功（牛正常生成并完成战斗验证）。
  4. `142b-eula-readonly`：`new java.lang.String(byte[])` 构造器歧义 → `EvaluatorException`；未重试，改由宿主机只读 sha256/mtime 校验 EULA 前后一致，并归档 `eula-before.txt` / `eula-after.txt` / `host-after-sha256.txt`。
  - 另含 2 个汇总 JSON `evidence/phase_combat_summary.json`、`evidence/phase_relogin_summary.json`（非 eval）；`phase_hud.py` 在 `120-combat-spawn` 失败处终止，故 `101–118` 未生成 `phase_hud_summary.json`，原始编号证据完整；其余文本证据：`hud-config-original.txt`、`hud-config-before-relogin.txt`、`hud-config-after.txt`、`saves-listing-before.txt`、`saves-listing-between.txt`、`saves-listing-after.txt`、`verifyHotDebug.log`、`phase_boot.out`、`phase_hud.out`、`phase_combat.out`、`phase_relogin.out`。
- **脚本/日志清单**：`scripts/` 含 87 条逐 eval `.js` 脚本（编号与 `evidence/` 对应，如 `002-background.js`、`101-full-baseline.js`、`109-hidden-ghost-test.js`、`120c-combat-spawn.js`、`121b-combat-client-attack.js`、`134b-dialogue-open-chat.js`、`211-relogin-hidden-ghost.js`、`216-G05-hud-visibility-png.js`、`250-stop-session2-final.js`）及驱动 `mcp_util.py`、`phase_boot.py`、`phase_hud.py`、`phase_combat.py`、`phase_relogin.py`（另有 `__pycache__/`）；归档 `G05_hud_visibility_notes.md`、`run-notes.json`、`runclient-session1.log`、`runclient.log`。

### 47.8 判定与计数

- **G05 整体仍待测（不记通过、不新增通过项）**：已验证子项包括 J 正常路径 full→compact→hidden→full 与配置/overlay 一致、hidden 无 HUD DOM、原位置 6 点 AUI 无 ghost/点击目标（非 OS 物理鼠标）、恢复 full 内容逐项一致、hidden 非默认停服重登保持、安全非致命牛攻击时 hidden 保持、ChatScreen/TeamBookScreen 代理仍 hidden、EULA 未接受、HUD 配置与选项恢复原值；**缺失项为真实 NPC/女仆对话未测、OS 物理键盘 J 未测，以及危险/倒地战斗态等未覆盖**。
- 本节归档时（C06 通过前历史值）矩阵与全局统计不变：A-H 全 73 唯一，**12 通过 / 57 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、F04、G06；阻塞 A02、A07、B04、C01）；G05 整项仍待测；后续 C06 通过见 §48，当前统计以 §48 为准。

## 48. c06-edge-01 / c06-feedback-01 C06 边界反馈与地图补测通过归档（2026-12-17）

> 本节归档 `acceptance-runs/c06-edge-01/`（`C06_edge_notes.md`，修复前补测与地图/重进/超远诊断）与 `acceptance-runs/c06-feedback-01/`（`C06_feedback_notes.md`，反馈修复后回归），依据目录内原始 JSON、PNG、日志及盘上构建/测试产物。主代理裁决：**C06 按原矩阵记通过**；A-H 全 73 唯一统计更新为 **13 通过 / 56 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、C06、F04、G06；阻塞 A02、A07、B04、C01）。§30 的 bounds-19 记录改为前态历史；§47 的 G05 仍待测、其结论不改。

### 48.1 前态与修复前缺口

- §30（bounds-19，2026-12-15）为前态：当时仅以公开 `Markers.add` 验证边界内/外/未加载业务码，缺超远坐标、模组 UI 越界提示、地图不越界/稳定性与有效标记重进一致性，C06 当时待测。
- `c06-edge-01`（2026-12-17，新隔离世界 `acceptance-c06-edge-01`，两轮会话）修复前实测：真实 GLFW V 键与 `TeamWire.send("mark", null, "")` 指向已加载的临时边界外石块均返回 `no_target`、标记 count/ids 不变（未钳制），Squad HUD 仅显示通用 `No eligible target`（截图 `C06_notice_outside_attempt.png` 320143 B、`C06_notice_outside_teamwire.png` 320930 B）；源码审计确认真实 `mark` 路径到不了 `out_of_bounds` 分支，`out_of_bounds` 仅由公开 `Markers.add`/`addPoint` 返回且不经反馈通道，故“越界拒绝并提示”缺明确越界提示。

### 48.2 服务端修复、单元测试与构建产物

- 修复范围仅服务端：修改 `targets/neoforge-1.21.1/src/main/java/com/merrysnow/tacticalteam/server/Markers.java`（新增 `MarkersPickRules.pickFailure(hasHit, loaded, validPoint, distanceSqr)` 并接入 `pick`）及新增 `targets/neoforge-1.21.1/src/test/java/com/merrysnow/tacticalteam/server/MarkersPickTest.java`；未改 UI 文案、EULA、矩阵或其他存档。规则：`!hasHit || !loaded` → `no_target`；`!validPoint` → `out_of_bounds`；`distanceSqr > 32²` → `no_target`；否则通过（返回 null）。
- `MarkersPickTest` 5 用例：`inBoundsTargetIsAccepted`、`loadedOutOfBoundsHitReportsOutOfBounds`、`plainRayMissReportsNoTarget`、`unloadedRayDoesNotReportOutOfBounds`、`pureReachOverflowStillReportsNoTarget`，全通过。
- 构建/单测核对：服务端修复子代理报告标准 `clean build verifyHotDebug` 成功；`c06-feedback-01` 目录未归档 clean build 控制台日志（仅 `evidence/verifyHotDebug.log` 记录启动前 `verifyHotDebug` `BUILD SUCCESSFUL in 827ms`，解析 AutoJS 1.0.2 + Rhino 2101.2.7-build.81）。盘上产物核对：`targets/neoforge-1.21.1/build/test-results/test/` 5 个 XML 时间戳 `2026-12-17T03:45:11Z`，**合计 46 tests / 0 failures / 0 errors / 0 skipped**（TacticalTeamCommonTest 1、FormationTest 11、RescueTimerTest 10、RosterTest 19、MarkersPickTest 5）；`build/libs/` 时间 2026-12-17 11:45，主 jar **217282 B**、SHA-256 `48a357f8bf27f14de11c9b4029f181cd45ce7fc661040ccf1eb1bd4a254f66fe`、89 条目，sources jar 88050 B、SHA-256 `e155070a30c72a28b2e593719f5661d6f8b44731a1384a99137712fc78204697`；jar 内无 AutoJS/Rhino/KubeJS/jarjar 条目。`c06-feedback-01` 回归前后 `Markers.java` SHA-256 `cecbe70d...` 未变。

### 48.3 真实 AutoJS 两次运行、新世界与协议

- `c06-edge-01`：仅新建隔离世界 `acceptance-c06-edge-01`（seed 20261217，Survival/Normal，单人 Dev），两轮会话（初验与正常停服重登）均先 `status`、首条 client eval 与进世界后首条 client eval 均为 `AutoJS.background(true)`，全程未调用 `background(false)`、主音量 0.0；`verifyHotDebug` `BUILD SUCCESSFUL in 810ms`；两轮正常 `mc.stop()` 保存（`All dimensions are saved`，`BUILD SUCCESSFUL in 9m 57s` / `43s`）；`saves` 仅新增该世界；EULA/options 哈希前后相同。`evidence/` 185 个 JSON（含编号 eval/status 与汇总辅助文件；2 条脚本探针错误原样保留），根目录 8 张 PNG。
- `c06-feedback-01`：仅新建隔离世界 `acceptance-c06-feedback-01`（seed 20261217，Survival/Normal，单人 Dev，team `dcda33d6-e696-4c58-aa3a-eb695568155e`）；`saves-listing-before/after.txt` 仅新增该世界；`run/eula.txt` 始终 `eula=false`（SHA-256 `6d979ea4...` 前后相同，未接受/未修改）。启动后先 `status`（`001-status-boot`），随后首条 client eval 即 `AutoJS.background(true)`（`002-background`），进世界后首条 client eval 同样 `AutoJS.background(true)`（`006-background-inworld`）；全程后台、未调用 `background(false)`；静音回读 `master=0.0, pauseOnLostFocus=false`（`003-mute-readback` `changed:[]`）。`evidence/` 共 329 个文件、**320 个 JSON**（318 个含 `isError/ok/diagnostics` = 316 条 eval + 2 条 status，另 2 个 fixture 辅助 JSON）；3 条 `isError=true` 均为脚本探针写法错误（`037-client-state-inspect`、`333/333b-client-options-methods`）原样保留，非产品异常。`799-stop` 正常 `mc.stop()` 保存退出（`All dimensions are saved`，`BUILD SUCCESSFUL in 22m 15s`），端口 28641 停止监听。

### 48.4 英文越界提示回归（`c06-feedback-01`）

- 临时边界（`017`/`018`）：center `(4.5,-7.5)`、size `48.0`，minX `-19.5` / maxX `28.5` / minZ `-31.5` / maxZ `16.5`，server/client 一致；fixture 边界内 `(-4,69,-12)` Stone、边界外已加载 `(-24,72,-8)` Stone（中心 `(-23.5,72.5,-7.5)`，射线长 28.268 ≤ 32，`inBorder=false`、`hasChunkAt=true`、chunk `[-2,-1]`，无遮挡）。
- 真实 V 键边界内建基准标记：client/server count=1，id `48a02e62-2ab5-4099-be06-f6695d86af5d`（`605/606`）。
- 真实 V 键指向边界外已加载石块（`607-612`）：client `seq=15/result=out_of_bounds/action=mark/count=1`，ids 与基准一致；server count=1、ids 不变（未钳制、无新标记）；Squad HUD `#notice="Outside world bounds"`；截图 `C06_feedback_out_of_bounds_en_HUD.png`（364621 B，854×480）。
- TeamWire `TeamWire.send("mark", null, "")` 同一越界瞄准（`613-617`）：client `seq=16/result=out_of_bounds/action=mark/count=1`、ids 不变；server count=1、ids 不变；HUD `Outside world bounds`；截图 `C06_feedback_out_of_bounds_en_teamwire.png`（366633 B）。

### 48.5 中文越界提示回归（`c06-feedback-01`）

- 切换 `zh_cn` 并等待资源重载完成（`overlay==null`、client tick 前进、HUD 文本 `归队 / LV.0`、`1 人 · 0 女仆`，`101-102`）；真实 V 键边界内基准标记 `seq=7/ok/mark`，count=1，id `a51ed68f-5687-49c0-9bd6-289d99fea892`（`106-108`）。
- 真实 V 键指向边界外已加载石块（`109-115`）：client `seq=8/result=out_of_bounds/action=mark/count=1`，ids 不变；server count=1、ids 不变；Squad HUD `#notice="位置超出世界边界"`（精确匹配 `noticeIsZh=true`）；截图 `C06_feedback_out_of_bounds_zh_HUD.png`（365705 B）。随后恢复 `en_us` 并等待重载完成（`116-117`）。

### 48.6 普通无目标与未加载射线（`c06-feedback-01`）

- 普通空中 `no_target`（`201-212`）：基准标记 `a51ed68f...` 保持；瞄准正上方（`yRot=0, xRot=-90`），server 扫描 48 格无遮挡（`blockedCount=0`）；真实 V 键 client `seq=10/result=no_target/action=mark/count=1`，ids 不变；server count=1、ids 不变；HUD `#notice="No eligible target"`；截图 `C06_feedback_no_target_en_HUD.png`（298630 B）。
- 未加载射线不强制加载（`505-533`）：client `renderDistance=2` + `broadcastOptions()`、server `viewDistance=2`/`simulationDistance=2`，实际加载 9×9 区块（半径约 64 格，`loadedChunks=961`）；以游戏内 spyglass 正常射程 96 格向左上，射线第一次进入未加载区块在 93.5 格（终点 chunk `[0,4]` block `[4,130,66]`，`hasChunkAt=false/chunkNow=false`）；真实 V 键（保持使用望远镜）client `seq=13/result=no_target/action=mark/count=1`、ids 不变；server count=1、ids 不变；HUD `No eligible target`；远 chunk 仍 `hasChunkAt=false`、`chunkNow=false`，`loadedChunks 961→961`（无强制加载、无崩溃），`status` 仍 `isError=false/ok=true`；截图 `C06_feedback_unloaded_no_target_en_HUD.png`（55795 B）。随后停止使用并恢复主手空气。

### 48.7 地图边缘与重进一致性（`c06-edge-01`）

- 地图边缘创建：新世界临时边界内四方向真实 GLFW V 键均 `ok`，east `9ce459af...` / west `fe889b50...` / north `0e9951f0...` / south `a9f068a2...`，client/server count 1→4、id/坐标一致（`202-217`）。
- 地图 DOM（`220`/`221`）：`Field map` `Waypoints / X · Y · Z 4 / 16`、rowCount=5、pinCount=5（origin `+` + 4 编号 pin），全部 pin rect 在 chart rect 内（`pinsAllInChart=true`），截图 `C06_mark_map_edge_client.png`（73662 B）；真实地图 Remove 按钮 DOM 点击（`226-229`）：client `seq=16/ok/unmark/count=3`，server 4→3 且被删 id 不在列表，地图 `3/16`、rowCount=4、pinCount=4、`allInChart=true`，截图 `C06_map_edge_after_remove_client.png`（71051 B）。
- 稳定性采样（`222`/`224`）：两次 DOM pinCount/rowCount/style 一致，三张截图（含 `C06_map_edge_poll1_client.png` 72977 B、`C06_map_edge_poll2_client.png` 73390 B）地图 chart 区域像素差 0；仅为采样稳定证据，无帧级闪烁插桩。
- 正常停服重进（两轮）：停机前 4 个未过期有效标记（id/pos/until `9ce459af...` 12018、`0e9951f0...` 12042、`a9f068a2...` 12053、`b16e42a5...` 12130，`247`）正常停服；重登后 server/client 4 个 id/坐标/until/state=`active` 完全一致（`307`/`308`、tick 10944→11024），地图 `4/16`、4 行、5 pin 均在框内（`311`），截图 `C06_mark_map_edge_relogin_client.png`（81499 B）；清理后标记 0、fixture 恢复 Air。

### 48.8 恢复、清理与存档/EULA

- `c06-feedback-01`：最终 `702`/`703` 回读 WorldBorder center `(0,0)`、size `59999968.0`、min/max ±`29999984.0`、lerp 0；fixture `(-4,69,-12)`、`(-24,72,-8)` 均 Stone→Air（`701/702`）；client renderDistance/simulationDistance 12、server view/sim 12、loadedChunks 2601；`lang=en_us`、`master=0.0`、`pauseOnLostFocus=false`、`guiScale=0`、`fullscreen=false`；`options.txt` SHA-256 `21901793...` 前后相同，`run/config/tacticalteam-hud.properties` 前后相同（MARKERS=on、MODE=full、SIDE=left、SIZE=normal、SUBTITLES=on、TONE=calm），EULA `eula=false` 哈希不变，未触碰既有存档；`799-stop` 正常停服，最终 markCount=0。
- `c06-edge-01`：临时 border 恢复原值 center `(0,0)`/size `59999968.0`，5 个新世界 fixture 恢复 Air；`315`/`316` marks=0、view/sim 12、options/EULA 哈希不改；两轮正常保存退出，既有存档未打开/修改。

### 48.9 限制与诚实边界

- **非物理输入**：V 键通过 GLFW `keyboardHandler` 回调/合成按键触发，TeamWire `mark`、地图 Remove 与建队为脚本/DOM click，非 OS 物理键盘/鼠标；仅单人 Dev + 集成服务器，无真实第二玩家/P2、无 dedicated server、非干净安装。
- **公开 API 超远诊断**：超远坐标无真实 UI 输入入口，`c06-edge-01` 用公开 `Markers.add`（`+30000000`/`-30000000`/`100000,106,100000`/`1e12`/`y=100000`/NaN/Infinity）实测：边界外/超高 `out_of_bounds`、边界内极远未加载 `unloaded`、NaN/Inf `invalid_position`，count 0→0、ids 不变、loadedChunks 2601→2601、无强制加载/钳制/崩溃；该项仅为公开 API 诊断，不是真实 UI 输入验证，也不产生模组 UI 提示。
- **无逐帧闪烁仪器**：地图/标记稳定性仅有 DOM 采样与 3 张截图 chart 区域像素差 0，未做逐帧像素/布局插桩，不能宣称已证明“帧级不闪烁”；水平图框极端边界（5/615 px）未饱和（受 reach 限制 pin 仅到 231/386 px），垂直上下缘与四方向已覆盖。
- 其他异常保留：`c06-edge-01` 两条脚本探针错误（`090`、`125`）与无效旧探针截图 `C06_map_edge_4dirs_client.png` 原样保留；`c06-feedback-01` 早期 ListTag 类型误读、中文重载未等等探针问题及 3 条 `isError=true` 已保留并以后续修正证据为准；未加载测试准备期间 Dev 曾在新隔离世界 `acceptance-c06-feedback-01` 高处坠落/溺水死亡并 `respawn()`（同 UUID、队伍保留），最终 health=20、alive，未触碰任何既有存档。
- 未复测 P2/专服/干净安装；本轮文档仅归档，未改源码/UI 文案/EULA/其他存档/矩阵。

### 48.10 证据文件清单

- `acceptance-runs/c06-edge-01/`：`C06_edge_notes.md`、`run-notes.json`；根目录 8 张 PNG（主地图 `C06_mark_map_edge_client.png` 73662 B、重登 `C06_mark_map_edge_relogin_client.png` 81499 B、`C06_map_edge_poll1_client.png` 72977 B、`C06_map_edge_poll2_client.png` 73390 B、`C06_map_edge_after_remove_client.png` 71051 B、`C06_notice_outside_attempt.png` 320143 B、`C06_notice_outside_teamwire.png` 320930 B、无效旧探针 `C06_map_edge_4dirs_client.png`）；`evidence/` 193 个文件（185 个 JSON + 两轮 `runclient-session*.log`、`verifyHotDebug.log`、前后哈希/存档清单、`session1-summary.json`、`relogin-consistency.json`、`map-stability-summary.json` 等）；`scripts/` 全部执行脚本与驱动。
- `acceptance-runs/c06-feedback-01/`：`C06_feedback_notes.md`；5 张 854×480 PNG（`C06_feedback_out_of_bounds_en_HUD.png` 364621 B、`C06_feedback_out_of_bounds_en_teamwire.png` 366633 B、`C06_feedback_out_of_bounds_zh_HUD.png` 365705 B、`C06_feedback_no_target_en_HUD.png` 298630 B、`C06_feedback_unloaded_no_target_en_HUD.png` 55795 B）；`evidence/` 329 个文件含 320 个 JSON（316 eval + 2 status + 2 fixture 辅助）、`verifyHotDebug.log`、`runclient-session.log`、`latest.log`、`baseline-sha256.txt`/`final-sha256.txt`、`saves-listing-before/after.txt`、`options-before.txt`、`hud-properties-before.txt`、`fixtures*.json`；`scripts/` 含逐 eval `.js`、`mcp_util.py`、`phase_boot.py`、`phase_core.py`、`phase_markers.py`、`phase_zh.py`、`phase_zh2.py`、`phase_air.py`、`phase_unloaded*.py`、`phase_out_clean.py`、`phase_finalize.py`。
- 构建/单测：`targets/neoforge-1.21.1/build/test-results/test/TEST-com.merrysnow.tacticalteam.server.MarkersPickTest.xml` 及同目录其他 4 个 XML（46 tests）；`targets/neoforge-1.21.1/build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar`（217282 B）。

### 48.11 判定与计数

- **C06 按原矩阵记通过**：边界内创建、已加载越界拒绝并明确提示（中英文）、普通空中 `no_target`、未加载射线 `no_target` 且不强制加载/不崩溃、标记 count/ids 不变不钳制、地图 4 方向不越界与删除状态、带有效标记正常停服重进一致、边界/fixture/选项/HUD/EULA/存档恢复与正常退出均满足；限制见 48.9，换取的主证据为 `c06-edge-01` 与 `c06-feedback-01`。
- 全局统计：A-H 全 73 唯一，**13 通过 / 56 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、C06、F04、G06；阻塞 A02、A07、B04、C01）；G05 仍待测（§47）；本节为 C06 通过归档，当前指针见 §51（`c01-point-01` C01 单人子场景归档，C01 仍阻塞，计数不变；§50 为 `c03-resource-01` C03 单人子场景归档，C03 仍待测；§49 为 C02 单人子场景归档）。

## 49. c02-entity-01 C02 单人实体标记子场景归档（未完整通过，C02 仍待测）（2026-12-17）

> 本节归档 `acceptance-runs/c02-entity-01/`（`C02_entity_notes.md`、`evidence/`、`scripts/` 与 7 张 PNG），依据目录内原始 JSON、PNG 与日志。主代理裁决：**本目录仅提供 C02 单人子场景证据，不宣称 C02 通过；C02 按原矩阵保持待测**；A-H 全 73 唯一统计保持 **13 通过 / 56 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、C06、F04、G06；阻塞 A02、A07、B04、C01）。报告当前以 §51 为准（`c01-point-01` 为 C01 单人子场景归档、C01 仍阻塞；§50 的 `c03-resource-01` 为 C03 单人子场景归档、C03 仍待测），本节保留为 C02 单人子场景归档（C02 仍待测），§48 保留为 C06 通过归档，此前章节为历史。

### 49.1 原矩阵与前置缺口

- `docs/ACCEPTANCE.md:390-398` 原 C02 要求：前置 T1 有 **2 名玩家**；对实体创建标记、让实体移动、击杀或卸载、server 回读；期望标记绑定实体 UUID 并随移动、实体死亡后标记移除、实体卸载保留并在重新加载后按 UUID 恢复、**不串到同类型其他实体**、**重进一致**。
- 本次为**单人 Dev + 集成服务器**（仅 1 名真实玩家，`players=1`/`maids=0`），无真实第二玩家/P2、无共享标记跨玩家可见性/删除同步证据；T1 的 2 名玩家前置**未满足**。
- **明确未覆盖**：真实 P2/多人可见与共享删除；实体所在区块卸载后 `suspended` 并在重载后按 UUID 恢复（本次未做，历史 `chunk-16` 独立记录不并入本节）；本次新世界的**退出重进一致性**（仅正常停服保存退出，无重进回读）；自然 AI 行走与自然战斗击杀（移动用 `/tp`、击杀用 `/kill` 命令）；实体为 `/summon ... NoAI:1b,PersistenceRequired:1b` fixture（非自然生成且有 NoAI）；V 键为 GLFW `keyboardHandler.keyPress` press/release 回调（走真实 `KeyMapping`/`CommandWheel` 消费路径，但非 OS 物理键盘）；队伍由真实 H 键开队册后 DOM `click()` 创建。
- 另：击杀/移除路径为静默删除，不产生单独“过期通知”；原矩阵仅要求“实体死亡后标记移除”，不要求删除提示，且 `expiry`/notice 仅对 TTL 到期（C04 范畴）；第一轮标记自然 TTL 过期属 C04 机制、非 C02 目标。

### 49.2 运行环境、协议与静态边界

- `targets/neoforge-1.21.1`（NeoForge 1.21.1 / MC 1.21.1、JDK 21）；AutoJS 1.0.2 + Rhino 2101.2.7-build.81（无 KubeJS，`debug_kubejs=` 空）；启动前 `verifyHotDebug` → `BUILD SUCCESSFUL in 791ms`（`evidence/verifyHotDebug.log`），未改代码/构建产物。
- 端点固定回环 `http://127.0.0.1:28641`（`config/autojs.json` `bindAddress=127.0.0.1`、`port=28641`，与基线 hash 一致）；启动前 `/health` 无监听，启动后 health `ok`；`status` 先行（`001-status-boot`、`233-status-before-stop` 均 `isError=false/ok=true`）。
- 协议合规：`status` 后**首条 client eval** 为 `AutoJS.background(true)`（`002-background`），进入世界后首条 client eval 再次 `AutoJS.background(true)`（`006-background-inworld`），均 `isError=false/ok=true`、diagnostics 报 background 开启；全程 background，未调用 `background(false)`。
- 静音：`003-mute-readback` 回读 `master=0.0`、`pauseOnLostFocus=false`、`guiScale=0`、`lang=en_us`（`changed=[]`）；最终 `231-final-client-state` 仍 `master=0.0`、`pause=false`、`renderDistance=12`、`simulationDistance=12`、`lang=en_us`、`guiScale=0`。
- 新隔离世界：仅新建 `acceptance-c02-entity-01`（`createFreshLevel`，seed `20261217`，Survival/Normal/allowCommands true）；`saves-listing-before.txt` → `after.txt` 仅新增该世界，未打开/修改既有存档。
- EULA：`run/eula.txt` 内容 `false`，SHA-256 基线 `6d979ea4…` 终态不变，未接受、未修改；`options.txt`（`21901793…`）、`config/tacticalteam-hud.properties`（`57caa5a7…`）与 6 个相关源码文件 SHA-256 前后一致（`baseline-sha256.txt`/`final-sha256.txt` diff 为空）。
- 正常停服：`234-stop` 调 `mc.stop()`，日志 `Stopping!` → `Dev left the game` → `Saving chunks for level 'ServerLevel[acceptance-c02-entity-01]'` → `All dimensions are saved`，`BUILD SUCCESSFUL in 6m 4s`，退出码 0；28641 无 LISTEN。客户端唯一 ERROR 为既有环境噪音 `Apricity external debugger 127.0.0.1:25321 BindException`，无 C02 相关异常。
- Eval/status 归档：`evidence/` **72 条 eval/status JSON**（70 条 eval `001`–`234` 编号内 + 2 条 status `001-status-boot`/`233-status-before-stop`；连同 `verifyHotDebug.log`、`runclient.log`、哈希/存档清单、`sequence-summary.json` 等共 78 个 JSON，其中 6 个为辅助文件）；全 72 条均含 `isError`/`ok`/`diagnostics`，审计 `isError=true` **0 条**、`ok=false` **0 条**。第一轮脚本/等待超 1200 tick 使首标记 `1d09c055...`（until 3925）自然 TTL 过期，属 C04 机制，非脚本/模组异常。

### 49.3 测试实体与真实 V 键绑定（第一轮）

- 玩家 `Dev`（`380df991-f603-344c-a090-369bad2a924a`），`/summon minecraft:cow ... {Tags:["c02a"], NoAI:1b, PersistenceRequired:1b}` 生成 Cow A `58e2fbf7-7270-48f9-a52e-7f6bcd219b61` 初始 `(-10.5,64,0.5)`、`c02b` Cow B `953185ba-5bd7-4934-914d-66193f917a25` 初始 `(-8.5,64,-1.5)`；两只均 NoAI、测试 fixture，附近水平相距 4.3 格；48 格查询域外另有 4 只自然 Cow（距约 37–45 格）未参与。
- 首次真实 V 键（`104-v-press-cowA`，GLFW `keyboardHandler.keyPress(w, GLFW_KEY_V, 0, PRESS/RELEASE, 0)`；瞄准回读 `103`：`type=entity`、`minecraft:cow`、`lineOfSight=true`、`distance=4.47`）：
  - client（`105`）`seq=2/result=ok/action=mark/count=1`，mark `1d09c055-0525-443c-bdff-d4e419d475dd`、`kind=entity`、`name=Cow`、`entityUuid=58e2fbf7-…`（Cow A）、`pos=(-10.5,64.69999998807907,0.5)`、`until=3925`、`state=active`、`same=true`。
  - server（`106`）`pointsCount=1`、`describe` 同 id/kind/`entityUuid`/`state=active`/坐标/until，`expiredAt` 不存在。
  - 截图 `C02_mark_entity_client.png`（279387 B）可见 Cow A 上方 `◆ 5m` 路标；Field map `1 / 16`、`Cow -10 · 65 · 1`、pin 1、`Assign/Remove`（`112`，截图 `C02_map_marker_initial_client.png` 61132 B）。

### 49.4 移动更新与同类不串（第一轮部分 + 第二轮完整序列）

- 第一轮 `/tp @e[type=minecraft:cow,x=-10.5,y=64,z=0.5,distance=..1.5] -13.5 64 0.5` 移 Cow A 至 A2：`122-client-after-moveA`（until 3925 内）仍同一 `id=1d09c055...`/`kind=entity`/`entityUuid=58e2fbf7...`/`until=3925`/`state=active`，位置更新为 `(-13.5,64.69999998807907,0.5)`；随后因真实等待超过 1200 tick，该标记于 `until=3925` 自然 TTL 过期（`123`：server `points=0/describe=[]`、`expiredAt=3925/expired=1/expiredId=1d09c055...`；`127/128` 移动 Cow B 后仍 0）。截图 `C02_entity_moved_client.png`（260246 B）拍摄于过期后，无路标，**仅作失败/过期现场保留，不作移动证据**。
- 第二轮新标记（Cow A 位于 A2 `(-13.5,64,0.5)`，Cow B 位于 B2 `(-8.5,64,-4.5)`）：`AutoJS.look(24)` 命中 Cow A（`distance=7.28`、`lineOfSight=true`），真实 V 键（`202-v-press-fresh`）：
  - client（`203`）`seq=3/ok/mark/count=1`，mark `0ac35e13-9565-43b5-bfe1-35aa3dd5d8ef`、`kind=entity`、`name=Cow`、`entityUuid=58e2fbf7-…`（A）、`pos=(-13.5,64.69999998807907,0.5)`、`until=6505`、`state=active`；server（`204`）同 id/UUID/位置/until/active；`expiredAt=3925/expired=1` 为第一轮自然过期残留。截图 `C02_mark_entity_baseline2_client.png`（266163 B）显示 `◆ 7m`。
  - `/tp` 移 Cow A 回 `(-10.5,64,0.5)`（`206`）：client（`207`）/server（`208`）仍**同一 id/kind/`entityUuid`（A）/until=6505/`state=active`**，位置更新为 **`(-10.5,64.69999998807907,0.5)`**；`209` 重新瞄准命中 A（`distance=4.47`、`lineOfSight=true`）；截图 `C02_entity_moved_rerun_client.png`（288991 B）显示 `◆ 5m` 与 chat `Teleported Cow to -10.5, 64.0, 0.5`。
  - `/tp` 移附近同类 Cow B 回 `(-8.5,64,-1.5)`（`211`）：client（`212`）/server（`213`）标记仍为**唯一** `0ac35e13...`，`entityUuid=58e2fbf7…`（A），`until=6505`，坐标仍为 `(-10.5,64.69999998807907,0.5)`；Cow B 在 `(-8.5,64,-1.5)` `alive=true/health=10.0` 且无任何指向 B 的标记，`count=1`；移动 B 不更新/不串到 B。

### 49.5 击杀移除、地图同步与过期字段不增长

- `/kill @e[type=minecraft:cow,x=-10.5,y=64,z=0.5,distance=..1.5]`（`214-kill-cowA`）击杀 Cow A：
  - 击杀前（`expiry-fields-before-after-kill.json` before）：client/server 均 `hasExpiredAt=true`、`expiredAt=3925`、`expired=1`、`expiredId=1d09c055...`（第一轮 TTL 残留，非本次标记 `0ac35e13...`）。
  - 击杀后约 13 tick（`215-client-after-kill`/`216-server-after-kill`）：server `pointsCount=0/points=[]/describe=[]`，client `count=0/marks=[]`；Cow A `alive=false/health=0.0/removed=false`（已满足 `isAlive()==false` 使 `MarkerStore.refreshEntity` 返回 REMOVED），Cow B `alive=true/health=10.0/removed=false/pos=(-8.5,64,-1.5)`。
  - **删除无单独“过期通知”**：`expiredAt/expired/expiredId` 击杀前后**完全相同**（仍 `3925/1/1d09c055...`），未把 `0ac35e13...` 写入 expired；client/server `notice=""`，无 “waypoint expired/removed” 提示；client `state.result` 仍为上次 `ok/mark`（seq=3），队册底部 `Waypoint shared` 为 seq=3 创建反馈，非删除通知。按原矩阵“实体死亡后标记移除”为满足，原矩阵不要求独立删除提示。
  - 稳态（`220-client-post-kill-steady`/`221-server-post-kill-steady`）：server `pointsCount=0/describe=[]`，Cow A 已从世界实体列表消失（仅剩 Cow B `953185ba...` `alive=true/health=10.0`）；client `count=0/marks=[]/notice=""`，`expiredAt=3925/expired=1` 仍未变。`222` 瞄准 Cow B 后截图 `C02_entity_removed_client.png`（353358 B）仅见 Cow B 与 A 掉落生牛肉、无路标；Field map（`226`）`0 / 16`、无 Cow 行、`Press V in the world to share a point`，截图 `C02_map_marker_removed_client.png`（74373 B）；关闭队册后 `229/230` 再确认 client count=0、server points=0；最终 `231/232` client `marks=0/players=1/maids=0/team=df9e1180...`、server `points=0/serverPlayers=1/health=20`。

### 49.6 截图、脚本与异常保留

- 7 张 PNG（均 854×480，位于 `acceptance-runs/c02-entity-01/`）：`C02_mark_entity_client.png` 279387 B（首轮 V 键标 A）、`C02_entity_moved_client.png` 260246 B（首轮 TTL 过期后无路标，仅现场）、`C02_mark_entity_baseline2_client.png` 266163 B（第二轮新标 A）、`C02_entity_moved_rerun_client.png` 288991 B（A 移回后同标 `◆ 5m`）、`C02_entity_removed_client.png` 353358 B（杀 A 后仅 B 与掉落无标）、`C02_map_marker_initial_client.png` 61132 B（地图 `1 / 16`）、`C02_map_marker_removed_client.png` 74373 B（地图 `0 / 16`）。
- `scripts/` 含 `mcp_util.py`、`phase_boot.py`、`phase_entity1a.py`、`phase_entity1b.py`、`phase_entity2.py`、`phase_entity2b.py`、`phase_entity3.py`、`phase_finalize.py` 及逐 eval `.js`；`evidence/` 保留全部原始 JSON。
- 异常保留：`phase_entity2.py` 中途因把已解析 JSON 再次按 record 解析触发 Python `KeyError: 'value'` 中止（非游戏/模组异常），已产生的 `121/122` 证据保留；`phase_entity2b.py` 断言在击杀后 13 tick 因 Cow A 仍以 `alive=false` 尸体存在而中止（标记与双端状态已归零），由 `phase_entity3.py` 等稳态后补完断言与截图；`phase_entity3.py` 末尾因 Python 以 GBK 读取含中文 `112-map-read-initial.json` 失败，后以 UTF-8 重写 `sequence-summary.json` 成功（`phase_finalize.py`）。所有 72 条 eval/status 仍无 `isError`/`ok=false`。第一轮自然 TTL 过期 `expiredAt=3925/expired=1/expiredId=1d09c055...` 原样保留并带入第二轮作为“击杀不新增过期字段”的对照。

### 49.7 逐项对照、判定与计数

- 原 C02 期望对照：
  - 前置 T1 有 2 名玩家：**未满足/未覆盖**（仅 Dev 单人 `serverPlayers=1`，无 P2）。
  - 标记绑定实体 UUID 与正确类别：**单人子场景满足**（两轮普通 Cow 均 `kind=entity/name=Cow/entityUuid=58e2fbf7...`）。
  - 随移动更新位置（同 id/UUID/until）：**单人子场景满足**（第一轮 `-10.5→-13.5`、第二轮 `-13.5→-10.5`，同 id/UUID/until/active；使用 `/tp` 非自然移动）。
  - 不串到同类型其他实体：**单人子场景满足**（普通近区同类 Cow B 移动后标记仍在 A 原位且 `entityUuid` 不变，B 无标；击杀 A 后 B 存活无标）。
  - 实体死亡后标记移除：**单人子场景满足**（`/kill` A 后 server `points=0/describe=[]`、client `count=0/marks=[]`、地图 `0 / 16`，删除静默且 `expiredAt/expired` 不增长）。
  - 实体卸载重载按 UUID 恢复：**未覆盖**（本次未做区块卸载/重载）。
  - 重进一致：**未覆盖**（本次退出后未重进回读）。
  - 多端/P2 可见与共享：**未覆盖**。
- **判定：C02 保持待测，不宣称通过**；本节只归档单人子场景证据，不替换原矩阵、不改变任何通过/阻塞/待测条目。全局统计保持全 73 唯一 **13 通过 / 56 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、C06、F04、G06；阻塞 A02、A07、B04、C01）；本节保留为 C02 单人子场景归档，当前指针见 §51。

## 50. c03-resource-01 C03 单人资源标记子场景归档（未完整通过，C03 仍待测）（2026-12-17；作者：MerrySnow）

> 本节归档 `acceptance-runs/c03-resource-01/`（`C03_resource_notes.md`、`evidence/`、`scripts/` 与 7 张 PNG），依据目录内原始 JSON、PNG 与日志。主代理裁决：**本目录仅提供 C03 单人资源标记子场景证据，不宣称 C03 通过；C03 按原矩阵保持待测**；A-H 全 73 唯一统计保持 **13 通过 / 56 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、C06、F04、G06；阻塞 A02、A07、B04、C01）。报告当前以 §51 为准（`c01-point-01` 为 C01 单人子场景归档、C01 仍阻塞）；§49 的 C02 单人子场景归档保留、C02 仍待测；§48 保留为 C06 通过归档，此前章节为历史。

### 50.1 原矩阵、前置与 tracking-14 既有 baseline

- `docs/ACCEPTANCE.md:400-408` 原 C03 要求：前置 T1 有 **P1、P2** 且一个容器或资源点可用；操作创建资源标记、P2 查看并交互、耗尽资源或破坏容器、server 回读；期望标记类型与资源标识正确、队内共享可见、交互仅显示信息不自动打开容器或转移物品、耗尽/破坏后失效、无幽灵标记；权威回读 server 标记类型/资源 id/数量（如有）/状态、容器方块状态、标记失效记录。
- **既有的 `acceptance-runs/tracking-14/` 空箱 baseline 保留**（§23）：单人 World `New World` 在 `(2,106,20)` 放置空 chest，真实 V 键创建资源标记 `1e396f99...`，移除 chest 方块后 server/client 均归零无幽灵；该记录仍为 C03 待测下的历史单人证据，本次新隔离世界不替换、不冒充其多人缺口。
- 本次仍为**单人 Dev + 集成服务器**（仅 1 名真实玩家，`players=1`/`maids=0`），无真实第二玩家/P2、无共享可见/共享删除/真实 P2 交互证据；T1 的 2 名玩家前置**未满足**。

### 50.2 新隔离世界、协议与恢复

- `targets/neoforge-1.21.1`（NeoForge 1.21.1 / MC 1.21.1，JDK 21），AutoJS 1.0.2 + Rhino 2101.2.7-build.81（无 KubeJS）；端点固定 `http://127.0.0.1:28641/mcp`（`config/autojs.json` bind 127.0.0.1 / port 28641）；启动前仅执行 `verifyHotDebug` → `BUILD SUCCESSFUL in 823ms`（`evidence/verifyHotDebug.log`），未重建/未改源码、构建产物以外的代码或文档。
- **新隔离世界**：仅新建 `acceptance-c03-resource-01`（`createFreshLevel`，seed `20261217`，Survival / Normal，allowCommands true，单人 `Dev` UUID `380df991-f603-344c-a090-369bad2a924a`）；`saves-listing-before.txt` → `after.txt` diff 仅新增该世界，未打开或修改任何既有存档（含 `tracking-14` 对应存档）。
- 协议：`status` 先行（`001-status-boot`：`isError=false`、`ok=true`、`diagnostics=null`）；**`status` 后首条 client eval** 为 `AutoJS.background(true)`（`002-background`：`isError=false`、`ok=true`，diagnostics `AutoJS background debug mode on: mouse released, no screen opened, the world keeps ticking`）；进入新世界后**首条 client eval** 同样为 `AutoJS.background(true)`（`006-background-inworld`）；全程未调用 `background(false)`。
- 静音：`003-mute-readback` 回读 `master=0.0`、`pauseOnLostFocus=false`、`guiScale=0`、`lang=en_us`（`changed=[]`）；停服前 `506-final-client-options` 仍 `master=0.0`、`pause=false`、`lang=en_us`、`guiScale=0`、`renderDistance=12`、`simulationDistance=12`、`fullscreen=false`、`hideGui=false`、`keyAttackDown=false`。
- EULA 只读：`run/eula.txt` 始终 `false`，sha256 `6d979ea41b639501cf7ce48accd113862aeaa0ef8b29730eb9aac83699b71f08` 前后一致，未接受 EULA；`options.txt`、`config/tacticalteam-hud.properties`、6 个相关源码/UI 文件、`docs/ACCEPTANCE.md`、`docs/AUTOJS_ACCEPTANCE_REPORT.md` 的 `baseline-sha256.txt` 与 `final-sha256.txt` diff 为空。
- 清理与恢复（`501-server-cleanup`/`502`/`503`）：丢弃剩余测试掉落物 `cobblestone ×12`、`chest ×1`，清空并恢复玩家背包至原始 fixture `slot0 = touhou_little_maid:smart_slab_init ×1`（`invRestored=true`），目标方块 `(-4,65,-5)` 恢复原状态 `minecraft:air` 且无 block entity（下方 grass block 保留），取消 signal slot 返回 `ok`，标记 0、区域剩余掉落物 0；HUD 配置/options 恢复原值，world border 恢复原状（本次未设置临时边界、无残留），EULA 保持 `false`。
- 正常停服：`507-stop-client` 调 `mc.stop()`，日志 `Stopping!` → `Dev left the game` → `Saving chunks for level 'ServerLevel[acceptance-c03-resource-01]'` → `All dimensions are saved`，`BUILD SUCCESSFUL in 6m 55s`；停止后 28641 无 LISTEN。日志 ERROR 均为既有环境噪音（Apricity external debugger 25321、资源包 SKILL.md 路径忽略），无本次测试相关异常。
- 证据审计：`evidence/` 共 **105 条 eval + 2 条 status = 107 条运行记录**，全部含 `isError/ok/diagnostics` 三字段；100 条 eval `ok=true`，5 条为本子代理脚本探针错误（非产品异常，原样保留并报告）：`201`/`201b`（Rhino 无法对 `InventoryMenu` 调 `getClass`/`getType`，改用 `String(menu)` 与 `instanceof ChestMenu`）、`214`/`216`（eval 脚本文本语法错误）、`301`（1.21 `ItemStack` 无 `getTag()`，移除后重试）；2 条 status 均 `isError=false`、`ok=true`。

### 50.3 真实 V 资源标记、地图显示与 server/client 一致

- 在 `(-4,65,-5)` 由服务端 `setBlock` 放置真实 `minecraft:chest` 单箱（`hasBlockEntity=true`，`102`）；箱内 fixture 为 slot0 `minecraft:cobblestone ×12`、slot1 `minecraft:iron_ingot ×4`；玩家原 slot0 为 `touhou_little_maid:smart_slab_init ×1`，为观察“不转移物品”临时替换为 `minecraft:apple ×3`，收尾已按 `fixtures.json` 精确恢复。
- 首轮真实 V 因等待期间玩家被附近羊位移（源未确认，与产品逻辑无关）误命中 Short Grass，产生 `kind=place` 标记 `91afe210...`（`203/204/205` 原样保留），随后经 `Markers.apply(p,"unmark",...)` 清理为 0（`215`），重新瞄准后真实 V 重试成功。
- 成功资源标记（`224` 真实 V press/release，clientTick 4025）：client `seq=3/result=ok/action=mark/count=1`；server/client 一致 `kind=resource`、`name=Chest`、`resourceId=minecraft:chest`、`count=0`、`state=active`、`entityUuid=""`、`same=true`、`dimension=minecraft:overworld`、`until=5289`、id `f9e304f2-dfe0-4c15-a383-de6bdde5f2e3`、方块命中点 `(-3.297097978936344, 65.52043447309444, -4.0625)`；server `points`/`describe` 完全一致且 `expiredAt` 不存在（`225/226`）；截图 `C03_mark_resource_client.png`（228168 B）可见 chest、`◆ 2m` 路标与 HUD。
- 打开地图（真实 H 打开队册 + DOM 点击 `tab1`）：`230-map-dom-resource` 显示 `Waypoints / X·Y·Z 1 / 16`，行 `1 / Chest -3 · 66 · -4 59 s Assign Remove`，pin `1` 在网格内，行内无 `×N` 数量后缀（与 `count=0` 及仅 `count>1` 显示数量的规则一致）；截图 `C03_map_resource_client.png`（50746 B）。

### 50.4 地图阅读/Assign/Remove 不自动打开容器、不转移物品

- 初始读取（`301b/302c`）：server 箱子方块 `minecraft:chest`，箱内 `cobblestone ×12 + iron_ingot ×4`，玩家背包仅 `apple ×3`；client `screen=TeamBookScreen`，server/client `containerMenu=InventoryMenu`、`isChestMenu=false`。
- **点击标记行信息**（DOM `span.name.click()`，`303/304/305`）：client 仍在 `TeamBookScreen`、`isChestMenu=false`、marker 仍 1；server `isChestMenu=false`，箱内物品与玩家背包逐项完全相同。
- **Assign**（点行内 `cmd1`/文本 `Assign`，`306–308`）：client `seq=4/result=ok/action=assign`，marker 仍 `count=1`，`signals=[{id=f9e304f2..., member=Dev UUID, status=wait}]`，仅登记信号；server `isChestMenu=false`，箱子仍 `minecraft:chest`，箱内 `cobblestone×12 + iron_ingot×4` 与玩家背包 `apple×3` 逐项未变，screen 保持 `TeamBookScreen`；截图 `C03_interact_assign_client.png`（50467 B）显示地图仍 `1/16`、该行与 Assign/Remove。
- **Remove**（点行内 `cmd2`/文本 `Remove`，`310–313`）：client `seq=5/result=ok/action=unmark`、`count=0`、`marks=[]`；server `count` 归零、client/server `isChestMenu=false`、箱内物品与玩家背包仍逐项未变、screen 仍 `TeamBookScreen`；地图 DOM 变为 `Waypoints 0/16` 且无 `Chest` 行。
- 结论（单人子场景）：地图行信息/Assign/Remove 均只更新标记/信号状态，**未打开箱子界面、未打开任何容器菜单、未转移箱内或背包物品**。
- **重要限制（不得外推）**：本资源 fixture 初始箱内确有 `cobblestone ×12`/`iron_ingot ×4`，但本次**未做资源耗尽、未做数量变化验证**，标记 `count=0` 仅为方块资源目标默认值；因此**不得宣称容器耗尽或数量功能已验证**，也不得把上述“不转移物品”观察外推为已测真实 P2 交互。

### 50.5 第二次真实标记、正常按键破坏与自动失效无 ghost

- 真实 H 关闭队册（`401`），重新瞄准 chest（`402` `look()` 命中 `minecraft:chest` distance 2.37）并真实 V（`403`，clientTick 5830）：`404/405` 新标记 id `7224aef8-3453-4d2c-9f0d-b9467d3ccb55`，client/server 均 `kind=resource`、`resourceId=minecraft:chest`、`count=0`、`state=active`、`until=7094`，坐标一致、`expiredAt` 不存在；截图 `C03_resource_before_break_client.png`（227825 B）。
- **正常按键破坏**：瞄准后以普通攻击键映射 `mc.options.keyAttack.setDown(true)`（`407`，screen none、`isChestMenu=false`）持续按住由客户端正常生存挖掘；服务端轮询 `408-break-poll-00..17` 显示约 3.6 秒后（tick 5984）方块变为 `minecraft:air`，随即 `setDown(false)`（`409`）；未使用 `/setblock` 或直接 `level.setBlock` 作为破坏路径。
- 破箱后回读：server（`410`）`blockId=minecraft:air`、`Markers.points` count=0、`describe` rows=0、`expiredAt` 不存在；掉落物 `minecraft:cobblestone ×12` 与 `minecraft:chest ×1`（`iron_ingot ×4` 被靠近的玩家自动拾取到 slot1，收尾已清理）；client（`411`）`marks count=0`、`marks=[]`、`screen=none`、`isChestMenu=false`；截图 `C03_resource_removed_client.png`（235567 B）箱子消失、无 `◆` 路标。
- 地图复核（真实 H + tab1，DOM `415`）：`Waypoints 0 / 16`、`Press V in the world to share a point`、`hasChest=false`，截图 `C03_map_marker_removed_client.png`（50662 B）无标记行无 pin；服务端/客户端标记随方块破坏自动失效，**世界、HUD、地图一致且无 ghost 残留**。
- 输入形态限制：H/V 为 GLFW `keyboardHandler.keyPress` 回调进入正常 `KeyMapping/CommandWheel` 与 `TeamBookScreen` 路径（非 OS 物理键盘）；地图交互为 AUIDOM `Element.click()`（非 OS 物理鼠标）；破箱为按住普通 `keyAttack` 的客户端正常挖掘路径（非 OS 物理鼠标长按）。

### 50.6 原矩阵对照、判定与计数

- 前置 T1 有 P1、P2：**未满足**（仅 Dev 单人，无 P2）。
- 标记类型与资源标识正确：**单人子场景满足**（`kind=resource`、`resourceId=minecraft:chest`、server/client 一致、`count=0`）。
- 队内共享可见：**未覆盖**（无真实 P2/第二客户端）。
- 交互仅显示信息、不自动打开容器/转移物品：**单人子场景部分满足**（地图行/Assign/Remove 均未开容器、未转物品，`inventory`/chest 不变；未测真实 P2 交互）。
- 耗尽/破坏后失效：**破坏容器路径单人子场景满足**（正常按键破坏后 server/client/地图自动删标无 ghost）；**资源耗尽/数量变化未验证**（fixture 初始有 `cobblestone×12`/`iron_ingot×4` 但未做耗尽，不得宣称容器耗尽/数量功能）。
- 无幽灵标记：**破坏容器路径单人子场景满足**；P2 侧与共享删除未测。
- 其他缺口：真实 P2 查看/共享可见/非队员不可见/交互；chunk 卸载重载与退出重进一致性（本次仅正常停服保存，未重进回读）；其他容器类型/含水箱/双箱未测。
- 截图（均在 `acceptance-runs/c03-resource-01/`，854×480）：`C03_mark_resource_client.png`、`C03_map_resource_client.png`、`C03_interact_assign_client.png`、`C03_resource_before_break_client.png`、`C03_resource_removed_client.png`、`C03_map_marker_removed_client.png`、`C03_final_cleanup_client.png`。
- **判定：C03 保持待测，不宣称通过**；本节只归档单人子场景证据，不替换原矩阵、不改变任何通过/阻塞/待测条目。全局统计保持全 73 唯一 **13 通过 / 56 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、C06、F04、G06；阻塞 A02、A07、B04、C01）；§49 的 C02 仍待测。当前指针见 §51。

## 51. c01-point-01 C01 单人点位标记子场景归档（未完整通过，C01 仍阻塞）（2026-12-17；作者：MerrySnow）

> 本节归档 `acceptance-runs/c01-point-01/`（`C01_point_notes.md`、`run-notes.json`、`evidence/`、`scripts/` 与 9 张 PNG），依据目录内原始 JSON、PNG 与日志。主代理裁决：**本目录仅提供 C01 单人点位标记子场景证据，不宣称 C01 通过；C01 按原矩阵保持阻塞**；A-H 全 73 唯一统计保持 **13 通过 / 56 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、C06、F04、G06；阻塞 A02、A07、B04、C01）。本节为 `c01-point-01` 单人点位标记子场景归档（C01 仍阻塞）；报告当前指针见 §52（`h02-metadata-01` H02 当前 jar 元数据静态核验归档等，H02 仍待测）；§50 `c03-resource-01` 与 §49 `c02-entity-01` 的单人子场景归档保留（C03/C02 仍待测），§48 保留为 C06 通过归档，此前章节为历史。

### 51.1 原矩阵与前置缺口

- `docs/ACCEPTANCE.md` 原 C01（`C01 点位标记`）要求：前置 T1 有 **P1、P2**、P1 有标记权限、目标为空地坐标；操作 P1 在该坐标创建点位标记、P2 查看、P1 删除、server 回读；期望标记 **id、类型、坐标、维度、创建者正确**；**队内可见、非队员不可见；删除后双方消失；无重复标记**；权威回读 server 标记对象字段、删除后标记不存在、**P2 可见集合包含该 id**；截图名 `C01_mark_point_client.png`。
- 本次为**单人 Dev + 集成服务器**（仅 1 名真实玩家，`serverPlayers=1`/`players=1`/`maids=0`），无第二账号、第二客户端、NPC 或复制客户端；**T1 的 P1、P2 前置未满足**。
- **明确未覆盖**：真实 P2 及其查看（队内可见、`P2 可见集合包含该 id`）；非队员不可见；P1 删除后 P2/双方同步消失；退出重进一致性（本次仅正常停服保存，无重进回读）。因此 **C01 保持阻塞、不宣称通过，不改变矩阵或状态**。
- 输入形态限制：V/H 键为 GLFW `keyboardHandler.keyPress/keyRelease` 回调进入正常 `KeyMapping/CommandWheel` 与 `TeamBookScreen` 路径，**非 OS 物理键盘**；队册页签、Create squad、地图 Remove、Disband 与确认均为 AUI DOM `Element.click()`，**非 OS 物理鼠标**。

### 51.2 新隔离世界、AutoJS 合规、EULA 与正常停服

- `targets/neoforge-1.21.1`（NeoForge 21.1.234 / MC 1.21.1），JDK 21 `D:/program/jdk-21`，AutoJS 1.0.2 + Rhino 2101.2.7-build.81（无 KubeJS，`debug_kubejs=` 空）；启动前 `verifyHotDebug` → `BUILD SUCCESSFUL in 790ms`（`evidence/verifyHotDebug.log`）。
- 端点固定回环 `http://127.0.0.1:28641/mcp`（`run/config/autojs.json` `bindAddress=127.0.0.1`、`port=28641`，哈希前后一致）；启动前无监听，启动后 `/health` `ok`。
- 协议合规：`status` 先行（`001-status-boot`：`isError=false`、`ok=true`、`diagnostics=null`）；**`status` 后首条 client eval** 为 `AutoJS.background(true)`（`002-background`：`isError=false`、`ok=true`，diagnostics `AutoJS background debug mode on: mouse released, no screen opened, the world keeps ticking`）；进入世界后**首条 client eval** 再次 `AutoJS.background(true)`（`006-background-inworld` 同 diagnostics）；全程 background，未调用 `background(false)`。
- 静音：`003-mute-readback` 回读 `master=0.0`、`pauseOnLostFocus=false`、`guiScale=0`、`lang=en_us`、`changed=[]`；终态 `401-final-client-state` 仍 `master=0.0`、`pause=false`、`renderDistance=12`、`simulationDistance=12`、`lang=en_us`、`guiScale=0`。
- **新隔离世界**：仅通过游戏 `createFreshLevel` 新建 `acceptance-c01-point-01`（seed `20261217`；运行前 `run/saves` 不存在该目录）；`saves-listing-before.txt` → `after.txt` 仅新增该世界，未打开或修改任何既有存档。玩家 `Dev`（`380df991-f603-344c-a090-369bad2a924a`），维度 `minecraft:overworld`。建队用真实 H 键（GLFW `keyboardHandler`）+ AUI DOM `Element.click()` 点击 `Create squad`（`010–014`）：team `5ea7792f-9ddb-4dfe-9749-0f23c9afa765`，leader Dev，players=1、maids=0。
- **EULA 只读**：`run/eula.txt` 内容始终 `false`，SHA-256 `6d979ea41b639501cf7ce48accd113862aeaa0ef8b29730eb9aac83699b71f08`；`evidence/baseline-sha256.txt` 与 `final-sha256.txt` diff 为空（覆盖 EULA、`options.txt`、autojs/hud 配置及 Markers/MarkerStore/Snapshot/Dispatch/TeamBookScreen/team_book.html/Roster 源码），未接受、未修改 EULA，未改源码/文档/矩阵。
- 正常停服：`404-stop` 调用 `mc.stop()`；日志 `Stopping!` → `Dev left the game` → `Saving chunks for level 'ServerLevel[acceptance-c01-point-01]'` → `All dimensions are saved`，`BUILD SUCCESSFUL in 5m 19s`、`EXIT=0`，端口 28641 无 LISTEN；日志仅既有环境噪音 ERROR（Apricity external debugger 25321、资源包 SKILL.md 路径忽略），无 C01 相关异常。
- Eval/status 审计：`evidence/` 共 128 个文件，含 **122 个 JSON = 117 条 eval + 2 条 status + 3 个汇总辅助文件**（`probe-result.json`、`sequence-summary.json`、`spots.json`），另有基线/终态哈希、存读档清单、`verifyHotDebug.log`、`runclient.log`；**117 条 eval + 2 条 status 全部含 `isError`/`ok`/`diagnostics` 三字段**。116 条 eval 成功（`isError=false`、`ok=true`），**1 条探针脚本错误原样保留**：`101-probe-ground` 为 Rhino 未加载 `CompoundTag` 的 `ReferenceError: "CompoundTag" is not defined`（`isError=true`、`ok=false`），随后 `101b-probe-ground` 加载 `net.minecraft.nbt.CompoundTag` 成功，属脚本探针写法错误、非产品异常。2 条 status 均 `isError=false`、`ok=true`。

### 51.3 真实 V 键创建空地点位标记与 server/client 完整字段

- 前置基线（`201/202`）：server `points=0`、`describe=[]`、`hasExpiredAt=false`；client `marks=[]`、`team=5ea7792f-...`；无周边或历史标记。
- 瞄准空地点位（`203`）：`AutoJS.lookAt` 指向草方块顶面中心 `(-2.5, 65, -4.5)`，`AutoJS.look(64)` 命中 `minecraft:grass_block`、方块 pos `[-3,64,-5]`、face `up`、distance `4.52`；等待 server 同步玩家旋转（`204-rot-sync`）后再输入，避免 server 用旧朝向。
- 真实 V 键建标（`205-v-press-main`）：GLFW `keyboardHandler.keyPress/keyRelease` 发送 `GLFW_KEY_V`（press/release 回调），进入客户端 `CommandWheel` 的 `MARK.consumeClick()` 正常输入路径（非 OS 物理键盘）。
- 创建结果（client `206` / server `207` / 稳态 `209/210`，`sequence-summary.json` 的 `mark_created` 与 `steady`）：
  - 唯一标记 **`id=1863a181-564c-4021-b1e9-381d28bdc56a`**，`kind=place`、`name=Grass Block`、`dimension=minecraft:overworld`、坐标 `x=-2.498397685027915, y=65.0, z=-4.502264334142285`、`author=380df991-f603-344c-a090-369bad2a924a`（Dev/P1）、`until=4314`、`same=true`、`state=active`、`entityUuid=""`、`resourceId=""`、`count=0`。
  - client（`206`）`now=3120`（创建后剩余约 1194 tick，符合 1200 tick 寿命窗口）、`result=ok`、`action=mark`、`seq=4`；server（`207`）`tick=3126`、`points=1`、`pointsCount=1`、`describe` 仅该一行，**id/kind/name/author/dimension/坐标/until/same/state/entityUuid/resourceId/count 与 client 完全一致**；`hasExpiredAt=false`、`expired=0`。
  - 稳态（`209/210`）server `tick=3136`、`points=1`、describe 仍唯一；client `marks` 仍唯一、seq=4；无周边/自动/重复标记。截图 `C01_mark_point_client.png`（854×480，323339 B，sha256 `a3177ab7…`）可见第一人称 `◆ 4m` 路标与 HUD `TEAM / LV.0 1P / 0M`。

### 51.4 队册地图同 ID/行/Pin 一致与重复 V 的 duplicate 反馈不增 ID

- 地图读取（`211` 真实 H 打开，`212` DOM 点击 `tab1`，`213-map-read-main`）：`TeamBookScreen` 标题 `Field map`、feedback `Waypoint shared`，`Waypoints / X · Y · Z 1 / 16`；标记行仅 `1 / Grass Block -2 · 65 · -5 ... 59 s Assign Remove`（Survey view 控制行外无其他行）；pin 仅 1 个 `.pin.point`，`text="1"`、`style="left:318px;top:57px"`，与行序号及 server/client 的同一标记 **`1863a181-564c-4021-b1e9-381d28bdc56a`** 对应；截图 `C01_map_marker_client.png`（56606 B，sha256 `741da44d…`）。
- 同地重复输入（`216` 重新瞄准同一草方块顶面、`217` 旋转同步、`218` 真实 GLFW V）：
  - client（`219`）`seq=5`、`result=duplicate`、`action=mark`，`marks` 仍仅原 `1863a181-564c-4021-b1e9-381d28bdc56a` 一条，id/坐标/until/state 未变，**无新增 ID**。
  - server（`220`，tick 3189）`points=1`、describe 仍仅原 id 一条，until/坐标一致，`hasExpiredAt=false`、`expired=0`。
  - 地图（`223`）feedback `Already marked here`，仍 `Waypoints 1 / 16`、唯一行与唯一 pin `1`，无新行/新 pin；截图 `C01_duplicate_feedback_client.png`（54679 B，sha256 `b952bd41…`）。

### 51.5 地图 Remove 后 server/client/map/world 消失（仅单人自身一致）

- `225-map-remove-click` 通过 AUI DOM `Element.click()` 点击行内 `Remove` 按钮（`id=cmd2`，非 OS 鼠标）。
- client（`226`，稳态 `231`）：`seq=6`、`result=ok`、`action=unmark`、`marks=[]`；server（`227`，稳态 `232`，tick 3227）：`points=0`、`describe=[]`、`hasExpiredAt=false`、`expired=0`（无 ghost/过期残留）。
- 地图（`228`）：`Waypoints 0 / 16`，行仅 `Press V in the world to share a point`（无标记行），`pins=[]`（无幽灵 pin），feedback `Done`；截图 `C01_map_marker_removed_client.png`（55136 B，sha256 `4917bac0…`）。
- 关闭队册后的世界截图 `C01_mark_removed_client.png`（327439 B，sha256 `84fca912…`）：画面无 `◆` 路标，HUD `1P / 0M`。
- 以上仅证明**单人 Dev 的 server/client/地图/世界**删除一致，**不是 P2 侧或跨玩家同步删除**。

### 51.6 队长解散清标安全边界（单人可测部分）

- 在同一新世界另建第二标记（`303b/305`，瞄准 `(-8.5,64,-4.5)` 草方块顶面并旋转同步，真实 GLFW V）：`306/307` 得 `id=7c47fb1b-f649-4d52-9c05-6dcd25fdd6c8`、`author=Dev`、`kind=place`、`name=Grass Block`、`x=-8.500249615071011, y=64.0, z=-4.500249615071011`、`dimension=minecraft:overworld`、`until=5915`、`same=true`、`state=active`、`entityUuid=""`、`resourceId=""`、`count=0`；server `teams=1`、`points=1`、`describe` 仅该行，持久层出现 `markerExtraKeys=["markers.5ea7792f-9ddb-4dfe-9749-0f23c9afa765"]`；截图 `C01_ownership_mark_client.png`（323186 B）。
- 单人 Dev 同时为队长时，原版 `Roster.manage leave` 对队长返回 `leader_must_transfer_or_disband`，故走真实 UI 队长解散路径：H 打开 Roster（`310` 显示 `Disband`），DOM 点击 `Disband`（`311`）后按钮变 `Confirm?`、feedback `Click again to confirm`（`312`），再次 DOM 点击确认（`313`）。
- 解散结果（`314/315/320/321`）：client `team=""`、`marks=[]`、`result=ok`、`action=disband`、`seq=8`；server `team=null`、`teams=0`、`points=0`、`describe=[]`、`markerExtraKeys=[]`（旧 `markers.<oldTeam>` 已被 tick 的 `purgeOrphans` 清除）；Roster DOM 仅 `No active squad / Create squad`（`317`）；截图 `C01_disband_empty_client.png`（57900 B）与 `C01_disband_world_cleared_client.png`（318960 B，世界无路标）。
- 所有权安全边界（`316-ownership-unmark-after-disband`）：解散后由 server 直接调用 `Markers.apply(player, "unmark", 旧标记UUID, "")` 返回 **`not_in_team`**，`markerExtraKeys=[]`、`teamNow=null`；持久层无 `markers.*` 键，不存在可跨队删除或残留旧标记的路径。该调用为验证失败码的只读式探针，不修改状态。**非队长 leave 路径在单人无法验证**。

### 51.7 初步探针与异常保留

- 首轮探针 `101-probe-ground` 因 `CompoundTag` 未加载报 `ReferenceError`，`101b-probe-ground` 加载 `net.minecraft.nbt.CompoundTag` 成功。
- 第一次 `104-v-press-spotA` 在 `lookAt` 后 server 尚未收到旋转同步，server 按旧朝向命中近处 `Short Grass`：`id=99479785-566e-4e24-a166-d7557795b9b9`、`kind=place`、`name=Short Grass`、pos `(-4.5,64.8125,5.328167646753695)`、`until=2777`（`105/106`）；随后立即经真实地图 Remove 删除（`114–118`：client `result=ok/action=unmark/seq=3`，server `points=0/describe=[]/hasExpiredAt=false`，map `0/16` 无 pin，截图 `C01_prelim_removed_client.png`），清理干净后才执行上述正式主序列；正式截图 `C01_mark_point_client.png` 已由正式 Grass Block 标记写出。
- `phase_disband.py` 首次运行时因 client `yRot=-225` 与 server `135` 相差 360° 未通过同步等待而主动退出（`303/304-*` 记录保留），属脚本角度归一化缺陷；加入模 360 归一化后 `303b/304b-*` 成功；未改变游戏状态或源码。
- 无未处理的游戏/模组崩溃或异常；除 `101-probe-ground` 外全部 eval/status 均 `isError=false`、`ok=true`。

### 51.8 截图、脚本与证据文件清单

- **PNG（9 张，均位于 `acceptance-runs/c01-point-01/`，854×480 / GUI 427×240）**：主序列/所有权 **8 张**——`C01_mark_point_client.png`（323339 B）、`C01_map_marker_client.png`（56606 B）、`C01_duplicate_feedback_client.png`（54679 B）、`C01_map_marker_removed_client.png`（55136 B）、`C01_mark_removed_client.png`（327439 B）、`C01_ownership_mark_client.png`（323186 B）、`C01_disband_empty_client.png`（57900 B）、`C01_disband_world_cleared_client.png`（318960 B）；另有初步探针清理现场保留 **1 张** `C01_prelim_removed_client.png`（320940 B）。字节与 sha256 见 `run-notes.json` 的 `screenshots`。
- **脚本**：`scripts/` 共 124 个文件 = 117 条逐 eval `.js` + 7 个 Python 驱动（`mcp_util.py`、`phase_boot.py`、`phase_mark1.py`、`phase_mark2.py`、`phase_prelim_remove.py`、`phase_disband.py`、`phase_finalize.py`）。
- **证据**：`evidence/` 共 128 个文件（122 个 JSON = 117 eval + 2 status + `probe-result.json`/`sequence-summary.json`/`spots.json`；及 `baseline-sha256.txt`/`final-sha256.txt`、`saves-listing-before/after.txt`、`verifyHotDebug.log`、`runclient.log`）；根目录另含 `C01_point_notes.md` 与 `run-notes.json`。

### 51.9 原矩阵对照、判定与计数

- 前置 T1 有 P1、P2：**未满足/未覆盖**（仅 Dev 单人，`serverPlayers=1`）。
- 标记 id/kind/坐标/维度/创建者正确：**单人子场景满足**（真实 V 创建草地空地点位，server/client 完整字段一致，地图同 id 行/pin）。
- 队内可见（P2 查看 / P2 可见集合包含该 id）：**未覆盖（缺失真实 P2）**。
- 非队员不可见：**未覆盖（无真实非队员玩家）**。
- 删除后双方消失：**未覆盖 P2 侧**（仅单人 server/client/地图/世界删除统一，不能代称双方同步）。
- 无重复标记 / 同目标重复 V 反馈 duplicate 且不增 ID：**单人子场景满足**。
- 所有权/解散清标安全子项：**单人可测部分满足**（旧 `markers.<team>` 清除、旧标记 unmark 返回 `not_in_team`；非队长 leave 在单人无法验证）。
- 退出重进一致性：**未覆盖**（仅正常停服保存，无重登回读）。
- **判定：C01 保持阻塞，不宣称通过**；本节只归档单人子场景证据，不替换原矩阵、不改变任何通过/阻塞/待测条目。全局统计保持全 73 唯一 **13 通过 / 56 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、C06、F04、G06；阻塞 A02、A07、B04、C01）；§50 的 C03 与 §49 的 C02 仍待测。

## 52. h02-metadata-01 H02 当前 jar 元数据静态核验归档（2026-12-17；H02 仍待测）

> 本节归档 `acceptance-runs/h02-metadata-01/`，只对当前盘上 jar 做**静态元数据与内容核验**。**本轮未启动 Minecraft 客户端/服务端、未启动或调用 AutoJS，未打开或修改 EULA、任何存档、源码、矩阵或其他文档，未改 `model` 参数**；未构建、未生成或伪造截图。**H02 按原矩阵保持待测，不宣称通过**；A-H 全 73 唯一统计保持 **13 通过 / 56 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、C06、F04、G06；阻塞 A02、A07、B04、C01）。§51 的 `c01-point-01`（C01 仍阻塞）等此前章节保留。

### 52.1 证据文件与对象

- 证据目录 `acceptance-runs/h02-metadata-01/`：`metadata-neoforge.mods.toml`（从当前 jar 直接提取，949 B，SHA-256 `4384b40bfd07ebb5fa71f21f52ba49e5dea8c53a99ae835ddab8a011716e4127`）、`manifest-MANIFEST.MF`（从当前 jar 直接提取，25 B，SHA-256 `566ad1a80220026d05099562645ce968ff0e7c36cde22634332605bb34cc3eff`，内容仅 `Manifest-Version: 1.0`）、`metadata-compare.json`（40/40 checks match、`all_match=true`，run `h02-metadata-01`，时间戳 `2026-12-17T05:15:06.522934+00:00`）、`jar-entries.txt`（`unzip -l` 条目清单）、`executed-commands.txt`（只读命令记录）、`h02-metadata-notes.md`（核验说明）。
- 当前产物：`targets/neoforge-1.21.1/build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar`，**217282 B**，SHA-256 `48a357f8bf27f14de11c9b4029f181cd45ce7fc661040ccf1eb1bd4a254f66fe`，本地 mtime `2026-12-17T11:45:10.907359`，**89 条目**；证据来源为当前盘上 jar，不是历史 `wheel-12` 文件。
- 提取方式：`unzip -p` 直接读取当前 jar 的 `META-INF/neoforge.mods.toml` 与 `META-INF/MANIFEST.MF`；`metadata-compare.json` 记录 ZIP 条目名与解压内容扫描、模板展开比对及字段逐项比对结果。元数据与当前目标模板 `targets/neoforge-1.21.1/src/main/resources/META-INF/neoforge.mods.toml`（SHA-256 `a76a19fdd49cf6d6f45faaa6ae71b62dfecab97b8ee41fe2aab93e069b437b4b`）按目标 `processResources` 属性映射展开并归一化 CRLF/LF 后逐字节一致（`metadata.exact_render_of_current_target_template=true`；`metadata.entry.from.current.jar=true`、`manifest.entry.from.current.jar=true`）。

### 52.2 元数据字段与 40/40 全匹配

- `metadata-compare.json`：**40/40 项全部 `match=true`、`all_match=true`**（29 个元数据字段：modLoader/loaderVersion/license/modId/version/displayName/authors/description/mixins.config + 5 个依赖各 type/versionRange/ordering/side；11 个结构/universal/debug 检查）；来源属性包括根 `gradle.properties`（`mod_id=tacticalteam`、`mod_name=Tactical Team`、`mod_license=MIT`、`mod_version=1.0.0-SNAPSHOT`、`mod_authors=MerrySnow`）、目标 `gradle.properties`（`neoforge_121_minecraft_version=1.21.1`、`neoforge_121_version=21.1.234`、`neoforge_121_version_range=[21.1,)`）与目标模板常量；`ci.properties` 仅含 `ci.enabled=true`/`ci.java=21`/`ci.attempts=3`，不含 modId/version/loader/MC 范围/license/authors/displayName/依赖元数据字段，`ci.java=21` 与目标 Java 21 工具链一致。
- 当前 jar 元数据实测：`modLoader="javafml"`、`loaderVersion="[4,)"`、`license="MIT"`；mod `modId="tacticalteam"`、`version="1.0.0-SNAPSHOT"`、`displayName="Tactical Team"`、`authors="MerrySnow"`、`description="Cooperative squad management for maid companions"`；mixins `config="tacticalteam.mixins.json"`；manifest 仅 `Manifest-Version: 1.0`。
- 依赖恰为 5 项，**全部 `type="required"`、`ordering="NONE"`、`side="BOTH"`**，无额外/缺失项：
  - `neoforge`：`[21.1,)`（目标 `neoforge_121_version_range`）
  - `minecraft`：`[1.21.1,1.21.2)`（目标 MC 版本 + 模板上界 `1.21.2`）
  - `touhou_little_maid`：`[1.5.4-neoforge,)`
  - `tacz`：`[1.2.0-hotfix2,)`
  - `apricityui`：`[1.3.2,)`

### 52.3 universal/嵌套/调试依赖静态扫描

- 唯一 loader 元数据为 `META-INF/neoforge.mods.toml`（`javafml`）；无 `fabric.mod.json`、`quilt.mod.json`、`META-INF/mods.toml`、`mcmod.info`；jar 文件名无 `universal`；无嵌套 `.jar` 条目。
- 对 89 个条目名与解压文件内容做不区分大小写扫描：`autojs`、`rhino`、`kubejs`、`jarjar`、`latvian` 命中均为空；元数据未声明任何调试依赖；无 AutoJS/Rhino/KubeJS/JarJar/universal 内容。根条目为 `META-INF/`、`com/`、`assets/`、`tacticalteam.mixins.json`。

### 52.4 缺失证据、未覆盖范围与判定

- 矩阵指定截图 `H02_mod_metadata_artifact.png` **缺失**（未在 `acceptance-runs/h02-metadata-01/` 或仓库其他位置找到）；因任务禁止启动游戏/AutoJS 且禁止伪造产物，本轮未生成该 PNG，缺失状态原样记录于 `metadata-compare.json` 的 `missing_matrix_artifact` 与 `h02-metadata-notes.md`。
- **未覆盖**：本轮仅为静态元数据/内容核验，不裁决、不替代 **H01**（构建产物/截图/日志）、**H03**（干净实例无调试加载）、**H05**（干净安装）或任何其他矩阵项；`H02` 的通过/完整性判定留给主代理。
- **判定：H02 保持待测，不宣称通过**；不修改矩阵或条目状态；全局统计保持全 73 唯一 **13 通过 / 56 待测 / 4 阻塞 / 0 失败**。本轮未启动游戏/AutoJS、未改 EULA/存档/源码/矩阵/`model` 参数。

## 53. e01-player-rescue-01 E01 单人子场景归档（E01 仍待测；2026-12-17；作者：MerrySnow）

> 本节归档 `acceptance-runs/e01-player-rescue-01/`（`E01_player_rescue_notes.md`、`run-notes.json`、`evidence/`、`scripts/` 与 6 张 PNG），只补齐 E01 单人子场景证据（真实 P1 在 1.2 格内救援真实绑定女仆 M1 3 秒），**不宣称 E01 整体通过**；状态与统计以文首最新状态为准，不改矩阵、代码、测试证据或验收状态。
- 运行：`neoforge-1.21.1`（MC 1.21.1 / NeoForge 21.1.234、JDK 21、AutoJS 1.0.2 + Rhino 2101.2.7-build.81、无 KubeJS）；`verifyHotDebug` `BUILD SUCCESSFUL in 769ms`；回环 `127.0.0.1:28641` 启动前/停服后不可达、运行中 `ok`；`run/eula.txt` 始终 `eula=false` 未接受；`run/saves` 原 15 档 `level.dat`/`level.dat_old` 哈希全不变，仅新增 `acceptance-e01-player-rescue-01`；`runClient` 正常停服 `EXIT=0`（`BUILD SUCCESSFUL in 5m 48s`）；首条 RPC 为 `status`、首条 client eval 为 `AutoJS.background(true)`，终态仍 background、`master=0.0`/`pauseOnLostFocus=false`/`guiScale=0`。
- 构造与时间：`createFreshLevel` 新建隔离世界（seed 20261217），真实 H 键 + AUI DOM 新建队伍（leader=P1、players=1）、真实 `Bind` 绑定 `EntityMaid` M1（`owner=380df991-f603-344c-a090-369bad2a924a`，距 1.2 格，全槽/图腾 `totems=0`）；`102-trigger-m1-down` 以 `setHealth(1.0)` + 非 forced 原版伤害触发 `MaidDeathEvent`→`Downed` 取消死亡，`until=2726`、`until-now=400 tick`（20 秒）；点击真实 `Revive 0%` 进入救援，进度 tick 2353→2412 共 **60 tick（3 秒）** 每 tick +1 完成（采样 71 点 tick 2364→2411 进度 12→59），完成即回读 M1 `hp=6.0/max=20.0`（30%）；guard=3612（完成 tick 2412 + 1200 tick 即 60 秒），完成后重复请求返回 `not_down` 无新会话；后续 HP 7.0 为自然回血。
- 提示/物品/所有权：server comm 仅 `down`（seq=1、until=2427）与 `rescue`（seq=2、until=2453）各一条、去重无重复；client HUD 依次 `M1 + 0% · 20s`/`Needs rescue`、`M1 + 13% · 19s`/`Rescue in progress`、`M1 Follow`；队册 feedback `Companion added`、救援 `result=ok, action=rescue, seq=3`；M1/P1 全部物品槽与背包救援前后及重复救援后严格相等、`owner` 始终 P1、无掉落/奖励物品（队册 `badges` 0→2 为实现授予徽记位，非物品）。
- 探针异常：`evidence/` 共 136 条 eval（server 95/client 41）+ 2 条 status，全部含 `isError`/`ok`/`diagnostics`（`allHaveTripleFields=true`）；1 条失败 eval `009-server-initial`（驱动脚本误用 `p.gameMode(...)`，`isError=true, ok=false`）随后 `009b` 成功；`102-trigger-m1-down` 首次因 Rhino 不接受 `10.0F` 后缀本地 `EvaluatorException`、未产生游戏状态，改用 `10.0` 同标签重跑成功**覆盖原失败记录**（未伪造 raw）；其余脚本打印/字段/角度归一化重试仅影响驱动脚本，未改游戏状态。
- 截图（6 张，854×480，sha256 见 `png-manifest.json`）：`E01_book_roster_bound_client.png`、`E01_book_revive_button_client.png`、`E01_maid_downed_client.png`、`E01_player_rescue_maid_client.png`（主证据）、`E01_maid_recovered_client.png`、`E01_maid_recovered_clean_client.png`。
- 缺口与判定：**双方动画未观测/源码未见专属动画逻辑**（P1 `swinging=false`、M1 `hurtTime=0`，仅 HUD/文字提示）；单人无真实 P2，E01 整体仍**待测**，不修改矩阵或统计。

## 54. e01-fx-02 E01 修复后单人影音/粒子回归归档（E01 通过；2026-12-17；作者：MerrySnow）

> 本节归档 `acceptance-runs/e01-fx-02/`（`E01_player_rescue_notes.md`、`evidence/`、`scripts/`、`build/` 与 7 张 PNG）；主代理按原 E01（只要求 P1 与 M1）裁决 **E01 通过**，全 73 唯一 **14 通过 / 55 待测 / 4 阻塞 / 0 失败**；§53 修复前 E01 待测归档保留为历史，不重跑、不改证据/代码/世界。
- 实测（新隔离世界 `acceptance-e01-fx-02`）：真实绑定 M1 `NoAI=false`、距 P1 1.965 格（1.2..2.0）；`setHealth(1.0)`+非 forced 伤害倒地 tick 364/until 764（400 tick），真实 Revive DOM 点击后 **60 tick** 完成、恢复 HP 6.0/20.0=**30%**、guard=1652（+**1200 tick**）。
- 动画/粒子：client 218 采样仅 1 段挥手（P1/M1 各 samples 140–148、tick 395–401）；`SuspendedTownParticle` 单次 burst 0→12，P1 6 个 + M1 6 个，之后单调衰减至 0；第三人称仅采样 90–143 临时切换，144 起恢复第一人称。
- 提示与重复：server comm `down`(seq2)、`rescue`(seq3) 各一条；再次 `TeamWire.send("rescue")` 返回 `not_down`(seq4)，无新 down、guard 不变，后续 23 采样无挥手/新 burst（SuspendedTown 1→0 单调）。
- 所有权/物品：救援前后及重复请求后 M1 owner=P1、tame=true；M1 全部物品槽为空、P1 仅 `smart_slab_init ×1`，严格相等无奖励/转移；badges 0→2 为徽记非物品。
- 证据/日志异常：302 eval + 2 status 均含三字段，1 条脚本探针错误 `009-server-initial`（误用 `p.gameMode()`，`009b` 重试成功）原样保留；`runClient` 正常停服 `EXIT=0`，日志仅环境噪音（Apricity 调试端口 25321 占用、SKILL.md 非法路径、会话查询超时）无产品异常；`attempt1-failed/`、`attempt2-archived/` 为历史尝试保留。
- 构建/产物：`clean build` `BUILD SUCCESSFUL`（含 deprecation 警告），**46 tests 全过**（0 failures/errors/skipped）；当前 jar **217768 B**、SHA-256 `d0cbccd0044097fe6206fb4560ab5f7d5f2c884d1bd09a88feb6a68b711aaf8c`、**89 条目**，jar 内无调试条目。
- 边界/限制：仅单人 P1+M1、无真实 P2；**未测试持枪**，TACZ 可能取消挥手，勿将本结果泛化到持枪/多人/其他目标；截图 `E01_recovery_particles_third_person_client.png` 的 HUD 仍 `+96%`，**不是完成时间证据**（完成时间以 tick/guard 回读为准）。

## 55. e02-auto-01 E02 女仆自动救玩家实测归档（E02 通过；2026-12-17；作者：MerrySnow）

> 本节归档 `acceptance-runs/e02-auto-01/`（`E02_maid_rescue_notes.md`、`evidence/` 与 PNG）；主代理裁决 **E02 通过**，全 73 唯一 **15 通过 / 54 待测 / 4 阻塞 / 0 失败**，不改早期历史、代码、存档、证据或 EULA。
- 实测（新隔离世界 `acceptance-e02-auto-01`，单人 Dev + 真实绑定女仆 M1）：Dev 真实伤害倒地，M1 同 UUID 从 **6.099 格** 自动趋近到 **2.398 格**（13 tick）；进度连续 **60 tick** 无缺口（tick 1157→1216）；完成即玩家 HP **6.0/20.0（30%）**、`guard=2416`（+1200 tick）、badges 0→2，正常停服重进后 `guard=2416`/`until=0`/HP 6.0 保持。
- 提示/截图：`down` 与 `rescue` 提示 server/client 各仅一次；`E02_maid_rescue_player_client.png`、`E02_maid_approach_client.png`、`E02_maid_rescue_progress_client.png`、`E02_maid_recovered_client.png`、`E02_maid_recovered_stable_client.png`、`E02_book_roster_bound_client.png` 实拍归档。
- 探针记录：保留 `009-server-initial`（误用 `p.gameMode()`，`009b` 重试成功）与 `204-poll-server-00`（重开世界尚未加载）两条探针失败；`171-final-server-state` 误读女仆 UUID 而非玩家 key 已纠正，以 `160-server-post-recovery`、`207-server-reopen-state` 与保存 NBT 回读为准。

## 56. e06-totem-01 E06 玩家目标实测归档（E06 通过；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/e06-totem-01/`（`E06_totem_notes.md`、`evidence/`、`scripts/` 与 PNG）；主代理裁决 **E06 玩家目标满足原矩阵**，全 73 唯一 **16 通过 / 53 待测 / 4 阻塞 / 0 失败**，保留全部历史，不改代码、世界、模型参数或证据。
- 实测（新隔离世界 `acceptance-e06-totem-01`，单人 Dev + 真实绑定 M1 `NoAI=false`，仅一次 `p.hurt(p.damageSources().generic(), 100.0)` 致命伤）：P1 主/副手图腾 **2→1**（主手消耗），HP **1.0**、吸收 **8.0**、`invulnerableTime` **20→0**、无独立物品冷却、`totem_of_undying` 统计 **0→1** 且仅原版图腾激活一次（`regeneration`/`fire_resistance`/`absorption`），未倒地且无 down/rescue 会话；客户端仅 1 个图腾粒子爆发，截图 `E06_rescue_totem_client.png` 实拍激活动画与 `1P / 1M` HUD。
- 救援探针：P1 主动自救返回 `invalid_target`；未倒地时对 M1 发起救援返回 `not_down`；M1 未受致命伤（HP 20、主手图腾 1 未消耗、无效果/无倒地）；`185 status` `ok=true, isError=false`，正常停服退出码 0，终态存档统计 `minecraft:used.minecraft:totem_of_undying = 1`。
- 脚本探针重试原样保留（4 条）：`009-server-initial`（误用 `gameMode()`）、`101-srv-pre-trigger`（数组误用 `.size()`）、`102-trigger-totem`（GameRules 常量名误写，未造成伤害）、`170-give-m1-totem`（Rhino 块内函数作用域），分别由 `009b`、`101b`、`102b`、`170b` 重试成功；其余 eval/status 均含 `isError`/`ok`/`diagnostics`。

## 57. e07-relogin-01 E07 救援中重登实测归档（两种身份单人重开符合预期；E07 仍待测；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/e07-relogin-01/`（`helper/E07_helper_notes.md`、`target/E07_target_notes.md`、各自 `evidence/`、`scripts/`、日志、截图与 `*-analysis.json`，`allPassed=true`）；主代理裁决：helper/target 两种身份的单人重开均符合预期，但**不裁决 E07 通过**，全 73 唯一保持 **16 通过 / 53 待测 / 4 阻塞 / 0 失败**，矩阵/代码/存档/EULA/model 参数未改，未重跑。
- helper（`acceptance-e07-helper-01`，M1 倒地、P1 经队册救援 26/60）：`mc.stop()` 正常停服（exit 0）后新进程重开同一集成服务器世界，`until=608` 绝对值不变、仅单调递减，M1 HP1.0 保持，helper 会话取消（`helper=""`、progress 0、`busy.p=false`），重登后手动再次点 `Revive 0%` 从 0 起完整 60 tick（tick381→441，非续接），恢复 HP6.0/20、`guard=1641`；证据含 560 eval+4 status、5 PNG（含 `E07_rescue_relogin_client.png`、`E07_recovered_helper_client.png`）与旧 19 档 SHA-256 不变。
- target（`acceptance-e07-target-01`，P1 倒地、M1 自动救援 26/60）：同一正常停服重开流程，`until=605` 不变且递减、P1 HP1.0，会话取消后 M1 自动新开进度 0 起 60 tick（tick258→318，非续接，若续接应 tick266 完成），恢复 HP6.0/20、`guard=1518`；431 eval+4 status、5 PNG（含 `E07_rescue_relogin_client.png`、`E07_recovered_target_client.png`）。
- 关键区分：本次是 `runClient` **单人集成服务器随客户端进程 `mc.stop()` 保存并重开**（新进程重开世界清空内存 Aid/会话状态并重载存档）；**不是常驻/专用服务器玩家退出后快速重连**。`Dispatch.onPlayerLoggedOut` 未立即清救援会话，常驻服务器快速重连时旧会话是否残留/误续接/清理时机**未实证**，不能由本结果推断。
- 误判/证据修正：错误 `149-fallback-stop` 为 `mc.stop()` 关停瞬间 RPC 连接重置（WinError 10054），主停服 `150-stop`/`283-stop` 正常，已原样保留于 `evidence/errors/`；helper 驱动旧 heuristic 误报“remaining too small”已由 `E07-helper-analysis.json` 更正说明（`until` 绝对值恒定、剩余递减属正常），非产品失败。
- 截图性质：target 重登后客户端加载帧晚于自动救援 60 tick 完成（tick318），故 `E07_rescue_relogin_client.png`（矩阵指定）及 `E07_relogin_after_target_client.png`/`E07_recovered_target_client.png` **均为完成后的恢复态 HUD**，不是救援进行中证据；进度重置与完整 60 tick 完成以 server 高频采样为准，仅 `E07_relogin_before_target_client.png` 显示 25% 救援中；helper 的矩阵截图为重登后手动救援 progress20。
- 限制与判定：单人集成服、无专用服务器、无真实 P2；H 键为 GLFW 回调、队册为 AUI DOM `click()`；探针失败/失败世界归档于 `archived-attempts/`，新世界重跑未触碰旧存档；eula=false。**E07 仍待测**（需常驻/专用服务器真实验证退出与快速重连语义）。

## 58. e07-logout-02 E07 登出同步清理直接调用回归归档（E07 仍待测；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/e07-logout-02/`（`helper/E07_logout_notes.md`、`evidence/`、`scripts/`、4 张 PNG 与 `build/`）；全 73 唯一保持 **16 通过 / 53 待测 / 4 阻塞 / 0 失败**，不改矩阵/代码/模型参数/EULA/旧存档，未重跑。
- 构建（同跑次 `build/`）：JDK 21 在 `targets/neoforge-1.21.1` 执行 `clean build verifyHotDebug` 退出 0，`BUILD SUCCESSFUL`；6 个测试 XML 共 **53 tests / 0 skipped / 0 failures / 0 errors**；新 jar 218616 B、90 条目、SHA-256 `1b3c2dca700c5d3ed7ae0cb54677902a5bc4b310b03a4e845ee8c2cacc9599a7`，调试类扫描命中 0（`build-summary.json`、`test-results-summary.txt`）。
- 实测（隔离世界 `acceptance-e07-logout-02`，单人 Dev+M1，真实队册 DOM）：`setHealth(1.0)`+非 forced 伤害使 M1 倒地 `until=615`；P1 救援进度 10 时同 tick 直接调用 `Dispatch.onPlayerLoggedOut` 两次：helper 立即清空、progress=0、busyP=false、guardM=0、`until=615` 不变且幂等，P1 仍在线 HP20.0 未被移除；0.45s 后仍未续接。
- 重新救援：再次真实点击 `Revive 0%`，新会话 tick277→337 从 0 起完整 **60 tick**（非续接 10），期间 `until=615` 不变；恢复后 `downs=[]`、`until=0`、M1 HP6.0/20、`guard=1537=337+1200`；191 eval+2 status 均含 `isError/ok/diagnostics` 无失败，正常停服退出 0。
- 边界/判定：§57 所指 `onPlayerLoggedOut` 未立即清救援会话的风险**已加同步清理**（现同步调用 `Aid.onLogout`），但本次只直接构造并调用处理器、未向 `NeoForge.EVENT_BUS` 广播，也不是常驻/专用服务器真实断线或快速重连；该场景**未测**，**E07 仍待测**，不裁决通过。

## 59. e05-timeout-01 E05 超时死亡实测归档（E05 通过；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/e05-timeout-01/`（`E05_timeout_notes.md`、`evidence/E05-analysis.json`、`E05_rescue_timeout_client.png` 与 eval/status 原件）；主代理裁决 **E05 通过**，全 73 唯一 **17 通过 / 52 待测 / 4 阻塞 / 0 失败**，不改源码、历史、EULA 或模型参数。
- 核心数字（新隔离单人世界 `acceptance-e05-timeout-01`）：tick **10100** 唯一伤害倒地 HP1.0、`until=10500`（**400 tick**）；tick **10114** 首次进度1、**10115** 进度2 后 M1 移至同平台距 **39.42 格**坐下隔离，tick **10117** 会话释放 `helper=""`/`progress=0`；tick **10500** 截止超时死亡，死亡统计 **0→1**、掉落仅 `stone×5` 与 `bread×3`、徽记 **0**。
- 重生与重试：`LocalPlayer.respawn()` 后 HP20/food20、背包空、死亡统计仍1，两掉落实体 UUID/数量不变无重复、M1 唯一同 UUID 坐下；旧目标自救 `invalid_target`、未倒地 M1 `not_down`、null 取消 `ok`，均无新奖励/掉落/残留。
- 截图/探针：`E05_rescue_timeout_client.png`（854×480）实拍 DeathScreen“You Died! / Dev was killed”；**525 eval + 6 status** 均含 `isError/ok/diagnostics`，4 条探针失败原样保留（`009/009b/009c/049`，重试 `009d/049b`），首轮 `110-trigger-player-down` 预检中止未造成伤害后 `110b` 成功。
- 异常/边界：`runClient` 后台 shell 包装触及 **600s** 工具超时，但 Java/游戏保持运行，随后 `mc.stop()` 正常退出（`All dimensions are saved`、`BUILD SUCCESSFUL in 10m 46s`、28641 端口关闭），独立退出码文件未写出；仅单人集成服、无真实 P2/专用服务器，不代表其他场景。



## 60. e08-guard-01 E08 防循环实测归档（E08 通过；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/e08-guard-01/`（`E08_guard_notes.md`、`evidence/`、`scripts/`、7 张 PNG 含矩阵指定 `E08_rescue_anti_loop_client.png`）；主代理按 E08 原文裁决 **E08 通过**，全 73 唯一 **18 通过 / 51 待测 / 4 阻塞 / 0 失败**，不改源码、历史、存档、EULA、模型参数，未重跑。
- 首次救援（隔离世界 `acceptance-e08-guard-01`，单人 Dev + 真实绑定 M1，仅单人集成服、无真实 P2）：tick 2408 救起，HP 6.0/20.0，`guard=3608`（2408+1200）；正常停服重进后 tick 3165 回读 `guard` 仍 3608，未被重置/延长（重登不刷新）。
- guard 内 tick 3167 普通致命伤（`invulnerableTime=0` 免疫已消）：不倒地、直接正常死亡一次，`statsDeaths 0→1`，无 down 会话/M1 自动救援，掉落仅原物品 `stone×5`、`bread×3`，DeathScreen 实拍见 `E08_rescue_anti_loop_client.png`；重生后自救 `TeamWire.send("rescue", self, "")` 返回 `invalid_target`，无新会话/奖励，但该结果对任意未倒地玩家成立，**不能单独证明 guard**（核心证据为窗口内致命伤走正常死亡而非倒地）。
- 区分 E01 已有保护期：§54 E01 恢复后对 M1 的重复请求返回 `not_down`（目标未倒地）；本轮自救返回 `invalid_target`，二者语义不同，不互证。
- guard 过期后 tick 3661 再次致命伤倒地（`until=4061`），tick 3728 救起（60 tick）、HP 6.0/20.0、`guard=4928`；`badges` 仍 2 不增、`statsDeaths` 仍 1、背包空、掉落 2 实体同 UUID 未复制、M1 同 UUID/所有权不变。
- 4 次探针异常均原样保留（`009-server-initial`、`009b-server-initial`、`204-poll-server-00`、`207-server-reopen-state`，更正脚本重试成功；`055-pre-rescue-precheck` 误报保留并由 `055b` 通过），276 eval + 6 status 均含 `isError/ok/diagnostics`。

当前摘要：A-H 全 73 唯一 **20 通过 / 49 待测 / 4 阻塞 / 0 失败**（通过 A01、A08、B03、B07、B13、B14、B16、B17、B18、C04、C05、C06、E01、E02、E04、E05、E06、E08、F04、G06；阻塞 A02、A07、B04、C01）；B16 通过见 §63（§44 保留为历史），E04 第二轮通过见 §61、E08 见 §60，未重跑，不改其他条目；仅单人集成服、无真实 P2，不宣称 P2 实测。

## 61. e04-interrupt-01 E04 救援中断实测归档（E04 第二轮通过；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/e04-interrupt-01/`（`E04_rescue_notes.md`、`E04_run_summary.json`、`evidence/`、`scripts/`、`build/` 与 4 张 PNG）；主代理判定 **E04 第二轮通过**，全 73 唯一 **19 通过 / 50 待测 / 4 阻塞 / 0 失败**，不改代码、模型参数、EULA、历史或其他条目，未重跑。
- 中断证据（第二轮，隔离世界 `acceptance-e04-interrupt-01`，单人 Dev+M1/M2）：P1 退至距 M1 **3.5 格**、P1 非致命受伤 **1 点**、M1 传送到距 **30.04 格** 及切救 M2 均立即中断（helper 空、progress 0、busyP=false、M1 HP 1.0 与 until 960 保持），旧进度未续接。
- 恢复：三次中断后手动重试各从零完整 **60 tick** 恢复 HP **6.0**；M1 恢复中切救 M2 时 M1 会话取消、M2 从 0 起 60 tick 恢复 HP 6.0，再救完 M1 60 tick 恢复 HP 6.0；M1 倒地 tick 560→救完 736 共 176 tick < 400。
- 首轮异常（不计通过）：`attempt1-failed/` 中脚本过早断言客户端快照而中止，后因 `getOverworld` 笔误致 M1 超时死亡；该轮及 stop-loss 均单独归档不计入证据。
- 构建/产物：`build/` 新构建 `BUILD SUCCESSFUL`，**58 测试全过**（0 失败/错误/跳过），jar **219849 B**、**91 条目**，jar 内无调试类。
- 截图性质：`E04_rescue_interrupt_client.png` 为**救援进行中**画面（`M1 + 11% · 19s`），**不是中断瞬间**；中断与重置以 server 高频回读为准。仅单人集成服、无真实 P2，不泛化到专属服务器。

## 62. e03-claim-01 E03 救援抢占/互救顺序实测归档（E03 仍待测；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/e03-claim-01/`（`E03_mutual_rescue_notes.md`、`E03_run_summary.json`、`evidence/`、`scripts/`、`build/` 与 4 张 PNG）；主代理裁决：已验证先占、拒绝提示、幂等与单次恢复，**不等于严格同时互救**，**E03 保持待测**，全 73 唯一仍 **19 通过 / 50 待测 / 4 阻塞 / 0 失败**，不改代码、EULA、模型、历史，未重跑。
- 两种冲突顺序（隔离世界 `acceptance-e03-claim-01`，单人集成服，真实 `EntityMaid` M1/M2 绑定 P1 队）：顺序 A 为 M1 自动先救 M2（tick 1858 首次 progress=1），P1 随后请求救 M2 返回 `busy` 且不覆盖/重置 M1 会话，HUD 与队册均提示 "A teammate is already helping"；顺序 B 为 M1 倒地、P1 先建立救援，progress=5 时放开坐下的 M2 并重复同一 P1 请求，helper 恒为 P1、进度未重置。
- 结果与限制：两种顺序均仅单次恢复（HP 6.0/20，guard 为完成 tick+1200，徽记单次 0→2），最终无 down/无 busy、进度逐 tick 线性无缺失；局限为仅单人集成服、无真实 P2/专用服务器，顺序为先后竞争，**同 tick 双向同时互救未验证**（双向互救语义仍待独立实测）。

## 63. b16-sit-02 B16 坐下/重进实测归档（B16 通过；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/b16-sit-02/`（`B16_sit_notes.md`、`evidence/`、`scripts/` 与 PNG）；主代理裁决 **B16 通过**，全 73 唯一 **20 通过 / 49 待测 / 4 阻塞 / 0 失败**；**§44 的 b16-01 未通过记录保留为历史**，不重跑，不改源码/其他状态/历史/EULA/世界/模型参数。
- 实测（隔离世界 `acceptance-b16-sit-02`，单人 Dev + 真实 `EntityMaid` M1）：真实潜行右键坐下后双端 `sitting=true`、NBT `Sitting=true`、`colliding=0`、10 组采样位置/包围盒不变且 `maxStep=0`；坐姿时有效 `go` 不打断坐姿/未起身（Resting→Failed，仍 `sitting=true`）；正常停服重进后 server 姿态、位置、碰撞正常；真实潜行右键起立后再 `go` 移动 4.644 格 `arrived`。
- 两次探针（原样保留）：`009-server-initial`（`p.gameMode()` 非函数，`009b` 重试成功）、`204-poll-00`（重开首轮 server 侧尚未注册，`204-poll-01` 重试成功）；182 eval + 4 status 均含 `isError`/`ok`/`diagnostics`。
- 客户端镜像限制：重进后客户端 `orderedToSit`/`saveSitting` 为 false（TLM 客户端字段未随登录同步），但原版同步的 `isMaidInSittingPose`/`sitting=true`、姿态、位置、bbox、colliding 与 server 一致，以 server 权威回读为准；另限单人集成服、GLFW 回调/AUI DOM 输入、无真实 P2。

## 64. g08-live-02 G08 同窗口实时双向语言切换补测归档（G08 仍待测；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/g08-live-02/`（`G08_live_notes.md`、`run-notes.json`、272 eval+2 status+3 summary JSON、`scripts/`、`build/` 与 15 张 854×480 PNG）；仅补 G08 队册 4 页与设置切换局部证据，非全量通过，全 73 唯一仍 **20 通过 / 49 待测 / 4 阻塞 / 0 失败**，不改历史/代码/模型/EULA/状态。
- 构建/协议：JDK 21 `clean build verifyHotDebug` `BUILD SUCCESSFUL`，**61 tests** 全过；jar **220802 B**、SHA-256 `b11d40af…`、**92 条目**（无调试类）；新隔离世界 `acceptance-g08-live-02`、单人 Dev、`eula=false` 未改，端点 28641、首条 client eval `AutoJS.background(true)`；**90 条保留探针错误**（`006-poll-server-00..89` 调用不存在的 `IntegratedServer.getDifficulty()`，世界已就绪，首读 `012-server-state` 成功），其余 eval 无业务失败；正常 `mc.stop()` 退出 0、options/HUD 配置恢复。
- 同窗口双向切换：同一从未关闭/重开的 `TeamBookScreen`（identityHash **1911904857**）经语言 API+`reloadResourcePacks` 实时 `en_us→zh_cn→en_us`；每轮遍历 4 页签（标题/active class/DOM 文本切换并回 Settings），设置页 `cmd6` 英文/中文标签循环往返并恢复原值，无需重启客户端。
- 区分/限制：旧图（`locale-10`/`display-11`/`g08-ui-01`）的页签残留/重开或重载画面不属本次同窗口切换证据；本次以同 identityHash 双向回读与逐页截图为准。未覆盖全量缺失键/raw key 扫描、轮盘/HUD/通信/标记/救援提示、长文本换行/省略/溢出，仅单人集成服；**G08 保持待测、不记通过**。

## 65. c07-view-01 C07 旁观/观察者模式单人子场景归档（C07 仍待测；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/c07-view-01/`（`C07_view_notes.md`、`evidence/`、`scripts/`、2 张 PNG）；仅单客户端 Dev 子场景，**不宣称 C07 通过**，不改代码/EULA/模型/历史，未重跑；全 73 唯一仍 **20 通过 / 49 待测 / 4 阻塞 / 0 失败**。
- 实测（隔离世界 `acceptance-c07-view-01`，单人 Dev，无真实 P2）：生存经真实 V 建标后用真实 H 切旁观查看该标记，地图只读、无 Assign/Remove 写按钮（`buttonCount=0`，`Spectators have read-only access`）；旁观下 `mark`/`unmark`/`assign`/`ready`/`cancel`/`pulse` 均返回 `result=spectator`，server 标记与 signals 完全未变。
- 恢复与限制：切回生存无延迟重发/轮盘，地图按钮恢复且可正常 Remove/重建；仅单人集成服、GLFW/API 与 AUI DOM 输入，未声明其他操作的服务端权限已覆盖，缺真实 P2 旁观查看 P1 共享标记与跨玩家同步。
- 3 条探针异常原样保留：`010-server-initial`、`043-map-dom-spectator`、`047-h-close-book-spectator`（脚本错误，重试成功）；**C07 保持待测**。

## 67. 新手引导文案重写与中英排版复测（局部验证；2026-12-24）
- 按用户给出的原句设置首次打开平板“现在我该创建自己的战术小队了。”与首次编入“队长，我们可以通过你的指令轮盘来协作配合。”；同步重写中英文手册、进度、悬浮提示和物品 Tooltip，去掉闲聊式、故事化和卖萌表达。仅 NeoForge 1.21.1 文案及对应 README 说明变更，未改引导逻辑。
- JDK 21 执行 `clean build verifyHotDebug --offline --console=plain`，`BUILD SUCCESSFUL`；112 tests / 0 failures / 0 errors。
- 重启客户端，AutoJS 1.0.2 / Rhino，端点 28641，隔离世界 `tt-copy-final-2412`。后台鼠标保护保持开启，回读 `isMouseGrabbed=false`。真实使用物品打开平板、创建小队、生成并编入女仆，中文底栏逐字显示上述两句，854×480 截图未见截断。
- 检查中文手册开始页、编成页、无人机页；英文同页及无人机长文区域无横向溢出，滚动区回读 `scrollHeight=366`、`clientHeight=307`。英文资源重载首张截图包含加载遮罩，等待完成后重拍确认。两个物品的真实 Tooltip 组件均有完整翻译，最长行 275 像素。
- 2026-12-25 补测（NeoForge 1.21.1，AutoJS 1.0.2 / Rhino）：删除获得平板的对白后，在隔离世界 `tt-no-pickup-2512` 用 server `item replace` 发放平板，`field/tablet` 进度已完成，client `TeamWire.state()` 无 `lesson`。用 `KeyMapping.click` 首次打开，`feedback` 显示 `Me  /  Now I should create my own tactical squad.`。
- 本项仅为文案和局部 UI 复测，不改变 G08 或其他验收条目状态。恢复 `en_us`，正常 `mc.stop()` 关闭客户端；临时脚本、截图和两个文案测试世界均已清理。

## 66. c07-policy-02 C07 旁观策略/限流间隔单人补测归档（C07 仍待测；2026-12-17；作者：MerrySnow）
> 本节归档 `acceptance-runs/c07-policy-02/`（`C07_policy_notes.md`、`evidence/`、`scripts/`、`build/` 与 2 张 PNG）；仅单客户端 Dev 旁观策略与限流间隔子场景，**不宣称 C07 通过**，不改代码/EULA/模型/历史，未重跑；全 73 唯一仍 **20 通过 / 49 待测 / 4 阻塞 / 0 失败**。
- 实测（隔离世界 `acceptance-c07-policy-02`，单人 Dev，无真实 P2）：旁观只读地图 `buttonCount=0`、HUD `Spectators have read-only access`；相邻发包 24–28 tick（>RATE_WINDOW=20）全程无 `rate_limited`，`refresh` 成功（seq=3）、8 个写请求（`formation`/`hold`/`disband`/`chatter`/`unmark`/`assign`/`support`/`rescue`）均返回 `result=spectator`、server 队/标/点/signals 未变。
- 恢复与限制：切回生存后 client 无延迟重发、`formation` 改 `column` 与地图 `Remove` 均 `ok`；仅单人集成服、GLFW/API 与 AUI DOM 输入，缺真实 P2 旁观查看 P1 共享标记与跨玩家同步；**C07 保持待测**。
