/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.hardware.display.ColorDisplayManager;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles Night Light on or off. */
public final class NightLightAction extends ToggleAction {

    public NightLightAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_NIGHT_LIGHT;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_night_light;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_night_light_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_night_light_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_night_light_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_night_light;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_night_light;
    }

    @Override
    public void execute(Context context) {
        final ColorDisplayManager cdm = context.getSystemService(ColorDisplayManager.class);
        if (cdm != null) {
            cdm.setNightDisplayActivated(enable);
        }
    }

    public static NightLightAction fromJson(JSONObject obj) {
        return new NightLightAction(obj.optBoolean("enable", true));
    }
}
