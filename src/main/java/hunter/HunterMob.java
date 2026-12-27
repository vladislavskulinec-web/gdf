package hunter;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class HunterMob extends ZombieEntity {
    private final ServerBossBar bar = new ServerBossBar(Text.empty(), BossBar.Color.PURPLE, BossBar.Style.PROGRESS);

    public HunterMob(EntityType<? extends ZombieEntity> type, World world) { super(type, world); }

    private String kind() { return Registries.ENTITY_TYPE.getId(getType()).getPath(); }

    private BossBar.Color color() {
        return switch (kind()) {
            case "sand" -> BossBar.Color.YELLOW;
            case "knight" -> BossBar.Color.WHITE;
            case "ice_lord" -> BossBar.Color.BLUE;
            case "ant_king" -> BossBar.Color.RED;
            case "jade_warden" -> BossBar.Color.GREEN;
            default -> BossBar.Color.PURPLE;
        };
    }

    private void ability(LivingEntity t) {
        ServerWorld w = (ServerWorld) getWorld();
        Vec3d to = t.getPos().subtract(getPos()).normalize();
        switch (kind()) {
            case "goblin" -> { setVelocity(to.x, 0.5, to.z); velocityModified = true; }
            case "knight" -> { setVelocity(to.x * 1.8, 0.2, to.z * 1.8); velocityModified = true; }
            case "frost" -> hex(t, StatusEffects.SLOWNESS, 60);
            case "sand" -> hex(t, StatusEffects.BLINDNESS, 60);
            case "abyss" -> { hex(t, StatusEffects.WITHER, 80); t.setVelocity(-to.x, 0.4, -to.z); t.velocityModified = true; }
            case "ice_lord" -> { hex(t, StatusEffects.SLOWNESS, 120); t.damage(getDamageSources().magic(), 6); }
            case "ant_king" -> { hex(t, StatusEffects.POISON, 100); HunterMod.spawn(w, "goblin", getBlockPos()); }
            case "jade_warden" -> { t.damage(getDamageSources().magic(), 8); t.setVelocity(0, 0.9, 0); t.velocityModified = true; heal(10); }
            default -> {}
        }
        w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, t.getX(), t.getY() + 1, t.getZ(), 25, 0.4, 0.6, 0.4, 0.02);
    }
    private void hex(LivingEntity t, StatusEffect e, int time) { t.addStatusEffect(new StatusEffectInstance(e, time, 1), this); }

    private boolean isBoss() { return getMaxHealth() >= 80; }
    @Override protected boolean burnsInDaylight() { return false; }
    @Override protected boolean canConvertInWater() { return false; }
    @Override public void setBaby(boolean baby) {}
    @Override public boolean canImmediatelyDespawn(double distance) { return !isBoss(); }

    @Override protected void mobTick() {
        super.mobTick();
        bar.setName(getDisplayName());
        bar.setPercent(getHealth() / getMaxHealth());
        bar.setColor(color());
        if (age % 100 == 0 && getTarget() != null && squaredDistanceTo(getTarget()) < 144) ability(getTarget());
    }
    @Override public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        if (isBoss()) bar.addPlayer(player);
    }
    @Override public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        bar.removePlayer(player);
    }
    @Override public void onDeath(DamageSource source) {
        super.onDeath(source);
        for (HunterMod.Info info : HunterMod.MOBS.values())
            if (!getWorld().isClient && info.type() == getType() && info.cores() > 0)
                dropStack(new ItemStack(HunterMod.CORE, info.cores()));
    }
}
