/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.content.Intent;
import android.os.UserHandle;
import android.provider.Settings;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles system airplane mode on or off. */
public final class AirplaneModeAction extends ToggleAction {

    public AirplaneModeAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_AIRPLANE_MODE;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_airplane;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_airplane_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_airplane_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_airplane_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_airplane_on;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_airplane_off;
    }

    @Override
    public void execute(Context context) {
        Settings.Global.putInt(context.getContentResolver(),
                Settings.Global.AIRPLANE_MODE_ON, enable ? 1 : 0);
        final Intent intent = new Intent(Intent.ACTION_AIRPLANE_MODE_CHANGED);
        intent.putExtra("state", enable);
        context.sendBroadcastAsUser(intent, UserHandle.ALL);
    }

    public static AirplaneModeAction fromJson(JSONObject obj) {
        return new AirplaneModeAction(obj.optBoolean("enable", true));
    }
}
