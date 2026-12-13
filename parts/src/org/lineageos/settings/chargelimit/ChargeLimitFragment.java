/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.chargelimit;

import android.os.Bundle;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import org.lineageos.settings.R;

public class ChargeLimitFragment extends PreferenceFragmentCompat implements
        Preference.OnPreferenceChangeListener {

    private SwitchPreferenceCompat mEnable;
    private ListPreference mLevel;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.charge_limit_preferences, rootKey);

        mEnable = findPreference(ChargeLimitSettings.KEY_ENABLE);
        mLevel = findPreference(ChargeLimitSettings.KEY_LEVEL);

        if (ChargeLimitSettings.isSupported()) {
            mEnable.setOnPreferenceChangeListener(this);
            mLevel.setValue(String.valueOf(ChargeLimitSettings.getLevel(requireContext())));
            // SimpleSummaryProvider renders "80%" verbatim and updates itself.
            mLevel.setSummaryProvider(ListPreference.SimpleSummaryProvider.getInstance());
            mLevel.setOnPreferenceChangeListener(this);
        } else {
            mEnable.setEnabled(false);
            mEnable.setSummary(R.string.charge_limit_not_supported);
            mLevel.setEnabled(false);
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final String key = preference.getKey();
        if (ChargeLimitSettings.KEY_ENABLE.equals(key)) {
            ChargeLimitSettings.onEnableChanged(requireContext(), (Boolean) newValue);
        } else if (ChargeLimitSettings.KEY_LEVEL.equals(key)) {
            // Persist now (the framework persists only after we return) so the
            // monitor re-evaluates against the new cap immediately.
            androidx.preference.PreferenceManager
                    .getDefaultSharedPreferences(requireContext()).edit()
                    .putString(ChargeLimitSettings.KEY_LEVEL, (String) newValue).apply();
            ChargeLimitService.start(requireContext());
        }
        return true;
    }
}
