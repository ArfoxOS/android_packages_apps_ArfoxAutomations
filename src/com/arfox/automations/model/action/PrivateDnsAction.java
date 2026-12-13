/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.provider.Settings;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Sets system Private DNS mode and optional hostname. */
public final class PrivateDnsAction implements Action {

    public static final String MODE_OFF = "off";
    public static final String MODE_AUTO = "opportunistic";
    public static final String MODE_HOSTNAME = "hostname";

    public String mode;
    public String hostname;

    public PrivateDnsAction(String mode, String hostname) {
        this.mode = mode;
        this.hostname = hostname == null ? "" : hostname;
    }

    @Override
    public String getType() {
        return TYPE_PRIVATE_DNS;
    }

    @Override
    public String formatSummary(Context context) {
        if (MODE_OFF.equals(mode)) {
            return context.getString(R.string.automation_dns_off);
        }
        if (MODE_AUTO.equals(mode)) {
            return context.getString(R.string.automation_dns_auto);
        }
        return hostname;
    }

    @Override
    public void execute(Context context) {
        if (MODE_HOSTNAME.equals(mode) && !hostname.isEmpty()) {
            Settings.Global.putString(context.getContentResolver(),
                    Settings.Global.PRIVATE_DNS_SPECIFIER, hostname);
        }
        Settings.Global.putString(context.getContentResolver(),
                Settings.Global.PRIVATE_DNS_MODE, mode);
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_PRIVATE_DNS)
                .put("mode", mode)
                .put("hostname", hostname);
    }

    public static PrivateDnsAction fromJson(JSONObject obj) {
        return new PrivateDnsAction(
                obj.optString("mode", MODE_HOSTNAME),
                obj.optString("hostname", "dns.adguard-dns.com"));
    }
}
