/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.touchmode;

import android.os.Bundle;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

import org.lineageos.settings.R;

/** Touch mode screen (game + glove), injected into Settings > Display (IA_SETTINGS). */
public class TouchModeActivity extends CollapsingToolbarBaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_touch_mode);
        setTitle(getString(R.string.touch_mode_title));
    }
}
