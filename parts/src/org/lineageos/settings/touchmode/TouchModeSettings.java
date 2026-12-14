/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.touchmode;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.service.quicksettings.TileService;

import androidx.preference.PreferenceManager;

import org.lineageos.settings.utils.FileUtils;

/**
 * Touch panel work modes exposed by the OPLUS touchscreen driver under
 * /proc/touchpanel:
 *
 *  - game_switch_enable: "game mode". The panel IC raises its report rate and
 *    drops the noise/jitter filtering that adds latency. The driver turns it
 *    OFF at every panel suspend and does NOT re-apply it on resume, so
 *    {@link TouchModeService} re-writes it after each screen-on.
 *
 *  - glove_mode_enable: raises touch sensitivity for gloves or thick screen
 *    protectors. The driver restores this one itself on resume.
 *
 * Both nodes are created 0666 and system_app already has proc_touchpanel rw in
 * sepolicy, so no extra init.rc or policy is needed.
 */
public final class TouchModeSettings {

    public static final String GAME_NODE = "/proc/touchpanel/game_switch_enable";
    public static final String GLOVE_NODE = "/proc/touchpanel/glove_mode_enable";

    public static final String KEY_GAME_MODE = "game_touch_mode";
    public static final String KEY_GLOVE_MODE = "glove_mode";

    private TouchModeSettings() {
    }

    private static SharedPreferences prefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static boolean isGameModeSupported() {
        return FileUtils.isFileWritable(GAME_NODE);
    }

    public static boolean isGloveModeSupported() {
        return FileUtils.isFileWritable(GLOVE_NODE);
    }

    public static boolean isGameModeEnabled(Context context) {
        return prefs(context).getBoolean(KEY_GAME_MODE, false);
    }

    public static boolean isGloveModeEnabled(Context context) {
        return prefs(context).getBoolean(KEY_GLOVE_MODE, false);
    }

    /** Persist the choice, push it to the panel and (un)arm the re-apply service. */
    public static void setGameModeEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_GAME_MODE, enabled).apply();
        writeGameMode(enabled);
        if (enabled) {
            TouchModeService.start(context);
        } else {
            TouchModeService.stop(context);
        }
        TileService.requestListeningState(context,
                new ComponentName(context, GameModeTileService.class));
    }

    /** Persist the glove-mode choice and push it to the panel. */
    public static void setGloveModeEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_GLOVE_MODE, enabled).apply();
        writeGloveMode(enabled);
        TileService.requestListeningState(context,
                new ComponentName(context, GloveModeTileService.class));
    }

    /** Write the saved game-mode state to the panel (used after screen-on). */
    public static void applyGameMode(Context context) {
        if (isGameModeSupported()) {
            writeGameMode(isGameModeEnabled(context));
        }
    }

    /** Called on boot: re-apply both saved modes and arm the game-mode keeper. */
    public static void restore(Context context) {
        if (isGloveModeSupported()) {
            writeGloveMode(isGloveModeEnabled(context));
        }
        if (isGameModeSupported() && isGameModeEnabled(context)) {
            writeGameMode(true);
            TouchModeService.start(context);
        }
    }

    // The driver parses game_switch_enable with "%x" and rejects writes longer
    // than 4 bytes; glove_mode_enable parses "%d" and rejects more than 2.
    // A bare "1"/"0" (no newline) satisfies both.
    private static void writeGameMode(boolean enabled) {
        FileUtils.writeLine(GAME_NODE, enabled ? "1" : "0");
    }

    private static void writeGloveMode(boolean enabled) {
        FileUtils.writeLine(GLOVE_NODE, enabled ? "1" : "0");
    }
}
