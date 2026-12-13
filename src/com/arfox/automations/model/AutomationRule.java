/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.model;

import android.content.Context;
import android.text.TextUtils;
import android.text.format.DateFormat;

import com.arfox.automations.R;
import com.arfox.automations.model.action.Action;
import com.arfox.automations.model.condition.Condition;
import com.arfox.automations.model.trigger.Trigger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/** Single automation rule combining one trigger, optional conditions, and actions. */
public final class AutomationRule {

    public final String id;
    public String name;
    public boolean enabled;
    public Trigger trigger;
    public final List<Condition> conditions;
    public final List<Action> actions;
    public long lastRunMillis;
    public boolean lastRunSuccess;

    public AutomationRule(String id, String name, boolean enabled, Trigger trigger,
            List<Condition> conditions, List<Action> actions,
            long lastRunMillis, boolean lastRunSuccess) {
        this.id = id;
        this.name = name;
        this.enabled = enabled;
        this.trigger = trigger;
        this.conditions = conditions;
        this.actions = actions;
        this.lastRunMillis = lastRunMillis;
        this.lastRunSuccess = lastRunSuccess;
    }

    public static AutomationRule createDefault() {
        return new AutomationRule(
                UUID.randomUUID().toString(),
                "",
                true,
                null,
                new ArrayList<>(),
                new ArrayList<>(),
                0L,
                true);
    }

    public String displayTitle(Context context) {
        if (!TextUtils.isEmpty(name)) {
            return name;
        }
        return trigger != null
                ? trigger.formatSummary(context)
                : context.getString(com.arfox.automations.R.string.automation_new_title);
    }

    public String displaySummary(Context context) {
        final List<String> parts = new ArrayList<>();
        if (!TextUtils.isEmpty(name) && trigger != null) {
            parts.add(trigger.formatSummary(context));
        }
        for (Action action : actions) {
            parts.add(action.formatSummary(context));
        }
        return String.join(" · ", parts);
    }

    public String formatLastRun(Context context) {
        if (lastRunMillis <= 0) {
            return context.getString(R.string.automation_last_run_never);
        }
        final Date date = new Date(lastRunMillis);
        final String formatted = DateFormat.getMediumDateFormat(context).format(date)
                + " " + DateFormat.getTimeFormat(context).format(date);
        return context.getString(lastRunSuccess
                ? R.string.automation_last_run_success
                : R.string.automation_last_run_fail, formatted);
    }

    public JSONObject toJson() throws JSONException {
        final JSONArray condArray = new JSONArray();
        for (Condition c : conditions) {
            condArray.put(c.toJson());
        }
        final JSONArray actionArray = new JSONArray();
        for (Action a : actions) {
            actionArray.put(a.toJson());
        }
        return new JSONObject()
                .put("id", id)
                .put("name", name == null ? "" : name)
                .put("enabled", enabled)
                .put("trigger", trigger != null ? trigger.toJson() : JSONObject.NULL)
                .put("conditions", condArray)
                .put("actions", actionArray)
                .put("lastRunMillis", lastRunMillis)
                .put("lastRunSuccess", lastRunSuccess);
    }

    public static AutomationRule fromJson(JSONObject obj) {
        final String id = obj.optString("id", UUID.randomUUID().toString());
        final String name = obj.optString("name", "");
        final boolean enabled = obj.optBoolean("enabled", true);

        final JSONObject trigObj = obj.optJSONObject("trigger");
        final Trigger trigger = trigObj != null ? Trigger.fromJson(trigObj) : null;

        final List<Condition> conditions = new ArrayList<>();
        final JSONArray condArray = obj.optJSONArray("conditions");
        if (condArray != null) {
            for (int i = 0; i < condArray.length(); i++) {
                final JSONObject cObj = condArray.optJSONObject(i);
                final Condition c = cObj != null ? Condition.fromJson(cObj) : null;
                if (c != null) conditions.add(c);
            }
        }

        final List<Action> actions = new ArrayList<>();
        final JSONArray actionArray = obj.optJSONArray("actions");
        if (actionArray != null) {
            for (int i = 0; i < actionArray.length(); i++) {
                final JSONObject aObj = actionArray.optJSONObject(i);
                final Action a = aObj != null ? Action.fromJson(aObj) : null;
                if (a != null) actions.add(a);
            }
        }

        final long lastRunMillis = obj.optLong("lastRunMillis", 0L);
        final boolean lastRunSuccess = obj.optBoolean("lastRunSuccess", true);
        return new AutomationRule(id, name, enabled, trigger, conditions, actions,
                lastRunMillis, lastRunSuccess);
    }
}
