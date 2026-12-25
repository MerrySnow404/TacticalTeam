package com.merrysnow.tacticalteam.client;

import com.sighs.apricityui.init.Document;
import com.sighs.apricityui.init.Element;
import com.sighs.apricityui.screen.ApricityScreen;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;

final class FieldManual extends ApricityScreen {
    private static final List<String> TOPICS = List.of("start", "roster", "orders", "map", "sync", "support", "drone", "settings", "stats");
    private final TeamBookScreen tablet;
    private String chapter;
    private Element linked;
    private net.minecraft.locale.Language language;
    private boolean dirty = true;

    FieldManual(TeamBookScreen tablet, String chapter) {
        super("screens/tacticalteam/field_manual.html");
        this.tablet = tablet;
        this.chapter = chapter;
        setPauseGame(false);
    }

    static String text(String key) {
        String value = I18n.get(key);
        if (!value.contains("{")) return value;
        var options = Minecraft.getInstance().options;
        return value.replace("{wheel}", CommandWheel.WHEEL.getTranslatedKeyMessage().getString())
                .replace("{mark}", CommandWheel.MARK.getTranslatedKeyMessage().getString())
                .replace("{ready}", CommandWheel.READY.getTranslatedKeyMessage().getString())
                .replace("{cease}", CommandWheel.CEASE.getTranslatedKeyMessage().getString())
                .replace("{vision}", DroneView.VISION.getTranslatedKeyMessage().getString())
                .replace("{sync}", DroneView.SYNC.getTranslatedKeyMessage().getString())
                .replace("{attack}", options.keyAttack.getTranslatedKeyMessage().getString())
                .replace("{jump}", options.keyJump.getTranslatedKeyMessage().getString())
                .replace("{sneak}", options.keyShift.getTranslatedKeyMessage().getString())
                .replace("{use}", options.keyUse.getTranslatedKeyMessage().getString());
    }

    @Override public void onClose() {
        if (minecraft.player != null && minecraft.player.isAlive()) minecraft.setScreen(tablet);
        else super.onClose();
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (CommandWheel.CEASE.matches(key, scan)) { CommandWheel.cease(); return true; }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override public void render(GuiGraphics g, int x, int y, float delta) {
        Document doc = getLinkedDocument();
        if (doc != null && !doc.isDisposed()) {
            Element back = doc.getElementById("back");
            if (back != null && back != linked) {
                linked = back;
                dirty = true;
                back.addEventListener("click", e -> onClose());
                doc.getElementById("guidance").addEventListener("click", e -> {
                    HudOptions.GUIDANCE.next();
                    dirty = true;
                });
                for (String topic : TOPICS) doc.getElementById(topic).addEventListener("click", e -> {
                    chapter = topic;
                    dirty = true;
                });
            }
            if (back != null && (dirty || language != net.minecraft.locale.Language.getInstance())) {
                language = net.minecraft.locale.Language.getInstance();
                dirty = false;
                paint(doc);
            }
        }
        super.render(g, x, y, delta);
    }

    private void paint(Document doc) {
        linked.setTextContent(text("tt.manual.back"));
        doc.getElementById("brand").setTextContent(text("tt.manual.title"));
        doc.getElementById("guidance").setTextContent(text("tt.manual.guidance") + "   /   " + text("tt.hud.value." + HudOptions.GUIDANCE.value()));
        int index = 0;
        for (String topic : TOPICS) {
            var tab = doc.getElementById(topic);
            tab.setClassName(topic.equals(chapter) ? "selected" : "");
            tab.setTextContent("0" + (++index) + "   /   " + text("tt.manual." + topic));
        }
        String prefix = "tt.manual." + chapter;
        doc.getElementById("title").setTextContent(text(prefix));
        doc.getElementById("folio").setTextContent("0" + (TOPICS.indexOf(chapter) + 1) + "    /    0" + TOPICS.size());
        for (int i = 1; i <= 6; i++) doc.getElementById("line" + i).setTextContent(text(prefix + "." + i));
        doc.getElementById("article").setScrollTop(0);
    }
}
