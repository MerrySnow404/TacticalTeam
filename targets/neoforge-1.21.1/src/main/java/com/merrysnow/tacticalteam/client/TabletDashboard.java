package com.merrysnow.tacticalteam.client;

import com.merrysnow.tacticalteam.net.TeamWire;
import com.mojang.logging.LogUtils;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.levelgen.Heightmap;

final class TabletDashboard implements AutoCloseable {
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("tacticalteam", "dynamic/dashboard");
    private static final ResourceLocation FRAME = ResourceLocation.fromNamespaceAndPath("apricityui", "apricity/screens/tacticalteam/tablet.png");
    private static final Color GOLD = new Color(0xffc328), BLUE = new Color(0x7ddaff), RED = new Color(0xff7959),
            WHITE = new Color(0xf4f8ff), DARK = new Color(0x101e28), DIM = new Color(0xaac1cc);
    private static final Font FONT = new Font("Microsoft YaHei", Font.BOLD, 20);
    private final BufferedImage image = new BufferedImage(640, 360, BufferedImage.TYPE_INT_ARGB);
    private final BufferedImage terrain = new BufferedImage(81, 61, BufferedImage.TYPE_INT_RGB);
    private final DynamicTexture texture = new DynamicTexture(640, 360, false) {
        @Override public void setFilter(boolean blur, boolean mipmap) { super.setFilter(true, false); }
    };
    private BufferedImage frame;
    private ClientLevel level;
    private int nextUpdate, nextTerrain, originX, originZ;

    TabletDashboard(Minecraft mc) {
        try (var stream = mc.getResourceManager().open(FRAME)) {
            frame = ImageIO.read(stream);
        } catch (IOException e) {
            LogUtils.getLogger().warn("Cannot load tablet frame", e);
        }
        mc.getTextureManager().register(ID, texture);
    }

    @Override public void close() { Minecraft.getInstance().getTextureManager().release(ID); }

    boolean inLevel(ClientLevel current) { return level == current; }

    void update(Minecraft mc) {
        int tick = mc.player.tickCount;
        int x = mc.player.getBlockX(), z = mc.player.getBlockZ();
        if (level == mc.level && tick < nextUpdate && tick >= nextUpdate - 3) return;
        nextUpdate = tick + 3;
        if (level != mc.level || x != originX || z != originZ || tick >= nextTerrain || tick < nextTerrain - 10) {
            level = mc.level;
            originX = x;
            originZ = z;
            nextTerrain = tick + 10;
            sample();
        }
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            if (frame != null) g.drawImage(frame, 0, 0, 640, 360, null);
            else { g.setColor(DARK); g.fillRect(0, 0, 640, 360); }
            draw(g, mc, TeamWire.state());
        } finally {
            g.dispose();
        }
        int[] pixels = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
        var target = texture.getPixels();
        for (int i = 0; i < pixels.length; i++) target.setPixelRGBA(i % 640, i / 640, FastColor.ABGR32.fromArgb32(pixels[i]));
        texture.upload();
    }

    private void sample() { sampleTerrain(level, terrain, originX + .5, originZ + .5, 1); }

    static void sampleTerrain(ClientLevel level, BufferedImage terrain, double cx, double cz, double step) {
        var pos = new BlockPos.MutableBlockPos();
        for (int u = 0; u < terrain.getWidth(); u++) {
            int last = Integer.MIN_VALUE;
            int x = (int)Math.floor(cx + (u + .5 - terrain.getWidth() * .5) * step);
            for (int v = 0; v < terrain.getHeight(); v++) {
                int z = (int)Math.floor(cz + (v + .5 - terrain.getHeight() * .5) * step);
                int color = 0x14202b;
                if (level.hasChunk(x >> 4, z >> 4)) {
                    int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                    pos.set(x, y, z);
                    int rgb = level.getBlockState(pos).getMapColor(level, pos).col;
                    int shade = last == Integer.MIN_VALUE ? 0 : Integer.compare(y, last) * 0x111111;
                    if (rgb != 0) color = ((rgb & 0xfefefe) >> 1) + 0x142637 + shade;
                    last = y;
                }
                terrain.setRGB(u, v, color);
            }
        }
    }

    private void draw(Graphics2D g, Minecraft mc, CompoundTag state) {
        boolean cn = mc.getLanguageManager().getSelected().startsWith("zh_");
        boolean team = !state.getString("team").isEmpty();
        var down = new HashSet<String>();
        for (Tag entry : state.getList("down", Tag.TAG_COMPOUND)) down.add(((CompoundTag) entry).getString("id"));
        var members = new ArrayList<CompoundTag>();
        for (String group : List.of("players", "maids")) {
            for (Tag entry : state.getList(group, Tag.TAG_COMPOUND)) members.add((CompoundTag) entry);
        }
        long online = members.stream().filter(m -> m.getBoolean("online")).count();
        text(g, I18n.get("item.tacticalteam.tactical_tablet"), 64, 44, cn ? 22 : 18, WHITE);
        text(g, team ? "LV. " + Integer.bitCount(state.getInt("badges")) : "SOLO", 222, 44, 20, GOLD);
        String summary = team ? (cn ? "在线  " : "ONLINE  ") + online + " / " + members.size() : I18n.get("tt.empty.team");
        text(g, summary, 374, 44, 20, BLUE);
        if (!down.isEmpty()) text(g, "+ " + down.size(), 563, 44, 20, RED);
        plot(g, mc, state, members, down);
        roster(g, mc, members, down, cn);
        text(g, "X " + originX + "   Y " + mc.player.getBlockY() + "   Z " + originZ, 36, 331, 18, WHITE);
        var signals = state.getList("signals", Tag.TAG_COMPOUND);
        long ready = signals.stream().filter(s -> "ready".equals(((CompoundTag)s).getString("status"))).count();
        String footer = signals.isEmpty() ? (cn ? "共享点  " : "PINS  ") + state.getList("marks", Tag.TAG_COMPOUND).size()
                : (cn ? "就绪  " : "READY  ") + ready + " / " + signals.size();
        text(g, footer, 374, 331, 18, GOLD);
    }

    private void plot(Graphics2D g, Minecraft mc, CompoundTag state, List<CompoundTag> members, Set<String> down) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(terrain, 34, 58, 324, 244, null);
        g.setColor(new Color(0x65101e28, true));
        g.fillRect(34, 58, 324, 244);
        g.setColor(new Color(0x55cff3ff, true));
        for (int x = 36; x <= 356; x += 40) g.drawLine(x, 58, x, 302);
        for (int z = 60; z <= 300; z += 40) g.drawLine(34, z, 358, z);
        g.drawOval(116, 100, 160, 160);
        text(g, "N", 187, 83, 21, WHITE);
        text(g, "10m", 42, 292, 16, WHITE);
        for (var m : members) {
            if (!state.getString("self").equals(m.getString("id"))) pin(g, m, down.contains(m.getString("id")) ? RED : BLUE);
        }
        for (Tag entry : state.getList("marks", Tag.TAG_COMPOUND)) {
            var mark = (CompoundTag) entry;
            pin(g, mark, "down".equals(mark.getString("kind")) ? RED : GOLD);
        }
        var transform = g.getTransform();
        g.translate(196, 180);
        g.rotate(Math.toRadians(mc.player.getYRot()));
        int[] xs = {0, -10, 0, 10}, ys = {14, -10, -5, -10};
        g.setColor(DARK);
        g.setStroke(new BasicStroke(5));
        g.drawPolygon(xs, ys, 4);
        g.setColor(WHITE);
        g.fillPolygon(xs, ys, 4);
        g.setTransform(transform);
    }

    private void pin(Graphics2D g, CompoundTag row, Color color) {
        var pin = TabletMap.project(row, originX + .5, originZ + .5, 4, 324, 244);
        if (pin == null) return;
        int x = 34 + pin.x(), z = 58 + pin.z();
        g.setColor(DARK);
        g.fillOval(x - 9, z - 9, 18, 18);
        g.setColor(color);
        if (pin.edge()) {
            g.setStroke(new BasicStroke(2));
            g.drawOval(x - 10, z - 10, 20, 20);
        }
        if (color == RED) {
            g.fillRect(x - 3, z - 8, 6, 16);
            g.fillRect(x - 8, z - 3, 16, 6);
        } else if (color == GOLD) g.fillRect(x - 6, z - 6, 12, 12);
        else g.fillOval(x - 6, z - 6, 12, 12);
    }

    private void roster(Graphics2D g, Minecraft mc, List<CompoundTag> members, Set<String> down, boolean cn) {
        members.sort(Comparator.comparingInt(m -> down.contains(m.getString("id")) ? 0 : m.getBoolean("online") ? 1 : 2));
        if (members.isEmpty()) {
            var p = mc.player;
            member(g, 0, p.getName().getString(), p.getHealth(), p.getMaxHealth(), false);
            text(g, cn ? "右键组建小队" : "Use to start squad", 374, 182, 20, DIM);
            return;
        }
        int count = members.size() > 5 ? 4 : members.size();
        for (int i = 0; i < count; i++) {
            var m = members.get(i);
            member(g, i, m.getString("name"), m.getFloat("hp"), m.getFloat("max"), down.contains(m.getString("id")));
        }
        if (members.size() > count) text(g, "+ " + (members.size() - count) + (cn ? " 名成员" : " more"), 374, 285, 20, DIM);
    }

    private static void member(Graphics2D g, int index, String name, float hp, float max, boolean down) {
        int y = 60 + index * 49;
        g.setColor(new Color(0xc5102431, true));
        g.fillPolygon(new int[]{370,595,606,606,370}, new int[]{y,y,y+11,y+46,y+46},5);
        text(g, "0" + (index + 1), 378, y + 24, 15, down ? RED : DIM);
        g.setClip(406, y, 131, 35);
        text(g, name, 407, y + 26, 21, WHITE);
        g.setClip(null);
        Color ink = down || hp < max * .3 ? RED : BLUE;
        text(g, down ? "+" : max > 0 ? Integer.toString(Math.round(hp)) : "OFF", 542, y + 26, 21, max > 0 ? ink : DIM);
        g.setColor(new Color(0x364c59));
        g.fillRect(378, y + 33, 218, 6);
        g.setColor(ink);
        if (max > 0 && !down) g.fillRect(378, y + 33, Math.round(218 * Math.clamp(hp / max, 0, 1)), 6);
        g.setColor(DARK);
        for (int i = 1; i < 10; i++) g.fillRect(376 + i * 22, y + 33, 2, 6);
    }

    private static void text(Graphics2D g, String label, int x, int y, int size, Color color) {
        g.setFont(FONT.deriveFont((float) size));
        g.setColor(color);
        g.drawString(label, x, y);
    }
}
