/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles mobile data on or off for the default data subscription. */
public final class MobileDataAction extends ToggleAction {

    public MobileDataAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_MOBILE_DATA;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_mobile_data;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_mobile_data_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_mobile_data_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_mobile_data_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_mobile_data_on;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_mobile_data_off;
    }

    @Override
    public void execute(Context context) {
        TelephonyManager tm = context.getSystemService(TelephonyManager.class);
        if (tm == null) return;
        final int subId = SubscriptionManager.getDefaultDataSubscriptionId();
        if (SubscriptionManager.isValidSubscriptionId(subId)) {
            tm = tm.createForSubscriptionId(subId);
        }
        tm.setDataEnabledForReason(TelephonyManager.DATA_ENABLED_REASON_USER, enable);
    }

    public static MobileDataAction fromJson(JSONObject obj) {
        return new MobileDataAction(obj.optBoolean("enable", true));
    }
}
