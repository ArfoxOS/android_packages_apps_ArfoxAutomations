/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.trigger;

import android.content.Context;
import android.text.TextUtils;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Trigger fired when any or a specific paired Bluetooth device connects or disconnects. */
public final class BluetoothConnectedTrigger implements Trigger {

    public String address;
    public String deviceName;
    public boolean connected;

    public BluetoothConnectedTrigger(String address, String deviceName, boolean connected) {
        this.address = address == null ? "" : address;
        this.deviceName = deviceName == null ? "" : deviceName;
        this.connected = connected;
    }

    @Override
    public String getType() {
        return TYPE_BLUETOOTH_CONNECTED;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_trigger_bt_connected;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_trigger_bt_connected_desc;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_automation_bluetooth_on;
    }

    public String targetLabel(Context context) {
        if (TextUtils.isEmpty(address)) {
            return context.getString(R.string.automation_bt_any_device);
        }
        return TextUtils.isEmpty(deviceName) ? address : deviceName;
    }

    @Override
    public String formatSummary(Context context) {
        return targetLabel(context) + " · " + context.getString(connected
                ? R.string.automation_state_connected
                : R.string.automation_state_disconnected);
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_BLUETOOTH_CONNECTED)
                .put("address", address)
                .put("deviceName", deviceName)
                .put("connected", connected);
    }

    public static BluetoothConnectedTrigger fromJson(JSONObject obj) {
        return new BluetoothConnectedTrigger(
                obj.optString("address", ""),
                obj.optString("deviceName", ""),
                obj.optBoolean("connected", true));
    }
}
