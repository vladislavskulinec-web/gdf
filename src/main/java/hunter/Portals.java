package hunter;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import org.joml.Vector3f;

public class Portals {
    static final String[] RANK = {"E", "C", "B", "A", "S"};
    static final Formatting[] TEXT = {Formatting.WHITE, Formatting.GREEN, Formatting.BLUE, Formatting.LIGHT_PURPLE, Formatting.RED};
    static final int[] COLOR = {0xdddddd, 0x33dd55, 0x3377ff, 0xbb33ff, 0xff2222};
    static final float[] BOSS = {0f, 0.2f, 0.35f, 0.6f, 1f};

    static class Portal {
        ServerWorld world; BlockPos pos; int rank, age;
        Portal(ServerWorld w, BlockPos p, int r) { world = w; pos = p; rank = r; }
    }
    static final List<Portal> LIST = new ArrayList<>();

    static void open(ServerPlayerEntity p) {
        if (LIST.size() >= 3) return;
        ServerWorld w = p.getServerWorld();
        int x = w.random.nextBetween(10, 18) * (w.random.nextBoolean() ? 1 : -1);
        int z = w.random.nextBetween(-18, 18);
        BlockPos pos = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockPos().add(x, 0, z));
        int rank = Math.min(4, w.random.nextInt(2 + Math.min(3, HunterMod.level(p) / 5)));
        LIST.add(new Portal(w, pos, rank));
        p.sendMessage(Text.literal("[Система] Відкрився портал рангу " + RANK[rank] + ": " + pos.getX() + " " + pos.getY() + " " + pos.getZ())
            .formatted(TEXT[rank]));
    }

    static void tick() {
        LIST.removeIf(q -> {
            q.age++;
            if (q.age % 4 == 0) {
                int c = COLOR[q.rank];
                DustParticleEffect dust = new DustParticleEffect(new Vector3f((c >> 16) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), 1.8f);
                for (int i = 0; i < 24; i++) {
                    double a = i * Math.PI / 12;
                    q.world.spawnParticles(dust, q.pos.getX() + 0.5 + Math.cos(a) * 1.3, q.pos.getY() + 1.8 + Math.sin(a) * 1.8,
                        q.pos.getZ() + 0.5, 1, 0, 0, 0, 0);
                }
                q.world.spawnParticles(dust, q.pos.getX() + 0.5, q.pos.getY() + 1.8, q.pos.getZ() + 0.5, 15, 0.5, 0.8, 0.05, 0);
            }
            // три хвилі, потім портал зникає
            if (q.age == 100 || q.age == 400 || q.age == 700) {
                for (int i = 0; i < 2 + q.rank; i++)
                    HunterMod.spawn(q.world, q.world.random.nextBoolean() ? "goblin" : "frost", q.pos);
                if (q.age == 700 && q.world.random.nextFloat() < BOSS[q.rank]) HunterMod.rift(q.world, q.pos);
            }
            return q.age > 720;
        });
    }
}
