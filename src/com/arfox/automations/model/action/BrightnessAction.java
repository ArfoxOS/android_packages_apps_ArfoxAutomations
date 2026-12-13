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

/** Sets screen brightness level or enables adaptive brightness. */
public final class BrightnessAction implements Action {

    public boolean auto;
    public int percent;

    public BrightnessAction(boolean auto, int percent) {
        this.auto = auto;
        this.percent = Math.max(1, Math.min(100, percent));
    }

    @Override
    public String getType() {
        return TYPE_BRIGHTNESS;
    }

    @Override
    public String formatSummary(Context context) {
        return auto
                ? context.getString(R.string.automation_brightness_auto)
                : context.getString(R.string.automation_percent_value, percent);
    }

    @Override
    public void execute(Context context) {
        Settings.System.putInt(context.getContentResolver(),
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                auto ? Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                        : Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
        if (!auto) {
            final int value = Math.max(1, Math.round(percent * 255f / 100f));
            Settings.System.putInt(context.getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS, value);
        }
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_BRIGHTNESS)
                .put("auto", auto)
                .put("percent", percent);
    }

    public static BrightnessAction fromJson(JSONObject obj) {
        return new BrightnessAction(
                obj.optBoolean("auto", false),
                obj.optInt("percent", 50));
    }
}
