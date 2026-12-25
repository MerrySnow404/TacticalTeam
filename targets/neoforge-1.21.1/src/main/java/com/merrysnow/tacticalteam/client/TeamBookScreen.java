package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.net.TeamWire;
import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import com.sighs.apricityui.screen.ApricityScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public final class TeamBookScreen extends ApricityScreen {
    private final List<Runnable> actions = new ArrayList<>();
    private Element panel;
    private CompoundTag state;
    private static final int STATS = 4;
    private final TabletStats stats = new TabletStats();
    private int page;
    private String previous = "", pending = "";
    private boolean dirty = true;
    private TabletMap map = new TabletMap(8);
    private String lastChart = "", displayedLesson = "";
    private final TabletHints hints = new TabletHints();
    private final TabletVisuals visuals = new TabletVisuals();

    static TeamBookScreen fieldMap() {
        TeamBookScreen book = new TeamBookScreen("screens/tacticalteam/team_book.html");
        book.page = 1;
        var player = Minecraft.getInstance().player;
        if (player != null && !player.isSpectator()) TeamWire.send("tablet_open", null, "");
        return book;
    }

    private enum FlightAction { NONE, LAUNCH, RECALL, COOLDOWN }
    private FlightAction flight = FlightAction.NONE;

    private FlightAction flightAction() {
        var player = minecraft.player;
        if (readOnly() || player.isPassenger() || !player.isAlive() || player.isSleeping()) return FlightAction.NONE;
        if (DroneView.camera() != null) return FlightAction.RECALL;
        var kit = com.merrysnow.tacticalteam.TacticalTeamNeoForge121.DRONE_KIT.get();
        if (!player.getMainHandItem().is(kit)) return FlightAction.NONE;
        return player.getCooldowns().isOnCooldown(kit) ? FlightAction.COOLDOWN : FlightAction.LAUNCH;
    }

    private void toggleFlight() {
        if (flight != flightAction() || minecraft.gameMode == null) return;
        if (flight == FlightAction.RECALL) DroneView.recall();
        else if (flight == FlightAction.LAUNCH) minecraft.gameMode.useItem(minecraft.player, net.minecraft.world.InteractionHand.MAIN_HAND);
        else return;
        onClose();
    }

    private TeamBookScreen(String path) {
        super(path);
        setPauseGame(false);
    }

    private static String t(String cn, String en) {
        return Minecraft.getInstance().getLanguageManager().getSelected().startsWith("zh_") ? cn : en;
    }

    private static String safe(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private String title(int i) {
        return switch (i) {
            case 0 -> t("小队编成", "Roster");
            case 1 -> t("共享地图", "Field map");
            case 2 -> t("协作信号", "Coordination");
            case STATS -> I18n.get("tt.manual.stats");
            default -> t("指挥设置", "Settings");
        };
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (CommandWheel.CEASE.matches(key, scan)) { CommandWheel.cease(); return true; }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override public void mouseMoved(double x, double y) {
        super.mouseMoved(x, y);
        hints.move(x, y);
    }

    @Override public void removed() {
        hints.hide();
        super.removed();
    }

    private net.minecraft.locale.Language renderedLanguage;

    @Override public void render(GuiGraphics g, int x, int y, float partial) {
        Document doc = getLinkedDocument();
        if (doc != null && !doc.isDisposed()) {
            Element list = doc.getElementById("list");
            var language = net.minecraft.locale.Language.getInstance();
            boolean newPanel = list != panel;
            if (list != null && (newPanel || language != renderedLanguage)) {
                hints.hide();
                renderedLanguage = language;
                panel = list;
                previous = lastChart = "";
                dirty = true;
                if (newPanel) {
                    stats.bind(doc, () -> {
                        panel.setScrollTop(0);
                        dirty = true;
                    });
                    doc.getElementById("back").addEventListener("click", e -> onClose());
                    doc.getElementById("manual").addEventListener("click", e -> manual(switch (page) {
                        case 1 -> "map";
                        case 2 -> "sync";
                        case 3 -> "settings";
                        case STATS -> "stats";
                        default -> state.getString("team").isEmpty() ? "start" : "roster";
                    }));
                    doc.getElementById("airHelp").addEventListener("click", e -> manual("drone"));
                    doc.getElementById("scale").addEventListener("click", e -> {
                        map = map.next();
                        dirty = true;
                    });
                    doc.getElementById("hudMode").addEventListener("click", e -> {
                        HudOptions.MODE.next();
                        dirty = true;
                    });
                    doc.getElementById("flight").addEventListener("click", e -> toggleFlight());
                    doc.getElementById("bench").addEventListener("click", e -> {
                        var current = flightAction();
                        if (current == FlightAction.LAUNCH || current == FlightAction.COOLDOWN) minecraft.setScreen(new DroneBench(this));
                    });
                }
                for (int i = 0; i <= STATS; i++) {
                    int n = i;
                    Element tab = doc.getElementById("tab"+i);
                    tab.setTextContent("0"+(i+1)+"   "+title(i));
                    if (!newPanel) continue;
                    tab.addEventListener("click", e -> {
                        if (n != 0 && n != STATS && state.getString("team").isEmpty()) {
                            doc.getElementById("feedback").setTextContent(I18n.get("tt.empty.locked"));
                            return;
                        }
                        page = n;
                        pending = "";
                        panel.setScrollTop(0);
                        dirty = true;
                    });
                }
            }
            String lesson = FieldDialogue.tabletLine();
            if (!lesson.equals(displayedLesson)) {
                displayedLesson = lesson;
                dirty = true;
            }
            FlightAction current = flightAction();
            if (list != null && (dirty || state != TeamWire.state() || flight != current)) {
                flight = current;
                dirty = false;
                state = TeamWire.state();
                paint(doc);
            }
        }
        super.render(g,x,y,partial);
        if (doc != null && !doc.isDisposed() && panel != null && state != null && minecraft.player != null) {
            if (page == 0 && !state.getString("team").isEmpty()) visuals.portraits(g, doc, panel, minecraft);
            if (page == 1 && !state.getString("team").isEmpty()) visuals.terrain(doc, map, minecraft);
            hints.update(doc);
        }
    }

    private List<CompoundTag> rows(String key) {
        return state.getList(key,Tag.TAG_COMPOUND).stream().map(CompoundTag.class::cast).toList();
    }

    private boolean leader() { return state.getString("self").equals(state.getString("leader")); }

    private boolean readOnly() {
        return minecraft.player == null || minecraft.player.isSpectator();
    }

    private String button(String label, String style, Runnable action) {
        if (readOnly()) return "";
        String id = "cmd"+actions.size();
        actions.add(action);
        return "<button id='"+id+"' class='"+style+"'>"+safe(label)+"</button>";
    }

    private String send(String label, String action, String id, String value) {
        String token = action+id;
        boolean warning = switch (action) {
            case "disband", "leave", "kick", "transfer", "unbind" -> true;
            default -> false;
        };
        boolean armed = pending.equals(token);
        boolean primary = "create".equals(action) || "accept".equals(action) || "pulse".equals(action)
                || ("formation".equals(action) && value.equals(state.getString("formation")));
        String style = armed ? "armed" : warning ? "danger" : primary ? "active" : "";
        return button(armed ? t("确定？", "Confirm?") : label, style, () -> {
            if (warning && !armed) pending = token;
            else {
                pending = "";
                TeamWire.send(action, id.isEmpty() ? null : UUID.fromString(id), value);
            }
            dirty = true;
        });
    }

    private void manual(String topic) {
        pending = "";
        minecraft.setScreen(new FieldManual(this, topic));
    }

    private String help(String topic) { return button("!", "help", () -> manual(topic)); }

    private String locked(String label, String reason) {
        return "<button class='locked' data-tip='" + reason + "'>" + safe(label) + "</button>";
    }

    private String cmd(String label, String action) { return send(label,action,"",""); }
    private String row(String name, String controls) {
        return "<div class='row'><span class='name'>"+safe(name)+"</span>"+controls+"</div>";
    }
    private String label(String name) { return "<div class='label'>"+safe(name)+"</div>"; }

    private void paint(Document d) {
        boolean inTeam = !state.getString("team").isEmpty();
        boolean statistics = page == STATS;
        if (!statistics && !inTeam && !state.isEmpty()) {
            if (page != 0) panel.setScrollTop(0);
            page = 0;
        }
        boolean field = inTeam && page == 1;
        boolean deck = inTeam && page == 0;
        d.getElementById("side").setAttribute("class", field || deck || statistics ? "hidden" : "");
        d.getElementById("field").setAttribute("class", field ? "" : "hidden");
        d.getElementById("statTags").setClassName(statistics ? "" : "hidden");
        d.getElementById("statHead").setClassName(statistics ? "statHead" : "hidden");
        panel.setAttribute("class", statistics ? "panel statsList" : field ? "panel waypoints" : deck ? "panel deck" : page == 3 ? "panel settings" : "panel");
        if (!field && !deck && !statistics) visuals.instrument(d, state, page);
        d.getElementById("brand").setTextContent(I18n.get("item.tacticalteam.tactical_tablet"));
        d.getElementById("hudMode").setTextContent("HUD  /  " + I18n.get("tt.hud.value." + HudOptions.MODE.value()));
        boolean bench = flight == FlightAction.LAUNCH || flight == FlightAction.COOLDOWN;
        d.getElementById("manual").setTextContent(I18n.get("tt.manual.entry"));
        d.getElementById("airHelp").setClassName(bench ? "help" : "hidden");
        d.getElementById("flight").setAttribute("data-tip", flight == FlightAction.COOLDOWN ? "flight" : "");
        d.getElementById("bench").setAttribute("class", bench ? "" : "hidden");
        d.getElementById("bench").setTextContent(t("无人机整备", "Drone bench"));
        Element flightButton = d.getElementById("flight");
        flightButton.setAttribute("class", switch (flight) {
            case NONE -> "hidden";
            case COOLDOWN -> "locked";
            default -> "active";
        });
        flightButton.setTextContent(switch (flight) {
            case LAUNCH -> I18n.get("drone.tacticalteam.launch");
            case RECALL -> I18n.get("drone.tacticalteam.recall");
            case COOLDOWN -> t("冷却中", "Cooldown");
            default -> "";
        });
        int down = rows("down").size();
        long stuck = rows("maids").stream().filter(m -> m.getBoolean("same") && "stuck".equals(m.getString("status"))).count();
        String alert = down > 0 ? t("待救援 ", "Down: ") + down : stuck > 0 ? t("受阻 ", "Stuck: ") + stuck : "";
        d.getElementById("alert").setTextContent(inTeam ? alert : "");
        String scope = I18n.get("tt." + CommandWheel.scope);
        if (CommandWheel.selected != null) {
            scope = rows("maids").stream().filter(m -> m.getString("id").equals(CommandWheel.selected.toString()))
                    .map(m -> m.getString("name")).findFirst().orElse("—");
        }
        d.getElementById("scope").setTextContent(inTeam ? t("指挥  /  ", "Scope  /  ") + scope : "");
        if (field) plot(d);
        if (!inTeam || readOnly()) pending = "";
        for (int i = 0; i <= STATS; i++) {
            boolean locked = !inTeam && i != 0 && i != STATS;
            String style = i == page ? "tab active" : locked ? "tab locked" : "tab";
            d.getElementById("tab"+i).setAttribute("class", style);
            d.getElementById("tab"+i).setAttribute("data-tip", locked ? "locked" : "");
        }
        d.getElementById("title").setTextContent(title(page));
        d.getElementById("players").setTextContent(inTeam ? rows("players").size()+t(" 人", " P") : "");
        d.getElementById("maids").setTextContent(inTeam ? rows("maids").size()+t(" 女仆", " M") : "");
        d.getElementById("badges").setTextContent(inTeam ? "LV. "+Integer.bitCount(state.getInt("badges")) : "");
        d.getElementById("formation").setTextContent(inTeam ? t("阵型  /  ", "FORMATION  /  ")+formation(state.getString("formation")) : "");
        d.getElementById("back").setTextContent(t("ESC  返回", "ESC  Back"));
        var player = minecraft.player;
        d.getElementById("coords").setTextContent(player == null ? "" :
                "X " + player.getBlockX() + "   Y " + player.getBlockY() + "   Z " + player.getBlockZ());
        String invite = state.getString("invite");
        long remaining = state.getLong("until") - state.getLong("now");
        boolean invited = !invite.isEmpty() && remaining > 0;
        String result = state.getString("result");
        boolean showHint = result.isEmpty() || "refresh".equals(state.getString("action"))
                || (!inTeam && "ok".equals(result) && (invited || !"decline".equals(state.getString("action"))));
        String hint = state.isEmpty() ? "" : I18n.get(inTeam ? "tt.empty.tip" : "tt.empty.locked");
        d.getElementById("feedback").setTextContent(readOnly() ? feedback("spectator") :
                !pending.isEmpty() ? t("再次点击以确认操作", "Click again to confirm") :
                showHint ? hint : feedback(result));
        if (statistics) d.getElementById("feedback").setTextContent(t("本存档个人累计 · 换队后保留", "Personal totals in this world · Kept across squads"));
        boolean speaking = !statistics && !displayedLesson.isEmpty() && !readOnly() && pending.isEmpty() && (result.isEmpty() || "ok".equals(result));
        d.getElementById("coords").setClassName(speaking ? "hidden" : "");
        d.getElementById("feedback").setClassName(speaking ? "dialogue" : "");
        if (speaking) d.getElementById("feedback").setTextContent(displayedLesson);
        actions.clear();
        String html;
        if (state.isEmpty()) html = label(I18n.get("tt.empty.state"));
        else if (statistics) html = stats.rows(d, state.getCompound("operations"), minecraft.getLanguageManager().getSelected().startsWith("zh_"));
        else if (!inTeam) {
            String guide = readOnly() ? I18n.get("tt.empty.locked") : invited
                    ? I18n.get("tt.empty.invited", (remaining + 19) / 20) : I18n.get("tt.empty.guide");
            html = "<div class='empty'>"+safe(I18n.get("tt.empty.team"))+"</div>"
                    + "<div class='guide'>"+safe(guide)+"</div><div class='center'>"+cmd(t("创建小队", "Create squad"),"create");
            if (invited) {
                html += send(t("接受邀请", "Accept invite"),"accept",invite,"");
                html += cmd(t("拒绝邀请", "Decline invite"),"decline");
            }
            html += "</div>";
        } else html = switch (page) {
            case 1 -> map();
            case 2 -> signals();
            case 3 -> settings();
            default -> roster();
        };
        if (previous.equals(html)) return;
        previous = html;
        double scroll = panel.getTargetScrollTop();
        panel.setInnerHTML(html);
        panel.setScrollTop(scroll);
        for (int i=0; i<actions.size(); i++) {
            int index = i;
            Element control = d.getElementById("cmd"+i);
            if (control != null) control.addEventListener("click", e -> {
                if (!readOnly() && index < actions.size()) actions.get(index).run();
            });
        }
    }

    private String roster() {
        String self = state.getString("self");
        StringBuilder out = new StringBuilder(label(t("成员与伙伴", "Members and companions") + "   /   "
                + formation(state.getString("formation")) + "   ·   " + I18n.get("tt."+CommandWheel.scope)));
        out.append("<div class='cards'>");
        int number = 0;
        for (String key : List.of("players", "maids")) for (CompoundTag member : rows(key)) {
            String id = member.getString("id");
            boolean maid = key.equals("maids"), mine = self.equals(member.getString("owner"));
            String buttons = "";
            if (maid && (mine || leader())) buttons += scope("one", id, t("选中", "Select"));
            if (mine) {
                boolean dawn = "dawn".equals(member.getString("group"));
                buttons += send(dawn ? t("晨星 → 晚星", "Dawn → Dusk") : t("晚星 → 晨星", "Dusk → Dawn"),"group",id,dawn ? "dusk" : "dawn");
                buttons += send(t("解绑", "Unbind"),"unbind",id,"");
            } else if (!maid && leader() && !self.equals(id)) {
                buttons += send(t("转交", "Transfer"),"transfer",id,"")+send(t("移除", "Remove"),"kick",id,"");
            }
            for (CompoundTag down : rows("down")) if (id.equals(down.getString("id")) && !id.equals(self)) {
                buttons += send(t("救援", "Revive")+" "+down.getInt("progress")*100/60+"%","rescue",id,"");
            }
            String name = (id.equals(state.getString("leader")) ? "★ " : "")+member.getString("name");
            boolean selected = id.equals(String.valueOf(CommandWheel.selected));
            boolean down = rows("down").stream().anyMatch(m -> id.equals(m.getString("id")));
            String group = maid ? I18n.get("tt." + member.getString("group")) : t("玩家", "PLAYER");
            String color = !maid ? "lead" : "dusk".equals(member.getString("group")) ? "dusk" : "dawn";
            String status = down ? t("待救援", "Down") : SquadHud.status(member);
            out.append("<div class='card ").append(color).append(selected ? " chosen" : "").append("'>")
                    .append("<div class='portrait' data-unit='").append(safe(id)).append("'>")
                    .append("<div class='target'></div><div class='scan'></div><div class='track'></div>")
                    .append("<div class='serialNo'>").append(++number < 10 ? "0" : "").append(number).append("</div>")
                    .append("<div class='unit'>").append(maid ? "MAID" : "CMD").append("</div>")
                    .append("<div class='group'>").append(safe(group)).append("</div>");
            if (selected) out.append("<div class='corner tl'></div><div class='corner br'></div>");
            out.append("</div><div class='bio'><span class='name'>").append(safe(name))
                    .append("</span><span class='").append(down ? "lost" : "hint").append("'>").append(safe(status))
                    .append("</span></div><div class='vitals'>").append(TabletVisuals.health(member, down)).append("</div>")
                    .append("<div class='commands'>").append(buttons);
            String role = member.getString("crewRole");
            if (mine && !role.isEmpty()) {
                String next = switch (role) { case "passenger" -> "gunner"; case "gunner" -> "auto"; default -> "passenger"; };
                out.append(send(t("岗位 ", "Crew ")+I18n.get("tt.crew." + role) + " → "
                        + I18n.get("tt.crew." + next), "crew_role", id, next));
            }
            if (maid && (mine || leader()) && ("go".equals(member.getString("order"))
                    || "regroup".equals(member.getString("order")))) {
                out.append(send(t("取消移动", "Cancel movement"), "cancel_move", id, "one"));
            }
            out.append("</div></div>");
        }
        out.append("</div>");
        long owned = rows("maids").stream().filter(m -> self.equals(m.getString("owner"))).count();
        out.append(label(t("我的编成", "My companions")+"  "+owned+" / 3"));
        if (owned >= 3) {
            out.append(row(t("每人最多编入 3 名女仆，替换前请先解绑一名。", "Limit: 3 companions per player. Unbind one to make room."),""));
        } else {
            for (CompoundTag m : rows("nearby")) out.append(row(m.getString("name"), send(t("编入", "Bind"),"bind",m.getString("id"),"")));
            if (rows("nearby").isEmpty()) out.append("<div class='openSlot'><span class='accent'>+ ")
                    .append(3-owned).append("</span>").append(t("8 格内暂无可编入的女仆", "No eligible companions within 8 blocks")).append("</div>");
        }
        for (CompoundTag p : rows("candidates")) out.append(row(p.getString("name"),send(t("邀请", "Invite"),"invite",p.getString("id"),"")));
        out.append("<div class='tools'>").append(leader() ? cmd(t("解散小队", "Disband"),"disband") : cmd(t("离队", "Leave"),"leave"));
        if (!rows("down").isEmpty()) out.append(cmd(t("停止救援", "Stop rescue"),"rescue"));
        return out.append("</div>").toString();
    }

    private void plot(Document doc) {
        doc.getElementById("bearing").setTextContent(t("北 ↑    ▲ 自己     ◇ 队员     数字 标记", "N ↑    ▲ You     ◇ Team     01–16 Pins"));
        doc.getElementById("scale").setTextContent(map.grid() + t(" m / 格  ↻", " m / grid  ↻"));
        doc.getElementById("legend").setTextContent(t("边框标记仅示方向   /   点击右上角切换比例", "Edge pins show direction only   /   Click scale to zoom"));
        StringBuilder out = new StringBuilder();
        var player = minecraft.player;
        for (String group : List.of("players", "maids", "marks")) {
            int index = 0;
            for (CompoundTag item : rows(group)) {
                index++;
                if (player == null || state.getString("self").equals(item.getString("id"))) continue;
                var pin = map.project(item, player.getX(), player.getZ());
                if (pin == null) continue;
                boolean mark = group.equals("marks");
                boolean down = "down".equals(item.getString("kind")) || (!mark && rows("down").stream()
                        .anyMatch(d -> d.getString("id").equals(item.getString("id"))));
                out.append("<div class='pin").append(mark ? " point" : "").append(pin.edge() ? " edge" : "")
                        .append(down ? " casualty" : "resource".equals(item.getString("kind")) ? " resource" : "")
                        .append("' style='left:").append(pin.x() - 12).append("px;top:").append(pin.z() - 10).append("px'>")
                        .append(pin.edge() ? pin.direction() : down ? "+" : mark ? Integer.toString(index) : "◇").append("</div>");
            }
        }
        String html = out.toString();
        if (!html.equals(lastChart)) {
            doc.getElementById("pins").setInnerHTML(html);
            lastChart = html;
        }
    }

    private String map() {
        long now = state.getLong("now");
        long active = state.getLong("surveyUntil") - now;
        long cooldown = state.getLong("surveyCooldown") - now;
        String control;
        if (active > 0) {
            control = cmd(t("结束观察", "End survey")+" · "+(active+19)/20+" s", "survey_stop");
        } else if (cooldown > 0) {
            control = locked(t("冷却 ", "Cooldown ")+(cooldown+19)/20+" s", "survey");
        } else if (!minecraft.options.getCameraType().isFirstPerson()) {
            control = locked(t("请切换至第一人称", "Use first person"), "survey");
        } else {
            control = button(t("伴飞观察", "Survey view"), "active", () -> {
                TeamWire.send("survey", null, "");
                onClose();
            });
        }
        StringBuilder out = new StringBuilder(row(t("伴飞  32 m · 20 s", "Survey  32 m · 20 s"),control));
        for (CompoundTag support : rows("support")) {
            if ("discover".equals(support.getString("action"))) out.append(supportRow(support));
        }
        out.append(label(t("共享点位  /  X · Y · Z", "Waypoints  /  X · Y · Z")+"     "+rows("marks").size()+" / 16"));
        int index = 0;
        for (CompoundTag m : rows("marks")) {
            String id = m.getString("id");
            index++;
            boolean suspended = "suspended".equals(m.getString("state"));
            String coords = m.getBoolean("same") ? Math.round(m.getDouble("x"))+" · "+Math.round(m.getDouble("y"))+" · "+Math.round(m.getDouble("z")) : m.getString("dimension");
            if (suspended) coords = t("等待重新加载", "Unloaded");
            long seconds = Math.max(0, (m.getLong("until") - now + 19) / 20);
            String buttons = "<span class='hint'>"+seconds+" s</span>";
            if (leader() && !suspended && m.getBoolean("same")) buttons += send(t("分配", "Assign"),"assign",id,"");
            if (leader() || m.getString("author").equals(state.getString("self"))) buttons += send(t("删除", "Remove"),"unmark",id,"");
            String quantity = m.getInt("count") > 1 ? " ×"+m.getInt("count") : "";
            String kind = switch (m.getString("kind")) {
                case "resource" -> t("资源", "Resource");
                case "partner" -> t("伙伴", "Ally");
                case "down" -> t("倒地", "Down");
                case "place" -> t("地点", "Place");
                default -> t("实体", "Entity");
            };
            out.append("<div class='entry'><div class='bar'><span class='name'>")
                    .append(safe(index+"  /  "+kind+" · "+m.getString("name")+quantity))
                    .append("</span></div><div class='bar'><span class='name hint'>").append(safe(coords))
                    .append("</span>").append(buttons).append("</div></div>");
        }
        if (rows("marks").isEmpty() && !readOnly()) {
            String key = CommandWheel.MARK.getTranslatedKeyMessage().getString();
            out.append(row(t("返回世界按 "+key+" 共享标记", "Press "+key+" in the world to share a point"),""));
        }
        return out.toString();
    }

    private String feedback(String result) {
        String action = state.getString("action");
        if (!"ok".equals(result)) return CommandFeedback.rejection(action, result);
        return switch (action) {
            case "bind" -> t("女仆已编入", "Companion added");
            case "mark" -> t("已共享标记", "Waypoint shared");
            case "pulse" -> t("信号已发送", "Pulse sent");
            case "formation" -> t("阵型已更新", "Formation updated");
            case "invite" -> t("邀请已发送，30 秒内有效", "Invitation sent · valid for 30 seconds");
            case "decline" -> t("已拒绝邀请", "Invitation declined");
            default -> t("操作成功", "Done");
        };
    }

    private String signals() {
        String session = state.getString("signalId");
        long remaining = state.getLong("prepareUntil") - state.getLong("now");
        String timer = remaining > 0 ? " · " + ((remaining + 19) / 20) + " s" : "";
        StringBuilder out = new StringBuilder();
        if (state.getBoolean("crewEnabled")) {
            out.append(row(t("载具岗位", "Vehicle crew"), cmd(t("我的全员停火", "Cease fire · my crew"), "cease_all")));
            for (CompoundTag m : rows("maids")) {
                if (!state.getString("self").equals(m.getString("owner"))) continue;
                String duty = m.getString("duty"), id = m.getString("id");
                String title = m.getString("name") + " · " + (duty.isEmpty() ? I18n.get("tt.crew.no_station")
                        : "#" + m.getInt("seat") + " " + I18n.get("tt.crew." + duty));
                String token = m.getString("stationToken");
                String controls = "";
                if (!token.isEmpty()) {
                    if (!m.getBoolean("guard")) controls = send(t("守护并授权", "Guard + engage"), "guard", id, "one");
                    else if (!m.getBoolean("authorized")) controls = send(t("允许交战", "Engage"), "engage", id, token);
                    controls += send(t("停火", "Cease fire"), "cease", id, "");
                }
                out.append(row(title, controls));
            }
        }
        out.append(label(t("同步点", "Signal points") + timer));
        for (CompoundTag s : rows("signals")) {
            String name = t("已过期点位", "Expired waypoint");
            for (CompoundTag m : rows("marks")) if (s.getString("id").equals(m.getString("id"))) name = m.getString("name");
            String status = switch (s.getString("status")) {
                case "ready" -> t("准备就绪", "Ready");
                case "lost" -> t("已丢失", "Lost");
                default -> t("等待确认", "Awaiting confirmation");
            };
            for (String group : List.of("players", "maids")) for (CompoundTag member : rows(group)) {
                if (member.getString("id").equals(s.getString("member"))) name += " · "+member.getString("name");
            }
            String controls = "";
            if (s.getBoolean("mine") && !"lost".equals(s.getString("status"))) {
                boolean ready = "ready".equals(s.getString("status"));
                controls = send(ready ? t("撤回", "Unready") : t("确认", "Ready"),
                        ready ? "unready" : "ready", s.getString("id"), session);
            }
            if (leader() || s.getBoolean("mine")) controls += send(t("取消", "Cancel"),"cancel",s.getString("id"),session);
            String signalStyle = switch (s.getString("status")) {
                case "ready" -> "ready";
                case "lost" -> "lost";
                default -> "accent";
            };
            out.append(row(name, "<span class='"+signalStyle+"'>"+safe(status)+"</span>"+controls));
        }
        long cooldown = state.getLong("syncUntil") - state.getLong("now");
        out.append("<div class='tools'>");
        if (cooldown > 0) {
            out.append("<span class='accent'>").append(t("已发送 · 冷却 ", "Pulse sent · Cooldown "))
                    .append((cooldown+19)/20).append(" s</span>");
        } else if (rows("signals").isEmpty()) {
            out.append(t("在共享地图中分配标记", "Assign a waypoint on the field map"));
        } else {
            if (leader() && !readOnly()) {
                String pulse = t("发送信号", "Send pulse");
                boolean ready = rows("signals").stream().anyMatch(s -> "ready".equals(s.getString("status")));
                out.append(ready ? send(pulse,"pulse","",session) : locked(pulse, "pulse"));
            }
        }
        if (leader() && !rows("signals").isEmpty()) out.append(send(t("全部取消", "Cancel all"),"cancel","",session));
        out.append("</div><div class='label'>").append(t("小队支援", "Support")).append(help("support")).append("</div>");
        for (CompoundTag s : rows("support")) out.append(supportRow(s));
        out.append(label(t("通信", "Comms")));
        for (CompoundTag c : rows("comm")) out.append(row(SquadHud.caption(c),
                "<span class='hint'>" + safe(SquadHud.callsign(state,c)) + "</span>"));
        return out.toString();
    }

    private String supportRow(CompoundTag s) {
        String action = s.getString("action");
        long left = s.getLong("cooldown");
        int level = switch (action) { case "discover" -> 1; case "share_supply" -> 2; default -> 3; };
        String control = !s.getBoolean("unlocked") ? locked(t("未解锁", "Locked"), "level" + level)
                : left > 0 ? locked((left+19)/20+" s", "cooldown") : send(t("请求", "Request"),"support","",action);
        String title = I18n.get("tt.support."+action);
        if ("discover".equals(action) && s.getBoolean("unlocked")) {
            title += t(" · 已发现 ", " · Explored ") + state.getInt("areaCount");
        }
        return row(title,control);
    }

    private String scope(String key, String id, String text) {
        UUID who = id.isEmpty() ? null : UUID.fromString(id);
        boolean on = CommandWheel.scope.equals(key) && java.util.Objects.equals(CommandWheel.selected, who);
        return button(text, on ? "active" : "", () -> {
            CommandWheel.selected = who;
            CommandWheel.scope = key;
            dirty = true;
        });
    }

    private String formation(String key) {
        return switch(key) {
            case "fan" -> t("扇形", "Fan");
            case "row" -> t("横排", "Row");
            case "column" -> t("纵列", "Column");
            default -> "—";
        };
    }

    private String settings() {
        if (readOnly()) return label(feedback("spectator"));
        StringBuilder out = new StringBuilder("<div class='label'>").append(t("指令范围", "Command scope"))
                .append(help("orders")).append("</div><div class='tools'>");
        for (String key : List.of("all","dawn","dusk")) {
            long members = rows("maids").stream().filter(m -> "all".equals(key) || key.equals(m.getString("group"))).count();
            out.append(scope(key,"",I18n.get("tt."+key)+"  /  "+members));
        }
        out.append("</div>").append(label(t("队伍阵型", "Formation"))).append("<div class='tools schemes'>");
        if (leader()) for (String key : List.of("fan","row","column")) {
            String icon = switch (key) { case "fan" -> "◢ ▲ ◣"; case "row" -> "◆ ▲ ◆"; default -> "▲ ┊ ◆"; };
            out.append(send(icon+"    "+formation(key),"formation","",key));
        }
        else out.append(t("仅队长可更改阵型", "Only the leader can change formation"));
        out.append("</div>").append(label(t("小队面板", "Squad HUD"))).append("<div class='tools options'>");
        for (HudOptions option : HudOptions.values()) {
            if (option == HudOptions.GUIDANCE) continue;
            if (option == HudOptions.RADIO || option == HudOptions.ORDERS) {
                out.append("</div>").append(label(option == HudOptions.RADIO ? t("战术通信", "Tactical radio") : t("频道筛选", "Channels")))
                        .append("<div class='tools options'>");
            }
            String key = option.value();
            String name = switch (option) {
                case MODE -> t("显示", "Mode");
                case SIDE -> t("位置", "Side");
                case SIZE -> t("大小", "Size");
                case MARKERS -> t("标记", "Markers");
                case SUBTITLES -> t("字幕", "Captions");
                case TONE -> t("语气", "Tone");
                default -> I18n.get("tt.radio.option." + option.name().toLowerCase(java.util.Locale.ROOT));
            };
            String prefix = switch (key) {
                case "on" -> "● ━  "; case "off" -> "━ ○  ";
                case "small" -> "▮▯▯  "; case "normal" -> "▮▮▯  "; case "large" -> "▮▮▮  ";
                case "left" -> "◀  "; case "right" -> "▶  "; default -> "◇  ";
            };
            String style = "on".equals(key) ? "enabled" : "off".equals(key) ? "disabled" : "";
            String value = option == HudOptions.VOLUME ? key + "%" : I18n.get("tt.hud.value."+key);
            out.append(button(prefix+name+"   /   "+value, style, () -> { option.next(); dirty = true; }));
            if (option == HudOptions.BEEP) out.append(button(t("试听通信", "Test radio"), "", SquadRadio::preview));
        }
        return out.append("</div>").toString();
    }
}
