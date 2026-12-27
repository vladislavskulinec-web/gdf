package hunter;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public class ShadowEntity extends ZombieEntity {
    public ShadowEntity(EntityType<? extends ZombieEntity> type, World world) { super(type, world); }

    @Override protected void initCustomGoals() {
        goalSelector.add(2, new MeleeAttackGoal(this, 1.2, false));
        goalSelector.add(7, new WanderAroundFarGoal(this, 1.0));
        targetSelector.add(1, new ActiveTargetGoal<>(this, MobEntity.class, 10, true, false,
            (LivingEntity e) -> e instanceof Monster && !(e instanceof ShadowEntity)));
    }
    @Override protected boolean burnsInDaylight() { return false; }
    @Override protected boolean canConvertInWater() { return false; }
    @Override public void setBaby(boolean baby) {}

    @Override public void tick() {
        super.tick();
        if (getWorld() instanceof ServerWorld w) {
            if (age % 5 == 0) w.spawnParticles(ParticleTypes.WITCH, getX(), getY() + 0.2, getZ(), 2, 0.3, 0.1, 0.3, 0);
            if (age >= 1200) discard();
        }
    }
}
