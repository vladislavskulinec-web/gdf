package hunter;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class NpcEntity extends PathAwareEntity {
    public NpcEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        setInvulnerable(true);
        setPersistent();
    }
    @Override protected void initGoals() { goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 8f)); }
    @Override public boolean canImmediatelyDespawn(double distance) { return false; }

    @Override protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity p) {
            if (getType() == HunterMod.MASTER) Skills.open(p);
            else if (getType() == HunterMod.TRADER) Skills.shop(p);
            else if (Skills.take(p, Items.ROTTEN_FLESH, 10)) {
                p.giveItemStack(new ItemStack(HunterMod.CORE, 2));
                p.addExperience(50);
                p.sendMessage(Text.literal("Завдання виконано! +2 ядра"));
            } else p.sendMessage(Text.literal("Завдання: принесіть мені 10 гнилої плоті"));
        }
        return ActionResult.SUCCESS;
    }
}
