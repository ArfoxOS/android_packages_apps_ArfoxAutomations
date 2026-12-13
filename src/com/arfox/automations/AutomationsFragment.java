/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;

import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceScreen;

import com.android.settingslib.PrimarySwitchPreference;
import com.android.settingslib.widget.MainSwitchPreference;
import com.android.settingslib.widget.SettingsBasePreferenceFragment;
import com.android.settingslib.widget.ZeroStatePreference;
import com.arfox.automations.engine.AutomationExecutor;
import com.arfox.automations.engine.AutomationScheduler;
import com.arfox.automations.engine.AutomationStore;
import com.arfox.automations.model.AutomationRule;
import com.arfox.automations.model.action.Action;
import com.arfox.automations.model.action.AirplaneModeAction;
import com.arfox.automations.model.action.AppAction;
import com.arfox.automations.model.action.AutoRotateAction;
import com.arfox.automations.model.action.BatterySaverAction;
import com.arfox.automations.model.action.BluetoothAction;
import com.arfox.automations.model.action.BrightnessAction;
import com.arfox.automations.model.action.DarkThemeAction;
import com.arfox.automations.model.action.DelayAction;
import com.arfox.automations.model.action.DndAction;
import com.arfox.automations.model.action.HotspotAction;
import com.arfox.automations.model.action.LocationAction;
import com.arfox.automations.model.action.MobileDataAction;
import com.arfox.automations.model.action.NfcAction;
import com.arfox.automations.model.action.NightLightAction;
import com.arfox.automations.model.action.NotificationAction;
import com.arfox.automations.model.action.PrivateDnsAction;
import com.arfox.automations.model.action.RebootAction;
import com.arfox.automations.model.action.RingerModeAction;
import com.arfox.automations.model.action.ScreenTimeoutAction;
import com.arfox.automations.model.action.ToggleAction;
import com.arfox.automations.model.action.VolumeAction;
import com.arfox.automations.model.action.WifiAction;
import com.arfox.automations.model.condition.BatteryLevelCondition;
import com.arfox.automations.model.condition.BluetoothConnectedCondition;
import com.arfox.automations.model.condition.ChargingCondition;
import com.arfox.automations.model.condition.Condition;
import com.arfox.automations.model.condition.DayOfWeekCondition;
import com.arfox.automations.model.condition.StateCondition;
import com.arfox.automations.model.condition.TimeRangeCondition;
import com.arfox.automations.model.condition.WifiConnectedCondition;
import com.arfox.automations.model.trigger.BluetoothConnectedTrigger;
import com.arfox.automations.model.trigger.BootTrigger;
import com.arfox.automations.model.trigger.IntervalTrigger;
import com.arfox.automations.model.trigger.StateTrigger;
import com.arfox.automations.model.trigger.TimeTrigger;
import com.arfox.automations.model.trigger.Trigger;
import com.arfox.automations.model.trigger.WifiConnectedTrigger;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONObject;

import java.util.List;
import java.util.UUID;

/** List, editor, and picker sub-screens for user-defined automation rules. */
public final class AutomationsFragment extends SettingsBasePreferenceFragment
        implements AutomationEditors.Host {

    private enum SubScreen {
        NONE, PICK_TRIGGER, EDIT_TRIGGER, PICK_CONDITION, EDIT_CONDITION, PICK_ACTION, EDIT_ACTION
    }

    private AutomationRule mEditingRule;
    private SubScreen mSubScreen = SubScreen.NONE;
    private int mEditingConditionIndex = -1;
    private Condition mPendingCondition;
    private int mEditingActionIndex = -1;
    private Action mPendingAction;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        if (savedInstanceState != null) {
            final String ruleJson = savedInstanceState.getString("editing_rule_json");
            if (ruleJson != null) {
                try {
                    mEditingRule = AutomationRule.fromJson(new JSONObject(ruleJson));
                } catch (Exception ignored) {
                }
            }
            mSubScreen = SubScreen.values()[savedInstanceState.getInt("sub_screen", 0)];
            mEditingConditionIndex = savedInstanceState.getInt("editing_condition_index", -1);
            mEditingActionIndex = savedInstanceState.getInt("editing_action_index", -1);
        }
        setPreferencesFromResource(R.xml.automations_settings, rootKey);
        rebuild();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mEditingRule != null) {
            try {
                outState.putString("editing_rule_json", mEditingRule.toJson().toString());
            } catch (Exception ignored) {
            }
            outState.putInt("sub_screen", mSubScreen.ordinal());
            outState.putInt("editing_condition_index", mEditingConditionIndex);
            outState.putInt("editing_action_index", mEditingActionIndex);
        }
    }

    public boolean onBackPressed() {
        if (mSubScreen != SubScreen.NONE) {
            closeSubScreen();
            return true;
        }
        if (mEditingRule != null) {
            mEditingRule = null;
            rebuild();
            return true;
        }
        return false;
    }

    @Override
    public void closeSubScreen() {
        mSubScreen = SubScreen.NONE;
        mPendingCondition = null;
        mEditingConditionIndex = -1;
        mPendingAction = null;
        mEditingActionIndex = -1;
        rebuild();
    }

    @Override
    public void rebuild() {
        final PreferenceScreen screen = getPreferenceScreen();
        screen.removeAll();

        if (mEditingRule == null) {
            mSubScreen = SubScreen.NONE;
            buildListScreen(screen);
            return;
        }

        switch (mSubScreen) {
            case PICK_TRIGGER:
                buildTriggerPickerScreen(screen, mEditingRule);
                break;
            case EDIT_TRIGGER:
                buildTriggerEditorScreen(screen, mEditingRule);
                break;
            case PICK_CONDITION:
                buildConditionPickerScreen(screen);
                break;
            case EDIT_CONDITION:
                final Condition cond = (mEditingConditionIndex >= 0
                        && mEditingConditionIndex < mEditingRule.conditions.size())
                        ? mEditingRule.conditions.get(mEditingConditionIndex)
                        : mPendingCondition;
                if (cond != null) {
                    requireActivity().setTitle(cond.getTitleRes());
                    AutomationEditors.buildConditionEditor(
                            screen, requireContext(), mEditingRule,
                            cond, mEditingConditionIndex, this);
                } else {
                    closeSubScreen();
                }
                break;
            case PICK_ACTION:
                buildActionPickerScreen(screen);
                break;
            case EDIT_ACTION:
                final Action act = (mEditingActionIndex >= 0
                        && mEditingActionIndex < mEditingRule.actions.size())
                        ? mEditingRule.actions.get(mEditingActionIndex)
                        : mPendingAction;
                if (act != null) {
                    requireActivity().setTitle(actionTitle(requireContext(), act));
                    AutomationEditors.buildActionEditor(
                            screen, requireContext(), mEditingRule,
                            act, mEditingActionIndex, this);
                } else {
                    closeSubScreen();
                }
                break;
            default:
                buildEditorScreen(screen, mEditingRule);
                break;
        }
    }

    private void buildListScreen(PreferenceScreen screen) {
        final Context ctx = requireContext();
        requireActivity().setTitle(R.string.automations_title);

        final Preference addPref = new Preference(ctx);
        addPref.setKey("add_automation");
        addPref.setTitle(R.string.automation_add);
        addPref.setIcon(R.drawable.ic_automation_add);
        addPref.setOnPreferenceClickListener(p -> {
            mEditingRule = AutomationRule.createDefault();
            mSubScreen = SubScreen.NONE;
            rebuild();
            return true;
        });
        screen.addPreference(addPref);

        final List<AutomationRule> rules = AutomationStore.loadAll(ctx);
        if (rules.isEmpty()) {
            final ZeroStatePreference empty = new ZeroStatePreference(ctx);
            empty.setKey("empty_automations");
            empty.setIcon(R.drawable.arfox_automation);
            empty.setTitle(R.string.automation_empty);
            screen.addPreference(empty);
            return;
        }

        final PreferenceCategory cat = new PreferenceCategory(ctx);
        cat.setTitle(R.string.automation_rules_category);
        screen.addPreference(cat);

        for (AutomationRule rule : rules) {
            final PrimarySwitchPreference item = new PrimarySwitchPreference(ctx);
            item.setKey("rule_" + rule.id);
            item.setPersistent(false);
            item.setIcon(rule.trigger != null
                    ? rule.trigger.getIconRes() : R.drawable.ic_automation_schedule);
            item.setTitle(rule.displayTitle(ctx));
            item.setSummary(rule.displaySummary(ctx));
            item.setChecked(rule.enabled);
            item.setOnPreferenceChangeListener((p, val) -> {
                rule.enabled = (Boolean) val;
                saveAndReschedule(rule);
                return true;
            });
            item.setOnPreferenceClickListener(p -> {
                mEditingRule = rule;
                mSubScreen = SubScreen.NONE;
                rebuild();
                return true;
            });
            cat.addPreference(item);
        }
    }

    private void buildEditorScreen(PreferenceScreen screen, AutomationRule rule) {
        final Context ctx = requireContext();
        requireActivity().setTitle(TextUtils.isEmpty(rule.name)
                ? ctx.getString(R.string.automation_new_title) : rule.name);

        final MainSwitchPreference mainSwitch = new MainSwitchPreference(ctx);
        mainSwitch.setKey("rule_enabled");
        mainSwitch.setPersistent(false);
        mainSwitch.setTitle(R.string.automation_enabled);
        mainSwitch.setChecked(rule.enabled);
        mainSwitch.setOnPreferenceChangeListener((p, val) -> {
            rule.enabled = (Boolean) val;
            saveAndReschedule(rule);
            return true;
        });
        screen.addPreference(mainSwitch);

        final EditTextPreference namePref = new EditTextPreference(ctx);
        namePref.setKey("rule_name");
        namePref.setPersistent(false);
        namePref.setTitle(R.string.automation_name);
        namePref.setText(rule.name);
        namePref.setSummary(TextUtils.isEmpty(rule.name)
                ? ctx.getString(R.string.automation_name_auto) : rule.name);
        namePref.setOnPreferenceChangeListener((p, val) -> {
            rule.name = val.toString().trim();
            saveAndReschedule(rule);
            rebuild();
            return true;
        });
        screen.addPreference(namePref);

        if (!rule.actions.isEmpty()) {
            final Preference runPref = new Preference(ctx);
            runPref.setKey("rule_run_now");
            runPref.setIcon(R.drawable.ic_automation_run);
            runPref.setTitle(R.string.automation_run_now);
            runPref.setSummary(rule.formatLastRun(ctx));
            runPref.setOnPreferenceClickListener(p -> {
                AutomationExecutor.runNow(ctx, rule, () -> {
                    if (isAdded()) {
                        runPref.setSummary(rule.formatLastRun(requireContext()));
                    }
                });
                return true;
            });
            screen.addPreference(runPref);
        }

        addTriggerSection(screen, ctx, rule);
        addConditionsSection(screen, ctx, rule);
        addActionsSection(screen, ctx, rule);
        addRuleManagementSection(screen, ctx, rule);
    }

    private void addTriggerSection(PreferenceScreen screen, Context ctx, AutomationRule rule) {
        final PreferenceCategory cat = new PreferenceCategory(ctx);
        cat.setTitle(R.string.automation_trigger_category);
        screen.addPreference(cat);

        final Preference typePref = new Preference(ctx);
        typePref.setKey("rule_trigger_type");
        typePref.setIcon(rule.trigger != null
                ? rule.trigger.getIconRes() : R.drawable.ic_automation_add);
        typePref.setTitle(R.string.automation_trigger_type);
        typePref.setSummary(rule.trigger != null
                ? ctx.getString(rule.trigger.getTitleRes())
                : ctx.getString(R.string.automation_trigger_none));
        typePref.setOnPreferenceClickListener(p -> {
            mSubScreen = SubScreen.PICK_TRIGGER;
            rebuild();
            return true;
        });
        cat.addPreference(typePref);

        if (rule.trigger instanceof TimeTrigger) {
            final TimeTrigger tt = (TimeTrigger) rule.trigger;
            final Preference timePref = new Preference(ctx);
            timePref.setKey("rule_time");
            timePref.setIcon(R.drawable.ic_automation_schedule);
            timePref.setTitle(R.string.automation_trigger_time);
            timePref.setSummary(tt.formatSummary(ctx));
            timePref.setOnPreferenceClickListener(p -> {
                AutomationEditors.showTimeTriggerDialog(ctx, rule, tt, timePref, this);
                return true;
            });
            cat.addPreference(timePref);
        } else if (rule.trigger instanceof IntervalTrigger
                || rule.trigger instanceof StateTrigger
                || rule.trigger instanceof WifiConnectedTrigger
                || rule.trigger instanceof BluetoothConnectedTrigger) {
            final Preference cfgPref = new Preference(ctx);
            cfgPref.setKey("rule_trigger_cfg");
            cfgPref.setIcon(rule.trigger.getIconRes());
            cfgPref.setTitle(rule.trigger.getTitleRes());
            cfgPref.setSummary(rule.trigger.formatSummary(ctx));
            cfgPref.setOnPreferenceClickListener(p -> {
                mSubScreen = SubScreen.EDIT_TRIGGER;
                rebuild();
                return true;
            });
            cat.addPreference(cfgPref);
        }
    }

    private void addConditionsSection(PreferenceScreen screen, Context ctx, AutomationRule rule) {
        final PreferenceCategory cat = new PreferenceCategory(ctx);
        cat.setTitle(R.string.automation_conditions_category);
        screen.addPreference(cat);

        for (int i = 0; i < rule.conditions.size(); i++) {
            final int index = i;
            final Condition cond = rule.conditions.get(i);
            final Preference condPref = new Preference(ctx);
            condPref.setKey("rule_cond_" + i);
            condPref.setIcon(cond.getIconRes());
            condPref.setTitle(cond.getTitleRes());
            condPref.setSummary(cond.formatSummary(ctx));
            condPref.setOnPreferenceClickListener(p -> {
                mEditingConditionIndex = index;
                mPendingCondition = null;
                mSubScreen = SubScreen.EDIT_CONDITION;
                rebuild();
                return true;
            });
            cat.addPreference(condPref);
        }

        final Preference addCondPref = new Preference(ctx);
        addCondPref.setKey("rule_cond_add");
        addCondPref.setTitle(R.string.automation_cond_add);
        addCondPref.setIcon(R.drawable.ic_automation_add);
        addCondPref.setOnPreferenceClickListener(p -> {
            mSubScreen = SubScreen.PICK_CONDITION;
            rebuild();
            return true;
        });
        cat.addPreference(addCondPref);
    }

    private void addActionsSection(PreferenceScreen screen, Context ctx, AutomationRule rule) {
        final PreferenceCategory cat = new PreferenceCategory(ctx);
        cat.setTitle(R.string.automation_actions_category);
        screen.addPreference(cat);

        for (int i = 0; i < rule.actions.size(); i++) {
            final int index = i;
            final Action action = rule.actions.get(i);
            final Preference actionPref = new Preference(ctx);
            actionPref.setKey("rule_action_" + i);
            actionPref.setTitle(actionTitle(ctx, action));
            actionPref.setSummary(action.formatSummary(ctx));
            actionPref.setIcon(actionIcon(action));
            actionPref.setOnPreferenceClickListener(p -> {
                mEditingActionIndex = index;
                mPendingAction = null;
                mSubScreen = SubScreen.EDIT_ACTION;
                rebuild();
                return true;
            });
            cat.addPreference(actionPref);
        }

        final Preference addActionPref = new Preference(ctx);
        addActionPref.setKey("rule_action_add");
        addActionPref.setTitle(R.string.automation_action_add);
        addActionPref.setIcon(R.drawable.ic_automation_add);
        addActionPref.setOnPreferenceClickListener(p -> {
            mSubScreen = SubScreen.PICK_ACTION;
            rebuild();
            return true;
        });
        cat.addPreference(addActionPref);
    }

    private void addRuleManagementSection(PreferenceScreen screen, Context ctx,
            AutomationRule rule) {
        final List<AutomationRule> allRules = AutomationStore.loadAll(ctx);
        final int pos = indexOfRule(allRules, rule.id);

        final PreferenceCategory manageCat = new PreferenceCategory(ctx);
        screen.addPreference(manageCat);

        if (pos >= 0) {
            final Preference dupPref = new Preference(ctx);
            dupPref.setKey("rule_duplicate");
            dupPref.setIcon(R.drawable.ic_automation_copy);
            dupPref.setTitle(R.string.automation_duplicate);
            dupPref.setOnPreferenceClickListener(p -> {
                try {
                    final JSONObject copyJson = rule.toJson();
                    copyJson.put("id", UUID.randomUUID().toString());
                    copyJson.put("lastRunMillis", 0L);
                    final AutomationRule copy = AutomationRule.fromJson(copyJson);
                    copy.name = ctx.getString(R.string.automation_copy_suffix,
                            rule.displayTitle(ctx));
                    saveAndReschedule(copy);
                    mEditingRule = copy;
                    rebuild();
                } catch (Exception ignored) {
                }
                return true;
            });
            manageCat.addPreference(dupPref);
        }

        final Preference deletePref = new Preference(ctx);
        deletePref.setKey("rule_delete");
        deletePref.setTitle(R.string.automation_delete);
        deletePref.setIcon(R.drawable.ic_automation_delete);
        deletePref.setOnPreferenceClickListener(p -> {
            new MaterialAlertDialogBuilder(AutomationEditors.materialContext(ctx))
                    .setTitle(R.string.automation_delete)
                    .setMessage(R.string.automation_delete_confirm)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.ok, (d, w) -> {
                        AutomationScheduler.cancel(ctx, rule.id);
                        AutomationStore.delete(ctx, rule.id);
                        mEditingRule = null;
                        rebuild();
                    })
                    .show();
            return true;
        });
        manageCat.addPreference(deletePref);
    }

    private void buildTriggerPickerScreen(PreferenceScreen screen, AutomationRule rule) {
        final Context ctx = requireContext();
        requireActivity().setTitle(R.string.automation_trigger_pick);

        final Trigger[] options = {
                new TimeTrigger(23, 0, TimeTrigger.ALL_DAYS),
                new IntervalTrigger(60),
                new BootTrigger(),
                new StateTrigger(Trigger.TYPE_CHARGER, true),
                new StateTrigger(Trigger.TYPE_WIFI_STATE, true),
                new WifiConnectedTrigger("", true),
                new StateTrigger(Trigger.TYPE_BLUETOOTH_STATE, true),
                new BluetoothConnectedTrigger("", "", true),
                new StateTrigger(Trigger.TYPE_AIRPLANE_MODE, true),
                new StateTrigger(Trigger.TYPE_DND, true),
                new StateTrigger(Trigger.TYPE_BATTERY_LOW, true),
                new StateTrigger(Trigger.TYPE_BATTERY_SAVER, true)
        };
        for (Trigger option : options) {
            final Preference p = new Preference(ctx);
            p.setKey("pick_trigger_" + option.getType());
            p.setIcon(option.getIconRes());
            p.setTitle(option.getTitleRes());
            final boolean isCurrent = rule.trigger != null
                    && rule.trigger.getType().equals(option.getType());
            p.setSummary(isCurrent ? ctx.getString(R.string.automation_selected)
                    : ctx.getString(option.getDescriptionRes()));
            p.setOnPreferenceClickListener(pref -> {
                if (!isCurrent) {
                    rule.trigger = option;
                    saveAndReschedule(rule);
                }
                if (rule.trigger instanceof IntervalTrigger
                        || rule.trigger instanceof StateTrigger
                        || rule.trigger instanceof WifiConnectedTrigger
                        || rule.trigger instanceof BluetoothConnectedTrigger) {
                    mSubScreen = SubScreen.EDIT_TRIGGER;
                } else {
                    mSubScreen = SubScreen.NONE;
                }
                rebuild();
                return true;
            });
            screen.addPreference(p);
        }
    }

    private void buildTriggerEditorScreen(PreferenceScreen screen, AutomationRule rule) {
        final Context ctx = requireContext();
        if (rule.trigger instanceof IntervalTrigger) {
            final IntervalTrigger it = (IntervalTrigger) rule.trigger;
            requireActivity().setTitle(it.getTitleRes());
            final EditTextPreference minPref = new EditTextPreference(ctx);
            minPref.setKey("trigger_interval_min");
            minPref.setPersistent(false);
            minPref.setIcon(it.getIconRes());
            minPref.setTitle(R.string.automation_trigger_interval_minutes);
            minPref.setText(String.valueOf(it.minutes));
            minPref.setSummary(it.formatSummary(ctx));
            minPref.setOnBindEditTextListener(et -> et.setInputType(InputType.TYPE_CLASS_NUMBER));
            minPref.setOnPreferenceChangeListener((p, val) -> {
                try {
                    it.minutes = Math.max(15, Integer.parseInt(val.toString().trim()));
                } catch (NumberFormatException e) {
                    return false;
                }
                saveAndReschedule(rule);
                mSubScreen = SubScreen.NONE;
                rebuild();
                return true;
            });
            screen.addPreference(minPref);
        } else if (rule.trigger instanceof StateTrigger) {
            final StateTrigger st = (StateTrigger) rule.trigger;
            requireActivity().setTitle(st.getTitleRes());
            final Preference truePref = new Preference(ctx);
            truePref.setKey("trigger_state_true");
            truePref.setIcon(st.getIconRes());
            truePref.setTitle(st.getTrueLabelRes());
            if (st.enabled) truePref.setSummary(R.string.automation_selected);
            truePref.setOnPreferenceClickListener(p -> {
                st.enabled = true;
                saveAndReschedule(rule);
                mSubScreen = SubScreen.NONE;
                rebuild();
                return true;
            });
            screen.addPreference(truePref);

            if (!Trigger.TYPE_WIFI_CONNECTED.equals(st.type)) {
                final Preference falsePref = new Preference(ctx);
                falsePref.setKey("trigger_state_false");
                falsePref.setIcon(st.getIconRes());
                falsePref.setTitle(st.getFalseLabelRes());
                if (!st.enabled) falsePref.setSummary(R.string.automation_selected);
                falsePref.setOnPreferenceClickListener(p -> {
                    st.enabled = false;
                    saveAndReschedule(rule);
                    mSubScreen = SubScreen.NONE;
                    rebuild();
                    return true;
                });
                screen.addPreference(falsePref);
            }
        } else if (rule.trigger instanceof WifiConnectedTrigger) {
            final WifiConnectedTrigger wt = (WifiConnectedTrigger) rule.trigger;
            requireActivity().setTitle(wt.getTitleRes());
            AutomationEditors.addWifiSelectorPref(screen, ctx, wt.targetLabel(ctx), wt.ssid,
                    ssid -> {
                        wt.ssid = ssid;
                        saveAndReschedule(rule);
                        rebuild();
                    });
            addBinaryTriggerPrefs(screen, ctx, rule, wt.getIconRes(),
                    R.string.automation_state_connected, R.string.automation_state_disconnected,
                    wt.connected, v -> wt.connected = v);
        } else if (rule.trigger instanceof BluetoothConnectedTrigger) {
            final BluetoothConnectedTrigger bt = (BluetoothConnectedTrigger) rule.trigger;
            requireActivity().setTitle(bt.getTitleRes());
            AutomationEditors.addBluetoothDevicePref(screen, ctx, bt.targetLabel(ctx), bt.address,
                    (addr, name) -> {
                        bt.address = addr;
                        bt.deviceName = name;
                        saveAndReschedule(rule);
                        rebuild();
                    });
            addBinaryTriggerPrefs(screen, ctx, rule, bt.getIconRes(),
                    R.string.automation_state_connected, R.string.automation_state_disconnected,
                    bt.connected, v -> bt.connected = v);
        } else {
            mSubScreen = SubScreen.NONE;
            buildEditorScreen(screen, rule);
        }
    }

    private interface BoolSetter { void set(boolean value); }

    private void addBinaryTriggerPrefs(PreferenceScreen screen, Context ctx,
            AutomationRule rule, int iconRes, int trueRes, int falseRes,
            boolean current, BoolSetter setter) {
        final Preference tPref = new Preference(ctx);
        tPref.setKey("trigger_bin_true");
        tPref.setIcon(iconRes);
        tPref.setTitle(trueRes);
        if (current) tPref.setSummary(R.string.automation_selected);
        tPref.setOnPreferenceClickListener(p -> {
            setter.set(true);
            saveAndReschedule(rule);
            mSubScreen = SubScreen.NONE;
            rebuild();
            return true;
        });
        screen.addPreference(tPref);

        final Preference fPref = new Preference(ctx);
        fPref.setKey("trigger_bin_false");
        fPref.setIcon(iconRes);
        fPref.setTitle(falseRes);
        if (!current) fPref.setSummary(R.string.automation_selected);
        fPref.setOnPreferenceClickListener(p -> {
            setter.set(false);
            saveAndReschedule(rule);
            mSubScreen = SubScreen.NONE;
            rebuild();
            return true;
        });
        screen.addPreference(fPref);
    }

    private void buildConditionPickerScreen(PreferenceScreen screen) {
        final Context ctx = requireContext();
        requireActivity().setTitle(R.string.automation_cond_pick);

        final Condition[] options = {
                new TimeRangeCondition(22, 0, 7, 0),
                new DayOfWeekCondition(TimeTrigger.ALL_DAYS),
                new ChargingCondition(true),
                new BatteryLevelCondition(false, 20),
                new StateCondition(Condition.TYPE_BATTERY_SAVER, true),
                new WifiConnectedCondition("", true),
                new StateCondition(Condition.TYPE_WIFI_STATE, true),
                new BluetoothConnectedCondition("", "", true),
                new StateCondition(Condition.TYPE_BLUETOOTH, true),
                new StateCondition(Condition.TYPE_MOBILE_DATA, true),
                new StateCondition(Condition.TYPE_AIRPLANE_MODE, true),
                new StateCondition(Condition.TYPE_VPN, true),
                new StateCondition(Condition.TYPE_SCREEN, true),
                new StateCondition(Condition.TYPE_DND, true)
        };
        for (Condition option : options) {
            final Preference pref = new Preference(ctx);
            pref.setKey("pick_cond_" + option.getType());
            pref.setIcon(option.getIconRes());
            pref.setTitle(option.getTitleRes());
            pref.setSummary(option.getDescriptionRes());
            pref.setOnPreferenceClickListener(p -> {
                mEditingConditionIndex = -1;
                mPendingCondition = option;
                mSubScreen = SubScreen.EDIT_CONDITION;
                rebuild();
                return true;
            });
            screen.addPreference(pref);
        }
    }

    private void buildActionPickerScreen(PreferenceScreen screen) {
        final Context ctx = requireContext();
        requireActivity().setTitle(R.string.automation_action_pick);

        final Action[] options = {
                new AirplaneModeAction(true),
                new WifiAction(true),
                new BluetoothAction(true),
                new MobileDataAction(true),
                new HotspotAction(true),
                new NfcAction(true),
                new LocationAction(true),
                new PrivateDnsAction(PrivateDnsAction.MODE_HOSTNAME, "dns.adguard-dns.com"),
                new BrightnessAction(false, 50),
                new ScreenTimeoutAction(60),
                new DarkThemeAction(true),
                new NightLightAction(true),
                new DndAction(true),
                new RingerModeAction(AudioManager.RINGER_MODE_VIBRATE),
                new VolumeAction(AudioManager.STREAM_MUSIC, 50),
                new AutoRotateAction(true),
                new BatterySaverAction(true),
                new DelayAction(2),
                new AppAction(Action.TYPE_FORCE_STOP_APP, ""),
                new AppAction(Action.TYPE_LAUNCH_APP, ""),
                new NotificationAction("", ""),
                new RebootAction()
        };
        for (Action option : options) {
            final Preference pref = new Preference(ctx);
            pref.setKey("pick_action_" + option.getType());
            pref.setIcon(actionIcon(option));
            pref.setTitle(actionTitle(ctx, option));
            pref.setSummary(actionDescriptionRes(option));
            pref.setOnPreferenceClickListener(p -> {
                mEditingActionIndex = -1;
                mPendingAction = option;
                mSubScreen = SubScreen.EDIT_ACTION;
                rebuild();
                return true;
            });
            screen.addPreference(pref);
        }
    }

    @Override
    public void commitCondition(AutomationRule rule, Condition cond, boolean close) {
        if (mEditingConditionIndex < 0) {
            rule.conditions.add(cond);
            mEditingConditionIndex = rule.conditions.size() - 1;
        }
        saveAndReschedule(rule);
        if (close) closeSubScreen();
    }

    @Override
    public void commitAction(AutomationRule rule, Action action) {
        if (mEditingActionIndex < 0) {
            rule.actions.add(action);
        }
        saveAndReschedule(rule);
        closeSubScreen();
    }

    @Override
    public void saveAndReschedule(AutomationRule rule) {
        final Context ctx = requireContext();
        if (rule.trigger == null && rule.conditions.isEmpty() && rule.actions.isEmpty()) {
            AutomationScheduler.cancel(ctx, rule.id);
            AutomationStore.delete(ctx, rule.id);
            return;
        }
        AutomationStore.upsert(ctx, rule);
        AutomationScheduler.schedule(ctx, rule);
    }

    private static int indexOfRule(List<AutomationRule> rules, String id) {
        for (int i = 0; i < rules.size(); i++) {
            if (rules.get(i).id.equals(id)) return i;
        }
        return -1;
    }

    private static String actionTitle(Context ctx, Action action) {
        if (action instanceof ToggleAction) {
            return ctx.getString(((ToggleAction) action).getTitleRes());
        }
        switch (action.getType()) {
            case Action.TYPE_PRIVATE_DNS: return ctx.getString(R.string.automation_action_dns);
            case Action.TYPE_BRIGHTNESS: return ctx.getString(R.string.automation_action_brightness);
            case Action.TYPE_SCREEN_TIMEOUT: return ctx.getString(R.string.automation_action_timeout);
            case Action.TYPE_RINGER_MODE: return ctx.getString(R.string.automation_action_ringer);
            case Action.TYPE_VOLUME: return ctx.getString(R.string.automation_action_volume);
            case Action.TYPE_DELAY: return ctx.getString(R.string.automation_action_delay);
            case Action.TYPE_FORCE_STOP_APP: return ctx.getString(R.string.automation_action_force_stop);
            case Action.TYPE_LAUNCH_APP: return ctx.getString(R.string.automation_action_launch_app);
            case Action.TYPE_NOTIFICATION: return ctx.getString(R.string.automation_action_notify);
            case Action.TYPE_REBOOT: return ctx.getString(R.string.automation_action_reboot);
            default: return "";
        }
    }

    private static int actionDescriptionRes(Action action) {
        if (action instanceof ToggleAction) {
            return ((ToggleAction) action).getDescriptionRes();
        }
        switch (action.getType()) {
            case Action.TYPE_PRIVATE_DNS: return R.string.automation_action_dns_desc;
            case Action.TYPE_BRIGHTNESS: return R.string.automation_action_brightness_desc;
            case Action.TYPE_SCREEN_TIMEOUT: return R.string.automation_action_timeout_desc;
            case Action.TYPE_RINGER_MODE: return R.string.automation_action_ringer_desc;
            case Action.TYPE_VOLUME: return R.string.automation_action_volume_desc;
            case Action.TYPE_DELAY: return R.string.automation_action_delay_desc;
            case Action.TYPE_FORCE_STOP_APP: return R.string.automation_action_force_stop_desc;
            case Action.TYPE_LAUNCH_APP: return R.string.automation_action_launch_app_desc;
            case Action.TYPE_NOTIFICATION: return R.string.automation_action_notify_desc;
            case Action.TYPE_REBOOT: return R.string.automation_action_reboot_desc;
            default: return R.string.automations_title;
        }
    }

    private static int actionIcon(Action action) {
        if (action instanceof ToggleAction) {
            return ((ToggleAction) action).getIconRes();
        }
        switch (action.getType()) {
            case Action.TYPE_PRIVATE_DNS: return R.drawable.ic_automation_dns;
            case Action.TYPE_BRIGHTNESS:
            case Action.TYPE_SCREEN_TIMEOUT: return R.drawable.ic_automation_brightness;
            case Action.TYPE_RINGER_MODE:
            case Action.TYPE_VOLUME: return R.drawable.ic_automation_volume;
            case Action.TYPE_DELAY: return R.drawable.ic_automation_delay;
            case Action.TYPE_FORCE_STOP_APP:
            case Action.TYPE_LAUNCH_APP: return R.drawable.ic_automation_app;
            case Action.TYPE_NOTIFICATION: return R.drawable.ic_automation_notify;
            case Action.TYPE_REBOOT: return R.drawable.ic_automation_power;
            default: return R.drawable.arfox_automation;
        }
    }
}
