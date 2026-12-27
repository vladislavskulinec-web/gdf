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

public class HunterMob extends ZombieEntity {
    private final ServerBossBar bar = new ServerBossBar(Text.empty(), BossBar.Color.PURPLE, BossBar.Style.PROGRESS);

    public HunterMob(EntityType<? extends ZombieEntity> type, World world) { super(type, world); }

    private boolean isBoss() { return getMaxHealth() >= 80; }
    @Override protected boolean burnsInDaylight() { return false; }
    @Override protected boolean canConvertInWater() { return false; }
    @Override public void setBaby(boolean baby) {}
    @Override public boolean canImmediatelyDespawn(double distance) { return !isBoss(); }

    @Override protected void mobTick() {
        super.mobTick();
        bar.setName(getDisplayName());
        bar.setPercent(getHealth() / getMaxHealth());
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
