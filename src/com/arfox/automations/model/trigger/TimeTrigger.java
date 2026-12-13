/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.trigger;

import android.content.Context;
import android.text.format.DateFormat;

import com.arfox.automations.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Time-of-day trigger with optional weekday bitmask (bit 0 = Mon .. bit 6 = Sun; 0 = once). */
public final class TimeTrigger implements Trigger {

    public static final int ALL_DAYS = 0x7F;
    private static final int[] CALENDAR_DAYS = {
            Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
            Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
    };

    public int hour;
    public int minute;
    public int daysMask;

    public TimeTrigger(int hour, int minute, int daysMask) {
        this.hour = hour;
        this.minute = minute;
        this.daysMask = daysMask;
    }

    @Override
    public String getType() {
        return TYPE_TIME;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_trigger_time;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_trigger_time_desc;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_automation_schedule;
    }

    public String formatTime(Context context) {
        final Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        return DateFormat.getTimeFormat(context).format(cal.getTime());
    }

    public String formatDays(Context context) {
        if (daysMask == 0) {
            return context.getString(R.string.automation_days_once);
        }
        if ((daysMask & ALL_DAYS) == ALL_DAYS) {
            return context.getString(R.string.automation_days_everyday);
        }
        final String[] shortNames = context.getResources()
                .getStringArray(R.array.automation_day_short_names);
        final List<String> selected = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            if ((daysMask & (1 << i)) != 0) {
                selected.add(shortNames[i]);
            }
        }
        return String.join(", ", selected);
    }

    @Override
    public String formatSummary(Context context) {
        return String.format(Locale.getDefault(), "%s · %s",
                formatTime(context), formatDays(context));
    }

    public static int dayIndexFromCalendar(int calendarDayOfWeek) {
        for (int i = 0; i < CALENDAR_DAYS.length; i++) {
            if (CALENDAR_DAYS[i] == calendarDayOfWeek) {
                return i;
            }
        }
        return 0;
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_TIME)
                .put("hour", hour)
                .put("minute", minute)
                .put("daysMask", daysMask);
    }

    public static TimeTrigger fromJson(JSONObject obj) {
        return new TimeTrigger(
                obj.optInt("hour", 8),
                obj.optInt("minute", 0),
                obj.optInt("daysMask", ALL_DAYS));
    }
}
