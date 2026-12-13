/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.action;

import android.content.Context;
import android.media.AudioManager;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

/** Sets volume percentage for a specific audio stream. */
public final class VolumeAction implements Action {

    public int stream;
    public int percent;

    public VolumeAction(int stream, int percent) {
        this.stream = stream;
        this.percent = Math.max(0, Math.min(100, percent));
    }

    @Override
    public String getType() {
        return TYPE_VOLUME;
    }

    @Override
    public String formatSummary(Context context) {
        return context.getString(streamLabelRes(stream)) + " · "
                + context.getString(R.string.automation_percent_value, percent);
    }

    public static int streamLabelRes(int stream) {
        switch (stream) {
            case AudioManager.STREAM_RING: return R.string.automation_volume_ring;
            case AudioManager.STREAM_ALARM: return R.string.automation_volume_alarm;
            case AudioManager.STREAM_NOTIFICATION: return R.string.automation_volume_notification;
            default: return R.string.automation_volume_media;
        }
    }

    @Override
    public void execute(Context context) {
        final AudioManager am = context.getSystemService(AudioManager.class);
        if (am == null) return;
        final int max = am.getStreamMaxVolume(stream);
        final int target = Math.round(percent * max / 100f);
        am.setStreamVolume(stream, target, 0);
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_VOLUME)
                .put("stream", stream)
                .put("percent", percent);
    }

    public static VolumeAction fromJson(JSONObject obj) {
        return new VolumeAction(
                obj.optInt("stream", AudioManager.STREAM_MUSIC),
                obj.optInt("percent", 50));
    }
}
