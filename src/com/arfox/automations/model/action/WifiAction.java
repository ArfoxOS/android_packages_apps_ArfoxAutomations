/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.net.wifi.WifiManager;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles Wi-Fi on or off. */
public final class WifiAction extends ToggleAction {

    public WifiAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_WIFI;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_wifi;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_wifi_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_wifi_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_wifi_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_wifi_on;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_wifi_off;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void execute(Context context) {
        final WifiManager wm = context.getSystemService(WifiManager.class);
        if (wm != null) {
            wm.setWifiEnabled(enable);
        }
    }

    public static WifiAction fromJson(JSONObject obj) {
        return new WifiAction(obj.optBoolean("enable", true));
    }
}
