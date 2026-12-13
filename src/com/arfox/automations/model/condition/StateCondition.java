/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.condition;

import android.app.NotificationManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.os.PowerManager;
import android.provider.Settings;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Shared binary condition checking current device/radio/power state. */
public final class StateCondition implements Condition {

    public final String type;
    public boolean expected;

    public StateCondition(String type, boolean expected) {
        this.type = type;
        this.expected = expected;
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public int getTitleRes() {
        switch (type) {
            case TYPE_WIFI_STATE: return R.string.automation_cond_wifi_state;
            case TYPE_BLUETOOTH: return R.string.automation_cond_bt;
            case TYPE_MOBILE_DATA: return R.string.automation_cond_mobile_data;
            case TYPE_AIRPLANE_MODE: return R.string.automation_cond_airplane;
            case TYPE_VPN: return R.string.automation_cond_vpn;
            case TYPE_BATTERY_SAVER: return R.string.automation_cond_battery_saver;
            case TYPE_SCREEN: return R.string.automation_cond_screen;
            case TYPE_DND: return R.string.automation_cond_dnd;
            default: return R.string.automation_conditions_category;
        }
    }

    @Override
    public int getDescriptionRes() {
        switch (type) {
            case TYPE_WIFI_STATE: return R.string.automation_cond_wifi_state_desc;
            case TYPE_BLUETOOTH: return R.string.automation_cond_bt_desc;
            case TYPE_MOBILE_DATA: return R.string.automation_cond_mobile_data_desc;
            case TYPE_AIRPLANE_MODE: return R.string.automation_cond_airplane_desc;
            case TYPE_VPN: return R.string.automation_cond_vpn_desc;
            case TYPE_BATTERY_SAVER: return R.string.automation_cond_battery_saver_desc;
            case TYPE_SCREEN: return R.string.automation_cond_screen_desc;
            case TYPE_DND: return R.string.automation_cond_dnd_desc;
            default: return R.string.automation_conditions_category;
        }
    }

    @Override
    public int getIconRes() {
        switch (type) {
            case TYPE_WIFI_STATE: return R.drawable.ic_automation_wifi_on;
            case TYPE_BLUETOOTH: return R.drawable.ic_automation_bluetooth_on;
            case TYPE_MOBILE_DATA: return R.drawable.ic_automation_mobile_data_on;
            case TYPE_AIRPLANE_MODE: return R.drawable.ic_automation_airplane_on;
            case TYPE_VPN: return R.drawable.ic_automation_vpn;
            case TYPE_BATTERY_SAVER: return R.drawable.ic_automation_battery_saver_on;
            case TYPE_SCREEN: return R.drawable.ic_automation_brightness;
            case TYPE_DND: return R.drawable.ic_automation_dnd_on;
            default: return R.drawable.ic_automation_schedule;
        }
    }

    public int getTrueLabelRes() {
        if (TYPE_SCREEN.equals(type)) return R.string.automation_cond_screen_on;
        return R.string.automation_cond_is_on;
    }

    public int getFalseLabelRes() {
        if (TYPE_SCREEN.equals(type)) return R.string.automation_cond_screen_off;
        return R.string.automation_cond_is_off;
    }

    @Override
    public String formatSummary(Context context) {
        return context.getString(expected ? getTrueLabelRes() : getFalseLabelRes());
    }

    @Override
    public boolean evaluate(Context context) {
        return currentState(context) == expected;
    }

    private boolean currentState(Context context) {
        switch (type) {
            case TYPE_WIFI_STATE: {
                final WifiManager wm = context.getSystemService(WifiManager.class);
                return wm != null && wm.isWifiEnabled();
            }
            case TYPE_BLUETOOTH: {
                final BluetoothManager bm = context.getSystemService(BluetoothManager.class);
                final BluetoothAdapter adapter = bm != null ? bm.getAdapter() : null;
                return adapter != null && adapter.isEnabled();
            }
            case TYPE_MOBILE_DATA: {
                TelephonyManager tm = context.getSystemService(TelephonyManager.class);
                if (tm == null) return false;
                final int subId = SubscriptionManager.getDefaultDataSubscriptionId();
                if (SubscriptionManager.isValidSubscriptionId(subId)) {
                    tm = tm.createForSubscriptionId(subId);
                }
                return tm.isDataEnabled();
            }
            case TYPE_AIRPLANE_MODE:
                return Settings.Global.getInt(context.getContentResolver(),
                        Settings.Global.AIRPLANE_MODE_ON, 0) != 0;
            case TYPE_VPN: {
                final ConnectivityManager cm = context.getSystemService(ConnectivityManager.class);
                if (cm == null) return false;
                final Network net = cm.getActiveNetwork();
                final NetworkCapabilities caps = net != null ? cm.getNetworkCapabilities(net) : null;
                return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
            }
            case TYPE_BATTERY_SAVER: {
                final PowerManager pm = context.getSystemService(PowerManager.class);
                return pm != null && pm.isPowerSaveMode();
            }
            case TYPE_SCREEN: {
                final PowerManager pm = context.getSystemService(PowerManager.class);
                return pm != null && pm.isInteractive();
            }
            case TYPE_DND: {
                final NotificationManager nm = context.getSystemService(NotificationManager.class);
                return nm != null && nm.getCurrentInterruptionFilter()
                        != NotificationManager.INTERRUPTION_FILTER_ALL;
            }
            default:
                return false;
        }
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", type)
                .put("expected", expected);
    }

    public static StateCondition fromJson(String type, JSONObject obj) {
        return new StateCondition(type, obj.optBoolean("expected", true));
    }
}
