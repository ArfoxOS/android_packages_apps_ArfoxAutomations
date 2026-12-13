/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.condition;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Passes when device charging state matches the expected state. */
public final class ChargingCondition implements Condition {

    public boolean charging;

    public ChargingCondition(boolean charging) {
        this.charging = charging;
    }

    @Override
    public String getType() {
        return TYPE_CHARGING;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_cond_charging;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_cond_charging_desc;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_automation_charging;
    }

    @Override
    public String formatSummary(Context context) {
        return context.getString(charging
                ? R.string.automation_cond_charging_yes
                : R.string.automation_cond_charging_no);
    }

    @Override
    public boolean evaluate(Context context) {
        final Intent intent = context.registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (intent == null) return false;
        final int plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
        return (plugged != 0) == charging;
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_CHARGING)
                .put("charging", charging);
    }

    public static ChargingCondition fromJson(JSONObject obj) {
        return new ChargingCondition(obj.optBoolean("charging", true));
    }
}
