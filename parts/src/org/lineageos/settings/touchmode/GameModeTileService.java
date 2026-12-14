/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.touchmode;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Quick Settings tile that toggles {@link TouchModeSettings} game touch mode. */
public class GameModeTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (!TouchModeSettings.isGameModeSupported()) {
            return;
        }
        TouchModeSettings.setGameModeEnabled(this,
                !TouchModeSettings.isGameModeEnabled(this));
        updateTile();
    }

    private void updateTile() {
        final Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        if (!TouchModeSettings.isGameModeSupported()) {
            tile.setState(Tile.STATE_UNAVAILABLE);
        } else {
            tile.setState(TouchModeSettings.isGameModeEnabled(this)
                    ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        }
        tile.updateTile();
    }
}
