/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.engine;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.arfox.automations.model.AutomationRule;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Persists automation rules in SharedPreferences as JSON. */
public final class AutomationStore {

    private static final String TAG = "AutomationStore";
    private static final String PREFS = "arfox_automations";
    private static final String KEY_RULES = "rules_json";

    private AutomationStore() {}

    public static List<AutomationRule> loadAll(Context context) {
        final List<AutomationRule> rules = new ArrayList<>();
        final String raw = prefs(context).getString(KEY_RULES, null);
        if (raw == null) return rules;
        try {
            final JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                final JSONObject obj = arr.optJSONObject(i);
                if (obj != null) {
                    rules.add(AutomationRule.fromJson(obj));
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse rules", e);
        }
        return rules;
    }

    public static AutomationRule findById(Context context, String id) {
        for (AutomationRule rule : loadAll(context)) {
            if (rule.id.equals(id)) return rule;
        }
        return null;
    }

    public static void saveAll(Context context, List<AutomationRule> rules) {
        final JSONArray arr = new JSONArray();
        for (AutomationRule rule : rules) {
            try {
                arr.put(rule.toJson());
            } catch (Exception e) {
                Log.e(TAG, "Failed to serialize rule " + rule.id, e);
            }
        }
        prefs(context).edit().putString(KEY_RULES, arr.toString()).apply();
    }

    public static void upsert(Context context, AutomationRule updated) {
        final List<AutomationRule> rules = loadAll(context);
        boolean replaced = false;
        for (int i = 0; i < rules.size(); i++) {
            if (rules.get(i).id.equals(updated.id)) {
                rules.set(i, updated);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            rules.add(updated);
        }
        saveAll(context, rules);
    }

    public static void delete(Context context, String id) {
        final List<AutomationRule> rules = loadAll(context);
        rules.removeIf(r -> r.id.equals(id));
        saveAll(context, rules);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
