package org.darselx.endlessember.bridge;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.logging.Level;

/**
 * Optional bridge plugin.
 *
 * Design goal:
 * - Never break Endless Ember when Metallurgy is missing
 * - Only activate bridge features when Metallurgy is detected as loaded
 */
public class EndlessEmberMetallurgyBridgePlugin extends JavaPlugin {

    private static final String TARGET_GROUP = "Team_Metallurgy";
    private static final String TARGET_NAME = "Metallurgy";

    public EndlessEmberMetallurgyBridgePlugin(JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        try {
            boolean metallurgyLoaded = isModLikelyLoaded(TARGET_GROUP, TARGET_NAME);
            if (!metallurgyLoaded) {
                getLogger().at(Level.INFO).log("Bridge: Metallurgy not detected. Bridge features stay disabled.");
                return;
            }

            // TODO: register additive bridge assets/recipes here.
            // Keep this additive only (no overrides of core Endless Ember progression).
            getLogger().at(Level.INFO).log("Bridge: Metallurgy detected. Bridge features can be registered.");
        } catch (Throwable t) {
            getLogger().at(Level.WARNING).log("Bridge setup failed safely: " + t.getMessage());
        }
    }

    private boolean isModLikelyLoaded(String group, String name) {
        String probe = (group + ":" + name).toLowerCase(Locale.ROOT);

        // Reflection-based, to avoid hard coupling to a specific runtime API surface.
        // We try multiple paths and fail closed (false).
        Object server = safeInvokeNoArgs(this, "getServer");
        if (server == null) {
            return false;
        }

        Object pluginManager = safeInvokeNoArgs(server, "getPluginManager");
        if (pluginManager != null) {
            Boolean byId = tryIsLoaded(pluginManager, probe);
            if (byId != null) return byId;
        }

        Object modManager = safeInvokeNoArgs(server, "getModManager");
        if (modManager != null) {
            Boolean byId = tryIsLoaded(modManager, probe);
            if (byId != null) return byId;
        }

        return false;
    }

    private Boolean tryIsLoaded(Object manager, String probeIdLower) {
        try {
            for (Method m : manager.getClass().getMethods()) {
                String mn = m.getName().toLowerCase(Locale.ROOT);
                Class<?>[] p = m.getParameterTypes();

                if ((mn.equals("isloaded") || mn.equals("hasmod") || mn.equals("hasplugin")) && p.length == 1 && p[0] == String.class) {
                    Object res = m.invoke(manager, probeIdLower);
                    if (res instanceof Boolean b) return b;

                    // Retry with original case common format
                    res = m.invoke(manager, "Team_Metallurgy:Metallurgy");
                    if (res instanceof Boolean b2) return b2;
                }

                if ((mn.equals("getloadedmods") || mn.equals("getplugins") || mn.equals("getmods")) && p.length == 0) {
                    Object res = m.invoke(manager);
                    if (res == null) continue;
                    String dump = res.toString().toLowerCase(Locale.ROOT);
                    if (dump.contains(probeIdLower) || dump.contains("team_metallurgy") || dump.contains("metallurgy")) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private Object safeInvokeNoArgs(Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
