/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

/** Shared base for boolean on/off automation actions. */
public abstract class ToggleAction implements Action {

    public boolean enable;

    protected ToggleAction(boolean enable) {
        this.enable = enable;
    }

    public abstract int getTitleRes();

    public abstract int getDescriptionRes();

    public abstract int getOnSummaryRes();

    public abstract int getOffSummaryRes();

    public abstract int getOnIconRes();

    public abstract int getOffIconRes();

    public int getIconRes() {
        return enable ? getOnIconRes() : getOffIconRes();
    }

    @Override
    public String formatSummary(Context context) {
        return context.getString(enable ? getOnSummaryRes() : getOffSummaryRes());
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", getType())
                .put("enable", enable);
    }
}
