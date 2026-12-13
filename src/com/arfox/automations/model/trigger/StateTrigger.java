/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.trigger;

import android.content.Context;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Shared trigger for binary system state transitions (on/off, connected/disconnected). */
public final class StateTrigger implements Trigger {

    public final String type;
    public boolean enabled;

    public StateTrigger(String type, boolean enabled) {
        this.type = type;
        this.enabled = enabled;
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public int getTitleRes() {
        switch (type) {
            case TYPE_CHARGER: return R.string.automation_trigger_charger;
            case TYPE_WIFI_STATE: return R.string.automation_trigger_wifi_state;
            case TYPE_WIFI_CONNECTED: return R.string.automation_trigger_wifi_connected;
            case TYPE_BLUETOOTH_STATE: return R.string.automation_trigger_bt_state;
            case TYPE_AIRPLANE_MODE: return R.string.automation_trigger_airplane;
            case TYPE_DND: return R.string.automation_trigger_dnd;
            case TYPE_BATTERY_LOW: return R.string.automation_trigger_battery_low;
            case TYPE_BATTERY_SAVER: return R.string.automation_trigger_battery_saver;
            default: return R.string.automation_trigger_type;
        }
    }

    @Override
    public int getDescriptionRes() {
        switch (type) {
            case TYPE_CHARGER: return R.string.automation_trigger_charger_desc;
            case TYPE_WIFI_STATE: return R.string.automation_trigger_wifi_state_desc;
            case TYPE_WIFI_CONNECTED: return R.string.automation_trigger_wifi_connected_desc;
            case TYPE_BLUETOOTH_STATE: return R.string.automation_trigger_bt_state_desc;
            case TYPE_AIRPLANE_MODE: return R.string.automation_trigger_airplane_desc;
            case TYPE_DND: return R.string.automation_trigger_dnd_desc;
            case TYPE_BATTERY_LOW: return R.string.automation_trigger_battery_low_desc;
            case TYPE_BATTERY_SAVER: return R.string.automation_trigger_battery_saver_desc;
            default: return R.string.automation_trigger_type;
        }
    }

    @Override
    public int getIconRes() {
        switch (type) {
            case TYPE_CHARGER: return R.drawable.ic_automation_charging;
            case TYPE_WIFI_STATE:
            case TYPE_WIFI_CONNECTED: return R.drawable.ic_automation_wifi_on;
            case TYPE_BLUETOOTH_STATE: return R.drawable.ic_automation_bluetooth_on;
            case TYPE_AIRPLANE_MODE: return R.drawable.ic_automation_airplane_on;
            case TYPE_DND: return R.drawable.ic_automation_dnd_on;
            case TYPE_BATTERY_LOW:
            case TYPE_BATTERY_SAVER: return R.drawable.ic_automation_battery_saver_on;
            default: return R.drawable.ic_automation_schedule;
        }
    }

    public int getTrueLabelRes() {
        switch (type) {
            case TYPE_CHARGER: return R.string.automation_state_plugged;
            case TYPE_WIFI_CONNECTED: return R.string.automation_state_connected;
            case TYPE_BATTERY_LOW: return R.string.automation_state_low;
            default: return R.string.automation_state_turned_on;
        }
    }

    public int getFalseLabelRes() {
        switch (type) {
            case TYPE_CHARGER: return R.string.automation_state_unplugged;
            case TYPE_WIFI_CONNECTED: return R.string.automation_state_disconnected;
            case TYPE_BATTERY_LOW: return R.string.automation_state_okay;
            default: return R.string.automation_state_turned_off;
        }
    }

    @Override
    public String formatSummary(Context context) {
        return context.getString(getTitleRes()) + " · "
                + context.getString(enabled ? getTrueLabelRes() : getFalseLabelRes());
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", type)
                .put("enabled", enabled);
    }

    public static StateTrigger fromJson(String type, JSONObject obj) {
        return new StateTrigger(type, obj.optBoolean("enabled", true));
    }
}
