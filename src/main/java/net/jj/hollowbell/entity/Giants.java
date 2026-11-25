package net.jj.hollowbell.entity;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.jj.hollowbell.HollowbellMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import org.jetbrains.annotations.Nullable;

/**
 * The giants: the eleven of them (Pitchgut, the Furrowmaw, the Cerberus, the Hollowbell, the Lantern Willow,
 * Wreckback, the Swarmforge, the Gloamwick, the Hearthstride, Tickmoor and Grinmask). They all follow the same rules
 * with each other: a blow from one giant lands on another by the other's own armour against giants, and none of
 * them ever picks another up, swallows it or drags it about. Each one tags itself {@link #TAG}; the ids below catch
 * the others even from older versions that don't.
 */
public final class Giants {
    private Giants() {}

    /** the scoreboard tag every giant (and each part of one) carries */
    public static final String TAG = "jj_giant";
    /** the tag a giant's small helpers carry (the Hollowbell's bellings, the Willow's mudlings, the Swarmforge's
     *  robots, ...): their blows count as their giant's */
    public static final String KIN = "jj_giant_kin";

    private static final Set<String> IDS = Set.of(
            "mountain_breathes:mountain", "mountain_breathes:mountain_part",
            "furrowmaw:furrowmaw", "furrowmaw:furrowmaw_part",
            "fire_ice_cerberus:cerberus", "fire_ice_cerberus:cerberus_part",
            "hollowbell:hollowbell", "lanternwillow:lanternwillow",
            "wreckback:wreckback", "swarmforge:swarmforge",
            "gloamwick:gloamwick",
            "hearthstride:hearthstride",
            "tickmoor:tickmoor",
            "grinmask:grinmask");
    private static final Set<String> MODS = Set.of(
            "mountain_breathes",
            "furrowmaw",
            "fire_ice_cerberus",
            "hollowbell",
            "lanternwillow",
            "wreckback",
            "swarmforge",
            "gloamwick",
            "hearthstride",
            "tickmoor",
            "grinmask");

    /** one of the giants, or a part of one */
    public static boolean isGiant(@Nullable Entity e) {
        if (e == null) return false;
        if (e.getTags().contains(TAG)) return true;
        return IDS.contains(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString());
    }

    /** who is really behind a blow: the one who threw or shot it, if it was thrown or shot */
    public static @Nullable Entity behind(DamageSource src) {
        Entity e = src.getEntity();
        if (e == null) e = src.getDirectEntity();
        for (int i = 0; i < 3 && e != null; i++) {
            Entity owner =
                    e instanceof Projectile p ? p.getOwner() : e instanceof TraceableEntity t ? t.getOwner() : null;
            if (owner == null || owner == e) break;
            e = owner;
        }
        return e;
    }

    /**
     * The tag each giant's helpers carry, followed by their giant's id (jj_giant_of:&lt;uuid&gt;): the same in all eleven
     * mods, so a giant hurt by another's helper holds it against that giant.
     */
    public static final String OF = "jj_giant_of:";

    /** marks a helper as this giant's (any older mark goes) */
    public static void markHelper(Entity helper, Entity giant) {
        for (String t : List.copyOf(helper.getTags())) if (t.startsWith(OF)) helper.removeTag(t);
        helper.addTag(OF + giant.getUUID());
    }

    /** the giant this helper belongs to, by its jj_giant_of tag, if it's a creature in this world; else null */
    public static @Nullable LivingEntity helperOwner(@Nullable Entity e, ServerLevel sl) {
        if (e == null) return null;
        for (String t : e.getTags()) {
            if (!t.startsWith(OF)) continue;
            try {
                if (sl.getEntity(UUID.fromString(t.substring(OF.length()))) instanceof LivingEntity le
                        && le != e) return le;
            } catch (IllegalArgumentException x) {
                // (a bad id: the tag is ignored)
            }
        }
        return null;
    }

    /**
     * The giant behind a blow struck by one of its helpers: the attacker's, the thing that struck's, or (for what was
     * thrown or shot) its owner's jj_giant_of tag. Null when no helper of a giant that can be found had a hand in it.
     */
    public static @Nullable LivingEntity helperOwner(DamageSource src, ServerLevel sl) {
        Entity[] who = {src.getEntity(), src.getDirectEntity(), behind(src)};
        for (Entity e : who) {
            for (int i = 0; i < 3 && e != null; i++) {
                LivingEntity o = helperOwner(e, sl);
                if (o != null) return o;
                Entity owner =
                        e instanceof Projectile p ? p.getOwner() : e instanceof TraceableEntity t ? t.getOwner() : null;
                if (owner == null || owner == e) break;
                e = owner;
            }
        }
        return null;
    }

    /** the blow came from another giant (not from this one) */
    public static boolean fromGiant(DamageSource src, Entity self) {
        Entity e = behind(src);
        return e != null && e != self && (isGiant(e) || e.getTags().contains(KIN));
    }

    private static final Map<Class<?>, Optional<Method>> OWNER = new ConcurrentHashMap<>();

    /**
     * The giant a part box belongs to. The other giants are mostly made of part boxes that aren't creatures themselves
     * (Pitchgut's, the Furrowmaw's rings, the Cerberus's body): each has an {@code owner()}. A creature is its own.
     */
    public static @Nullable LivingEntity ownerOf(@Nullable Entity e) {
        if (e == null) return null;
        if (e instanceof LivingEntity le) return le;
        var m = OWNER.computeIfAbsent(e.getClass(), c -> {
            try {
                var mm = c.getMethod("owner");
                mm.setAccessible(true);
                return Optional.of(mm);
            } catch (Exception x) {
                // meant to fail: most entities have no owner()
                return Optional.empty();
            }
        });
        if (m.isEmpty()) return null;
        try {
            return m.get().invoke(e) instanceof LivingEntity le ? le : null;
        } catch (Exception x) {
            HollowbellMod.LOG.debug("owner of {} failed", e, x);
            return null;
        }
    }

    private static final Map<Class<?>, Optional<Method>> RIDDEN = new ConcurrentHashMap<>();

    /**
     * A giant somebody is riding (they sit on a seat of its own, never on the giant, so its passengers don't show
     * it): each giant has a {@code jjRidden()}. Left out of meetings.
     */
    public static boolean ridden(@Nullable Entity e) {
        if (e == null) return false;
        var m = RIDDEN.computeIfAbsent(e.getClass(), c -> {
            // (meant to find nothing on a giant from before this was added)
            try {
                return Optional.of(c.getMethod("jjRidden"));
            } catch (NoSuchMethodException x) {
                return Optional.empty();
            }
        });
        if (m.isEmpty()) return false;
        try {
            return Boolean.TRUE.equals(m.get().invoke(e));
        } catch (ReflectiveOperationException x) {
            HollowbellMod.LOG.debug("jjRidden of {} failed", e, x);
            return false;
        }
    }

    /**
     * How much harder a blow from another giant lands on a giant of this size, so that two giants of the same size
     * take about as long to fight it out whatever their size (their health grows with size faster than their blows do).
     * 1 at size 0.3, which is where the numbers were tuned; about 2 at full size, about half at 0.1.
     * hpExponent: how this giant's health grows with its size (1 = in step with it, 0.8 for Pitchgut and the Cerberus).
     */
    public static float fightPace(float size, float hpExponent) {
        return (float) (pace(size, hpExponent) / pace(0.3f, hpExponent));
    }

    private static double pace(float s, float hpExponent) {
        s = Math.max(0.02f, s);
        double blow = Math.min(1.5, Math.max(0.25, 0.2 + 0.8 * Math.pow(s, 0.6)));
        return Math.pow(s, hpExponent) / blow;
    }

    /** a giant, or riding one, or anything that mustn't be picked up or dragged about by a giant */
    public static boolean carriesGiant(@Nullable Entity e) {
        for (int i = 0; i < 4 && e != null; i++) {
            if (isGiant(e)) return true;
            e = e.getVehicle();
        }
        return false;
    }

    /** on a seat of another of the giants (riding it, held or swallowed by it): never this one's to take */
    public static boolean onGiantSeat(@Nullable Entity e, String myModId) {
        Entity v = e == null ? null : e.getVehicle();
        if (v == null || v instanceof LivingEntity) return false;
        String ns = BuiltInRegistries.ENTITY_TYPE.getKey(v.getType()).getNamespace();
        return !ns.equals(myModId) && MODS.contains(ns);
    }
}
