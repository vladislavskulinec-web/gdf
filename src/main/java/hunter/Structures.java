package hunter;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class Structures {
    private static void set(ServerWorld w, BlockPos o, int x, int y, int z, Block block) {
        w.setBlockState(o.add(x, y, z), block.getDefaultState());
    }

    static void guild(ServerWorld w, BlockPos o) {
        for (int x = -5; x <= 5; x++)
            for (int z = -5; z <= 5; z++)
                for (int y = -1; y <= 5; y++) {
                    boolean side = Math.abs(x) == 5 || Math.abs(z) == 5;
                    boolean corner = Math.abs(x) == 5 && Math.abs(z) == 5;
                    boolean door = y < 3 && y >= 0 && Math.abs(x) <= 1 && Math.abs(z) == 5;
                    Block b = y == -1 ? Blocks.POLISHED_ANDESITE : y == 5 ? Blocks.DARK_OAK_PLANKS
                        : corner ? Blocks.DARK_OAK_LOG : side && !door ? (y == 2 ? Blocks.GLASS : Blocks.STONE_BRICKS) : Blocks.AIR;
                    set(w, o, x, y, z, b);
                }
        for (int x = -3; x <= 3; x += 6) for (int z = -3; z <= 3; z += 6) set(w, o, x, 4, z, Blocks.SHROOMLIGHT);
        HunterMod.MASTER.spawn(w, o.add(-3, 0, 0), SpawnReason.EVENT);
        HunterMod.TRADER.spawn(w, o.add(3, 0, 0), SpawnReason.EVENT);
        HunterMod.CLERK.spawn(w, o.add(0, 0, 3), SpawnReason.EVENT);
    }

    static void temple(ServerWorld w, BlockPos o) {
        for (int x = -9; x <= 9; x++)
            for (int z = -9; z <= 9; z++) {
                for (int y = 0; y <= 9; y++) set(w, o, x, y, z, Blocks.AIR);
                set(w, o, x, -1, z, (x + z) % 2 == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.SMOOTH_STONE);
            }
        for (int x = -8; x <= 8; x += 16)
            for (int z = -8; z <= 8; z += 4) {
                for (int y = 0; y < 7; y++) set(w, o, x, y, z, Blocks.QUARTZ_PILLAR);
                set(w, o, x, 7, z, Blocks.SEA_LANTERN);
            }
        // кам'яні статуї
        for (int x = -5; x <= 5; x += 10) {
            for (int y = 0; y < 6; y++) set(w, o, x, y, 6, Blocks.STONE_BRICKS);
            set(w, o, x - 1, 4, 6, Blocks.STONE_BRICKS);
            set(w, o, x + 1, 4, 6, Blocks.STONE_BRICKS);
            set(w, o, x, 6, 6, Blocks.CHISELED_STONE_BRICKS);
        }
        HunterMod.spawn(w, "knight", o.add(-3, 0, 4));
        HunterMod.spawn(w, "knight", o.add(3, 0, 4));
        HunterMod.spawn(w, "ant_king", o.add(0, 0, 6));
    }
}
