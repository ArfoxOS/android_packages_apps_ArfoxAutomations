/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.app.NotificationManager;
import android.content.Context;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles Do Not Disturb on or off. */
public final class DndAction extends ToggleAction {

    public DndAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_DND;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_dnd;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_dnd_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_dnd_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_dnd_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_dnd_on;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_dnd_off;
    }

    @Override
    public void execute(Context context) {
        final NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm != null) {
            nm.setInterruptionFilter(enable
                    ? NotificationManager.INTERRUPTION_FILTER_PRIORITY
                    : NotificationManager.INTERRUPTION_FILTER_ALL);
        }
    }

    public static DndAction fromJson(JSONObject obj) {
        return new DndAction(obj.optBoolean("enable", true));
    }
}
