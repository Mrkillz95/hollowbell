package net.jj.giants.fun;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Grinmask's den: the Mask Shrine of his Glamourwood. A red lacquer dais laid in the ground with a gold rim and a low
 * step round it, his great porcelain mask lying face up on it (red marks, dark eye holes, a grin; the tip of one ear
 * broken off and lying beside it), and nine trails of pink petal sand curling out from it like his tails. Round it a
 * ring of stone lanterns; round the edge red frames hung with porcelain masks, a great gate to the south between two
 * porcelain fox statues, and sunrise trees with wide flat crowns among the flowers.
 */
final class Shrine extends Plan {
    /** the dais's radius, the lanterns' ring and the frames' ring */
    private final double dais, lanterns, frames;
    /** how far the trails curl round on their way out (radians, at the edge) */
    private static final double CURL = 1.1;

    Shrine(int r, double h) {
        super(r, h);
        dais = Math.max(3, r * 0.17);
        lanterns = r * 0.5;
        frames = r * 0.76;
    }

    @Override
    public int reach() {
        // room for the trees' crowns past the edge
        return r + 2 + sc(4, 2);
    }

    @Override
    int top(int dx, int dz) {
        return 0;
    }

    /** the angle of (dx, dz), clockwise from north, 0 to 2 pi */
    private static double angle(double dx, double dz) {
        return (Math.atan2(dx, -dz) + Math.PI * 2) % (Math.PI * 2);
    }

    /** on one of the nine tail trails (how far into it, 0 at its middle line, 1 at its edge), or -1 */
    private double trail(int dx, int dz, double d) {
        if (d <= dais + 0.5 || d > r * 0.82) return -1;
        double out = (d - dais) / (r * 0.82 - dais);
        double half = Math.max(0.7, 1.5 * u) * (1 - 0.6 * out);
        double a = angle(dx, dz) - CURL * out;
        double step = Math.PI * 2 / 9;
        double off = a - Math.round(a / step) * step;
        double across = Math.abs(off) * d;
        return across < half ? across / half : -1;
    }

    /** the mask, laid face up with its brow to the north: 0 none, 1 porcelain, 2 a red mark, 3 a dark hole */
    private int mask(int dx, int dz) {
        double mw = dais * 0.6, ml = dais * 0.66;
        double x = dx, z = dz;
        // (narrowing to a muzzle toward the chin, the south)
        double narrow = z > 0 ? 1 - 0.45 * Math.min(1, z / ml) : 1;
        double ex = x / (mw * narrow), ez = z / ml;
        boolean face = ex * ex + ez * ez <= 1;
        // the ears, up past the brow
        double earH = ml * 0.55;
        for (int side = -1; side <= 1; side += 2) {
            double cx = side * mw * 0.62, top = -ml - earH, base = -ml * 0.55;
            if (z >= top && z <= base) {
                double w = mw * 0.32 * (z - top) / (base - top);
                if (Math.abs(x - cx) <= w + 0.3) face = true;
            }
        }
        if (!face) return 0;
        if (dais < 5) return 1;
        // the eye holes, the nose and the grin
        for (int side = -1; side <= 1; side += 2) {
            double qx = (x - side * mw * 0.38) / Math.max(0.7, mw * 0.17);
            double qz = (z + ml * 0.12) / Math.max(0.6, ml * 0.1);
            if (qx * qx + qz * qz <= 1) return 3;
        }
        if (Math.abs(x) < Math.max(0.6, mw * 0.08) && z > ml * 0.68 && z < ml * 0.86) return 3;
        double grin = ml * 0.42 - (x / mw) * (x / mw) * ml * 0.3;
        if (Math.abs(x) < mw * 0.45 && Math.abs(z - grin) < 0.6) return 3;
        // red marks: a flame on the brow, and a sweep from under each eye out to the cheek
        if (Math.abs(x) < Math.max(0.6, mw * 0.07) && z > -ml * 0.8 && z < -ml * 0.42) return 2;
        double cheek = Math.abs(x) / mw;
        if (cheek > 0.5 && cheek < 0.88 && Math.abs(z - (ml * 0.02 + (cheek - 0.5) * ml * 0.35)) < Math.max(0.6,
                ml * 0.06)) return 2;
        // the ears red inside
        for (int side = -1; side <= 1; side += 2)
            if (z < -ml * 0.85 && Math.abs(x - side * mw * 0.62) < mw * 0.12) return 2;
        return 1;
    }

    @Override
    void ground(int dx, int dz, double d, int f, Builds.Col o) {
        if (d > r + 2) return;
        o.support = b(Blocks.DIRT);
        double k = rnd(dx, dz, 410), n = noise(dx, dz, Math.max(3, 4 * u), 411);
        BlockState s;
        int m = d <= dais ? mask(dx, dz) : 0;
        if (m == 1) s = k < 0.9 ? b(Blocks.CALCITE) : b(Blocks.WHITE_CONCRETE);
        else if (m == 2) s = b(Blocks.RED_CONCRETE);
        else if (m == 3) s = b(Blocks.BLACK_CONCRETE);
        else if (d <= dais - 1) s = k < 0.88 ? b(Blocks.RED_CONCRETE) : b(Blocks.RED_TERRACOTTA);
        else if (d <= dais) s = b(Blocks.GOLD_BLOCK);
        else if (trail(dx, dz, d) >= 0) s = trail(dx, dz, d) > 0.75 && k < 0.5 ? b(Blocks.PINK_CONCRETE)
                : k < 0.85 ? b(Blocks.PINK_TERRACOTTA) : b(Blocks.WHITE_TERRACOTTA);
        else if (n > 0.7) s = k < 0.6 ? b(Blocks.MOSS_BLOCK) : b(Blocks.GRASS_BLOCK);
        else if (n < 0.2) s = k < 0.5 ? b(Blocks.PODZOL) : b(Blocks.GRASS_BLOCK);
        else s = k < 0.94 ? b(Blocks.GRASS_BLOCK) : b(Blocks.COARSE_DIRT);
        if (d > r) s = k < 0.6 ? b(Blocks.GRASS_BLOCK) : b(Blocks.COARSE_DIRT);
        o.set(f, s);
        o.clearAbove(f + 1);
    }

    @Override
    void plan() {
        // flowers and petals in the meadow (none on the trails); cherry petals strewn along the trails
        for (int x = -r; x <= r; x++)
            for (int z = -r; z <= r; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > r || d <= dais + 1.5) continue;
                double k = rnd(x, z, 412);
                if (trail(x, z, d) >= 0) {
                    if (k < 0.08) put(x, 1, z, petals(x, z));
                    continue;
                }
                if (k < 0.13) put(x, 1, z, b(Blocks.SHORT_GRASS));
                else if (k < 0.17) put(x, 1, z, petals(x, z));
                else if (k < 0.2) put(x, 1, z, b(pick(rnd(x, z, 413), Blocks.ALLIUM, Blocks.PINK_TULIP,
                        Blocks.TORCHFLOWER, Blocks.RED_TULIP, Blocks.ORANGE_TULIP)));
                else if (k < 0.207 && d > lanterns) tall(x, z, rnd(x, z, 414) < 0.5 ? Blocks.LILAC : Blocks.PEONY);
            }
        // the step round the dais
        for (int x = -(int) dais - 2; x <= dais + 2; x++)
            for (int z = -(int) dais - 2; z <= dais + 2; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > dais && d <= dais + 1.1) put(x, 1, z, slab(Blocks.RED_NETHER_BRICK_SLAB, false));
            }
        // the tip of one ear, broken off and lying on the dais beside the mask
        if (dais >= 5) put((int) Math.round(dais * 0.62 + 2), 1, (int) Math.round(-dais * 0.95), b(Blocks.CALCITE));
        // the ring of stone lanterns
        int ln = Mth.clamp((int) Math.round(2 * Math.PI * lanterns / Math.max(6, 8 * u)), 6, 18);
        for (var s : ring(ln, lanterns, 0.1, 415)) stoneLantern((int) Math.round(s[0]), (int) Math.round(s[1]));
        // the frames hung with masks, a great gate to the south between two fox statues
        int fn = Mth.clamp((int) Math.round(2 * Math.PI * frames / Math.max(6, 7 * u)), 6, 18);
        double gate = Math.PI;
        for (int i = 0; i < fn; i++) {
            double a = i * Math.PI * 2 / fn + Math.PI / fn;
            if (Math.abs(a - gate) < Math.PI / fn * 1.2) continue;
            frame(Math.sin(a) * frames, -Math.cos(a) * frames, a, false, i);
        }
        double gz = r * 0.9;
        frame(0, gz, gate, true, fn);
        int gh = Math.max(2, sc(3.2, 2)) + 2;
        statue(-gh, (int) Math.round(gz) - 1, 1);
        statue(gh, (int) Math.round(gz) - 1, 2);
        // sunrise trees round the edge (the way south stays open)
        int trees = Mth.clamp((int) Math.round(2 * Math.PI * r * 0.9 / Math.max(10, 10 * u)), 5, 22);
        int t = 0;
        for (var s : ring(trees, r * 0.92, 0.4, 416)) {
            int x = (int) Math.round(s[0]), z = (int) Math.round(s[1]);
            if (Math.abs(angle(x, z) - gate) < 0.35) continue;
            tree(x, z, (int) (s[2] * 1000) + t++);
        }
    }

    private static BlockState petals(int x, int z) {
        return with(with(b(Blocks.PINK_PETALS), BlockStateProperties.FLOWER_AMOUNT, 1 + (int) (rnd(x, z, 417) * 4)),
                BlockStateProperties.HORIZONTAL_FACING, Direction.from2DDataValue((x + z) & 3));
    }

    /** a two-block flower */
    private void tall(int x, int z, Block k) {
        put(x, 1, z, with(b(k), BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        put(x, 2, z, with(b(k), BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
    }

    /** a stone lantern: a post, the light, and a stone cap over it */
    private void stoneLantern(int x, int z) {
        int hh = u >= 1 ? 2 : 1;
        for (int y = 1; y <= hh; y++) put(x, y, z, b(Blocks.STONE_BRICK_WALL));
        put(x, hh + 1, z, b(Blocks.LANTERN));
        put(x, hh + 2, z, slab(Blocks.STONE_BRICK_SLAB, false));
    }

    /** a red frame across the way round the edge, porcelain masks hanging from its beam on short chains */
    private void frame(double fx, double fz, double a, boolean great, int i) {
        int half = great ? Math.max(2, sc(3.2, 2)) : Math.max(1, sc(2, 1));
        int hh = great ? sc(9, 5) : sc(6, 4);
        // (along the beam: across the way out from the middle)
        double tx = Math.cos(a), tz = Math.sin(a);
        for (int side = -1; side <= 1; side += 2) {
            int px = (int) Math.round(fx + tx * half * side), pz = (int) Math.round(fz + tz * half * side);
            for (int y = 1; y <= hh; y++) put(px, y, pz, y == 1 ? b(Blocks.RED_NETHER_BRICKS) : b(Blocks.RED_CONCRETE));
        }
        line(fx - tx * (half + 1), hh, fz - tz * (half + 1), fx + tx * (half + 1), hh, fz + tz * (half + 1), 0,
                (x, y, z) -> b(Blocks.RED_CONCRETE));
        line(fx - tx * (half + 1.6), hh + 1, fz - tz * (half + 1.6), fx + tx * (half + 1.6), hh + 1,
                fz + tz * (half + 1.6), 0, (x, y, z) -> slab(Blocks.DARK_OAK_SLAB, false));
        if (great) line(fx - tx * half, hh - 2, fz - tz * half, fx + tx * half, hh - 2, fz + tz * half, 0,
                (x, y, z) -> b(Blocks.RED_CONCRETE));
        // the masks: one between each pair of posts' worth of beam
        Direction in = Direction.getNearest(-Math.sin(a), 0, Math.cos(a));
        for (int j = -half + 1; j <= half - 1; j++) {
            if (hh < 4) break;
            int mx = (int) Math.round(fx + tx * j), mz = (int) Math.round(fz + tz * j);
            if (great && j % 2 != 0) continue;
            int top = great ? hh - 3 : hh - 1;
            put(mx, top, mz, b(Blocks.CHAIN));
            BlockState face = (i + j) % 3 == 0 ? facing(Blocks.WHITE_GLAZED_TERRACOTTA, in) : b(Blocks.CALCITE);
            put(mx, top - 1, mz, face);
        }
    }

    /** a porcelain fox sitting on a red plinth (an old one has lost an ear, lying at its foot) */
    private void statue(int x, int z, int salt) {
        int ph = Math.max(1, sc(1.2, 1));
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++)
                for (int y = 1; y <= ph; y++)
                    put(x + dx, y, z + dz, y == ph ? b(Blocks.RED_NETHER_BRICKS) : b(Blocks.RED_CONCRETE));
        int y = ph + 1;
        // haunches, chest and head
        put(x, y, z, b(Blocks.CALCITE));
        put(x, y, z - 1, b(Blocks.CALCITE));
        put(x, y + 1, z, b(Blocks.CALCITE));
        put(x, y + 2, z, b(Blocks.CALCITE));
        // its tail curled round its feet
        put(x + 1, y, z, slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
        put(x + 1, y, z - 1, slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
        // the ears, one broken off on the old one
        boolean old = rnd(x, z, 418 + salt) < 0.5;
        put(x - 1, y + 3, z, b(Blocks.WHITE_CANDLE));
        if (!old) put(x + 1, y + 3, z, b(Blocks.WHITE_CANDLE));
        else put(x + 2, 1, z + 1, b(Blocks.WHITE_CANDLE));
        // its muzzle, nose and a red mark
        put(x, y + 2, z - 1, b(Blocks.QUARTZ_BRICKS));
        put(x, y + 1, z - 1, b(Blocks.RED_CONCRETE));
    }

    /** a sunrise tree: a cherry trunk and a wide, flat crown in two tiers */
    private void tree(int x, int z, int salt) {
        int hh = sc(7, 4) + (int) (rnd(salt, 1, 419) * sc(3, 1));
        for (int y = 1; y <= hh; y++) put(x, y, z, log(Blocks.CHERRY_LOG, Direction.Axis.Y));
        double cr = Math.max(2.5, 4 * u) * (0.85 + rnd(salt, 2, 419) * 0.3);
        for (int tier = 0; tier < 2; tier++) {
            double tr = cr * (tier == 0 ? 1 : 0.6);
            int ty = hh - 1 + tier * Math.max(1, sc(1.5, 1));
            ball(x, ty, z, tr, Math.max(1, tr * 0.25), tr, (bx, by, bz) -> {
                double q = rnd(bx, by, bz, 420);
                if (q < 0.1) return null;
                return q < 0.16 ? b(Blocks.SHROOMLIGHT) : leaves(Blocks.CHERRY_LEAVES);
            });
        }
        put(x, hh + Math.max(1, sc(1.5, 1)), z, leaves(Blocks.CHERRY_LEAVES));
        for (int i = 0; i < 5; i++) {
            int fx = x + (int) Math.round((rnd(salt, i, 421) - 0.5) * cr * 2.2);
            int fz = z + (int) Math.round((rnd(salt, i + 9, 421) - 0.5) * cr * 2.2);
            soft(fx, 1, fz, with(b(Blocks.PINK_PETALS), BlockStateProperties.FLOWER_AMOUNT, 4));
        }
    }
}
