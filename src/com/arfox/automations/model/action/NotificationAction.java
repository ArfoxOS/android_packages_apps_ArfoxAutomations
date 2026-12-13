/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.text.TextUtils;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Posts a local system notification. */
public final class NotificationAction implements Action {

    private static final String CHANNEL_ID = "automations_alerts";

    public String title;
    public String message;

    public NotificationAction(String title, String message) {
        this.title = title == null ? "" : title;
        this.message = message == null ? "" : message;
    }

    @Override
    public String getType() {
        return TYPE_NOTIFICATION;
    }

    @Override
    public String formatSummary(Context context) {
        if (!TextUtils.isEmpty(title)) return title;
        if (!TextUtils.isEmpty(message)) return message;
        return context.getString(R.string.automation_action_notify);
    }

    @Override
    public void execute(Context context) {
        final NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm == null) return;
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            nm.createNotificationChannel(new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.automations_title),
                    NotificationManager.IMPORTANCE_DEFAULT));
        }
        final String resolvedTitle = TextUtils.isEmpty(title)
                ? context.getString(R.string.automations_title) : title;
        final Notification n = new Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.arfox_automation)
                .setContentTitle(resolvedTitle)
                .setContentText(message)
                .setAutoCancel(true)
                .build();
        nm.notify((int) System.currentTimeMillis(), n);
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_NOTIFICATION)
                .put("title", title)
                .put("message", message);
    }

    public static NotificationAction fromJson(JSONObject obj) {
        return new NotificationAction(
                obj.optString("title", ""),
                obj.optString("message", ""));
    }
}
