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
    String TYPE_BRIGHTNESS = "brightness";
    String TYPE_SCREEN_TIMEOUT = "screen_timeout";
    String TYPE_DARK_THEME = "dark_theme";
    String TYPE_NIGHT_LIGHT = "night_light";
    String TYPE_DND = "dnd";
    String TYPE_RINGER_MODE = "ringer_mode";
    String TYPE_VOLUME = "volume";
    String TYPE_AUTO_ROTATE = "auto_rotate";
    String TYPE_BATTERY_SAVER = "battery_saver";
    String TYPE_DELAY = "delay";
    String TYPE_FORCE_STOP_APP = "force_stop_app";
    String TYPE_LAUNCH_APP = "launch_app";
    String TYPE_NOTIFICATION = "notification";
    String TYPE_REBOOT = "reboot";

    String getType();

    String formatSummary(Context context);

    void execute(Context context);

    JSONObject toJson() throws JSONException;

    static Action fromJson(JSONObject obj) {
        final String type = obj.optString("type", "");
        switch (type) {
            case TYPE_AIRPLANE_MODE: return AirplaneModeAction.fromJson(obj);
            case TYPE_WIFI: return WifiAction.fromJson(obj);
            case TYPE_BLUETOOTH: return BluetoothAction.fromJson(obj);
            case TYPE_MOBILE_DATA: return MobileDataAction.fromJson(obj);
            case TYPE_HOTSPOT: return HotspotAction.fromJson(obj);
            case TYPE_NFC: return NfcAction.fromJson(obj);
            case TYPE_LOCATION: return LocationAction.fromJson(obj);
            case TYPE_PRIVATE_DNS: return PrivateDnsAction.fromJson(obj);
            case TYPE_BRIGHTNESS: return BrightnessAction.fromJson(obj);
            case TYPE_SCREEN_TIMEOUT: return ScreenTimeoutAction.fromJson(obj);
            case TYPE_DARK_THEME: return DarkThemeAction.fromJson(obj);
            case TYPE_NIGHT_LIGHT: return NightLightAction.fromJson(obj);
            case TYPE_DND: return DndAction.fromJson(obj);
            case TYPE_RINGER_MODE: return RingerModeAction.fromJson(obj);
            case TYPE_VOLUME: return VolumeAction.fromJson(obj);
            case TYPE_AUTO_ROTATE: return AutoRotateAction.fromJson(obj);
            case TYPE_BATTERY_SAVER: return BatterySaverAction.fromJson(obj);
            case TYPE_DELAY: return DelayAction.fromJson(obj);
            case TYPE_FORCE_STOP_APP:
            case TYPE_LAUNCH_APP: return AppAction.fromJson(type, obj);
            case TYPE_NOTIFICATION: return NotificationAction.fromJson(obj);
            case TYPE_REBOOT: return new RebootAction();
            default: return null;
        }
    }
}
