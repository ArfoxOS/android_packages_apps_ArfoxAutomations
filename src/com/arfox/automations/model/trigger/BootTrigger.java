/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.trigger;

import android.content.Context;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Trigger fired once after device boot completes. */
public final class BootTrigger implements Trigger {

    @Override
    public String getType() {
        return TYPE_BOOT;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_trigger_boot;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_trigger_boot_desc;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_automation_power;
    }

    @Override
    public String formatSummary(Context context) {
        return context.getString(R.string.automation_trigger_boot);
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject().put("type", TYPE_BOOT);
    }
}
