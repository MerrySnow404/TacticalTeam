package com.merrysnow.tacticalteam.core;

import java.util.Arrays;
import java.util.List;

import static com.merrysnow.tacticalteam.core.ActionStat.Group.*;
import static com.merrysnow.tacticalteam.core.ActionStat.Unit.*;

/** Names are persistent keys. Declaration order follows the squad workflow, including within each filter. */
public enum ActionStat {
    TABLET_OPEN(SQUAD, "打开战术平板", "Tablet opened"),
    BIND(SQUAD, "编入女仆", "Maids enlisted", MAIDS),
    FAN_TIME(SQUAD, "扇形队形总时长", "Fan formation", TIME),
    ROW_TIME(SQUAD, "横排队形总时长", "Row formation", TIME),
    COLUMN_TIME(SQUAD, "纵列队形总时长", "Column formation", TIME),
    TEAM_TIME(SQUAD, "在队总时长", "Time in squad", TIME),

    WHEEL_OPEN(COMMAND, "打开指令轮盘", "Wheel opened"),
    GO(COMMAND, "下令前往", "Move orders"),
    ARRIVE(COMMAND, "女仆抵达目标", "Maid arrivals"),
    GUARD(COMMAND, "下令守护", "Guard orders"),
    REGROUP(COMMAND, "下令集合", "Rally orders"),
    RALLY_ARRIVE(COMMAND, "女仆集合到位", "Maid rallies"),
    HOLD(COMMAND, "下令驻留", "Hold orders"),

    SURVEY(RECON, "启动侦察", "Surveys started"),
    AREA(RECON, "率先发现新区域", "New areas found"),
    DISCOVER(RECON, "使用范围探测", "Area scans"),
    MARK(RECON, "添加共享标记", "Pins placed"),
    ASSIGN(SYNC, "分配同步任务", "Sync assignments"),
    PULSE(SYNC, "触发同步脉冲", "Sync pulses"),

    PLAYER_HIT(COMBAT, "本人命中", "Personal hits"),
    MAID_HIT(COMBAT, "女仆命中", "Maid hits"),
    CO_ATTACK(COMBAT, "队员协同攻击", "Coordinated attacks"),
    PLAYER_DAMAGE(COMBAT, "本人造成伤害", "Personal damage", DAMAGE),
    MAID_DAMAGE(COMBAT, "女仆造成伤害", "Maid damage", DAMAGE),
    SHARE_SUPPLY(SYNC, "分享补给", "Supplies shared"),
    DOWN(MEDICAL, "本人倒地", "Times downed"),
    REVIVED(MEDICAL, "本人获救", "Times revived"),
    SAVED_PLAYER(MEDICAL, "亲手救起玩家", "Players revived"),
    SAVED_MAID(MEDICAL, "亲手救起女仆", "Maids revived"),
    MAID_SAVE(MEDICAL, "女仆完成救援", "Maid rescues"),

    CALL_BOAT(SYNC, "呼叫船只", "Vessel calls"),
    RIDE_START(VEHICLE, "与队员共乘次数", "Shared rides"),
    RIDE_TIME(VEHICLE, "与队员共乘总时长", "Shared ride time", TIME),
    RIDE_DISTANCE(VEHICLE, "与队员共乘载具行进总距离", "Shared ride distance", DISTANCE),

    LAUNCH(DRONE, "放飞无人机", "Drone launches"),
    FLIGHT_TIME(DRONE, "操控飞行总时长", "Pilot time", TIME),
    FLIGHT_DISTANCE(DRONE, "操控飞行总距离", "Piloted distance", DISTANCE),
    CONTACT(DRONE, "无人机发现目标", "Drone contacts"),
    MEDIC(DRONE, "无人机救援成功", "Drone rescues"),
    RECOVERED(DRONE, "无人机成功回收", "Drones recovered"),
    LOST(DRONE, "无人机损失", "Drones lost");

    public enum Group {
        ALL("全部", "All"), SQUAD("编成", "Squad"), COMMAND("指挥", "Command"), RECON("侦察", "Recon"),
        SYNC("协作", "Coordination"), COMBAT("战斗", "Combat"), MEDICAL("救援", "Rescue"),
        VEHICLE("载具", "Vehicles"), DRONE("无人机", "Drone");

        public final String cn, en;
        Group(String cn, String en) { this.cn = cn; this.en = en; }
    }

    public enum Unit {
        COUNT(1), MAIDS(1), TIME(20), DISTANCE(1000), DAMAGE(100);
        public final int scale;
        Unit(int scale) { this.scale = scale; }
    }

    public final Group group;
    public final String cn, en;
    public final Unit unit;

    ActionStat(Group group, String cn, String en) {
        this(group, cn, en, COUNT);
    }

    ActionStat(Group group, String cn, String en, Unit unit) {
        this.group = group;
        this.cn = cn;
        this.en = en;
        this.unit = unit;
    }

    public static List<ActionStat> forGroup(Group group) {
        return Arrays.stream(values()).filter(stat -> group == ALL || stat.group == group).toList();
    }
}
