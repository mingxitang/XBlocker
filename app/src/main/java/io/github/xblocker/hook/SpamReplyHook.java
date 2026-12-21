package io.github.xblocker.hook;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.lang.reflect.*;
import de.robv.android.xposed.*;
import java.util.function.BooleanSupplier;

final class SpamReplyHook {
    private static final String NS = "com.x.urt.items.cursor.";
    private static void log(String msg) { XposedBridge.log("XBlocker.Spam: " + msg); }
    static void install(ClassLoader loader, BooleanSupplier enabled) {
        try {
            Class<?> state = loader.loadClass(NS + "g");
            Class<?> click = loader.loadClass(NS + "h");
            Hook hook = new Hook(state, click, enabled);
            Method render = state.getDeclaredMethod("a", loader.loadClass("com.x.urt.scroll.w"), boolean.class,
                loader.loadClass("androidx.compose.foundation.layout.d3"), loader.loadClass("androidx.compose.ui.Modifier"),
                boolean.class, loader.loadClass("androidx.compose.runtime.Composer"), int.class);
            XposedBridge.hookMethod(render, hook);
            log("cursor hook ready");
        } catch (Throwable t) { log("unsupported build: " + t.getClass().getSimpleName()); }
    }
    private static final class Hook extends XC_MethodHook {
        final Field item, busy, cursor, kind, token, action, label;
        final Constructor<?> callback;
        final Method invoke;
        final Handler main = new Handler(Looper.getMainLooper());
        final SpamReplyPolicy filter = new SpamReplyPolicy();
        final BooleanSupplier enabled;
        boolean disabled;
        static Field field(Class<?> cls, String name) throws Exception {
            Field f = cls.getDeclaredField(name); f.setAccessible(true); return f;
        }
        Hook(Class<?> state, Class<?> click, BooleanSupplier enabled) throws Exception {
            this.enabled = enabled;
            item = field(state,"a"); busy = field(state,"b");
            cursor = field(item.getType(),"a"); kind = field(cursor.getType(),"a");
            token = field(cursor.getType(),"b"); action = field(cursor.getType(),"c"); label = field(cursor.getType(),"d");
            if (!kind.getType().isEnum() || busy.getType()!=boolean.class || token.getType()!=String.class || action.getType()!=String.class || label.getType()!=String.class) throw new NoSuchFieldException();
            callback = click.getDeclaredConstructor(state,byte.class); callback.setAccessible(true);
            invoke = click.getDeclaredMethod("invoke"); invoke.setAccessible(true);
        }
        void stop(Throwable t) { disabled=true; log("paused: " + t.getClass().getSimpleName()); }
        protected void afterHookedMethod(MethodHookParam p) {
            if (!enabled.getAsBoolean() || disabled || p.hasThrowable() || Looper.myLooper()!=main.getLooper()) return;
            try {
                Object state=p.thisObject;
                if (busy.getBoolean(state)) return;
                Object model=cursor.get(item.get(state));
                if (model==null || kind.get(model)==null) return;
                String type=((Enum<?>)kind.get(model)).name();
                if (!SpamReplyPolicy.matches(type,(String)action.get(model),(String)label.get(model))) return;
                if (!filter.reserve((String)token.get(model),SystemClock.elapsedRealtime())) return;
                // Dispatch after Compose finishes rendering, using X's own click handler.
                main.post(() -> {
                    if (disabled || !enabled.getAsBoolean()) return;
                    try { invoke.invoke(callback.newInstance(state,(byte)2)); log("expand requested: " + type); }
                    catch (Throwable t) { stop(t); }
                });
            } catch (Throwable t) { stop(t); }
        }
    }
}
