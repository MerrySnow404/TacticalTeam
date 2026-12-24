package com.merrysnow.tacticalteam.client;

import static com.merrysnow.tacticalteam.client.DroneCanvas.*;

import com.merrysnow.tacticalteam.TacticalTeamNeoForge121;
import com.merrysnow.tacticalteam.net.TeamWire;
import com.merrysnow.tacticalteam.server.DroneKit;
import com.sighs.apricityui.element.Canvas;
import com.sighs.apricityui.layout.Position;
import com.sighs.apricityui.screen.ApricityScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

final class DroneBench extends ApricityScreen {
    private static final int STEP = 50, TOP = 123, LEFT = 42, RIGHT = 632, WIDTH = 286;
    private Canvas canvas;
    private int selected = -1;
    private View last;
    private record View(DroneKit kit, int xp, boolean creative, int hover, int selection, net.minecraft.locale.Language language) {}

    private final TeamBookScreen tablet;

    DroneBench(TeamBookScreen tablet) {
        super("screens/tacticalteam/drone_bench.html");
        this.tablet = tablet;
        setPauseGame(false);
        setShowDefaultBackground(false);
    }

    @Override public void onClose() {
        if (minecraft.player != null && DroneView.camera() == null) minecraft.setScreen(tablet);
        else super.onClose();
    }

    @Override public void tick() {
        super.tick();
        if (minecraft.player == null || !minecraft.player.getMainHandItem().is(TacticalTeamNeoForge121.DRONE_KIT.get())
                || DroneView.camera() != null) onClose();
    }

    private int hit(double x, double y) {
        var doc = getLinkedDocument();
        if (doc == null || doc.isDisposed()) return -1;
        var pos = doc.guiToDocumentPosition(new Position(x, y));
        if (pos.x >= 815 && pos.x < 920 && pos.y >= 467 && pos.y < 510) return -2;
        double dy = pos.y - TOP;
        if (dy < 0 || dy >= STEP * 6 || dy % STEP >= 45) return -1;
        int row = (int)(dy / STEP);
        if (pos.x >= LEFT && pos.x < LEFT + WIDTH) return row;
        if (pos.x >= RIGHT && pos.x < RIGHT + WIDTH) return DroneKit.UPGRADE + row;
        return -1;
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        int command = hit(x, y);
        if (button != 0 || command == -1) return super.mouseClicked(x, y, button);
        if (command == -2) { onClose(); return true; }
        selected = command;
        PacketDistributor.sendToServer(new TeamWire.Flight(DroneKit.CONFIGURE, command));
        return true;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        var doc = getLinkedDocument();
        var p = minecraft.player;
        if (doc != null && !doc.isDisposed() && p != null && doc.getElementById("bench") instanceof Canvas next) {
            View view = new View(DroneKit.read(p.getMainHandItem()), p.experienceLevel, p.isCreative(), hit(mx,my), selected,
                    net.minecraft.locale.Language.getInstance());
            if (canvas != next || !view.equals(last)) {
                canvas = next;
                last = view;
                paint(new DroneCanvas(canvas, false), view);
            }
        }
        super.render(g,mx,my,delta);
    }

    private static void paint(DroneCanvas a, View view) {
        var kit = view.kit();
        a.rect(0,0,W,H,"#091219c9");
        for (int i = 0; i < W; i+=24) a.rect(i,0,1,H,"#92b6c109");
        for (int i = 0; i < H; i+=24) a.rect(0,i,W,1,"#92b6c109");
        a.rect(42,32,5,33,GOLD);
        a.label(t("bench"),60,48,26,WHITE);
        a.right(t("xp",view.xp()),916,50,17,GOLD);
        a.rect(42,81,876,1,"#a9b9bc66");
        a.label(t("payload"),LEFT,102,15,WHITE);
        a.label(t("upgrade"),RIGHT,102,15,WHITE);
        a.mid("R Q    /    0 4",480,147,14,MUTED);
        schematic(a);
        a.mid(t("slot." + kit.module().ordinal()),480,385,18,GOLD);
        for (int row=0; row<6; row++) {
            option(a, view, LEFT, TOP+row*STEP, row);
            option(a, view, RIGHT, TOP+row*STEP, DroneKit.UPGRADE + row);
        }
        int detail = view.hover() >= 0 ? view.hover() : view.selection() >= 0 ? view.selection() : kit.module().ordinal();
        a.rect(42,434,876,1,"#a9b9bc66");
        a.label(t("hint."+detail),42,455,15,WHITE);
        a.label(t("spec",kit.range(),kit.duration()/20,Math.round(kit.speed()*20),1 << kit.zoomSteps()),42,488,16,GOLD);
        a.right(t("close"),917,488,15,view.hover()==-2 ? GOLD : WHITE);
    }

    private static void option(DroneCanvas a, View view, int x, int y, int command) {
        var kit = view.kit();
        boolean active = command == kit.module().ordinal(), hot = view.hover() == command;
        int cost = kit.cost(command);
        String ink = active ? GOLD : WHITE;
        a.rect(x,y,WIDTH,45,hot ? "#455960ee" : active ? "#77512899" : "#25323adb");
        if (active || hot) a.rect(x,y,4,45,active ? GOLD : WHITE);
        if (command < DroneKit.UPGRADE) {
            a.icon(command,x+26,y+22,ink);
            a.label(t("slot."+command),x+51,y+22,16,ink);
        } else {
            a.label(t("slot."+command),x+16,y+22,16,ink);
            int rank = kit.rank(DroneKit.Skill.values()[command - DroneKit.UPGRADE]);
            for (int i=0;i<3;i++) a.rect(x+130+i*19,y+20,16,5,i<rank ? GOLD : "#586971");
        }
        String price = active ? t("equipped") : cost < 0 ? "MAX" : cost == 0 ? t("equip") : t("price",cost);
        a.right(price,x+WIDTH-14,y+22,14,!view.creative() && cost>view.xp() ? "#ff8864" : active ? GOLD : MUTED);
    }

    private static void schematic(DroneCanvas a) {
        a.c.save();
        a.c.translate(480,266);
        a.ring(0,0,102,"#a8cbd62b",1);
        for (int i=0; i<48; i++) {
            a.path("#b8d5dd88",1,0,105,0,i%6==0 ? 113 : 108);
            a.c.rotate(Math.TAU/48);
        }
        for (int i=0; i<4; i++) {
            a.path("#8a9ca2",10,0,0,61,61);
            a.path("#253540",6,0,0,61,61);
            a.ring(61,61,36,"#11202bf0",0);
            a.ring(61,61,36,"#b1c7cf",1.2);
            a.ring(61,61,32,"#627681",1);
            a.path("#b1c2c9",0,34,75,38,67,61,59,88,47,84,55,61,63);
            a.ring(61,61,8,"#0a171e",0);
            a.ring(61,61,4,i<2 ? GOLD : CYAN,0);
            a.c.rotate(Math.PI/2);
        }
        a.path("#d7e3e5",0,-24,-26,-15,-39,15,-39,24,-26,19,28,10,38,-10,38,-19,28);
        a.path("#334751",0,-19,-22,-12,-32,12,-32,19,-22,15,23,8,33,-8,33,-15,23);
        a.rect(-11,15,22,3,GOLD);
        a.ring(0,-10,14,PANEL,0);
        a.ring(0,-10,11,CYAN,1.5);
        a.ring(-3,-13,3,WHITE,0);
        a.c.restore();
    }
}
