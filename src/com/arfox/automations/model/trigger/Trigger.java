/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.trigger;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

/** Base contract for automation triggers. */
public interface Trigger {

    String TYPE_TIME = "time";
    String TYPE_INTERVAL = "interval";
    String TYPE_BOOT = "boot";
    String TYPE_CHARGER = "charger";
    String TYPE_WIFI_STATE = "wifi_state";
    String TYPE_WIFI_CONNECTED = "wifi_connected";
    String TYPE_BLUETOOTH_STATE = "bluetooth_state";
    String TYPE_BLUETOOTH_CONNECTED = "bluetooth_connected";
    String TYPE_AIRPLANE_MODE = "airplane_mode";
    String TYPE_DND = "dnd";
    String TYPE_BATTERY_LOW = "battery_low";
    String TYPE_BATTERY_SAVER = "battery_saver";

    String getType();

    int getTitleRes();

    int getDescriptionRes();

    int getIconRes();

    String formatSummary(Context context);

    JSONObject toJson() throws JSONException;

    static Trigger fromJson(JSONObject obj) {
        final String type = obj.optString("type", TYPE_TIME);
        switch (type) {
            case TYPE_TIME:
                return TimeTrigger.fromJson(obj);
            case TYPE_INTERVAL:
                return IntervalTrigger.fromJson(obj);
            case TYPE_BOOT:
                return new BootTrigger();
            case TYPE_WIFI_CONNECTED:
                return WifiConnectedTrigger.fromJson(obj);
            case TYPE_BLUETOOTH_CONNECTED:
                return BluetoothConnectedTrigger.fromJson(obj);
            case TYPE_CHARGER:
            case TYPE_WIFI_STATE:
            case TYPE_BLUETOOTH_STATE:
            case TYPE_AIRPLANE_MODE:
            case TYPE_DND:
            case TYPE_BATTERY_LOW:
            case TYPE_BATTERY_SAVER:
                return StateTrigger.fromJson(type, obj);
            default:
                return null;
        }
    }
}
