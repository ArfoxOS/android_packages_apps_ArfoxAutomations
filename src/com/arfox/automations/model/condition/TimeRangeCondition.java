/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.condition;

import android.content.Context;
import android.text.format.DateFormat;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

/** Passes when current wall-clock time falls within [start, end] (supports overnight ranges). */
public final class TimeRangeCondition implements Condition {

    public int startHour;
    public int startMinute;
    public int endHour;
    public int endMinute;

    public TimeRangeCondition(int startHour, int startMinute, int endHour, int endMinute) {
        this.startHour = startHour;
        this.startMinute = startMinute;
        this.endHour = endHour;
        this.endMinute = endMinute;
    }

    @Override
    public String getType() {
        return TYPE_TIME_RANGE;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_cond_time_range;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_cond_time_range_desc;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_automation_schedule;
    }

    @Override
    public String formatSummary(Context context) {
        return formatHm(context, startHour, startMinute)
                + " – " + formatHm(context, endHour, endMinute);
    }

    @Override
    public boolean evaluate(Context context) {
        final Calendar now = Calendar.getInstance();
        final int cur = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        final int start = startHour * 60 + startMinute;
        final int end = endHour * 60 + endMinute;
        if (start <= end) {
            return cur >= start && cur <= end;
        }
        return cur >= start || cur <= end;
    }

    private static String formatHm(Context context, int hour, int minute) {
        final Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        return DateFormat.getTimeFormat(context).format(cal.getTime());
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_TIME_RANGE)
                .put("startHour", startHour)
                .put("startMinute", startMinute)
                .put("endHour", endHour)
                .put("endMinute", endMinute);
    }

    public static TimeRangeCondition fromJson(JSONObject obj) {
        return new TimeRangeCondition(
                obj.optInt("startHour", 22),
                obj.optInt("startMinute", 0),
                obj.optInt("endHour", 7),
                obj.optInt("endMinute", 0));
    }
}
