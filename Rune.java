package hunter;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

// активні навички: 0 ривок, 1 клич, 2 буря, 3 жах
public class Rune extends Item {
    private final int type;
    public Rune(int type) { super(new Settings().maxCount(1)); this.type = type; }

    @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!(world instanceof ServerWorld w)) return TypedActionResult.success(stack);
        if (type == 0) {
            Vec3d look = user.getRotationVector();
            user.setVelocity(look.x * 2.2, 0.35, look.z * 2.2);
            user.velocityModified = true;
            effect(user, StatusEffects.INVISIBILITY, 80);
            w.spawnParticles(ParticleTypes.LARGE_SMOKE, user.getX(), user.getY() + 1, user.getZ(), 40, 0.4, 0.8, 0.4, 0.02);
        } else {
            for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, user.getBoundingBox().expand(9),
                    m -> m instanceof Monster && !(m instanceof ShadowEntity))) {
                if (type == 1) { e.damage(user.getDamageSources().playerAttack(user), 8); effect(e, StatusEffects.WEAKNESS, 120); }
                if (type == 2) e.damage(user.getDamageSources().magic(), 14);
                if (type == 3) { effect(e, StatusEffects.SLOWNESS, 160); effect(e, StatusEffects.WEAKNESS, 160); }
                w.spawnParticles(type == 2 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.SOUL, e.getX(), e.getY() + 1, e.getZ(), 20, 0.3, 0.6, 0.3, 0.05);
            }
            if (type == 1) effect(user, StatusEffects.RESISTANCE, 120);
        }
        user.getItemCooldownManager().set(this, 200);
        return TypedActionResult.success(stack);
    }
    private static void effect(LivingEntity e, StatusEffect s, int time) { e.addStatusEffect(new StatusEffectInstance(s, time, 1)); }
}
