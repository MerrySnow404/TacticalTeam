package com.merrysnow.tacticalteam.server;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public record DroneKit(int bits) {
    public enum Module { RECON, LURE, MEDIC, EMP, BLAST, FLASH }
    public enum Skill { RANGE, BATTERY, SPEED, STEALTH, OPTICS, RECOVERY }
    public static final int CONFIGURE = -1, FIRE = 65, ZOOM = 70, UPGRADE = 100;
    private static final String KEY = "tacticalteam:airframe";

    public static DroneKit read(ItemStack stack) {
        return new DroneKit(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(KEY));
    }

    public int rank(Skill skill) { return bits >> (skill.ordinal() * 2) & 3; }
    public int range() { return DroneFlight.RANGE + 12 * rank(Skill.RANGE); }
    public int duration() { return DroneFlight.BATTERY + 600 * rank(Skill.BATTERY); }
    public double speed() { return DroneFlight.SPEED + 0.06 * rank(Skill.SPEED); }
    public int noise() { return 10 - 3 * rank(Skill.STEALTH); }
    public int zoomSteps() { return Math.min(3, 1 + rank(Skill.OPTICS)); }
    public boolean thermal() { return rank(Skill.OPTICS) > 0; }
    public int scanRange() { return 32 + 8 * rank(Skill.OPTICS); }
    public int cooldown(int ticks) { return ticks * (10 - 2 * rank(Skill.RECOVERY)) / 10; }
    public Module module() {
        int index = bits >>> 20 & 7;
        return index < Module.values().length && unlocked(Module.values()[index]) ? Module.values()[index] : Module.RECON;
    }
    public boolean unlocked(Module module) { return module == Module.RECON || (bits & (1 << (12 + module.ordinal()))) != 0; }
    public int cost(int command) {
        if (command >= UPGRADE && command < UPGRADE + Skill.values().length) {
            int rank = rank(Skill.values()[command - UPGRADE]);
            return rank == 3 ? -1 : rank + 1;
        }
        if (command < 0 || command >= Module.values().length) return -1;
        return unlocked(Module.values()[command]) ? 0 : 3;
    }

    public DroneKit change(int command) {
        if (cost(command) < 0) return this;
        if (command >= UPGRADE) return new DroneKit(bits + (1 << ((command - UPGRADE) * 2)));
        return new DroneKit((bits & 0xfffff) | (1 << (12 + command)) | (command << 20));
    }

    void configure(ServerPlayer player, int command) {
        int cost = cost(command);
        if (cost < 0 || !player.isCreative() && player.experienceLevel < cost) return;
        DroneKit updated = change(command);
        if (cost > 0 && !player.isCreative()) player.giveExperienceLevels(-cost);
        CustomData.update(DataComponents.CUSTOM_DATA, player.getMainHandItem(), tag -> tag.putInt(KEY, updated.bits));
    }
}
