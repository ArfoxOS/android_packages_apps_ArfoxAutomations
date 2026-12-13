/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.provider.Settings;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Sets screen off timeout in seconds. */
public final class ScreenTimeoutAction implements Action {

    public int seconds;

    public ScreenTimeoutAction(int seconds) {
        this.seconds = Math.max(15, seconds);
    }

    @Override
    public String getType() {
        return TYPE_SCREEN_TIMEOUT;
    }

    @Override
    public String formatSummary(Context context) {
        return seconds < 60
                ? context.getString(R.string.automation_seconds_value, seconds)
                : context.getString(R.string.automation_minutes_value, seconds / 60);
    }

    @Override
    public void execute(Context context) {
        Settings.System.putInt(context.getContentResolver(),
                Settings.System.SCREEN_OFF_TIMEOUT, seconds * 1000);
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_SCREEN_TIMEOUT)
                .put("seconds", seconds);
    }

    public static ScreenTimeoutAction fromJson(JSONObject obj) {
        return new ScreenTimeoutAction(obj.optInt("seconds", 60));
    }
}
