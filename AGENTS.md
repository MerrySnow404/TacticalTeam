# Tactical Team 开发规范

项目 mod id 为 tacticalteam，Java 包名 / Gradle group 为 com.merrysnow.tacticalteam。功能与目标配置见 [README](README.md)。本工程已完成初始化；不得再次运行初始化脚本覆盖维护者编辑的文档。初始化不是构建、兼容性或运行行为验证，禁止编造已通过的测试和功能。当前仅 neoforge-1.21.1 为主力 target，已有 clean build、单人冒烟与本机双客户端集成服专项验证（非完整验收），其他 target 未验证；自测归档在 `acceptance-runs/`，记录见 [AutoJS 实机验收记录](docs/AUTOJS_ACCEPTANCE_REPORT.md)。

## 架构与修改边界

- 默认将没有确证 loader / Minecraft 版本差异的代码与资源放在 `common/`，允许引用 Minecraft 和 loader 类型；平台类型依赖本身不是拆分理由。
- 只有阅读实际源码/API 确证差异后，才将相应实现移到 target；差异记录在 target 的 `commonJava { exclude 'path/to/File.java' }`，只排除共享来源文件，不排除 target 的替代实现。
- `shared.gradle` 直接将 common 原文件接入 target 源码集。禁止复制源码到 build、依赖 common jar、重复添加 common 源码根或使用 `project(':common')`。
- 不以运行时版本判断、反射分发或 classpath 同名类覆盖隐藏兼容性问题。每个产物只对应一个 loader 和 Minecraft 版本，不发布 universal jar。
- 单 target 改动限定在该目标；common 改动需验证所有受影响目标。不得顺手修改其他版本或未经验证统一 API。
- 共享资源放 common；metadata、Mixin 配置、access widener / transformer 和版本专属资源放 target。同路径资源明确唯一归属，不依赖覆盖顺序。
- 共用模组元数据放根 `gradle.properties`，版本、loader、JDK 和 `debug_*` 放 target 属性。普通本地 jar 放目标 `libs/`，不假定存在传递依赖。
- 插件和运行配置归 target；通用源码接入、热调试、发布逻辑分别复用 `gradle/target-conventions/shared.gradle`、`hot-debug.gradle`、`publish.gradle`。

- NeoForge 1.21.1 的测试复用主源码编译类路径以验证 NBT 和坐标；普通 JUnit 不运行加载器的访问转换，涉及实际 EntityMaid 的行为须在 AutoJS 游戏实例验证。
- NeoForge 1.21.1 的移动取消为 `cancel_move`（仅 `one`）；同步 `cancel` 独立。`ready` / `unready` 按目标状态幂等执行，客户端传 `signalId`。队伍区域记录按维度和 64 格网格存于 `TeamData.extra()`，不要随支援冷却清除。

## IDE 与构建

- 单版本开发独立打开目标目录，使用其 wrapper 与 `ci.properties` 指定的 JDK。
- 全版本浏览打开 `idea-workspace/`，当前配置主版本为 neoforge-1.21.1（JDK 21）；修改主版本以工作区属性为准。主模块唯一管理 common，浏览模块覆盖文档、根配置、脚本和其他 target，不承诺非主版本 API 补全。
- 不额外关联独立 common、根构建或其他完整 target；浏览根排除主 target、common/src、缓存及运行产物。common 内容修改应直接反映到目标索引，构建配置与排除规则修改后重新加载 Gradle。
- 工作区 composite build 共用工作区 Gradle/JVM，不使用被包含目标的 wrapper；切换前检查兼容性，非主版本用独立 wrapper 验证。
- 根和 CI 自动扫描 targets，禁止维护固定版本名单。`ci.enabled` 是验证配置，不是兼容性证据。新增目标遵循 [自动发现指南](docs/CI_TARGET_DISCOVERY.md)。
- 标准验证：target 目录执行 `clean build`；共享层可执行根 `./gradlew -p common build`，但单独 common 成功不代表目标矩阵通过。产物需检查 metadata、共享类、资源及版本范围。

- NeoForge 1.21.1 的驻留通过 `TeamData.extra().anchors` 记录队伍、主人、发令者、维度与位置，重载校验权限。移动和主动扫描共用已加载区块射线。通信快照 `commSuppressed` 为会话内队伍累计去重数；`commandUntil` 表示统一发包限流截止时间；`guardUntil` 是按玩家单独计算的守护切换截止时间（成功后 10 tick）。跨维度固定点不得在其他维度直接套用，支援不得把离线主人的女仆作为补给目标。自动发现掉落物只从在线主人所在的 ServerLevel 查找已加载女仆，离线、异维不新增标记，已有标记按原生命周期处理。
- NeoForge 1.21.1 的队册、轮盘使用 ApricityScreen；世界标记与观察条复用 SquadHud 的 ApricityUI 文档。界面字体按系统字体 `Microsoft YaHei` 渲染，不将微软雅黑字体文件打入模组。轮盘命中与标记投影需匹配 960×540 fit 视口。小队、轮盘提示和无人机飞行读数使用文字描边，不用矩形底板；轮盘提示放在圆盘上方，避免遮挡经验条。HUD 不拦截输入，隐藏、退出及资源重载时检查文档生命周期。新配置默认 compact，保留已有模式。精简名单只列其他在线玩家，异维不算距离；full 另列实际车组岗位，女仆常态详情在编成页。倒地、受伤、受阻、字幕、空间标记和观察条不依赖名单非空。手持平板按当前帧实际渲染状态隐藏名单，`TabletPose.markerOpacity` 仅控制模组空间标记。平板不得拦截或改动原版 HUD 图层，不改变通信字幕的下方居中位置、字号和宽度，不写回 HUD 配置或干扰无人机。
- NeoForge 1.21.1 的战术平板复用 `TeamBookScreen` 和 `TeamWire` 快照。只通过手持 `tactical_tablet` 使用物品进入队册，无队显示编成，有队打开地图。不注册 H，物品不作为指令权限。`TabletMap` 负责相对投影、边缘约束与比例；跨维度和挂起点位不投影。`TabletVisuals` 用 Apricity 文档到 GUI 的坐标变换和列表裁剪绘制已加载角色，未加载时保留卡片编号。共享地图与手持平板复用 `TabletDashboard.sampleTerrain`，不强制加载区块。无人机整备预览单独构造 `DroneRenderer.buildModel()`，不改变飞行实体姿态。第一人称 `TabletInHand` 在 RenderHandEvent 内用共享变换绘制玩家手臂和 `TabletDashboard` 动态贴图，只采样已加载客户端地表。`TabletPose` 用插值俯仰角按原版地图的 4.5°–49.5° 余弦曲线放低或托起，右键过渡收敛到固定 GUI 视口，校验手、物品、视角和界面状态，退出及资源重载释放贴图。HUD 切换走平板底栏，车组管理走协作页，主手无人机、副手平板时，潜行使用让主手返回 PASS，副手打开平板，可从顶栏整备或放飞；不再注册 J、[、U、Z。保留紧急停火键和原版使用键放飞 / 召回。
- NeoForge 1.21.1 的队册与 HUD 拒绝提示统一走 `CommandFeedback`，新增业务码须同步 `common/src/main/resources/assets/tacticalteam/lang/` 中英文资源和 `LanguageResourcesTest`。无队时不显示队伍统计，邀请倒计时使用服务器快照 `until - now`，新邀请不得沿用上次拒绝成功提示。
- 区域支援和手动标记共用实体及方块分类，扫描时使用实际命中的 UUID 或方块坐标，不从邻近位置反推。倒地是已标记伙伴的实时状态，不重建标记或刷新过期时间；队内不同伙伴即使靠近也应按 UUID 各自保留。
- 集合以发令时队长位置和朝向分槽，到达后按各自主人跟随。队长离线仅挂起集合、拒绝新集合，在线主人的常态跟随按 0° 分槽，重连后恢复当前队长朝向。撤销移动权限不能清掉仍在编主人的守护；解绑、换主、退队时须同步清除旧命令与锚点，避免同 tick 重编继承。分享补给消耗发起者食物治疗最近的合格伤员，不转移物品。满员时发邀请和接受邀请都要校验人数，满员拒绝接受不消费或延期原邀请。对应 A09、B10–B12、F03，按实际改动选用。

## 必须使用 AutoJS 热调试

- 不干扰本机鼠标。第二阶段按用户确认可在本机用 `AutoJS.background(true)` 持续释放鼠标，入世界前后检查 `isMouseGrabbed()==false` 与 GLFW 光标模式为 NORMAL，不调整窗口、分辨率，不操作系统鼠标，禁止测试中途关闭后台模式。权限、容量、分组和离线规则可用单测或 NeoForge FakePlayer，注明执行方式。只有检查跨客户端实际表现时才需要多端；不预设账号数量或专服要求。G07 已豁免。

- NeoForge 1.21.1 / AutoJS 1.0.2 的 `runClient` 用 `src/mouseGuard` 独立开发源码集和 `--mixin.config tacticalteam.devinput.mixins.json` 在 `grabMouse` 入口检查后台状态；不要直接加载 `autojs.mixins.json`（其包与普通类重叠）。可用 `-PverifyMouseMixin` 导出 MouseHandler 验证注入，进入世界、关闭界面、重进均须复查释放状态。开发源码集不进发布包。
- 游戏运行时调试与行为验证必须用 AutoJS：先 `verifyHotDebug` 解析依赖，再启动实例，通过 `status` 确认可用 side 和模式，用 `eval_js` 触发行为并回读真实状态、执行可重复断言。
- 每次检查 `isError`、`ok`、`diagnostics`；不能以无异常、构建成功或静态推测代替运行验证。记录 target、引擎、side、脚本和实际返回结果。
- server side 负责权威世界状态；client side 负责 UI/输入。需要后台调试时使用 `AutoJS.background(true)`，结束后恢复。
- 修改脚本使用 `reload_scripts`；有 KubeJS 时配合 `kubejs_log`，仅 Rhino 时重建作用域后重新注入脚本，不假定存在 KubeJS 事件。配方、标签、战利品表按需另做 `/reload`。
- Java/Mixin 改动和新增启动期注册内容需重新构建、重启，再用 AutoJS 验证；脚本重载不是 Java 热替换。
- AutoJS、Rhino、可用的 KubeJS 仅进入开发游戏运行配置，不进入 common 编译依赖、发布 jar 或玩家必需 metadata。NeoForge 1.21.1 使用 AutoJS 1.0.2 + 独立 Rhino（`debug_kubejs=` 为空）；`debug_autojs_runtime_classpath=true` 仅把该 target 的 `hotDebugRuntime` 接入 `runtimeClasspath`，其他 target 不设置并按原 loader 逻辑处理。Forge 生产 jar 使用重映射配置并显式补齐依赖，不直接加入普通 runtimeOnly。
- 默认端点 `http://127.0.0.1:25585/mcp`，`/health` 探活；配置在游戏目录 `config/autojs.json`，多实例使用 `AUTOJS_PORT`。本项目自测固定 `28641`，进入世界后首条 client eval 执行 `AutoJS.background(true)`，主音量设为 0.0、`pauseOnLostFocus=false`。从 AutoJS jar 提取 `SKILL.md` 查详细用法，不依赖维护者机器上的绝对路径。
- 任意代码执行端点只供本机开发，禁止暴露公网或玩家生产环境；共享环境设置 token，不提交凭据，不操作无关世界/文件。首次 Minecraft EULA 必须由用户阅读并接受。
- 仓库不可访问、依赖缺失、游戏或端点不能启动时记录具体阻塞，不能静默改用本地替代物或伪称验证完成。

## 新手引导（NeoForge 1.21.1）

- `data/tacticalteam/advancement/field/` 为原版进度树，`FieldTraining` 只在首次完成对应进度时向本人快照附带一次对白。获得平板只解锁进度，不触发对白。`tablet_open` 在抬起完成后发送，服务端核对手持，不以进度代替指令权限。首次打开、建队和编入要在无队及平板内可见；对白不写入队伍通信。
- `FieldManual` 从平板按章节跳转，返回保持原页；`TabletHints` 只借用 DOM 命中，延迟后用 GuiGraphics 自绘，不能用 AUI 内置 tooltip。战术手册与引导键在统一的 `tacticalteam` 中英文语言文件中同步，按键从当前绑定取值。用隔离新世界验证首次及重复触发、手册跳转和锁定提示。

## 独立侦察无人机

- NeoForge 1.21.1 的 `ReconDrone` 和 `DroneView` 使用独立的 `tacticalteam:recon_drone` 临时实体、物品及 `flight` 输入包，不链接载具模组。服务器校验操作者与实体 ID，每 tick 结算移动；不接受客户端坐标。标记走 `Markers.pick` 的真实镜头射线，飞行不能改变玩家本体位置或加载远处区块。改动后在不装载具模组的 AutoJS 实例验证部署、视角、标记、回收及输入恢复。

- 无人机整备存主手物品 `CUSTOM_DATA`，`DroneKit` 统一校验模块、技能、经验与参数。`DroneSystems` 负责已加载区块内识别、干扰和载荷。`DroneSensor` 使用独立后处理链，不替换全局 shader；热成像绑定 `DroneHeatMixin`，仅处理可见模型。变更后检查夜视、热成像、干扰、资源重载和退出复位。同步复用 `Signals`，不得跳过就绪判定。

- 无人机飞行界面由 ApricityUI `overlays/drone_feed.html` 和 `DroneHud` 驱动，整备使用 `DroneBench` / `ApricityScreen`。共用 `DroneCanvas`、960×540 fit 和系统 Microsoft YaHei；不要分发字体文件。仅拦截原版图层，保留 ApricityUI 依赖的 RenderGuiEvent.Post，检查隐藏、召回、重载和退出后的文档释放。

## 可选载具兼容

- NeoForge 1.21.1 可选兼容 `ywzj_vehicle`（基线 0.6.3）。通过 `@Pseudo` Mixin 读取 `AbstractVehicle`、`Seat` 与普通 `PartUnit`，不反射、不编译链接或打包载具模组。仅在归队许可的 `startRiding` 中过滤原生分座的空位流，保留玩家选门和原生同步；升级载具模组须核对 `onEnterVehicle` 的第二个 `findFirst`、`changeSeat` 和 `WeaponUnit.shoot`。禁止占驾驶位，默认禁止专用操作位；独立机枪位的唯一例外见下。仅在线主人驾驶且有合格座时允许随乘，飞行器离地不主动乘降。`BoatAccess.supports` 用于乘降，支援 3 只能用 `callable`，不能把陆空载具、无人机或残骸视为空船。
- 集成验证需使用真实游戏实例安装 `ywzj_vehicle`、其运行依赖和 TacticalTeam，测试主人驾驶、女仆登船/下船、座位满后等候与空位恢复。未安装该可选模组时，无此兼容行为。
- `docs/TACTICAL_TEAM.md` §8.1–8.4 的机枪手是默认关闭的实验扩展（`vehicleGunners`）。岗位偏好保存在 `TeamData.extra().crewRoles`，授权只在服务器内存，离岗/停火使旧请求失效。仅允许 `GunnerRules` 精确匹配的独立岗位，通过 `WeaponUnit.aimContexts` 校验实际射线并逐次调用原生 `shoot`，不得自行消耗或生成弹药。继承的冷却/弹药方法用接口调用，不向 VehicleCannon 混入抽象覆盖。MG01–MG07 按改动选用，普通乘降和机枪手分别记录。

## 发布、文档与交付

- 发布前逐目标完成构建与对应 client/server 行为验证，检查最终 jar；发布平台 ID 和凭据按 [发布指南](docs/PUBLISHING.md) 配置，token 只用环境变量。
- `mod_license` 元数据声明不自动替换 LICENSE 正文，维护者需核对正文、依赖和素材授权。不凭许可证参数声称完成法律授权检查。
- 修改功能、支持范围、依赖、工具链或工作区配置后同步 README、AGENTS.md 与相关 docs；文档归维护者管理，不自动重写整个文件。
- 不提交密钥、IDE 缓存、运行世界和构建输出。交付说明区分已验证、未验证和阻塞；不要将模板历史测试作为本项目的验证记录。
- 日常维护与迁移流程见 [维护指南](docs/MAINTENANCE_WORKFLOW.md)；版本/API 差异见 [迁移参考](docs/version-differences/README.md)。
