// AutoJS eval_js, client. Use only after the required background and sound checks in an isolated instance.
(function () {
    var mc = Java.loadClass('net.minecraft.client.Minecraft').getInstance();
    var state = Java.loadClass('com.merrysnow.tacticalteam.net.TeamWire').state();
    var ui = Java.loadClass('com.sighs.apricityui.ApricityUI');
    var pos = Java.loadClass('com.sighs.apricityui.layout.Position');
    var win = mc.getWindow();
    if (!mc.player || !mc.level) throw Error('No active world');
    var report = {player: String(mc.player.getUUID()), language: String(mc.getLanguageManager().getSelected()),
        screen: String(mc.screen), framebuffer: [win.getWidth(), win.getHeight()],
        requested: Number(mc.options.guiScale().get()), actual: win.getGuiScale(),
        gui: [win.getGuiScaledWidth(), win.getGuiScaledHeight()], now: state.getLong('now'),
        guardUntil: state.getLong('guardUntil'), commandUntil: state.getLong('commandUntil'),
        action: String(state.getString('action')), result: String(state.getString('result')), seq: state.getLong('seq'),
        orders: String(state.get('maids')), down: String(state.get('down')), comm: String(state.get('comm')),
        config: String(AutoJS.read('config/tacticalteam-hud.properties')), hud: [], tabs: []};
    function inspect(doc, id) {
        var element = doc.getElementById(id);
        if (!element) return null;
        var r = element.getBoundingClientRect();
        var hit = doc.hitTest(new pos((r.left + r.right) / 2, (r.top + r.bottom) / 2));
        return {id: id, text: String(element.getTextContent()), rect: [r.left, r.top, r.right, r.bottom],
            hit: hit ? String(hit.id) : null, clientWidth: element.getClientWidth(), scrollWidth: element.scrollWidth};
    }
    var overlays = ui.getDocument('overlays/squad_hud.html');
    for (var i = 0; i < overlays.size(); i++) report.hud.push(inspect(overlays.get(i), 'hud'));
    if (report.screen.indexOf('TeamBookScreen') >= 0) {
        var doc = mc.screen.getLinkedDocument();
        for (var j = 0; j < 5; j++) report.tabs.push(inspect(doc, 'tab' + j));
        report.stats = inspect(doc, 'statTitle');
        report.list = inspect(doc, 'list');
        report.manual = inspect(doc, 'manual');
        report.hudMode = inspect(doc, 'hudMode');
        report.back = inspect(doc, 'back');
    }
    return JSON.stringify(report);
})();
