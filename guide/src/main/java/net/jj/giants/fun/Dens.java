package net.jj.giants.fun;

import org.jetbrains.annotations.Nullable;

/**
 * (Part 7, ADMIN_BRIDGE.md 23.3) A den for each giant, sized to him (r round, his height h at that size), built column
 * by column like the arena (Builds). Each is its own plan: Pitchgut's scorched crater (Crater), Furrowmaw's burrow pit
 * (Burrow), the Cerberus's three-part yard and throne (Kennel), the Hollowbell's roost (Roost), the Lantern Willow's
 * bog (Mire), Wreckback's cove and wrecks (Cove), the Swarmforge's scrap yard and forge (Yard), the Gloamwick's
 * dark glade (Glade), Tickmoor's Great Dial (Dial) and Grinmask's Mask Shrine (Shrine).
 */
final class Dens {
    private Dens() {}

    /** the smallest and biggest den radius, and how much wider than his body (so he fits, with room to turn) */
    static final int LEAST = 10, MOST = 160;
    static final double ROOM = 1.15;

    static @Nullable Plan shape(String kind, int r, double h) {
        Plan p = switch (kind) {
            case "pitchgut" -> new Crater(r, h);
            case "furrowmaw" -> new Burrow(r, h);
            case "cerberus" -> new Kennel(r, h);
            case "hollowbell" -> new Roost(r, h);
            case "lanternwillow" -> new Mire(r, h);
            case "wreckback" -> new Cove(r, h);
            case "swarmforge" -> new Yard(r, h);
            case "gloamwick" -> new Glade(r, h);
            case "tickmoor" -> new Dial(r, h);
            case "grinmask" -> new Shrine(r, h);
            default -> null;
        };
        return p == null ? null : p.made();
    }
}
