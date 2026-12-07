/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.engine;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.arfox.automations.model.AutomationRule;
import com.arfox.automations.model.trigger.TimeTrigger;

import java.util.Calendar;

/** Schedules and cancels exact alarms for time-based automation rules. */
public final class AutomationScheduler {

    public static final String ACTION_TRIGGER = "com.arfox.automations.ACTION_AUTOMATION_TRIGGER";
    public static final String EXTRA_RULE_ID = "rule_id";

    private AutomationScheduler() {}

    public static void schedule(Context context, AutomationRule rule) {
        cancel(context, rule.id);
        if (!rule.enabled || !(rule.trigger instanceof TimeTrigger)) {
            return;
        }
        final AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) return;

        final long triggerAt = nextTriggerMillis((TimeTrigger) rule.trigger,
                System.currentTimeMillis());
        if (triggerAt <= 0) return;

        am.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                buildPendingIntent(context, rule.id));
    }

    public static void cancel(Context context, String ruleId) {
        final AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) return;
        am.cancel(buildPendingIntent(context, ruleId));
    }

    public static void rescheduleAll(Context context) {
        for (AutomationRule rule : AutomationStore.loadAll(context)) {
            schedule(context, rule);
        }
    }

    public static long nextTriggerMillis(TimeTrigger trigger, long nowMillis) {
        final Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(nowMillis);
        cal.set(Calendar.HOUR_OF_DAY, trigger.hour);
        cal.set(Calendar.MINUTE, trigger.minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (trigger.daysMask == 0) {
            if (cal.getTimeInMillis() <= nowMillis) {
                cal.add(Calendar.DAY_OF_YEAR, 1);
            }
            return cal.getTimeInMillis();
        }

        for (int offset = 0; offset <= 7; offset++) {
            final int dayIndex = TimeTrigger.dayIndexFromCalendar(cal.get(Calendar.DAY_OF_WEEK));
            if ((trigger.daysMask & (1 << dayIndex)) != 0 && cal.getTimeInMillis() > nowMillis) {
                return cal.getTimeInMillis();
            }
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return -1;
    }

    private static PendingIntent buildPendingIntent(Context context, String ruleId) {
        final Intent intent = new Intent(context, AutomationReceiver.class)
                .setAction(ACTION_TRIGGER)
                .putExtra(EXTRA_RULE_ID, ruleId);
        return PendingIntent.getBroadcast(
                context,
                ruleId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
