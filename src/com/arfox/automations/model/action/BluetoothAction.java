/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles Bluetooth on or off. */
public final class BluetoothAction extends ToggleAction {

    public BluetoothAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_BLUETOOTH;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_bluetooth;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_bluetooth_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_bluetooth_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_bluetooth_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_bluetooth_on;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_bluetooth_off;
    }

    @Override
    public void execute(Context context) {
        final BluetoothManager bm = context.getSystemService(BluetoothManager.class);
        final BluetoothAdapter adapter = bm != null ? bm.getAdapter() : null;
        if (adapter == null) return;
        if (enable) {
            adapter.enable();
        } else {
            adapter.disable();
        }
    }

    public static BluetoothAction fromJson(JSONObject obj) {
        return new BluetoothAction(obj.optBoolean("enable", true));
    }
}
