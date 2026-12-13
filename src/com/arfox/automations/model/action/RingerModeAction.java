/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.media.AudioManager;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Sets device ringer mode (normal, vibrate, or silent). */
public final class RingerModeAction implements Action {

    public int mode;

    public RingerModeAction(int mode) {
        this.mode = mode;
    }

    @Override
    public String getType() {
        return TYPE_RINGER_MODE;
    }

    @Override
    public String formatSummary(Context context) {
        if (mode == AudioManager.RINGER_MODE_VIBRATE) {
            return context.getString(R.string.automation_ringer_vibrate);
        }
        if (mode == AudioManager.RINGER_MODE_SILENT) {
            return context.getString(R.string.automation_ringer_silent);
        }
        return context.getString(R.string.automation_ringer_normal);
    }

    @Override
    public void execute(Context context) {
        final AudioManager am = context.getSystemService(AudioManager.class);
        if (am != null) {
            am.setRingerMode(mode);
        }
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_RINGER_MODE)
                .put("mode", mode);
    }

    public static RingerModeAction fromJson(JSONObject obj) {
        return new RingerModeAction(obj.optInt("mode", AudioManager.RINGER_MODE_VIBRATE));
    }
}
