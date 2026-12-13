/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.chargelimit;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import org.lineageos.settings.utils.FileUtils;

/**
 * Battery charge limit, backed by the OPLUS charger driver's
 * "mmi_charging_enable" switch (1 = allow charging, 0 = hold). There is no
 * SOC-ceiling node on this platform, so the cap is implemented here: a small
 * monitor watches the battery level and gates this switch around the target.
 *
 * The node is owned system:system and allowed for system_app in sepolicy, so
 * Parts (uid system) may write it.
 */
public final class ChargeLimitSettings {

    public static final String NODE =
            "/sys/class/power_supply/battery/mmi_charging_enable";

    public static final String KEY_ENABLE = "charge_limit_enable";
    public static final String KEY_LEVEL = "charge_limit_level";
    public static final String DEFAULT_LEVEL = "80";

    /** Resume charging once we fall this far below the cap (anti-flap). */
    private static final int HYSTERESIS = 2;

    private ChargeLimitSettings() {
    }

    private static SharedPreferences prefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static boolean isSupported() {
        return FileUtils.isFileWritable(NODE);
    }

    public static boolean isEnabled(Context context) {
        return prefs(context).getBoolean(KEY_ENABLE, false);
    }

    public static int getLevel(Context context) {
        try {
            return Integer.parseInt(prefs(context).getString(KEY_LEVEL, DEFAULT_LEVEL));
        } catch (NumberFormatException e) {
            return Integer.parseInt(DEFAULT_LEVEL);
        }
    }

    /** Write the OPLUS charge-enable switch (1 = charge, 0 = hold). */
    public static void setChargingEnabled(boolean enabled) {
        FileUtils.writeLine(NODE, enabled ? "1" : "0");
    }

    /**
     * Hold charging at/above the cap, resume once we drop HYSTERESIS below it.
     * Inside the dead-band the node is left untouched so the charge IC doesn't
     * chatter on/off around the threshold.
     */
    public static void apply(Context context, int batteryLevel) {
        if (!isSupported() || !isEnabled(context)) {
            return;
        }
        final int limit = getLevel(context);
        if (batteryLevel >= limit) {
            setChargingEnabled(false);
        } else if (batteryLevel <= limit - HYSTERESIS) {
            setChargingEnabled(true);
        }
    }

    /** React to the user toggling the feature on/off. */
    public static void onEnableChanged(Context context, boolean enabled) {
        if (enabled) {
            ChargeLimitService.start(context);
        } else {
            ChargeLimitService.stop(context);
            // Never leave the battery stuck not-charging when the cap is off.
            setChargingEnabled(true);
        }
    }

    /** Called on boot: start the monitor only if the cap is enabled. */
    public static void restore(Context context) {
        if (isSupported() && isEnabled(context)) {
            ChargeLimitService.start(context);
        }
    }
}
