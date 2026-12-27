package hunter;

import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class HunterItem extends Item {
    public enum Kind { CALL, GATE, DUNGEON, POTION, WAND, BOOK, GUILD, TEMPLE }
    private final Kind kind;

    public HunterItem(Kind kind) {
        super(new Item.Settings().maxCount(kind == Kind.CALL || kind == Kind.WAND || kind == Kind.BOOK ? 1 : 16));
        this.kind = kind;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!(world instanceof ServerWorld server)) return TypedActionResult.success(stack);
        BlockPos pos = user.getBlockPos();
        switch (kind) {
            case CALL -> {
                int count = Skills.has(user, 2, 2) ? 3 : 1;
                for (int i = 0; i < count; i++) HunterMod.SHADOW.spawn(server, pos.add(i - count / 2, 0, 1), SpawnReason.EVENT);
                user.getItemCooldownManager().set(this, 1200);
            }
            case BOOK -> Skills.open((ServerPlayerEntity) user);
            case WAND -> {
                float damage = Skills.has(user, 2, 1) ? 14f : 8f;
                for (int i = 1; i <= 16; i++) {
                    Vec3d v = user.getEyePos().add(user.getRotationVector().multiply(i));
                    server.spawnParticles(ParticleTypes.WITCH, v.x, v.y, v.z, 4, 0.1, 0.1, 0.1, 0);
                    server.getEntitiesByClass(LivingEntity.class, new Box(v, v).expand(0.8),
                            e -> e != user && !(e instanceof ShadowEntity) && !(e instanceof NpcEntity))
                        .forEach(e -> e.damage(user.getDamageSources().magic(), damage));
                }
                user.getItemCooldownManager().set(this, 30);
            }
            case GUILD -> {
                Structures.guild(server, pos.offset(user.getHorizontalFacing(), 8));
                stack.decrement(1);
            }
            case TEMPLE -> {
                Structures.temple(server, pos.offset(user.getHorizontalFacing(), 14));
                stack.decrement(1);
            }
            case POTION -> {
                user.getItemCooldownManager().remove(HunterMod.CALL);
                user.heal(10);
                stack.decrement(1);
            }
            case GATE -> {
                HunterMod.rift(server, pos.offset(user.getHorizontalFacing(), 6).up());
                stack.decrement(1);
            }
            case DUNGEON -> {
                if (pos.getY() - 14 <= server.getBottomY()) {
                    user.sendMessage(Text.literal("Тут занадто глибоко"), true);
                    return TypedActionResult.fail(stack);
                }
                build(server, pos.down(12));
                stack.decrement(1);
                user.sendMessage(Text.literal("Підземелля під вами. Спускайтеся драбиною."), false);
            }
        }
        return TypedActionResult.success(stack);
    }

    // три зали вздовж осі Z, вхід драбиною
    private static void build(ServerWorld w, BlockPos o) {
        for (int x = -6; x <= 6; x++)
            for (int y = -1; y <= 6; y++)
                for (int z = -2; z <= 36; z++) {
                    boolean shell = Math.abs(x) == 6 || y == -1 || y == 6 || z == -2 || z == 36;
                    boolean wall = (z == 11 || z == 23) && !(Math.abs(x) <= 1 && y <= 2);
                    boolean lamp = y == -1 && Math.abs(x) == 4 && Math.floorMod(z, 6) == 3;
                    w.setBlockState(o.add(x, y, z), (lamp ? Blocks.SEA_LANTERN
                        : shell || wall ? Blocks.DEEPSLATE_BRICKS : Blocks.AIR).getDefaultState());
                }
        for (int y = 0; y <= 12; y++) {
            w.setBlockState(o.add(0, y, -2), Blocks.DEEPSLATE_BRICKS.getDefaultState());
            w.setBlockState(o.add(0, y, -1), Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, Direction.SOUTH));
        }
        for (int x = -3; x <= 3; x += 3) {
            HunterMod.spawn(w, "goblin", o.add(x, 0, 8));
            HunterMod.spawn(w, "frost", o.add(x, 0, 19));
        }
        HunterMod.rift(w, o.add(0, 0, 30));
        BlockPos chest = o.add(0, 0, 35);
        w.setBlockState(chest, Blocks.CHEST.getDefaultState());
        if (w.getBlockEntity(chest) instanceof ChestBlockEntity c) {
            c.setStack(11, new ItemStack(HunterMod.CORE, 5));
            c.setStack(13, new ItemStack(Items.DIAMOND, 8));
            c.setStack(15, new ItemStack(HunterMod.POTION, 3));
        }
    }
}
