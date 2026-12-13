/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.provider.Settings;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles screen auto-rotation on or off. */
public final class AutoRotateAction extends ToggleAction {

    public AutoRotateAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_AUTO_ROTATE;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_rotate;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_rotate_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_rotate_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_rotate_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_rotate;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_rotate;
    }

    @Override
    public void execute(Context context) {
        Settings.System.putInt(context.getContentResolver(),
                Settings.System.ACCELEROMETER_ROTATION, enable ? 1 : 0);
    }

    public static AutoRotateAction fromJson(JSONObject obj) {
        return new AutoRotateAction(obj.optBoolean("enable", true));
    }
}
