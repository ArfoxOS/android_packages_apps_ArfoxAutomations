/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.text.TextUtils;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Launches or force-stops a target application package. */
public final class AppAction implements Action {

    public final String type;
    public String packageName;

    public AppAction(String type, String packageName) {
        this.type = type;
        this.packageName = packageName == null ? "" : packageName;
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public String formatSummary(Context context) {
        if (TextUtils.isEmpty(packageName)) {
            return context.getString(R.string.automation_app_none);
        }
        try {
            final PackageManager pm = context.getPackageManager();
            final ApplicationInfo info = pm.getApplicationInfo(packageName, 0);
            return pm.getApplicationLabel(info).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return packageName;
        }
    }

    @Override
    public void execute(Context context) {
        if (TextUtils.isEmpty(packageName)) return;
        if (TYPE_FORCE_STOP_APP.equals(type)) {
            final ActivityManager am = context.getSystemService(ActivityManager.class);
            if (am != null) {
                am.forceStopPackage(packageName);
            }
        } else if (TYPE_LAUNCH_APP.equals(type)) {
            final Intent launch = context.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(launch);
            }
        }
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", type)
                .put("packageName", packageName);
    }

    public static AppAction fromJson(String type, JSONObject obj) {
        return new AppAction(type, obj.optString("packageName", ""));
    }
}
