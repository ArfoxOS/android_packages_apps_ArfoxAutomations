/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.condition;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.text.TextUtils;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Set;

/** Passes when any or a specific paired Bluetooth device is connected or disconnected. */
public final class BluetoothConnectedCondition implements Condition {

    public String address;
    public String deviceName;
    public boolean connected;

    public BluetoothConnectedCondition(String address, String deviceName, boolean connected) {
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
        return R.string.automation_cond_bt_connected;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_cond_bt_connected_desc;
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
                ? R.string.automation_cond_wifi_yes
                : R.string.automation_cond_wifi_no);
    }

    @Override
    public boolean evaluate(Context context) {
        final BluetoothManager bm = context.getSystemService(BluetoothManager.class);
        final BluetoothAdapter adapter = bm != null ? bm.getAdapter() : null;
        if (adapter == null || !adapter.isEnabled()) {
            return !connected;
        }
        final Set<BluetoothDevice> bonded = adapter.getBondedDevices();
        if (bonded == null) return !connected;
        boolean isConn = false;
        for (BluetoothDevice device : bonded) {
            if (!TextUtils.isEmpty(address) && !address.equals(device.getAddress())) {
                continue;
            }
            if (device.isConnected()) {
                isConn = true;
                break;
            }
        }
        return isConn == connected;
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_BLUETOOTH_CONNECTED)
                .put("address", address)
                .put("deviceName", deviceName)
                .put("connected", connected);
    }

    public static BluetoothConnectedCondition fromJson(JSONObject obj) {
        return new BluetoothConnectedCondition(
                obj.optString("address", ""),
                obj.optString("deviceName", ""),
                obj.optBoolean("connected", true));
    }
}
