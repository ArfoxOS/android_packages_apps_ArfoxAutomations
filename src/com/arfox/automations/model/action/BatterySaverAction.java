/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.os.PowerManager;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles Battery Saver on or off. */
public final class BatterySaverAction extends ToggleAction {

    public BatterySaverAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_BATTERY_SAVER;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_battery_saver;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_battery_saver_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_battery_saver_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_battery_saver_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_battery_saver_on;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_battery_saver_off;
    }

    @Override
    public void execute(Context context) {
        final PowerManager pm = context.getSystemService(PowerManager.class);
        if (pm != null) {
            pm.setPowerSaveModeEnabled(enable);
        }
    }

    public static BatterySaverAction fromJson(JSONObject obj) {
        return new BatterySaverAction(obj.optBoolean("enable", true));
    }
}
