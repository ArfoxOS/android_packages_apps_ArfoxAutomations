/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.engine;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.PersistableBundle;

import com.arfox.automations.model.AutomationRule;
import com.arfox.automations.model.trigger.IntervalTrigger;
import com.arfox.automations.model.trigger.TimeTrigger;

import java.util.Calendar;

/** Schedules and cancels exact alarms and JobScheduler jobs for automation rules. */
public final class AutomationScheduler {

    public static final String ACTION_TRIGGER = "com.arfox.automations.ACTION_AUTOMATION_TRIGGER";
    public static final String EXTRA_RULE_ID = "rule_id";

    private AutomationScheduler() {}

    public static void schedule(Context context, AutomationRule rule) {
        cancelInternal(context, rule.id);
        if (rule.enabled && rule.trigger != null) {
            if (rule.trigger instanceof TimeTrigger) {
                scheduleAlarm(context, rule.id, (TimeTrigger) rule.trigger);
            } else if (rule.trigger instanceof IntervalTrigger) {
                scheduleIntervalJob(context, rule.id, (IntervalTrigger) rule.trigger);
            }
        }
        TriggerService.sync(context);
    }

    public static void cancel(Context context, String ruleId) {
        cancelInternal(context, ruleId);
        TriggerService.sync(context);
    }

    private static void cancelInternal(Context context, String ruleId) {
        final AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am != null) {
            am.cancel(buildPendingIntent(context, ruleId));
        }
        final JobScheduler js = context.getSystemService(JobScheduler.class);
        if (js != null) {
            js.cancel(jobIdFor(ruleId));
        }
    }

    public static void rescheduleAll(Context context) {
        for (AutomationRule rule : AutomationStore.loadAll(context)) {
            cancelInternal(context, rule.id);
            if (rule.enabled && rule.trigger instanceof TimeTrigger) {
                scheduleAlarm(context, rule.id, (TimeTrigger) rule.trigger);
            } else if (rule.enabled && rule.trigger instanceof IntervalTrigger) {
                scheduleIntervalJob(context, rule.id, (IntervalTrigger) rule.trigger);
            }
        }
        TriggerService.sync(context);
    }

    private static void scheduleAlarm(Context context, String ruleId, TimeTrigger trigger) {
        final AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) return;
        final long triggerAt = nextTriggerMillis(trigger, System.currentTimeMillis());
        if (triggerAt <= 0) return;
        am.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                buildPendingIntent(context, ruleId));
    }

    private static void scheduleIntervalJob(Context context, String ruleId, IntervalTrigger trigger) {
        final JobScheduler js = context.getSystemService(JobScheduler.class);
        if (js == null) return;
        final PersistableBundle extras = new PersistableBundle();
        extras.putString(AutomationJobService.EXTRA_RULE_ID, ruleId);
        final JobInfo job = new JobInfo.Builder(
                jobIdFor(ruleId),
                new ComponentName(context, AutomationJobService.class))
                .setPeriodic(trigger.minutes * 60_000L)
                .setPersisted(true)
                .setExtras(extras)
                .build();
        js.schedule(job);
    }

    private static void scheduleWifiConnectedJob(Context context, String ruleId) {
        final JobScheduler js = context.getSystemService(JobScheduler.class);
        if (js == null) return;
        final PersistableBundle extras = new PersistableBundle();
        extras.putString(AutomationJobService.EXTRA_RULE_ID, ruleId);
        final JobInfo job = new JobInfo.Builder(
                jobIdFor(ruleId),
                new ComponentName(context, AutomationJobService.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED)
                .setPersisted(true)
                .setExtras(extras)
                .build();
        js.schedule(job);
    }

    private static int jobIdFor(String ruleId) {
        return (ruleId.hashCode() & 0x7FFFFFFF) + 1000;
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
