/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.net.TetheringManager;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles Wi-Fi hotspot on or off. */
public final class HotspotAction extends ToggleAction {

    public HotspotAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_HOTSPOT;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_hotspot;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_hotspot_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_hotspot_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_hotspot_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_hotspot;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_hotspot;
    }

    @Override
    public void execute(Context context) {
        final TetheringManager tm = context.getSystemService(TetheringManager.class);
        if (tm == null) return;
        if (enable) {
            tm.startTethering(new TetheringManager.TetheringRequest.Builder(
                    TetheringManager.TETHERING_WIFI).build(),
                    Runnable::run,
                    new TetheringManager.StartTetheringCallback() {});
        } else {
            tm.stopTethering(TetheringManager.TETHERING_WIFI);
        }
    }

    public static HotspotAction fromJson(JSONObject obj) {
        return new HotspotAction(obj.optBoolean("enable", true));
    }
}
