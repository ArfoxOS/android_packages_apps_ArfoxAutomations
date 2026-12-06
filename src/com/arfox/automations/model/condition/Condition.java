/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.condition;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

/** Base contract for automation conditions evaluated before running actions. */
public interface Condition {

    String getType();

    boolean evaluate(Context context);

    JSONObject toJson() throws JSONException;

    static Condition fromJson(JSONObject obj) {
        return null;
    }
}
