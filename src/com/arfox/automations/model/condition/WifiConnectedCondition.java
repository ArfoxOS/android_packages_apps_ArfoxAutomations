/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.condition;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.text.TextUtils;

import com.arfox.automations.R;
import com.arfox.automations.model.trigger.WifiConnectedTrigger;

import org.json.JSONException;
import org.json.JSONObject;

/** Passes when active Wi-Fi connection (any or specific SSID) matches expected state. */
public final class WifiConnectedCondition implements Condition {

    public String ssid;
    public boolean connected;

    public WifiConnectedCondition(String ssid, boolean connected) {
        this.ssid = ssid == null ? "" : ssid;
        this.connected = connected;
    }

    @Override
    public String getType() {
        return TYPE_WIFI_CONNECTED;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_cond_wifi;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_cond_wifi_desc;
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
                ? R.string.automation_cond_wifi_yes
                : R.string.automation_cond_wifi_no);
    }

    @Override
    public boolean evaluate(Context context) {
        final ConnectivityManager cm = context.getSystemService(ConnectivityManager.class);
        if (cm == null) return !connected;
        final Network active = cm.getActiveNetwork();
        final NetworkCapabilities caps = active != null ? cm.getNetworkCapabilities(active) : null;
        boolean isWifi = caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        if (isWifi && !TextUtils.isEmpty(ssid)) {
            final String curSsid = WifiConnectedTrigger.currentWifiSsid(context);
            isWifi = ssid.equals(curSsid);
        }
        return isWifi == connected;
    }

    @SuppressWarnings("deprecation")
    public static String currentWifiSsid(Context context) {
        final WifiManager wm = context.getSystemService(WifiManager.class);
        if (wm == null) return "";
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

    public static WifiConnectedCondition fromJson(JSONObject obj) {
        return new WifiConnectedCondition(
                obj.optString("ssid", ""),
                obj.optBoolean("connected", true));
    }
}
