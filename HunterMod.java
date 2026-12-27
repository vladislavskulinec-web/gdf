package hunter;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.*;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class HunterMod implements ModInitializer {
    public record Info(String id, float scale, int cores, boolean horns, EntityType<HunterMob> type) {}
    public static final Map<String, Info> MOBS = new LinkedHashMap<>();
    static final List<Item> ITEMS = new ArrayList<>();
    public static Item DASH, ROAR, STORM, FEAR;
    public static Item FANG, HAMMER, FROST_BLADE, WAND, BOOK, GUILD, TEMPLE;
    public static EntityType<ShadowEntity> SHADOW;
    public static EntityType<NpcEntity> MASTER, TRADER, CLERK;
    public static Item CALL, GATE, DUNGEON, POTION, CORE, DAGGER;
    private int ticks;

    static Item item(String name, Item item) {
        ITEMS.add(item);
        return Registry.register(Registries.ITEM, new Identifier("hunter", name), item);
    }

    static void mob(String id, double hp, double damage, float scale, int cores, int c1, int c2, boolean horns) {
        EntityType<HunterMob> type = Registry.register(Registries.ENTITY_TYPE, new Identifier("hunter", id),
            FabricEntityTypeBuilder.<HunterMob>create(SpawnGroup.MONSTER, (t, w) -> new HunterMob(t, w))
                .dimensions(EntityDimensions.fixed(0.6f * scale, 1.95f * scale)).build());
        FabricDefaultAttributeRegistry.register(type, ZombieEntity.createZombieAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, hp).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, damage));
        MOBS.put(id, new Info(id, scale, cores, horns, type));
        item(id + "_spawn_egg", new SpawnEggItem(type, c1, c2, new Item.Settings()));
    }

    static EntityType<NpcEntity> npc(String id) {
        EntityType<NpcEntity> type = Registry.register(Registries.ENTITY_TYPE, new Identifier("hunter", id),
            FabricEntityTypeBuilder.<NpcEntity>create(SpawnGroup.MISC, (t, w) -> new NpcEntity(t, w))
                .dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
        FabricDefaultAttributeRegistry.register(type, net.minecraft.entity.mob.MobEntity.createMobAttributes());
        item(id + "_spawn_egg", new SpawnEggItem(type, 0x3355aa, 0xeeddbb, new Item.Settings()));
        return type;
    }

    static void spawn(ServerWorld world, String id, BlockPos pos) {
        MOBS.get(id).type().spawn(world, pos, SpawnReason.EVENT);
    }

    static void rift(ServerWorld world, BlockPos pos) {
        String[] bosses = {"sand", "knight", "abyss", "ice_lord", "ant_king", "jade_warden"};
        spawn(world, bosses[world.random.nextInt(bosses.length)], pos);
    }

    static int level(ServerPlayerEntity p) {
        return p.getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(Stats.MOB_KILLS)) / 5 + 1;
    }

    @Override
    public void onInitialize() {
        CALL = item("shadow_call", new HunterItem(HunterItem.Kind.CALL));
        GATE = item("gate_key", new HunterItem(HunterItem.Kind.GATE));
        DUNGEON = item("dungeon_key", new HunterItem(HunterItem.Kind.DUNGEON));
        POTION = item("mana_potion", new HunterItem(HunterItem.Kind.POTION));
        CORE = item("rift_core", new Item(new Item.Settings()));
        DAGGER = item("shadow_dagger", new SwordItem(ToolMaterials.NETHERITE, 4, -2.0f, new Item.Settings()));
        mob("goblin", 24, 4, 0.75f, 0, 0x3c6437, 0xff1e1e, false);
        mob("frost", 30, 5, 1.0f, 0, 0x6e96be, 0x1428ff, false);
        mob("sand", 80, 7, 1.3f, 2, 0xc2a05a, 0xff3c00, true);
        mob("knight", 150, 9, 1.4f, 3, 0xc8c8be, 0x3cdcff, true);
        mob("abyss", 250, 12, 1.8f, 4, 0x2d1946, 0xff00c8, true);
        mob("ice_lord", 300, 12, 1.6f, 5, 0x96c8f0, 0xffffff, true);
        mob("ant_king", 400, 15, 1.9f, 7, 0x5a1414, 0xffd200, true);

        FANG = item("venom_fang", new Weapon(3, -1.6f, StatusEffects.POISON));
        HAMMER = item("guard_hammer", new Weapon(9, -3.2f, StatusEffects.WEAKNESS));
        FROST_BLADE = item("frost_blade", new Weapon(6, -2.4f, StatusEffects.SLOWNESS));
        WAND = item("shadow_wand", new HunterItem(HunterItem.Kind.WAND));
        BOOK = item("system_book", new HunterItem(HunterItem.Kind.BOOK));
        GUILD = item("guild_plan", new HunterItem(HunterItem.Kind.GUILD));
        TEMPLE = item("temple_plan", new HunterItem(HunterItem.Kind.TEMPLE));
        SHADOW = Registry.register(Registries.ENTITY_TYPE, new Identifier("hunter", "shadow"),
            FabricEntityTypeBuilder.<ShadowEntity>create(SpawnGroup.CREATURE, (t, w) -> new ShadowEntity(t, w))
                .dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
        FabricDefaultAttributeRegistry.register(SHADOW, ZombieEntity.createZombieAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 40).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8));
        item("shadow_spawn_egg", new SpawnEggItem(SHADOW, 0x140c24, 0xa070ff, new Item.Settings()));
        mob("jade_warden", 350, 13, 1.5f, 6, 0x1f8f7a, 0xf2f0d8, false);
        DASH = item("rune_dash", new Rune(0));
        ROAR = item("rune_roar", new Rune(1));
        STORM = item("rune_storm", new Rune(2));
        FEAR = item("rune_fear", new Rune(3));
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(s -> Portals.LIST.clear());
        MASTER = npc("master");
        TRADER = npc("trader");
        CLERK = npc("clerk");
        net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) ->
            oldPlayer.getCommandTags().forEach(newPlayer::addCommandTag));

        Registry.register(Registries.ITEM_GROUP, new Identifier("hunter", "main"), FabricItemGroup.builder()
            .icon(() -> new ItemStack(DAGGER)).displayName(Text.translatable("itemGroup.hunter"))
            .entries((context, entries) -> ITEMS.forEach(entries::add)).build());

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.player;
            if (p.addCommandTag("hunter_book")) p.giveItemStack(new ItemStack(BOOK));
            if (p.addCommandTag("hunter_init")) {
                // стартова локація: лише для нового гравця і один раз на світ
                if (server.getScoreboard().getNullableObjective("hunter_start") == null) {
                    server.getScoreboard().addObjective("hunter_start", net.minecraft.scoreboard.ScoreboardCriterion.DUMMY,
                        Text.literal("start"), net.minecraft.scoreboard.ScoreboardCriterion.RenderType.INTEGER);
                    ServerWorld over = server.getOverworld();
                    over.getChunk(over.getSpawnPos());
                    BlockPos start = over.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, over.getSpawnPos());
                    Structures.guild(over, start);
                    p.requestTeleport(start.getX() + 0.5, start.getY(), start.getZ() - 1.5);
                }
                p.giveItemStack(new ItemStack(FEAR));
                p.giveItemStack(new ItemStack(CALL));
                p.giveItemStack(new ItemStack(GATE));
                p.giveItemStack(new ItemStack(DUNGEON));
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Portals.tick();
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList())
                if (p.age == 60 && Skills.classOf(p) < 0) Skills.open(p);
            if (++ticks % 100 != 0) return;
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                int level = level(p);
                p.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH)
                    .setBaseValue(20 + Math.min(level - 1, 20) + (Skills.has(p, 0, 0) ? 4 : 0));
                Skills.apply(p);
                if (ticks % 3600 == 0 && !p.isSpectator()) Portals.open(p);
            }
        });
    }
}
