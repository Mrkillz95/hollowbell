package net.jj.hollowbell.client.render;

import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Whether a shader pack (Iris, or Oculus) is drawing the world now. A pack runs its own programs for the game's own
 * looks (entity, eyes, translucent...) and draws into its own buffers, so a look with a shader of ours, or drawn
 * straight into the game's main buffer, never reaches the screen under it: those are drawn the game's own way then.
 */
public final class ShaderPacks {
    private ShaderPacks() {}

    private static final boolean LOADED =
            FabricLoader.getInstance().isModLoaded("iris") || FabricLoader.getInstance().isModLoaded("oculus");
    private static Object api;
    private static Method inUse;
    private static boolean failed;

    /** a shader pack is on now (if Iris is there but can't be asked, taken as on) */
    public static boolean on() {
        if (!LOADED) return false;
        if (failed) return true;
        try {
            if (inUse == null) {
                Class<?> c = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                api = c.getMethod("getInstance").invoke(null);
                inUse = c.getMethod("isShaderPackInUse");
            }
            return (Boolean) inUse.invoke(api);
        } catch (Throwable t) {
            failed = true;
            return true;
        }
    }
}
