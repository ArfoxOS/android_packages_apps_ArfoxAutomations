/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.location.LocationManager;
import android.os.Process;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles device location on or off. */
public final class LocationAction extends ToggleAction {

    public LocationAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_LOCATION;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_location;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_location_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_location_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_location_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_location;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_location;
    }

    @Override
    public void execute(Context context) {
        final LocationManager lm = context.getSystemService(LocationManager.class);
        if (lm != null) {
            lm.setLocationEnabledForUser(enable, Process.myUserHandle());
        }
    }

    public static LocationAction fromJson(JSONObject obj) {
        return new LocationAction(obj.optBoolean("enable", true));
    }
}
