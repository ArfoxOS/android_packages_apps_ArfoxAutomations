/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.engine;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Receives scheduled rule alarms and system time/boot events to keep schedules current. */
public final class AutomationReceiver extends BroadcastReceiver {

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        final String action = intent.getAction();
        if (AutomationScheduler.ACTION_TRIGGER.equals(action)) {
            final String ruleId = intent.getStringExtra(AutomationScheduler.EXTRA_RULE_ID);
            if (ruleId != null) {
                final PendingResult pending = goAsync();
                final Context appCtx = context.getApplicationContext();
                WORKER.execute(() -> {
                    try {
                        AutomationExecutor.onRuleTriggered(appCtx, ruleId);
                    } finally {
                        pending.finish();
                    }
                });
            }
        } else if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            AutomationScheduler.rescheduleAll(context);
        }
    }
}
