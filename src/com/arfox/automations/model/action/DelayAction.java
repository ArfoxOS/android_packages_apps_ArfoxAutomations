/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.os.SystemClock;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Pauses execution for a configured number of seconds before running the next action. */
public final class DelayAction implements Action {

    public int seconds;

    public DelayAction(int seconds) {
        this.seconds = Math.max(1, seconds);
    }

    @Override
    public String getType() {
        return TYPE_DELAY;
    }

    @Override
    public String formatSummary(Context context) {
        return context.getString(R.string.automation_action_delay_summary, seconds);
    }

    @Override
    public void execute(Context context) {
        SystemClock.sleep(seconds * 1000L);
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_DELAY)
                .put("seconds", seconds);
    }

    public static DelayAction fromJson(JSONObject obj) {
        return new DelayAction(obj.optInt("seconds", 2));
    }
}
