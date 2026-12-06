/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.trigger;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

/** Base contract for automation triggers. */
public interface Trigger {

    String TYPE_TIME = "time";

    String getType();

    String formatSummary(Context context);

    JSONObject toJson() throws JSONException;

    static Trigger fromJson(JSONObject obj) {
        final String type = obj.optString("type", TYPE_TIME);
        if (TYPE_TIME.equals(type)) {
            return TimeTrigger.fromJson(obj);
        }
        return null;
    }
}
