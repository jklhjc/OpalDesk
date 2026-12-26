package io.github.lengsukq.opaldesk.daemon.platform;

import android.content.Context;
import android.provider.Settings;

/**
 * Decides whether apps launched from the workspace should stay out of the host's Recents list.
 *
 * <p>Launching with {@code FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS} only affects the task created by
 * that launch: a task that already exists on the physical display and is reparented onto the
 * virtual display keeps its Recents entry. The flag is therefore set on every workspace launch and
 * the readback stays cheap.
 *
 * <p>Controlled by {@code settings put global opaldesk_exclude_recents 0|1}; default is on. The
 * daemon runs as shell, so it can read (and the shell can write) the global namespace without any
 * extra permission.
 */
public final class RecentsPolicy {

    public static final String KEY = "opaldesk_exclude_recents";
    private static final long CACHE_MS = 2_000L;

    private static volatile Context context;
    private static volatile long checkedAt;
    private static volatile boolean hidden = true;

    private RecentsPolicy() {}

    /** Called once the daemon context exists; without it the policy stays at its default (on). */
    public static void attach(Context ctx) {
        if (ctx == null) return;
        context = ctx;
        checkedAt = 0L;
    }

    public static boolean shouldHideFromRecents() {
        Context ctx = context;
        if (ctx == null) return hidden;
        long now = System.currentTimeMillis();
        if (now - checkedAt < CACHE_MS) return hidden;
        checkedAt = now;
        try {
            String raw = Settings.Global.getString(ctx.getContentResolver(), KEY);
            hidden = raw == null || !"0".equals(raw.trim());
        } catch (Throwable ignored) {
            // Keep the previous value; a broken Settings read must not flip the policy silently.
        }
        return hidden;
    }
}
