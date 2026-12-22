// AutoJS eval_js, server. Capture before/after the action on a dedicated acceptance world.
(function () {
    var server = AutoJS.server();
    var world = String(server.getWorldData().getLevelName());
    if (world.indexOf('acceptance-') !== 0) throw Error('Not an acceptance world');
    var pkg = 'com.merrysnow.tacticalteam.server.';
    var data = Java.loadClass(pkg + 'TeamData').get(server);
    var snapshot = Java.loadClass(pkg + 'Snapshot');
    var boat = Java.loadClass('net.minecraft.world.entity.vehicle.Boat');
    var food = Java.loadClass('net.minecraft.core.component.DataComponents').FOOD;
    var report = {world: world, tick: server.overworld().getGameTime(), levels: [], players: []};
    server.getAllLevels().forEach(function (level) {
        var chunks = level.getChunkSource();
        var result = {dimension: String(level.dimension().location()), loaded: chunks.getLoadedChunksCount(),
            forced: String(level.getForcedChunks()), boats: [], maids: []};
        level.getAllEntities().forEach(function (entity) {
            if (entity instanceof boat) result.boats.push(String(entity.getUUID()));
        });
        data.roster().teams().forEach(function (team) {
            team.maids().forEach(function (ref) {
                var maid = level.getEntity(ref.id());
                if (!maid) return;
                result.maids.push({id: String(ref.id()), owner: String(maid.getOwnerUUID()),
                    pos: String(maid.position()), hp: maid.getHealth(), target: String(maid.getTarget()),
                    portalCooldown: maid.getPortalCooldown(), pathDone: maid.getNavigation().isDone()});
            });
        });
        result.loadedAfterRead = chunks.getLoadedChunksCount();
        report.levels.push(result);
    });
    server.getPlayerList().getPlayers().forEach(function (p) {
        var team = data.roster().team(p.getUUID());
        if (!team) return;
        var state = snapshot.build(p), inv = p.getInventory(), supply = [];
        for (var i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (stack.has(food)) supply.push([i, String(stack.getItem()), stack.getCount()]);
        }
        report.players.push({id: String(p.getUUID()), dimension: String(p.level().dimension().location()),
            team: String(team.id()), members: String(state.get('players')), orders: String(state.get('maids')),
            supply: supply, support: String(state.get('support')), deadlines: String(data.extra().getCompound('support.' + team.id()))});
    });
    return JSON.stringify(report);
})();
