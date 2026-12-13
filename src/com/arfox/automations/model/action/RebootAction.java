/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.os.PowerManager;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Reboots the device. */
public final class RebootAction implements Action {

    @Override
    public String getType() {
        return TYPE_REBOOT;
    }

    @Override
    public String formatSummary(Context context) {
        return context.getString(R.string.automation_action_reboot);
    }

    @Override
    public void execute(Context context) {
        final PowerManager pm = context.getSystemService(PowerManager.class);
        if (pm != null) {
            pm.reboot(null);
        }
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject().put("type", TYPE_REBOOT);
    }
}
