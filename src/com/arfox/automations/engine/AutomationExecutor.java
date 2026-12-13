/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.engine;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.arfox.automations.model.AutomationRule;
import com.arfox.automations.model.action.Action;
import com.arfox.automations.model.condition.Condition;
import com.arfox.automations.model.trigger.TimeTrigger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Evaluates conditions and executes actions when a rule triggers or is run manually. */
public final class AutomationExecutor {

    private static final String TAG = "AutomationExecutor";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private AutomationExecutor() {}

    public static void onRuleTriggered(Context context, String ruleId) {
        final AutomationRule rule = AutomationStore.findById(context, ruleId);
        if (rule == null || !rule.enabled) {
            return;
        }
        executeRule(context, rule, false);
    }

    public static void runNow(Context context, AutomationRule rule, Runnable onComplete) {
        final Context appCtx = context.getApplicationContext();
        WORKER.execute(() -> {
            executeRule(appCtx, rule, true);
            if (onComplete != null) {
                MAIN.post(onComplete);
            }
        });
    }

    private static void executeRule(Context context, AutomationRule rule, boolean manual) {
        boolean success = true;
        try {
            if (manual || allConditionsMet(context, rule)) {
                for (Action action : rule.actions) {
                    action.execute(context);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Rule execution failed: " + rule.id, e);
            success = false;
        }

        rule.lastRunMillis = System.currentTimeMillis();
        rule.lastRunSuccess = success;

        if (!manual && rule.trigger instanceof TimeTrigger
                && ((TimeTrigger) rule.trigger).daysMask == 0) {
            rule.enabled = false;
            AutomationStore.upsert(context, rule);
        } else {
            if (AutomationStore.findById(context, rule.id) != null
                    || rule.trigger != null || !rule.actions.isEmpty()) {
                AutomationStore.upsert(context, rule);
            }
            if (!manual) {
                AutomationScheduler.schedule(context, rule);
            }
        }
    }

    private static boolean allConditionsMet(Context context, AutomationRule rule) {
        for (Condition condition : rule.conditions) {
            if (!condition.evaluate(context)) {
                return false;
            }
        }
        return true;
    }
}
