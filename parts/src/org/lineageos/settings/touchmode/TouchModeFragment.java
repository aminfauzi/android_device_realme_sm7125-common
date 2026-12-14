/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.touchmode;

import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.TwoStatePreference;

import org.lineageos.settings.R;

public class TouchModeFragment extends PreferenceFragmentCompat implements
        Preference.OnPreferenceChangeListener {

    private TwoStatePreference mGameMode;
    private TwoStatePreference mGloveMode;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.touch_mode_preferences, rootKey);

        mGameMode = findPreference(TouchModeSettings.KEY_GAME_MODE);
        mGloveMode = findPreference(TouchModeSettings.KEY_GLOVE_MODE);

        if (TouchModeSettings.isGameModeSupported()) {
            mGameMode.setOnPreferenceChangeListener(this);
        } else {
            mGameMode.setEnabled(false);
            mGameMode.setSummary(R.string.touch_mode_not_supported);
        }

        if (TouchModeSettings.isGloveModeSupported()) {
            mGloveMode.setOnPreferenceChangeListener(this);
        } else {
            mGloveMode.setEnabled(false);
            mGloveMode.setSummary(R.string.touch_mode_not_supported);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // The Quick Settings tiles flip the same preferences behind our back.
        if (mGameMode != null && TouchModeSettings.isGameModeSupported()) {
            mGameMode.setChecked(TouchModeSettings.isGameModeEnabled(requireContext()));
        }
        if (mGloveMode != null && TouchModeSettings.isGloveModeSupported()) {
            mGloveMode.setChecked(TouchModeSettings.isGloveModeEnabled(requireContext()));
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final String key = preference.getKey();
        if (TouchModeSettings.KEY_GAME_MODE.equals(key)) {
            TouchModeSettings.setGameModeEnabled(requireContext(), (Boolean) newValue);
        } else if (TouchModeSettings.KEY_GLOVE_MODE.equals(key)) {
            TouchModeSettings.setGloveModeEnabled(requireContext(), (Boolean) newValue);
        }
        return true;
    }
}
