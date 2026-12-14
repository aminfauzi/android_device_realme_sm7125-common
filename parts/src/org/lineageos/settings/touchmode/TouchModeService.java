/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.touchmode;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.UserHandle;

/**
 * Keeps game touch mode armed across screen-off cycles. The OPLUS touch driver
 * clears the mode in tp_suspend and never restores it, so this service listens
 * for ACTION_SCREEN_ON (runtime-only broadcast) and re-writes the node once the
 * panel has finished its resume sequence.
 */
public class TouchModeService extends Service {

    /**
     * tp_resume queues speedup_resume() which resets the IC firmware and then
     * runs operate_mode_switch(); a write that lands before that reset is
     * lost. One second is comfortably after it on every supported IC.
     */
    private static final long REAPPLY_DELAY_MS = 1000;

    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final Runnable mReapply = () -> TouchModeSettings.applyGameMode(this);
    private boolean mRegistered;

    private final BroadcastReceiver mScreenOnReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_SCREEN_ON.equals(intent.getAction())) {
                mHandler.removeCallbacks(mReapply);
                mHandler.postDelayed(mReapply, REAPPLY_DELAY_MS);
            }
        }
    };

    public static void start(Context context) {
        context.startServiceAsUser(new Intent(context, TouchModeService.class),
                UserHandle.CURRENT);
    }

    public static void stop(Context context) {
        context.stopServiceAsUser(new Intent(context, TouchModeService.class),
                UserHandle.CURRENT);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!mRegistered) {
            registerReceiver(mScreenOnReceiver, new IntentFilter(Intent.ACTION_SCREEN_ON));
            mRegistered = true;
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        mHandler.removeCallbacks(mReapply);
        if (mRegistered) {
            unregisterReceiver(mScreenOnReceiver);
            mRegistered = false;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
