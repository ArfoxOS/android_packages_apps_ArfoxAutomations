/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model.condition;

import android.content.Context;

import com.arfox.automations.R;
import com.arfox.automations.model.trigger.TimeTrigger;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

/** Passes when current day of week matches the selected weekday bitmask. */
public final class DayOfWeekCondition implements Condition {

    public int daysMask;

    public DayOfWeekCondition(int daysMask) {
        this.daysMask = daysMask;
    }

    @Override
    public String getType() {
        return TYPE_DAY_OF_WEEK;
    }

    @Override
    public int getTitleRes() {
        return R.string.automation_cond_days;
    }

    @Override
    public int getDescriptionRes() {
        return R.string.automation_cond_days_desc;
    }

    @Override
    public int getIconRes() {
        return R.drawable.ic_automation_schedule;
    }

    @Override
    public String formatSummary(Context context) {
        return new TimeTrigger(0, 0, daysMask).formatDays(context);
    }

    @Override
    public boolean evaluate(Context context) {
        if (daysMask == 0) return false;
        final int dayIndex = TimeTrigger.dayIndexFromCalendar(
                Calendar.getInstance().get(Calendar.DAY_OF_WEEK));
        return (daysMask & (1 << dayIndex)) != 0;
    }

    @Override
    public JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("type", TYPE_DAY_OF_WEEK)
                .put("daysMask", daysMask);
    }

    public static DayOfWeekCondition fromJson(JSONObject obj) {
        return new DayOfWeekCondition(obj.optInt("daysMask", TimeTrigger.ALL_DAYS));
    }
}
