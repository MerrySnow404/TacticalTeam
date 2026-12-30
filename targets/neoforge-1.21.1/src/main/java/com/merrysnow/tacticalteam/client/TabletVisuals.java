package com.merrysnow.tacticalteam.client;

import static com.merrysnow.tacticalteam.client.DroneCanvas.*;
import static com.merrysnow.tacticalteam.client.TabletMap.HEIGHT;
import static com.merrysnow.tacticalteam.client.TabletMap.WIDTH;

import com.sighs.apricityui.element.Canvas;
import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import com.sighs.apricityui.layout.Position;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;

final class TabletVisuals {
    private final Map<String, LivingEntity> models = new HashMap<>();
    private int modelTick = -1;
    private Canvas instrument;
    private String instrumentState = "";
    private final BufferedImage ground = new BufferedImage(WIDTH / 4, HEIGHT / 4, BufferedImage.TYPE_INT_RGB);
    private int terrainTick = -1, lastGrid;
    private Canvas surface;

    static int segments(float hp, float max) {
        return max > 0 ? Math.clamp((int)Math.ceil(10 * hp / max), 0, 10) : 0;
    }

    static String health(CompoundTag m, boolean down) {
        float hp = m.getFloat("hp"), max = m.getFloat("max");
        int n = down ? 0 : segments(hp,max);
        return "<div class='health'>" + ("<div class='"+(n<=3 ? "low" : "up")+"'></div>").repeat(n)
                + "<div></div>".repeat(10-n)+"</div>" + (max > 0 ? Math.round(hp)+" / "+Math.round(max)+" HP" : "—");
    }

    void portraits(GuiGraphics g, Document doc, Element panel, Minecraft mc) {
        if (modelTick != mc.player.tickCount / 10) {
            models.clear();
            for (var e : mc.level.entitiesForRendering()) {
                if (e instanceof LivingEntity unit && !unit.isInvisibleTo(mc.player)) models.put(e.getStringUUID(),unit);
            }
            modelTick = mc.player.tickCount / 10;
        }
        var bounds = panel.getBoundingClientRect();
        var clip = doc.documentToGuiPosition(new Position(bounds.left,bounds.top));
        var end = doc.documentToGuiPosition(new Position(bounds.right,bounds.bottom));
        g.enableScissor((int)clip.x, (int)Math.ceil(clip.y), (int)end.x, (int)end.y);
        try {
            for (Element el : panel.querySelectorAll(".portrait")) {
                var r = el.getBoundingClientRect();
                if (r.bottom <= bounds.top || r.top >= bounds.bottom || r.height <= 0) continue;
                var unit = models.get(el.getAttribute("data-unit"));
                if (unit == null || unit.isRemoved() || unit.level()!=mc.level) continue;
                var a = doc.documentToGuiPosition(new Position(r.left+55,r.top));
                var b = doc.documentToGuiPosition(new Position(r.right-55,r.bottom));
                int scale = Math.max(1,(int)Math.round((b.y-a.y)*1.18 / Math.max(1,unit.getBbHeight())));
                InventoryScreen.renderEntityInInventoryFollowsAngle(g,(int)a.x,(int)a.y,(int)b.x,(int)b.y,scale,
                        unit.getBbHeight()*.2f,el.isHover ? -.35f : .26f,0,unit);
                if (!unit.getMainHandItem().isEmpty()) {
                    var item = doc.documentToGuiPosition(new Position(r.right-35,r.bottom-33));
                    float size = (float)(b.y-a.y) / 66f;
                    g.pose().pushPose();
                    g.pose().translate(item.x,item.y,0);
                    g.pose().scale(size,size,1);
                    g.renderItem(unit.getMainHandItem(),0,0);
                    g.pose().popPose();
                }
            }
        } finally { g.disableScissor(); }
    }

    void terrain(Document doc, TabletMap map, Minecraft mc) {
        if (!(doc.getElementById("surface") instanceof Canvas canvas)) return;
        int tick = mc.player.tickCount / 5;
        if (surface == canvas && lastGrid == map.grid() && tick == terrainTick) return;
        surface = canvas;
        lastGrid = map.grid();
        terrainTick = tick;
        TabletDashboard.sampleTerrain(mc.level, ground, mc.player.getX(), mc.player.getZ(), lastGrid / 10.0);
        var a = new DroneCanvas(canvas,false);
        a.c.setImageSmoothingEnabled(false);
        int cx = WIDTH / 2, cy = HEIGHT / 2;
        a.c.drawImage(ground,0,0,WIDTH,HEIGHT);
        a.rect(0,0,WIDTH,HEIGHT,"#07192973");
        for (int x = cx % 40; x < WIDTH; x += 40) a.rect(x,0,1,HEIGHT,"#bcf2ff35");
        for (int y = cy % 40; y < HEIGHT; y += 40) a.rect(0,y,WIDTH,1,"#bcf2ff35");
        a.ring(cx,cy,80,"#c9faff72",1);
        a.ring(cx,cy,16,"#d9faffb0",1);
        int baseline = HEIGHT - 21;
        a.path(WHITE,1.5,14,baseline-5,14,baseline,54,baseline,54,baseline-5);
        a.label(lastGrid+" m",14,baseline-16,12,WHITE);
        a.mid("N",cx,14,14,WHITE);
        a.c.save();
        a.c.translate(cx,cy);
        a.c.rotate(Math.toRadians(mc.player.getYRot()));
        a.path("#adf6ff38",0,0,0,-28,52,0,60,28,52);
        a.path(WHITE,0,0,11,-7,-7,0,-4,7,-7);
        a.c.restore();
    }

    void instrument(Document d, CompoundTag state, int page) {
        if (!(d.getElementById("instrument") instanceof Canvas canvas)) return;
        String key = page == 2 ? "sync:" + state.getList("signals",Tag.TAG_COMPOUND)
                : page == 3 ? HudOptions.MODE.value()+HudOptions.SIDE.value()+HudOptions.SIZE.value()
                +HudOptions.MARKERS.value()+HudOptions.SUBTITLES.value() : "solo";
        if (canvas == instrument && key.equals(instrumentState)) return;
        instrument = canvas;
        instrumentState = key;
        var a = new DroneCanvas(canvas,false);
        a.ring(78,81,67,"#74dfff43",1);
        a.ring(78,81,45,"#74dfff27",1);
        a.c.save();
        a.c.translate(78,81);
        for (int i=0;i<48;i++) {
            a.path(i%12==0 ? GOLD : "#83bace92",1,0,70,0,i%6==0 ? 61 : 67);
            a.c.rotate(Math.TAU/48);
        }
        a.c.restore();
        if (page == 2) {
            var signals = state.getList("signals",Tag.TAG_COMPOUND);
            for (int i=0;i<3;i++) {
                int x=78+(i-1)*38, y=i==1 ? 45 : 100;
                String color=i>=signals.size() ? MUTED : switch (signals.getCompound(i).getString("status")) {
                    case "ready" -> "#68e0b2"; case "lost" -> ORANGE; default -> GOLD;
                };
                a.path(color,1,78,81,x,y);
                a.ring(x,y,8,color,1.5);
                if (i<signals.size()) a.ring(x,y,4,color,0);
            }
            a.mid("SYNC  /  "+signals.size()+" : 3",78,162,12,CYAN);
        } else if (page == 3) {
            a.path(LINE,1,29,54,127,54,127,110,29,110,29,54);
            if (!HudOptions.MODE.value().equals("hidden")) {
                int x = HudOptions.SIDE.value().equals("left") ? 35 : 96;
                int h = switch (HudOptions.SIZE.value()) { case "small" -> 2; case "large" -> 5; default -> 3; };
                for (int i=0;i<2;i++) a.rect(x,60+i*(h+3),24,h,CYAN);
                if (HudOptions.MARKERS.value().equals("on")) a.bracket(78,81,5,5,3,GOLD);
                if (HudOptions.SUBTITLES.value().equals("on")) a.rect(60,101,36,2,WHITE);
            }
            a.mid("HUD  /  "+HudOptions.MODE.value().toUpperCase(java.util.Locale.ROOT),78,162,12,CYAN);
        } else {
            a.path(CYAN,2,35,92,66,61,99,94,118,75);
            a.path(WHITE,2,64,83,87,56,119,90);
            a.path(GOLD,3,55,105,101,105);
            a.mid("TT   /   FIELD OS",78,162,12,CYAN);
        }
    }
}
