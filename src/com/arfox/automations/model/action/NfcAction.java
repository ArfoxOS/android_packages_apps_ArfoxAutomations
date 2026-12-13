/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.nfc.NfcAdapter;

import com.arfox.automations.R;

import org.json.JSONObject;

/** Toggles NFC on or off. */
public final class NfcAction extends ToggleAction {

    public NfcAction(boolean enable) {
        super(enable);
    }

    @Override
    public String getType() {
        return TYPE_NFC;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_action_nfc;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_action_nfc_desc;
    }

    @Override
    public int getOnSummaryRes() {
        return R.string.automation_action_nfc_on;
    }

    @Override
    public int getOffSummaryRes() {
        return R.string.automation_action_nfc_off;
    }

    @Override
    public int getOnIconRes() {
        return R.drawable.ic_automation_nfc;
    }

    @Override
    public int getOffIconRes() {
        return R.drawable.ic_automation_nfc;
    }

    @Override
    public void execute(Context context) {
        final NfcAdapter nfc = NfcAdapter.getDefaultAdapter(context);
        if (nfc == null) return;
        if (enable) {
            nfc.enable();
        } else {
            nfc.disable();
        }
    }

    public static NfcAction fromJson(JSONObject obj) {
        return new NfcAction(obj.optBoolean("enable", true));
    }
}
