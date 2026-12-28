package industries.angelic.adventuraarcanacore.core.rfb;

import java.lang.reflect.Method;

import org.apache.logging.log4j.LogManager;

/** Called even during coremod discovery. Do not link Forge or Carbon until the client has both. */
public final class CarbonRegistration {

    private static volatile Method register;

    private CarbonRegistration() {}

    public static void enable(Class<?> configuration) {
        try {
            register = configuration.getClassLoader()
                .loadClass("carbonconfiglib.impl.internal.EventHandler")
                .getMethod("registerConfig", configuration);
        } catch (ReflectiveOperationException | LinkageError failure) {
            LogManager.getLogger("Adventura Arcana Core")
                .warn("Could not find Carbon Config's Forge hook", failure);
        }
    }

    // The GUI factories hold references to the lists. Later readers must not append to them.
    public static void finish() {
        register = null;
    }

    public static void registerConfig(Object config) {
        Method hook = register;
        if (hook == null) return;
        try {
            hook.invoke(null, config);
        } catch (ReflectiveOperationException | LinkageError failure) {
            register = null;
            LogManager.getLogger("Adventura Arcana Core")
                .warn("Could not register Forge configs with Carbon Config", failure);
        }
    }
}
