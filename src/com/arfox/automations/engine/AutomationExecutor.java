/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.engine;

import android.content.Context;

import com.arfox.automations.model.AutomationRule;
import com.arfox.automations.model.action.Action;
import com.arfox.automations.model.condition.Condition;
import com.arfox.automations.model.trigger.TimeTrigger;

/** Evaluates conditions and executes actions when a rule triggers. */
public final class AutomationExecutor {

    private AutomationExecutor() {}

    public static void onRuleTriggered(Context context, String ruleId) {
        final AutomationRule rule = AutomationStore.findById(context, ruleId);
        if (rule == null || !rule.enabled) {
            return;
        }

        if (allConditionsMet(context, rule)) {
            for (Action action : rule.actions) {
                action.execute(context);
            }
        }

        if (rule.trigger instanceof TimeTrigger && ((TimeTrigger) rule.trigger).daysMask == 0) {
            rule.enabled = false;
            AutomationStore.upsert(context, rule);
        } else {
            AutomationScheduler.schedule(context, rule);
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
