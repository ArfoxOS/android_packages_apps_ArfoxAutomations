/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.app.UiModeManager;
import android.content.Context;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles system Dark theme on or off. */
public final class DarkThemeAction extends ToggleAction {

    public DarkThemeAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_DARK_THEME;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_dark_theme;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_dark_theme_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_dark_theme_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_dark_theme_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_dark_theme;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_dark_theme;
    }

    @Override
    public void execute(Context context) {
        final UiModeManager um = context.getSystemService(UiModeManager.class);
        if (um != null) {
            um.setNightModeActivated(enable);
        }
    }

    public static DarkThemeAction fromJson(JSONObject obj) {
        return new DarkThemeAction(obj.optBoolean("enable", true));
    }
}
