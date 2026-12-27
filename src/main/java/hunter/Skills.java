package hunter;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import java.util.function.IntConsumer;

public class Skills {
    static final String[] CLASSES = {"Воїн", "Вбивця", "Маг"};
    static final Item[] ICONS = {Items.IRON_SWORD, Items.FEATHER, Items.BLAZE_ROD};
    static final String[][] NAMES = {
        {"Стійкість: +4 здоров'я", "Сила", "Бастіон: опір"},
        {"Легкий крок: швидкість", "Нічний зір", "Смертельний удар: сила II"},
        {"Регенерація", "Потужний жезл", "Повелитель: 3 тіні"}};

    static int classOf(PlayerEntity p) {
        for (int i = 0; i < 3; i++) if (p.getCommandTags().contains("class" + i)) return i;
        return -1;
    }
    static boolean has(PlayerEntity p, int c, int tier) { return p.getCommandTags().contains("skill" + c + "_" + tier); }

    static int points(ServerPlayerEntity p) {
        int spent = (int) p.getCommandTags().stream().filter(t -> t.startsWith("skill")).count();
        return HunterMod.level(p) - 1 - spent;
    }

    static void apply(ServerPlayerEntity p) {
        if (has(p, 0, 1)) give(p, StatusEffects.STRENGTH, 0);
        if (has(p, 0, 2)) give(p, StatusEffects.RESISTANCE, 0);
        if (has(p, 1, 0)) give(p, StatusEffects.SPEED, 0);
        if (has(p, 1, 1)) p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 320, 0, true, false));
        if (has(p, 1, 2)) give(p, StatusEffects.STRENGTH, 1);
        if (has(p, 2, 0)) give(p, StatusEffects.REGENERATION, 0);
    }
    private static void give(ServerPlayerEntity p, StatusEffect effect, int power) {
        p.addStatusEffect(new StatusEffectInstance(effect, 140, power, true, false));
    }

    static ItemStack icon(Item item, String name) {
        ItemStack s = new ItemStack(item);
        s.setCustomName(Text.literal(name));
        return s;
    }

    // меню-скриня: клік по предмету викликає дію, забрати предмет не можна
    static void menu(ServerPlayerEntity p, String title, SimpleInventory inv, IntConsumer click) {
        p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, playerInv, player) ->
            new Menu(id, playerInv, inv, click), Text.literal(title)));
    }

    static class Menu extends GenericContainerScreenHandler {
        private final IntConsumer click;
        Menu(int id, PlayerInventory playerInv, SimpleInventory inv, IntConsumer click) {
            super(ScreenHandlerType.GENERIC_9X3, id, playerInv, inv, 3);
            this.click = click;
        }
        @Override public void onSlotClick(int slot, int button, SlotActionType type, PlayerEntity player) {
            if (slot >= 0 && slot < 27) click.accept(slot);
        }
        @Override public ItemStack quickMove(PlayerEntity player, int slot) { return ItemStack.EMPTY; }
    }

    static void open(ServerPlayerEntity p) {
        SimpleInventory inv = new SimpleInventory(27);
        int c = classOf(p);
        if (c < 0) {
            for (int i = 0; i < 3; i++) inv.setStack(11 + i * 2, icon(ICONS[i], "Клас: " + CLASSES[i]));
        } else {
            inv.setStack(4, icon(ICONS[c], CLASSES[c] + " | рівень " + HunterMod.level(p) + " | очки: " + points(p)));
            for (int t = 0; t < 3; t++)
                inv.setStack(11 + t * 2, icon(has(p, c, t) ? Items.LIME_DYE : Items.GRAY_DYE,
                    NAMES[c][t] + (has(p, c, t) ? " (вивчено)" : " (1 очко)")));
            inv.setStack(12, icon(Items.ARROW, "->"));
            inv.setStack(14, icon(Items.ARROW, "->"));
        }
        menu(p, "Система: дерево навичок", inv, slot -> {
            if (slot != 11 && slot != 13 && slot != 15) return;
            int i = (slot - 11) / 2;
            int cls = classOf(p);
            if (cls < 0) {
                p.addCommandTag("class" + i);
                p.giveItemStack(new ItemStack(new Item[]{HunterMod.ROAR, HunterMod.DASH, HunterMod.STORM}[i]));
            }
            else if (!has(p, cls, i)) {
                if (i > 0 && !has(p, cls, i - 1)) p.sendMessage(Text.literal("Спочатку вивчіть попередню навичку"), true);
                else if (points(p) < 1) p.sendMessage(Text.literal("Немає очок. Кожні 5 вбитих мобів = 1 рівень"), true);
                else p.addCommandTag("skill" + cls + "_" + i);
            }
            open(p);
        });
    }

    static void shop(ServerPlayerEntity p) {
        Item[] goods = {HunterMod.POTION, HunterMod.DAGGER, HunterMod.FANG, HunterMod.HAMMER, HunterMod.FROST_BLADE,
            HunterMod.WAND, HunterMod.GUILD, HunterMod.TEMPLE};
        int[] cost = {1, 5, 6, 8, 10, 8, 3, 6};
        SimpleInventory inv = new SimpleInventory(27);
        for (int i = 0; i < goods.length; i++)
            inv.setStack(i + 9, icon(goods[i], goods[i].getName().getString() + " — ядер: " + cost[i]));
        menu(p, "Торговець", inv, slot -> {
            int i = slot - 9;
            if (i < 0 || i >= goods.length) return;
            if (take(p, HunterMod.CORE, cost[i])) p.giveItemStack(new ItemStack(goods[i]));
            else p.sendMessage(Text.literal("Бракує ядер розлому"), true);
        });
    }

    static boolean take(ServerPlayerEntity p, Item item, int count) {
        if (p.getInventory().count(item) < count) return false;
        p.getInventory().remove(s -> s.isOf(item), count, p.playerScreenHandler.getCraftingInput());
        return true;
    }
}
