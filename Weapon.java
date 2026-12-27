package hunter;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;

public class Weapon extends SwordItem {
    private final StatusEffect effect;
    public Weapon(int damage, float speed, StatusEffect effect) {
        super(ToolMaterials.NETHERITE, damage, speed, new Settings());
        this.effect = effect;
    }
    @Override public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addStatusEffect(new StatusEffectInstance(effect, 80, 1), attacker);
        return super.postHit(stack, target, attacker);
    }
}
