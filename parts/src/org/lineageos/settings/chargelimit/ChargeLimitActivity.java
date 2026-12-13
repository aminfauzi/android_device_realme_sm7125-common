/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.chargelimit;

import android.os.Bundle;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

import org.lineageos.settings.R;

/** Charge limit screen, injected into Settings > Battery (IA_SETTINGS). */
public class ChargeLimitActivity extends CollapsingToolbarBaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_charge_limit);
        setTitle(getString(R.string.charge_limit_title));
    }
}
