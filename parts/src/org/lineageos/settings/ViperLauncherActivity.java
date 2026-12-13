/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

/**
 * Trampoline shown as an entry in the Settings app (IA_SETTINGS) that opens
 * the ViPER4Android main screen. V4A ships as a presigned prebuilt, so its
 * manifest can't carry the Settings intent-filter itself.
 */
public class ViperLauncherActivity extends Activity {
    private static final String TAG = "ViperLauncher";
    private static final String V4A_PACKAGE = "com.llsl.viper4android";
    private static final String V4A_ACTIVITY = "com.llsl.viper4android.ui.MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.setComponent(new ComponentName(V4A_PACKAGE, V4A_ACTIVITY));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Log.e(TAG, "ViPER4Android is not installed", e);
            Toast.makeText(this, R.string.viper_not_installed, Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
