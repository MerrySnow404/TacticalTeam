# Tactical Team 验收矩阵

## 当前执行方式

只检查本次改动影响的行为。已有结果仍适用时直接引用，一个场景可以同时说明多条规则。

- 游戏规则用相应的单测或模拟玩家检查；游戏内操作用 AutoJS，集成服即可。只有验证跨端显示或专服特有行为时才使用对应环境。
- 记录实际操作和结果。界面按需截图，构建直接看产物和测试输出。运行时按 [开发规范](../AGENTS.md) 检查返回值、隔离存档并保持后台释放鼠标。
- 观察到与策划不符的行为才算功能失败。没有执行或工具报错就说明实际情况，不推定功能失败，也不自动生成补测任务。

## 队册与发布专项（2026-12-22，p2-01）

G03 本轮通过：两端两人三女仆两标记，验证无队引导、邀请拒绝后再加入、四页导航、重开、队员确认后队长同页实时更新和设置同步。证据见 [实机记录](AUTOJS_ACCEPTANCE_REPORT.md)。H03 本轮已验证无调试依赖的成品 JAR 客户端启动；H04 仅核对客户端和包内资源；H05 专服连接与最小流程待用户接受 EULA 后实测。见 [交付记录](FINAL_STATUS.md)。以下场景库保留历史计数。

## 多人协作专项（2026-12-22，p1-01）

双端对照地图五类标记，获救后检查伙伴标记 ID 和过期时间。三槽分别检查本人撤回、拒绝越权、未确认点不参与、两点同 tick 和旧会话拒绝。补给检查最近目标、等距 UUID、首个食物槽、治疗上限及失败不消耗。救援者与被救者分别断线，确认进度清零、倒地期限不变，重连可重新救援。M1A2 由另一名队员驾驶并授权，队长只能接替、不能代授权；危险地面先停火，安全后让座，两端座位表一致。详见 [p1-01 实机记录](AUTOJS_ACCEPTANCE_REPORT.md)。所列专项通过不替代历史场景中其他未执行分支。

## 跟随和权限专项（2026-12-22，p0-02）

转交前由队长对另一主人已守护的女仆下驻留，转交后应解除越权驻留但保留主人守护。模拟队长离线，确认在线主人的女仆按 0° 常态跟随，新集合返回 `leader_offline`；恢复在线后以当前队长朝向分主人跟随。对三种阵型检查集合目标固定、到达后分别跟随各自主人；同 tick 换主、解绑重编以及离队、踢出、解散时检查旧命令和锚点清理。规则验证见 [p0-02 实机记录](AUTOJS_ACCEPTANCE_REPORT.md)，非多人网络验收，不修改历史场景状态。

## 历史场景与证据索引

以下保留原编号和记录供查阅。场景中的人数、设备、存档、截图名和步骤是复现示例，不是统一前置条件。过去的状态和统计只对应当时的测试范围。

> 2026-12-21 `p0-01`：A09 分开验证发邀请和接受时的容量；B10–B12 区分集合目标与到达后的分主人跟随；F03 验证消耗食物治疗，而非转移物品。五项仍待测。女仆自动发现另按策划 §9.1 补测：区块保持加载，分别验证主人异维、离线时无新增以及同维返回后恢复，见 [AutoJS 报告](AUTOJS_ACCEPTANCE_REPORT.md)；模拟离线不替代真实联机，不增计通过项。

> 2026-12-21 第二阶段收尾：73 项累计 **35 通过、33 待测、4 阻塞、0 失败、1 豁免**。按 §2 各编号统计，非最终包全量回归。第二阶段原 16 项中 15 通过，G07 按用户要求豁免，不作通过。B08/F06 允许模拟玩家，仅属本阶段规则验证，不计真实多人验收。见 `acceptance-runs/phase2-01/`、`phase2-03/` 与 [AutoJS 报告](AUTOJS_ACCEPTANCE_REPORT.md)。
>
> 下列 12 月 17 日及第一阶段的统计和各项既有证据均为历史，若与第二阶段状态不同，以本段和 §2 的状态为准。
> 2026-12-14/15/16/17 的 AutoJS 记录均只覆盖单客户端路径（`regroup-38b` 为单人 Dev + 3 只真实女仆，`regroup-40` 为单人 Dev + 1 只真实女仆，`boat-41`、`boat-42b` 为单人 Dev + 3 只女仆）；未启动专用服务器、未执行完整 73 项。2026-12-14 第二次烟测前执行过 `clean build`（39 tests），但构建/单测与烟测都不作为完整运行通过。证据见 [AUTOJS_ACCEPTANCE_REPORT](AUTOJS_ACCEPTANCE_REPORT.md)。

- 适用产物：`tacticalteam`
- 主验证 target：`neoforge-1.21.1`（`ci.java=21`，Gradle 8.14.4）
- 编写日期：2026-12-14
- 覆盖：73 项（A 12 / B 18 / C 8 / D 8 / E 8 / F 6 / G 8 / H 5）。截至 2026-12-17，A01/B03/A08（roster-15）、F04（callboat-18 结合 17b/c/d 与 boat-05）、C04/C05（markers-13 与 feedback-18 共同证据）、C06（bounds-19、c06-edge-01 与 c06-feedback-01 共同证据）、B13（sneak-21e）、B14（obstacle-22）、B07（regroup-38b 配合 regroup-40）、B17（boat-41 配合 boat-07）、B18（boat-42b）、G06（g06-hudscale-01）、E01（e01-fx-02 配合 e01-player-rescue-01）、E02（e02-auto-01）、E06（e06-totem-01）、E05（e05-timeout-01）、E08（e08-guard-01）、E04（e04-interrupt-01）、B16（b16-sit-02）记通过（20 条）；A02/A07/B04/C01 因缺真实第二玩家记阻塞（4 条；B04 原前置明确要求 P2，b04-25 仅为单人 Dev 验证，不能替代 P2）；无失败条目（boat-06 的 B17 历史失败保留不改写）；其余 49 项待测，合计 **49 待测 / 4 阻塞 / 0 失败 / 20 通过**（A-H 共 73 唯一）。不能把 boat-41 的三张 PNG 当作状态面板截图：它们只是第一人称世界视角，女仆 aboard/wait_seat/follow 证据来自 server/client JSON 回读（`_board2_polls.json`、`036-full-hud-snapshot`、`077-final-hud`）。A01/B03/A08 为 DOM/TeamWire 脚本路径、F04 为 DOM click，原矩阵未要求物理鼠标，不增设前提；C04 的 ≤5 tick（250ms）系事后比较口径、非原矩阵保证；C05 保留 markers-13 删除补建与 feedback-18 上限 HUD 共同证据，非替换。C06 依原矩阵判定通过：bounds-19 历史缺口保留；c06-edge-01 补真实 V 四方向建标、地图 4 方向不越界/删除与带有效标记重登保持；c06-feedback-01 在新隔离世界验证服务端修复已进入当前代码（`Markers.java` 的 `MarkersPickRules.pickFailure` 与 `MarkersPickTest` 5 用例；盘上测试结果 46 tests / 0 failures），真实 V/TeamWire 越界返回 `out_of_bounds` 且不钳制、count/id 不变，HUD 英文 `Outside world bounds`/中文 `位置超出世界边界`，普通空中 `no_target`，Spyglass 未加载射线 `no_target` 且不强制加载；地图“不闪烁”仅有多次截图/DOM 采样证据而非帧级仪器，作为既定观察边界。B13 依原矩阵“移速降低”文字（无固定 0.5 数值要求）判定，21e 实测 0.303x 且慢于站立满足；最早 21b/21c 历史失败保留不改写。B14 依原矩阵“15 秒无进展则判定失败”等文字判定（300 tick 失败、墙完好不穿越、拆墙重发到达，无无限抖动且无自动重试循环），不额外要求 `nav.isStuck=true`；初轮脚本 pick 前因 `teleportTo` 5 参不存在中止，正式结果为改用 `tp` 后第二轮。B04 原前置明确要求 P2 有一只在线、同维度、距 P2 8 格内、已驯服但未编入的女仆 M4；b04-25 在既有隔离世界 `acceptance-regroup-38b` 仅由单人 Dev 验证：Mira 设 dusk、解绑 Sora 后 M4 编入默认 `dawn`、女仆数 2→3、未复制 dusk，正常停服重登后 M4 仍 `dawn`、3/3、世界女仆 4 只无重复；M4 为 server 世界生成的真实 `EntityMaid`（NoAI=true）。单人验证结果保留，但不能替代真实第二玩家 P2，故 B04 记阻塞（缺真实第二玩家），详见 §37。各节历史统计仅作历史；最新证据见本文 §24–§37 与 C06/G06 条目，以及报告 §43–§46、§48–§49（sneak-21e 使 B13 通过，obstacle-22 使 B14 通过，regroup-38b 使 B07 通过，regroup-40 补 B07 不可达失败恢复，signal-22 为 D01/D02/D03/D05/D07/D08 补单人部分证据但不改状态，boat-41 使 B17 通过，boat-42b 使 B18 通过，c06-feedback-01 使 C06 通过；报告 §43 的 b04-25 仅保留单人验证结果、B04 记阻塞；报告 §44 的 b16-01 仅补 B16 坐下/起立/再坐历史局部实测，B16 已由 b16-sit-02 补重进/起立再 go 并记通过；报告 §45 的 g08-ui-01 仅补 G08 空队态与 13 个 HUD 设置值中英本地化局部实测，G08 整项保持待测；报告 §46 记录 G06 HUD 缩放实测通过；报告 §48 记录 C06 修复后回归通过；报告 §49 记录 c02-entity-01 单人 C02 子场景证据，C02 仍待测、不计状态）；C06 证据见 `acceptance-runs/c06-edge-01/C06_edge_notes.md` 与 `acceptance-runs/c06-feedback-01/C06_feedback_notes.md`。此外，`acceptance-runs/g05-hud-01/G05_hud_visibility_notes.md` 为 G05 追加 2026-12-17 新隔离世界 `acceptance-g05-hud-01` 的 AutoJS 部分实测（J 键 full→compact→hidden→full、hidden 无 HUD DOM/原位置 AUI 无命中、non-default hidden 重登保持、安全牛近战与 ChatScreen/TeamBookScreen 代理下仍 hidden、配置恢复；真实 NPC/女仆对话与 OS 物理键盘未验证），G05 保持待测、不计入通过数，详见 G05 条目。此外，`acceptance-runs/c03-resource-01/C03_resource_notes.md` 为 C03 追加 2026-12-17 新隔离世界 `acceptance-c03-resource-01` 的 AutoJS 局部实测（新建世界、空 chest 空/含物时 server/client 资源标记一致、地图 UI 只读且 Assign/Remove 不打开容器或转移物品、正常按键破坏后 server/client/map 无幽灵、清理恢复），箱内资源未做耗尽、仅破坏方块子项，未验证 P2 共享/交互与重进，C03 保持待测、不计入通过数。此外，`acceptance-runs/e05-timeout-01/E05_timeout_notes.md` 与 `evidence/E05-analysis.json` 为 E05 记通过（2026-12-17 新隔离世界 `acceptance-e05-timeout-01`，单人 Dev + 真实 M1：tick 10100 倒地、10114 进度 1/2、10115 于 39.42 格外隔离、10117 会话释放、10500 死亡一次、死亡统计 0→1、掉落 stone×5/bread×3 无重复、badges=0、重生无残留）。此外，`acceptance-runs/c01-point-01/C01_point_notes.md`（作者 MerrySnow；2026-12-17 新隔离世界 `acceptance-c01-point-01`、单人 Dev）为 C01 追加点位标记单人子场景证据：真实 V 键（GLFW 回调路径，非 OS 物理键盘）建标 id `1863a181-564c-4021-b1e9-381d28bdc56a`、kind=place、坐标/维度/作者/TTL 字段 server/client 一致；Field map 行与 pin 1 一致；同点重复 V 返回 `duplicate` 不增 ID；地图 `Remove`（DOM click，非 OS 物理鼠标）后 server/client/map/world 无标记；队长 `Disband` 后 server/client 清 marker 持久键、旧标记 unmark 返回 `not_in_team`。缺真实 P2 队内共享、非队员不可见、双方删除同步与退出重进，C01 保持阻塞、该单人证据不计入通过数；当前总统计 **20 通过 / 49 待测 / 4 阻塞 / 0 失败**。
> §5–§10 中出现的 71 待测 / 2 阻塞 / 0 通过与 69 待测 / 2 阻塞 / 2 失败 / 0 通过均为 boat-06 前历史值；当前以本条、验收矩阵各项状态为准，合计 **49 待测 / 4 阻塞 / 0 失败 / 20 通过**（报告 §47 为 G05 局部补测归档 57/4/0/12，G05 仍待测）。报告 §43–§45 分别为 B04 阻塞、B16 已通过（b16-sit-02）及 G08 局部实测归档；G05 条目补充的 g05-hud-01 为局部实测、G05 仍待测；C06 修复后回归见 `acceptance-runs/c06-feedback-01/C06_feedback_notes.md`（原补测见 `acceptance-runs/c06-edge-01/C06_edge_notes.md`）与报告 §48（报告 §49 归档 c02-entity-01 单人 C02 子场景，C02 仍待测、计数不变），地图闪烁证据为多次截图/DOM 采样而非帧级仪器，作为既定观察边界；历史小节中的旧统计仅作历史。此外，`acceptance-runs/h02-metadata-01/h02-metadata-notes.md` 为 H02 追加 2026-12-17 当前磁盘 jar 只读元数据核验：`Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` 217282 B、sha256 `48a357f8bf27f14de11c9b4029f181cd45ce7fc661040ccf1eb1bd4a254f66fe`、89 条目，直接解包 metadata 与配置/模板逐字段对比 `metadata-compare.json` 40/40 `all_match=true`，无调试依赖/无 universal 混装，5 项依赖均 `required`/`BOTH`（`neoforge [21.1,)`、`minecraft [1.21.1,1.21.2)`、`touhou_little_maid [1.5.4-neoforge,)`、`tacz [1.2.0-hotfix2,)`、`apricityui [1.3.2,)`）；缺矩阵截图 `H02_mod_metadata_artifact.png`，未干净安装/运行、未启动游戏/AutoJS，H02 保持待测，不计入通过数，总统计 **20 通过 / 49 待测 / 4 阻塞 / 0 失败**。

2026-12-21 第一阶段已将 A10、B01/B02、B08、D04、D06、F02 与策划规则对齐；B09 移动取消使用队册 `cancel_move`（`one`），区别于信号 `cancel`。本轮单客户端证据见 `AUTOJS_ACCEPTANCE_REPORT.md` 第一阶段回归与 `acceptance-runs/phase1-01/`，不替代原矩阵多人或完整场景，不增加通过数。

### Limitless Vehicle 可选兼容补充验收（不计入 A01–H05 共 73 项）

前置：NeoForge 1.21.1，`ywzj_vehicle` 0.6.3 和其声明依赖已加载；使用独立世界。另在不安装该可选模组的客户端确认启动与原版船只乘降。

- 动态选座：回读实际座位表和乘客实体 ID。Hiace、MRZR4 和大型车接近车体上车；ZTZ99A 等混合座位只选普通乘客位，解绑后不得回抢操作位，其他女仆补乘；单座或只有武器副座时不登乘。无人机不随乘。
- 旋翼/固定翼：落地才自动登机；主人在空中离开时保持乘坐、等待着陆；落地后脱离。区分脚本升空夹具和真实飞行。
- 客户端：乘坐时按 J 离车不改变 HUD 模式。其他重叠键由载具优先处理，不冲突的归队按键仍可用。残骸不能触发空船支援或消耗冷却。

- 呼叫船只：准备一条附近空的 assault boat，支援 3 应成功并创建该舰船实体标记；回读 UUID、位置、乘客和船体状态，确认模组没有瞬移、改方向或改速度。坦克、飞机与已载客舰船不能作为空船候选。
- 乘降：真人玩家先驾驶 assault boat，跟随中的在编女仆应在有空座时登船。满座后女仆保持 `wait_seat`、不叠坐/传送；玩家或另一乘客下船后女仆自动补乘。主人离开舰船后女仆安全下船并继续跟随；所有权、装备、船体状态不变。
- 权限与移除：非主人驾驶舰船不得吸引女仆；其他队伍的女仆不得登船；舰船摧毁时检查女仆安全脱离。

只在真实加载该模组的 NeoForge 游戏实例通过 AutoJS 记录 server 状态和截图后才可记兼容通过；纯编译不算实机验证。

### 可选机枪手岗位专项（策划 §8.1–8.4，验证中，不计入 73 项）

`mg-01` 已有四车分座、授权、紧急停火、M1A2 遮挡与原生射击、单人接替、解绑候补和无载具回退的单人证据，详见 [AutoJS 实机报告](AUTOJS_ACCEPTANCE_REPORT.md)。普通乘降与机枪手结果分别记录。

| 编号 | 场景与通过条件 | 状态 |
| --- | --- | --- |
| MG01 | 未装载具模组、扩展关闭、旧存档或新编入：不占武器位；普通乘降、原版船和步战守护不变。 | 待测 |
| MG02 | 四款候选车逐一核对 §8.1 的部件和挂载。ATV Coyoto 无普通副座，扩展关闭时不登乘，开启且指定机枪手时可入合格枪位但不自动开火。普通乘员不进枪位；指定机枪手优先于自动分配，同级按编成顺序；无合格枪位回退普通座或等位。错误挂载、同名主炮位和未知车型不得获权。 | 待测 |
| MG03 | 守护已开时登位仍待命。主人在岗后明确授权才可交战；关闭守护或紧急停火立即停止，保留座位。冷却中仍可停火，重复请求不多射；切换载具、重登不重放授权。 | 待测 |
| MG04 | 有效敌对目标进入、离开射界及被遮挡，穿插友军、队友女仆和中立实体；只在条件满足时调用原生机枪，弹药、冷却和损伤服从载具。缺弹不生成子弹，标记和同步信号不触发射击。 | 待测 |
| MG05 | 玩家通过原生换座申请接替：先停火，再换普通座或安全离车；不安全时保持停火并提示，不能强制弹出或抢回。双方同时请求只产生一个操作员；非主人含队长不得授权。 | 待测 |
| MG06 | 换主、解绑、退出、离线、异维、倒地、驾驶员变更、座位损毁和载具销毁分别触发撤权；核对恢复后无残留操作、无旧请求生效，不能重登专用位。 | 待测 |
| MG07 | 中英文核对岗位、实际座位、待命、交战、缺弹、让座与不可用原因。载具默认冲突键仍优先；不改键也能在车内授权和停火，不新增队册页签。 | 待测 |

## 2. A–H 场景库（历史记录）

### A. 队伍生命周期与权限（A01–A12）

#### A01 空队创建

- 前置：隔离环境就绪；P1 在线、无队伍、无女仆；世界为新建世界。
- 操作：P1 打开队册执行“创建队伍”（无需命名，T1 仅作记录代号）；重复执行一次；server 回读。
- 期望：首次创建成功，P1 为队长，成员仅 P1，女仆数 0；队册与 HUD 显示队伍状态；重复创建被拒且不产生第二支队伍；client 无报错。
- 权威回读：server `{team:{id,leader:P1,players:[P1],maids:[]}}`；`isError=false`、`ok=true`；client 截图只作显示证据。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§5.1、§10、§28）；`acceptance-runs/roster-01/`、`acceptance-runs/roster-15/`。roster-15 新建隔离世界 `acceptance-roster-15`（seed 20261215，Survival/NORMAL）；队册空态只有 `Create squad`，经 DOM `Element.click()` 创建 `result=ok/action=create`，`team=5499a27f-7e7f-4b28-baa9-90d90e12ffbc`、leader=P1、players=1、maids=0，server 回读 `teamCount=1` 一致；重复 `create` 返回 `already_in_team`，server 仍 `teamCount=1`、同 team id、players=1、maids=0；队册与 HUD 截图 `A01_empty_team_client.png`（43906 B）、`A01_empty_team_hud.png`（286508 B）。原矩阵未要求物理鼠标，DOM 点击建队与重复拒绝、server 回读、队册/HUD 显示均满足，记通过。

#### A02 邀请、接受与拒绝

- 前置：T1 仅 P1；P2/P3 在线且无队伍；P1 在服务器 tick T 邀请 P2、P3，`until=T+600`；操作发生在 `T < now < until`。
- 操作：P2 在队册接受；P3 在队册拒绝；server 回读；双方查看队册/HUD。
- 期望：两份邀请各到达一次；P2 接受后入队且为成员、邀请消费；P3 拒绝后仍无队且邀请消费；成员数为 2；女仆归属/编成和现有成员数据不变；双方 UI 同步；无重复成员；P1 只收到一次入队通知，拒绝不触发入队通知。
- 权威回读：接受前 server `invitation(P2/P3)=Invite(T1,T+600)`；操作后两者邀请均为 null/已消费；`team.players` 只含 P1/P2、P2 `teamId=T1`、P3 `teamId=null`；女仆/其他队伍数据前后深比较一致；`isError=false`。
- 状态：阻塞
- 证据/阻塞：`AUTOJS_ACCEPTANCE_REPORT.md` §37 已确认队册实现接受/拒绝入口，`Roster.decline` 有效拒绝与超时分支由41项单元测试覆盖；但端到端接受/拒绝必须有真实P1/P2同时在线，当前只运行单客户端集成服务器，不能用脚本假玩家替代。界面及服务端网络路径未实测，获得第二真实玩家后补测。

#### A03 邀请过期

- 前置：T1 仅 P1；P2 在线、无队伍；P1 在服务器 tick T 邀请 P2，`until=T+600`。
- 操作：在 `now=T+599` 回读邀请；在 `now=T+600` 回读邀请并让 P2 接受；再次尝试重复接受；观察旧邀请界面。
- 期望：`T+599` 时邀请存在且可接受；`T+600` 时邀请已失效（有效区间不含端点）；P2 接受被拒、不入队；成员数仍为 1；邀请不可复用；无幽灵邀请残留。
- 权威回读：server `invitation(P2,T+599)=Invite(T1,T+600)`；`invitation(P2,T+600)=null`；`team.players.length=1`；`P2.teamId=null`；`isError=false`。
- 状态：待测

#### A04 队长转交

- 前置：T1 中 P1 为队长、P2 为成员；P3 在线、无队伍；P1 已向 P3 发出未消费邀请。
- 操作：P1 将队长转交 P2；P3 尝试接受 P1 的旧邀请；P2 重新邀请 P3；P3 接受；P1 立即尝试解散和移除成员；server 回读。
- 期望：队长即时切换；P1 权限立即失效；转交时旧邀请立即撤销，P3 接受旧邀请被拒；P2 重新发邀后 P3 可入队；P1 的解散/移除被拒；双方 UI 即时更新；无需重登。
- 权威回读：server `team.leader=P2` 与双方 role；转交后 `invitation(P3)=null`；P2 新邀请记录；P3 `teamId=T1`；P1 的解散/移除成员返回拒绝原因。
- 状态：待测

#### A05 队员退队

- 前置：T1 中 P1 为队长、P2 为成员；P2 有 M2、M3 两只已编入 T1 的女仆。
- 操作：P2 退队；server 回读；P1 对 M2 下“集合”；P2 重进。
- 期望：P2 离队；M2、M3 的编成随 P2 离队撤销，主人仍为 P2；两只不再响应队伍指令；P1 侧女仆数与成员数同步减少；P2 重进后仍无队；其他成员状态不变。
- 权威回读：server `team.players`、P2 `teamId=null`、M2/M3 的 `owner/teamId`；对 M2 的队伍指令返回拒绝；P2 重进后回读一致。
- 状态：待测

#### A06 解散队伍

- 前置：T1 中 P1 为队长、P2 为成员；P3 在线、无队伍；P1 已向 P3 发出未消费邀请；队内共 3 只女仆、2 个标记。
- 操作：P1 解散队伍；P3 尝试接受旧邀请；P2 尝试用旧队册/旧邀请操作；双方查看标记与 HUD。
- 期望：队伍删除；两人 `teamId` 清空；女仆全部释放；标记与共享数据清理；解散时立即撤销旧邀请，P3 接受被拒且保持无队；无残留 HUD；队伍不可恢复。
- 权威回读：server 两人 team 均为 null；队伍标记数为 0；女仆 `teamId=null`；`invitation(P3)=null`；`P3.teamId=null`；`isError=false`。
- 状态：待测

#### A07 越权操作

- 前置：T1 中 P1 为队长、P2 为成员；P3 为非成员；P2 有 1 只女仆。
- 操作：P2 依次尝试邀请 P3、移除 P1、转交队长、解散队伍、修改队伍设置；P3 尝试队伍指令、标记共享和写入队册。
- 期望：每项均被拒绝并给出原因；无任何状态变化；无部分写入；P2/P3 的 UI 不进入临时成功态；日志无异常。
- 权威回读：操作前后 server 快照逐字段深比较一致（忽略 tick 等易变字段）；返回拒绝码/原因；`isError=false`。
- 状态：阻塞
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§5.2）。无真实第二玩家，无法构造 P2/P3 的邀请/移除/转交/解散/设置越权；`bogus_action` 只返回 `invalid_action`，不是越权证据。

#### A08 每玩家 3 女仆上限

- 前置：P2 已有 3 只编入 T1 的女仆；第 4 只在线、同维度、距 P2 8 格内、已驯服但未编入；上限固定为每人 3 只。
- 操作：编入第 4 只；对第 4 只下指令；移除 1 只编成后再次编入。
- 期望：第 4 只被拒绝并明确提示“每人最多 3 只”；前 3 只状态不变；计数保持 3；移除后可编入，计数回到 3。
- 权威回读：server 统计 `owner=P2 且 teamId=T1` 的女仆数为 3；第 4 只 `teamId=null`；移除后的集合与数量。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§28）；`acceptance-runs/roster-15/`。真实 EntityMaid M1/M2/M3 先经 TeamWire bind 编入（server count 3、id 集合不变）；第 4 只 M4 `bind` 返回 `maid_limit`（client `result=maid_limit/action=bind`），server 仍 3 只且 id 完全相同，队册反馈 `Limit: 3 companions per player`，截图 `A08_maid_limit_client.png`（52601 B）；对 M4 下达 `hold`（scope=one）返回 `not_bound`，未进入队伍；解绑 M1 后 `bind` M4 返回 `ok`，server 最终 M2/M3/M4 共 3 只、M4 group=dawn（默认），client 同步 3 只，截图 `A08_maid_limit_after_swap.png`（52241 B）。第 4 只拒绝、明确反馈、原 3 只不变、计数 3、移除后可再编入与权威回读全部满足；原矩阵为每玩家上限，不额外要求物理鼠标，记通过。

#### A09 每队 4 玩家上限

- 前置：P1 为队长，P2、P3 在队；P4、P5 在线无队。以下两轮独立执行，记录邀请的 `until`。
- 操作一：P4 入队凑满 4 人，确认队册无邀请候选；P1 通过 TeamWire 尝试邀请 P5。腾出名额后重新邀请，P5 接受。
- 操作二：3 人时先邀请 P5，再邀请并接纳 P4。P5 在有效期内尝试接受；腾出名额后在原期限内重试，不重发邀请。
- 期望：第一轮发邀请时、第二轮接受时分别返回 `team_full` 并提示满员，原 4 人不变、P5 无队。第一轮不产生邀请，第二轮原邀请保留且不延期。两轮腾出名额后均可成功加入，邀请消费，人数回到 4，任何时刻不超过 4。
- 权威回读：server `team.players`、P5 `teamId`、`invitation(P5, now)` 及截止时间；client `candidates`、请求结果与提示；`isError=false`。
- 状态：待测

#### A10 所有权变更

- 前置：T1 中 P1、P2；M1 主人为 P1；P2 原本无 M1 控制权。
- 操作：P1 通过原模组将 M1 所有权转给 P2；双方尝试对未重新编入的 M1 发令；P2 按编入条件重新编入 M1、驻留并改为晚星组；P1 尝试修改分组及守护；server 回读。
- 期望：M1 主人变为 P2，首次检测差异的 `reconcile` 返回 true 并移除旧编成，再次检查为 false；重编前双方指令均被拒，重编后仅 P2 可改组和守护，P1 不保留原主人权限（若为队长仍有全队移动权）；M1 实体不复制、背包不变。
- 权威回读：server M1 `owner/teamId/group`、最近指令与状态、`reconcile` 返回值；P1 指令拒绝原因；实体数量。
- 状态：待测

#### A11 退出重进持久化

- 前置：T1 有 2 名真实玩家、3 只女仆、2 个标记；至少有 1 只编入晚星组，其余保持默认晨星组；HUD 缩放非默认。
- 操作：P2 退回主菜单再重进（不重启服务器）；server 在重进前后各取一次快照；client 打开队册、标记和 HUD。
- 期望：队伍、角色、女仆归属、标记、编组、HUD 设置全部恢复；无重复成员/女仆/标记；无幽灵实体；服务端无重复注册。
- 权威回读：重进前后 server JSON 深比较一致（忽略 session、tick 等易变字段）；女仆与标记数量；`isError=false`。
- 状态：待测

#### A12 服务器重启持久化

- 前置：同 A11；执行正常停服。
- 操作：停服→启动→P1/P2 重进；server 取重启前后快照。
- 期望：持久数据一致；邀请、准备、救援等临时会话安全失效；同步 / 支援冷却按服务端记录恢复，不因重启刷新；存档无损坏。
- 权威回读：停服前与重启后的 server JSON；临时会话为 absent；服务器日志无异常/无数据损坏。
- 状态：待测

### B. 指令、跟随与载具（B01–B18）

#### B01 晨星组编组与范围

- 前置：T1 有 2 名玩家、3 只女仆；三只初始均为默认晨星组（`dawn`）。
- 操作：各自主人将三只编入晨星组；队长以 `scope=dawn` 下达集合；server 回读 3 只；P2 查看女仆界面。
- 期望：三只 `group=dawn`；`scope=dawn` 作用于全队三只；晚星组不受影响；队册与女仆 UI 显示一致；重进后保持。
- 权威回读：server 每只 `group=dawn`；`select(actor,"dawn",null,true)` 返回三只；`scope=dusk` 不包含这三只。
- 状态：待测

#### B02 晚星组编组与范围

- 前置：T1 有 2 名玩家、3 只女仆；三只初始均为默认晨星组（`dawn`）。
- 操作：各自主人将三只编入晚星组；队长以 `scope=dusk` 下达集合；server 回读 3 只；P2 查看女仆界面。
- 期望：三只 `group=dusk`；`scope=dusk` 作用于全队三只；晨星组不受影响；队册与女仆 UI 显示一致；重进后保持。
- 权威回读：server 每只 `group=dusk`；`select(actor,"dusk",null,true)` 返回三只；`scope=dawn` 不包含这三只。
- 状态：待测

#### B03 个人分组切换

- 前置：T1 内 3 只女仆；M1 在晨星组，M2 / M3 在晚星组。
- 操作：将 M1 改为晚星组；再改回晨星组；分别以 `scope=dawn`、`scope=dusk` 回读。
- 期望：仅 M1 分组变化；M2 / M3 不受影响；改回后恢复原分组；默认值为 `dawn`；全队 / 个人命令范围与实际分组一致。
- 权威回读：每只 `group`；`select` 的 dawn / dusk 集合；`isError=false`。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§28）；`acceptance-runs/roster-15/`。M1/M2/M3 编入后默认 dawn；TeamWire `group` 先设 M2/M3 dusk（server M1=dawn、M2/M3=dusk；select dawn=[M1]、dusk=[M2,M3]、all=[M1,M2,M3]、one M1=[M1]）；M1 改 dusk 后三只均 dusk、select dawn=[]、dusk=三者；M1 改回 dawn 后恢复 M1=dawn、M2/M3=dusk、select 集合一致，M2/M3 全程未受影响；client 同步 M1 dawn、M2/M3 dusk，队册截图 `B03_group_switch_client.png`（45338 B）显示 M1 `Dawn → Dusk`、M2/M3 `Dusk → Dawn` 与 3/3。截图固定提示行 `Limit: 3 companions per player…` 不是错误反馈。原矩阵未要求物理鼠标/多人，逐项满足，记通过。

#### B04 新女仆继承默认分组

- 前置：T1 有晨星组与晚星组女仆；P2 有一只在线、同维度、距 P2 8 格内、已驯服但未编入的女仆 M4。
- 操作：编入 M4；server 回读；重进后再回读。
- 期望：M4 默认 `group=dawn`（未显式设置时）；队册女仆数加 1；重进保持；不复制其他女仆的分组。
- 权威回读：M4 的 `group`；T1 女仆数；重进前后一致。
- 状态：阻塞
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§43，另见 §28）；`acceptance-runs/b04-25/`（`B04_new_maid_group.js`、`B04_new_maid_group_server.json`、`B04_new_maid_group_notes.md`、`B04_new_maid_group_client.png` 44194 B、`B04_new_maid_group_relogin_client.png` 63018 B、`evidence/` 37 JSON + `verifyHotDebug.log`、两份 `runclient*.log`）。2026-12-17 复用隔离世界 `acceptance-regroup-38b`（单人 Dev，未新建世界、未动其他存档），初始 3 只编入女仆均 dawn；先将 Mira 设 `dusk`（server Sora/Yuki=dawn、Mira=dusk，select dawn=[Sora,Yuki]、dusk=[Mira]），再解绑 Sora 腾出 3/3 名额（count 2：Mira=dusk、Yuki=dawn）；server world 正常生成真实 `EntityMaid` M4 `187cd180-d8a5-4995-b858-9aaaaebfd7ce`（tame=true、owner=Dev、NoAI=true、距 Dev 2.062 格、overworld）后 `bind`：server count 3、M4 `group=dawn`、Mira `dusk`、Yuki `dawn`，`select dawn=[Yuki,M4]`、`dusk=[Mira]`，client `result=ok/action=bind` 同步 count 3、M4 dawn；队册 DOM 行 `M4 … Dawn → Dusk`、`My companions 3 / 3`、反馈 `Companion added`，截图 `B04_new_maid_group_client.png`（44194 B，854×480）。正常 `mc.stop()` 保存后重启同一世界重进：server tick 50617 与 client 均 count 3、M4 `187cd180...` `group=dawn`、Mira `dusk`、Yuki `dawn`，select 集合不变；世界女仆实体 4 只（Yuki/Mira/未编入 Sora/M4）UUID 无重复；重登队册截图 `B04_new_maid_group_relogin_client.png`（63018 B，854×480）行与 3/3 一致。单人 Dev 下 M4 默认 dawn、女仆数 +1、重进保持、未复制 Mira 的 dusk 均得到实测；但 B04 原前置明确要求 P2 有一只在线、同维度、距 P2 8 格内、已驯服但未编入的女仆 M4，b04-25 仅单客户端 Dev、无真实第二玩家 P2 参与，不能替代 P2，故记阻塞（缺真实第二玩家），单人验证结果保留。限制/未覆盖：仅单客户端 Dev，无真实第二玩家交互；世界为既有验收隔离存档（非 pristine），Sora 保持未编入；M4 由 server 世界生成（真实实体，非假玩家/NPC 代测）；首条 client eval 为 `AutoJS.background(true)`、主音量回读 0.0，`003-mute` 因 Rhino `java` 未定义失败后 `003b` 成功并原样保留；`verifyHotDebug` 成功（b04-25 未归档 clean build 控制台日志；当前构建产物见 FINAL_STATUS）。roster-15 的 B04 部分（§24/报告 §28）保留为前置历史。

#### B05 指令“前往”

- 前置：T1 中 M1 空闲；目标点在 48 格内、可达且区块已加载。
- 操作：对 M1 下“前往”目标坐标；server 回读；等待到达；再由队长对全队下“前往”另一个点。
- 期望：进入前往状态并沿路径移动；到达后处于到达状态并停在目标 2 格内；全队移动令仅队长可下达，对所有合格女仆生效；成员不能对全队下达移动令；无穿墙/瞬移；不可达时明确失败。
- 权威回读：server `command.type=GO`、目标坐标、`state=MOVING/ARRIVED`；M1 位置与目标距离（≤ 2 格）；全队每只状态；成员全队移动令拒绝原因。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§12）；`acceptance-runs/movement-03/`。go 瞄准 `Grass Block [-5,105,17]`，client `result=ok`、`action=go`、`badges=1`；server 最终 Yuki `(-5.66,106,19.01)`、Mira `(-3.62,106,18.24)`、Sora `(-5.22,106,19.41)`，client 三只 `order=hold`、`status=arrived`。只覆盖一次全队前往；无 server `command.type=GO`、≤2 格距离断言、成员权限拒绝、不可达/穿墙/瞬移。取证不完整，记待测。

#### B06 指令“驻留”

- 前置：M1 在 P1 附近；P1 将移动到 50 格以外。
- 操作：对 M1 下“驻留”；P1 走远；等待后 server 回读；重进；再次下驻留到新位置。
- 期望：锚点为下达时位置；M1 不跟随移动，保持锚点；遇威胁按女仆既有战斗行为自卫后回到锚点；重进保持；再次驻留更新锚点。
- 权威回读：server `command.type=STAY`、锚点、M1 当前距离与状态；无跟随标记；重进前后锚点一致。
- 状态：通过
- 第二阶段 `phase2-01`：`B06-away-00..19` 距主人 54 格，锚点不变；`B06-reloaded-stable`、`B06-newhold`、`B06-restart2` 覆盖重进和换锚。前两轮战后偏移记录保留；最终 `B06c` 击败 Husk 后 42 个回读点距锚约 0.75 格。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§12）；`acceptance-runs/movement-03/`。hold 后三只均 `order=hold`、`status=arrived`；玩家从 `(-5.901,106,1.855)` 移到 `(-5.3,106,11.7)`（9.86 格，yaw 不变），三只仍在原位置附近，距玩家 10.57/13.0/12.52，未跟随。只覆盖短距离不跟随；玩家未到 50 格外，未验证 server `command.type=STAY`/锚点字段、威胁/自卫、重进、新锚点。取证不完整，记待测。

#### B07 指令“集合”

- 前置：3 只女仆分散在 30 格以上；集结点在队长处；地形可达。
- 操作：队长下“集合”；server 回读；等待全部到达。
- 期望：3 只向集结点移动，到达后围绕队长且不重叠；不可达者失败并保留原状态；无堆叠、推挤或掉落伤害。
- 权威回读：server `command.type=ASSEMBLE`、集结点；每只女仆状态、与集结点距离、失败原因。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md` §38、§39；`acceptance-runs/regroup-38b/`、`acceptance-runs/regroup-40/`。第二轮 `regroup-40` 补齐“不可达者失败并保留原状态、无穿墙/掉落”：2026-12-16 新独立世界 `acceptance-regroup-40`，单只真实 `NoAI=false` 女仆 Yuki（`6a5fe9f2...`，tame/owner=Dev）先 `hold` 于 `(-125.396,68,83.514)`，以该锚点建封闭 3x3 内部、2 格高 `stone_bricks` 墙（16 根立柱×2 格=32 格），leader 留在墙外 2 格处下 `regroup`；127 次 server 采样覆盖 tick 3928–4267（10-tick 边界齐全、最大采样间隔 3 tick），女仆最远仅到墙内面 `x=-124.3`、`y` 恒 68、`inWallCell=false`，墙格 127/127 保持完好，未穿墙/传送/掉落；tick 4237（约 309 tick）超时后恢复 hold 快照（`order=hold`、`status=arrived`、`guard=false`）且位置距原锚点 0.849 格（≤2 容差），`badges` 全程 0（不 award），client 仅一条 `failed`（seq 10、priority 3）未重复；拆墙（32 格恢复 air）后同位置重发 `regroup`，tick 4296 转 `follow`、到达 `(-118.543,69,83.504)`（距 leader 2.96 格，fan 单槽 back=3），client 新增 `arrived`(seq 12)/`confirm`(seq 11)。服务端 Snapshot 无 `goal`/`anchor`/`comm` 字段，前者以 hold+坐标间接验证、后者用 client `TeamWire.state().getList("comm")` 回读，均未用反射；首轮探针错误（003 音量重载、019 语法、033 采样环心取错）原样保留，正式数据为 `phase2.py`（050–069）。两轮均单人（38b 为 3 只女仆、40 为 1 只），不是多人验证。2026-12-16 新独立世界 `acceptance-regroup-38b`（seed 20261215，Survival/NORMAL），Dev 为唯一真人玩家；3 只真实 `EntityMaid` Yuki/Mira/Sora 均 `NoAI=false`、`tame=true`、`owner=Dev`，经 `TeamWire` 正常建队（`acc05a6a...`，fan）并编入，初始 `teams=[]`、`maids=0`，无污染。为使“真实 W 步行”可重复，测试通道由游戏内 `fill` 在该新世界铺设（世界内容布置，不是源码或内部状态伪造），未改动其他存档。真实 GLFW W 键使 Dev 从 `x=-129.794` 走到 `-94.632`（水平 35.16 格），三只 hold 在 43.701/45.743/45.416 格处；真实 G 键打开轮盘，用**合成 `screen.mouseMoved` 回调（明确非 OS 物理光标）**指向下方 regroup 扇区，松开后 client `result=ok/action=regroup/seq=7`（`B07_assemble_wheel.png` 143923 B，Regroup 高亮、`Team / 3`）。server 353 次采样连续覆盖 tick 6509–6645 全部 137 tick（最大间隔 1，无缺口）；三只按公开 `Formation.offset("fan",…)` 各自槽位（`distinctGoals=3`）收拢，Yuki tick 6615、Mira/Sora tick 6620 转 `follow`，转 follow 时距各自槽位 1.70/1.159/1.148 ≤2；353 采样中两两 3D AABB 重叠 **0 次**，最小中心距 **2.040 格**，未观察到推挤异常（三只保持各自槽位并顺序转 follow）。到达在 server `Comms.describe` 只有一条 `arrived`（seq 6、until 6715，89 个采样每样本最多 1 行，去重成立）；client 在 100 tick 生命周期后（now=6890）读取 `comm=[]`，到达瞬间的 client 原始消息未取得，仅作证据缺口保留。leader 再真实 W 行走 10.789 格，server 267 次采样覆盖 tick 7338–7412 全部 75 tick（无缺口），三只全程 `follow/follow`，AABB 重叠 0、最小中心距 2.668，左右槽位分开且 y 恒 69（无掉落）；`mc.stop()` 正常退出（`EXIT=0`、28641 关闭）。原矩阵“地形可达”前置下的到达围绕、不重叠、无堆叠/掉落与恢复跟随均满足，记通过。旧 `regroup-24`（NoAI、修复前）、`regroup-38`（旧存档、过渡期 AABB 重叠）与此前 `regroup-24b` 失败记录均原样保留为历史，不用于本次通过；本次矩阵截图实际文件名为 `B07_assemble_client.png`（176203 B，HUD 三只 `Follow`）而非 `B07_command_assemble_client.png`，按原名引用未改名。

#### B08 指令“守护”

- 前置：M1 已有可用战斗任务；附近有敌对生物；队友在旁。
- 操作：主人在驻留时开关守护、引敌并切换位置令；由非主人尝试守护；观察威胁消失后行为。
- 期望：守护开关与位置令独立，开启时向原有战斗任务让出移动，战斗结束后恢复位置令；关闭不清除原有攻击目标；非主人不能切换。不得替女仆选择目标或控制武器。
- 权威回读：server `guard/order/status`、原有攻击目标及位置变化、拒绝原因；对比原任务自卫行为。
- 状态：通过
- `phase2-01`：`B08-mob-101/102` 关守护、切换位置令时攻击目标仍为同一 Husk；`B06c` 战后返回。`phase2-03`：FakePlayer 编入自有 M2，双方交叉守护均返回 not_owner，原状态不变，主人守护成功。模拟权限验证，不是双客户端。

#### B09 指令取消与失败

- 前置：M1 正在执行“前往”；M2 空闲；准备无效目标 UUID、未加载区块坐标和跨维度目标。
- 操作：取消 M1 的当前指令；对 M2 执行取消；依次对无效 UUID、未加载点、跨维度点下“前往”；在指令生效前击杀一只女仆；server 回读。
- 期望：M1 取消后停止并回到空闲/驻留；M2 取消返回明确失败原因；无效 UUID 明确失败；未加载区块目标不强制加载并安全失败 / 挂起；跨维度目标挂起；不进入假运行、无半执行、无残留路径；死亡时指令清理；业务失败不产生脚本异常。
- 权威回读：server 指令状态为 `CANCELLED/FAILED/SUSPENDED` 及原因；操作前后快照；M1 停止位置；区块加载状态未被强制改变；`isError=false`、`ok=true`。
- 状态：通过
- 第二阶段 `phase2-01` 首包：`B09-stopped` 取消转 hold/cancelled，`B09-verify` 导航停止；空闲与无效 UUID 返回 no_movement/not_bound。`B09-unloaded` 未加载射线返回 invalid_target，区块 3130→3130；`B15-go-away` 异维 suspended；`B09-kill/gone` 同 tick 受理后死亡，指令清除。截图仅世界视角，状态依据 JSON。

#### B10 阵型：横排（`row`）

- 前置（B10–B12 共用）：P1 队长、P2 队员，各编入 2 只可自主移动的女仆，开阔平地，起点离所有目标超过 2 格；初始 `fan`。槽位按编成顺序从 0 编号，以下为相对发令时队长的局部坐标，后方、右方为正。
- 操作（B10–B12 共用）：P1 全体集合，立即记录 4 个目标；同维度内转身、走动，比较在途目标。逐只记录到达和恢复跟随；P1、P2 向不同方向各走 10 格，再换阵并重发集合。另设障碍分别检查绕行、不重叠与不可达恢复。
- 期望（B10–B12 共用）：集合目标不随队长移动或转向漂移；各自距目标 ≤2 格时转 `follow`，随后按主人各自的 2 个槽位跟随，以队长当前朝向计算。换阵影响跟随和新集合，不要求分开后保持全队 4 槽。验证目标坐标与实际到达距离，不以女仆面朝方向代替槽位朝向。
- 本项：选择 `formation=row`，4 个目标均在后方 3 格，横向依次为 −3.75、−1.25、1.25、3.75 格。
- 权威回读（B10–B12 共用）：server `formation`、队长位置与朝向、每只女仆 UUID、主人、`order`、在途 `goal`、到达前后位置与 tick、分开移动后相对各自主人的位移。
- 状态：待测

#### B11 阵型：纵列（`column`）

- 前置：同 B10。
- 操作：选择 `formation=column`，按 B10 共用流程集合、分开移动、换阵与障碍测试。
- 期望：4 个目标位于队长正后方，深度依次为 3、5.5、8、10.5 格，无横向偏移；到达与跟随要求同 B10。
- 权威回读：同 B10，确认 `formation=column`。
- 状态：待测

#### B12 阵型：扇形（`fan`）

- 前置：同 B10，使用未改阵型的新队伍。
- 操作：先用默认阵型，再换阵后显式切回 `formation=fan`，分别按 B10 共用流程执行。
- 期望：两轮均为扇形，4 个目标的（右向偏移，后方深度）依次为 `(0,3)`、`(-2,5)`、`(2,5)`、`(-4,7)`；到达与跟随要求同 B10。
- 权威回读：同 B10，确认默认值及显式选择均为 `fan`。
- 状态：待测

#### B13 潜行

- 前置：M1 跟随；前方有压力板和耕地；P1 可切换潜行。
- 操作：P1 潜行并让 M1 跟随走过压力板和耕地；切回站立再走一次；server 回读。
- 期望：M1 同步潜行姿态；不触发压力板、不踩坏耕地；移速降低；退出潜行后恢复；无半潜行或卡动作。
- 权威回读：server M1 潜行标记/姿态；压力板 powered 状态、耕地方块状态；移动速度记录。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§34；历史失败见 §33）；`acceptance-runs/sneak-21e/`（另保留 `sneak-21b/`、`sneak-21c/` 历史失败）。最早 21b（诊断轮）与 21c（客户端 silent 不同步、当时按约 0.5x 推导记失败）完整保留不改写。21e 为修复静音首次客户端不同步后的复验：clean build verifyHotDebug（JDK 21）成功，AutoJS 28641，status 先行、首条 client eval 严格为 `AutoJS.background(true)`，主音量回读 0.0；**服务端 141/141** M2 `quietSynced/silent/CROUCHING/sneak/active`（active 仅服务端字段，不与客户端混淆）、`isIgnoringBlockTriggers` 141/141；**客户端 141/141** `quietSynced/silent/CROUCHING/sneak/mirrored`；M1 对照 0/141。M2 重叠压力板 21 样本 `powered=true` **0/21**、`maidPowMax=0`；耕地 11 重叠样本全程 `farmland`（moisture=5，未变 dirt）；实测潜行/站立速度 1.600/5.279 = **0.303x**（比站立更慢）。松开后两侧恢复 `sneak/silent/STANDING/quietSynced=false`、server `active=false/ign=false`，服务端 `saveWithoutId` 无 `Silent`（结算后双端均无）；正常退出重登两侧无 `Silent`/无持久污染、压力板 powered=false、耕地仍 `farmland[moisture=4]`（自然衰减）、gamerules 恢复 3/true/true。客户端 `saveWithoutId` 镜像 `Silent=true` 141/141 为内存镜像且不持久化。**判定依据**：B13 原矩阵仅要求“移速降低”，未规定 0.5x 数值；21e 姿态/静音同步、压力板/耕地、移速降低、退出恢复、无半潜行/卡动作全部满足，故改记 **通过**；21c 以“约 0.5x”推导失败不属矩阵明文，历史失败仍保留。截图 `sneak-21e/B13_sneak_client.png`（120086 B）、`B13_sneak_relogin_client.png`（111388 B）。

#### B14 障碍恢复

- 前置：M1 与目标之间隔 2 格高墙或栅栏；目标在另一侧；地形其余可达。
- 操作：下“前往”；等待寻路失败或绕行；拆墙后再次下“前往”；server 采样位置与重试次数。
- 期望：不卡死、不无限抖动；15 秒无进展则判定失败；拆墙后重新下“前往”恢复并到达；无穿墙/瞬移；重试次数有上限。
- 权威回读：server 寻路状态、重试次数、连续位置采样；最终距离；`isError=false`；日志无刷屏异常。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§35）；`acceptance-runs/obstacle-22/`（`B14_obstacle_recovery.js`、`B14_obstacle_recovery_server.json`、`B14_obstacle_recovery_notes.md`、`B14_obstacle_recovery_client.png` 283587 B、`B14_obstacle_recovery_arrived_client.png` 389111 B、`evidence/` 252 个 `e*.json` 全部 `isError=false/ok=true` 且含 `diagnostics`）。neoforge-1.21.1，`clean build verifyHotDebug` exit 0（JDK 21），AutoJS 28641 回环、非专服，单人 `New World` 既有队伍 badges=7；`status` 先行、首条 client eval 为 `AutoJS.background(true)`、主音量回读 0.0、`pauseOnLostFocus=false`、`eula=false` 未改。真实走道 `(-6,105,3..19)`，2 格高 `stone_bricks` 墙 `(-6,106/107,9)`，目标在另一侧且保持可命中（`(-6,105,4) UP`、goal `(-5.5,106,4.5)`）。正常可达先验证 A/B 均 `hold/arrived`；封门建墙后下 `go`，server 采样 132 条 tick 271284–271580（跨 296 tick，client 44 条配对）：Yuki 由 z=10.8917 仅移动到墙前 z=10.462（maxZ=11.1），最大位移 0.1542 格/tick，从未进入墙格/另一侧，墙 132/132 保持 `stone_bricks`，无穿墙/瞬移；状态 `moving→go→failed`，**300 tick 连续无进展到期判失败**（受理 tick 271283、failed tick 271580），随后 `order=hold/status=failed`，client 收到 `failed` comm（seq 15、priority 3），无抖动、无自动重试循环（未重发、重试次数受上限约束为 1 次尝试后停止）；观测 `nav.isStuck=false`/`nav.isDone=true` 原样记录，**原矩阵未要求 `nav.isStuck=true`，不额外增设前提**。拆墙 `setblock -6 106/107 9 air` 后以同一命中重新下 `go`：Yuki 从 `(-5.4398,106,10.462)` 到 `(-5.5024,106,5.9357)`（z 变化 -4.5263），`hold/arrived`，距 goal 1.4357≤2，client 新增 `arrived` comm（seq 17、priority 2）。恢复原方块、Dev 复位、`mc.stop()` 正常退出 exit 0、端口关闭。**失败探针区分**：首轮脚本在 pick 前因 `teleportTo` 5 参重载不存在中止，改用游戏 `tp` 命令并还原地块后重跑完整流程；中止记录仅作脚本失败保留，不参与行为判定，正式证据为第二轮全部 eval 与上述 JSON。原矩阵全部期望（不卡死/不无限抖动、15 秒无进展判失败、拆墙重发恢复到达、无穿墙瞬移、重试上限）满足，记通过。

#### B15 跨维度

- 前置：M1 在主世界；P1 在下界；M1 未处于驻留。
- 操作：P1 在下界对 M1 下“前往/集合”；P1 返回主世界；server 回读。
- 期望：跨维度时 M1 挂起，不强制加载区块，不复制实体；指令保留为挂起状态，不丢失、不重复；P1 返回主世界后按服务端记录恢复；传送门不卡位。
- 权威回读：server M1 维度、坐标、指令状态；队伍关系；主世界与下界的女仆实体数量。
- 状态：通过
- `phase2-03`：B15-go 和 B15-regroup 两轮通过实际门方块往返，分别挂起，返回后各恢复 follow，原 UUID 唯一，强加载集合不变。见 `cross.py` 与 B15 截图；命令布置门、定位入门，实际切维由传送门执行。

#### B16 坐下

- 前置：M1 空闲；附近有可坐方块或椅子（按实现）；P1 在旁。
- 操作：令 M1 坐下；下“前往”；再次令其坐下并重进；server 回读。
- 期望：坐姿稳定、不漂移；移动指令可打断并起身（或明确不可打断）；重进无残留坐姿/碰撞异常。
- 权威回读：server 坐下标记/锚点/姿态；指令状态；重进前后一致。
- 状态：通过
- 证据：`acceptance-runs/b16-sit-02/B16_sit_notes.md`（2026-12-17 新隔离世界 `acceptance-b16-sit-02`，单人 Dev + 真实 M1：真实潜行右键坐下双端 `sitting=true`、NBT Sitting=True、静置 10 组位置/包围盒/colliding=0 稳定；坐姿下 go 不打断，`Resting→Failed` 仍 sitting；手动起立清除；再坐下正常停服重登后 server 坐姿/位置/碰撞正常、client sitting 一致（client `orderedToSit`/`saveSitting` 为 false 属 TLM 客户端镜像限制）；重进后起立再 go 移动 4.644 格 `arrived`。原矩阵期望满足，主代理裁决记通过）。

#### B17 上下船

- 前置：水边；船有空位；M1 跟随 P1。
- 操作：令 M1 上船；P1 开船移动；令 M1 下船；server 回读位置。
- 期望：上船后成为乘客并随船移动；下船到安全岸点；不复制、不消失；船被破坏时安全退出。
- 权威回读：server 船的 UUID、乘客列表、M1 坐标与维度；上下船前后一致。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§41，另见 §15、§16、§12）；`acceptance-runs/boat-41/`、`boat-07/`。按原矩阵 B17（上船成为乘客并随船移动、下船到安全岸点、不复制/消失、船被破坏安全退出）由 boat-41 在隔离世界 `acceptance-regroup-38b`（单人 Dev + 3 只真实 `NoAI=false` 女仆，无第二玩家）验证：真实 `gameMode.interact` 对测试船 `a61666c2-1397-4109-b05e-44510df6e012`（Oak Boat）返回 `SUCCESS`，server 乘客 `[Dev,Yuki]`、Yuki `aboard`、Mira/Sora `wait_seat`（tick 22285）；真实 GLFW W 驾驶船 `x=-86.724→-90.772`（4.048 格），Yuki 随船 `aboard` 并随动；真实 LeftShift 下船后 poll0（tick 23133）乘客 `[]`、Yuki `status=disembark`/`vehicle=null`，首帧落在 `(-92.343,69,83.5)` 干岸石面（feet/head 空气、feetFluid=false、ground Stone 实心、hp=20），随后因 Dev 面朝池边、follow 将其带入浅水 `(-91.513,69.086,83.5)`（ground Water、无伤害/未死亡）；再次登船 `SUCCESS`，tick 25047 恢复 `[Dev,Yuki]`。**原版船销毁**：仅对精确测试船 UUID 作 3 批 18 次 `gameMode.attack`，tick 27611 船实体消失、全图 `boatCount=0`；**销毁后首帧** Yuki `vehicle=null`、位于 `(-92.5,69,83.5)`（block(-93,69,83)，feet/head 空气、feetFluid=false、ground Stone 实心、noCollision=true、hp=20；同帧快照 status 仍为旧值 `aboard`，后续 tick 转 `follow`），安全岸点传送生效；同帧 Dev 落水 `(-91.513,68.523,83.5)`，follow 随后把 Yuki 拉入浅水（无伤害）；Dev 用真实 W+Space 跳回干岸并转向后，最终 tick 31059 三只 Yuki `(-95.54,69,84.593)`、Mira `(-98,69,82.68)`、Sora `(-96.33,69,86.56)` 均 `order=follow/status=follow`、`vehicle=null`、hp=20、alive=true、`NoAI=false`、feet/head 无流体、ground Stone 实心、onGround=true；世界女仆实体数 3、UUID 无重复、船数 0。boat-07 补充重登子场景：原存档首次打开并非同船，另行正常上船形成同船存档并正常重启后，重登保持 Dev+Sora 同乘，Shift（客户端输入路径，非物理键）离船后 Sora 立即及 10 秒后均在干岸草地（feetFluid=false、ground Grass Block）。原 boat-06 失败记录（存档已有乘客重登缺 `Movement lease.autoVehicle`、玩家离船后 Sora 落水 `(-2.8,105.56,35.73)`）原样保留为历史，不删除；boat-05 抢座/假象仅作历史。**截图说明**：`B17_boat_board_client.png`（224815 B）、`B17_boat_refill_client.png`（222141 B，含原版 `Press Left Shift to Dismount` 提示与受击红闪）、`B17_boat_dismount_client.png`（130818 B，含清理命令聊天行）均只是第一人称世界视角，无清晰船上女仆实体或小队状态面板；`aboard`/`wait_seat`/`follow` 状态证据来自 server/client JSON 回读（`_board2_polls.json`、`036-full-hud-snapshot`、`050-refill-hud`、`077-final-hud`），不把 HUD 快照称作截图面板。中间态（下船后与船毁后 Dev 在浅水、Yuki 随 follow 入浅水后回干岸）如实保留，未造成伤害或死亡；仍为单人验证。

#### B18 船满座

- 前置：船已有 2 名乘客（含 P1 与 M2）；M1 在岸边；记录船的座位数。
- 操作：令 M1 上船；server 回读；移走 1 名乘客后再次令 M1 上船。
- 期望：满座时拒绝，M1 留岸边，不消失、不传送、不叠座；出现空位后可正常上船；提示明确。
- 权威回读：server 乘客列表、M1 载具字段与坐标；再次上船后的乘客列表。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§42，历史 §14/§15/§41）；`acceptance-runs/boat-42b/`（历史 `boat-05/06/07/41`）。boat2 满座 `[Dev,Yuki]` 时 Sora、Mira 报告 `wait_seat`（`23-refill-status.json`、`boat_full_hud.png`），server 乘客列表 `["Dev","Yuki"]`（`24-refill-server.json`）仅能间接确认满座等待，缺少满载时全员位置回读与客户端明确拒绝提示；未验证不同候补女仆的单座替换、座位数记录与拒绝文本。按严格口径证据不完整，改记待测（不是环境阻塞）；boat-05 的抢座/客户端 SUCCESS 假象仅作历史记录。boat-41（§41，`acceptance-runs/boat-41/`）补充：满座乘客 `[Dev,Yuki]` 时 Mira、Sora server 与 client 状态均 `wait_seat`、`vehicle=null`、hp=20，未消失/传送/叠座（`_board2_polls.json`、`036-full-hud-snapshot`）；空位出现后由 Dev 再次登船、Yuki 自动补位 `[Dev,Yuki]`（tick 25047），最终三只恢复 follow/follow。**仍缺**：补位成员始终是同一只 Yuki（非不同候补女仆的单座替换/比较）、未捕获独立的满座拒绝 UI 文案或提示截图（`explicitNoticeCaptured=false`，仅状态 `wait_seat`），故 boat-41 时仍待测。boat-42b（§42，`acceptance-runs/boat-42b/`）复测：实际满座 `[Dev,Yuki]`，单一候补 Sora 在干燥石岸 16 采样点 `wait_seat`/`vehicle=null`，maxStep 0.2014、feetFluid=false、ground Stone 实心，无车、无传送/叠座；HUD 显示 `Boat full · 1 waiting`（截图 `B18_boat_full_client.png`）；经 HUD 对原乘客 Yuki 解绑后同一 Sora 自动补乘（产品自动补位，无需另行发送上船指令），server 乘客 `[Dev,Sora]`、`hasFreeSeat=false`、Sora `aboard`，提示消失（截图 `B18_boat_full_refill_client.png`）；船容量以原版 `BoatAccess` 二座 + 运行时两人满座验证。原矩阵“出现空位后可正常上船”已满足；不同候补交替、第二真人、航行位移未覆盖（矩阵 B18 不要求航行）。原期望全部满足，**B18 记通过**。

### C. 标记（C01–C08）

#### C01 点位标记

- 前置：T1 有 P1、P2；P1 有标记权限；目标为空地坐标。
- 操作：P1 在该坐标创建点位标记；P2 查看；P1 删除；server 回读。
- 期望：标记 id、类型、坐标、维度、创建者正确；队内可见、非队员不可见；删除后双方消失；无重复标记。
- 权威回读：server 标记对象字段；删除后标记不存在；P2 可见集合包含该 id。
- 状态：阻塞
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§5.3、§11、§12）。P1 创建点位标记成功（`id=675cbf31-6929-4fb6-833e-c7be7fcf39f3`、`kind=place`、`until=6486L`）；hud-02 的 V 键 Grass Block 标记补充了创建；movement-03 的 Field map 显示两枚 Stick 与一枚 Grass Block 行（`evidence/41-map-png.json`），实际点击 Map 的 `Assign`（未点击 `Remove`，`Remove` 仅显示为按钮）补充了管理；均无真实第二玩家，未验证 P2 可见、非队员不可见、删除后双方消失，仍记阻塞。`acceptance-runs/c01-point-01/C01_point_notes.md`（作者 MerrySnow；2026-12-17 新隔离世界 `acceptance-c01-point-01`，seed 20261217，仅通过游戏 `createFreshLevel` 新建；单人 `runClient` + 集成服务器，仅 1 名真实玩家 Dev `380df991-f603-344c-a090-369bad2a924a`）补充 C01 单人证据：AutoJS 端口 28641，`status` 先行、首条 client eval 及进世界后首条 client eval 均为 `AutoJS.background(true)`（未调用 `background(false)`），静音回读 `master=0.0`/`pauseOnLostFocus=false`，`run/eula.txt` 始终 `eula=false`，117 条 eval + 2 条 status 均保存 `isError/ok/diagnostics`（仅探针 `101-probe-ground` 因 `CompoundTag` 未加载报 `ReferenceError`，随后 `101b` 成功，原样保留）；输入为真实 GLFW `keyboardHandler.keyPress/keyRelease` V 键回调路径（非 OS 物理键盘），地图 `Remove`、队册页签、`Create squad`、`Disband` 为 AUI DOM `Element.click()`（非 OS 物理鼠标）。真实 V 在草方块顶面空地建标：`id=1863a181-564c-4021-b1e9-381d28bdc56a`、`kind=place`、`name=Grass Block`、坐标 `(-2.498397685027915,65.0,-4.502264334142285)`、`dimension=minecraft:overworld`、`author=380df991-f603-344c-a090-369bad2a924a`、`until=4314`、`same=true`、`state=active`，server/client 字段一致且仅 1 条标记（`206/207/209/210`）；Field map 唯一行 `1 / Grass Block -2 · 65 · -5` 与唯一 pin `1` 一致（`213`、`C01_map_marker_client.png`）；同点再次真实 V 返回 `duplicate`、`action=mark`、`seq=5`，不产生新 ID（仍 `1863a181…`，`219/220`），地图 feedback `Already marked here`（`223`、`C01_duplicate_feedback_client.png`）；地图 `Remove` 后 client `result=ok/action=unmark/marks=[]`、server `points=0/describe=[]/expired=0/hasExpiredAt=false`、地图 `0/16` 无行/pin、关闭队册后世界无路标（`225/226/227/228/231/232`、`C01_map_marker_removed_client.png`、`C01_mark_removed_client.png`）；另建标记后经 Roster 真实 DOM 点击队长 `Disband`（二次确认），client `team=""/marks=[]`、server `team=null/teams=0/points=0/describe=[]/markerExtraKeys=[]`（持久层 `markers.<oldTeam>` 已清除），旧标记由 server 直接 `unmark` 返回 `not_in_team`（`314/315/316/320/321`、`C01_disband_empty_client.png`、`C01_disband_world_cleared_client.png`）；截图均 854×480，路径在 `acceptance-runs/c01-point-01/`。**仍缺**：真实 P2 队内共享可见、非队员不可见、删除后双方同步消失、退出重进；本次仅单人 Dev 子场景，`c01-point-01` 为单人证据归档，不改 C01 状态，C01 继续**阻塞**。

#### C02 实体标记

- 前置：T1 有 2 名玩家；一只可标记的动物或怪物。
- 操作：对实体创建标记；让实体移动；击杀或卸载实体；server 回读。
- 期望：标记绑定实体 UUID 并随移动；实体死亡后标记移除；实体卸载时保留标记并在重新加载后按 UUID 恢复；不串到同类型其他实体；重进一致。
- 权威回读：server 标记的 `entityUuid/state`；实体存活与加载状态；同类型其他实体未被标记。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§23、§29）；`acceptance-runs/tracking-14/`、`acceptance-runs/chunk-16/`。tracking-14：Cow 实体标记 `acd53846...` 随 teleport 更新同 UUID/until、击杀后两边归零。chunk-16 正式序列（`65-1-state` 起）：Cow `c0b0429c-6586-4b21-b6d5-037aa73c2abc` 的 V 键实体标记 `c8f36467-4296-46db-9eae-11c30f453bc3`（kind=entity、entityUuid 正确、until=186700）；移动后同一 id/UUID/until，pos `(1001.5,201.7,999.5)→(1003.5,201.7,1000.5)`；玩家到 B 后 server A 区块 `aChunkLoaded=false`、cow 不可见、`points=0` 但 `Markers.describe` 保留 `c8f...` `state=suspended`（id/until/entityUuid/pos 不变）；返回 A 后区块 loaded、标记恢复 `state=active` 且 id/until/pos 一致，client marks 同步（`80/81`）；击杀 Cow 后 `88/89` server describe 与 client 中 `c8f...` 消失（同时出现独立自动 `Raw Beef` 资源标记 `069007cb...`，非实体标记，已清理）；截图 `A_initial_mark.png`、`A_cow_moved.png`、`B_suspended_client.png`、`A_return_loaded.png`、`A_return_hud.png`、`A_entity_destroyed.png`。异常：client `mc.level.hasChunkAt(A)=true` 而 server 已卸载（记录客户端旧区块保留，以 server 权威）；早期 12–57 尝试目标/命中偏差保留未作为正式实体标记。**仍缺：多人/P2 可见（原前置为 2 名玩家）、无第二只同类型 Cow 证明不串标、退出重进一致性；移动/卸载为测试传送与命令路径。** 取证不完整，仍记待测，不记通过。补充 `acceptance-runs/c02-entity-01/C02_entity_notes.md`（2026-12-17 新隔离世界 `acceptance-c02-entity-01`，单人 Dev；AutoJS 端口 28641，`status` 后首条 client eval 与进世界后首条 client eval 均为 `AutoJS.background(true)`、主音量 0.0，70 条 eval + 2 条 status 共 72 条均含 `isError/ok/diagnostics` 且无 `isError=true`/`ok=false`，`run/eula.txt` 始终 false，正常停服，源码/options/EULA 哈希前后一致）为 C02 单人子场景证据：真实 V 键经 GLFW `keyboardHandler.keyPress` press/release 回调进入 `CommandWheel`/`TeamWire` 标记路径（非 OS 物理键盘）对 NoAI Cow A `58e2fbf7-7270-48f9-a52e-7f6bcd219b61` 建标（`kind=entity`、`entityUuid`=A、`until` 有效；`C02_mark_entity_client.png`、`C02_mark_entity_baseline2_client.png`、`C02_map_marker_initial_client.png` 显示 `◆` 路标与 Field map `1/16`）；两只同类 Cow 均在 4–5 格近区，Cow B `953185ba-5bd7-4934-914d-66193f917a25` 无标；`/tp` 移动 A 后同一 `id/entityUuid/until` 坐标 `-10.5→-13.5→-10.5` 更新（`C02_entity_moved_rerun_client.png`），再移动 B 时标记 id/UUID 仍只绑定 A、位置不变（同类 UUID 不串）；`/kill` A 后 server `points=0/describe=[]`、client `count=0/marks=[]`、队册 Field map `Waypoints 0/16` 无 Cow 行（`C02_entity_removed_client.png`、`C02_map_marker_removed_client.png`），Cow B 存活且无标；击杀前后 `expiredAt/expired/expiredId` 维持第一轮自然 TTL 残留（`3925/1/1d09c055-0525-443c-bdff-d4e419d475dd`）不变、`notice` 为空，即击杀为静默清理、无新增过期/删除通知（原矩阵不要求删除通知；`C02_entity_moved_client.png` 为第一轮 TTL 过期后现场，不作移动证据）。**本次缺口：原前置 2 名玩家与 P2 可见/非队员不可见/共享删除未测（仅单人 Dev，未冒充 P2）；未做区块卸载/重载按 UUID 恢复（不合并 chunk-16 历史记录）；未做停服后退出重进回读（仅正常停服保存）；移动/击杀为 `/tp`/`/kill` 命令路径、Cow 为 `/summon ... NoAI:1b,PersistenceRequired:1b` fixture、V 为 GLFW 回调，非自然 AI 移动/战斗/物理键盘。** `c02-entity-01` 仅为单人子场景证据，C02 仍记待测、不计通过，当前总统计 15 通过/54 待测/4 阻塞/0 失败。

#### C03 资源标记

- 前置：T1 有 P1、P2；一个容器或资源点可用。
- 操作：创建资源标记；P2 查看并交互；耗尽资源或破坏容器；server 回读。
- 期望：标记类型与资源标识正确；队内共享可见；交互仅显示信息，不自动打开容器或转移物品；耗尽/破坏后失效；无幽灵标记。
- 权威回读：server 标记类型、资源 id、数量（如有）、状态；容器方块状态；标记失效记录。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§23）；`acceptance-runs/tracking-14/`。单人测试档在 `(2,106,20)` 放置空 chest，真实 V 键创建资源标记 `1e396f99-db03-459a-8a79-31be4eca5767`（kind=`resource`、resourceId=`minecraft:chest`、until=171986），server/client 均 count 1；移除 chest 方块后 server/client 均 0、无幽灵标记。截图 `V_chest_initial.png` 381009 B、`V_chest_removed.png` 382666 B。**未测多人/P2 共享可见、P2 交互（仅显示信息、不自动打开容器/转移物品）、资源耗尽/数量、chunk 卸载/重载与退出重进一致性。** 取证不完整，仍记待测，不记通过。补充 `acceptance-runs/c03-resource-01/C03_resource_notes.md`（2026-12-17，新建隔离世界 `acceptance-c03-resource-01`，seed 20261217，单人 Dev；AutoJS 28641，`status` 后首条 client eval 与进世界后首条 eval 均 `AutoJS.background(true)`，主音量 0.0、`pauseOnLostFocus=false`，`run/eula.txt` 始终 `eula=false` 且哈希前后一致，105 条 eval + 2 条 status 均含 `isError/ok/diagnostics`（5 条探针脚本错误原样保留），正常 `mc.stop()`）：真实 V 键（GLFW 回调）对放置的真实 `minecraft:chest` 创建资源标记 `f9e304f2-dfe0-4c15-a383-de6bdde5f2e3`，server/client `kind=resource`、`resourceId=minecraft:chest`、`count=0`、`state=active` 一致（截图 `C03_mark_resource_client.png`、`C03_resource_before_break_client.png`）；队册地图 `1 / 16`、`Chest -3·66·-4` 行与 `Assign`/`Remove`（`C03_map_resource_client.png`），点行信息/`Assign`/`Remove` 仅更新标记与信号，server/client 均 `isChestMenu=false`、箱内 `cobblestone×12 + iron_ingot×4` 与背包 `apple×3` 逐项不变（`C03_interact_assign_client.png`）；再次 V 重建标记 `7224aef8-3453-4d2c-9f0d-b9467d3ccb55` 后以正常攻击键生存挖掘破坏箱子，server `points=0/describe=[]`、client `marks=[]`、地图 `0 / 16` 无 Chest 行、无幽灵（`C03_resource_removed_client.png`、`C03_map_marker_removed_client.png`）；fixtures 掉落物清除、背包/方块/配置/border/EULA 恢复（`C03_final_cleanup_client.png`）。**缺口：未做资源耗尽/数量变化（仅方块破坏子项；旧 tracking-14 的 chest 为空，本次 `acceptance-c03-resource-01` 的箱子含 12 圆石 + 4 铁锭，`count=0` 为标记的方块资源数量字段、非箱内库存），未测真实 P2 查看/共享可见/交互/共享删除、chunk 卸载重载与退出重进一致性；H/V 为 GLFW 回调、地图点击为 DOM click、破箱为按住普通攻击键映射而非 OS 物理输入。** 故 C03 仍记待测、不记通过，当前总统计 15 通过 / 54 待测 / 4 阻塞 / 0 失败。

#### C04 标记过期

- 前置：临时标记 TTL 固定为 60 秒（1200 tick）；创建一个点位标记。
- 操作：在 60 秒减缓冲时回读；在 60 秒加缓冲时回读；client 同时观察。
- 期望：60 秒前标记存在；60 秒后 server 删除，client 同步消失；无幽灵标记、无残留点击区域；重进不复活。
- 权威回读：server 标记 absent 与时间戳；client 截图；两端消失时间差在允许范围内。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§22、§23）；`acceptance-runs/markers-13/`、`acceptance-runs/feedback-18/`。markers-13 以公开 `Markers.add` 创建 `C04-Expire`（id `a10c7b07-1368-4766-bd7a-4a3bd0fe7ff2`、`until=159340`），截止前/后 server、client 与地图 1/16→0/16、重登不复活均满足既有期望。feedback-18 复测：以公开 `Markers.add` 创建单标记（两次 `until=226916`、`228434`），两个 Python 线程并发调用 eval_js，服务端每 tick 无 gap 采样（`poll_summary.json`：`distinctTicks == tickMax-tickMin+1`、`gapsOver1=[]`，T1B 705/475 样本、T2 700/487 样本，errors=0）；T1B server 首次 `marks=0` tick 226916（前一 tick 226915 仍为 1）、client 首次 `marks=0` 快照 now=226917，差 1 tick；T2 server 首次 0 tick 228434（前一 tick 228433 仍为 1）、client 首次 0 快照 now=228437，差 3 tick；**注：≤5 服务器 tick（250ms）是事后为比较两次实测而设定的口径，不是原矩阵明文，也不是产品保证**（原矩阵仅写“允许范围内”）；重登后 server/client 均 0、地图 0/16 无标记行仅 `Press V`，`client_c04_relogin_map_0of16.png`（73005 B），未复活。首次 C04-T1 轮询晚于过期（`evidence/c04_t1/`、`evidence/40-c04-setup1.json`）保留为失败窗口异常，不计入结果。全部期望满足，记通过。callboat-17（本文件 §20、报告 §24）的 Oak Boat `kind=entity` 标记虽 `until=190897`（+1200 tick），但没有截止前/后边界回读，也没有重登验证，不能作为 C04 新证据。

#### C05 标记上限

- 前置：临时标记上限固定为 16；已创建 16 个标记。
- 操作：创建第 17 个；删除 1 个后再创建；server 回读。
- 期望：第 17 个被拒绝并给出明确反馈，不淘汰已有标记；数量不超过 16；原 16 个标记保持不变；删除后可新增；client 计数一致。
- 权威回读：server 标记数量与 id 集合；创建结果码；client 计数。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§18、§22、§27）；`acceptance-runs/markers-13/`、`acceptance-runs/tracking-14/`、`acceptance-runs/feedback-18/`。**markers-13 证据保留，不被 feedback-18 替换**：公开 `Markers.add` 创建 16/16 `ok`（C05-01..16）后第 17 个返回 `mark_limit`、`countAfter17=16`、`ids17` 与原 `ids16` 完全一致；删除 `9ffdd968-53c6-4ff3-80fd-7bd16ccd8b20` 返回 `ok`、数量 15，补建 `C05-REPLACEMENT` 返回 `ok`、数量 16，client 同步 16（新 id `73f4c102...`），截图 `C05_mark_limit_client.png`（68301 B）。**feedback-18 补充上限 HUD 与 V 键证据**：公开 `Markers.add` 清旧点后填 16 个合法点位（y=106 空位、下方实心、距玩家眼 3.26–15.12 格、最小两两距离平方 26.0），16/16 `ok`、server 16 唯一 ID、client 16 同名同 ID（`20/21/22/26`）；对非已有标记 `minecraft:yellow_terracotta` (-12,105,39) 真实 GLFW V 键 press/release 触发第 17 个：client snapshot `seq=3/result=mark_limit/action=mark/count=16`，server `Markers.apply("mark")` 返回 **`mark_limit`**，`idsUnchanged=true`、旧 16 ID 不变（`23/24/26/27`）；HUD `#notice` 实时文本 `Waypoint limit reached (16)`，`client_c05_hud_notice_final.png`（283666 B）可见，地图显示 `16 waypoint limit reached. Remove one first.`，地图 `16 / 16`、16 行编号 1..16、pin 含 1..16（`31-c05-map-dom.json`，DOM rowCount 17 含 Survey 行），`client_c05_map_16of16.png`（76153 B）。tracking-14 另补 `C05_grid16_{client,bottom}.png` 16/16 两位编号 pin。第 17 个拒绝/明确反馈（API 码 + HUD）、不淘汰旧 16、原 ID 不变、删除后补建、client 计数一致均满足，记通过。

#### C06 地图边缘

- 前置：准备世界边界内坐标、边界外坐标、未加载区块坐标和超远坐标；记录世界边界值。
- 操作：分别在这些位置创建标记；client 打开地图；server 回读。
- 期望：边界内可创建；越界拒绝并提示，不钳制；未加载点不崩溃且不强制加载区块；client 地图不闪烁、不越界绘制；重进一致。
- 权威回读：server 坐标是否在世界边界内、标记状态；client 地图截图；客户端日志无异常。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§30）；`acceptance-runs/bounds-19/`。记录原 WorldBorder center `(0,0)`、size `59999968.0`、view/simulationDistance 12；临时 border center `(-9.5,22.5)`、size 128（minX -73.5/maxX 54.5/minZ -41.5/maxZ 86.5）。边界内 `Markers.add(-10.5,108,21.5)` 返回 `ok`，marks 0→1、id `f87753d8-7ab3-4cee-947e-0550f920dbff`；边界外 `(70.5,106,22.5)` `insideBorder=false`，返回 `out_of_bounds`，count 1→1、id 列表不变（不钳制入界）；边界内未加载点 `(-55.5,112,22.5)`（viewDistance 2、`hasChunkAt=false/getChunkNow=false`、loadedChunks 990）返回 `unloaded`，前后 `hasChunkAt/getChunkNow=false`、loadedChunks 990→990、marks 0→0（未强制加载）；截图 `C06_mark_map_edge_client.png`（65407 B）显示 Field map `1/16` 与 `C06-Inside` 行/Assign/Remove；最终 border/视距恢复原值、marks 0、正常退出，客户端日志仅有既有 ApricityUI SKILL 路径噪音、无 C06 异常。**未满足/缺项：**（1）`Markers.add` 为直接公开 API，不经 TeamWire 推送，地图 feedback 区不显示 `out_of_bounds`/`unloaded` 文案；截图聊天叠加的 `[C06] Markers.add: outside=out_of_bounds...` 左缘被界面遮挡且非模组 UI 提示；（2）未单独测试原矩阵所列“超远坐标”场景（仅测试近边界外 x=70.5）；（3）“client 地图不闪烁、不越界绘制”无操作观测/截图对比；（4）未带有效标记执行退出重进一致性验证（首次重启时 `C06-Inside` 已过 TTL）；另首轮后台进程 600s 超时、临时 border 被保存后第二轮恢复。上述缺项为 bounds-19 当时历史记录（当时取证不完整、仍记待测、不记通过，原样保留）。**原补测 `acceptance-runs/c06-edge-01/C06_edge_notes.md`（2026-12-17，新建隔离世界 `acceptance-c06-edge-01`）**：真实 GLFW V 键四方向边界内建标均 `ok`（client/server 计数 1→4、id 唯一、坐标一致）；Field map 实时 DOM `4 / 16`、rowCount=5（Survey+4 行）、5 pin（origin+4 编号）全部位于 chart rect 内（`pinsAllInChart=true`），Remove 后 `3 / 16`；正常停服重登后 server/client 4 个未过期标记 id/坐标/until/state=active 完全一致，地图仍 `4 / 16` 且 pin 保持；地图稳定性仅由 poll1/poll2 与三张截图的 pin/row/style 一致、chart 区域像素差 0 采样证明；超远坐标经公开 `Markers.add` 诊断：`(30000000,106,0)`/`(-30000000,106,0)`/`(1e12,106,1e12)`/`(0,100000,0)` 返回 `out_of_bounds`，`(100000,106,100000)` 返回 `unloaded`，NaN/Infinity 返回 `invalid_position`，均不建点、不钳制、loadedChunks 不变；该轮真实 V/TeamWire 指向越界 fixture 当时仅返回 `no_target`（缺显式越界提示，真实 UI 路径不可达 `out_of_bounds`），为后续修复依据。**修复后回归 `acceptance-runs/c06-feedback-01/C06_feedback_notes.md`（2026-12-17，新建隔离世界 `acceptance-c06-feedback-01`，seed 20261217，单人 Dev）**：服务端修复已进入当前代码，真实 V/TeamWire 路径的越界提示已补齐（修复前仅 `no_target`）；改动仅 `server/Markers.java` 并新增 `server/MarkersPickTest.java` 5 用例（盘上 `build/test-results/test` 为 46 tests / 0 failures / 0 errors / 0 skipped，当前 jar 含 `MarkersPickRules.class`；`FINAL_STATUS.md` 记录 `clean build verifyHotDebug` `BUILD SUCCESSFUL`）；协议为 AutoJS 端点 28641、`status` 先行、启动后首条 client eval 与进入世界后首条 eval 均 `AutoJS.background(true)`、全程未 `background(false)`、主音量回读 0.0、`pauseOnLostFocus=false`、`run/eula.txt` 保持 `eula=false` 且 sha256 前后一致，未打开/修改既有存档（仅新增新世界）。实测：临时 border center `(4.5,-7.5)`、size `48.0`（minX -19.5/maxX 28.5/minZ -31.5/maxZ 16.5）；边界内 fixture 以真实 V 创建基准标记（client/server count=1、id 一致）；真实 V 键指向边界外已加载石块 client `seq=15/result=out_of_bounds/action=mark/count=1`、server count=1、ids 不变（不钳制、无新标记），Squad HUD `Outside world bounds`，截图 `C06_feedback_out_of_bounds_en_HUD.png`；TeamWire `mark` 同路径 `seq=16/out_of_bounds`、HUD `Outside world bounds`，截图 `C06_feedback_out_of_bounds_en_teamwire.png`；切换 `zh_cn` 后真实 V 越界仍 `out_of_bounds`、count/id 不变、HUD `位置超出世界边界`（`noticeIsZh=true`），截图 `C06_feedback_out_of_bounds_zh_HUD.png`；普通空中真实 V 返回 `no_target`、HUD `No eligible target`、count/id 不变，截图 `C06_feedback_no_target_en_HUD.png`；视距/模拟距离 2 下 Spyglass 射线（93.5 格处进入未加载区块）真实 V 返回 `no_target`（不是 `out_of_bounds`）、HUD `No eligible target`，far chunk 调用后 `hasChunkAt=false`/`chunkNow=false`、`loadedChunks 961→961` 不强制加载、无崩溃，截图 `C06_feedback_unloaded_no_target_en_HUD.png`；临时 border 恢复 center `(0,0)`/size `59999968.0`（min/max ±29999984、lerp 0）、fixture 方块恢复 Air、视距/语言/options/HUD 配置与 EULA 哈希恢复/未变、标记 unmark 至 0，c06-edge-01 两轮与 c06-feedback-01 回归均正常 `mc.stop()` 保存退出；回归证据含 5 张 854×480 PNG 与全部 eval JSON（脚本探针错误原样保留）。**判定**：边界内可创建、越界拒绝并明确提示且不钳制、未加载不崩溃且不强制加载、地图不越界绘制与重进一致均有证据；`client 地图不闪烁` 的证据为 c06-edge-01 多次截图与 DOM 采样（poll1/poll2/主截图 chart 像素差 0）而非帧级仪器，作为既定观察边界，不宣称帧级插桩。全部期望按原矩阵满足，状态改记通过。

#### C07 旁观/观察者模式

- 前置：P1 为队伍成员；P2 为旁观模式；P1 已创建共享标记。
- 操作：P2 旁观查看标记；尝试创建、编辑、删除；切回生存；server 回读。
- 期望：旁观可见共享标记；不可创建/编辑/删除；切回后权限恢复；无客户端不同步或崩溃。
- 权威回读：server P2 游戏模式；标记未被修改；拒绝原因；切回后权限校验。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§65）；`acceptance-runs/c07-view-01/C07_view_notes.md`。单人 Dev 经真实 H 从生存切旁观查看自己创建的标记，地图只读无写按钮（`buttonCount=0`）；旁观下 `mark`/`unmark`/`assign`/`ready`/`cancel`/`pulse` 均返回 `result=spectator`、server 标记与 signals 未变；切回生存无延迟重发/轮盘、地图按钮与权限恢复。仅单人集成服、无真实 P2（缺真实 P2 旁观查看 P1 共享标记与跨玩家同步），3 条探针异常原样保留；不改其他操作服务端权限覆盖声明；补测 `acceptance-runs/c07-policy-02/C07_policy_notes.md`（2026-12-17，新建隔离世界 `acceptance-c07-policy-02`）：旁观 `refresh` 成功、8 个写请求（`formation`/`hold`/`disband`/`chatter`/`unmark`/`assign`/`support`/`rescue`）均拒 `result=spectator` 且 server 状态未变，切回生存后 `formation`/`unmark` 成功；仍无真实 P2，C07 仍待测、总统计 20/49/4/0 不变。
- 状态：待测

#### C08 标记共享

- 前置：T1 有 P1、P2；P3 非成员；P1 创建标记。
- 操作：P2 查看；P3 查看；P2 退队后查看；P2 重新入队后查看。
- 期望：P2 可见；P3 不可见；退队后不可见；重新入队后恢复可见；无数据泄漏。
- 权威回读：各玩家可见标记集合；teamId；标记数据未被复制或泄漏给 P3。
- 状态：待测

### D. 同步准备、同 tick 与冷却（D01–D08）

#### D01 1 点准备

- 前置：T1 有 2 名真实玩家；同步槽数量按等级为 1；无冷却。
- 操作：队长发起同步；P2 确认 1 点；server 回读；观察同 tick 信号。
- 期望：仅一个已确认且仍有效的参与点在同一 tick 触发一次；未确认的其他槽不阻止已确认点，也不产生效果；实际参与集合内所有点同 tick 闪光并提示；不产生自动伤害、重复实体或战斗效果。
- 权威回读：server 会话阶段、已确认点数、同步点集合、版本号、执行次数、同 tick 标记；`isError=false`。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§32）；`acceptance-runs/signal-20/`。本轮为单客户端 `Dev` + 3 只女仆（Yuki/TestA/TestB）3 点信号，不是 2 名真实玩家/1 点槽场景；不能替代 D01，仍记待测。signal-22（§34）在单人 `New World` 的 2 槽中仅 A 确认（A=Yuki `ready`、B=Mira `wait`）时执行 pulse：server `lastPulse` 仅 1 条 A、`tick=287085` 与 `pulseAt` 相等，B 不出现；client `result=ok`、HUD `Pulse sent · 1 point`，未确认槽无独立闪光；但仍是单人，故保持待测。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§12、§13）；`acceptance-runs/movement-03/`、`rescue-04/`。movement-03 的 `pulseAt=37547`、`syncUntil=37747`、`badges=5` 但两张截图完全相同；rescue-04 的 `assign/ready` 后有 `Pulse sent · Cooldown 10 s`，`pulseAt=42477`、`syncUntil=42677`、`now=42490`。两者都没有 server 会话阶段/同 tick 标记/执行次数/伤害为 0，不能证明同 tick 触发。取证不完整，记待测。

#### D02 2 点准备

- 前置：T1 有 2 名真实玩家；同步槽数量按等级为 2；无冷却。
- 操作：确认第 1 点后回读；确认第 2 点后回读；缺少第 2 点时尝试执行；重复确认第 1 点。
- 期望：仅一个已确认且有效的参与点即在同一 tick 触发一次；未确认的其余槽不阻塞参与集合；2 个均确认时两点同 tick 触发；重复确认幂等；不产生自动伤害。
- 权威回读：server 已确认点集合、阶段、版本号、执行次数、同 tick 标记。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§32）；`acceptance-runs/signal-20/`。本轮为单人 3 点（非 2 点/2 名真实玩家），未做“仅 1 点不执行/重复确认第 1 点/2 点版本号 +1”，仍记待测。signal-22（§34）补充 2 槽仅 1 槽确认（A ready、B wait）时执行成功、B 不阻塞也不入 `lastPulse`，重复 pulse 返回 `cooldown` 且 readiness 未被消耗；仍无 2 名真实玩家、无“2 点同 tick”与版本号递增。

#### D03 3 点准备

- 前置：T1 有 2 名真实玩家；同步槽数量按等级为 3；无冷却。
- 操作：按任意顺序确认 3 点；另起一次乱序确认；再起一次取消部分点后重来。
- 期望：每个已确认且有效的参与点同 tick 触发；未确认点不强制加入或阻塞已确认集合；确认顺序不影响结果，乱序不拒绝；被取消/丢失点退出本次同步；每次成功执行只触发一次；同 tick 多点信号同时触发，不产生自动伤害。
- 权威回读：server 点数、确认顺序是否被接受、阶段、版本号、执行次数、同 tick 标记。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§32）；`acceptance-runs/signal-20/`。单客户端 `Dev` 下将 3 个标记 Sig-1/2/3（`ec554658...`、`5669439a...`、`652ec5f7...`，until=252139）分别 assign 给 Yuki/TestA/TestB（三只真实女仆），ready 后单次 `TeamWire.send('pulse',null,'')`：server `pulseAt=250962`、`syncUntil=251162`、`lastPulse` 三条均 `{tick:250962}`，client 对应三条 tick 同为 250962；HUD 实时 `Pulse sent · 3 points`（`HUD_pulse.png` 161467 B）；立即重发返回 `result=cooldown`、server `pulseAt/syncUntil/lastPulse` 不变、HUD `Support is cooling down`（`HUD_pulse_duplicate.png` 162229 B）。**单人不当作多人**：无 2 名真实玩家确认、无乱序/取消部分点/再起一次、无版本号/执行次数/自动伤害检查；仍待测。第二组 3 个新标记自然过期（`expiredAt=255580`、`expired=3`、3 条 signals lost、HUD `3 waypoints expired`，`HUD_expired.png` 115148 B）仅作过期/HUD 补充，未做同组 pulse→过期。signal-22（§34）为 2 槽、仅 1 槽确认的部分场景，不覆盖 3 点乱序/取消部分点/再起一次，仍待测。

#### D04 准备丢失

- 前置：D02 准备进行中；P2 在线且已确认至少 1 点。
- 操作：分别制造 P2 离线、死亡、同步点标记丢失 / 取消等场景；每次 server 回读；P1 重新发起。
- 期望：丢失或取消的同步点立即退出本次触发；没有其他已确认有效点时不执行，否则仅触发其余已确认有效点；P1 收到明确原因；可重新发起；无幽灵确认。
- 权威回读：server 丢失点为 lost、取消点已移除，均不在本次参与集合；全部取消或超时后点数清零，重新发起生成新会话 id。
- 状态：待测

#### D05 主动取消

- 前置：准备中已确认 1/3 点。
- 操作：任一成员取消自己已确认的 1 点；server 回读；另一成员继续确认剩余点；再取消全部已确认点；重新发起。
- 期望：被取消点立即退出本次同步且不参与触发；点数按服务端记录递减；不部分执行；全部取消后本次会话为 cancelled；重新发起生成新会话；无幽灵确认。
- 权威回读：server 会话、已确认点集合、阶段、版本号、新会话 id；被取消点不出现在同 tick 信号中；会话取消后的确认拒绝原因。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§34）；`acceptance-runs/signal-22/`。单人在 A=ready/B=wait 后由 leader 发 `cancel`，server `signals=[]` 且 `pulseAt=287085/syncUntil=287285/lastPulse`（A）保留、`badges=7`，说明取消使点退出集合且不清冷却/历史；**未覆盖**成员逐个取消、剩余成员继续确认、取消后重新发起的新会话 id 与拒绝原因，仍待测。

#### D06 准备超时

- 前置：准备窗口 W 为首点分配起 600 tick（不含到期端点），执行前记录；发起同步后不确认。
- 操作：等待 W 加缓冲；server 回读；再次发起。
- 期望：超时自动取消；不触发同 tick 信号；不启动 10 秒触发冷却；通知只出现一次；无副作用；可再次发起；无幽灵会话。
- 权威回读：server 会话 expired/absent、时间戳、执行次数为 0、冷却 absent；新会话 id 与旧会话不同。
- 状态：待测

#### D07 同 tick 信号

- 前置：T1 有 2 名真实玩家；准备流程可执行；可构造同一 tick 的重复信号。
- 操作：同一 tick 连点确认；双方同时确认；构造取消与确认竞态；server 回读。
- 期望：同 tick 多点信号只结算一次；所有有效同步点同一 tick 闪光并提示；版本号单调加 1；最终状态唯一；无重复执行、无负计数、无自动伤害；双方客户端最终一致。
- 权威回读：server 执行计数、版本号、会话终态、同 tick 标记、伤害事件数为 0；日志无异常；`isError=false`。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§32）；`acceptance-runs/signal-20/`。3 点 ready 后一次 pulse 的 server `lastPulse` 三条 tick 同为 **250962**，client 三条 tick 同为 250962（`30-pulse-server.json`、`31-pulse-client.json`）；重复 pulse 立即返回 `cooldown`，`pulseAt=250962/syncUntil=251162/lastPulse` 三条 tick 保持不变（`33–36`），未出现重复执行/第二个 tick。**缺项**：单客户端非 2 名真实玩家，未制造同 tick 连点/双方同时确认/取消确认竞态，未记录版本号/执行计数/伤害事件数为 0（仅 client/server 状态）；仍待测。signal-22（§34）再补单点侧：2 槽仅 A ready 时 `lastPulse` 只有 A 且 `tick=287085` 严格等于 server `pulseAt`、`syncUntil=pulseAt+200`，1 帧 pulse 只结算一次，立即重发 `cooldown` 未追加第二条；仍缺 2 名玩家同时确认/取消确认竞态、版本号单调与执行计数、伤害事件数为 0。

#### D08 冷却

- 前置：一次同步已成功执行；冷却固定为 10 秒（200 tick）。
- 操作：冷却内再次发起并完成准备；冷却结束后再发起；中途重进检查剩余冷却；server 回读。
- 期望：冷却内拒绝且不消耗准备点、不执行；客户端倒计时与服务端剩余误差不超过 1 秒；冷却结束可执行；重进以服务端剩余为准。
- 权威回读：server `cooldownEndTick/remaining`（10 秒）、执行次数、拒绝原因；重进前后剩余一致。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§32）；`acceptance-runs/signal-20/`。首次 pulse tick 250962（syncUntil 251162）后立即重发：client `result=cooldown`、`action=pulse`，HUD `#notice=Support is cooling down`（`33–36`、`HUD_pulse_duplicate.png`），server `pulseAt=250962/syncUntil=251162/lastPulse` 三条 tick 未变、未再次执行；`ClientState` signals 仍 ready、marks 3。**缺项**：未等待 10 秒冷却结束后再执行、未测冷却内准备点消耗/客户端与服务端剩余误差 ≤1 秒、未重进核对服务端剩余冷却；仍待测。signal-22（§34）：成功后于 tick 287146（仍在 syncUntil 287285 内）重发 `pulse`，client `result=cooldown`、HUD `Support is cooling down`，server `pulseAt/syncUntil/lastPulse` 未变、未再次执行，且 `signals` 仍 A=ready/B=wait（拒绝不消耗准备点）；随后 `cancel` 清空槽位并等 tick 287307 越过 syncUntil，空槽 pulse 返回 `not_ready`、HUD `Waiting for confirmation`，server 不新开冷却（仍 287085/287285）也不清历史。**仍缺**：冷却结束后的成功执行、客户端倒计时与服务端剩余误差 ≤1 秒、重进后以服务端剩余冷却为准。

### E. 救援（E01–E08）

#### E01 玩家救女仆

- 前置：P1 与 M1 在场；M1 可进入倒地/濒死状态（按实现构造）；M1 无图腾；倒地时长固定为 20 秒。
- 操作：P1 在 2.5 格内对 M1 持续救援 3 秒；server 回读。
- 期望：进入救援会话；进度按 3 秒推进；完成后 M1 恢复 30% 生命；进入 60 秒防循环；不转移物品、背包或所有权；双方动画与提示各一次。
- 权威回读：server 会话目标、阶段、截止时间；M1 血量与状态；60 秒防循环截止 tick；无奖励 / 物品计数。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§13）；`acceptance-runs/rescue-04/rescue-samples/`（17 个）、`downed.png`、`rescue-progress.png`、`recovered.png`。本轮是 Sora（女仆）救 Mira/Yuki（女仆），有 down/until、progress 0→56/50、恢复 hp 6.0（20 的 30%）和首次救援 bit 2；但 helper 不是 P1，缺少 2.5 格/3 秒的 server 断言、60 秒防循环、物品/动画/提示。角色不匹配，记待测。另见 `AUTOJS_ACCEPTANCE_REPORT.md`（§53）与 `acceptance-runs/e01-player-rescue-01/`：单人真实 P1 在 1.2 格内救援真实绑定 M1 女仆，60 tick（3 秒）完成、恢复 30%（hp 6.0/20）、guard 1200 tick、物品/所有权不变、提示各一条；当时未见双方动画（P1 `swinging=false`、M1 `hurtTime=0`），无真实 P2。其后 `acceptance-runs/e01-fx-02/E01_player_rescue_notes.md`（`build/`、`evidence/`）补测：双方各一次挥手 + 6 粒子、重复请求无重播、提示各一次，60 tick、恢复 30%、guard 1200 tick、物品所有权保持；新 jar 217768 B、SHA256 `d0cbccd0044097fe6206fb4560ab5f7d5f2c884d1bd09a88feb6a68b711aaf8c`、46 tests 全过、89 条目；截图 `E01_recovery_particles_third_person_client.png` 的 HUD 96% 非完成时间证据。限制：持枪未测，TACZ 可能取消挥手，勿泛化。主代理按原 E01（只要求 P1 与 M1）裁决通过，状态改记通过。

#### E02 女仆救玩家

- 前置：M1 具备救援能力；P1 倒地 20 秒；P1 无图腾。
- 操作：让 M1 自动或按指令在 2.5 格内持续救援 3 秒；server 回读。
- 期望：M1 靠近并救援；P1 恢复 30% 生命；进入 60 秒防循环；M1 不丢失、不复制；提示一次。
- 权威回读：server 会话救援者为 M1；P1 血量；M1 状态与位置；60 秒防循环截止 tick。
- 状态：通过
- 证据：原旧证据（历史）：`AUTOJS_ACCEPTANCE_REPORT.md`（§13）；`acceptance-runs/rescue-04/rescue-samples-2/`（14 个）、`downed.png`、`rescue-progress.png`、`recovered.png`。本轮 victim 是女仆 Yuki/Mira、helper 是女仆 Sora，不是 M1 救 P1；有女仆 rescue 路径和 30% 恢复，但没有 P1 倒地、防循环截止 tick、提示次数。角色不匹配，当时记待测，仅作历史。新证据：`acceptance-runs/e02-auto-01/E02_maid_rescue_notes.md` 与 `evidence/`（2026-12-17 新隔离世界 `acceptance-e02-auto-01`，单人 Dev + 真实女仆 M1 `30c7c5f4-37e4-449c-8cc6-cb1788403a01`）：M1 从 6.099 格自动趋近至 2.398 格，连续 60 tick 救援，P1 恢复 6/20（30%）、guard=2416，重进保持，down/rescue 提示各一次；主代理裁决通过，状态改记通过。

#### E03 互救

- 前置：P1 与 M1 同时处于可互救状态（按实现构造）。
- 操作：同时发起互救；server 回读；观察结算。
- 期望：同一目标同一时刻只存在一个有效会话，先建立者优先；后发起被拒绝并提示；不双重恢复、不无限互拉；双方最终状态一致；无死锁。
- 权威回读：server 两个会话的阶段与归属；双方血量；执行计数；最终会话 absent。
- 证据：`acceptance-runs/e03-claim-01/E03_mutual_rescue_notes.md`、`E03_run_summary.json`、`build/`、`evidence/`（2026-12-17 新隔离世界 `acceptance-e03-claim-01`，`neoforge-1.21.1`，AutoJS 28641；`clean build verifyHotDebug` 成功，8 suite **61 tests** 全过，jar **220666 B**、92 条目、0 调试类）。主场景：M2 倒地后 M1 自动建立救援（progress 1..59 连续，217 采样/61 tick），P1 在 0.8 格内发起 `rescue` 被拒不覆盖，返回 busy 且 HUD/队册提示 `A teammate is already helping`，tick 1917 单次完成（HP 6.0、guard=3117、badges 2）。反向场景：M2 坐下无自动 helper，M1 倒地后 P1 先建立会话，进度 5 时放开 M2 并重复 P1 同一请求不重置（seq 6→8 均 ok），helper 全程为 P1，tick 2018 单次完成（HP 6.0、guard=3218、badges 2）。限制：单人集成服务器，无真实第二玩家；未构造严格同时双向互救。主代理裁决：已验证先占与拒绝提示、幂等与单次恢复，不等于严格同时互救，E03 **保持待测**，总统计不变（19 通过 / 50 待测 / 4 阻塞 / 0 失败）。
- 状态：待测

#### E04 救援中断

- 前置：救援进行中，3 秒进度大于 0 且小于 3 秒。
- 操作：救援者离开 2.5 格、受击、切换目标；目标被传送；再次尝试救援。
- 期望：离开 2.5 格或中断即终止本次救援；重新救援需重新持续 3 秒，进度不累积；无幽灵进度；目标不因普通中断立即死亡（20 秒超时除外）。
- 权威回读：server 会话阶段、进度、是否 absent；目标血量；重试生成新会话。
- 状态：通过
- 证据：`acceptance-runs/e04-interrupt-01/E04_rescue_notes.md`、`E04_run_summary.json`、`build/`、`evidence/`（2026-12-17，`neoforge-1.21.1`，AutoJS 28641，新隔离世界 `acceptance-e04-interrupt-01`，单人 Dev + 真实 `EntityMaid` M1/M2；`status` 先行、首条 client eval 为 `AutoJS.background(true)`、主音量 0.0、`eula=false` 未改、正常 `mc.stop()`）。Attempt 2：M1 倒地后 TeamWire rescue 进度至 10；P1 退至 3.5 格、P1 受非致命伤 1 点、M1 传送至 30.04 格外均立即中断（helper 空、progress 0、busyP=false、until=960 与 HP=1.0 不变），回 2.5 格内重试各从 0 重新计时；切换救援 M2 时 M1 会话取消（helper 空/progress 0），M2、M1 各连续采样 60 tick 完成，HP 均恢复 6.0（30%），无幽灵进度。`clean build verifyHotDebug` 成功，7 suite 58 tests 全过，jar 219849 B、91 条目、0 调试类。第一次驱动误停致测试女仆超时死亡，单独归档 `attempt1-failed/`，不计通过。限制：单人集成服务器、无真实第二玩家；H 键为 GLFW 回调、队册为 AUI DOM click。

#### E05 超时死亡

- 前置：救援开始后不完成；倒地 20 秒截止 tick 已记录。
- 操作：等待 20 秒加缓冲；server 回读；检查掉落与通知。
- 期望：目标死亡一次；掉落、统计、通知各一次；会话结束；救援者退出；不能靠重复救援刷物品。
- 权威回读：server 目标存活为 false、死亡时间、掉落记录、会话 absent；奖励/物品计数。
- 状态：通过
- 证据：`acceptance-runs/e05-timeout-01/E05_timeout_notes.md`、`evidence/E05-analysis.json`（`allPassed=true`）、`E05_rescue_timeout_client.png`（134714 B，DeathScreen “You Died!”）。2026-12-17 新隔离非极限世界 `acceptance-e05-timeout-01`（seed 20261217，单人 Dev + 真实 `NoAI=false` M1，AutoJS 28641、`verifyHotDebug` 成功、`status` 先行、首条 client eval 为 `AutoJS.background(true)`、主音量 0.0、`eula=false` 未改、正常 `mc.stop()`）：tick 10100 唯一一次 generic 致命伤倒地、`until=10500`（400 tick）；M1 救助于 tick 10114 progress=1（观测 1/2），tick 10115 移至 39.42 格外同平台坐下隔离，tick 10117 会话释放（`helper=""`、progress=0、busy 双 false）；恰 tick 10500 死亡（持续采样至 tick 10540），`statsDeaths 0→1`、掉落仅 stone×5 与 bread×3 两实体（UUID 唯一）、`badges=0`、死亡日志/聊天各一次；原版重生 HP20/背包空、无 down/busy 残留，旧掉落未复制，重试 self→`invalid_target`、未倒地 M1→`not_down`、target=null→`ok`；525 eval + 6 status 三字段齐全（4 条探针失败原样保留）。仅单人集成服务器，无真实 P2/专用服务器；按裁决记通过。

#### E06 不死图腾

- 前置：目标持有不死图腾；可造成致命伤。
- 操作：造成致命伤；观察图腾触发；随后尝试救援；server 回读。
- 期望：图腾消耗 1 个并保住目标；不进入救援或立即结束救援；无额外图腾消耗；无敌帧/冷却正确；提示一次。
- 权威回读：server 图腾数量、目标血量、会话状态、图腾冷却。
- 状态：通过
- 证据：`acceptance-runs/e06-totem-01/E06_totem_notes.md`、`E06_rescue_totem_client.png`（截图含图腾激活动画与无救援/倒地提示的 HUD）。2026-12-17 新隔离世界 `acceptance-e06-totem-01`（单人 Dev + 真实绑定女仆 M1，AutoJS 28641、`status` 先行、首条 client eval 为 `AutoJS.background(true)`、主音量 0.0、`eula=false` 未改、正常 `mc.stop()` 退出）：唯一一次致命伤 `p.hurt(generic, 100.0)` 后原版图腾激活一次（统计 0→1，客户端图腾粒子爆发 episode 唯一、图腾粒子 0→20→0），P1 主/副手图腾总数 2→1（仅主手消耗，副手仍 1）、HP 1.0、吸收 8.0、`invulnerableTime` 20→0 单调衰减、`isOnCooldown(totem)=false` 无独立物品冷却，未倒地、无 down/rescue 会话或通信；P1 自救 `rescue` 返回 `invalid_target`，对未倒地 M1 `rescue` 返回 `not_down`，M1 未受致命伤（HP20、图腾未消耗）。原矩阵各项满足，按裁决记通过；仅单人集成服务器路径，专用服务器与真实第二玩家未覆盖。

#### E07 救援中重登

- 前置：救援进行中，分别以救援者和目标身份测试。
- 操作：救援者重登；另起一次让目标重登；server 回读。
- 期望：救援者重登即中断并取消会话；目标重登保留剩余倒地时间且会话取消；重登不刷新剩余时间，不能借重登延长或重置；无重复救援者 / 目标；无无敌残留。
- 权威回读：server 会话、阶段、截止时间；实体数量；双方血量；重登前后剩余倒地时间对比。
- 状态：待测
- 证据：`acceptance-runs/e07-relogin-01/helper/E07_helper_notes.md`、`target/E07_target_notes.md`、同目录 10 张 PNG 与 `E07-*-analysis.json`（`allPassed=true`，详见报告 §57）；`acceptance-runs/e07-logout-02/helper/E07_logout_notes.md`、4 张 PNG 与同跑次 `build/`（53 tests 全过，详见报告 §58）。§57 常驻服风险已加同步清理：`Dispatch.onPlayerLoggedOut` 现同步调用 `Aid.onLogout`；`e07-logout-02` 在单人集成服直接构造并调用该处理器两次，helper 立即清空、progress=0、busyP=false、`until=615` 不变且幂等，0.45s 后未续接，重新救援从 0 起完整 60 tick。**仅直接调用处理器，未向 `NeoForge.EVENT_BUS` 广播，不是常驻/专用服真实断线或快速重连；该场景未测，E07 仍待测。**

#### E08 防循环

- 前置：一次救援已完成；目标处于 60 秒防循环窗口内；可再次造成致命伤。
- 操作：窗口内再次造成致命伤并尝试救援；等待 60 秒窗口结束后再次造成致命伤；server 回读。
- 期望：窗口内再次受到致命伤不进入倒地，救援请求被拒绝；窗口结束后可正常进入倒地；计数准确；重进不重置防循环窗口。
- 权威回读：server 防循环截止 tick、救援次数、窗口内结果；奖励 / 物品计数；重进后截止 tick 一致。
- 状态：通过
- 证据：`acceptance-runs/e08-guard-01/E08_guard_notes.md` 与 `E08_rescue_anti_loop_client.png`（2026-12-17 新隔离世界 `acceptance-e08-guard-01`，单人 Dev + 真实女仆 M1，单人 `runClient` 集成服务器；主代理按 E08 原文判定通过）。首次救援 tick 2408 完成，HP 6.0/20、`guard=3608`（2408+1200）、`badges=2`、`statsDeaths=0`、物品无掉落无复制；正常停服重登后 tick 3165 读回 `guard` 仍为 3608，未重置/延长。窗口内 tick 3167（剩余 441 tick，`invulnerableTime=0`）普通致命伤仅在 guard 内走正常死亡一次（`isDown=false`、`downs=[]`、`statsDeaths 0→1`、`Dev died` 日志一条），不倒地、无自动救援（M1 未坐下/未建会话、保持 alive/HP20）；玩家掉落仅原物品 2 实体（stone×5、bread×3，UUID 各自唯一），原版重生后背包空、掉落未复制、guard 仍 3608。**自救/救援请求 `invalid_target` 对任意未倒地玩家均成立，不能单独证明 guard；guard 核心证据为窗口内致命伤走正常死亡而不倒地，与窗口结束后同一伤害正常倒地对照。** 窗口过期后（tick 3640 采样 `entryHas=false`）tick 3661 再次致命伤正常倒地（`until=4061`），M1 自动趋近连续 60 tick 于 tick 3728 完成救援，HP 6.0/20、`guard=4928=3728+1200`；`badges` 仍 2（重复救援不增）、`statsDeaths` 仍 1、背包仍空、掉落仍 2 实体同 UUID 未复制、M1 同 UUID 且未复制。与 E01 已有 guard 保护期区分：E01 中对未倒地 M1 的救援请求返回 `not_down` 属正常保护逻辑，非本轮自救 `invalid_target` 场景；两者不混作 guard 证明。限制：仅单人集成服务器，无真实第二玩家/多人互救，不宣称 P2 实测；仅本新建隔离世界与本次测试物品，截图仅为阶段记录，tick 结论以 server 回读为准。

### F. 徽记、区域与支援（F01–F06）

#### F01 徽记成长

- 前置：新队伍；`badges=0`；可完成首次有效到达、首次救援、首次同步。
- 操作：完成首次有效到达；重复到达；完成首次救援；完成首次同步；再次完成同类事件；重进；server 回读。
- 期望：三类首次事件各获得 1 个徽记（bit 1/2/4），重复同类不再增加；徽记数最多 3，位掩码最终为 `1|2|4`；等级随徽记数提升，最多 3 级；UI 与 server 一致；重进保持。
- 权威回读：server `badges` 位与计数、等级、事件记录；重复事件返回 false / 不增加；重进前后一致。
- 状态：通过
- 第二阶段 `phase2-01`：`F05-L0/L1/L2`、`F01-pulse-result` 对应 0→1→3→7；重复到达、同步分别保持 1、7，`F01-reloaded` 双端重进保持 7，HUD 为 LV.3。首轮救援夹具超距，正式救援用 F01b。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§12、§13）；`acceptance-runs/movement-03/`、`rescue-04/`。go 后 `badges=1`（bit 1），pulse 后 `badges=5`（bit 1|4）；rescue-04 第一次救援后 `badges 5→7`（新增 bit 2），第二次救援仍为 7，HUD 显示 LV.3。已观察到 1|2|4 组合和重复救援不增长；但无重复到达/重复同步、server 事件记录、重进前后一致。取证不完整，记待测。

#### F02 支援 1：区域发现

- 前置：新世界；按维度和水平坐标各自向下整除 64 区分区域，A、B 可进入；跨维度区域 C 可进入；支援 1 已解锁且冷却就绪。被动首次到访与主动扫描分别取证，首次到访不消耗扫描冷却。
- 操作：首次进入 A；再次进入 A；进入 B；进入 C；重进；server 回读。
- 期望：首次发现共享情报并提示一次；重复进入不重复计数；各区域独立；跨维度区域独立；重进保持；不生成物品、生物或地形。
- 权威回读：server 已发现区域集合、发现计数、提示次数、支援冷却。
- 状态：通过
- 第二阶段 `phase2-01`：主世界 0/0、1/0 与下界 0/0 分别记录 1815、10565、10631，`client.log` 各一次 New area，`F02-A2` 复访未重复，`F01-reloaded` 保持三条，支援冷却均为 0。

#### F03 支援 2：分享补给

- 前置：T1 等级 ≥2，支援就绪，关闭自然回血。P1 有两种食物，P2 在 8 格内、背包满且缺 ≥4 HP；另有较远的受伤在编女仆及更近的无队伤员 P3。
- 操作：P1 请求 `share_supply`，立即重试，P3 也请求。每次冷却结束后分别测 P2 仅缺 1 HP、女仆最近、仅有 8 格外伤员、全员满血、P1 无食物但有合格伤员。
- 期望：首次仅 P2 恢复 4 HP，满包不影响治疗；缺 1 HP 时仅恢复 1，女仆最近时仅治疗该女仆。每次成功只扣 P1 首个食物槽 1 份，接收方背包不变，队内提示一次，队伍此项冷却 1200 tick。P3 不受益且请求返回 `not_in_team`；重复请求 `cooldown`，无目标 `no_target`，无食物 `no_supply`，拒绝时不扣食物、不回血、不新增或延长冷却。
- 权威回读：server 候选 UUID、距离、治疗前后生命值与上限、双方逐槽背包、队伍 `share_supply` 截止 tick；对照客户端结果与提示。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§13）；`acceptance-runs/rescue-04/`。两次 DOM 点击 `Share supplies Request` 均 `result=ok`；bread 3→2→1（消耗可确认）；Yuki 14→19（+5）、Mira 8→14（+6）。但 run-notes 明确观测值包含自然恢复，补给自身的精确治疗量无法隔离（`52-final` 无补给的 Yuki 6→8、Mira 15→16 也证明自然恢复存在）；没有 P2/P3、非队员拒绝、冷却内再次分享拒绝、重复分享、满包/上限、提示次数。取证不完整，记待测。

#### F04 支援 3：呼叫附近空船

- 前置：附近有既有空船（无乘客）；支援 3 已解锁且冷却就绪；记录附近船只数量。
- 操作：触发支援 3；server 回读；让 1 名乘客上船后再触发；无空船时触发。
- 期望：仅调用附近既有空船，不生成新船；空船时生效一次；有乘客时不调用；无目标不消耗；冷却 60 秒；client 反馈一次。
- 权威回读：server 支援 id、状态、冷却；船的 UUID 与乘客列表；附近船只数量前后不变。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§14、§27、§31）；`acceptance-runs/boat-05/`、`callboat-17/`、`callboat-17b/`、`callboat-17c/`、`callboat-17d/`、`callboat-18/`。boat-05：空船 DOM click `result=ok/action=support`、船数 1→1、仅新增 Oak Boat 标记，截图 `F04_call_empty_boat_client.png`（78249 B）；载客 2 时 `no_boat`、船数仍 1、cooldown 0、无新标记。callboat-17（首条 `BG` 报错历史保留、不作严格验收证据）：干地 `no_safe_water` 不消耗/不加冷却；真实水盆成功调用既有 boat2、船数 2→2、乘客 0；载客 `no_boat` 不生成不冷却。合规复测 17b（首条 `AutoJS.background(true)`）：空船成功、同一 boat2 UUID、船数 2→2、乘客 0、server extra `{call_boat:193252L}`（1200 tick）、client/server 标记 `entityUuid=0021974d...`，PNG `callboat_success_client.png`（65599 B）。17c：载客 boat2（Dev 在船）`no_boat`、extra `{}`、until 0、cooldown 0、marks `[]`、船数 2、无新船/标记，PNG `callboat_occupied_noBoat_client.png`（32713 B）显示 `No empty boat nearby`。17d：双真实水源池下同一 boat2 从 `(5.47186,106.52071,25.52331)` 实移至 `(-1.5,106.42739,25.5)`（raw 6.9719 格；run-notes 6.992 差异保留），玩家距离 12.993→7.084、船数 2→2、乘客 0、server until 206092（请求 204892，1200 tick）、标记 `entityUuid=0021974d...`，PNG `callboat_success_client.png`（70071 B，52 s）；全部脚本失败/偏差保留。**callboat-18 一次性通知（`chat_early.png` 322089 B，854×480）**：干地 boat2 在 `(-9.5,106,20.5)` 呼船成功，请求 tick 213669、server extra `{call_boat:214869L}`（1200 tick），boat2 同 UUID 移到 `(-1.5,106.51,25.5)`、船数 2→2、乘客 0，标记 `a1a2b964-0731-44fa-be4c-ec1c492d52f8` 的 client/server `entityUuid=0021974d...`；`chat_early.png` 在请求后 173 tick 仅显示 **一条** HUD 通知 `Call nearby boat -2, 106, 25`，`chat_mid.png`（221 tick）与 `chat_late.png`（290 tick）已淡出且无重复；程序化聊天队列在 Rhino 不可访问，故以 PNG 为一次性通知证据，首轮成功的聊天因队册界面遮挡未拍到（`callboat_success_chat_client.png` 74521 B 仅显示冷却 60 s）。原矩阵期望“仅调用附近既有空船不生成新船、空船生效一次、有乘客不调用、无目标不消耗、冷却 60 秒、client 反馈一次”及 server 冷却/船 UUID/乘客列表/船数不变均有实测满足；物理鼠标、<1 s 采样不属原矩阵明文，不额外增设前提；矩阵截图名 `F04_call_empty_boat_client.png` 由 boat-05 真实截图提供，一次性通知由 callboat-18 `chat_early.png` 提供。**F04 记通过**；F06 仍待测（冷却内重复拒绝、跨维度/离线等未测）。

#### F05 支援解锁顺序

- 前置：新队伍；徽记 / 等级从 0 开始；记录三项支援解锁条件。
- 操作：等级不足时尝试区域发现、分享补给、呼叫空船；逐级提升后再次尝试；server 回读。
- 期望：支援按等级 1 区域发现、2 分享补给、3 呼叫附近空船依次解锁；未解锁时明确拒绝；每项冷却独立 60 秒；不生成物品、生物、载具或地形。
- 权威回读：server 等级、已解锁支援集合、拒绝原因、冷却。
- 状态：通过
- 第二阶段 `phase2-01`：`F05-L0/L1/L2`、`F01-pulse-result` 解锁数依次 0/1/2/3，六次未解锁请求均 locked。`F06-success0..2` 三项独立截止 10511/10518/10523，补给扣一，既有空船 UUID 保持。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§5.4、§13）；`acceptance-runs/rescue-04/`。等级 0 时 `discover` 返回 `locked`；rescue-04 在 badges 5 时 `discover`/`share_supply` 已 `unlocked:true`、`call_boat` 仍 `unlocked:false`，badges 7 时三项都为 `Request`。仍未记录逐级升级过程、未解锁拒绝和每项独立 60 秒冷却。取证不完整，记待测，不记通过、不记外部阻塞。

#### F06 支援冷却与安全

- 前置：三项支援均已解锁且冷却就绪；准备空船、补给与区域。
- 操作：60 秒内重复触发任意支援；冷却结束后再次触发；跨维度、离线或无目标时触发；server 回读。
- 期望：每项支援冷却 60 秒，冷却内拒绝且不消耗；无目标不消耗；跨维度 / 离线安全失败；不凭空生成、不强制加载区块；提示一次。
- 权威回读：server 支援 id、冷却截止 tick、消耗、拒绝原因、实体 / 船只数量。
- 状态：通过
- `phase2-01/F06-cross-safe` 跨维度无目标；`phase2-03` 补 FakePlayer 离线：仅 M2 受伤且距 2 格，分享 no_target，模拟发起者 player_offline。F06-eligible、F06-repeat、repeat-end 三项均完成首次、冷却拒绝与到期再用对照，每次前后区块 2601、强加载集合空、船 UUID 与数量不变，分享成功才扣一份。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§13）；`acceptance-runs/rescue-04/`。两次 `share_supply` 后 cooldown 分别为 1168/1182 tick，`support-cooldown.png` 显示 Share supplies 51 s，`52-final` 最终为 0；但没有冷却内重复触发拒绝、跨维度/离线/无目标、消耗与实体检查。取证不完整，记待测。callboat-17（本文件 §20、报告 §24）补充 `call_boat`：干地 `no_safe_water` 与上船 `no_boat` 均 client cooldown 0、server extra `{}`、until 0，船数不变、未生成；水面成功时 until 190897（请求 189697，1200 tick）。**首条 client eval 误发 `BG` 报错、`background(true)` 非首条，协议不符，不能据此记通过或作严格验收证据**；仍缺冷却内重复触发拒绝的实测、跨维度/离线、server 支援 id/状态/消耗检查。F06 仍待测。

### G. 通信与界面（G01–G08）

> 本组布局与显示以 client 只读状态和截图为证据；涉及队伍/女仆/标记数据时，另取 server 数据源回读，二者分开保存。

#### G01 通信优先级

- 前置：可产生确认、到达、失败、倒地、闲聊五类通信；HUD 或聊天可见。
- 操作：在短窗口内依次触发闲聊、倒地、到达；重复触发倒地；记录显示顺序。
- 期望：倒地等紧急消息优先于闲聊且不被覆盖；同类消息 5 秒内去重；关键消息不丢失；队列顺序可回读。
- 权威回读：client 通信队列与显示顺序；server 事件序列；两者条数一致；截图。
- 状态：通过
- 第二阶段 `phase2-01`：`G01-server/client` 通过 Comms.say 触发五类通知并重复倒地，双端队列 5 条、优先级 3/3/2/2/1，倒地未被闲聊覆盖，累计去重 1。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§17）；`acceptance-runs/comms-08/`。hold/go 由客户端 eval `TeamWire.send` 脚本驱动（H 为脚本调用 `keyboardHandler.keyPress`，页签/音色为 AUI DOM click，均非真实键盘/鼠标/轮盘）。server `Comms.describe` 与 client `TeamWire.state().getList("comm")` 回读：tick 90149/91666 到达时 `arrived(priority2,seq11/15)` 排在 `confirm(priority2,seq10/14)` 前；tick 91706 无效前往产生 `failed(priority3,seq16)` 排在 `arrived(priority2,seq15)`、`confirm(priority2,seq14)` 前，client 顺序一致，队册行 `Let's try again! / Made it! / On my way!`。未触发 `down`/`chatter`，无五类消息短窗口顺序、倒地重复、关键消息不丢失与 P2/server 事件计数核对，取证不完整，记待测。

#### G02 通信去重

- 前置：同一条消息可在 5 秒去重窗口内重复触发。
- 操作：连续触发相同内容 3 次；触发不同内容；等待 5 秒窗口结束后再次触发相同内容。
- 期望：窗口内只显示 1 次，合并计数符合实现；不同内容不合并；窗口结束后可再次显示；不吞高优先级消息。
- 权威回读：client 显示条数与去重计数；server 事件数；截图。
- 状态：通过
- 第二阶段 `phase2-01`：`G02-server/client` Alpha 三次仅显示一次，去重计数 1→3；Beta 独立，倒地优先，`G02-later` 窗口外再次显示 Alpha（seq 10）。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§17）；`acceptance-runs/comms-08/`。脚本驱动 `hold`：`17` tick 87128 为 `confirm(priority2,seq5,until87218)`；`19` tick 87143 立即重复仍为同一 `seq5/until87218` 无第二条（client `20` 一致）；`25` tick 88252 为空，`27` tick 89156 出现新 `confirm(seq8,until89244)`（client `28` 一致）。仅覆盖同类 confirm 两次去重与 >100 tick 后新条目；无连续 3 次、合并计数、不同内容不合并、精确 5 秒边界与高优先级不被吞，取证不完整，记待测。

#### G03 队册 4 页

- 前置：T1 有 2 名玩家、3 只女仆、2 个标记；P1 打开队册。
- 操作：逐页查看 4 页；翻页并关闭重开；P2 修改队伍数据；P1 停留在当前页观察更新。
- 期望：4 页内容完整（队伍、地图、协作、设置）；翻页无错位；数据实时更新；空态文案正确；不存在第 5 页。
- 权威回读：client 页面索引与字段；server 对应数据源一致；截图。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§10、§11、§12）；`acceptance-runs/roster-01/`、`hud-02/roster-full.png`、`settings-tab3.png`、`movement-03/map-tab1.png`、`signals-tab2.png`。Roster、Field map、Coordination、Command settings 四页现都有截图；但只有 `Dev` 一个玩家，P2 修改后的实时更新未测，翻页无错位、无第 5 页未验证。实现存在但取证不完整，记待测，不记通过、不记外部阻塞。

#### G04 轮盘

- 前置：G 轮盘快捷键可用；四瓣为上前往往、右守护、下集合、左驻留；部分选项处于冷却。
- 操作：按住 G 打开；指向可用选项后松开；再次打开后在中心区松开取消；对冷却中的选项尝试执行。
- 期望：四瓣方向与功能符合设计；中心区松开取消且不执行；不误触；client 预测与 server 执行结果一致；冷却项置灰且不可执行；无卡轮盘或残留遮罩。
- 权威回读：client 轮盘状态/选项；server 执行记录与冷却；截图。
- 状态：通过
- `phase2-01/G04-a..g` 覆盖四向、中心取消和全局限流。`phase2-03/G04-wheel.png` 仅守护置灰（6576 < 6582，全局限流 0），松开 seq 仍为 6；到期可切换、重发被拒，冷却中可驻留。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§5.6、§12、§20、§21）；`wheel.png`、`acceptance-runs/movement-03/wheel-hold.png`、`acceptance-runs/display-11/dusk_wheel_disabled.png`、`all_restored_wheel.png`；`acceptance-runs/wheel-12/wheel_2560x1440_s1_{cancel,hold,regroup}.png`、`wheel_1280x720_s3_{cancel,hold,regroup}.png`。G 键打开 `CommandWheel`，`wheel-hold.png` 显示 Hold 高亮、中心 `04`；display-11 补充 12 组分辨率/缩放下轮盘打开后大小等于 guiScaled、顶部扇区高亮居中、`mouseMoved` 中心取消 + G 松开后 screen none 且 seq 0→0；Dusk 范围（0 名女仆）下四扇区全暗灰、中心 ×、`Dusk / 0`、`Release to cancel`，G 松开无包发送 seq 仍 0；恢复 Team（3 只）后 `all_restored_wheel.png` 显示 `Team / 3` 与可用 `Go to`，中心取消 seq 0。wheel-12 补充（§21）：2560×1440 scale1（GUI 2560×1440、wheelScale 4）与 1280×720 scale3（GUI 427×240、wheelScale 1）两档下，中心取消（2560: offset 80/多 20×4；1280: offset 20/多 20×1）后 screen none、seq/result/action 不变；左移选 Hold、下移选 Regroup，松开 G 后 seq 各 +1、client `result=ok`、三只女仆分别变为 `arrived/hold` 与 `follow/follow`；对应 `wheel_*_{cancel,hold,regroup}.png`。仍缺：OS 物理鼠标/键盘（G 为 keyPress 回调、指向为合成 `mouseMoved`）、冷却中选项置灰与不可执行、server 端执行/冷却回读（只有 client TeamWire state）。仍记待测，不记通过、不记外部阻塞。

#### G05 HUD 显隐

- 前置：HUD 正常显示；快捷键可用；记录初始模式。
- 操作：依次切换精简、常显、隐藏；重进；在战斗中触发；再切换显示。
- 期望：三种模式均生效；隐藏后无残留可点击区域；快捷键生效；重进保持；战斗/对话不强制弹回；恢复显示后内容完整。
- 权威回读：client HUD 模式与配置；重进后配置；截图。
- 状态：通过
- `phase2-03`：J 键回调循环、隐藏重启保持、六点无残留，真实 M1 的 AIChatScreen 及 Husk 锁定 Dev 后仍隐藏；恢复常显后 M1/M2 信息完整。见 `G05-*` 与 `G05_hud_visibility_client.png`。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§11、§19）；`acceptance-runs/hud-02/hud-compact.png`、`hud-hidden.png`、`hud-default.png`、`hud-right.png`、`hud-small.png`；`acceptance-runs/locale-10/zh_hud.png`、`zh_hud_compact.png`、`zh_hud_hidden.png`、`restart_hidden.png`、`restart_full_zh.png`。locale-10 补充：J 键（脚本调用 `keyboardHandler.keyPress` GLFW 回调，不是 OS 物理键盘）从 full→compact（`MODE=compact`、overlay 1）→hidden（`MODE=hidden`、overlay 0、allCount 1）；以 hidden 状态正常停服重启同一世界后 `53/54` 仍为 overlay 0/allCount 1（`restart_hidden.png`），再按一次 J 恢复 full（overlay 1/allCount 2、`restart_full_zh.png`）。仍未测试隐藏后残留可点击区域的命中、战斗/对话不强制弹回、OS 物理快捷键；三模式与 non-default 重登已补证据，仍记待测，不记通过、不记外部阻塞。g05-hud-01（2026-12-17）补充：`acceptance-runs/g05-hud-01/`（`G05_hud_visibility_notes.md`、`run-notes.json`、`evidence/` 89 个带编号 JSON = 87 条 eval + 2 条 status，另 2 个 `phase_*_summary.json` 为汇总文件、非 eval，全部含 `isError`/`ok`/`diagnostics`，83 条 eval `isError=false, ok=true`，4 条脚本探针错误原样保留；`scripts/` 93 个脚本；9 张 854×480 PNG：矩阵指定名 `G05_hud_visibility_client.png`（304028 B）、`G05_hud_full_client.png`（237784 B）、`G05_hud_compact_client.png`（235443 B）、`G05_hud_hidden_client.png`（231088 B）、`G05_hud_restored_full_client.png`（233976 B）、`G05_hud_relogin_hidden_client.png`（337207 B）、`G05_hud_relogin_full_client.png`（304578 B）、`G05_hud_hidden_combat_client.png`（229324 B）、`G05_hud_hidden_chatscreen_client.png`（226561 B））。环境 `neoforge-1.21.1`/JDK 21、AutoJS 1.0.2 + Rhino 2101.2.7-build.81（无 KubeJS）、端点 `127.0.0.1:28641`，`status` 先行、首条 client eval 为 `AutoJS.background(true)`、全程未 `background(false)`，主音量 0.0、`pauseOnLostFocus=false`，`run/eula.txt` 保持 `eula=false` 且 sha256 前后一致；仅新建并两次打开隔离世界 `acceptance-g05-hud-01`（seed 20261217，Survival/Normal，单人 `Dev`），未打开或修改既有存档。实测：J 键（`keyboardHandler.keyPress/keyRelease` GLFW 回调，非 OS 物理键盘）full→compact→hidden→full，配置与 overlay 同步（full/compact overlay 1、all 2；hidden overlay 0、all 1；恢复 full overlay 1、all 2；`#hud` rect full/恢复 `14,14→297,133`、compact `14,14→297,48.4`；恢复 full 后文本/class/rect/overlay 与基线逐项 9/9 一致）；hidden 时全部 AUI 文档无 `#hud/#team/#count/#rows/.member`，以 full 基线 6 个 HUD 采样点 `Document.hitTest` 无 HUD 元素命中、仅 `devtools/toast.html` 的 BODY，`interceptsMouseEventsAt=false`、`MouseEvent.tiggerEvent` 的 mousedown/mouseup/click 全 false（AUI 命中层验证，非 OS 物理鼠标）；选中 hidden 后正常 `mc.stop()` 重开同一世界仍 `MODE=hidden`、overlay 0、all 1、无 HUD DOM 且 6 点无命中，重登后按 J 正常恢复 full 并与基线 9/9 一致；hidden 下对 `NoAI=true` 安全牛 `G05CombatCow` 近战一次（牛 10.0→9.0、玩家 20.0 无伤存活）后仍 hidden、overlay 0、无 HUD DOM、6 点无命中（仅安全非致命普通近战，未测危险/倒地战斗态）；`TeamBookScreen` 与 `ChatScreen` 开关前后均保持 hidden、overlay 0、无 HUD DOM、6 点无命中，仅作对话类界面代理，真实 NPC/女仆对话未验证（本 mod 与新世界无 NPC 对话系统），不将二者当作真实对话；退出前 HUD 全局配置恢复原值 `MODE=full/SIZE=normal/SIDE=left/MARKERS=on/SUBTITLES=on/TONE=calm`，`options.txt` 回读 `master=0.0/pauseOnLostFocus=false`，`eula.txt` 仍 false 未改，`run/saves` 仅新增 `acceptance-g05-hud-01`。**未覆盖：真实 NPC/女仆对话、OS 物理键盘/鼠标、危险/倒地战斗态、专用服务器。此为 G05 部分实测补充，并非完整 G05 通过；G05 状态保持待测且不计入 12 通过，矩阵仍为 12 通过 / 57 待测 / 4 阻塞 / 0 失败。**

#### G06 HUD 缩放

- 前置：HUD 显示；记录所有缩放档位。
- 操作：逐档调整；每档检查布局、文字与点击命中；选择一档后重进。
- 期望：各档不重叠、不越界；点击命中与视觉一致；文字不截断；重进保持；无闪烁。
- 权威回读：client 缩放配置与元素边界；重进后配置；截图。
- 状态：通过
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§11 历史 `acceptance-runs/hud-02/` 仅补 normal/small 截图，保留为历史）；`acceptance-runs/g06-hudscale-01/`（`G06_hudscale_notes.md`、`run-notes.json`、`evidence/` 208 个带 label JSON：206 eval + 2 status，均含 `isError`/`ok`/`diagnostics`，2 条 isError=true 为脚本探针 `030-probe-layout` 与重登首轮 server 未注册 `305-poll-00`，均重试成功并原样保留；`scripts/`、`runclient-session1.log`、`runclient.log`、18 张 854×480 PNG 含 `G06_hud_scale_client.png`）。2026-12-17，`neoforge-1.21.1`/JDK 21，AutoJS 1.0.2 + Rhino 2101.2.7-build.81（无 KubeJS），端点 `127.0.0.1:28641`，`status` 后首条 client eval 为 `AutoJS.background(true)`、全程未 `background(false)`，主音量 0.0、`pauseOnLostFocus=false`、`eula.txt` 保持 false；新建隔离世界 `acceptance-g06-hudscale-01`（seed 20261217，Survival/Normal，单人 Dev），未动既有存档。三档 normal/small/large 均实测：设置页 6 个 HUD 按钮（`cmd6..cmd11`）中心 `Document.hitTest` 命中自身 `id`/`BUTTON` 后 DOM `click()`，按钮标签（`Size: Medium/Small/Large`）、`config.properties`（`SIZE=normal/small/large`）与 `#hud` class（`left normal/small/large`）一致；逐档 `full→compact→hidden→full` 与 `markers on→off→on` 交互后 overlay/rows/恢复 rect 正常；3 档各状态含通知/字幕与重登/恢复共 19 个 HUD 快照几何断言 **0 越界/重叠**，短名 Sora/Yuki/Mira、状态、单行通知、两行通知（`A similar waypoint is nearby`）与字幕文字完整可见；每档 5 次 rect 采样一致；日志无渲染异常，AUI `resourceFailures=0 resourceRestarts=0`；`SIZE=large` 正常 `mc.stop()` 重登后保持 `SIZE=large`、`#hud` class `left large`、rect `14,14→297,147.4`、`overlayCount=1`/`hudCount=1`/`memberCount=3`，随后设置页恢复全局 HUD 配置原值（`MODE=full/SIDE=left/SIZE=normal/MARKERS=on/SUBTITLES=on/TONE=calm`）并正常退出。局限：仅 854×480 窗口、guiScale 0（GUI 427×240）、`en_us`、单人集成服务器（无专服/无第二玩家）；点击为 DOM `hitTest` + `Element.click()`，非 OS 物理鼠标；3 只 `EntityMaid` 由 server 侧生成作 HUD 行 fixture 并 UI Bind；成员名为短名，未做超长名/超长本地化文本截断压力；闪烁仅用每档 5 次 rect 采样与截图/日志观察，非逐帧录像，不能完全排除瞬时闪烁；G07/G08 未由本轮覆盖，保持待测。按原矩阵 G06 期望全部满足，记通过。

#### G07 不同分辨率

- 前置：窗口分辨率可调；GUI scale 可调。
- 操作：分别在 1280×720、1920×1080、2560×1440 下使用 GUI scale 1/2/3/4，打开队册、轮盘和 HUD。
- 期望：布局正常，无裁剪或重叠；轮盘居中；字体清晰；点击命中正确；切换过程不崩溃。
- 权威回读：client 分辨率、GUI scale、元素边界；截图；日志无渲染异常。
- 状态：豁免
- 用户明确忽略分辨率问题，不计通过、不阻塞第二阶段。`phase2-01` 有 12 组请求、36 张截图与 48 个页签 hitTest。1280×720 请求 4 实得 3，只有 11 个不同组合；HUD 同名返回覆盖。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§20）；`acceptance-runs/display-11/` 的 12 组×4 PNG（`{w}x{h}_s{scale}_{hud,book,coord,wheel}.png`，共 48 张）与额外 4 张。实际矩阵（`Window.setWindowed` + `Options.guiScale().set(Integer)` + `resizeDisplay`，未改 OS 分辨率）：1280×720 请求 1/2/3/4 → 实际 1/2/3/**3**（GUI 1280×720 / 640×360 / 427×240 / 427×240）；1920×1080 → 实际 1/2/3/4（GUI 1920×1080 / 960×540 / 640×360 / 480×270）；2560×1440 → 实际 1/2/3/4（GUI 2560×1440 / 1280×720 / 854×480 / 640×360）。**明确缺项：1280×720 请求 scale 4 被 Minecraft 自身 `calculateScale` 按 framebuffer 高度/240 夹限为实际 3，选项也变为 3（`22-scale-set4-clamp.json`），与 s3 相同，不能当作 GUI scale 4 验证。** 已覆盖子场景：12 组 framebuffer/windowLogical 与请求分辨率一致、HUD overlay=1 且文档 rect 14..297×14..133、队册 4 页签 `tabsInView=true`、Coordination `scrollW 656<=clientW 664` 且 rows/buttons 不出界（`matrix-summary.json`）；`Document.hitTest` tab2 中心返回 `id=tab2/tag=BUTTON`，DOM click 后标题变 `Coordination`；轮盘打开尺寸等于 guiScaled、顶部扇区高亮居中、中心取消 + G 松开后 screen none 且 seq 0→0；切换与恢复过程无崩溃。缺项：OS 物理鼠标点击失败（`07/09-hit-test` 的 `screen.mouseClicked`/ClientHooks 返回 false、标题不变，仅 DOM hitTest + DOM click）；G 键为 `keyboardHandler.keyPress` 回调、轮盘指向为合成 `mouseMoved`，非 OS 物理输入；仅逐组验证 tab2/Coordination，未逐页遍历其余页签与全部按钮；字体清晰仅截图目视，无量化检查；2560×1440 scale1 轮盘固定像素半径显得很小但居中可辨，记录为观察。取证不完整，仍记待测，不记通过。

#### G08 中英文

- 前置：`en_us` 与 `zh_cn` 资源可用；可切换语言。
- 操作：切换英文和中文；遍历队册 4 页、轮盘、HUD、通信、标记和救援提示；检查长文本。
- 期望：全部键有翻译，无 raw key 或缺失；变量占位正确；长文本换行/省略不溢出；切换后即时生效，无需重启客户端。
- 权威回读：client 当前语言与缺失键扫描结果；截图；两类语言各一张。
- 状态：通过
- `LanguageResourcesTest` 两项通过，76 对语言键及动态键、占位符一致；`phase2-03` 等加载层消失后以 `en2-roster.png`、`zh2-roster.png` 及同前缀 HUD、轮盘、地图、协作、设置和救援图为准，中文救援另见 `zh-rescue.png`、`zh-revive.png`。初次英文图被加载层遮挡，未作通过依据。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§19、§20）；`acceptance-runs/locale-10/zh_roster.png`、`zh_settings.png`、`zh_map.png`、`zh_collab.png`、`zh_invalid_go.png`、`zh_wheel.png`、`zh_hud.png`、`zh_hud_compact.png`、`zh_hud_hidden.png`、`restart_full_zh.png`、`final_en_full.png`；`acceptance-runs/display-11/zh_small_tabs.png`、`zh_small_coord.png`。游戏内切 `zh_cn` 后 I18n/选项和 DOM 核验中文：队册 4 页（小队编成/共享地图/协作信号/指挥设置）、设置、地图、协作（操作成功/等待确认/三项支援）、V 标记草方块、无效前往反馈“目标无效，请重新选择”、轮盘前往/守护/集合/驻留且中心“全体”、HUD 归队/跟随/字幕“无法完成”；恢复 `en_us` 后 `book` 为 `Team roster`、`final_en_full.png`（243063 B）为英文 HUD。display-11 补充中文小分辨率：1280×720 请求 scale 4 实际 3（GUI 427×240）下切 `zh_cn`，队册标题小队编成、4 页签 rect 在 960×540 文档内（`zh_small_tabs.png` 112581 B），协作信号列表 `scrollW 656<=clientW 664`、行/按钮在视口内（`zh_small_coord.png` 110087 B）；首次中文小分辨率抓取因资源异步重载失败（`92` null screen、`111-wait-1..15` I18n 未定义），重启重拍有效。缺项：无缺失键/raw key 扫描，未覆盖救援提示英文/中文文案，未验证长文本换行/省略不溢出，英文侧只有 HUD 截图未逐页遍历；记待测，不记通过。g08-ui-01 补充（2026-12-17，新建隔离世界 `acceptance-g08-ui-01`，seed 20261217，单人 Dev，未打开或改动既有存档；端点 `127.0.0.1:28641`，`status` 后首条 client eval 为 `AutoJS.background(true)` 且全程未调用 `background(false)`，主音量回读 0.0、`pauseOnLostFocus=false`，`eula.txt` 保持 false 未改；`evidence/` 共 119 个 eval JSON 均含 `isError`/`ok`/`diagnostics`，2 个有意探针/脚本错误 `003-mute`（`java` 未定义）与 `013-empty-en-dom`（`g is not a function`）均有成功重试并原样保留）：仅实测 TeamBookScreen 本地化窄切片——英文 `en_us` 空队态 `No active squad` / `Create squad`（`G08_en_empty_client.png` 53089 B，854×480）；建队后设置页 6 个 HUD 选项经 DOM 点击逐值遍历全部 15 个循环状态、显示 13 个英文值 `Always show`、`Compact`、`Hidden`、`Medium`、`Small`、`Large`、`Left`、`Right`、`On`、`Off`、`Calm`、`Bright`、`Gentle` 并全部恢复原值（`evidence/settings_en_cycle_summary.json`、`G08_en_settings_client.png` 56544 B）；实时切换 `zh_cn`（无客户端重启）后页签 `01 小队编成`、`02 共享地图`、`03 协作信号`、`04 指挥设置`、标题 `指挥设置`，同法遍历 13 个中文值 `常显`、`精简`、`隐藏`、`中`、`小`、`大`、`左侧`、`右侧`、`开`、`关`、`冷静`、`活泼`、`温柔` 并全部恢复原值（`settings_zh_cycle_summary.json`、`G08_zh_settings_client.png` 55991 B、`G08_zh_settings_tabs_client.png` 58465 B）；解散后中文空队态 `暂无队伍` / `创建小队`（`G08_zh_empty_client.png` 54162 B）；恢复 `en_us` 后空队态 `No active squad` / `Create squad`（`G08_en_empty_restored_client.png` 52993 B）；无 raw key/不预期标签，HUD 配置恢复 `MODE=full/SIZE=normal/SIDE=left/MARKERS=on/SUBTITLES=on/TONE=calm`，正常退出（`runclient.log` 末尾 `BUILD SUCCESSFUL in 7m 5s`、`All dimensions are saved`）。证据目录 `acceptance-runs/g08-ui-01/`（`G08_ui_localization_notes.md`、`run-notes.json`、`evidence/`、`scripts/`、上述 6 张截图）。**这是 G08 的局部实测，仅覆盖空队态与设置页 13 个 HUD 值的中英显示/切换/恢复，不等于整个 G08 矩阵通过；原矩阵其余要求（队册全部 4 页完整正文、轮盘、全部 HUD、通信、标记与救援提示、长文本换行/省略/溢出、跨语言完整逐页遍历等）尚未覆盖，只有全部原始要求覆盖才可改记通过，故 G08 保持待测，不记通过。**g08-live-02 补充（2026-12-17，新隔离世界 `acceptance-g08-live-02`，单人 Dev，未改历史/代码/模型/EULA；`acceptance-runs/g08-live-02/` 含 `G08_live_notes.md`、`run-notes.json`、272 eval+2 status+3 summary JSON、`scripts/`、`build/` 与 15 张 854×480 PNG）：同一从未关闭/重开的 `TeamBookScreen`（identityHash `1911904857`）经语言 API+`reloadResourcePacks` 实时 `en_us→zh_cn→en_us` 双向切换，每次遍历 4 页签（标题/active class/DOM 文本切换并回 Settings），设置页 `cmd6` 英文/中文标签循环并恢复原值，无需重启客户端；`clean build verifyHotDebug` `BUILD SUCCESSFUL`，61 tests 全过，jar 220802 B / 92 条目；90 条保留探针错误（`006-poll-server-00..89` 调用不存在的 `IntegratedServer.getDifficulty()`，首读 `012-server-state` 成功），其余 eval 无业务失败；正常 `mc.stop()` 退出 0、配置恢复。旧图（`locale-10`/`display-11`/`g08-ui-01`）的页签残留/历史画面不作为同窗口切换证据，本次以同 identityHash 双向切换与逐页回读为准。**仅补队册 4 页与设置页切换局部证据，非全量通过（仍缺缺失键/raw key 全量扫描、轮盘/HUD/通信/标记/救援提示、长文本换行/省略/溢出与 P2/专服）；G08 保持待测、不记通过，状态与计数不变。**

### H. 构建产物与发布依赖（H01–H05）

#### H01 构建产物

- 前置：JDK 21；target 为 `neoforge-1.21.1`；验收执行阶段在干净工作区构建（不提交）。
- 操作：在该 target 执行 `.\gradlew.bat clean build`；记录退出码、耗时、产物路径。
- 期望：退出码为 0；jar 生成于 `build/libs`；无编译错误；common 源码被编入；日志无被当作错误的警告；不得用 common 单独构建替代目标矩阵。
- 权威回读：构建日志、退出码、jar 大小/时间/sha256；产物清单。
- 状态：通过
- 第二阶段 `phase2-01/build/`：NeoForge 1.21.1 干净构建退出 0，5.09 秒，231579 B / 94 条目，含 common Roster。`H01.txt`、`clean.log`、`entries.txt` 和指定截图对应 77 项单测的构建；仅追加测试后 `build verifyHotDebug` 79 项全过，主 Jar 哈希不变。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§19、§21）；`acceptance-runs/locale-10/run-notes.json`、`acceptance-runs/wheel-12/evidence/build.log`、`build-metrics.json`、`main-jar-manifest.txt`、`targets/neoforge-1.21.1/build/libs/`。已满足的实际证据：`wheel-12` 记录 `./gradlew verifyHotDebug clean build --console=plain --no-daemon`，`build.log` 为 `BUILD SUCCESSFUL in 14s`、`EXIT_CODE=0`、13:14:21–13:14:36（15s，`build-metrics.json`），任务含 `verifyHotDebug`（AutoJS 1.0.2 + Rhino 2101.2.7-build.81）、`clean`、`compileJava`、`jar`、`sourcesJar`、`test`、`build`；日志有 deprecation 注记/Gradle 9 告警但未被当作错误；主 jar 178399 B、sha256 `692ee7734292b99c8844215ce000c1e3b065e48a5f4212296e669cd31110bca3`、mtime 13:14:34.956090、77 条目（`main-jar-manifest.txt` 复核，含 common core 类），sources jar 73294 B。缺失：`H01_build_artifact.png` 产物截图未生成；构建发生在开发实例环境，不作为干净安装证据。仍记待测，不记通过。

#### H02 元数据

- 前置：H01 产物存在。
- 操作：读取 jar 内 `META-INF/neoforge.mods.toml`；核对 modId、版本、loader、版本范围、依赖；检查是否存在 universal 混装。
- 期望：元数据与 `gradle.properties` 及 target 配置一致；loader 正确；依赖完整且不含调试依赖；不声明不存在的依赖。
- 权威回读：metadata 原文；jar sha256；与配置逐字段对比。
- 状态：通过
- 第二阶段 `phase2-01/build/`：`H02.txt`、`neoforge.mods.toml` 与指定截图对应 231579 B 主包。逐字段比较模板和属性展开结果全部一致，5 个必需双端依赖，无混装或调试条目，不代替 H03/H05。
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§19、§21）；`acceptance-runs/wheel-12/evidence/metadata-neoforge.mods.toml`、`metadata-MANIFEST.MF`、`metadata-compare.json/.txt` 与主 jar（178399 B，sha256 `692ee7734292b99c8844215ce000c1e3b065e48a5f4212296e669cd31110bca3`）。已满足的实际证据：29/29 项 `all_match=true`：modLoader `javafml`、loaderVersion `[4,)`、license `MIT`、modId `tacticalteam`、version `1.0.0-SNAPSHOT`、displayName `Tactical Team`、authors `MerrySnow`、description 一致、mixins.config `tacticalteam.mixins.json`；依赖 `neoforge/minecraft/touhou_little_maid/tacz/apricityui` 的 type=`required`、versionRange `[21.1,)`/`[1.21.1,1.21.2)`/`[1.5.4-neoforge,)`/`[1.2.0-hotfix2,)`/`[1.3.2,)`、ordering `NONE`、side `BOTH` 与根/目标 `gradle.properties`、`ci.properties` 及模板一致；无 universal 混装、无调试依赖声明。首次误用 `neoforge_version_range` 产生假不匹配，按 `build.gradle` 修正为 `neoforge_121_version_range` 后全部匹配。缺失：`H02_mod_metadata_artifact.png` 未生成；构建/元数据核对在开发实例，不作为干净安装证据。仍记待测，不记通过。追加 `acceptance-runs/h02-metadata-01/h02-metadata-notes.md`（2026-12-17 只读核验当前磁盘 jar，未启动游戏/AutoJS、未改 EULA/存档/代码）：`targets/neoforge-1.21.1/build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` 实测 217282 B、sha256 `48a357f8bf27f14de11c9b4029f181cd45ce7fc661040ccf1eb1bd4a254f66fe`、89 条目（`jar-entries.txt`、`executed-commands.txt`）；直接解包 `META-INF/neoforge.mods.toml`（`metadata-neoforge.mods.toml`，949 B）与 `META-INF/MANIFEST.MF`（`manifest-MANIFEST.MF`，25 B，仅 `Manifest-Version: 1.0`），`metadata-compare.json` **40/40 项 `all_match=true`**（29 项元数据字段 + 11 项结构/universal/调试检查）：modLoader `javafml`、loaderVersion `[4,)`、modId `tacticalteam`、version `1.0.0-SNAPSHOT`、displayName `Tactical Team`、authors `MerrySnow`、license `MIT`、description 与 `mixins.config=tacticalteam.mixins.json` 同根/目标 `gradle.properties` 及模板展开完全一致，`ci.properties` 无元数据字段（`ci.java=21` 与工具链一致）；依赖恰为 5 项且全部 `type=required`、`ordering=NONE`、`side=BOTH`：`neoforge [21.1,)`、`minecraft [1.21.1,1.21.2)`、`touhou_little_maid [1.5.4-neoforge,)`、`tacz [1.2.0-hotfix2,)`、`apricityui [1.3.2,)`；jar 条目/解压内容大小写不敏感扫描 `autojs/rhino/kubejs/jarjar/latvian` 零命中，无嵌套 jar、无其他 loader metadata、无 universal 混装、metadata 无调试依赖声明。缺失：矩阵指定截图 `H02_mod_metadata_artifact.png` 仍未生成（仓库中未找到，任务禁止启动游戏或伪造截图），未在干净安装/运行环境中验证；H02 保持待测，不记通过，统计不变。

#### H03 无调试依赖

- 前置：H01 产物存在；准备一个未安装 AutoJS/Rhino/KubeJS 的干净实例。
- 操作：列出 jar 条目并搜索 AutoJS、Rhino、KubeJS；检查 metadata 与运行配置；在干净实例加载。
- 期望：jar 不含相关类、资源或依赖声明；开发运行配置不进入发布；干净实例可加载；缺这些 mod 不崩溃。
- 权威回读：`jar tf`/压缩包清单、依赖树、干净实例日志；`isError=false`。
- 状态：待测
- 证据：`AUTOJS_ACCEPTANCE_REPORT.md`（§19、§21）。已满足的静态证据：wheel-12 主 jar（178399 B、sha256 `692ee773...`、77 条目）`main-jar-manifest.txt` 搜索 `autojs|rhino|kubejs|jarjar` 无命中，metadata 不含调试依赖声明；`debug_autojs_runtime_classpath=true` 等开发运行配置未进入发布 metadata。缺失：wheel-12 与 locale-10 均运行于装有 AutoJS/Rhino 的开发实例，未准备不含 AutoJS/Rhino/KubeJS 的干净实例，无干净实例加载日志与 `H03_no_debug_deps_artifact.png`；构建/元数据核对不是干净安装，缺环境不记通过，仍记待测。

#### H04 资源完整性

- 前置：H01 产物存在；准备专用服务器与客户端。
- 操作：检查 `assets` 下语言、纹理、模型、声音及配方/标签（如有）；启动服务器和客户端。
- 期望：资源完整、路径正确；无缺失纹理或模型；语言键存在；专用服务器无 client-only 类崩溃；日志无 missing resource。
- 权威回读：jar 资源清单；客户端与服务器日志；截图。
- 状态：待测

#### H05 干净安装

- 前置：干净客户端与专用服务器；只安装发布 jar 和声明的必需依赖；EULA 由用户阅读并接受。
- 操作：启动服务器→客户端连接→创建队伍并完成最小流程；检查 mod 列表与日志。
- 期望：无缺失依赖、无崩溃；mod 列表显示正确版本；最小流程可用；不要求 AutoJS/Rhino/KubeJS。
- 权威回读：服务器与客户端日志、mod 列表、server 队伍状态；截图。
- 状态：待测

## 4. 历史统计

- 本文最初只写设计与判定口径。2026-12-14/15 的 AutoJS 记录均为单客户端证据；当前状态：A01/B03/A08/B07/B13/B14/B16/B17/B18/F04/C04/C05/C06/G06/E01/E02/E05/E06/E08/E04 记“通过”，A02/A07/B04/C01 记“阻塞”，无失败条目（boat-06 的 B17 历史失败保留），其余 49 项待测，合计 **49 待测 / 4 阻塞 / 0 失败 / 20 通过**（A-H 共 73 唯一），不是 73 项全通过。A01/B03/A08 的 DOM/TeamWire 脚本路径与 F04 的 DOM click 不因“非物理鼠标”被额外判缺；C04 的 ≤5 tick 为事后口径非原矩阵保证；C05 保留 markers-13 删除补建与 feedback-18 上限 HUD 共同证据；C06 由 bounds-19 历史缺口保留、c06-edge-01 原补测（真实 V 四方向/地图 4 方向不越界/删除/带有效标记重登保持）与 c06-feedback-01 修复后回归（服务端修复已进入当前代码：`Markers.java` 的 `MarkersPickRules.pickFailure`、`MarkersPickTest` 5 用例，盘上 46 tests / 0 failures；新隔离世界 28641、首条 client eval `AutoJS.background(true)`、静音 0.0、`eula=false` 未改；真实 V/TeamWire 越界 `out_of_bounds` 且不钳制/count-id 不变、HUD `Outside world bounds` 与中文 `位置超出世界边界`、普通空中 `no_target`、Spyglass 未加载射线 `no_target` 且 `hasChunkAt=false`/loadedChunks 不变、临时 border/方块/HUD/options/EULA 恢复清理、5 张 PNG 与全 eval JSON）共同支撑，地图闪烁证据为多次截图/DOM 采样而非帧级仪器，作为既定观察边界；B13 依原文“移速降低”由 21e 通过，21b/21c 历史失败保留；B14 依原文“15 秒无进展判失败/拆墙重发到达/无穿墙瞬移/不无限抖动/重试上限”由 obstacle-22 通过，不额外要求 `nav.isStuck=true`，首轮 `teleportTo` 中止仅作失败探针保留。B04 原前置明确要求 P2，b04-25 仅在单客户端 Dev 验证：M4 编入默认 `dawn`、女仆数 2→3、正常停服重登保持、未复制 Mira 的 `dusk`；M4 为 server 世界生成的真实 `EntityMaid`（NoAI=true），复用既有隔离世界 `acceptance-regroup-38b`（非 pristine）。单人验证结果保留，但不能替代真实第二玩家 P2，故 B04 记阻塞（缺真实第二玩家）。G06 由 `acceptance-runs/g06-hudscale-01/` 记通过（逐档 normal/small/large 配置/标签/HUD class 一致、6 按钮中心 `hitTest` + DOM click、19 HUD 快照 0 越界/重叠、文字可见、逐档 compact/hidden/full 与 markers 交互、每档 5 次 rect 稳定、large 重登保持并恢复配置原值；边界：854×480 / GUI 427×240 / `en_us` / 单人集成服务器 / DOM 点击非 OS 物理鼠标 / 3 只 server 生成女仆作 HUD fixture / 未做超长文本压力 / 未逐帧录像；G07/G08 未被本轮覆盖，保持待测，详见 G06 条目）。E01 由 `acceptance-runs/e01-fx-02/E01_player_rescue_notes.md` 记通过（双方各一次挥手 + 6 粒子、重复请求无重播、提示各一次、60 tick、恢复 30%、guard 1200 tick、物品所有权保持；截图 HUD 96% 非完成时间证据；限制：持枪未测，TACZ 可能取消挥手，勿泛化）。E02 由 `acceptance-runs/e02-auto-01/E02_maid_rescue_notes.md` 与 `evidence/` 记通过（2026-12-17 新隔离世界 `acceptance-e02-auto-01`，单人 Dev + 真实 M1 从 6.099 格自动趋近至 2.398 格，连续 60 tick，P1 恢复 6/20，guard=2416，重进保持，down/rescue 提示各一次；原 rescue-04 角色不匹配记录仅作历史）。历史小节（§5–§23）中的 67/6/0、71/2/0、69/2/2、70/2/1/0、68/2/1/2 等均为当时历史；最新归档见 §24–§37、C06/G06 条目与报告 §43–§48（其中 §44 B16 历史局部实测后由 b16-sit-02 记通过、§45 G08 为局部实测仍待测，§48 C06 修复后回归）；C06 证据见 `acceptance-runs/c06-edge-01/C06_edge_notes.md` 与 `acceptance-runs/c06-feedback-01/C06_feedback_notes.md`；证据见 [AUTOJS_ACCEPTANCE_REPORT](AUTOJS_ACCEPTANCE_REPORT.md)。

## 5. 非矩阵冒烟证据：当前版本复验（2026-12-14 21:21–21:27）

> 本节只记录第二次单客户端烟测，不改变第 2 节矩阵状态；详细原始返回、截图和构建记录见 [AUTOJS_ACCEPTANCE_REPORT](AUTOJS_ACCEPTANCE_REPORT.md) §9。

- 环境：`neoforge-1.21.1`，JDK 21，AutoJS 1.0.2，Rhino 2101.2.7-build.81，KubeJS 未安装，端点 `127.0.0.1:28641`；`run/eula.txt` 仍为 `eula=false`，未代接受；未启动专用服务器。
- 启动：游戏日志 21:22:40–21:27:41；`/health` 返回 `ok`；世界加载后 server/client 两侧均 `available:true`，均为 Rhino 内核；21:27:41 `mc.stop()` 正常退出，存档完成，`EXIT=0`。
- 第一条 client eval：21:23:25 的 `AutoJS.background(true)`，返回 `ok:true` 和 background diagnostics；21:24:04 用同一脚本复跑并落盘 `01-background.json`。退出前未调用 `background(false)`。
- 静音：`03-mute` 用 number 调用 `OptionInstance.set` 失败；`03b-mute` 改用 `java.lang.Double.valueOf(0.0)` 后回读 `0.0`。
- Mod List：ApricityUI 1.3.2、AutoJS 1.0.2、Minecraft 1.21.1、NeoForge 21.1.234、Rhino 2101.2.7-build.81、SimpleBedrockModel 2.6.4、Tactical Team 1.0.0-SNAPSHOT、TACZ 1.2.0-hotfix2、Touhou Little Maid 1.5.4；无 KubeJS。client `AutoJS.mods()` 返回同样的 9 个 id。
- TeamWire 专服隔离：源码检查确认 `TeamWire.register` 只在 `FMLEnvironment.dist.isClient()` 时注册 `TeamWire::onState`；`ClientState` 只在该客户端分支被引用，非 client 侧注册空的 clientbound handler。本次日志无 TeamWire/Tactical Team 注册失败或异常。但本次是集成服务器（`16-snapshot` 的 `dist:"CLIENT"`），专服运行路径未实测。
- refresh/invalid_action：server `Dispatch.handle` 返回 `{"player":"Dev","action":"refresh","dispatched":true}`；client 回读 `result:"ok"`、`seq:1`、`team:""`。server 发送 `bogus_action` 后，client 回读 `result:"invalid_action"`、`seq:2`。
- H 队册/AUI DOM：H 键打开 `TeamBookScreen@722debf5`；`documentPresent:true`、`disposed:false`、`players/maids/badges` 均为 `—`、`formation:"阵型 · —"`、`listHtml` 为 `暂无队伍 / NO TEAM`。
- G 轮盘：G 键打开 `CommandWheel@7574fa0`；松开后 `screen:"none"`，无残留遮罩；未指向任一瓣执行命令，未验证执行结果与冷却。
- 新截图（旧图保留未删）：`D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/screenshots/current-roster.png`（233430 B，854×480，21:26）和 `current-wheel.png`（341772 B，854×480，21:26）。
- eval 证据目录：`D:/work/TacticalTeam/TacticalTeam/targets/neoforge-1.21.1/run/autojs-evidence/current-2026-12-14/`（23 个 JSON，含 `final-status.json`）。
- 构建/单测/hot-debug：`hot-debug.gradle` 已恢复 target-local 边界（AutoJS/Rhino 回到 `hotDebugRuntime`，只有 `neoforge-1.21.1` 显式设置 `debug_autojs_runtime_classpath=true` 才接入 NeoForge `runtimeClasspath`）；`verifyHotDebug` 成功；`clean build` 成功，39 tests、0 failures、0 errors、0 skipped。**这些是构建/单测证据，不是运行通过。**
- 状态不变：本次仍只有 `Dev` 一个玩家，`team:""`、`players:[]`、`maids:[]`，没有第二真实玩家、女仆、徽记或标记数据；A01/A07/C01/F05/G03/G04 继续“阻塞”，其余 67 项继续“待测”，0 项“通过”。

> 以上 67/6/0 是 2026-12-14 当时状态。2026-12-15 roster-01 严格复核后见 §6：A01/F05/G03/G04 由“阻塞”改“待测”，A07/C01 仍“阻塞”，合计 71 待测 / 2 阻塞 / 0 通过。

## 6. roster-01 实机补充证据（2026-12-15）

> 本节以 `acceptance-runs/roster-01/` 的真实证据为准，补充建队、三女仆编入、formation `row` 和 HUD 记录；不新增通过条目。

- 运行：target `neoforge-1.21.1`，JDK 21，AutoJS 1.0.2，Rhino 2101.2.7-build.81，28641，世界 `New World`，只有 `Dev` 一个玩家；`run-notes.json` 记录 `verifyHotDebug` 成功；本次只有集成服务器记录，没有 dedicated server 证据。证据目录 37 个 JSON、35 个脚本、4 张 PNG。
- 建队：`empty-roster.png` 显示 `No active squad` 和 `Create squad`；`12-dom-click-create.json` 用 `d.getElementById("cmd0").click()` 触发建队，返回 `method:"AUIDOM.Element.click"`、`eventPath:"DOMclick-notMouse"`。**`Element.click()` 不是物理鼠标**：没有 `MouseEvent`、没有鼠标坐标、没有 `Screen.mouseClicked`。`13-team-created.json` 回读 `team=45ebd6b0-b1af-4b32-a208-9b0c7cb89c05`、`leader=P1`、`result=ok`、`action=create`、`maids=0`、`nearby=3`；`20-teamdata-server.json` 回读 `players=1`。
- 三女仆：`07-spawn-maids.json` 生成/复用 Sora `dad95415-...`、Yuki `a27f2abf-...`、Mira `fd68f211-...`；`08-maids-verify.json` 回读三只 `owner=P1`、`tame=true`、`hp=20`；`14/16/18` 分别用 DOM click 点击 Bind（`cmd1`/`cmd4`/`cmd6`）；`15/17/19` client `maids=1/2/3`、`nearby=2/1/0`；`20` server 回读 `team=45ebd6b0...`、`formation=fan`、`players=1`、`maids=3`，三只 `owner=P1`、`group=dawn`；`21` client 名字 Sora/Yuki/Mira、`group=dawn`；`full-roster.png` 显示 Dev + 三女仆。
- formation row：`23` 点击 `tab3` 进 Command settings；`24` DOM 读到 Fan/Row/Column；`25-settings.png` 是点击前截图；`26` 点击 `cmd4` Row；`27` client `formation=row`；`28` server `formation=row`、`maids=3`；`29/30` 回到 Roster，显示 `formation="Row"`、`hasBind=false`、`rows=5`。未测相对槽位、朝向、移动和障碍降级。
- HUD：`31` H 关闭队册；`32` `screen:"none"`；`33` 写出 `hud.png`（242492 B，854×480），显示 `SQUAD ONLINE 1 P / 3 M`、`BADGES 0`、Sora/Yuki/Mira 三行 `follow`。未测 HUD 显隐模式、缩放和重进保持。
- 脚本失败：`04-world-check` 第一次为 `SyntaxError: Unexpected token: N`，失败返回被同名成功重跑覆盖；`06-ground-probe` 为 `ReferenceError: "net" is not defined`，`06b` 成功重跑；`09-h-open` 同 eval 读取过早得到 `screen:"none"`，`10-dom-empty` 随后确认 `TeamBookScreen` 和文档存在。均不是队伍册失败。
- 截图：`empty-roster.png` 48794 B、`full-roster.png` 55289 B、`settings.png` 53290 B、`hud.png` 242492 B，均 854×480，位于 `acceptance-runs/roster-01/`。
- 严格结论：A01 建队但非物理鼠标且未重复建队；A08 只有 3 只编入、未测第 4 只上限；B01/B02 只观察到默认 `dawn`、未下达 scope 命令；B10 只切到 `row`、未测槽位/移动；G03 只看 Roster/Settings、未看 Map/Coordination 且无 P2 更新；G05 只有 HUD 基线；F05/G04 仍只有旧的部分证据。以上均为“实现存在但取证不完整”，记**待测**，不记通过、不记外部阻塞。A07/C01 仍因无真实第二玩家记**阻塞**。其余 67 项本次无新增证据，保持**待测**。合计 **71 待测 / 2 阻塞 / 0 通过**，没有 73 项通过。

## 7. hud-02 HUD 设置/隐藏/左右/重登/标记补充（2026-12-15）

> 本节只归档 `acceptance-runs/hud-02/` 的现有数据，不新增通过项，状态仍为 71 待测 / 2 阻塞 / 0 通过。

- 证据：`acceptance-runs/hud-02/` 的 92 个 JSON、91 个脚本、8 张 PNG 和 `run-notes.json`；`run-notes` 记录 `verifyHotDebug clean build` 成功。截图均 854×480：`roster-full.png` 64901 B、`settings-tab3.png` 65041 B、`hud-default.png` 432906 B、`hud-vmarker.png` 433989 B、`hud-compact.png` 446521 B、`hud-hidden.png` 440596 B、`hud-small.png` 440401 B、`hud-right.png` 434129 B。
- 重登：`04-relogin-team.json` server 回读 `team=45ebd6b0-b1af-4b32-a208-9b0c7cb89c05`、`formation=row`、Sora/Yuki/Mira 三只 `group=dawn`；`07-client-state.json` client 回读同一 team/row/三只名字。只证明队伍/女仆/阵型重登保留，**没有证明 HUD 模式重登保持**。
- HUD 设置：`settings-tab3.png` 的 Command settings 页显示 `Mode: full`、`Size: normal`、`Side: left`、`Markers: on`、`Captions: on`；默认配置为 `MODE=full SIZE=normal SIDE=left MARKERS=on SUBTITLES=on`。`66/72/78/84` 的配置分别记录 `MODE=compact`、`MODE=hidden`、`SIZE=small SIDE=left`、`SIDE=right`；`88/90` 恢复到 full/normal/left。
- 隐藏：`hud-hidden.png` 无队伍 HUD，也无 WaypointHud 标记；run-notes 明确 hidden 同时移除两者。compact 只有顶部 `TEAM / LV.0 1P/3M` 条；right 的 HUD 在右上；small 为 `SIZE=small`。以上均为截图和配置回读，未做点击命中测试。
- 标记：`16/17/18` 通过真实 V 键创建 Grass Block 标记并写出 `hud-vmarker.png`；`57` 后来 `marks=0`，run-notes 说明 60 秒 TTL 过期，`58-60` 重新创建后重拍。这是创建/过期观察，不是 C04 的 60 秒前/后边界回读。
- 脚本失败：`49-toast-api.json` 是唯一 `isError:true`，错用 `ToastManager` 类名（1.21.1 为 `ToastComponent`/`Minecraft.getToasts()`）；不是 HUD 失败。原版 tutorial toast 用 `Minecraft.getToasts().clear()` 清除后重拍，最终 PNG 不含 toast。
- 点击方式：HUD 的 Mode/Size/Side 切换通过 DOM `b.click()`（`method:"AUIDOMclick"`），不是物理鼠标；H 键只用于打开/关闭队册，HUD 显隐快捷键未验证。
- 矩阵判定：G05 待测（三模式有证据，但隐藏点击区、HUD 快捷键、HUD 模式重登、战斗/对话未测）；G06 待测（仅 normal/small，缺逐档点击命中、文字截断、重进保持、闪烁）；G03 待测（仅 Roster/Settings 两页，缺 Map/Coordination 和 P2 更新）；C04 待测（有创建/过期观察，缺边界回读、幽灵点击区、重登不复活）；C01 仍阻塞（V 标记创建补充，但无 P2 可见/删除）。G07/G08 无新证据。
- 结论：本次没有新增“通过”条目；A01/F05/G03/G04 仍待测，A07/C01 仍阻塞，其余保持待测，合计 **71 待测 / 2 阻塞 / 0 通过**。

## 8. movement-03 移动/标记/同步补充（2026-12-15）

> 本节只归档 `acceptance-runs/movement-03/` 的现有数据，不新增通过项；状态仍为 71 待测 / 2 阻塞 / 0 通过。

- 证据：`acceptance-runs/movement-03/` 的 73 个 JSON、72 个脚本、4 张 PNG 和 `run-notes.json`；`run-notes` 记录 `verifyHotDebug` 成功。截图 `wheel-hold.png` 359176 B、`map-tab1.png` 86903 B、`signals-tab2.png` 88812 B、`signals-pulse.png` 88812 B，均 854×480。
- **两张同步截图完全相同**：`signals-tab2.png` 与 `signals-pulse.png` 同为 88812 B、sha256 同为 `8e771eedfbfa0949c7e038fce2b53433dae6143a67452254fc93a66ca799d331`；`69-signals-clean-png` 在同一 eval 内连续写出两张同状态截图，不能证明 pulse 触发、闪光或同 tick 结算。
- 移动：hold 后三只 `order=hold`、`status=arrived`；玩家从 `(-5.901,106,1.855)` 到 `(-5.3,106,11.7)`（9.86 格，yaw 不变）；hold 后三只仍在锚点附近（距玩家 10.57/13.0/12.52）；regroup 后距玩家 5.48/3.67/2.08；go 后 server 三只 `z≈18.24–19.41`、client `order=hold/status=arrived`、`badges=1`。`28-lookat-go` 是 `AutoJS.lookAt` 拒绝纯 JS 对象的脚本失败，`29` 改 `AutoJS.pos` 成功。
- 标记/Map：V 键创建标记；首次 Map 显示 Stick/Grass Block/Stick 三行，Assign 到 Sora 后 `status=wait`；第一次 pulse 时旧 Grass Block 标记已过 60 秒 TTL，信号槽 `lost`；第二枚 Grass Block `9405971f…` 重新 Assign/ready/pulse，最终 Map 只剩 `Grass Block -5·106·17`。仍无 P2 可见/删除和 C04 的 60 秒边界回读。
- 同步：assign Sora `wait`、ready、pulse2 返回 `result=ok`、`pulseAt=37547`、`syncUntil=37747`、`now=37561`、`badges=5`；但无 server 会话阶段/同 tick 标记/执行次数/伤害，且两张截图相同，不能记 D01 通过。
- 轮盘：`wheel-hold.png` 显示 Hold 高亮、中心 `04`；但 `10/12` 的 GLFW 光标定位后 `index=null`，左扇区未选中，`13` 改用 screen 的 `mouseMoved(width/2-60,height/2)` 合成回调。**这是合成鼠标回调，不是 OS 光标/物理鼠标**；未测中心取消和冷却。
- 徽记：go 后 `badges=1`（bit 1），pulse 后 `badges=5`（bit 1|4），解锁两个 support Request 按钮；无 bit 2 救援、重复不增长、3 徽记上限和重进保持。
- 矩阵判定：B05/B06/B07 待测（坐标有证据，但缺 server command.type、权限、不可达/穿墙、50 格、30 格分散等）；C01 阻塞（仍无 P2）；C04 待测（只有 TTL 观察）；D01 待测（客户端 pulse 有返回但无 server 同 tick，截图相同不能证明触发）；D02/D03/D07/D08 无对应证据，保持待测；F01 待测（movement-03 时 bits 1|4；rescue-04 后为 7，见 §9；仍缺重复/重进）；G03 待测（四页均有截图，但无 P2 实时更新、翻页错位/第 5 页未验证）；G04 待测（Hold 有截图但选择是合成回调，中心取消/冷却未测）。
- 本次没有新增“通过”条目；A01/F05/G03/G04 仍待测，A07/C01 仍阻塞，其余保持待测，合计 **71 待测 / 2 阻塞 / 0 通过**。

## 9. rescue-04 救援/同步/补给补充（2026-12-15）

> 本节以 `acceptance-runs/rescue-04/` 本轮实际数据为准，不用历史汇总替代本轮结果；状态仍为 71 待测 / 2 阻塞 / 0 通过。

- 证据：`acceptance-runs/rescue-04/` 的 92 个 JSON（含 `rescue-samples/` 17 个、`rescue-samples-2/` 14 个）、56 个脚本、6 张 PNG：`signals-locked.png` 88938 B、`signals-ready.png` 88345 B、`support-cooldown.png` 88942 B、`downed.png` 402414 B、`rescue-progress.png` 428284 B、`recovered.png` 412303 B；均 854×480。`run-notes` 记录 `verifyHotDebug clean build` 成功。
- 救援：run 1 受害者 Mira `fd68f211...`，tick 44990 进入 down（hp1.0、badges5、until45384、progress0），progress 0→56，tick 45120 恢复 hp6.0（20 的 30%）、badges7；run 2 受害者 Yuki `a27f2abf...`，tick 47830 down（hp1.0、badges7、until48228、progress0），progress 0→50，tick 47950 恢复 hp6.0、badges7。helper 均为 Sora `dad95415...`。`downed.png` 显示 `Yuki +0% 20s`，`rescue-progress.png` 显示 `Yuki +32% 16s`/helper Sora 4m，`recovered.png` 三只恢复 Follow。
- 救援已满足：倒地/濒死、约 20 秒 until、女仆 helper、progress 推进、恢复 30%（6/20）、首次救援 bit2（5→7）、第二次救援仍 7。缺项：**E01 是 P1 救女仆、E02 是女仆救 P1，本轮是 Sora 救 Mira/Yuki，角色不匹配**；无 server 会话、2.5 格/3 秒精确断言、60 秒防循环、物品/动画/提示、超时/图腾/中断/重登。
- 同步：Grass Block 标记 `bfffa7d3-dfac-488c-8209-afbda0ada74d`，assign `wait`、ready、pulse `result=ok`、`pulseAt=42477`、`syncUntil=42677`、`now=42490`、`badges=5`；`signals-locked.png` 显示 wait/Call nearby boat Locked，`signals-ready.png` 显示 `Pulse sent · Cooldown 10 s`/Call nearby boat Locked，`support-cooldown.png` 显示旧槽 lost/Share supplies 51 s/Call nearby boat Request。已满足客户端 pulse 与 UI 10 秒冷却提示；缺 server 会话/版本号/执行次数/同 tick 标记/伤害 0，不能证明同 tick 触发（D01/D08 待测）。
- 补给：两次 DOM 点击 `Share supplies Request` 均 `result=ok`；bread 3→2→1；Yuki 14→19（+5）、Mira 8→14（+6）；share_supply cooldown 1168/1182 tick，最终 0。**自然恢复与补给必须分开**：观测 +5/+6 包含受伤到补给之间的自然恢复，run-notes 明确补给精确治疗量（+4）无法隔离；`52-final` 中无补给的 Yuki 6→8、Mira 15→16 也证明自然恢复存在。可确认的只有“bread 被消耗 + support result ok + 目标 HP 上升”，不能把全部 +5/+6 归因于补给。
- 缺项：无 P2/P3、非队员拒绝、冷却内再次分享拒绝、重复分享、满包/上限、提示次数、双方背包守恒/所有权记录；F03/F05/F06 仍待测。F05 观察到 badges5 时 discover/share 解锁、call_boat 锁定，badges7 时三项 Request；无逐级升级/未解锁拒绝/每项 60 秒独立冷却。F01 badges 5→7（1|2|4），第二次救援仍 7；无重复到达/重复同步/server 事件/重进保持。
- 矩阵判定：E01/E02 待测（角色不匹配）；E03–E07 待测（未覆盖）；E08 待测（第二次救援未在 60 秒防循环窗口内复测）；D01/D02/D03/D07/D08 待测（仅 1 点客户端 pulse 和 UI 冷却，无 server 同 tick/多点/冷却拒绝）；F01/F03/F05/F06 待测（见上）。本次没有新增“通过”条目；合计 **71 待测 / 2 阻塞 / 0 通过**。

## 10. boat-05 上下船/满座/呼船补充（2026-12-15）

> 本节以 `acceptance-runs/boat-05/` 本届实际数据为准；B17/B18 是功能失败（不是环境阻塞），F04 证据不完整，历史中间汇总不替代本节。

- 证据：`acceptance-runs/boat-05/` 的 93 个 JSON、79 个脚本、6 张 PNG：`F04_call_empty_boat_client.png` 78249 B、`B17_boat_board_client.png` 286065 B、`B18_boat_full_client.png` 285730 B、`B17_boat_drive_client.png` 226632 B、`B17_boat_disembark_client.png` 178161 B、`B17_boat_reboard_client.png` 205509 B；均 854×480。`run-notes` 记录 `verifyHotDebug` 成功、`runClient exit 0`。
- F04 呼船（与实际乘船分开）：船 count 1 时空船 Call nearby boat 返回 `result=ok`、`action=support`，count 1→1（未生成新船），只新增 Oak Boat 标记 `eaa1ffa0-08e8-448f-bcad-688a2fa11cc0`（-3,34），call_boat cooldown 1189、UI 59 s；boat1 有 2 名乘客时再次调用返回 `no_boat`、count 仍 1、cooldown 0、未新增标记；`39-support-now` 冷却归 0。**F04 的呼船只体现为已有空船的标记/冷却，不是 B17/B18 的玩家或女仆实际乘船。** 缺 server 支援 id/状态/冷却回读、精确 1 名乘客/无空船独立场景和 60 秒完整冷却验证，F04 仍待测。
- B17 上下船：boat2 `0021974d-404e-4081-b7e6-9fee6c850444`，玩家正常 right-click 上船，Sora 跟随自动上船，乘客 [Dev, Sora]；12 个采样 boat2 z33.1→37.31、Sora z33.64→36.91；驾驶后 boat2 z37.31、乘客不变；Shift 输入包下车后玩家在 `(-4.77,106,38.73)` 岸上，Sora 在 `(-2.71,105.48,35.69)` 浅水，不是安全干岸；boat2 变空；再次 right-click 后 [Dev, Sora] 仍为同一只 Sora。**HUD 误报：Sora 骑乘期间 client snapshot 一直是 `status=follow`，从未显示 aboard。** 船被破坏安全退出未验证（12 次攻击 boat1 未破坏）。下船到安全岸点不满足，记 **失败**（功能失败，不是环境阻塞）。
- B18 满座/自动抢船：boat1 `75cd3e2c-3334-404a-bdb0-e288252c9ad9` 在玩家上船前已被 Yuki/Mira 两只女仆占满（抢座，玩家不在船上），与“船上有 P1 与 M2”的前置不符；玩家 right-click 满座 boat1 时客户端 interact 返回 `SUCCESS`，但 server `playerVehicle=null`、乘客仍 [Yuki, Mira]，无叠座/传送，且没有观察到明确客户端拒绝提示。boat2 满座 [Dev, Sora] 后没有第三只空闲女仆做“移走 1 人后由不同女仆补位”，再次上船仍是同一只 Sora。客户端成功假象/提示不明确和抢座前置不满足，记 **失败**（功能失败，不是环境阻塞）。
- 未验证项：船被破坏时安全退出（12 次攻击 boat1 未破坏）；不同候补女仆的 B18 单座替换；F04 的 server 支援状态/冷却与精确 1 名乘客/无空船独立场景；B17/B18 的跨维度/重登/船满座座位数记录等。
- 归并：boat-05 记录了 4 个失败现象——F04 呼船只新增 Oak Boat 标记未移动、B18 boat1 被 Yuki/Mira 抢座、B18 满座客户端 SUCCESS 但 server 未上船、B17 Sora 下船落浅水且 HUD 仍 follow。按矩阵条目归并后只有 B17/B18 两项失败（F04 仍待测；矩阵未明文要求船移动），不是把 4 个现象各算一项。
- 状态：本节当时 B17/B18 记 **失败**（2 条），F04 仍 **待测**，A07/C01 仍 **阻塞**（2 条），合计 **69 待测 / 2 阻塞 / 2 失败 / 0 通过**；boat-06 后 B17 仍失败、B18 改待测，见 §11。

## 11. boat-06 船随动/满座/重登下船补充（2026-12-15）

> 本节只归档 `acceptance-runs/boat-06/` 的现有数据，不新增通过条目；B17 只认可船随动、乘员状态、空位补乘实测；B18 满座等待仅有 server 乘客状态间接确认，缺满载全员位置/客户端明确拒绝，改记待测。

- 运行：target `neoforge-1.21.1`，JDK 21.0.10，AutoJS 1.0.2，Rhino 2101.2.7-build.81，端点 `127.0.0.1:28641`，世界 `New World`（沿用 boat-05 水盆/岸、同队 badges 7、三只女仆）；无源码/EULA 改动、未新生成实体；boat1 `75cd3e2c-3334-404a-bdb0-e288252c9ad9`、boat2 `0021974d-404e-4081-b7e6-9fee6c850444`；会话从 boat-05 存档载入时玩家在 boat2、Sora 在船上，之后玩家离开并正常重新上船。
- 证据：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-06/`，68 个 JSON（含 `boat-samples/` 8 个）、65 个脚本、`run-notes.json` 和 4 张 PNG：`boat_full_hud.png` 198049 B、`boat_refill_hud.png` 221180 B、`dry_shore_dismount.png` 272541 B、`signal_ui.png` 91936 B，均 854×480。所有检查 `isError=false`、`ok=true`、无 diagnostics；正常 `stop()` 保存退出、exit code 0。
- B17 船随动/乘员状态/空位补乘：`boat-sampling-summary.json` 8 个采样显示 boat2 z37.3→34.66、Yuki z36.91→34.31 随船移动，乘客 `[Dev,Yuki]`；`06-status.json` 为 Sora `aboard`/Yuki、Mira `wait_seat`，`15/23` 为 Yuki `aboard`、Sora/Mira `wait_seat`，与 server `16/24` 乘客列表一致；玩家与 Yuki 离船后重新 right-click 空 boat2（`22-reboard-empty.json` `SUCCESS`），Yuki 跟随补乘，server `24-refill-server.json` 为 `[Dev,Yuki]`，`boat_refill_hud.png` 记录 HUD。`07-unauth-boat1-check.json` 显示空 boat1 无乘客、附近 Mira 距 1.96 未擅自上船。
- B17 存档已有乘客重登问题：run-notes `relogin_edge_anomaly` 记录重登时玩家与 Sora 直接载入 boat2，但 Sora 缺少 `Movement lease.autoVehicle`，玩家离船后未走 `dismountToShore`，落水 `(-2.8,105.56,35.73)`（`13-shore-check.json`：`feetFluid=true`、ground `Water`），`wait_seat` 时仍在水中 `(-2.39,104.6,35.04)`（`33-dry-check.json`）。新登船后 Yuki/Mira 离船可到干岸草地（`21/28/33-dry-check.json`、`dry_shore_dismount.png`），但存档重登场景的安全下船不满足；船被破坏安全退出仍未验证，B17 仍记 **失败**。
- B18 满座等待：boat2 满座 `[Dev,Yuki]` 时 Sora、Mira 报告 `wait_seat`（`23-refill-status.json`、`boat_full_hud.png`），`24-refill-server.json` 乘客 `["Dev","Yuki"]` 仅能间接确认满座；缺少满载时全员位置回读、客户端明确拒绝提示、不同候补女仆单座替换与座位数记录，按严格口径改记 **待测**（不记失败、不记环境阻塞）。
- 其他：驾驶后键盘 Shift 被 `AutoJSInput` 截获，离船走 `mc.player.input.shiftKeyDown`/`ServerboundPlayerInputPacket` 通道（`30/31`），不是 OS 物理按键；同步 UI 首枚 V 标记落在船实体后 `lost`，第二枚 Grass Block 经 Assign/ready/pulse 成功（`62-pulse-state.json` `pulseAt=80231`、`syncUntil=80431`），`signal_ui.png` 显示 `Pulse sent · Cooldown 10 s`；不改变 D/F 项状态。
- 状态：B17 **失败**（1 条），B18 改 **待测**，F04 仍待测，A07/C01 仍 **阻塞**（2 条），其余保持待测，合计 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

## 12. boat-07 重登复验补充（2026-12-15）

> 本节只归档 `acceptance-runs/boat-07/` 的真实重登复验，不新增通过条目；原存档最初并非同船，本轮是按新建同船存档重启后复验。保留 B17 历史失败，仅确认已覆盖子步骤。

- 证据：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/boat-07/` 的 `evidence/` JSON、2 份运行日志、`build.log`、`run-notes.json`、4 张 PNG（均 854×480）：`initial_reload_state.png` 303809 B、`pre_relogin_ride.png` 173588 B、`reload_same_boat.png` 183803 B、`after_dismount.png` 224367 B。已核实编号 JSON 均 `isError=false`、`ok=true`、无异常 diagnostics（`01/14-background` 为后台调试开启）；仅 `26-stop.json` 文案沿用了 “pre-relogin”，退出日志正常保存。
- 原存档状态：`04-initial-state.json` 首次打开时 Dev `vehicle=null` 在 `(-5.2,106.09,34.11)`，boat2 乘客 `[]`，Sora `vehicle=null` 在 `(-5.94,106,38.83)`；`05-initial-status.json` 三只均 `follow`。因此**原存档不是最初就同船**，不直接作为重登同船证据。
- 新建同船存档与重启：`07-board.json` 正常 right-click boat2 返回 `SUCCESS`；`08-after-board-server.json` 乘客 `[Dev,Sora]`、Sora `vehicle=0021974d-404e-4081-b7e6-9fee6c850444`；`09` Sora `aboard`、Yuki/Mira `wait_seat`；`10/11` 记录停服前同船状态与 HUD（`pre_relogin_ride.png`）。`13-stop.json` 正常 `mc.stop()` 保存（`runclient.log`），新进程重开同一 `New World`（`14–16`、`runclient-relogin.log`）。未手工编辑 NBT 或 server 位置/乘客字段。
- 重登保持：`17-reload-check.json` 回读 Dev `vehicle=0021974d-...`、boat2 乘客 `[Dev(player), Sora(maid)]`、Sora `vehicle=0021974d-...`、坐标 `(-5.0,105.71,33.29)`；`18-reload-hud.json` Sora `follow/aboard`、Yuki/Mira `wait_seat`；`reload_same_boat.png` 为截图。`initial_reload_state.png` 为首次启动非同一状态的记录。
- 安全下船：`19-shift-press.json` 通过 `KeyboardInput.shiftKeyDown=true` + `options.keyShift.setDown(true)`（不是物理 OS Shift），`20` 返回 `vehicle=null`；`21-post-dismount-check.json` 玩家 `vehicle=null`、boat2 乘客 `[]`，Sora 在 `(-3.62,106,30.62)`、block `[-4,106,30]`、feet/head air、无流体、ground `Grass Block` solid、`noCollision=true`；`22` HUD `follow`。10 秒后 `23-sora-10s-check.json` Sora 在 `(-3.44,106,30.62)` 仍为干岸草地、`24` HUD `follow`；`after_dismount.png` 为截图。Yuki/Mira 仍在水盆中 `follow`（feet/head 流体 true）。
- 判定：仅确认“新建同船存档重启后重登仍同船”与“重登后离船落干岸并保持 10 秒”两个已覆盖子步骤；本轮结果与 boat-06 重登落水异常相反，但不否定 boat-06 历史记录（run-notes 推测 lease 重建或路径差异）。船被破坏安全退出、跨维度、驾驶中重登、满座补位、完整座位数/拒绝提示均未测；B17 **保留历史失败**，不记通过；B18/F04 及其他状态不变，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

## 13. comms-08 通信优先级/去重补充（2026-12-15）

> 本节只归档 `acceptance-runs/comms-08/` 的现有证据，不新增通过条目；G01/G02 仍待测；§5–§12 历史保留，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

- 证据：`D:/work/TacticalTeam/TacticalTeam/acceptance-runs/comms-08/`，65 个 JSON（64 个编号 JSON 含两个 `44-go2-poll`，另 `status-menu.json`）、64 个脚本、`run-notes.json`、6 张 854×480 PNG：`hud-confirm-bright.png` 200801 B、`book-comms-confirm-bright.png` 54207 B、`hud-arrived-bright.png` 284599 B、`book-comms-arrived-bright.png` 80601 B、`hud-failed-bright.png` 288970 B、`book-comms-priority-bright.png` 84470 B。`run-notes` 记录 `verifyHotDebug clean build` 成功；编号 eval 均 `isError=false`、`ok=true`，`62-close` 回读 `screen:"none"`、`volume:0.0`，`63-quit` 正常退出。
- 脚本驱动与真实键盘区别：`hold`/`go` 均由 client eval 直接 `TeamWire.send(action,null,"all")` 注入，不是物理键盘、不是 G 轮盘选择；`go` 瞄准是 `AutoJS.lookAt` 或直接 `setXRot(-80.0)`。H 队册开关为脚本调用 `mc.keyboardHandler.keyPress`（GLFW 回调），不是 OS 物理键盘；页签与 Tone 为 AUI DOM `Element.click()`（`AUIDOMclick`），不是物理鼠标。本轮全部为脚本驱动路径。
- 去重具体回读：空 value `hold` 首次返回 `invalid_scope` 并产生 `failed(priority3,seq4,until86605)` 后等待过期；`hold`/`all` 后 tick 87128 为 `confirm(priority2,seq5,until87218)`，立即再次 `hold` 于 tick 87143 仍同一 `seq5/until87218`、无第二条，client（now 87145、`result:"ok"`、`action:"hold"`）一致；tick 88252 为空，>100 tick 后 tick 89156 出现新 `confirm(seq8,until89244)`，client now 89155 一致。
- 优先级具体回读：go 到达 tick 90149 为 `arrived(priority2,seq11,until90240)` 先于 `confirm(priority2,seq10,until90235)`；第二次 go 到达 tick 91666 为 `arrived(seq15)` 先于 `confirm(seq14)`，队册行 `["Made it!","On my way!"]`。pitch=-80 无效 go 于 tick 91706 为 `failed(priority3,seq16,until91796)`、`arrived(priority2,seq15)`、`confirm(priority2,seq14)`，client now 91705 `result:"invalid_target"`、`action:"go"` 同顺序；队册 `book-comms-priority-bright.png` 行 `["Let's try again!","Made it!","On my way!"]`（前面三行 support）。可见 `failed(3) > arrived(2) > confirm(2)` 且同优先级较新 seq 在前。
- Tone：初始配置无 TONE、按钮 `Tone: calm`；DOM 点击 `cmd11` 变 `Tone: bright`、配置 `TONE=bright`；两次 DOM 点击恢复 `Tone: calm`、配置 `TONE=calm`。异常：首次空 value hold 为 `invalid_scope`；首次队册 confirm 截图在 100 tick 过期后只有 support 行，重触发重拍显示 `On my way!`；Tone 持久化已恢复。
- 未验项与判定：G01/G02 仍 **待测**。只触发 `confirm`/`arrived`/`failed`，未触发 `down`/`chatter`，倒地/失败相对闲聊优先级、不被覆盖、关键消息不丢失未证；无五类消息短窗口顺序与倒地重复。去重仅 confirm 连续两次与 >100 tick 新条目，缺连续 3 次、合并计数、不同内容不合并、精确 5 秒边界、不吞高优先级。无真实第二玩家、无 server 事件序列与 client 条数独立核对；未覆盖队列截断/淘汰。本次不新增通过条目，合计保持 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

## 14. survey-09 探查视角补充（2026-12-15）

> 本节只归档 `acceptance-runs/survey-09/` 的现有 JSON 与截图；探查视角在 73 项矩阵中无独立条目，不改变条目状态，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

- 运行与证据：target `neoforge-1.21.1`、JDK 21.0.10、AutoJS 1.0.2、Rhino 2101.2.7-build.81、端点 `127.0.0.1:28641`、世界 `New World`（单人、badges 7、三只女仆）；`run-notes` 记录 `verifyHotDebug clean build` 成功；无专服、无源码改动。目录 `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/survey-09/`，`evidence/` 101 个 JSON（含 36 个采样与 `survey-summary.json`）、`scripts/` 99 个脚本、`run-notes.json` 和 5 张 854×480 PNG：`survey_active.png` 654355 B、`survey_mid.png` 654278 B、`survey_vmarker.png` 654088 B、`survey_exit.png` 91295 B、`survey_cooldown_ui.png` 46957 B。
- 高度/时间/坐标（自动测量段 `31–45`）：经 `H`→tab1 Field map DOM 点击 `Survey view` 启动；client tick 103266、server tick 103274，`until=103666`（400 tick = 20 s），`height=12.0`，`dim=minecraft:overworld`，`cooldown=104866`（结束 tick 起 1200 tick）。玩家坐标恒为 `(-5.072269474821531, 106.0, 28.76289963854711)`、`eyeY=107.62000000476837`、yaw 180、pitch 55、FIRST_PERSON；探查相机 `(-5.072269474821531, 119.62000000476837, 28.76289963854711)`，高于玩家眼睛 12.0 格；server `surveyEye` 与 client camera 一致，`range=41.0804464153608`。36 个采样中 1–35（tick 103306–103656）保持 `until=103666/height=12.0`、camera Y 119.62；sample 36（tick 103676，比 `until` 晚 10 tick）`until=0/height=0`，camera 回到玩家眼睛 107.62，冷却剩余 1190 tick。
- V 标记与冷却/主动结束：调查期 V 键标记 `cd6cc89a-7dc8-41aa-af6d-bf3a99201054`（Grass Block，`(-5.07226947482153, 111.0, 22.726563594227308)`），距玩家眼睛 6.92、距探查相机 10.52（水平 6.04），HUD 显示 10 m 对应探查相机距离，client/server 一致（`survey_vmarker.png`）。tick 103687 冷却内重发返回 `result=cooldown`、`action=survey`、`until=0`，UI 显示 `Cooldown 58 s`（`survey_cooldown_ui.png`）。再次启动后 server `until=106750,height=12.0,cooldown=107950`，DOM 点击 `End survey · 19 s` 返回 `ok/action=survey_stop`，server/client `until=0,height=0`、cooldown 107595。
- 未验项：观察半径 32 格仅见 UI 文案，未做边界命中/越界排除；屋顶/遮挡高度限制未测；仅已加载区域/不强制加载区块、团队共享、多人同步、跨维度、冷却自然到期后的完整再次触发断言均未覆盖。不把本节写成任何 A–H 项通过。
- 异常记录：初始登录生成在浅水盆内并在测试前溺水（`05-baseline-client` 初始 y=104），随后 `respawn()` 并由 server `teleportTo(-5,106,28.5)`、yaw 180、pitch 55、第一人称、清除 toast（仅测试设置，测量在之后）。第一次手动探查（`16/17`，`until=97280`）因交互延迟在相机读取/截图前到期（`18` camera 仍为玩家视角、`21` 回读 `until=0`），原始证据保留但最终测量只用 103266–103666 自动段。`14-map-survey-dom.json` 为 `isError=true`：153 字符字符串调用 `substring(0,200)` 触发 `StringIndexOutOfBoundsException`，`14b` 重试成功。基线相机字段返回 Rhino `FieldAndMethods`，后续改用 `String(Vec3)` 解析。`54-retry-result.json` 在 now 105226（超过 cooldown 104866）仍读到 `result=cooldown`，之后新一次 survey 进入 active，疑为未刷新客户端状态，冷却到期边界未被单独证明。

## 15. locale-10 中文界面/HUD/构建静态核查补充（2026-12-15）

> 本节只归档 `acceptance-runs/locale-10/` 的现有 JSON、截图与只读 jar 核查；G05/G08 保留实际缺项为待测，H01-H03 只记录已满足的静态证据，缺干净实例环境不记通过；§5–§14 历史保留，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

- 运行与证据：target `neoforge-1.21.1`，JDK 21.0.10，AutoJS 1.0.2，Rhino 2101.2.7-build.81，端点 `127.0.0.1:28641`，世界 `New World`（单人、badges 7、三只女仆，两次启动验证 hidden 重登）；`run-notes` 记录 `verifyHotDebug clean build BUILD SUCCESSFUL (exit 0)`；未启动专服、未改 EULA。目录 `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/locale-10/`：68 个 JSON（66 个编号/重试 eval + 2 个 menu status）、66 个脚本、`run-notes.json` 和 12 张 854×480 PNG（`zh_roster.png` 49276 B、`zh_settings.png` 47907 B、`zh_map.png` 47833 B、`zh_collab.png` 67464 B、`zh_invalid_go.png` 80695 B、`zh_wheel.png` 239755 B、`zh_hud.png` 243699 B、`zh_hud_compact.png` 243097 B、`zh_hud_hidden.png` 247150 B、`restart_hidden.png` 247150 B、`restart_full_zh.png` 242315 B、`final_en_full.png` 243063 B）。除 `47-after-j2.json` 为脚本 `TypeError`（`47b/47c` 重试成功）外，编号 eval 均 `isError=false`、`ok=true`。
- G05：J 键通过 `keyboardHandler.keyPress` GLFW 回调（非 OS 物理键盘）从 `MODE=full`（overlay 1/all 2）→`compact`（overlay 1/all 2，`zh_hud_compact.png`）→`hidden`（overlay 0/all 1，`zh_hud_hidden.png`）；正常停服重启同一世界后仍 `MODE=hidden`、overlay 0/all 1（`restart_hidden.png`），再按一次 J 恢复 full（overlay 1/all 2，`restart_full_zh.png`）。保留缺项：隐藏后无残留可点击区域缺命中/点击测试，快捷键非 OS 物理按键，战斗/对话不强制弹回未测；G05 仍待测。
- G08：游戏内切 `zh_cn`（`languageCode/setSelected/save/reloadResourcePacks`）后 I18n/DOM 回读 `book=小队名册`、`hudKey=切换小队面板显示模式`、`statusFollow=跟随`、`confirm=收到`、`supportBoat=呼叫附近空船`；中文截图覆盖队册 4 页（`zh_roster.png`：小队编成/共享地图/协作信号/指挥设置）、设置（`zh_settings.png`：全体/晨星组/晚星组/扇形/横排/纵列/显示: 常显等）、地图（`zh_map.png`）、协作（`zh_collab.png`：同步点草方块·Sora·等待确认、操作成功、三项支援）、无效前往反馈“目标无效，请重新选择”（`zh_invalid_go.png`）、轮盘前往/守护/集合/驻留与中心全体/松开确认（`zh_wheel.png`）、中文 HUD（`zh_hud.png`、`restart_full_zh.png`）；V 标记名称“草方块”。恢复 `en_us` 后 `book=Team roster`、`hudKey=Cycle squad HUD`，`final_en_full.png` 为英文 HUD。保留缺项：无缺失键/raw key 扫描，未覆盖救援提示中英文文案，未验证长文本换行/省略不溢出，英文侧仅 HUD 截图未逐页遍历；G08 仍待测。
- H01-H03 实际证据核查（只读，不构建）：现有产物 `targets/neoforge-1.21.1/build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` 177177 B、sha256 `bb6f20e8794c3ed9f4189d74a5c662754865fa45bed74101f4b8c6d948fa37bd`，sources jar 72724 B、sha256 `397cae0c59ffca1cc06f8ac61ba95356bb06326ee62f5b1efa227de4d4fe1533`（12:23），测试 XML 39 tests/0 failures/0 errors/0 skipped。H01 满足构建成功记录、jar 存在、common core 类编入、39 tests；缺构建日志原文/退出码捕获、警告审查与 `H01_build_artifact.png`，仍待测。H02 满足 metadata 与 `gradle.properties`/target 配置一致（`javafml`、`[4,)`、modId/version/license/authors/description，依赖 `neoforge [21.1,)`、`minecraft [1.21.1,1.21.2)`、`touhou_little_maid [1.5.4-neoforge,)`、`tacz [1.2.0-hotfix2,)`、`apricityui [1.3.2,)`，无 universal/调试依赖）；缺 `H02_mod_metadata_artifact.png` 与逐字段对比记录文件，仍待测。H03 满足 jar 清单无 `autojs|rhino|kubejs|jarjar`、metadata 无调试依赖、开发运行配置未进入发布；缺未安装 AutoJS/Rhino/KubeJS 的干净实例与加载日志/`H03_no_debug_deps_artifact.png`，缺环境不记通过，仍待测。
- 异常：`47-after-j2.json` 枚举 Document id 触发 `TypeError: Cannot find function id`（`47b/47c` 重试成功）；`61-final-en-png.json` 首次英文截图 23669 B 抓到 loading 画面，等待 5 秒重拍 `63-final-en-png2.json` 243063 B（`final_en_full.png`）有效。结论：G05/G08/H01-H03 均维持待测，其他条目不变，合计 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

## 16. display-11 分辨率/缩放与中文小分辨率补充（2026-12-15）

> 本节只归档 `acceptance-runs/display-11/` 的现有 JSON 与截图；按实际记录判断 G07，1280×720 请求 GUI scale 4 实际为 3 是 MC 自身夹限，不能当作 scale 4 验证；G04/G07/G08 保留缺项为待测，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

- 运行与证据：target `neoforge-1.21.1`、JDK 21.0.10、AutoJS 1.0.2、Rhino 2101.2.7-build.81、端点 `127.0.0.1:28641`、世界 `New World` 单人（badges 7、三只女仆，两次启动）；`run-notes` 记录 `verifyHotDebug clean build BUILD SUCCESSFUL (exit 0)`；无 EULA 改动、无专服。目录 `D:/work/TacticalTeam/TacticalTeam/acceptance-runs/display-11/`：12 组×4 PNG 共 48 张（`{w}x{h}_s{scale}_{hud,book,coord,wheel}.png`，对应 1280×720/1920×1080/2560×1440）＋额外 `dusk_wheel_disabled.png` 390524 B、`all_restored_wheel.png` 388355 B、`zh_small_tabs.png` 112581 B、`zh_small_coord.png` 110087 B；`evidence/` 主目录 311 个 eval/状态 JSON + `matrix-summary.json`，并保留 `evidence/autoscale_failed_attempt/` 230 个首轮失败原始文件。窗口通过 `Window.setWindowed` + `resizeDisplay`、`Options.guiScale().set(Integer)` + `resizeDisplay` 设置，未改 OS 分辨率。
- G07 实际矩阵：1280×720 请求 1/2/3/4 → 实际 1/2/3/**3**（GUI 1280×720/640×360/427×240/427×240），**请求 4 被 MC `calculateScale` 按 framebuffer 高度/240 夹限为 3、选项变 3（`22-scale-set4-clamp.json`），与 s3 相同，不能当作 4 验证**；1920×1080 → 1/2/3/4（GUI 1920×1080/960×540/640×360/480×270）；2560×1440 → 1/2/3/4（GUI 2560×1440/1280×720/854×480/640×360）。已覆盖子场景：12 组 framebuffer/windowLogical 匹配、HUD overlay=1 且 rect 14..297×14..133、队册 4 页签 `tabsInView=true`、Coordination `scrollW 656<=clientW 664` 且行/按钮不出界、`Document.hitTest` tab2 返回 `id=tab2/tag=BUTTON` 且 DOM click 标题变 Coordination、轮盘尺寸=guiScaled 且顶部扇区高亮居中、中心取消 + G 松开 screen none 且 seq 0→0、切换恢复无崩溃。缺项：未获得真正 scale 4 的 1280×720 证据；物理鼠标 `screen.mouseClicked`/ClientHooks 返回 false 标题不变（`07/09`），仅 DOM hitTest+click；G 键为 `keyboardHandler.keyPress` 回调、轮盘指向合成 `mouseMoved`；仅逐组验证 tab2/Coordination，未逐页遍历其余页签/全部按钮；字体清晰仅目视；2560×1440 scale1 轮盘固定像素半径很小但居中可辨（记录观察）。G07 仍待测。
- G04/G08 相关：Dusk 范围（0 人）下轮盘四扇区深灰、中心 ×、`Dusk / 0`、`Release to cancel`，G 松开无包 `seq 0→0`；恢复 Team 后 `Team / 3` 与可用 `Go to`，中心取消 `seq 0→0`（`64–83`、`dusk_wheel_disabled.png`、`all_restored_wheel.png`）；G04 仍缺冷却置灰、OS 物理输入与 server 执行一致，待测。中文小分辨率 1280×720 实际 scale3/GUI 427×240 下 `zh_small_tabs.png` 显示小队编成/4 页签在文档内，`zh_small_coord.png` 显示协作信号 `scroll 656<=664`、行/按钮在视口内；G08 仍缺缺失键/raw key 扫描、救援提示、长文本溢出与英文逐页遍历，待测。
- 异常记录：首轮矩阵用 `OptionInstance.set(number)` 触发 `EvaluatorException`，12 组跑在自动缩放，原始失败证据/脚本在 `evidence|scripts/autoscale_failed_attempt/`，改用 Integer 后重跑成功；物理鼠标命中失败（`07/09`）；1280×720 请求 4 被 MC 夹限为 3（`22`）；首次中文小分辨率抓取撞上异步重载（`92` null screen TypeError、`111-wait-1..15` I18n 未定义，截图曾为 loading 画面），重启重拍有效；首次启动耗时超 15 分钟命令超时但游戏存活并正常完成退出。结论：G04/G07/G08 维持待测，其他条目状态不变，合计 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

## 17. wheel-12 高低分辨率轮盘与构建核对补充（2026-12-15）

> 本节只归档 `acceptance-runs/wheel-12/` 的现有 JSON、构建产物证据与截图；轮盘为合成 `mouseMoved` 回调，构建在开发实例中完成，**不构成干净安装**；G04/H01-H03 保留缺项为待测，合计仍 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

- 运行与证据：target `neoforge-1.21.1`、JDK 21.0.10（`D:/program/jdk-21`）、AutoJS 1.0.2、Rhino 2101.2.7-build.81、端点 `127.0.0.1:28641`、世界 `New World`；`evidence/` 64 个 JSON（含 `wheel-results.json`、`build-metrics.json`、`metadata-compare.*`、`build.log`、manifest/metadata 原文）、`scripts/` 55 个脚本、6 张 PNG；编号 eval 均 `isError=false`、`ok=true`；正常退出并恢复 `en_us`、854×480、guiScale 0/auto→2、`MODE=full`、volume 0。截图：`wheel_2560x1440_s1_{cancel,hold,regroup}.png` 865067/859679/862417 B（2560×1440），`wheel_1280x720_s3_{cancel,hold,regroup}.png` 364263/358413/359148 B（1280×720）。
- 轮盘中心取消/hold/regroup：G 为 `keyboardHandler.keyPress/keyRelease` 回调、鼠标为 `screen.mouseMoved` 合成回调（非 OS 物理输入）。2560×1440 scale1（GUI 2560×1440、wheelScale 4）：中心取消 offset `[1360,720]` 后 screen none、`seq 0→0`、result/action 不变；左移 hold 后 `seq 0→1`、`result=ok/action=hold`、三只 `arrived/hold`；下移 regroup 后 `seq 1→2`、`result=ok/action=regroup`、三只 `follow/follow`。1280×720 scale3（GUI 427×240、wheelScale 1）：中心取消 offset `[233,120]` 后 `seq 2→2`、result/action 不变；左移 hold `seq 2→3`、`ok/hold`、三只 `arrived/hold`；下移 regroup `seq 3→4`、`ok/regroup`、三只 `follow/follow`。G04 仍缺 OS 物理输入、冷却选项置灰/不可执行、server 端执行/冷却回读与其余扇区执行，待测。
- 构建日志/hash/元数据逐项核对：`build.log` 为 `./gradlew verifyHotDebug clean build --console=plain --no-daemon`，`BUILD SUCCESSFUL in 14s`、`EXIT_CODE=0`、13:14:21–13:14:36（15s，`build-metrics.json`，`java_home=D:/program/jdk-21`），任务含 `verifyHotDebug`（AutoJS/Rhino）、`clean`、`compileJava`、`jar`、`sourcesJar`、`test`、`build`；日志有 deprecation 注记/Gradle 9 告警但未被当作错误（无 `jarJar` 源）。主 jar `targets/neoforge-1.21.1/build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` 178399 B、sha256 `692ee7734292b99c8844215ce000c1e3b065e48a5f4212296e669cd31110bca3`、mtime `2026-12-15T13:14:34.956090`、77 条目（`main-jar-manifest.txt`；含 common core 类，搜 `autojs|rhino|kubejs|jarjar` 无命中），sources jar 73294 B。元数据 `metadata-compare` 29/29 `all_match=true`：modLoader `javafml`、loaderVersion `[4,)`、license `MIT`、modId/version/displayName/authors/description、mixins.config `tacticalteam.mixins.json`；依赖 `neoforge/minecraft/touhou_little_maid/tacz/apricityui` 的 type/versionRange/ordering/side 与根/目标 `gradle.properties`、`ci.properties` 及模板常量一致；无 universal/调试依赖声明。
- 异常与判定：首次对比误用 `neoforge_version_range`（实际 `neoforge_121_version_range`）导致假不匹配，修正映射后 29/29 MATCH；鼠标偏移为合成 `screen.mouseMoved`。上述证据补足 H01/H02 的构建日志/hash/元数据对比，但 H01/H02 仍缺 `H01_build_artifact.png`/`H02_mod_metadata_artifact.png` 产物截图，H03 缺未安装 AutoJS/Rhino/KubeJS 的干净实例加载证据；运行与构建均在开发实例，**不是干净安装**，H01-H03/H05 均不记通过，仍待测；其他条目不变，合计 **70 待测 / 2 阻塞 / 1 失败 / 0 通过**。

## 18. markers-13 C04/C05 逐条验收（2026-12-15）

> 本节以 `acceptance-runs/markers-13/` 的脚本原始 JSON 与 PNG 为准；公开 API 结果码满足既有“明确反馈”，不额外要求 HUD 弹窗；C04/C05 全部既有期望满足，**记通过**，合计更新为 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**。

- C04（通过）：公开 `Markers.add` 创建 `C04-Expire`，id `a10c7b07-1368-4766-bd7a-4a3bd0fe7ff2`，tick 158140、`until=159340`（+1200 tick）；截止前 server tick 159248 数量 1、client tick 159273 数量 1，地图 1/16 含 `C04-Expire` 行/Assign/Remove（`C04_before_expiry_client.png` 65887 B）；截止后 server tick 159395 数量 0、`describe` `expiredAt=159340/expired=1/expiredId=a10c7b07...`，client tick 159393 数量 0，地图 0/16 无标记行/Assign/Remove（`C04_mark_expiry_client.png` 65495 B）；重登后 server tick 159430 与 client 均 0，截图无幽灵行/控件（`C04_relogin_no_revive.png` 65487 B）。首次窗口过紧的 `C04_*` 保留，正式数据用 `C04b_*` 截止前 92 tick/后 55 tick；重登 DOM 查询因 screen null 失败，但 server/client 回读与 PNG 一致；未以 HUD 弹窗为条件。
- C05（通过）：公开 `Markers.add` 创建 C05-01..16，16/16 `ok`、`countAfter16=16`、16 个唯一 id；client `count=16` 与 server id/名称一致，地图 16/16（DOM 17 行含 Survey 行，`C05_mark_limit_client.png` 68301 B）。第 17 个返回公开 API **`mark_limit`**（非 HUD 弹窗），`countAfter17=16`、`ids17` 与 `ids16` 完全一致，无淘汰；删除 `9ffdd968...` 返回 `ok`、数量 15，补建 `C05-REPLACEMENT` 返回 `ok`、数量 16，client 同步 16（新 id `73f4c102...`）。既有期望全部满足。
- 计数：C04/C05 由待测改为通过，待测 70→68、通过 0→2；A07/C01 仍阻塞（2），B17 仍失败（1），合计 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**；未新增 HUD 弹窗等验收条件。

## 19. tracking-14 C02/C03 单机补充（2026-12-15）

> 本节只归档 `acceptance-runs/tracking-14/` 的现有原始 JSON 与 PNG；C02/C03 的多人可见性与卸载/重载恢复未测，保持 **待测**；C04/C05 保持 **通过**，合计仍 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**。

- 运行：target `neoforge-1.21.1`、JDK 21、AutoJS 28641、世界 `New World` 单人；`01-background` 首条 client eval 成功、`02-mute` 回读 0.0、`build.log` exit 0；测试实体为 Cow `5a75564b-6cb6-4685-9fb6-66cde9e1daec`，测试后 markers=0、正常退出。
- C02 实体标记（仍待测）：真实 V 键创建 `acd53846-9db1-4919-a9b8-e5efe269e007`，server `kind=entity`、`entityUuid=5a75564b...`、until=171928、初始 pos `(-5.0,106.7,24.0)`，client 一致；teleport 至 `(-1,106,20)` 后同一 id/UUID/until 不变，server/client pos 同步 `(-1.0,106.7,20.0)`；击杀后 server points 0/client marks 0。截图 `V_entity_initial.png` 313246 B、`V_entity_moved.png` 310329 B、`V_entity_destroyed.png` 313568 B。**未测 2 名玩家/P2 可见、chunk 卸载/重新加载按 UUID 恢复、重进一致，且无第二只同类实体证明不串标；移动为 setNoAi+teleport 测试路径。**
- C03 资源标记（仍待测）：真实 V 键对 `(2,106,20)` 空 chest 创建 `1e396f99-db03-459a-8a79-31be4eca5767`，server/client `kind=resource`、`resourceId=minecraft:chest`、until=171986、count 1；移除 chest 方块后 server/client 均 0，无幽灵标记。截图 `V_chest_initial.png` 381009 B、`V_chest_removed.png` 382666 B。**未测多人/P2 共享可见与交互、仅显示信息不打开容器/转移物品、资源耗尽/数量、chunk 卸载/重载与重进一致性。**
- C05 补拍（状态保持通过）：tracking-14 以 `Markers.add` 创建 16 个 C05 标记，server/client 均 16；地图 16/16，pin 10..16 为两位数字，`C05_grid16_scroll.json` scrollHeight 951.8；截图 `C05_grid16_client.png` 78274 B、`C05_grid16_bottom.png` 79999 B。仅补显示证据，不改变 markers-13 的 C05 通过结论；C04 无新证据，保持通过。
- 异常：首次人工实体追踪窗口被交互延迟拖过 60 秒 TTL，移动回读时标记已消失，原始 JSON 保留；随后自动脚本重测成功。未测多人、卸载恢复和退出重进；不得据此把 C02/C03 记通过。

## 20. callboat-17 呼船真实结果归档（2026-12-15）

> **⚠ 首条脚本协议不符（醒目标注）**：第一条 client eval 误发 `BG`，`isError:true`、`ok:false`、`EcmaError: ReferenceError: "BG" is not defined`；`runclient.log` 为 15:52:39 `BG` → 15:52:39 静音 → 15:52:43 `AutoJS.background(true)`，故 `background(true)` **不是首条**（实际第 3 条），违反 §1.3 第 5 条的项目 AutoJS 首条脚本协议。**本次不记通过、不作为严格验收证据**；只归档真实功能结果、原始 JSON 与脚本，不改源码、不重跑游戏或构建。

- 运行与证据：target `neoforge-1.21.1`、JDK 21.0.10、AutoJS 1.0.2、Rhino 2101.2.7-build.81、端点 28641、世界 `New World` 单人 `Dev`；既有队伍 `45ebd6b0...`、`badges=7`、**团队等级 3**（`04-state.json`）；集成服务器、EULA 仍 `false`、正常 `mc.stop()`。目录 `acceptance-runs/callboat-17/`：`evidence/` 38 个 JSON、`scripts/` 33 个文件、`build.log`/`runclient.log`、2 张 854×480 PNG；`build.log` 为 clean build + `verifyHotDebug` 14s，测试 XML **39 tests/0 failures/0 errors/0 skipped**，`runclient.log` `EXIT=0`。
- 截图只用真实文件名，**未生成**矩阵要求的 `F04_call_empty_boat_client.png` / `F06_support_cooldown_safety_client.png`，不改名、不伪造：`callboat_success_client.png` 35181 B、sha256 `2e6c0495...`；`callboat_noBoat_riding_client.png` 40671 B、sha256 `d300fa41...`。
- 协议原始记录：`01-background.json` 被后续成功复跑覆盖，首条 `BG` 以 `01-background-first-attempt.reconstructed.json` 保留（`reconstructed:true`，raw 已不可得）；`11-result-dry`、`11b-result-dry`、`12-server-dry` 的脚本失败原文保留，成功重试为 `11c`/`12b`。
- 干地：`06-dry-scan` 玩家 ±10 内 `waterWithin10=0`、`sourceWithin10=0`、脚下 Grass Block；H→tab2→DOM click `Call nearby boatRequest`（`cmd2`）；`11c` 返回 `no_safe_water`、三项 `cooldown=0`、`marks=[]`；`12b` server extra `{}`、`until=0`、船数 2、boat2 原位空。**无冷却、无标记、无新船。**
- 水面：`14-build-water` 建 3×3 真实水源方块（9/9 `source=true`）；`13` 把 boat1 移到 z70.5；`15` 仅 boat2 `0021974d...` 在 24 格、距 2.0；`16` DOM click；`17` `ok`、`now=189889` 时 `cooldown=1008`、标记 `98e9daf1...` Oak Boat `(-1.5,25.5)`；`18` server `{call_boat:190897L}`、boat2 **同 UUID** `(-1.5,106.52,25.5)`、乘客 0；`19` 标记 `entityUuid=0021974d...`、`until=190897`、船总数 2。玩家到船 `sqrt(4²+0.52²+5²)=6.42`，约 **6.4 格**；请求 tick 189697，`190897-189697=1200` tick（**未做 <1 s 采样**）。截图 success 显示 `Call nearby boat 8 s`、HUD `LV. 3`。
- 上船后：`23` 以 `gameMode.interact` 返回 `SUCCESS`（非 OS 物理右键）、`24` server `playerVehicle=0021974d...`、乘客 `[Dev]`；`25` cooldown 0；H→tab2→DOM click 后 `29` 返回 `no_boat`、三项 `cooldown=0`、`marks=[]`；`30` server extra `{}`、`until=0`、船数仍 2、boat2 同 UUID 乘客 1、`playerVehicle` 不变。**不生成船、不产生冷却、不新增标记。** 截图 noBoat 显示 `No empty boat nearby`、三项 `Request`、`LV. 3`。
- 矩阵定位：**F04 仍待测**（核心路径有真实结果，但协议不符，缺 <1 s 冷却采样、冷却内拒绝、非玩家乘客占位独立场景、OS 鼠标）；**F06 仍待测**（干地/上船均不消耗，仍缺 60 秒内重复拒绝、跨维度/离线、server 支援 id/状态/消耗检查）；**F05 仍待测**（仅等级 3，无逐级解锁）；**C04 保持 markers-13 通过**（本轮 Oak Boat 为 entity 标记，无 TTL 前后边界，不能作 C04 新证据）；B17/B18 与 A07/C01 不变。
- 状态：**68 待测 / 2 阻塞 / 1 失败 / 2 通过**，本次无新增通过/失败/阻塞。其他限制：冷却由 until 与请求 tick 计算；client 未读到 `targetUuid`（由 server `entityUuid` 证明同一船）；DOM click / `gameMode.interact` 非物理输入；单人、集成服务器、等级 3、非干净安装；测试世界保留船移动与 3×3 水盆修改。

## 21. callboat-17b 合规首条 background 与 F04 呼船有效效果（2026-12-15）

> 本节以 `acceptance-runs/callboat-17b/` 为准，补正 §20 的首条脚本协议偏差；**§20 的 17 首条 `BG` 错误与“不记通过、不作严格验收证据”结论原样保留，不因本节删除或改写**。只将 F04 的“呼船有效效果”标记为证据已取得；F04/F06 仍待测，合计仍 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**。

- 合规首条：`status-boot` 先于任何 eval 保存（16:06:37.747），第一条 client eval 原文即 `AutoJS.background(true)`（`isError=false`、`ok=true`、`diagnostics` 含 “AutoJS background debug mode on…”），第二条才静音，回读 `{"master":0.0,"pauseOnLostFocus":false}`。端点固定 `127.0.0.1:28641`（`AUTOJS_PORT`），AutoJS 1.0.2、Rhino 2101.2.7-build.81；世界 `New World` 同一存档、单人 `Dev`。仅 `verifyHotDebug` 861ms，**无 clean build/测试**；`runclient.log` `EXIT=0`。
- 实际预置与路径：队伍 `45ebd6b0...`、`badges=7`、等级 3；船数 2，boat2 `0021974d-404e-4081-b7e6-9fee6c850444`（Dev 在船）与 boat1 `75cd3e2c...`；Shift 合成为 `options.keyShift`/`input.shiftKeyDown` 下船后 `playerVehicle=null`、boat2 乘客 0；H 为 `keyboardHandler` 回调、tab2 与 `cmd2` 为 DOM click（非 OS 物理输入）。
- 结果：`11-result` 为 `result=ok`、`action=support`、now 192191、`call_boat.cooldown=1061`、标记 `d1d8126f-7763-464a-8b0c-2a01a8cd46a7`、`entityUuid=0021974d...`、until 193252；`12-server` tick 192201、extra `{call_boat:193252L}`、船数 2、同一 boat2 `(-1.5,106.49,25.5)`、乘客 0、玩家 `(-1.5,107.057,25.5)`、`playerVehicle=null`、server 标记同 id/`entityUuid`/until、state active。玩家—船 **0.57 格**；但呼船前也约 0.57 格，不能证明把船从远处移动。请求 tick 推算 192052（193252−1200），首次回读距请求 139 tick，**未做 <1 s 采样**。
- 截图与证据：`acceptance-runs/callboat-17b/callboat_success_client.png` 65599 B、854×480、sha256 `0479caea6a3c30ef397f33aa684e1bb023f6ebf70043e2db48de55abf32d915f`，显示 `Call nearby boat 47 s`、HUD `LV. 3`；`evidence/` 16 个 JSON（`01`–`14`、`status-boot`、`status-ingame`，结果/服务端回读为 `11-result.json`、`12-server.json`）、`scripts/` 13 个 `.js`（点击脚本 `10-click-call.js`）+ `mcp_call.py`、`run-notes.json`。
- 矩阵：**F04 仍待测**，只新增“呼船有效效果证据已取得”（同 UUID、船数 2→2、乘客 0、标记 `entityUuid`、1200 tick）；仍缺完整 UI 反馈（仅冷却倒计时，无明确一次性成功反馈）、标准取证（无 `F04_call_empty_boat_client.png`、DOM 非物理鼠标、无 <1 s 采样、未读 server 支援 id/状态）及有乘客/无目标独立场景、冷却内拒绝；**不能声称全部 F04 通过**。**F06 仍待测**（1200 tick 再次印证，仍缺冷却内重复拒绝、跨维度/离线、消耗检查）。B17/B18 与 A07/C01 不变，C04/C05 保持通过。
- 重新统计：**68 待测 / 2 阻塞 / 1 失败 / 2 通过（合计 73）**，无新增通过/失败/阻塞；限制为单人、集成服务器、等级 3、非干净安装、合成输入，且测试世界未新建地形，仅有下船/船体浮动变化。

## 22. callboat-17c/17d 合规补充与 F04（2026-12-15）

> 本节归档 `acceptance-runs/callboat-17c/`、`acceptance-runs/callboat-17d/`，并复核 `17b`。**17 的首条 eval 失败（`BG` → `ReferenceError`）完整保留在 §20，不删除、不改写；17b/17c/17d 均合规：`status` 先行，第一条 client eval 原文为 `AutoJS.background(true)`（`isError=false`、`ok=true`、diagnostics 含 background 开启）**。17b/17c/17d 的 F04 结果仍**不记通过**：**F04 仍需明确的一次性成功通知/确认截图才可考虑通过**；本节不提前通过。合计仍 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**。

- 17b/17c 运行：17b 首条 16:06:37 `AutoJS.background(true)`、verifyHotDebug 861ms、runclient EXIT=0（详见 §21）；17c 首条 16:19:31 同样合规，端点 28641，世界 `New World` 单人 `Dev`，队伍 `45ebd6b0...`、`badges=7`、**等级 3**，EULA `false`；verifyHotDebug 822ms（无 clean build/测试），runclient `BUILD SUCCESSFUL in 4m 17s`、`EXIT=0`；`evidence/` 18 JSON、`scripts/` 14 文件（13 `.js` + `mcp_call.py`），编号 eval 均 `isError=false`、`ok=true`；PNG `callboat_occupied_noBoat_client.png` 32713 B、854×480、sha256 `0de2488c8c0c8bb8a84ef02a31f4f74f922b486d07675d28fb4529b323b31ee1`。
- 17d 运行：首条 16:28:12 `AutoJS.background(true)`，`status` 先行；同一世界/队伍/等级 3、EULA `false`；`evidence/` 42 JSON、`scripts/` 31 文件（30 `.js` + `mcp_call.py`）；PNG `callboat_success_client.png` 70071 B、854×480、sha256 `6037ee5c409de16149023f592146bbf0a7896dc3a264a3e6574c5bb6bb97c686`；runclient 日志末尾 `BUILD SUCCESSFUL in 8m 25s`、**无 `EXIT=0` 行**（run-notes 记正常退出保存世界）；**17d 无 verifyHotDebug/clean build 日志**，不得把启动当构建/单测证据。
- **两个真实安全水池**：玩家池 `x[-3,-1] z[24,26] y106` 与第二池 `x[4,6] z[24,26] y106` 各 9/9 格 `water=true`、`source=true`、`solidBelow=true`、`aboveEmpty=true`、`above2Empty=true`（`09-verify-pools` 两池 `ok=true`）；第二池由 `08-build-second-pool` 建立，36 项变更中 9 格 `Water→Water`、6 格 `Yellow Terracotta→Stone`、3 格 `Grass Block→Stone`、18 格 `Air→Air`（y106 水格原已存在，y105 池底改 Stone）。周边有非源流动水推动玩家/空船；17b 在玩家池旁呼船，17d 将 boat2 从第二池预置到玩家池实移。
- **17c 载客船拒绝**：`04-state` tick 194450 船数 2、boat2 `0021974d-404e-4081-b7e6-9fee6c850444` 空船在 `(-1.5,106.52,25.5)`，boat1 `75cd3e2c...` 在 z70.5；`05-board` 以 `gameMode.interact` 从 0.52 格上 boat2 返回 `SUCCESS`（非 OS 鼠标、无传送），`06` tick 194667 server `playerVehicle=boat2`、乘客 `[Dev]`、pax 1；`07` tick 194934 后 sleep 62 s，`08` tick 196178 delta **1244 tick ≥1200**，extra 仍 `{}`、until 0、乘客不变；`09` client now 196176 `cooldown=0`；`10/11/12` H→tab2→DOM click `cmd2`；`13` now 196456 `result=no_boat`、`action=support`、三项 `cooldown=0`、`marks=[]`；`14` tick 196465 extra `{}`、`until=0`、船数仍 2、boat2 同 UUID 乘客 1 `[Dev]`、boat1 pax 0、`playerVehicle` 仍 boat2，**未生成新船/实体、未新增标记、未产生冷却**；PNG 显示 `No empty boat nearby`、三项 `Request`、HUD `LV. 3`；`16-stop` 正常退出。17c 无新增脚本失败。
- **17d 移船/距离/数量/冷却（raw 为主）**：`04-state` tick 197199 玩家在 boat2 上，`05/06` 合成 Shift 下船，`07` tick 197546 `playerVehicle=null`、boat2 乘客 0；`10` 预置 boat2 到 `(5.5,106.52,25.5)`；首次尝试 `15/16/17`（now 198807、tick 198810）返回 `ok`、until 199764、船落 `(1.713,106,32.882)` 距玩家 8.05——因玩家占玩家池中心，`24` 显示 `(-2,106,25)` `boxHitsPlayer=true/noCollision=false`，安全水面排除池心，**未实现向玩家池移动**；第二次 `20/21/22/23`（until 202022、now 200947 cooldown 1075）船仍落 `(1.713,106,32.882)`，`21` 有返回表达式 bug；`27` `isError=true` `ReferenceError: "bs" is not defined` 未点击（`28` extra `{}`）；最终 `31/26b/32` 让玩家站干岸 `(-6.5,106,20.5)`、tick 204889 预置 boat2 `(5.5,106.52,25.5)`，`32` tick 204892 pre boat `(5.47186,106.52071,25.52331)` pax 0 total 2 extra `{}` until 0，DOM click `cmd2` 后 t0 同一 UUID boat2 到 `(-1.5,106.42738549804687,25.5)` block `[-2,106,25]` pax 0 total 2、extra `{call_boat:206092L}`、until 206092，玩家距离 `12.993→7.084`（减少 5.909），标记 `994ffba0-defa-4d80-9dfd-97f7d20c73b6` 的 server/client `entityUuid=0021974d...`、until 206092；t2 tick 204894 boat `(-1.5,106.44837,25.5)` 距离 7.08527；raw `dispFromSetup=7.0`、**`preToT0=6.971900388607887`**（**run-notes 文字写 6.992，与 raw 不一致；两值均保留，以 raw 6.9719 为主**）。`33` now 205057 `ok/action=support/call_boat.cooldown=1035`；`35` tick 205069 extra/until 206092、boat2 同 UUID `(-1.5,106.524,25.5)` pax 0、`playerVehicle=null`、船数 2、boat1 仍 `(-5.5,106,70.5)` pax 0、距离 7.117；`36` now 205457 `clicked:null`（冷却期无 Request 按钮）、`37` now 205467 cooldown 625、`38` tick 205474 until 206092 未变；`39` 正常退出。PNG 显示 `Call nearby boat 52 s`（**run-notes 文字 53 s，以 PNG 52 s 为准**）、该行无 Request 按钮、HUD `1 P 3 M LV. 3 Row`。**关于“12 秒冷却”：17d 的 cooldown 读数为 957/1075/1035/625 tick，无 240 tick（12 s）读数；server 1200 tick、PNG 52 s；现存证据不支持 12 s，不写成实测。**
- **17d 全部脚本/测试失败与异常（不隐去）**：① 首版静音脚本 `Java.lang.Double`（undefined）→ isError=true TypeError；正确重跑于 16:28:28 覆盖 `02-mute.json`，失败原文只在 run-notes。② 首次（15–17）与第二次（20–23）点击虽 ok 但船落远处 `(1.713,106,32.882)`，分别消耗冷却至 199764/202022，未达移船目标。③ `21` 返回表达式 bug（返回 clicked/noButton）。④ `24` `playerPos` 输出 Rhino FieldAndMethods 转储（编码损坏）。⑤ `27` isError=true `ReferenceError: "bs" is not defined`。⑥ `36` 无按钮 clicked:null，未捕获协议层冷却拒绝文案。⑦ 最终玩家改站干岸（非池心）；`30-sim-candidates` dry20 仅池心 `(-2,106,25)` 距 7.089；玩家距船 7.1，第二池中心与玩家池中心相距 7.0。⑧ 第二池 y106 原已有 Water、y105 底改 Stone。⑨ 水流漂移：预置 `(5.5,106.52,25.5)` → pre-click `(5.47186,106.52071,25.52331)`，setup 204889 与 click 204892 紧邻；raw 6.9719 vs setup 7.0 vs run-notes 6.992 差异保留。⑩ 日志有 ApricityUI debugger `BindException`（25321 被占）与既有 `SKILL.md` 无效路径噪音，非 call_boat 失败；`13-open-book` 同 tick null、`14` 确认 Screen 属时序。
- **矩阵定位与重新统计**：**F04 仍待测，不提前通过**——17c 补“有乘客时不调用、`no_boat` 不消耗不生成”，17d 补双池、同一 boat2 raw 6.9719 格实移、距离减少、船数 2→2、乘客 0、1200 tick/PNG 52 s、标记 `entityUuid`、17b/17c/17d 首条合规；但 **F04 仍需明确的一次性成功通知/确认截图才可考虑通过**，17b/17d PNG 只有冷却 47 s/52 s，未生成 `F04_call_empty_boat_client.png`；且 17d 最终玩家在干岸、DOM 非物理鼠标、无 <1 s 采样、raw/run-notes 数值差异。F06 仍待测（36 无按钮不是协议拒绝，仍缺冷却内重复拒绝、跨维度/离线、server 支援 id/状态/消耗检查）；F05 待测；C04/C05 保持通过；B17 失败、B18 待测、A07/C01 阻塞；**17 的 `BG` 失败保留、不记通过、不作严格验收证据**。合计 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**，无新增。仅文档修改，未改源码、未运行游戏/构建。


## 23. feedback-18 C04/C05 复核（2026-12-15）

> 本节归档 `acceptance-runs/feedback-18/`，复核 C04/C05 通过结论；C04 两端消失差实测 1/3 服务器 tick、服务端每 tick 无 gap 采样，**≤5 服务器 tick（250ms）为事后设定的比较口径，不是原矩阵明文或产品保证**；C05 本轮公开 API 填 16 + 真实 GLFW V 第 17 个 `mark_limit`/HUD notice/地图 16/16 与 §18 markers-13 的删除补建证据**共同支撑通过，不替换 markers-13**。本节当时合计 68 待测 / 2 阻塞 / 1 失败 / 2 通过；最新见 §24–§30 为 **63 待测 / 2 阻塞 / 1 失败 / 7 通过**。

- 环境与首条：target `neoforge-1.21.1`、JDK 21（temurin-21.0.10）、AutoJS 28641、世界 `New World` 单人、854×480、GUI scale 2.0、en_us、主音量 0.0、pauseOnLostFocus=false；`status-boot.json` 先保存，首条 client eval 为 `AutoJS.background(true)`（`evidence/01-background.json`，`ok=true`、`isError=false`、diagnostics 含 background on），第二条静音回读 0.0。C04 两次并发轮询：服务端 `Snapshot.build+Markers.describe` 每 tick 无 gap 采样（`evidence/c04_t1b/poll_summary.json` 705/475 样本、`c04_t2/poll_summary.json` 700/487 样本，errors=0，`gapsOver1=[]`）；T1B `until=226916`，server 首次 0 tick 226916（前 tick 226915 仍 1）、client 首次 0 快照 now 226917，差 **1 tick**；T2 `until=228434`，server 首次 0 tick 228434（前 tick 228433 仍 1）、client 首次 0 快照 now 228437，差 **3 tick**；两次均 ≤5 服务器 tick（250ms），清前存在、截止前 server/client 存在、过期后两端 0、地图行/按钮消失、重登不复活（server/client 均 0、地图 `0 / 16` 仅 Survey 与 Press V，`client_c04_relogin_map_0of16.png` 73005 B，`evidence/50..57`）全部成立。首次 C04-T1（`until=224539`）轮询晚于过期、未捕获跃迁，保留在 `evidence/c04_t1/`、`evidence/40-c04-setup1.json` 作为失败窗口异常，不计入结果。
- C05：公开 `Markers.add` 清除旧点后填充 16 个合法点位 C05-01..16，16/16 `ok`、server 16 个唯一 ID、client `TeamWire.state()` 16 个同名同 ID（`evidence/20-c05-fill16-final.json`、`22-c05-server-compact.json`、`21-c05-client16.json`、`26-c05-client-ids.json`）；真实 GLFW V 键 press/release 触发第 17 个，client `seq=3/result=mark_limit/action=mark/count=16`，server `Markers.apply("mark")` 返回 `mark_limit`、`idsUnchanged=true`、旧 16 ID 与 client/server 一致（`23-c05-vkey-final.json`、`24-c05-notice-final.json`、`27-c05-server-after-v-final.json`）；HUD `overlays/squad_hud.html #notice` 实时显示 `Waypoint limit reached (16)`（`client_c05_hud_notice_final.png` 283666 B），地图 `16 / 16`、16 行编号 1..16、pin 含 1..16（`31-c05-map-dom.json`，`client_c05_map_16of16.png` 76153 B），全部 C05 要求满足，记通过。
- 异常与构建：首次 `clean build verifyHotDebug` 因 `SquadHud.java:63` 引用未定义 `target`/`text` 失败（`evidence/build.log`，exit 1），主代理修复为 `document.getElementById/setTextContent` 后重跑成功（`evidence/build-rebuilt.log`，exit 0，`BUILD SUCCESSFUL in 4s`，verifyHotDebug 解析 AutoJS 1.0.2 与 Rhino）；早期 Vec3 字段访问截断（07/08/09/10/20）以完整紧凑回读 22/27 为准；中途误按 V 产生的 1 个 Yellow Terracotta 标记已用公开 unmark 清除后重做。截图：`acceptance-runs/feedback-18/client_c05_hud_notice_final.png`、`client_c05_map_16of16.png`、`client_c04_relogin_map_0of16.png`（另有早期 `client_c05_notice_visible.png` 287420 B）；脚本与逐次 JSON 在 `scripts/`、`evidence/`；报告见 `AUTOJS_ACCEPTANCE_REPORT.md` §27。
- 本节当时重新统计：C04/C05 保持 **通过**，B17 仍 **失败**（1），A07/C01 仍 **阻塞**（2），其余 68 项 **待测**；合计 **68 待测 / 2 阻塞 / 1 失败 / 2 通过**。最新见 §30 为 **63 待测 / 2 阻塞 / 1 失败 / 7 通过**。仅文档修改，未改源码、未构建游戏。

## 24. roster-15 A01/B03/A08/B04 补充（2026-12-15）

> 本节只归档 `acceptance-runs/roster-15/`；以原矩阵明文为准，不把物理鼠标作为额外前提。A01/B03/A08 全部既有期望满足，记通过；B04 缺重进保持，仍待测。当时合计 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（B13 前）。

- 运行与证据：新建隔离世界 `acceptance-roster-15`（seed 20261215，Survival/NORMAL，allowCommands=true，Dev）；`run-notes.json` 记录 `verifyHotDebug clean build exit 0, 16 seconds`；`01-background` 首条 client eval `AutoJS.background(true)` 成功、`02-mute` 回读 0.0；EULA 未改；`New World` 未被改动。根目录 A01/B03/A08 `.js`/`_server.json`/`_client.png`/`_notes.md`、`A01_empty_team_hud.png`、`A08_maid_limit_after_swap.png` 与 `evidence/`、`scripts/` 原始 JSON/脚本齐全（除个别脚本修正重跑外，编号 eval 均成功；失败记录保留）。
- A01 空队创建（通过）：空态只有 `Create squad`，DOM `Element.click()` 创建 `result=ok/action=create`、team `5499a27f-7e7f-4b28-baa9-90d90e12ffbc`、leader=P1、players=1、maids=0，server `teamCount=1`、leader/ID 一致；重复 `create` 返回 `already_in_team`，server 仍 `teamCount=1`、同 team id、players=1、maids=0；`A01_empty_team_client.png`（43906 B）与 `A01_empty_team_hud.png`（286508 B）显示队册/HUD。DOM 点击非物理鼠标不构成原矩阵缺项（无额外鼠标要求）。
- B03 个人分组切换（通过）：先编入 M1/M2/M3（默认 dawn），切 M2/M3 为 dusk（server M1=dawn、M2/M3=dusk；select all=[M1,M2,M3]、one M1=[M1]、dawn=[M1]、dusk=[M2,M3]）；M1 改 dusk 后全为 dusk、select dawn=[]；M1 改回 dawn 后恢复 M1=dawn、M2/M3=dusk 且各自集合一致，M2/M3 未受影响；client 同步，`B03_group_switch_client.png`（45338 B）显示 M1 `Dawn → Dusk`、M2/M3 `Dusk → Dawn`。截图 3/3 固定提示行 `Limit: 3 companions per player…` 不是错误反馈。
- A08 每玩家 3 女仆上限（通过）：四只真实 EntityMaid（M1/M2/M3 已编入，count=3、id 集合不变）；第 4 只 M4 `bind` 返回 `maid_limit`（client `result=maid_limit/action=bind`），server 仍 3 只、id 完全不变，队册提示 `Limit: 3 companions per player`（`A08_maid_limit_client.png` 52601 B）；对 M4 下 `hold` 返回 `not_bound`、未入队；解绑 M1 后 `bind` M4 返回 `ok`，server 最终 M2/M3/M4 共 3 只、M4 `group=dawn`，client 同步，`A08_maid_limit_after_swap.png`（52241 B）。原矩阵为每玩家上限，单人 Dev 即测试该玩家上限，不额外要求第二玩家或物理鼠标。
- B04 新女仆继承默认分组（待测）：M2/M3 为 dusk 时，M4 编入后 client/server 均 `group=dawn`、T1 女仆数由 2 回到 3，未复制 M2/M3 的 dusk；截图同上。**未验证退出重进后 M4 group/女仆数保持**（矩阵要求“重进后再回读”），无独立 `B04_new_maid_group_client.png`；故仍待测，不记通过。
- 异常：首次 `bind` 用 String UUID 触发 `EvaluatorException Can't find method send(string,string,string)`，改 `java.util.UUID` 重试且 server 未变更；首次 world-info 用错 gamerule key/难度 API，修正后重跑；A01/B03/A08 使用 DOM/TeamWire 脚本路径，不是物理鼠标，但原矩阵未要求物理鼠标。

## 25. chunk-16 C02 卸载/重载补充（2026-12-15）

> 本节只归档 `acceptance-runs/chunk-16/`；C02 的 chunk 卸载/重载按 UUID 恢复已覆盖，但多人、同类型其他实体不串标、重进一致仍缺，保持 **待测**；C04/C05 保持通过，当时合计 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（B13 前）。

- 环境：`New World` 单人，`verifyHotDebug clean build exit 0, 16s`；游戏命令建 A(999,201,999)/B(1399,201,999) 两处 11×11 石台（400 格间隔），`forceload` 测试前移除；无 NBT/内部状态直改；首条 `AutoJS.background(true)`、静音 0.0；结束 markers=0、正常保存退出。
- 正式序列（`65-1-state` 起）：Cow `c0b0429c-6586-4b21-b6d5-037aa73c2abc` 的 V 键实体标记 `c8f36467-4296-46db-9eae-11c30f453bc3`，`kind=entity`、`entityUuid` 正确、until=186700、初始 pos `(1001.5,201.7,999.5)`；移动后 same id/UUID/until、pos `(1003.5,201.7,1000.5)`。玩家到 B 等待 ≥100 tick：server `aChunkLoaded=false`、cow 不可见、`points=0`，但 `Markers.describe` 保留 `c8f...` 且 `state=suspended`（id/until/entityUuid/pos 不变），client `marks` 同步 `state=suspended`；同时 client `mc.level.hasChunkAt(A)=true`（客户端旧区块保留异常，以 server 权威）。返回 A：server chunk loaded、cow 可见、`c8f...` 恢复 `state=active`（id/until/pos 一致），client marks 同步；`A_initial_mark.png` 152436 B、`A_cow_moved.png` 156384 B、`B_suspended_client.png` 52629 B、`A_return_loaded.png` 53270 B、`A_return_hud.png` 163901 B。
- 击杀：`87-kill` 后 `88-destroyed.json`/`89-destroyed-client.json` 中 `c8f...` 消失；同时存在独立的自动 `Raw Beef` 资源标记 `069007cb-75bc-4796-a237-0ab1c14e39b2`（非实体标记，后清理），`A_entity_destroyed.png` 153338 B；清理后最终 marks=0。
- 早期尝试（12–57、63/64 等）：首轮实体移动/瞄准偏差命中 Stone、标记对象不符，保留原始 JSON，不作为正式实体标记结果。
- 仍缺（不记通过）：**多人/P2 可见（原前置 T1 有 2 名玩家）；无第二只同类型 Cow 验证不串到其他同类实体；未做退出重进一致性验证**；移动与区块卸载为测试传送/命令路径。C02 仍待测。

## 26. bounds-19 C06 边界补充（2026-12-15）

> 本节只归档 `acceptance-runs/bounds-19/`，恢复 C06 标题与便携证据；C06 有多个原矩阵要求未测，保持 **待测**；C04/C05 保持通过，当时合计 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（B13 前）。

- 运行：`neoforge-1.21.1`，JDK 21（temurin-21.0.10），AutoJS 28641，单人 `New World`，854×480、GUI scale 2.0、en_us、音量 0、pauseOnLostFocus=false；`clean build verifyHotDebug` `BUILD SUCCESSFUL in 4s`；`status` 先行、首条 `AutoJS.background(true)`、二次静音，第二轮重启同规。原 WorldBorder center `(0,0)`、size `59999968.0`（min/max ±2.9999984E7）、viewDistance/simulationDistance=12；临时 border center `(-9.5,22.5)`、size 128（minX -73.5/maxX 54.5/minZ -41.5/maxZ 86.5）。
- 实测：边界内 `Markers.add(-10.5,108,21.5,"place","C06-Inside")` → `ok`、marks 0→1、id `f87753d8-7ab3-4cee-947e-0550f920dbff`；边界外 `(70.5,106,22.5)` `insideBorder=false` → `out_of_bounds`、计数 1→1、id 列表不变（不钳制）；边界内未加载点 `(-55.5,112,22.5)`（viewDistance 2，`hasChunkAt=false/getChunkNow=false`，loadedChunks 990）→ `unloaded`，调用后 `hasChunkAt/getChunkNow` 仍 false、loadedChunks 990、marks 0→0（不强制加载）。截图 `C06_mark_map_edge_client.png` 65407 B 显示 Field map `1/16`、`1 / C06-Inside -10 · 108 · 22` 与 Assign/Remove；最终 border/viewDistance/simulationDistance 恢复、marks 0、`mc.stop` 正常保存退出；客户端日志仅既有 ApricityUI SKILL 路径噪音，无 C06 异常。
- 未满足/缺项（明确保留）：`Markers.add` 为直接公开 API，不经 TeamWire 推送，地图 feedback 区不显示 `out_of_bounds`/`unloaded` 文案；截图聊天叠加 `[C06] Markers.add: outside=out_of_bounds ...` 左缘被遮挡且不是模组 UI 提示；未单独测试原矩阵“超远坐标”（仅测近边界外 x=70.5）；“client 地图不闪烁、不越界绘制”无操作观测/对比截图；未带有效标记做重进一致性验证（首轮重启时 C06-Inside 已过 TTL）。另首轮后台进程 600s 超时，临时 border 被保存，第二轮恢复。C06 仍待测。

## 27. callboat-18 与 callboat-17b/c/d：F04 一次性通知通过（2026-12-15）

> 本节归档 `acceptance-runs/callboat-18/` 并结合 `callboat-17b/17c/17d` 复核 F04；以原矩阵明文为准，不额外要求物理鼠标/OS 键鼠或 <1 s 采样。**F04 满足全部既有期望，记通过**；F06 仍待测；callboat-17 首条 `BG` 协议失败历史保留、不用于通过依据。当时合计 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（B13 前）。

- 合规背景：17b/17c/17d/18 首条 client eval 均为 `AutoJS.background(true)`（`ok:true`、无 error），28641、主音量 0.0；17 首条 `BG` 报错仍在 §20/报告 §24 保留，不删除、不改写。
- 空船成功与移船：17b 合规空船成功，server extra `{call_boat:193252L}`（1200 tick）、同一 boat2 `0021974d-404e-4081-b7e6-9fee6c850444`、船数 2→2、乘客 0、client/server 标记 `entityUuid` 一致；17d 双真实水源池下同一 boat2 从 `(5.47186,106.52071,25.52331)` 实移到 `(-1.5,106.42739,25.5)`（raw 6.9719 格，run-notes 6.992 差异保留），玩家距离 12.993→7.084、船数 2→2、乘客 0、server until 206092（请求 204892，1200 tick）、标记 `entityUuid` 对应 boat2；17d 脚本失败/偏差（首次静音 TypeError、玩家占池心落点、表达式 bug、27 ReferenceError、冷却期无按钮等）全部保留。callboat-18 干地 boat2 置于 `(-9.5,106,20.5)`（四格 Air、下方 Grass、无流体），DOM 点击 Call nearby boat 成功：请求 tick 213669、server extra `{call_boat:214869L}`（1200 tick）、boat2 同 UUID 移到 `(-1.5,106.51,25.5)`、船数 2→2（boat1 远处未变）、乘客 0、标记 `a1a2b964-0731-44fa-be4c-ec1c492d52f8` 的 client/server `entityUuid=0021974d...`（`32/33/34/40`）。
- 载客/无目标不消耗：17c 载客 boat2（Dev 在船 pax=1）请求返回 `no_boat`、三项 cooldown 0、marks `[]`、server extra `{}`/until 0、船数 2、boat2 同 UUID 乘客 1、boat1 乘客 0、无新船/标记，PNG `callboat_occupied_noBoat_client.png`（32713 B）显示 `No empty boat nearby`；17 干地 `no_safe_water` 与历史 boat-05 载客 `no_boat` 均不消耗/不冷却。
- **client 一次性反馈（核 PNG）**：callboat-18 `chat_early.png`（322089 B，854×480）在请求后 173 tick 显示且仅显示一条 HUD 聊天行 `Call nearby boat -2, 106, 25`（坐标对应 boat2 移入的 `(-2,106,25)` 方块）；`chat_mid.png`（325180 B，221 tick）与 `chat_late.png`（326932 B，290 tick）该行已淡出且无重复；程序化聊天队列在 Rhino 不可访问（`getRecentChat` 仅命令历史，`storeState` 字段不可读，反射被阻止），因此以 PNG 作为一次性反馈证据；首次成功聊天因队册打开遮挡（`callboat_success_chat_client.png` 74521 B 只显示冷却 60 s）。服务器无日志对应行，已如实记录。
- 截图/命名：矩阵截图名 `F04_call_empty_boat_client.png` 已由 boat-05 真实截图提供（78249 B）；本轮实际文件 `callboat-18/chat_early.png`、`chat_mid.png`、`chat_late.png`、`callboat_success_chat_client.png`、`callboat-17b/c/d` PNG 均按原名引用，不改名/不伪造。结论：仅调用既有空船不生成新船、空船生效一次、载客不调用、无目标/无安全水不消耗、冷却 1200 tick、client 反馈一次、server 冷却/船 UUID/乘客/船数回读均满足，**F04 记通过**；F06（冷却内重复拒绝、跨维度/离线等）仍待测。

## 28. signal-20 三点同 tick/重发冷却/过期 HUD 归档（2026-12-15）

> 本节只归档 `acceptance-runs/signal-20/` 的原始 JSON、脚本与 PNG；单客户端 `Dev` + 3 只女仆不当作 2 名真实玩家，D01/D02/D03/D07/D08 仅补子场景、均保持 **待测**；C04/C05 等已通过项不变，当时合计 **64 待测 / 2 阻塞 / 1 失败 / 6 通过**（B13 前）。

- 运行与证据：`neoforge-1.21.1`、JDK 21、AutoJS 28641、`New World` 单人；`verifyHotDebug clean build exit 0, 17s`；首条 `AutoJS.background(true)`、主音量 0.0；EULA 未改、正常保存退出。`evidence/` 56 文件（含 `build.log`、`status-menu.json`）、`scripts/` 54 脚本、`run-notes.json`、`signal20_notes.md`、`signal20_summary.json`、`expiry_result.json` 与 3 张 854×480 PNG：`HUD_pulse.png` 161467 B、`HUD_pulse_duplicate.png` 162229 B、`HUD_expired.png` 115148 B。除 `04-pre-state`（未定义 `Integer`，改 Java 后成功）、`09-bind-test`（side=maids 报错，修正重跑）、`52-expired-hud-png`（写图后 `f.size()` 报错，`isError=true`）外，编号 eval 均 ok。
- 队伍与三点：原队伍 badges=7/level3，进入时 Sora/Mira 未加载、仅 Yuki 实体；TeamWire unbind 旧女仆并生成两只真实已驯服 `EntityMaid` TestA `b1945124-ca15-4cde-b6ec-bc300f6a8d63`、TestB `f7e4b330-14ff-41c7-9f8e-cf65ba71e7c0`，TeamWire bind 后 Yuki/TestA/TestB 三只均 entity=true。公开 `Markers.add` 创建 3 个标记 Sig-1 `ec554658-7499-43e2-9acf-a67b31b24e5e` `(-7.5,106,24.5)`、Sig-2 `5669439a-fcb6-4c23-be59-e4a0dad920d5` `(-1.5,106,24.5)`、Sig-3 `652ec5f7-d484-4924-a969-d6a70c8d0f07` `(-7.5,106,30.5)`，均 `ok`、until=252139；分别 assign 给 Yuki/TestA/TestB，server/client signals 各 3 条 status=wait，ready 后三条均 ready（`22–28`）。
- 三点同 tick 与重发冷却：单次 pulse（`29-pulse.json`）后 server `pulseAt=250962`、`syncUntil=251162`、`lastPulse` 三条均 `{id:...,tick:250962}`，client 对应三条 tick 同为 250962，client/server `result=ok/action=pulse`；HUD `#notice` 为 `Pulse sent · 3 points`（`32`、`HUD_pulse.png`）。立即重发（`33`）：client `result=cooldown/action=pulse`、HUD `Support is cooling down`、`pulseAt=250962/syncUntil=251162/lastPulse` 三条 tick 与首次完全一致，server `34-dup-server` 字段一致、未再次执行（`HUD_pulse_duplicate.png`）。
- 第二组过期 HUD 与采样失败：首组 3 点过期前采样失败/未赶上——`37–40` 在 tick 250971–250984 仍是 ready/3 marks（早于 until 252139），`43-check-expiry` 到 254371 时 marks=0、expiredAt=252139、expired=3 但 `notice=""`，HUD 过期通知未被采样到；`40-expired-hud-png` 的 `HUD_expired.png` 后续被新采样覆盖。随即公开 `Markers.add` 创建第二组 3 标记（`84669347...`、`0e99e1c0...`、`576db981...`，until=255580，`46`），assign/ready（未再 pulse）；142 次 poll 后在 255580 捕获：client/server `marks=0`、`expiredAt=255580`、`expired=3`、`expiredId=576db981...`，3 条 signals 均 `lost`（`49/50/51`），client HUD `#notice` 为 `3 waypoints expired`（`50-expired-client`）。最终截图 `52-expired-hud-png` 已写出 `HUD_expired.png`（115148 B，854×480），但**写文件后脚本误写 `f.size()` 报 `TypeError: Cannot find function size`（isError=true）**；PNG 已落盘可用，不将失败 eval 隐去。注：本轮过期组为第二组标记，未覆盖“同组三点 pulse 后自然过期”。
- 其他异常：Sig-3 初建与 Sig-1 距离 4 格被判 `duplicate`，移至 `z=30.5` 后成功；旧标记过期元数据 `expiredAt=248835/expired=1` 曾遗留并保留；`04`/`09` 失败保留/重跑覆盖；全程仅通过命令/网络动作，未写内部状态。
- 矩阵判定：**单人不当作多人**——无 2 名真实玩家、无 P2 确认/同步竞态/取消部分点/版本号与执行次数/伤害事件数为 0；D01（1 点）、D02（2 点）、D03（3 点）、D07（同 tick）、D08（冷却）仅补上述子场景证据，均保持 **待测**。当时统计：**63 待测 / 2 阻塞 / 2 失败 / 6 通过**（通过仍为 A01、B03、A08、F04、C04、C05；失败新增 B13；21e 后见 §30）。

## 29. sneak-21b/21c B13 潜行严格失败与通过项归档（2026-12-15，历史）

> 本节为历史失败记录（21b/21c 原样保留，不改写）：当时只归档 `acceptance-runs/sneak-21b/`、`acceptance-runs/sneak-21c/` 的原始 JSON、脚本与 PNG；当时 **B13 记失败**（客户端 isSilent=false、按约 0.5x 推导速度不符），当时计数 **63 待测 / 2 阻塞 / 2 失败 / 6 通过**。B13 后由 `sneak-21e` 修复静音首次客户端不同步后复验通过，见 §30。

- 运行与证据：`neoforge-1.21.1`、JDK 21、AutoJS 28641 回环、隔离档 `acceptance-roster-15`；21b clean build exit 0 15s（`evidence/build.log`），21c clean build exit 0 17s；均 `status` 先行、首条 client eval `AutoJS.background(true)`、音量回读 0.0；隔离档 y=150 单格走廊、石压力板 `(100,150,112)`、耕地 `(100,149,114)`、命令方块计数；真实 `KeyboardHandler.keyPress/keyRelease` 驱动 GLFW LeftShift/W（非输入字段/非 AutoJS.move）；M3/M4 hold 场外，M1 未编入对照。21b `evidence/` 588 文件（含 `build.log`）、`scripts/` 587 脚本、`B13_sneak_server.json` 295587 B、`B13_sneak_client.png` 109430 B、`B13_sneak_notes.md`；21c `evidence/` 884 文件、`scripts/` 883 脚本、`B13_sneak_server.json` 26161 B、`B13_sneak_client.png` 120477 B、`B13_sneak_relogin_client.png` 126909 B（均 854×480）、`B13_sneak_notes.md`。
- 21b 诊断轮（失败）：重跑前 `/setblock` 将耕地从探索遗留 dirt 恢复 `farmland[moisture=7]`；B 站立基线 M2 全程 normal、过板 `maidOn=3/maidPow=3/hits=38`，速度 4.447 b/s；A 潜行 server M2 `sneak=true` 67/67 但 `active=true`/`ign=true` 仅 2/67、`silent=true`/`CROUCHING` 仅 13/67，client `silent=true` 仅 1/67、`CROUCHING` 10/67，过板 `maidOn=15/maidPow=15/hits=78` 触板，退出后 server/client `sneak=true` 卡住未恢复；`saveWithoutId` 在潜在窗口出现 `Silent:1b` server 11/67、client 1/67（另少量 active=true 时 mixin 移除），**存档污染**；首轮 01–97 诊断及失败样本均保留。notes 判断 `QuietFollow.STATES` 静态 WeakHashMap 在单人同 JVM 网络 id 相等导致 client tick 误取 server 状态并 restore，0.5*0.55 等根本待查。
- 21c 修复重测：分阶段随机刻/刷怪/命令方块输出临时关闭后恢复 3/true/true。**服务端通过项**：S1 静态追赶 63 样本 server `active=true/sneak=true/CROUCHING/isSilent=true/isIgnoringBlockTriggers=true` 63/63，client `pose=CROUCHING/sneak=true` 63/63；压力板潜行 M2 在板上 powered 0/63，A2 走廊 144 样本 server 五项均 144/144，M2 重叠板 24 样本 powered 计 0、`maidOn=21/maidPow=0`，`hits` 仅来自 Dev 本人站板；耕地 moisture 7/5 始终 `farmland`（randomTickSpeed=0 冻结，未变 dirt）；未编入 M1 对照全程非潜行且实际触板 `hits=58`。**恢复/退出/存档通过项**：Shift/W 松开后 server/client 均 `sneak=false/silent=false/STANDING/active=false/ign=false`，稳态速度恢复 5.29 b/s；`saveWithoutId` 均无 `Silent` 63/63 与 144/144；正常 `mc.stop` 后重登：server/client `sneak=false/silent=false/STANDING/active=false/ign=false`、无 Silent、压力板 powered=false、耕地 moisture=5 持久化、gamerules 恢复、正常退出、28641 无监听、options/eula 未变。
- **导致 B13 失败项（严格口径）**：① client `isSilent=false` 63/63（S1）与 144/144（A2），而 server `isSilent=true`，客户端 silent 未同步，存在客户端与服务端状态不一致（21b 还观察到闪烁与 1/67 true、退出卡住）；② 稳态速度 Dev 站立 5.279 b/s、潜行 1.600 b/s，比值 **0.303x**，未达约 0.5x（代码因子约 0.5/0.55），速度不符；③ client `active()` 恒 false（实现仅 ServerLevel）记录为偏差。其他异常：首次 `setup_world()` 双重 ev 报错中止（仅停车/hold 无测试数据）；首轮 S0/S1 Dev 未传送仍有效静态追赶；首轮 A 走廊 Dev 未传送仅 1 样本无效，保留并由 A2 取代。B13 **失败**（功能失败，非环境阻塞），不能因服务端/恢复/存档通过而记通过。


## 30. sneak-21e B13 修复复验通过归档（2026-12-15）

> 本节归档 `acceptance-runs/sneak-21e/`，为修复静音首次客户端不同步后的复验；**B13 依原矩阵原文改记通过**。A-H 全 73 唯一：**63 待测 / 2 阻塞 / 1 失败 / 7 通过**（通过 A01、B03、A08、B13、C04、C05、F04；阻塞 A07、C01；失败 B17）。21b/21c 最早历史失败保留。

- 运行与环境：`neoforge-1.21.1`、JDK 21（temurin-21.0.10）`clean build verifyHotDebug` exit 0 / BUILD SUCCESSFUL（`evidence/build.log`），AutoJS 28641 回环（非专服）；`status` 先行，首条 client eval 严格为 `AutoJS.background(true)`（`002-background`），主音量回读 0.0（`003-mute`），`pauseOnLostFocus=false`；隔离档 `acceptance-roster-15`；证据 340 条 eval 全部 `isError=false/ok=true`，汇总 `B13_sneak_summary.json`，截图 `B13_sneak_client.png`（120086 B）、`B13_sneak_relogin_client.png`（111388 B），均 854×480。
- 141 样本（tick 77077–77277，约 10.02 s，server+client 成对）：server M2 `quietSynced=true` 141/141、`silent=true` 141/141、`pose=CROUCHING` 141/141、`sneak=true` 141/141、`active=true` 141/141、`isIgnoringBlockTriggers=true` 141/141（**active 仅服务端字段，不与客户端 active 混同**）；client M2 `quietSynced=true` 141/141、`silent=true` 141/141、`CROUCHING` 141/141、`sneak=true` 141/141、`mirrored=true` 141/141；M1 对照 server/client `sneak/silent/active/CROUCHING` 0/141。`onMaidSleep` HEAD 对 `quietSynced && !isSleeping()` 取消，cross-tick 141 样本 client `silent` 持续为真。观察项：client `restoreSilent` 内部标记未清零，但 `silent=false/mirrored=false` 且不写存档。
- 压力板/耕地：M2 与压力板体积重叠 21 样本期间 `powered=true` **0/21**、`maidPowMax=0`（全程 `powered=true` 26 样本来自 Dev 经过及延迟，M2 到达时 Dev 已在 z>=116）；M2 与耕地重叠 11 样本，耕地全程 `farmland`（`moisture=5`，未变 dirt）。
- 移速与判定依据：实测潜行/站立速度 1.600/5.279 = **0.303x**，比站立更慢。原矩阵 B13 原文只写“移速降低”，未固定 0.5 数值；此前 21c 按“约 0.5x”推导失败不是矩阵明文。按原文实事求是，移速降低满足，全部既有期望（姿态/静音同步、不触发压力板、不踩坏耕地、移速降低、退出恢复、无半潜行/卡动作）均满足。
- 恢复/存档/重登：释放 W/LeftShift 后 14 轮 settle（后 12 轮稳定）及 prelogout 双端 M2 均 `sneak=false/silent=false/STANDING/quietSynced=false`、server `active=false/ign=false`、client `mirrored=false`，`saveWithoutId` 无 `Silent`；潜行 141 样本中 server `saveWithoutId` 无 `Silent` 0/141，client 141/141 的 `Silent=true` 为内存镜像、不持久化。正常 `mc.stop()` 退出（exit 0，28641 关闭）后重登：双端 M2 `sneak=false/silent=false/STANDING/quietSynced=false/active=false/ign=false/mirrored=false/saveHasSilent=false`，压力板 `powered=false/maidPow=0`，耕地仍 `farmland[moisture=4]`（重登后 randomTickSpeed=3 自然衰减 1 级），gamerules 恢复 `3/true/true`，无持久污染；client 音量 0.0、options/eula 未变；再次正常退出。重登首脚本 Python 解析异常保留，改用 `run_relogin_continue.py` 完成，原 r103 结果保留。

## 31. obstacle-22 B14 障碍恢复通过归档（2026-12-15）

> 本节归档 `acceptance-runs/obstacle-22/`；**B14 依原矩阵原文改记通过**。A-H 全 73 唯一：**61 待测 / 3 阻塞 / 1 失败 / 8 通过**（B07 前历史值；通过 A01、B03、A08、B13、B14、C04、C05、F04；阻塞 A02、A07、C01；失败 B17）。

- 运行与环境：`neoforge-1.21.1`、JDK 21（temurin-21.0.10）`clean build verifyHotDebug --console=plain` exit 0 / `BUILD SUCCESSFUL in 3s`（`evidence/build.log`）；AutoJS 28641 回环（非专服）；`status` 先行（`evidence/000-status-boot.json`），首条 client eval 严格为 `AutoJS.background(true)`（`001-background`，ok、diagnostics background on），主音量回读 0.0（`002-mute`），`pauseOnLostFocus=false`；单人 `New World`（既有队伍 `45ebd6b0...`、badges=7、Yuki `a27f2abf...`），`eula=false` 未改；无源码/文档/EULA 改动（本轮只改验收文档）。
- 证据：`B14_obstacle_recovery.js`、`B14_obstacle_recovery_server.json`、`B14_obstacle_recovery_notes.md`、`B14_obstacle_recovery_client.png`（283587 B，854×480，故障期走廊/2 格高墙/Yuki 与 HUD `Yuki Failed`/`Unable to complete`）、`B14_obstacle_recovery_arrived_client.png`（389111 B，854×480，到达俯视与 HUD `Yuki Arrived`）；`evidence/` 含 `runclient.log`、`_run_summary.json`、252 个 `e*.json`（逐条含 `isError=false/ok=true` 与 `diagnostics` 字段）；`scripts/` 含逐 eval 源码与驱动脚本。
- 场景与前置：游戏内命令铺设 1 宽 `stone_bricks` 走道 `(-6,105,3..19)`、两侧墙、北端封口，2 格高障碍 `(-6,106/107,9)` 封住唯一通路而目标仍在另一侧可见/可命中（建墙后 pick 仍命中 `(-6,105,4) UP`，goal `(-5.5,106,4.5)`）；正常可达先验证去 B 与回 A 均 `hold/arrived`。
- 障碍 15 秒无进展判失败：下 `go` 受理 tick 271283，server 逐 tick 采样 132 条 tick 271284–271580（跨 296 tick，client 配对 44 条），状态 `moving→go→failed`，failed 于 tick 271580（**300 tick 连续无进展到期判失败**），server `order=hold/status=failed`，client 收到 `failed` comm（seq 15、priority 3）与 HUD 失败态；`nav.isStuck=false`/`nav.isDone=true` 原样保留，**原矩阵未要求 `nav.isStuck=true`，不以该内部标志增设前提**。
- 不穿墙/瞬移与无抖动：Yuki 从 `z=10.8917` 仅移动到墙前 `z=10.462`（`minZ=10.462`、`maxZ=11.1`），全程未进入墙格或穿越另一侧；132/132 样本墙格保持 `stone_bricks`；最大位移 0.1542 格/tick，无瞬移、无往返抖动；failed 后停止，无自动重试循环（单次 go 尝试受上限终止，修复前不重复发令）。
- 拆墙重发到达与恢复：拆墙 `setblock -6 106/107 9 air` 后以同一命中重新下 `go`，Yuki 从 `(-5.4398,106,10.462)` 到 `(-5.5024,106,5.9357)`（z 变化 -4.5263），`order=hold/status=arrived`，距 goal 1.4357≤2，client 新增 `arrived` comm（seq 17、priority 2）；badges 保持 7（已达上限）。清路并按快照恢复原方块（`evidence/e250-092-restore-verify.json` 逐格一致），Dev 复位，`mc.stop()` 正常保存且 runClient exit 0、28641 关闭。
- 初次失败探针区分：首轮脚本在 pick 前因 Rhino 下 `teleportTo` 5 参重载不存在而中止，改用游戏 `tp` 命令并还原地块后重跑完整流程；该中止仅作为脚本失败探针保留，**不用于行为判定**，正式验收证据为第二轮完整流程与全部 eval JSON。
- 计数：B14 由待测改 **通过**；B17 仍失败；A07/C01 阻塞；其余 61 项待测；A-H 全 73 唯一：**61 待测 / 3 阻塞 / 1 失败 / 8 通过**。


## 20b. regroup-24b：B07 修复后实机复验（2026-12-16，历史，已被 §32 取代）

- 环境：`neoforge-1.21.1`、JDK21、AutoJS1.0.2 + Rhino、`127.0.0.1:28641`，EULA未改、未启动专服。新隔离世界 `acceptance-regroup-24b`；单人玩家 Dev 为队长。三只真实 EntityMaid NoAI=false、tame=true、owner=Dev，正常bind入队。
- 测试协议：`status` 后第一条client eval为 `AutoJS.background(true)`，主音量0。走 G 轮盘 `regroup`，选择以合成 `screen.mouseMoved` 回调完成（不是OS鼠标），触发由真实G键事件；每约10tick服务端采样 UUID/坐标/order/status/AABB。
- 达到与跟随：三只起始距Dev 22.96/24.49/24.53格；均向Dev移动，曾到达≤2格（最小0.4171/0.8928/1.7783）；到达清除regroup锚点并进入follow。Dev随后自然步行约22.5格，三只位移22.665–23.277格且仍follow，证明到达后回归主人跟随，而非留在集合点。
- 失败条件：过渡采样 tick 280223 中 Yuki/Mira 的 AABB 短暂重叠一次；采样没有捕获三只在同一帧均≤2格的快照。B07原期望要求到达围绕队长且不重叠、无堆叠/推挤；不能以最后稳定期不重叠或follow成功抵消已观察到的重叠，故按“无部分通过”原则 **B07 记失败**。需调整集合槽位/进入follow节奏后重测。
- 其余：唯一是真实玩家Dev（players=1）；无多人验收。第一轮潜行脚本误按W约17秒，Dev走入洞穴，但女仆实际跟随、最终结构无关，所有脚本失败探针保留。无伤害、墙体或世界破坏问题被确认。
- 证据：`acceptance-runs/regroup-24b/`（`B07_assemble_client.png`、`B07_assemble_wheel.png`、`B07_assemble_after_c_client.png`、`B07_assemble_server.json`、`B07_assemble_notes.md`、`evidence/`原始JSON、`scripts/`）。正常退出存档，端口关闭，游戏设置恢复。
- 本节为历史失败记录；B07 后由 `regroup-38b` 新独立世界（同款检查、AABB 0 重叠）复验通过，见 §32。当前矩阵：A-H 73 唯一，9 通过、60 待测、3 阻塞（A02/A07/C01）、1 失败（B17）。

## 32. regroup-38b：B07 集合通过归档（2026-12-16）

> 本节归档 `acceptance-runs/regroup-38b/`；B07 依原矩阵（前置“地形可达”）改记 **通过**。旧 `regroup-24`（NoAI/修复前）、`regroup-38`（旧存档、过渡期重叠）及此前失败记录保留为历史，不用于当前通过。A-H 全 73 唯一：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**（通过 A01、B03、A08、B07、B13、B14、C04、C05、F04；阻塞 A02、A07、C01；失败 B17）。

- 运行与环境：`neoforge-1.21.1`、JDK 21（temurin-21.0.10），`clean build verifyHotDebug` exit 0 / `BUILD SUCCESSFUL in 4s`、41 tests / 0 failures（`evidence/build.log`；计数见 `build/test-results/test`）；AutoJS 28641 回环（非专服）；`status` 先行，首条 client eval 严格 `AutoJS.background(true)`，主音量回读 0.0、`pauseOnLostFocus=false`；`eula=false` 未改；唯一真人玩家 Dev（`players=1`）。
- 隔离世界与女仆：新建 `acceptance-regroup-38b`（seed 20261215、Survival/NORMAL、allowCommands），初始 `teams=[]`/`maids=0`；3 只真实 `EntityMaid` Yuki `c5ee0495...`、Mira `9f6cd70f...`、Sora `487bcb87...` 均 `NoAI=false`/tame/owner=Dev/alive；正常 `TeamWire` create `acc05a6a...`（fan）并 bind，server 回读 3 只；未改其他存档。
- 场地与输入：因出生点无 30+ 格天然直线通道，在**该新世界内**用 `fill` 铺 stone 通道（世界布置，不是源码/内部状态伪造）；真实 GLFW W 键从 `x=-129.794` 走到 `-94.632`（35.16 格、y 恒 69），三只 hold 在 43.701/45.743/45.416 格；真实 G 键开轮盘，用**合成 `screen.mouseMoved` 回调（非 OS 物理光标）**指向下方 regroup 扇区，release 后 `result=ok/action=regroup/seq=7`，`B07_assemble_wheel.png`（143923 B）显示 Regroup 高亮/`Team / 3`。
- 收拢与 AABB：353 次 server 采样连续覆盖 tick 6509–6645 全部 137 tick（最大间隔 1，无缺口）；三只按公开 fan 槽位（`distinctGoals=3`）收拢，Yuki tick 6615、Mira/Sora tick 6620 转 follow，首个 follow 帧槽位距离 1.70/1.159/1.148（≤2）；353 采样两两 3D AABB 重叠 **0 次**，最小中心距 **2.040 格**，未观察到推挤、y 恒 69 无掉落。
- arrived 去重：server `Comms.describe` 在 89 个采样只有一条 arrived（`seq=6`、`until=6715`、priority=2），每样本最多 1 行；client 在 100 tick 窗口后（now=6890）读 `comm=[]`，**到达瞬间 client 原始消息未取得**，作为缺口保留（B07 不要求 comm 去重）。
- 继续跟随：再真实 W 走 10.789 格（`-94.63→-83.37`），267 次 server 采样覆盖 tick 7338–7412 全部 75 tick（无缺口），三只全程 follow/follow，AABB 重叠 0、最小中心距 2.668，最终相对 leader `(-4.225,+0.076)`/`(-6.145,-1.924)`/`(-6.243,+2.076)` 对应槽位 `(-3,0)`/`(-5,-2)`/`(-5,+2)`，左右分开未堆叠。
- 退出与脚本：`mc.stop()` 正常（`EXIT=0`、28641 关闭、`All chunks are saved`）；`options`/`eula` 未变。探针失败保留：`006-terrain-scan`（Heightmap 在 Rhino 不可访问）、`025-wheel-screen`（`getClass()` 不支持），随后 `007`/`025b` 成功；732 条 eval 均含 `isError/ok/diagnostics`。
- 证据与限制：`B07_assemble.js`（1231777 B）、`B07_assemble_server.json`、`B07_assemble_notes.md`、`B07_assemble_wheel.png`、`B07_assemble_client.png`（176203 B，HUD 三只 Follow）；矩阵名 `B07_command_assemble_client.png` 本轮实际为 `B07_assemble_client.png`，按原名引用。限制：单人/单客户端/集成服务器、平坦可达通道、不可达分支未构造；测试通道为世界内布置；client 到达瞬间 comm 未采样；旧 `regroup-24`/`regroup-38`（tick 280223 一次过渡 AABB 重叠）仅历史。`B07_assemble_notes.md` 原文保守写明“不宣称整项 B07 通过”（不可达分支与推挤/伤害未单独测量）；本归档按前置“地形可达”与维护者判定记通过，上述限制如实保留。
- 计数：B07 改 **通过**；B17 仍失败；A02/A07/C01 阻塞；其余 60 项待测；A-H 全 73 唯一：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**。

## 33. regroup-40：B07 不可达超时恢复归档（2026-12-16）

> 本节归档 `acceptance-runs/regroup-40/`，补齐 §32（`regroup-38b`）未构造的 B07 分支——不可达者失败并保留原状态、无穿墙/传送/掉落。**B07 保持通过**，证据由 38b（收拢/槽位/不重叠/继续跟随）与 40（超时恢复 hold/墙体完好/拆墙后到达）共同构成，两轮均基于修复后代码、均非多人。A-H 全 73 唯一：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**（通过 A01、B03、A08、B07、B13、B14、C04、C05、F04；阻塞 A02、A07、C01；失败 B17）。

- 环境与协议：`neoforge-1.21.1`、JDK 21（temurin-21.0.10）、Gradle 8.14.4；本轮未重新构建，启动前 `Orders.class`（16:01）新于 `Orders.java`（15:57），即最新 Orders 快照修复的 clean build 产物，未改源码。单人 `runClient` + 集成服务器（非专服）；AutoJS 28641 回环、`status` 先行、首条 client eval 为 `AutoJS.background(true)`、主音量回读 0.0、`pauseOnLostFocus=false`、`eula=false` 未改、退出前未 `background(false)`。首次 `003-mute` 因 Rhino `OptionInstance.set(number)` 无匹配重载失败（探针保留），改 `Double.valueOf(0.0)` 的 `003b` 成功。
- 隔离世界与女仆：新建 `acceptance-regroup-40`（seed 20261215、Survival/NORMAL、allowCommands），初始 `teams=[]`/`maids=0`；一只真实 `EntityMaid` Yuki `6a5fe9f2...`，`NoAI=false`、tame、owner=Dev、alive；正常 `TeamWire` create `72ec0aa6...`（fan）+ bind，server 回读 1 只 group=dawn。世界内 `fill` 铺平平台、`tp` Dev 就位（世界内容布置，未用 Entity/脚本伪造位置或 NBT）。
- 墙与失败阶段：`hold all` 锚点 `(-125.396,68,83.514)`（hold/arrived/guard=false/badges=0）；以锚点脚下方块为中心建封闭 3x3 内部、2 格高 `stone_bricks` 墙（16 根立柱×y=68/69=32 格，`052`，`054` 回读 16 格全部 `stone_bricks`）。Dev 在墙外 `(-121.5,68,83.5)`、距墙 2 格，墙外下 `regroup`（tick≈3927）。127 次 server 采样覆盖 tick 3928–4267（10-tick 边界齐全、最大采样间隔 3 tick）：女仆最远到墙内面 `x=-124.3`（`last_regroup_pos=(-124.35,68,83.87)`，距锚点 1.105），`y` 恒 68、`inWallCell=false`、墙格 127/127 保持 `stone_bricks`，`nav.stuck` 全程 false → **未穿墙、未传送、未跌落**。
- 超时恢复与通知：首帧 regroup tick 3928、末帧 4234，**tick 4237 首次 `order=hold`**（约 309 tick，≈300 tick 停滞判定），恢复 hold 快照 `order=hold/status=arrived`（`failRegroup` 直接 restorePrevious，无瞬态 `failed` order）、`guard=false`、位置 `(-124.596,68,83.798)` 距原锚点 **0.849 格**（≤2 容差）；`badges` 全程 0（不 award）；client `TeamWire.state()` 仅一条 `failed`（seq 10、priority 3、until 4335），未重复。
- 拆墙重发：`fill` 恢复 32 格 air（`058`/`059` 回读全 air）后同位置再 `regroup`，tick 4296 转 `follow`，最终 `(-118.543,69,83.504)`、距 leader 2.96 格（fan 单槽 back=3 → x=-118.5；y=69 为平台外自然地面，非跌落），client 新增 `arrived`(seq 12)/`confirm`(seq 11)，`badges` 仍 0。
- 截图与限制：`B07_regroup40_client.png`（418529 B，854×480，HUD `Yuki Follow`）摄于清理前，画面残留的 `stone_bricks` 是第一轮探针（环心 -134）遗留的 x=-131 东侧墙，**不是本轮 pen**（x=-126 已在 058 移除），残留随后由 `065` 清除、`066` 全区域 `nonAir=0`。限制：单人单女仆、集成服务器；服务端 Snapshot 无 `goal`/`anchor`/`comm` 字段，锚点以 hold+坐标（0.849 格）间接验证、通知用 client comm 回读，未反射读私有字段；平台铺设保留在隔离世界内（墙格已恢复 air）。首轮探针错误（003 音量重载、019 语法、033 环心取错且无瞬态 failed order）原样保留，不参与判定，正式数据为 `phase2.py`（050–069）。
- 证据与计数：`B07_regroup40.js`（350 eval 合并，1006281 B）、`B07_regroup40_server.json`、`B07_regroup40_notes.md`、`B07_regroup40_client.png`；`evidence/` 350 条 eval JSON（含 `isError`/`ok`/`diagnostics`）+ 采样/汇总 JSON 与 `runclient.log`、`driver.out`；`scripts/` 含 `driver.py`/`phase.py`（探针）与 `phase2.py`（正式）。`mc.stop()` 正常退出（`EXIT=0`、28641 无 LISTEN），options/eula 未变。B07 通过；B17 仍失败；A02/A07/C01 阻塞；其余 60 项待测；A-H 全 73 唯一：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**。

## 34. signal-22：部分确认点同步（1/2 ready）部分证据归档（2026-12-16）

> 本节归档 `acceptance-runs/signal-22/`。单人 `New World` 中 2 个同步槽仅 A 确认、B 未确认时执行 `pulse`，逐项记录已确认点独立触发、未确认点跳过、冷却与无槽拒绝，以及徽记已满级无法证明增量、单人局限。**本节不改变任何矩阵状态**：前置要求 2 名真实玩家的 D01/D02/D03/D07 与仍缺冷却结束/重进的 D08 保持待测，A02/A07/C01 仍阻塞；A-H 全 73 唯一：**60 待测 / 3 阻塞 / 1 失败 / 9 通过**。

- 环境与协议：`neoforge-1.21.1`、JDK 21（temurin-21.0.10）、Gradle 8.14.4；仅执行 `./gradlew verifyHotDebug --console=plain`（exit 0、`BUILD SUCCESSFUL in 929ms`，解析 AutoJS 1.0.2 / Rhino 2101.2.7-build.81，`evidence/build.log`），**未重新构建、未改源码/文档/UI**。单人 `runClient` + 集成服务器（非专服）；AutoJS 绑定 `127.0.0.1:28641`（`enabled=true, bindAddress=127.0.0.1, port=28641`），`/health` 200；16:39:52 启动、16:42:35 退出（`runclient.log` `BUILD SUCCESSFUL in 2m 53s`、`All dimensions are saved`）；`eula.txt` 始终 `false`；`status` 先行（`001`），首条 client eval 严格为 `AutoJS.background(true)`（`002`），静音回读 `before=0.0/after=0.0/pauseOnLostFocus=false`（`003`），退出前未 `background(false)`。
- 世界与队伍（既有 `New World`，未新建世界、未动其他存档）：server `Snapshot.build` 回读 team `45ebd6b0-b1af-4b32-a208-9b0c7cb89c05`、leader=Dev、`badges=7`、`formation=row`、`marks=0`（`010-server-initial`）；3 只真实 `EntityMaid` Yuki `a27f2abf-8aec-4ed1-a3a0-50229082c46c`、Mira `ab66c734-75f7-41d1-85b4-caba005d6f60`、Sora `fa518352-873f-46e7-8489-3574ab7e14ac`，均 `NoAI=false`、`tame=true`、`owner=Dev`、同维度存活。**单人 Dev + 女仆自愿参与**：`players=1`，无第二玩家、无脚本/NPC 假玩家，不是真人 P2 协作。
- 标记与槽位：公开 `Markers.add(player, Vec3, "place", name)` 在 Dev 前方平地创建 `Sig-22-A` `04ab89ee-89e7-490b-b7b2-b675173677fa` `(-2.5,97,-26.5)` 与 `Sig-22-B` `02667859-f751-4027-888f-2cb1cd041a92` `(1.5,97,-21.5)`，间距 6.32 格（>4 格去重阈值），`until=288201`、`state=active`（`021`/`022`）；经正常 `TeamWire.send("assign", UUID, "")` 分配 A→Yuki、B→Mira（均 `wait`），仅对 A 发 `ready`（server `035`/client `036`：A=`ready`、B=`wait`，未 ready B）；触发为 leader 客户端 `TeamWire.send("pulse", null, "")` 的正常网络路径，未直写 `Signals`/NBT。
- 已确认 A 独立触发：server `Signals.describe`（`050`）`pulseAt=287085`、`syncUntil=287285`（=pulseAt+200）、`lastPulse` **仅 1 条** `{id: Sig-22-A, tick: 287085}`（tick 严格等于 `pulseAt`），B 不在 `lastPulse`；`signals` 仍 A=ready/B=wait（B 无会话记录）。client `TeamWire.state()`（`051`）`result=ok`、`action=pulse`、同一 `pulseAt/syncUntil/lastPulse`，HUD `Pulse sent · 1 point`（`B22_signal_client.png` 313259 B）。
- 未确认 B 跳过：B 既不阻塞已确认点，也不进入 `lastPulse`、不参与同步执行；客户端无 B 槽的 ready/触发提示。
- 粒子辅助（不作主证据）：pulse 后 3 帧截图（`B22_pulse_flash_1/2.png`）仅出现**一个**大尺寸 FLASH 精灵，`flash_3`/`signal_client` 时已消散；`mc.particleEngine.countParticles()` 287084=80、287089=83、287091=80、287093=81（`040`/`043`/`045`/`047`）。两标记 HUD 钉为 `6m`（A）/`11m`（B），差异图亮区位置更符合 A；因精灵大且部分被地形遮挡，**归属以 server `lastPulse`（仅 A）+ 粒子只对 ready 槽发送的实现路径为主，截图为辅**，未读任何私有字段。
- 徽记：成功前后 server/client `badges` 均 **7**（`035`/`050`/`051`），冷却与 `not_ready` 两次失败后仍 7。`Roster.award(player, 4)` 在 bit 4 已置位时是幂等 no-op，**本轮无法证明徽记增量**（也未伪造为 award 成功）；只能确认成功与失败路径均未改变徽记。
- 冷却拒绝：成功 pulse 后 tick 287146 再次 `pulse`（`060`），仍在 `syncUntil=287285` 内：client（`062`）`result=cooldown`、`action=pulse`、HUD `Support is cooling down`（`B22_duplicate_cooldown.png`）；server（`061`）`pulseAt/syncUntil/lastPulse` 与成功时完全一致（未追加、未重写），`signals` 仍 A=ready/B=wait（**拒绝不消耗准备点**），`badges=7`。
- 无槽（zero-ready）拒绝：leader `cancel`（`070`）后 server `signals=[]`，`pulseAt/syncUntil/lastPulse` 保留（`071`）；待 tick 287307 越过 `syncUntil` 后再 `pulse`（`080`）：server（`081`）数据不变、未新开冷却、未清历史，`badges=7`；client（`082`）`result=not_ready`、HUD `Waiting for confirmation`（`B22_none_ready.png`）。
- 退出、残留与探针：`099-status-before-stop` 后 `mc.stop()`（`100`），28641 无 LISTEN；`options.txt` 仍 `0.0`/`false`，`eula.txt` 仍 `false`，仅 `New World` 本次正常保存（其他存档 mtime 未变）；世界残留两个临时标记（TTL 288201）会在下次进入后自然过期，Dev 未移动、朝向被设为面向标记。探针原样保留：`005-poll-world-00/01` 为世界加载中 server side 未注册时的 `isError=true` 轮询；首轮 `phase.py` 因选点扫描过窄返回 `NO_GROUND` 中止（未写世界），改网格扫描 144 个候选点后重跑。单人集成服务器与客户端共用帧缓冲、无独立服务端截图接口，按 §1.4 服务端权威证据以 JSON 保存、客户端以 PNG 保存，未伪造服务端截图。`051` 等 JSON 中 HUD 的间隔点 `·` 在 MCP 文本返回里成为替换字符属编码问题，截图文本 `Pulse sent · 1 point` 为准。
- 判定与未覆盖：已确认 slot 独立同 tick 触发一次、未确认 slot 跳过且不阻塞、冷却内拒绝不改状态且不消耗 ready、无 ready 时 `not_ready` 不新开冷却——这些为 D01/D02/D03/D07/D08 的**单人部分证据**，不构成通过；D03 的 3 点乱序、D04/D05 的成员级丢失/逐个取消与重新发起、D06 超时、D08 的冷却结束后成功执行与重进剩余冷却均未覆盖；所有前置要求 2 名真实玩家的项仍待测，计数维持 **60 待测 / 3 阻塞 / 1 失败 / 9 通过**。
- 文件：`B22_signal22.js`（49 条 eval 原文合并，45992 B）、`B22_signal22_server.json`（18808 B，initial/prePulse/pulse/duplicate/cancelled/noneReady/final 双端回读）、`B22_signal22_notes.md`；PNG（均 854×480）：`B22_signal_client.png` 313259 B、`B22_pulse_flash_1/2.png` 308559/312416 B、`B22_pulse_flash_3.png` 313259 B、`B22_pre_pulse.png` 315030 B、`B22_pre_pulse_ready.png` 314870 B、`B22_duplicate_cooldown.png` 313352 B、`B22_none_ready.png` 313516 B；`evidence/` 55 个 JSON（逐 eval 含 `isError/ok/diagnostics`、`assertions.json`）与 `build.log`、`runclient.log`；`scripts/` 49 个 `.js` 与 `mcp_util.py`、`phase.py`。

## 35. boat-41：B17 上下船/原版销毁通过归档与 boat-07 复核（2026-12-17）

> 本节归档 `acceptance-runs/boat-41/` 并复核 `acceptance-runs/boat-07/`。**按原矩阵 B17 改记通过**（期望：上船后成为乘客并随船移动；下船到安全岸点；不复制、不消失；船被破坏时安全退出），原 boat-06 的“存档已有乘客重登后落水”失败记录保留为历史，不删除；B18 仅补证据、保持待测（补位非不同成员、无独立拒绝提示）。A-H 全 73 唯一：**60 待测 / 3 阻塞 / 0 失败 / 10 通过**（通过 A01、B03、A08、B07、B13、B14、B17、C04、C05、F04；阻塞 A02、A07、C01）。

- 构建与环境：`neoforge-1.21.1`、JDK 21（temurin-21.0.10，Gradle 8.14.4）；`./gradlew clean build verifyHotDebug --console=plain` **BUILD SUCCESSFUL in 57s**、exit 0（`evidence/build.log`）；`evidence/build_info.json`：jar `build/libs/Tactical Team-neoforge-1.21.1-1.0.0-SNAPSHOT.jar` **215141 B**、SHA-256 `3ca41b791d64931235b17a49858adebf4d4f276efdf79bf6f6e14e6fe7cacca0`、**41 tests / 0 failures / 0 errors / 0 skipped**；sources jar 87416 B。单人 `runClient` + 集成服务器（非专服）；AutoJS 28641 回环、`status` 先行、首条 client eval 为 `AutoJS.background(true)`、静音 `0.0`/`pauseOnLostFocus=false`（`001`–`003`）；`eula=false` 未改、未调用 `background(false)`。
- 世界与布置：复用本人隔离世界 `acceptance-regroup-38b`（未动 `New World`、`acceptance-roster-15`、`acceptance-regroup-24`、`acceptance-regroup-40`），队伍 `acc05a6a...`，3 只真实女仆 Yuki `c5ee0495...`、Mira `9f6cd70f...`、Sora `487bcb87...` 均 `NoAI=false`、owner=Dev、hp=20，初始船数 0。临时在石质通道挖 49 格 1 深浅水池（`x=-92..-86,z=80..86,y=68` 水源、池底 y67 石头、y69 空气，`007` 49/49 回读），邻接干岸石面；测试期临时 PEACEFUL 与饱和效果，结束 `075-cleanup-restore` 恢复池为原始 lane（y66/67/69 air、y68 stone，清理后池附近水域 0）、难度 NORMAL、清效果。
- 测试船与输入：正式船 `a61666c2-1397-4109-b05e-44510df6e012`（Oak Boat），`AutoJS.summon` 落于水面 `(-86.5,68.523,83.5)`，`underWater=false`、水源、损坏 0；玩家操作均为真实 GLFW 键（W 驾船/行走、LeftShift 下船、W+Space 跳出浅水）与对精确船 UUID 的原版 `gameMode.interact`/`attack`，未直写骑乘、女仆坐标或 NBT。
- 上船与行驶：Dev 干岸 `gameMode.interact` 返回 `SUCCESS`（`034`）；tick 22285 船乘客 `[Dev,Yuki]`（Yuki 自动登船），Yuki `follow/aboard`、Mira/Sora `wait_seat`；真实 W 驾驶 `x=-86.724→-90.772`（**4.048 格**），乘客 `[Dev,Yuki]`、Yuki `aboard` 随动（`_drive_polls.json`、`039`/`041`）。
- 玩家下船：真实 LeftShift 后 poll0（tick 23133）Dev `vehicle=null`、船乘客 `[]`；Yuki `follow/disembark`、`vehicle=null`，位于 `(-92.343,69,83.5)` block(-93,69,83)，feet/head 空气、feetFluid/headFluid=false、ground Stone 实心、noCollision=true、hp=20（`043`）；随后因 Dev 面朝池边 follow 目标在池内，tick 23157 Yuki 到 `(-91.513,69.086,83.5)`（ground Water、noCollision=false、hp=20），无伤害/未死亡（`044`）。再登船 `SUCCESS`（`047`），tick 25047 恢复 `[Dev,Yuki]`、Yuki `aboard`、Mira/Sora `wait_seat`（`049`/`050`）。
- 原版船销毁与安全退出：对精确船 UUID 作 3 批共 18 次 `gameMode.attack`，tick 27611 船实体消失、全图 `boatCount=0`（`059`/`060`）。**销毁后首帧**（`058`/`_destroy_sequence2.json`）：Yuki `vehicle=null`，位于 `(-92.5,69,83.5)` block(-93,69,83)，feetAir/headAir=true、feetFluid/headFluid=false、ground Stone 实心、noCollision=true、hp=20——`onBoatLeaveLevel` 安全岸点传送生效；同帧快照 status 仍为旧值 `aboard`，后续 tick 转 `follow`。同帧 Dev 落水 `(-91.513,68.523,83.5)`（feetFluid=true），follow 随后把 Yuki 拉入浅水（`posts` 末条 tick 27648 两者均在水中，无伤害）；Dev 用真实 W+Space 跳到 `(-92.338,69.096)` 干岸并转向东侧，使队形槽位落在西侧干岸。
- 最终回读（tick 31059，`076-final-server-state`/`077-final-hud`）：Dev `(-92.585,69,84.22)` feetFluid=false、ground Stone；Yuki `(-95.54,69,84.593)`、Mira `(-98,69,82.68)`、Sora `(-96.33,69,86.56)`，三只均 `follow/follow`、`vehicle=null`、hp=20、alive=true、`NoAI=false`、feet/head 无流体、ground Stone 实心、noCollision=true、onGround=true；世界女仆实体 3、`duplicateMaidUUIDs=[]`、船数 0。
- 截图说明：`B17_boat_board_client.png`（224815 B）、`B17_boat_refill_client.png`（222141 B）、`B17_boat_dismount_client.png`（130818 B，含清理命令聊天行）均 854×480，**实际只展示第一人称世界视角**（标记钉/原版 `Press Left Shift to Dismount` 提示等），画面中无清晰船上女仆或小队状态面板；`aboard`/`wait_seat`/`follow` 的 HUD 证据来自 JSON 快照回读（`036-full-hud-snapshot`、`050-refill-hud`、`077-final-hud`），不把 HUD 快照说成截图面板。
- boat-07 复核：原存档首次打开并非 Dev+Sora 同船（`originalSaveMismatch`），另行正常上船形成同船存档、正常 `mc.stop()` 重启重登后保持 `[Dev,Sora]` 同乘，Shift（客户端输入字段路径）离船后 Sora 立即及 10 秒后均在干岸草地（feetFluid=false、ground Grass Block），支持“新登船后重登可安全下岸”；boat-06 的存档已有乘客缺 `Movement lease.autoVehicle` 落水记录保留为历史。
- B18 补充（保持待测）：满座 `[Dev,Yuki]` 时 Mira/Sora server 与 client 状态均 `wait_seat`、`vehicle=null`、hp=20，未消失/传送/叠座（`_board2_polls.json`、`036`）；空位出现后由同一只 Yuki 自动补位 `[Dev,Yuki]`（tick 25047），最终三只 follow/follow。未覆盖不同候补女仆的单座替换，未捕获独立满座拒绝 UI 文案/提示（`explicitNoticeCaptured=false`），故 B18 仍待测。
- 异常与探针（原样保留）：`013` 用 `minecraft:oak_boat` 无实体类型、`013b` Boat 无 `getHealth`（船已生成，旧测试船 `fab8f869...` 因生成在水层内 UNDER_WATER 且池水侧漏后坠至 y62.5，setup 时仅对该测试船 `/kill` 移除）、`066` Rhino 无 `Map.put`（`066b` 改用普通对象去重成功）；等待期间 Dev 被僵尸击杀（`00:07:33`），经原版 PERFORM_RESPAWN 复活并 `/tp` 回测试岸，未操作其他实体；后台 runClient shell 触发 600s 工具超时但进程存活，最终 `mc.stop()` 正常保存（`All chunks are saved`、`BUILD SUCCESSFUL in 20m 6s`、28641 关闭，日志无 `EXIT=` 行未伪造）；`evidence/` 335 JSON（321 条 eval 全含 raw/`isError`/`ok`/`diagnostics`，3 条探针失败已列）与 `build.log`、`build_info.json`、`runclient.log`；`scripts/` 321 个 `.js` 与 `mcp_util.py`、`make_summary.py`。
- 计数：B17 由 **失败** 改 **通过**；B18 保持待测；A02/A07/C01 仍阻塞；其余 60 项待测；A-H 全 73 唯一：**60 待测 / 3 阻塞 / 0 失败 / 10 通过**。

## 36. boat-42b：B18 满座单候补/队册解绑自动补乘通过归档（2026-12-17）

> 本节归档 `acceptance-runs/boat-42b/`（报告 §42，矩阵 B17 历史归档 §35 保留）。**按原矩阵 B18 改记通过**（满座拒绝、M1 留岸边不消失/不传送/不叠座、出现空位后可正常上船、提示明确）；boat-05/06/07 的抢座、SUCCESS 假象与重登落水等早期异常原样保留为历史，不删不改事实。A-H 全 73 唯一：**59 待测 / 3 阻塞 / 0 失败 / 11 通过**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、F04；阻塞 A02、A07、C01）。

- 构建与环境：`neoforge-1.21.1`、JDK 21（temurin-21.0.10，Gradle 8.14.4）；`./gradlew clean build verifyHotDebug --console=plain` 成功 exit 0（`evidence/build.log`），`evidence/build_info.json`：jar 215515 B、SHA-256 `887100133f6ae5810119a35ac772621ad694d791566e743e30371e93fce8f25d`、41 tests / 0 failures / 0 errors / 0 skipped；单人 `runClient` + 集成服务器（非专服），AutoJS 1.0.2 绑定 `127.0.0.1:28641` 回环，`status` 先行、首条 client eval 为 `AutoJS.background(true)`、静音 0.0/`pauseOnLostFocus=false`，`eula=false` 未改，退出 `EXIT=0`、28641 关闭。
- 世界与前置：隔离世界 `acceptance-regroup-38b`，队伍 `acc05a6a-...`，3 只真实 `NoAI=false` 女仆 Yuki/Mira/Sora；对 Mira 发 `hold` 使其在干岸石面 `arrived`、不参与 `wait_seat`，故候补仅 Sora 一只；M1=Sora 开船前与满座时均在干岸石面（feet/head 无流体、ground Stone 实心、onGround），测试船 `695464fe-...`（Oak Boat）池面生成无乘客、`gameMode.interact` 返回 `SUCCESS`。
- 满座阶段：采样 `_full_polls.json` 18 次（tick 44127–44174），tick 44132 起乘客 `[Dev,Yuki]`、`hasFreeSeat=false`、`passengerCount=2`；Sora `follow/wait_seat`、`vehicle=null`、干岸石面 `(-85.124,69,82.445)`、hp=20，16 个 wait_seat 采样最大单次位移 0.2014 格，无传送/叠座、未入水；Mira `hold/arrived` 干岸不计数。HUD `#notice` 截图 `B18_boat_full_client.png`（159519 B）人工确认显示 `Boat full · 1 waiting`，行 `Yuki On board / Sora Waiting for seat / Mira Arrived`、`1P / 3M`。
- 解绑与自动补乘：真实 H 队册、AUI DOM 对原乘客 Yuki 点击 `Unbind` 并确认（未写骑乘/位置）；`027` tick 45234 玩家仍为同一船 UUID、`hasFreeSeat=true`、乘客 `[Dev]`，Yuki 自动落到干岸 `(-82.5,69,82.5)` 石面；Sora `to_boat` 干岸；`_refill_polls.json` 10 次（tick 45247–45272）船乘客 `[Dev,Sora]`（同一 M1 UUID 自动补乘，产品自动补位无需另发独立上船指令）、`hasFreeSeat=false`、Sora `follow/aboard`；`031` DOM `#notice=""`，截图 `B18_boat_full_refill_client.png`（156860 B）人工确认无 `Boat full` 提示，行 `Sora On board / Mira Arrived`、`1P / 2M`。
- 船容量：原版 `BoatAccess` 源码 Oak Boat 二座、ChestBoat 一座，与运行时两人满座 `hasFreeSeat=false@2` 一致。
- 现场恢复与历史：正常 LeftShift 离船后出现过空船自动收留未编成 Yuki 的中间异常；经原版攻击销毁测试船、队册重新 Bind Yuki、`regroup all` 清理，最终原 3 成员干岸 `follow/follow`、hp=20、`vehicle=null`、无流体、世界女仆 3 无重复、船 0、池区与游戏规则恢复初始、其他存档未动。`boat-05/06/07` 早期异常保留为历史。
- 未覆盖：不同候补女仆交替、第二真实玩家、航行位移（矩阵 B18 不要求航行）；AUI DOM 中点编码替换以人工确认截图为准确认；仍为单人集成服务器验证。
- 计数：B18 记 **通过**；A02/A07/C01 仍阻塞；其余 59 项待测；A-H 全 73 唯一：**59 待测 / 3 阻塞 / 0 失败 / 11 通过**。

## 37. b04-25：B04 新女仆继承默认分组单人验证归档（2026-12-17，记阻塞）

> 本节归档 `acceptance-runs/b04-25/`（报告 §43）。B04 原前置明确要求 P2 有一只在线、同维度、距 P2 8 格内、已驯服但未编入的女仆 M4；b04-25 仅单客户端 Dev，不能替代真实第二玩家 P2，故 **B04 记阻塞（缺真实第二玩家）**，单人验证结果（M4 未显式设组时默认 `group=dawn`、T1 女仆数加 1、重进保持、不复制其他女仆分组）保留；§24 roster-15 的 B04 部分保留为前置历史。A-H 全 73 唯一：**58 待测 / 4 阻塞 / 0 失败 / 11 通过**（通过 A01、A08、B03、B07、B13、B14、B17、B18、C04、C05、F04；阻塞 A02、A07、B04、C01）。

- 运行与环境：`neoforge-1.21.1`、JDK 21（`D:/program/jdk-21`）、AutoJS 1.0.2、Rhino 2101.2.7-build.81、无 KubeJS；`verifyHotDebug` exit 0 / BUILD SUCCESSFUL in 7s，解析 AutoJS 与 Rhino 两个 jar（`evidence/verifyHotDebug.log`）；本目录未归档 clean build 控制台日志。单人 `runClient` + 集成服务器（非专服），端点 `127.0.0.1:28641` 回环，`eula.txt` 保持 `false` 未改；世界为既有隔离世界 `acceptance-regroup-38b`（未新建世界、未操作 `New World` 或其他存档）。
- 协议：两次启动均 `status` 先行（`001-status-boot.json`、`101-status-boot-relogin.json`），首条 client eval 严格为 `AutoJS.background(true)`（`002-background.json`、`102-background.json`，`isError=false/ok=true`、diagnostics 为 background on）；`003-mute.json` 因 Rhino 全局 `java` 未定义失败（原样保留），`003b-mute.json` 改用 `Java.loadClass("java.lang.Double").valueOf(0.0)` 成功并回读 `master=0.0`、`pauseOnLostFocus=false`、`guiScale=0`、`lang=en_us`；重登 `103-mute.json` 回读 `0.0/false`。退出前未调用 `background(false)`。
- 前置与队伍：server tick 49410（`006-initial-server.json`）team `acc05a6a-2ea1-4737-8177-56e26d0a7a52`、formation `fan`、badges 2、唯一玩家 Dev（`players=1`），3 只真实 `EntityMaid` Sora `487bcb87...`、Mira `9f6cd70f...`、Yuki `c5ee0495...` 均编入且 `group=dawn`、NoAI=false。
- 操作与回读：`TeamWire.send("group", Mira, "dusk")` 后 server（`012`）count 3、Sora/Yuki dawn、Mira dusk，`select dawn=[Sora,Yuki]`、`dusk=[Mira]`；解绑 Sora 腾出 3/3 名额后 server（`014`）count 2、Mira dusk、Yuki dawn，client（`015`）`result=ok/action=unbind` 同步；server world 生成真实 `EntityMaid` M4 `187cd180-d8a5-4995-b858-9aaaaebfd7ce`（`016`：tame=true、owner=Dev、NoAI=true、alive=true、`(-81.41,69,83.826)`、距 Dev 2.062 格、overworld）；`TeamWire.send("bind", M4, "")` 后 server（`018`）count 3、Mira dusk、Yuki dawn、M4 dawn（owner=Dev），`select dawn=[Yuki,M4]`、`dusk=[Mira]`，Snapshot maids 同值；client（`019`）`result=ok/action=bind`、count 3、M4 dawn。队册 H 键回调截图与 DOM（`021`）行 `Mira … Dusk → Dawn`、`Yuki … Dawn → Dusk`、`M4 … Dawn → Dusk`、`My companions 3 / 3`、反馈 `Companion added`；`B04_new_maid_group_client.png`（44194 B，854×480）。
- 重进保持：正常 `mc.stop()`（`023-stop.json`），日志显示 `All dimensions are saved`、`BUILD SUCCESSFUL in 2m 12s`（未伪造 `EXIT=` 行）；重启后重开同一世界 `acceptance-regroup-38b`。server tick 50617（`106-relogin-server.json`）与 client（`108-relogin-client.json`）均同 team、count 3、Mira dusk、Yuki dawn、M4 `187cd180...` dawn，`select dawn=[Yuki,M4]`、`dusk=[Mira]`；世界女仆实体 4 只（Yuki/Mira/未编入 Sora/M4）UUID 无重复；重登队册（`110`）行与 3/3 一致，截图 `B04_new_maid_group_relogin_client.png`（63018 B，854×480）；再次 `mc.stop()`（`112`），日志 `All dimensions are saved`、`BUILD SUCCESSFUL in 56s`。
- 判定与限制：单人 Dev 下原矩阵期望（M4 默认 `group=dawn`、队册女仆数加 1、重进保持、不复制其他女仆分组）均有实测满足；但原前置明确要求 P2（在线、同维度、距 P2 8 格内、已驯服但未编入的女仆 M4），本轮仅单客户端 Dev、无真实第二玩家，不能替代 P2，故 **B04 记阻塞（缺真实第二玩家）**，单人验证结果保留。限制/未覆盖：仅单客户端 Dev，未做真实第二玩家交互；世界为既有验收隔离存档（非 pristine），初始 3 只已编入、badges=2，Sora 解绑后保持未编入；M4 由 server 世界生成（真实实体，非假玩家/NPC 代测，NoAI=true）；`003-mute` 失败探针保留。证据：`B04_new_maid_group.js`、`B04_new_maid_group_server.json`、`B04_new_maid_group_notes.md`、两张 PNG、`evidence/` 37 JSON + `verifyHotDebug.log`、`scripts/` 逐 eval `.js` 与 Python 驱动脚本、`runclient.log`/`runclient-relogin.log`。
