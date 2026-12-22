package com.merrysnow.tacticalteam.mixin;

import com.merrysnow.tacticalteam.server.LimitlessVehicle;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "org.ywzj.vehicle.vehicle.part.WeaponUnit", remap = false)
public abstract class LimitlessStationMixin implements LimitlessVehicle.Station {
    @Shadow @Final public List<?> indexedWeapons;
    @Shadow public boolean rotByAim;
    @Shadow public abstract List<?> getSubWeaponUnits();
    @Shadow public abstract Optional<?> getCurrentWeapon();
    @Shadow public abstract void aim(Vec3 point);
    @Shadow public abstract List<?> aimContexts();
    @Shadow public abstract void shoot(int index, List<?> rays, LivingEntity operator);

    @Override public LimitlessVehicle.Gun tacticalteam$gun() {
        if (getClass() != LimitlessStationMixin.class || !rotByAim || indexedWeapons.size() != 1
                || !getSubWeaponUnits().isEmpty() || getCurrentWeapon().orElse(null) != indexedWeapons.getFirst()) return null;
        return indexedWeapons.getFirst() instanceof LimitlessVehicle.Gun gun ? gun : null;
    }
    @Override public void tacticalteam$aim(Vec3 point) { aim(point); }
    @Override public List<?> tacticalteam$rays() { return aimContexts(); }
    @Override public void tacticalteam$shoot(List<?> rays, LivingEntity operator) { shoot(0, rays, operator); }
}
