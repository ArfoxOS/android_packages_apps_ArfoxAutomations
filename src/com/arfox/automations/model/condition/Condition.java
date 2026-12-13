/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.condition;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

/** Base contract for automation conditions evaluated before running actions. */
public interface Condition {

    String TYPE_TIME_RANGE = "time_range";
    String TYPE_DAY_OF_WEEK = "day_of_week";
    String TYPE_CHARGING = "charging";
    String TYPE_WIFI_CONNECTED = "wifi_connected";
    String TYPE_WIFI_STATE = "wifi_state";
    String TYPE_BLUETOOTH = "bluetooth";
    String TYPE_BLUETOOTH_CONNECTED = "bluetooth_connected";
    String TYPE_MOBILE_DATA = "mobile_data";
    String TYPE_AIRPLANE_MODE = "airplane_mode";
    String TYPE_VPN = "vpn";
    String TYPE_BATTERY_LEVEL = "battery_level";
    String TYPE_BATTERY_SAVER = "battery_saver";
    String TYPE_SCREEN = "screen";
    String TYPE_DND = "dnd";

    String getType();

    int getTitleRes();

    int getDescriptionRes();

    int getIconRes();

    String formatSummary(Context context);

    boolean evaluate(Context context);

    JSONObject toJson() throws JSONException;

    static Condition fromJson(JSONObject obj) {
        final String type = obj.optString("type", "");
        switch (type) {
            case TYPE_TIME_RANGE:
                return TimeRangeCondition.fromJson(obj);
            case TYPE_DAY_OF_WEEK:
                return DayOfWeekCondition.fromJson(obj);
            case TYPE_CHARGING:
                return ChargingCondition.fromJson(obj);
            case TYPE_WIFI_CONNECTED:
                return WifiConnectedCondition.fromJson(obj);
            case TYPE_BLUETOOTH_CONNECTED:
                return BluetoothConnectedCondition.fromJson(obj);
            case TYPE_BATTERY_LEVEL:
                return BatteryLevelCondition.fromJson(obj);
            case TYPE_WIFI_STATE:
            case TYPE_BLUETOOTH:
            case TYPE_MOBILE_DATA:
            case TYPE_AIRPLANE_MODE:
            case TYPE_VPN:
            case TYPE_BATTERY_SAVER:
            case TYPE_SCREEN:
            case TYPE_DND:
                return StateCondition.fromJson(type, obj);
            default:
                return null;
        }
    }
}
