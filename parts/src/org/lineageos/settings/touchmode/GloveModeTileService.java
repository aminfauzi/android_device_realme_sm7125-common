/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.touchmode;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Quick Settings tile that toggles {@link TouchModeSettings} glove mode. */
public class GloveModeTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (!TouchModeSettings.isGloveModeSupported()) {
            return;
        }
        TouchModeSettings.setGloveModeEnabled(this,
                !TouchModeSettings.isGloveModeEnabled(this));
        updateTile();
    }

    private void updateTile() {
        final Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        if (!TouchModeSettings.isGloveModeSupported()) {
            tile.setState(Tile.STATE_UNAVAILABLE);
        } else {
            tile.setState(TouchModeSettings.isGloveModeEnabled(this)
                    ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        }
        tile.updateTile();
    }
}
