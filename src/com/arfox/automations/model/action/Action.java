/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

/** Base contract for automation actions executed when triggers and conditions match. */
public interface Action {

    String TYPE_AIRPLANE_MODE = "airplane_mode";
    String TYPE_WIFI = "wifi";
    String TYPE_BLUETOOTH = "bluetooth";
    String TYPE_MOBILE_DATA = "mobile_data";
    String TYPE_HOTSPOT = "hotspot";
    String TYPE_NFC = "nfc";
    String TYPE_LOCATION = "location";
    String TYPE_PRIVATE_DNS = "private_dns";

    String getType();

    String formatSummary(Context context);

    void execute(Context context);

    JSONObject toJson() throws JSONException;

    static Action fromJson(JSONObject obj) {
        final String type = obj.optString("type", "");
        switch (type) {
            case TYPE_AIRPLANE_MODE:
                return AirplaneModeAction.fromJson(obj);
            case TYPE_WIFI:
                return WifiAction.fromJson(obj);
            case TYPE_BLUETOOTH:
                return BluetoothAction.fromJson(obj);
            case TYPE_MOBILE_DATA:
                return MobileDataAction.fromJson(obj);
            case TYPE_HOTSPOT:
                return HotspotAction.fromJson(obj);
            case TYPE_NFC:
                return NfcAction.fromJson(obj);
            case TYPE_LOCATION:
                return LocationAction.fromJson(obj);
            case TYPE_PRIVATE_DNS:
                return PrivateDnsAction.fromJson(obj);
            default:
                return null;
        }
    }
}
