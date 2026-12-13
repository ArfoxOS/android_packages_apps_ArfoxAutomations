/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.trigger;

import android.content.Context;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.text.TextUtils;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Trigger fired when any or a specific Wi-Fi network connects or disconnects. */
public final class WifiConnectedTrigger implements Trigger {

    public String ssid;
    public boolean connected;

    public WifiConnectedTrigger(String ssid, boolean connected) {
        this.ssid = ssid == null ? "" : ssid;
        this.connected = connected;
    }

    @Override
    public String getType() {
        return TYPE_WIFI_CONNECTED;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_trigger_wifi_connected;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_trigger_wifi_connected_desc;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_automation_wifi_on;
    }

    public String targetLabel(Context context) {
        return TextUtils.isEmpty(ssid)
                ? context.getString(R.string.automation_wifi_any_network) : ssid;
    }

    @Override
    public String formatSummary(Context context) {
        return targetLabel(context) + " · " + context.getString(connected
                ? R.string.automation_state_connected
                : R.string.automation_state_disconnected);
    }

    public static String currentWifiSsid(Context context) {
        final WifiManager wm = context.getSystemService(WifiManager.class);
        if (wm == null) return "";
        @SuppressWarnings("deprecation")
        final WifiInfo info = wm.getConnectionInfo();
        if (info == null || info.getSSID() == null) return "";
        String raw = info.getSSID();
        if (raw.startsWith("\"") && raw.endsWith("\"") && raw.length() >= 2) {
            raw = raw.substring(1, raw.length() - 1);
        }
        return "<unknown ssid>".equals(raw) ? "" : raw;
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_WIFI_CONNECTED)
                .put("ssid", ssid)
                .put("connected", connected);
    }

    public static WifiConnectedTrigger fromJson(JSONObject obj) {
        return new WifiConnectedTrigger(
                obj.optString("ssid", ""),
                obj.optBoolean("connected", true));
    }
}
