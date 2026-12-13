/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.chargelimit;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.IBinder;
import android.os.UserHandle;

/**
 * Lightweight monitor for the {@link ChargeLimitSettings} cap. Holds a runtime
 * ACTION_BATTERY_CHANGED receiver (that broadcast cannot be declared in the
 * manifest) and gates the OPLUS charge switch as the level crosses the cap.
 */
public class ChargeLimitService extends Service {

    private boolean mRegistered;

    private final BroadcastReceiver mBatteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            handleBatteryIntent(intent);
        }
    };

    public static void start(Context context) {
        context.startServiceAsUser(new Intent(context, ChargeLimitService.class),
                UserHandle.CURRENT);
    }

    public static void stop(Context context) {
        context.stopServiceAsUser(new Intent(context, ChargeLimitService.class),
                UserHandle.CURRENT);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        final IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent sticky;
        if (!mRegistered) {
            // registerReceiver returns the current sticky battery intent.
            sticky = registerReceiver(mBatteryReceiver, filter);
            mRegistered = true;
        } else {
            // Already listening (e.g. re-started after a cap change): just peek
            // at the sticky battery state.
            sticky = registerReceiver(null, filter);
        }
        // Apply immediately rather than waiting for the next battery tick.
        handleBatteryIntent(sticky);
        return START_STICKY;
    }

    private void handleBatteryIntent(Intent intent) {
        if (intent == null) {
            return;
        }
        final int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        final int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        if (level < 0 || scale <= 0) {
            return;
        }
        ChargeLimitSettings.apply(this, Math.round(level * 100f / scale));
    }

    @Override
    public void onDestroy() {
        if (mRegistered) {
            unregisterReceiver(mBatteryReceiver);
            mRegistered = false;
        }
        // Safety: never leave the charger gated off after the monitor stops.
        ChargeLimitSettings.setChargingEnabled(true);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
