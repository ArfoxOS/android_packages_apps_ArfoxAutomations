/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.trigger;

import android.content.Context;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Periodic interval trigger backed by JobScheduler (minimum 15 minutes). */
public final class IntervalTrigger implements Trigger {

    public int minutes;

    public IntervalTrigger(int minutes) {
        this.minutes = Math.max(15, minutes);
    }

    @Override
    public String getType() {
        return TYPE_INTERVAL;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_trigger_interval;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_trigger_interval_desc;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_automation_delay;
    }

    @Override
    public String formatSummary(Context context) {
        return context.getString(R.string.automation_trigger_interval_summary, minutes);
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_INTERVAL)
                .put("minutes", minutes);
    }

    public static IntervalTrigger fromJson(JSONObject obj) {
        return new IntervalTrigger(obj.optInt("minutes", 60));
    }
}
