/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.condition;

import android.content.Context;
import android.os.BatteryManager;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Passes when battery percentage is at/above or at/below a threshold. */
public final class BatteryLevelCondition implements Condition {

    public boolean above;
    public int percent;

    public BatteryLevelCondition(boolean above, int percent) {
        this.above = above;
        this.percent = Math.max(0, Math.min(100, percent));
    }

    @Override
    public String getType() {
        return TYPE_BATTERY_LEVEL;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_cond_battery_level;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_cond_battery_level_desc;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_automation_battery_saver_on;
    }

    @Override
    public String formatSummary(Context context) {
        return context.getString(above
                ? R.string.automation_cond_battery_above
                : R.string.automation_cond_battery_below, percent);
    }

    @Override
    public boolean evaluate(Context context) {
        final BatteryManager bm = context.getSystemService(BatteryManager.class);
        if (bm == null) return false;
        final int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        return above ? level >= percent : level <= percent;
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_BATTERY_LEVEL)
                .put("above", above)
                .put("percent", percent);
    }

    public static BatteryLevelCondition fromJson(JSONObject obj) {
        return new BatteryLevelCondition(
                obj.optBoolean("above", false),
                obj.optInt("percent", 20));
    }
}
