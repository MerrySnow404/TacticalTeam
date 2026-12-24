package com.merrysnow.tacticalteam.client;

import static com.merrysnow.tacticalteam.client.DroneCanvas.*;

import com.merrysnow.tacticalteam.net.TeamWire;
import com.merrysnow.tacticalteam.server.DroneKit;
import com.merrysnow.tacticalteam.server.ReconDrone;
import com.sighs.apricityui.ApricityUI;
import com.sighs.apricityui.element.Canvas;
import com.sighs.apricityui.init.Document;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

final class DroneHud {
    private static final int CX = W/2, CY = H/2, RX = 851, RY = 431;
    private static final String[] DIRECTIONS = {"N","NE","E","SE","S","SW","W","NW"};
    private static Document document;
    private static DroneHud hud;
    private final Minecraft mc = Minecraft.getInstance();
    private final ReconDrone drone;
    private final String[] terrain = new String[33*33];
    private int terrainTick = -1;
    private final Canvas canvas;
    private DroneCanvas a;
    private long nextFrame;
    private double focal;
    private CompoundTag state;
    private UUID focused;
    private boolean assigned;
    private int tracked = -1;
    private long acquired;
    private final long opened = System.nanoTime();

    private DroneHud(Canvas canvas, ReconDrone drone) {
        this.canvas = canvas;
        this.drone = drone;
    }

    static boolean visible() { return hud != null && document != null && !document.isDisposed(); }
    static void close() {
        if (document != null && !document.isDisposed()) document.remove();
        document = null;
        hud = null;
    }

    static void update(ReconDrone drone, float partial) {
        if (drone == null) { close(); return; }
        if (document == null || document.isDisposed()) {
            hud = null;
            document = ApricityUI.createDocument("overlays/drone_feed.html");
        }
        if (document == null || !(document.getElementById("feed") instanceof Canvas canvas)) return;
        if (hud == null || hud.canvas != canvas || hud.drone != drone) hud = new DroneHud(canvas,drone);
        long now = System.nanoTime();
        if (now < hud.nextFrame) return;
        hud.nextFrame = now + 25_000_000;
        hud.draw(partial);
    }

    static void sync() {
        if (!visible() || hud.drone != DroneView.camera()) return;
        if (hud.focused != null && !hud.assigned) TeamWire.send("assign", hud.focused, "");
        else if (!TeamWire.state().getString("signalId").isEmpty())
            TeamWire.send("pulse", null, TeamWire.state().getString("signalId"));
    }

    private void draw(float partial) {
        a = new DroneCanvas(canvas, true);
        state = TeamWire.state();
        double aspect = (double)mc.getWindow().getWidth()/Math.max(1,mc.getWindow().getHeight());
        focal = Math.max(CY,CX/aspect) / Math.tan(Math.toRadians(DroneView.fov)/2);
        int distance = Math.round(drone.distanceTo(mc.player));
        float strength = 1 - (float)distance / drone.kit().range();
        boolean jam = drone.alert() < 0;
        int sec = drone.seconds();
        var shade = a.c.createLinearGradient(0,0,0,H);
        shade.addColorStop(0,"#00080da8");
        shade.addColorStop(.19,"#00080d00");
        shade.addColorStop(.69,"#00080d00");
        shade.addColorStop(1,"#00080d99");
        a.c.setFillStyle(shade);
        a.c.fillRect(0,0,W,H);
        compass();
        a.ring(43,39,4,"#ff6449",0);
        a.label("LIVE   /   RQ-" + drone.getId(),55,39,14,WHITE);
        a.label(t("vision."+DroneView.mode),39,63,16,WHITE);
        a.rect(97,55,1,16,LINE);
        a.label((1<<DroneView.zoom)+"×",108,63,16,GOLD);
        String battery = sec <= 15 ? ORANGE : WHITE;
        a.right((sec/60) + ":" + (sec%60 < 10 ? "0" : "") + sec%60,858,39,16,battery);
        a.rect(870,32,47,14,"#12191aa0");
        a.c.setLineWidth(1.5);
        a.c.setStrokeStyle(battery);
        a.c.strokeRect(870,32,47,14);
        a.rect(919,36,3,6,battery);
        a.rect(873,35,Math.max(1,41*sec*20/drone.kit().duration()),8,battery);
        for (int i=0;i<5;i++) a.rect(879+i*8,67-i*3,5,4+i*3,!jam && i<strength*5 ? WHITE : "#677678a6");
        a.right(distance+" m",858,64,15,strength<.2 ? ORANGE : WHITE);
        gauge(68,"VEL",Math.round((float)drone.position().distanceTo(new Vec3(drone.xo,drone.yo,drone.zo))*20),-1);
        gauge(892,"ALT",(int)Math.round(drone.getY()-mc.player.getY()),1);
        String tint = DroneView.mode == 1 ? "#99ffc0" : DroneView.mode == 2 ? "#ffbb7a" : CYAN;
        int pitch = -Math.round(mc.gameRenderer.getMainCamera().getXRot());
        for (int angle=-90;angle<=90;angle+=5) {
            int y = CY+(pitch-angle)*5;
            if (Math.abs(y-CY)>65) continue;
            int w = angle==0 ? 36 : angle%10==0 ? 19 : 8;
            for (int side=-1;side<=1;side+=2) a.path(angle==0 ? tint : LINE,1,CX+side*62,y,CX+side*(62+w),y);
        }
        a.bracket(CX,CY,34,25,10,tint);
        a.path(WHITE,1.5,458,270,471,270);
        a.path(WHITE,1.5,489,270,502,270);
        a.path(WHITE,1.5,480,278,480,287);
        a.ring(CX,CY,2.5,GOLD,0);
        a.mid(-Math.round(mc.gameRenderer.getMainCamera().getXRot())+"°",CX,312,14,WHITE);
        focused = null;
        assigned = false;
        if (!jam) contacts(partial);
        controls();
        String warning = jam ? t("jammed")+"   "+(79+drone.alert())/20+" s" : drone.alert()>0 ? t("detected")+"   "+drone.alert()+"%" : sec<=15 ? t("low") : strength<.2 ? t("weak") : "";
        if (!warning.isEmpty()) {
            a.rect(351,116,258,2,LINE);
            a.mid(warning,CX,101,16,ORANGE);
            a.rect(351,116,258*(jam ? -drone.alert()/60.0 : drone.alert()==0 ? 1 : drone.alert()/100.0),2,ORANGE);
        }
    }

    private void compass() {
        int yaw = Math.floorMod(Math.round(mc.gameRenderer.getMainCamera().getYRot())+180,360);
        for (int i=yaw-67;i<=yaw+67;i++) {
            if (i%3 != 0) continue;
            int x=CX+4*(i-yaw);
            a.rect(x,41,1,i%15==0 ? 9 : 4,LINE);
            if (i%45==0) a.mid(DIRECTIONS[Math.floorMod(i/45,8)],x,27,15,WHITE);
        }
        a.path(GOLD,0,475,52,480,41,485,52);
        a.mid(yaw+"°",CX,65,16,GOLD);
    }

    private void gauge(int x, String title, int value, int sign) {
        for (int i=-7;i<=7;i++) {
            if (Math.abs(i)<2) continue;
            int width = i%3==0 ? 14 : 6;
            a.rect(sign>0 ? x-width : x,CY+i*9,width,1,LINE);
        }
        a.mid(title,x,CY-83,13,WHITE);
        a.path(CYAN,0,x-sign*38,CY,x-sign*32,CY-5,x-sign*32,CY+5);
        a.mid(value+(sign==1 ? " m" : " m/s"),x,CY,15,WHITE);
    }

    private static String key(KeyMapping key) { return key.getTranslatedKeyMessage().getString(); }
    private void hint(String binding,String action,int x,int y) {
        int width = Math.max(24, (int)Math.ceil(a.c.measureText(binding).width)+12);
        a.c.setLineWidth(1);
        a.c.setStrokeStyle(LINE);
        a.c.strokeRect(x,y-10,width,21);
        a.mid(binding,x+width/2,y,13,CYAN);
        a.label(action,x+width+10,y,14,WHITE);
    }

    private void controls() {
        a.c.setFont("13px Microsoft YaHei");
        if (System.nanoTime()-opened < 8_000_000_000L || mc.options.keyPlayerList.isDown()) {
            hint(key(mc.options.keyUse),t("recall"),40,385);
            hint(key(DroneView.VISION),t("sensor"),40,413);
            hint(key(CommandWheel.MARK),t("mark"),40,441);
            hint(t("wheel"),t("zoom"),40,469);
            hint(key(mc.options.keyJump)+" / "+key(mc.options.keyShift),t("move"),40,497);
        } else {
            hint(key(mc.options.keyUse),t("recall"),40,469);
            hint(key(mc.options.keyPlayerList),mc.getLanguageManager().getSelected().startsWith("zh_") ? "按住查看操作" : "Hold for controls",40,497);
        }
        int module = drone.kit().module().ordinal();
        a.icon(module,CX,450,GOLD);
        a.mid(t("slot."+module),CX,477,17,WHITE);
        if (module != DroneKit.Module.RECON.ordinal()) {
            String use = drone.waitTicks()>0 ? (drone.waitTicks()+19)/20+" s" : key(mc.options.keyAttack)+"   "+t("use");
            a.mid(use,CX,501,14,GOLD);
        }
        if (!state.getString("team").isEmpty() && drone.alert()>=0) {
            boolean session = !state.getString("signalId").isEmpty();
            String action = assigned || focused==null && session ? "pulse" : "sync";
            String ready = session ? "    "+key(CommandWheel.READY)+"  "+t("ready") : "";
            a.mid(key(DroneView.SYNC)+"  "+t(action)+ready,RX,316,14,WHITE);
            var signals = state.getList("signals",Tag.TAG_COMPOUND);
            for (int i=0;i<3;i++) a.rect(RX-37+i*26,333,22,3,i<signals.size() ? (signals.getCompound(i).getString("status").equals("ready") ? CYAN : GOLD) : LINE);
        }
    }

    private void contacts(float partial) {
        var camera = mc.gameRenderer.getMainCamera();
        radarBase();
        radar(mc.player.position(),WHITE);
        double best = 0.1;
        Entity target = null;
        for (int id : drone.contacts()) {
            Entity e = mc.level.getEntity(id);
            if (e == null || !e.isAlive() || e.isInvisible()) continue;
            Vec3 pos = e.getPosition(partial);
            radar(pos,ORANGE);
            Vector3f eye = pos.add(0,e.getBbHeight()/2,0).subtract(camera.getPosition()).toVector3f();
            camera.rotation().transformInverse(eye);
            if (eye.z >= -0.05) continue;
            int x = CX - (int)Math.round(eye.x*focal/eye.z);
            int y = CY + (int)Math.round((eye.y+e.getBbHeight()*0.6)*focal/eye.z);
            if (x<15 || x>W-15 || y<38 || y>H-20) continue;
            double miss = Math.hypot(eye.x,eye.y)/-eye.z;
            if (miss < best) { target=e; best=miss; }
            a.ring(x,y,7,PANEL,0);
            a.ring(x,y,6,ORANGE,2.5);
            a.path(ORANGE,0,x-3,y+6,x+3,y+6,x,y+11);
        }
        for (Tag entry : state.getList("marks",Tag.TAG_COMPOUND)) {
            CompoundTag mark = (CompoundTag)entry;
            if (!mark.getBoolean("same") || !mark.getString("state").equals("active")) continue;
            Vec3 pos = new Vec3(mark.getDouble("x"),mark.getDouble("y"),mark.getDouble("z"));
            if (mark.getString("entityUuid").isEmpty()) {
                radar(pos,GOLD);
                Vector3f point = pos.subtract(camera.getPosition()).toVector3f();
                camera.rotation().transformInverse(point);
                if (point.z < -.1) {
                    int x = CX-(int)(point.x*focal/point.z), y = CY+(int)(point.y*focal/point.z);
                    if (x>16 && x<W-16 && y>40 && y<H-35) a.path(GOLD,2,x-6,y,x,y-6,x+6,y,x,y+6,x-6,y);
                }
            }
            if (target != null && target.getStringUUID().equals(mark.getString("entityUuid"))) {
                focused=UUID.fromString(mark.getString("id"));
                for (Tag row : state.getList("signals",Tag.TAG_COMPOUND)) {
                    if (((CompoundTag)row).getString("id").equals(focused.toString())) assigned=true;
                }
            }
        }
        if (target == null) tracked = -1;
        else {
            if (tracked != target.getId()) {
                tracked = target.getId();
                acquired = System.nanoTime();
            }
            int inset = (int)Math.max(0,14 - (System.nanoTime()-acquired)/10_000_000L);
            a.bracket(CX,CY,45+inset,35+inset,9,assigned ? CYAN : ORANGE);
            a.path(LINE,1,521,270,544,250,573,250);
            a.rect(573,235,2,42,assigned ? CYAN : ORANGE);
            a.label(t("enemy"),588,243,14,ORANGE);
            a.right(Math.round(target.distanceTo(drone))+" m",745,243,14,WHITE);
            String name = target.getName().getString();
            a.c.setFont("bold 17px Microsoft YaHei");
            while (name.length()>1 && a.c.measureText(name).width>154) name=name.substring(0,name.offsetByCodePoints(name.length(),-1));
            a.label(name,588,268,17,WHITE);
        }
    }

    private void radarBase() {
        a.ring(RX,RY,75,PANEL,0);
        boolean refresh = terrainTick != drone.tickCount/10;
        terrainTick = drone.tickCount/10;
        int index=0;
        for (int dz=-16;dz<=16;dz++) for (int dx=-16;dx<=16;dx++) {
            if (dx*dx+dz*dz>256) continue;
            if (refresh) {
                int x=drone.getBlockX()+dx*2, z=drone.getBlockZ()+dz*2;
                int color=0;
                if (mc.level.hasChunk(x>>4,z>>4)) {
                    int y=mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,x,z)-1;
                    var pos=new net.minecraft.core.BlockPos(x,y,z);
                    color=mc.level.getBlockState(pos).getMapColor(mc.level,pos).col;
                }
                terrain[index] = color==0 ? null : "#" + Integer.toHexString(0x1000000 | color).substring(1) + "83";
            }
            String color=terrain[index++];
            if (color!=null) a.rect(RX+dx*4-2,RY+dz*4-2,4,4,color);
        }
        a.c.save();
        a.c.translate(RX,RY);
        for (int i=0;i<24;i++) {
            a.rect(-.5,-74,1,i%6==0 ? 6 : 3,LINE);
            a.c.rotate(Math.TAU/24);
        }
        a.c.rotate((drone.tickCount%100)*Math.TAU/100);
        a.path("#91fbe831",0,0,0,0,-68,13,-66);
        a.path("#91fbe88a",1,0,0,0,-68);
        a.c.restore();
        a.ring(RX,RY,74,LINE,1.5);
        a.ring(RX,RY,34,"#eaf6fa58",1);
        a.rect(RX-66,RY,132,1,"#eaf6fa40");
        a.rect(RX,RY-55,1,121,"#eaf6fa40");
        a.mid("N",RX,RY-62,14,WHITE);
        a.c.save();
        a.c.translate(RX,RY);
        a.c.rotate(Math.toRadians(mc.gameRenderer.getMainCamera().getYRot()));
        a.path("#9efafa47",0,0,0,-32,45,0,56,32,45);
        a.path(CYAN,0,0,9,-6,-5,0,-2,6,-5);
        a.c.restore();
    }

    private void radar(Vec3 pos,String color) {
        Vec3 offset=pos.subtract(drone.position());
        double scale=64.0/Math.max(32,offset.horizontalDistance());
        int x=RX+(int)Math.round(offset.x*scale), y=RY+(int)Math.round(offset.z*scale);
        a.ring(x,y,4.5,PANEL,0);
        a.ring(x,y,3,color,0);
    }
}
