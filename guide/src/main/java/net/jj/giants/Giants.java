package net.jj.giants;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;

/**
 * Every giant the guide knows. Adding one is one entry here plus his lines in the language file
 * (guide.jj_giants.KEY.name, .role, .size, .about.N, .where.N, .fight.N, .drops.N, .commands.N and a copy of each
 * move's name and what it does) and a 64x64 picture at textures/gui/giant/KEY.png.
 */
public final class Giants {
    public static final int LIGHT = 0, MEDIUM = 1, HEAVY = 2;
    public static final String[] TIER_NAMES = {"light", "medium", "heavy", "sea"};
    /** a fourth kind of move: Wreckback's sea moves he only does in deep water, Grinmask's harmless pranks */
    public static final int SEA = 3;
    /** the pages every giant has, in the order of the tabs (moves is made from the list above, not from lines) */
    public static final String[] PAGES = {"about", "where", "moves", "fight", "drops", "commands"};
    /** the Swarmforge's pages: an Army tab after his moves, for his robots and units */
    private static final String[] SWARMFORGE_PAGES = {"about", "where", "moves", "army", "fight", "drops", "commands"};

    /** the tabs this giant has (the Swarmforge has one more, his army) */
    public static String[] pages(Giant g) {
        return g != null && g.key().equals("swarmforge") ? SWARMFORGE_PAGES : PAGES;
    }
    /** the giants who never fight (the Hearthstride, a home): left out of the minigames and the fight presets */
    public static final Set<String> NEVER_FIGHT = Set.of("hearthstride");

    /** most numbered lines one page can have */
    public static final int MAX_LINES = 80;

    public static final List<Giant> ALL = List.of(
            new Giant(
                    "pitchgut",
                    "mountain_breathes",
                    "pitchgut",
                    "net.jj.mountain.GiantsBridge",
                    moves(
                            "attack.mountain_breathes.",
                            "codex.mountain_breathes.move_tip.",
                            new String[] {"goo_lob", "leg_sweep", "hand_slam", "darts", "leg_stomp"},
                            new String[] {
                                "gaze",
                                "body_slam",
                                "vomit",
                                "tentacle_eruption",
                                "loose_eyes",
                                "scream",
                                "tongue",
                                "belly_crush"
                            },
                            new String[] {"goo_storm", "eye_storm", "draw_in", "tear_off", "quake", "tentacle_field"}),
                    Set.of("furrowmaw", "cerberus", "wreckback", "swarmforge", "gloamwick", "hearthstride")),
            new Giant(
                    "furrowmaw",
                    "furrowmaw",
                    "furrowmaw",
                    "net.jj.furrowmaw.GiantsBridge",
                    moves(
                            "attack.furrowmaw.",
                            "codex.furrowmaw.move_tip.",
                            new String[] {"bite", "snap_lunge", "ring_shudder", "tail_swipe"},
                            new String[] {
                                "slam",
                                "swallow",
                                "shriek",
                                "plow",
                                "tail_sweep",
                                "breach=codex.furrowmaw.breach_short"
                            },
                            new String[] {"crush", "roll", "lava_breath", "burst", "great_slam", "geysers", "inhale"}),
                    Set.of("pitchgut", "cerberus", "lanternwillow", "wreckback", "swarmforge")),
            new Giant(
                    "cerberus",
                    "fire_ice_cerberus",
                    "cerberus",
                    "net.jj.cerberus.GiantsBridge",
                    moves(
                            "attack.fire_ice_cerberus.",
                            "codex.fire_ice_cerberus.move_tip.",
                            new String[] {"bite", "swipe", "tail_sweep", "fireballs", "shake"},
                            new String[] {
                                "flame_breath",
                                "frost_breath",
                                "ice_spikes",
                                "boulder",
                                "stomp",
                                "roar",
                                "cinder_rain",
                                "hail",
                                "howl"
                            },
                            new String[] {
                                "pounce",
                                "charge",
                                "twin_breath",
                                "firestorm",
                                "frost_nova",
                                "frenzy",
                                "quake_slam",
                                "triple_breath",
                                "rift",
                                "leap_slam"
                            }),
                    Set.of(
                            "pitchgut",
                            "furrowmaw",
                            "hollowbell",
                            "lanternwillow",
                            "wreckback",
                            "swarmforge",
                            "gloamwick",
                            "hearthstride",
                            "tickmoor",
                            "grinmask")),
            new Giant(
                    "hollowbell",
                    "hollowbell",
                    "hollowbell",
                    "net.jj.hollowbell.GiantsBridge",
                    moves(
                            "move.hollowbell.",
                            "codex.hollowbell.move_tip.",
                            new String[] {"grab", "harvest", "sting_volley", "strand_lash", "glow_flash"},
                            new String[] {
                                "curtain",
                                "sweep",
                                "arm_slam",
                                "arm_wrap",
                                "pulse_wave",
                                "shed",
                                "spore_cloud",
                                "pod_burst",
                                "egg_rain"
                            },
                            new String[] {
                                "drop",
                                "whirlpool",
                                "sky_dive",
                                "deep_toll",
                                "arm_storm",
                                "stinger_storm",
                                "sun_lances",
                                "undertow"
                            }),
                    Set.of("cerberus")),
            new Giant(
                    "lanternwillow",
                    "lanternwillow",
                    "lanternwillow",
                    "net.jj.lanternwillow.GiantsBridge",
                    moves(
                            "move.lanternwillow.",
                            "codex.lanternwillow.move_tip.",
                            new String[] {"strand_lash", "root_jab", "mud_spit", "lure_call", "eye_flash", "bite"},
                            new String[] {
                                "swallow",
                                "strand_sweep",
                                "root_stamp",
                                "root_snare",
                                "lantern_burst",
                                "call_the_small",
                                "bog",
                                "seed_cloud"
                            },
                            new String[] {
                                "weeping_storm",
                                "uproot_slam",
                                "devour",
                                "root_web",
                                "lantern_nova",
                                "limb_crash",
                                "root_quake",
                                "drink_the_land",
                                "pull_under"
                            }),
                    Set.of("furrowmaw", "cerberus", "swarmforge", "gloamwick")),
            new Giant(
                    "wreckback",
                    "wreckback",
                    "wreckback",
                    "net.jj.wreckback.GiantsBridge",
                    moves(
                            "move.wreckback.",
                            "codex.wreckback.move_tip.",
                            new String[] {
                                "claw_snip", "feeler_lash", "barnacle_spit", "claw_sweep", "leg_stab", "grapeshot"
                            },
                            new String[] {
                                "claw_clamp",
                                "feeler_grab",
                                "cannon_broadside",
                                "burrow",
                                "gaze",
                                "claw_hammer",
                                "leg_flurry",
                                "scuttle_charge",
                                "hull_ram",
                                "barnacle_mortar",
                                "kelp_snare",
                                "silt_cloud",
                                "drowned_crew",
                                "ships_bell"
                            },
                            new String[] {
                                "anchor_swing",
                                "mast_sweep",
                                "tide_pull",
                                "shell_slam",
                                "pincer_crush",
                                "cannon_barrage",
                                "feeler_storm",
                                "whirlpool"
                            },
                            new String[] {
                                "tidal_wave",
                                "deeps_grasp",
                                "full_broadside",
                                "maelstrom",
                                "depth_charge",
                                "storm_call",
                                "riptide_charge"
                            }),
                    Set.of("pitchgut", "furrowmaw", "cerberus", "tickmoor", "grinmask")),
            new Giant(
                    "swarmforge",
                    "swarmforge",
                    "swarmforge",
                    "net.jj.swarmforge.GiantsBridge",
                    moves(
                            "move.swarmforge.",
                            "codex.swarmforge.move_tip.",
                            new String[] {
                                "scrap_cannon",
                                "smoke_screen",
                                "spotlight_lock",
                                "rally",
                                "mine_layer",
                                "repair_bot",
                                "barricade"
                            },
                            new String[] {
                                "tread_crush",
                                "crane_swing",
                                "crane_grab",
                                "alarm",
                                "paratroop_pod",
                                "drone_swarm",
                                "deploy_turret",
                                "shield_drone",
                                "drill_bots",
                                "sniper",
                                "mortar_crawler"
                            },
                            new String[] {"crane_slam", "furnace_blast", "ram_charge", "overclock"}),
                    Set.of(
                            "pitchgut",
                            "furrowmaw",
                            "cerberus",
                            "lanternwillow",
                            "gloamwick",
                            "tickmoor",
                            "grinmask")),
            new Giant(
                    "gloamwick",
                    "gloamwick",
                    "gloamwick",
                    "net.jj.gloamwick.GiantsBridge",
                    moves(
                            "move.gloamwick.",
                            "codex.gloamwick.move_tip.",
                            new String[] {
                                "antler_hook",
                                "antler_toss",
                                "hoof_stamp",
                                "rear_and_kick",
                                "head_slam",
                                "ember_flick",
                                "snort"
                            },
                            new String[] {
                                "wick_lash",
                                "gloam_breath",
                                "snuff_wave",
                                "shadow_step",
                                "charge",
                                "antler_sweep",
                                "soul_chains",
                                "wandering_souls",
                                "wax_spit",
                                "grave_toll",
                                "ghost_lunge",
                                "candle_volley"
                            },
                            new String[] {
                                "antler_flare",
                                "candlefall",
                                "night_bellow",
                                "soul_harvest",
                                "lantern_rite",
                                "stampede_of_shades",
                                "rearing_crash",
                                "soul_pyre",
                                "eclipse"
                            }),
                    Set.of("pitchgut", "cerberus", "lanternwillow", "swarmforge", "tickmoor", "grinmask")),
            // he never fights: his moves are grouped by how long he rests after each (up to 20 s, up to 40 s,
            // a minute or more)
            new Giant(
                    "hearthstride",
                    "hearthstride",
                    "hearthstride",
                    "net.jj.hearthstride.GiantsBridge",
                    moves(
                            "book.hearthstride.move_name.",
                            "book.hearthstride.move.",
                            new String[] {
                                "shoo_kick",
                                "door_snap",
                                "chimney_smoke",
                                "call_inside",
                                "blunt_volley",
                                "drawbridge_slam",
                                "gust",
                                "swoop_rescue",
                                "feather_fall",
                                "updraft",
                                "dash",
                                "trip",
                                "decoy_door",
                                "patch_up",
                                "bellows_blast",
                                "page_storm",
                                "scarecrow",
                                "auger",
                                "closing_time",
                                "blinding_beam",
                                "bow_wave"
                            },
                            new String[] {
                                "shutters",
                                "rally_horn",
                                "cloud_cover",
                                "hide",
                                "burrow_tuck",
                                "iron_wall",
                                "lullaby",
                                "well_spring",
                                "ore_sense",
                                "blessing",
                                "bell_toll",
                                "peace",
                                "stink_cloud",
                                "moonbeam",
                                "sound_the_alarm",
                                "far_watch",
                                "signal_flare",
                                "batten_down"
                            },
                            new String[] {
                                "shield_dome",
                                "hold_fast",
                                "spark_fence",
                                "mend_self",
                                "ward",
                                "beacon",
                                "recall",
                                "seed_rain",
                                "harvest_basket",
                                "barn_call",
                                "lamplight",
                                "shore_up",
                                "miners_cheer",
                                "hearty_meal",
                                "good_company",
                                "open_market",
                                "bell_for_guests",
                                "mend_the_faithful",
                                "sanctuary",
                                "brew_mist",
                                "lengthen",
                                "fill_the_flasks",
                                "swift_draught",
                                "starlight",
                                "star_chart",
                                "spyglass_sweep",
                                "star_reading",
                                "lighthouse_beam",
                                "man_overboard",
                                "fair_wind",
                                "cast_nets"
                            }),
                    Set.of()),
            // his dash, Time Skip, is with his light moves: his book's tip for it is its order's ("Time skip to there")
            new Giant(
                    "tickmoor",
                    "tickmoor",
                    "tickmoor",
                    "net.jj.tickmoor.GiantsBridge",
                    moves(
                            "move.tickmoor.",
                            "codex.tickmoor.move_tip.",
                            new String[] {
                                "minute_slash",
                                "raptor_jab",
                                "tick_stamp",
                                "cog_volley",
                                "wing_buzz",
                                "slow_pulse",
                                "slow_motion_dodge",
                                "time_skip=|codex.tickmoor.order_tip.time_skip"
                            },
                            new String[] {
                                "hour_hand_cleave",
                                "minute_hand_flurry",
                                "pinning_grasp",
                                "stopwatch",
                                "hourglass_flip",
                                "echo_strike",
                                "step_back",
                                "rust_breath",
                                "fast_forward",
                                "overclock",
                                "borrowed_second"
                            },
                            new String[] {
                                "midnight_strike",
                                "midnight",
                                "grand_rewind",
                                "time_collapse",
                                "echo_legion",
                                "blur_rush",
                                "sundial_sweep",
                                "gear_storm",
                                "temporal_anchor",
                                "echo_ambush",
                                "time_split"
                            }),
                    Set.of("furrowmaw", "cerberus", "wreckback", "swarmforge", "gloamwick", "grinmask")),
            // his fight moves are the Horror's; his pranks (the Trickster's, harmless) are his fourth kind. His book
            // has no text for Fake Death or the pranks: the guide's own words are shown for those
            new Giant(
                    "grinmask",
                    "grinmask",
                    "grinmask",
                    "net.jj.grinmask.GiantsBridge",
                    moves(
                            "move.grinmask.",
                            "book.grinmask.move_tip.",
                            new String[] {"pounce", "snap", "tail_lash", "flicker_step"},
                            new String[] {
                                "hall_of_foxes",
                                "phantom_pack",
                                "vanish",
                                "wisp_volley",
                                "lure",
                                "nightmare_wound",
                                "the_stare",
                                "turncoat",
                                "marionette",
                                "puppets_dance",
                                "wrong_friend",
                                "fox_fire",
                                "smoke_and_mirrors",
                                "wrong_way"
                            },
                            new String[] {
                                "false_floor",
                                "grand_illusion",
                                "skull_scream",
                                "thousand_tails",
                                "fake_death=|guide.jj_giants.grinmask.move.fake_death.what",
                                "the_other_side"
                            },
                            new String[] {
                                "copycat=|guide.jj_giants.grinmask.move.copycat.what",
                                "shadow_puppets=|guide.jj_giants.grinmask.move.shadow_puppets.what",
                                "swapsies=|guide.jj_giants.grinmask.move.swapsies.what",
                                "foxs_gift=|guide.jj_giants.grinmask.move.foxs_gift.what",
                                "hide_and_seek=|guide.jj_giants.grinmask.move.hide_and_seek.what"
                            }),
                    Set.of("cerberus", "hollowbell", "wreckback", "swarmforge", "gloamwick", "tickmoor")));

    private Giants() {}

    /**
     * "id" uses the usual keys; "id=key" gives the name its own key (a move his book names differently);
     * "id=key|whatKey" gives its text one too ("id=|whatKey": only the text)
     */
    private static List<Giant.Move> moves(String name, String what, String[]... tiers) {
        List<Giant.Move> out = new ArrayList<>();
        for (int t = 0; t < tiers.length; t++)
            for (String s : tiers[t]) {
                int eq = s.indexOf('=');
                String id = eq < 0 ? s : s.substring(0, eq);
                String own = eq < 0 ? "" : s.substring(eq + 1);
                int bar = own.indexOf('|');
                String nameKey = bar < 0 ? own : own.substring(0, bar), whatKey = bar < 0 ? "" : own.substring(bar + 1);
                out.add(new Giant.Move(id, t, nameKey.isEmpty() ? name + id : nameKey,
                        whatKey.isEmpty() ? what + id : whatKey));
            }
        return List.copyOf(out);
    }

    /**
     * his moves as his mod here has them: one it has no name and no text for is left out (a Hearthstride with only
     * his first six forms); a mod with none of these keys at all keeps every move, in the guide's own words
     */
    public static List<Giant.Move> known(Giant g) {
        Language lang = Language.getInstance();
        return known(g, lang::has);
    }

    public static List<Giant.Move> known(Giant g, Predicate<String> has) {
        List<Giant.Move> his = new ArrayList<>();
        for (Giant.Move m : g.moves()) if (has.test(m.nameKey()) || has.test(m.whatKey())) his.add(m);
        return his.isEmpty() ? g.moves() : his;
    }

    /**
     * the lines of one of his pages as his mod here has them: an "@item" line naming only items his mod (when it's
     * here) hasn't got is left out, with the rows, recipes and text under it up to the next "@item" or heading (gear
     * a release of his doesn't have). With his mod not here, every line
     */
    public static List<String> shownLines(List<String> lines) {
        return shownLines(lines, Giants::noItem);
    }

    public static List<String> shownLines(List<String> lines, Predicate<String> noItem) {
        List<String> out = new ArrayList<>();
        boolean skip = false;
        for (String s : lines) {
            if (s.startsWith("@item ")) {
                skip = true;
                for (String id : s.substring(6).split(" \\| ")[0].split(","))
                    if (!noItem.test(id.trim())) skip = false;
            } else if (s.startsWith("# ")) skip = false;
            if (!skip) out.add(s);
        }
        return out;
    }

    /** an item id whose mod is here but has no such item (a bad id, or one of a mod not here, is not this) */
    public static boolean noItem(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl != null && modHere(rl.getNamespace()) && BuiltInRegistries.ITEM.getOptional(rl).isEmpty();
    }

    /**
     * one form of a giant who rebuilds himself (the Hearthstride): its own name in his mod, and its moves in his
     * book's order. His moves page lists his moves form by form
     */
    public record Form(String id, List<String> moves) {
        /** his mod's own lang key for the form's name */
        public String nameKey(Giant g) {
            return "form." + g.modId() + "." + id;
        }

        /** the guide's own copy of the name, used when his mod doesn't have the key */
        public String nameCopy(Giant g) {
            return "guide.jj_giants." + g.key() + ".form." + id;
        }
    }

    /** the giants with forms, by key: every move of theirs is in one form */
    public static final Map<String, List<Form>> FORMS = Map.of(
            "hearthstride",
            List.of(
                    new Form("cottage", List.of("door_snap", "shutters", "shoo_kick", "chimney_smoke", "call_inside")),
                    new Form("bastion", List.of("shield_dome", "blunt_volley", "drawbridge_slam", "rally_horn", "hold_fast")),
                    new Form("wingfold", List.of("gust", "swoop_rescue", "feather_fall", "cloud_cover", "updraft")),
                    new Form("scuttler", List.of("dash", "hide", "trip", "burrow_tuck", "decoy_door")),
                    new Form("workshop", List.of("patch_up", "spark_fence", "iron_wall", "bellows_blast", "mend_self")),
                    new Form("library_tower", List.of("ward", "page_storm", "beacon", "lullaby", "recall")),
                    new Form("farmstead", List.of("seed_rain", "harvest_basket", "barn_call", "well_spring", "scarecrow")),
                    new Form("delver", List.of("lamplight", "ore_sense", "auger", "shore_up", "miners_cheer")),
                    new Form("inn", List.of("hearty_meal", "good_company", "open_market", "closing_time", "bell_for_guests")),
                    new Form("chapel", List.of("blessing", "bell_toll", "mend_the_faithful", "peace", "sanctuary")),
                    new Form("alchemist", List.of("brew_mist", "lengthen", "fill_the_flasks", "stink_cloud", "swift_draught")),
                    new Form("observatory", List.of("starlight", "star_chart", "spyglass_sweep", "moonbeam", "star_reading")),
                    new Form("watchtower", List.of("sound_the_alarm", "far_watch", "signal_flare", "blinding_beam", "lighthouse_beam")),
                    new Form("ark", List.of("bow_wave", "man_overboard", "fair_wind", "cast_nets", "batten_down"))));

    /** his forms, none for a giant who has only the one shape */
    public static List<Form> forms(Giant g) {
        return FORMS.getOrDefault(g.key(), List.of());
    }

    public static Giant byKey(String key) {
        for (Giant g : ALL) if (g.key().equals(key)) return g;
        return null;
    }

    public static boolean loaded(Giant g) {
        return modHere(g.modId());
    }

    private static boolean modHere(String modId) {
        try {
            return FabricLoader.getInstance().isModLoaded(modId);
        } catch (Throwable t) {
            // no loader to ask (run outside the game)
            return false;
        }
    }

    /** the giants whose mods are loaded here, in the guide's order */
    public static List<Giant> installed() {
        List<Giant> out = new ArrayList<>();
        for (Giant g : ALL) if (loaded(g)) out.add(g);
        return out;
    }

    /** whether the two fight when they meet (either one listing the other is enough) */
    public static boolean fight(Giant a, Giant b) {
        return a != b && (a.fights().contains(b.key()) || b.fights().contains(a.key()));
    }
}
