/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations;

import android.app.TimePickerDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.text.InputType;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceScreen;

import com.arfox.automations.model.AutomationRule;
import com.arfox.automations.model.action.Action;
import com.arfox.automations.model.action.AppAction;
import com.arfox.automations.model.action.BrightnessAction;
import com.arfox.automations.model.action.DelayAction;
import com.arfox.automations.model.action.NotificationAction;
import com.arfox.automations.model.action.PrivateDnsAction;
import com.arfox.automations.model.action.RebootAction;
import com.arfox.automations.model.action.RingerModeAction;
import com.arfox.automations.model.action.ScreenTimeoutAction;
import com.arfox.automations.model.action.ToggleAction;
import com.arfox.automations.model.action.VolumeAction;
import com.arfox.automations.model.condition.BatteryLevelCondition;
import com.arfox.automations.model.condition.BluetoothConnectedCondition;
import com.arfox.automations.model.condition.ChargingCondition;
import com.arfox.automations.model.condition.Condition;
import com.arfox.automations.model.condition.DayOfWeekCondition;
import com.arfox.automations.model.condition.StateCondition;
import com.arfox.automations.model.condition.TimeRangeCondition;
import com.arfox.automations.model.condition.WifiConnectedCondition;
import com.arfox.automations.model.trigger.TimeTrigger;
import com.arfox.automations.model.trigger.WifiConnectedTrigger;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Editor sub-screen and dialog builders for triggers, conditions, and actions. */
final class AutomationEditors {

    interface Host {
        void saveAndReschedule(AutomationRule rule);
        void commitCondition(AutomationRule rule, Condition cond, boolean close);
        void commitAction(AutomationRule rule, Action action);
        void closeSubScreen();
        void rebuild();
    }

    private AutomationEditors() {}

    static Context materialContext(Context ctx) {
        return new ContextThemeWrapper(ctx,
                com.google.android.material.R.style.Theme_Material3_DynamicColors_DayNight);
    }

    static void showTimeTriggerDialog(Context ctx, AutomationRule rule,
            TimeTrigger trigger, Preference timePref, Host host) {
        final Context materialCtx = materialContext(ctx);
        final View view = LayoutInflater.from(materialCtx)
                .inflate(R.layout.automation_time_dialog, null, false);
        final MaterialButton timeBtn = view.findViewById(R.id.btn_pick_time);
        final TextView summaryView = view.findViewById(R.id.days_summary);
        final ChipGroup chipGroup = view.findViewById(R.id.days_chip_group);
        final MaterialButton onceBtn = view.findViewById(R.id.btn_days_once);
        final MaterialButton everydayBtn = view.findViewById(R.id.btn_days_everyday);

        final TimeTrigger draft = new TimeTrigger(trigger.hour, trigger.minute, trigger.daysMask);
        timeBtn.setText(draft.formatTime(ctx));
        summaryView.setText(draft.formatDays(ctx));

        timeBtn.setOnClickListener(v -> new TimePickerDialog(ctx, (p, h, m) -> {
            draft.hour = h;
            draft.minute = m;
            timeBtn.setText(draft.formatTime(ctx));
        }, draft.hour, draft.minute, DateFormat.is24HourFormat(ctx)).show());

        final Chip[] chips = bindDayChips(ctx, materialCtx, chipGroup, draft.daysMask,
                newMask -> {
                    draft.daysMask = newMask;
                    summaryView.setText(draft.formatDays(ctx));
                });

        onceBtn.setOnClickListener(v -> {
            draft.daysMask = 0;
            for (Chip c : chips) c.setChecked(false);
            summaryView.setText(draft.formatDays(ctx));
        });
        everydayBtn.setOnClickListener(v -> {
            draft.daysMask = TimeTrigger.ALL_DAYS;
            for (Chip c : chips) c.setChecked(true);
            summaryView.setText(draft.formatDays(ctx));
        });

        new MaterialAlertDialogBuilder(materialCtx)
                .setTitle(R.string.automation_trigger_time)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.ok, (d, w) -> {
                    trigger.hour = draft.hour;
                    trigger.minute = draft.minute;
                    trigger.daysMask = draft.daysMask;
                    host.saveAndReschedule(rule);
                    timePref.setSummary(trigger.formatSummary(ctx));
                })
                .show();
    }

    static void showDaysDialog(Context ctx, int currentMask, IntConsumer onConfirm) {
        final Context materialCtx = materialContext(ctx);
        final View view = LayoutInflater.from(materialCtx)
                .inflate(R.layout.automation_time_dialog, null, false);
        view.findViewById(R.id.btn_pick_time).setVisibility(View.GONE);
        final TextView summaryView = view.findViewById(R.id.days_summary);
        final ChipGroup chipGroup = view.findViewById(R.id.days_chip_group);
        final MaterialButton onceBtn = view.findViewById(R.id.btn_days_once);
        final MaterialButton everydayBtn = view.findViewById(R.id.btn_days_everyday);

        final int[] mask = {currentMask};
        summaryView.setText(new TimeTrigger(0, 0, mask[0]).formatDays(ctx));
        final Chip[] chips = bindDayChips(ctx, materialCtx, chipGroup, mask[0], newMask -> {
            mask[0] = newMask;
            summaryView.setText(new TimeTrigger(0, 0, mask[0]).formatDays(ctx));
        });

        onceBtn.setOnClickListener(v -> {
            mask[0] = 0;
            for (Chip c : chips) c.setChecked(false);
            summaryView.setText(new TimeTrigger(0, 0, 0).formatDays(ctx));
        });
        everydayBtn.setOnClickListener(v -> {
            mask[0] = TimeTrigger.ALL_DAYS;
            for (Chip c : chips) c.setChecked(true);
            summaryView.setText(new TimeTrigger(0, 0, TimeTrigger.ALL_DAYS).formatDays(ctx));
        });

        new MaterialAlertDialogBuilder(materialCtx)
                .setTitle(R.string.automation_cond_days)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.ok, (d, w) -> onConfirm.accept(mask[0]))
                .show();
    }

    private static Chip[] bindDayChips(Context ctx, Context materialCtx,
            ChipGroup group, int initialMask, IntConsumer onChanged) {
        final String[] shortNames = ctx.getResources()
                .getStringArray(R.array.automation_day_short_names);
        final int[] mask = {initialMask};
        final Chip[] chips = new Chip[7];
        for (int i = 0; i < 7; i++) {
            final int dayIndex = i;
            final Chip chip = new Chip(materialCtx);
            chip.setText(shortNames[i]);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChecked((initialMask & (1 << i)) != 0);
            chip.setOnCheckedChangeListener((bv, isChecked) -> {
                if (isChecked) {
                    mask[0] |= (1 << dayIndex);
                } else {
                    mask[0] &= ~(1 << dayIndex);
                }
                onChanged.accept(mask[0]);
            });
            chips[i] = chip;
            group.addView(chip);
        }
        return chips;
    }

    static void buildConditionEditor(PreferenceScreen screen, Context ctx,
            AutomationRule rule, Condition cond, int condIndex, Host host) {
        final boolean isExisting = condIndex >= 0;
        if (cond instanceof TimeRangeCondition) {
            final TimeRangeCondition tr = (TimeRangeCondition) cond;
            addTimePref(screen, ctx, "cond_start", R.string.automation_cond_start_time,
                    tr.startHour, tr.startMinute, (h, m) -> {
                        tr.startHour = h;
                        tr.startMinute = m;
                        host.commitCondition(rule, tr, false);
                    });
            addTimePref(screen, ctx, "cond_end", R.string.automation_cond_end_time,
                    tr.endHour, tr.endMinute, (h, m) -> {
                        tr.endHour = h;
                        tr.endMinute = m;
                        host.commitCondition(rule, tr, false);
                    });
            if (!isExisting) {
                addConfirmPref(screen, ctx, "cond_confirm",
                        () -> host.commitCondition(rule, tr, true));
            }
        } else if (cond instanceof DayOfWeekCondition) {
            final DayOfWeekCondition dc = (DayOfWeekCondition) cond;
            final Preference daysPref = new Preference(ctx);
            daysPref.setKey("cond_days");
            daysPref.setIcon(dc.getIconRes());
            daysPref.setTitle(R.string.automation_days);
            daysPref.setSummary(dc.formatSummary(ctx));
            daysPref.setOnPreferenceClickListener(p -> {
                showDaysDialog(ctx, dc.daysMask, mask -> {
                    dc.daysMask = mask;
                    host.commitCondition(rule, dc, true);
                });
                return true;
            });
            screen.addPreference(daysPref);
            if (!isExisting) {
                addConfirmPref(screen, ctx, "cond_confirm",
                        () -> host.commitCondition(rule, dc, true));
            }
        } else if (cond instanceof BatteryLevelCondition) {
            final BatteryLevelCondition bc = (BatteryLevelCondition) cond;
            final ListPreference modePref = new ListPreference(ctx);
            modePref.setKey("cond_bat_mode");
            modePref.setPersistent(false);
            modePref.setTitle(R.string.automation_cond_battery_mode);
            modePref.setEntries(new CharSequence[]{
                    ctx.getString(R.string.automation_cond_battery_above, bc.percent),
                    ctx.getString(R.string.automation_cond_battery_below, bc.percent)
            });
            modePref.setEntryValues(new CharSequence[]{"above", "below"});
            modePref.setValue(bc.above ? "above" : "below");
            modePref.setSummary(bc.formatSummary(ctx));
            modePref.setOnPreferenceChangeListener((p, val) -> {
                bc.above = "above".equals(val);
                host.commitCondition(rule, bc, false);
                modePref.setSummary(bc.formatSummary(ctx));
                return true;
            });
            screen.addPreference(modePref);

            addNumberPref(screen, ctx, "cond_bat_pct",
                    R.string.automation_cond_battery_percent, bc.percent,
                    ctx.getString(R.string.automation_percent_value, bc.percent),
                    0, 100, val -> {
                        bc.percent = val;
                        host.commitCondition(rule, bc, !isExisting);
                        modePref.setSummary(bc.formatSummary(ctx));
                    });
            if (!isExisting) {
                addConfirmPref(screen, ctx, "cond_confirm",
                        () -> host.commitCondition(rule, bc, true));
            }
        } else if (cond instanceof ChargingCondition) {
            final ChargingCondition cc = (ChargingCondition) cond;
            addBinaryPrefs(screen, ctx, cond.getIconRes(),
                    R.string.automation_cond_charging_yes, R.string.automation_cond_charging_no,
                    cc.charging, isExisting, v -> {
                        cc.charging = v;
                        host.commitCondition(rule, cc, true);
                    });
        } else if (cond instanceof WifiConnectedCondition) {
            final WifiConnectedCondition wc = (WifiConnectedCondition) cond;
            addWifiSelectorPref(screen, ctx, wc.targetLabel(ctx), wc.ssid, (newSsid) -> {
                wc.ssid = newSsid;
                host.commitCondition(rule, wc, false);
                host.rebuild();
            });
            addBinaryPrefs(screen, ctx, cond.getIconRes(),
                    R.string.automation_cond_wifi_yes, R.string.automation_cond_wifi_no,
                    wc.connected, isExisting, v -> {
                        wc.connected = v;
                        host.commitCondition(rule, wc, true);
                    });
        } else if (cond instanceof BluetoothConnectedCondition) {
            final BluetoothConnectedCondition bc = (BluetoothConnectedCondition) cond;
            addBluetoothDevicePref(screen, ctx, bc.targetLabel(ctx), bc.address, (addr, name) -> {
                bc.address = addr;
                bc.deviceName = name;
                host.commitCondition(rule, bc, false);
                host.rebuild();
            });
            addBinaryPrefs(screen, ctx, cond.getIconRes(),
                    R.string.automation_cond_wifi_yes, R.string.automation_cond_wifi_no,
                    bc.connected, isExisting, v -> {
                        bc.connected = v;
                        host.commitCondition(rule, bc, true);
                    });
        } else if (cond instanceof StateCondition) {
            final StateCondition sc = (StateCondition) cond;
            addBinaryPrefs(screen, ctx, sc.getIconRes(),
                    sc.getTrueLabelRes(), sc.getFalseLabelRes(),
                    sc.expected, isExisting, v -> {
                        sc.expected = v;
                        host.commitCondition(rule, sc, true);
                    });
        }

        if (isExisting) {
            addRemoveSection(screen, ctx, "cond_remove", () -> {
                rule.conditions.remove(condIndex);
                host.saveAndReschedule(rule);
                host.closeSubScreen();
            });
        }
    }

    static void buildActionEditor(PreferenceScreen screen, Context ctx,
            AutomationRule rule, Action action, int actionIndex, Host host) {
        final boolean isExisting = actionIndex >= 0;
        if (action instanceof ToggleAction) {
            final ToggleAction toggle = (ToggleAction) action;
            addBinaryPrefs(screen, ctx, toggle.getOnIconRes(), toggle.getOffIconRes(),
                    R.string.automation_toggle_on, R.string.automation_toggle_off,
                    toggle.enable, isExisting, v -> {
                        toggle.enable = v;
                        host.commitAction(rule, toggle);
                    });
        } else if (action instanceof DelayAction) {
            final DelayAction delay = (DelayAction) action;
            addNumberPref(screen, ctx, "action_delay_sec",
                    R.string.automation_action_delay_seconds, delay.seconds,
                    delay.formatSummary(ctx), 1, 3600, val -> {
                        delay.seconds = val;
                        host.commitAction(rule, delay);
                    });
        } else if (action instanceof PrivateDnsAction) {
            buildDnsEditor(screen, ctx, rule, (PrivateDnsAction) action, isExisting, host);
        } else if (action instanceof BrightnessAction) {
            buildBrightnessEditor(screen, ctx, rule, (BrightnessAction) action, isExisting, host);
        } else if (action instanceof ScreenTimeoutAction) {
            final ScreenTimeoutAction st = (ScreenTimeoutAction) action;
            final int[] values = {15, 30, 60, 120, 300, 600, 1800};
            for (int sec : values) {
                final Preference p = new Preference(ctx);
                p.setKey("timeout_" + sec);
                p.setIcon(R.drawable.ic_automation_brightness);
                p.setTitle(sec < 60
                        ? ctx.getString(R.string.automation_seconds_value, sec)
                        : ctx.getString(R.string.automation_minutes_value, sec / 60));
                if (isExisting && st.seconds == sec) p.setSummary(R.string.automation_selected);
                p.setOnPreferenceClickListener(pref -> {
                    st.seconds = sec;
                    host.commitAction(rule, st);
                    return true;
                });
                screen.addPreference(p);
            }
        } else if (action instanceof RingerModeAction) {
            final RingerModeAction rm = (RingerModeAction) action;
            final int[] modes = {
                    AudioManager.RINGER_MODE_NORMAL,
                    AudioManager.RINGER_MODE_VIBRATE,
                    AudioManager.RINGER_MODE_SILENT
            };
            final int[] labels = {
                    R.string.automation_ringer_normal,
                    R.string.automation_ringer_vibrate,
                    R.string.automation_ringer_silent
            };
            for (int i = 0; i < modes.length; i++) {
                final int m = modes[i];
                final Preference p = new Preference(ctx);
                p.setKey("ringer_" + m);
                p.setIcon(R.drawable.ic_automation_volume);
                p.setTitle(labels[i]);
                if (isExisting && rm.mode == m) p.setSummary(R.string.automation_selected);
                p.setOnPreferenceClickListener(pref -> {
                    rm.mode = m;
                    host.commitAction(rule, rm);
                    return true;
                });
                screen.addPreference(p);
            }
        } else if (action instanceof VolumeAction) {
            buildVolumeEditor(screen, ctx, rule, (VolumeAction) action, isExisting, host);
        } else if (action instanceof AppAction) {
            buildAppPicker(screen, ctx, rule, (AppAction) action, host);
        } else if (action instanceof NotificationAction) {
            buildNotifyEditor(screen, ctx, rule, (NotificationAction) action, isExisting, host);
        } else if (action instanceof RebootAction) {
            addConfirmPref(screen, ctx, "action_reboot_confirm",
                    () -> host.commitAction(rule, action));
        }

        if (isExisting) {
            addRemoveSection(screen, ctx, "action_remove", () -> {
                rule.actions.remove(actionIndex);
                host.saveAndReschedule(rule);
                host.closeSubScreen();
            });
        }
    }

    private static void buildDnsEditor(PreferenceScreen screen, Context ctx,
            AutomationRule rule, PrivateDnsAction dns, boolean isExisting, Host host) {
        final Preference off = new Preference(ctx);
        off.setKey("dns_off");
        off.setIcon(R.drawable.ic_automation_dns);
        off.setTitle(R.string.automation_dns_off);
        if (isExisting && PrivateDnsAction.MODE_OFF.equals(dns.mode)) {
            off.setSummary(R.string.automation_selected);
        }
        off.setOnPreferenceClickListener(p -> {
            dns.mode = PrivateDnsAction.MODE_OFF;
            host.commitAction(rule, dns);
            return true;
        });
        screen.addPreference(off);

        final Preference auto = new Preference(ctx);
        auto.setKey("dns_auto");
        auto.setIcon(R.drawable.ic_automation_dns);
        auto.setTitle(R.string.automation_dns_auto);
        if (isExisting && PrivateDnsAction.MODE_AUTO.equals(dns.mode)) {
            auto.setSummary(R.string.automation_selected);
        }
        auto.setOnPreferenceClickListener(p -> {
            dns.mode = PrivateDnsAction.MODE_AUTO;
            host.commitAction(rule, dns);
            return true;
        });
        screen.addPreference(auto);

        final EditTextPreference hostPref = new EditTextPreference(ctx);
        hostPref.setKey("dns_host");
        hostPref.setPersistent(false);
        hostPref.setIcon(R.drawable.ic_automation_dns);
        hostPref.setTitle(R.string.automation_dns_hostname);
        hostPref.setText(dns.hostname);
        hostPref.setSummary(dns.hostname);
        hostPref.setOnPreferenceChangeListener((p, val) -> {
            final String h = val.toString().trim();
            if (h.isEmpty()) return false;
            dns.mode = PrivateDnsAction.MODE_HOSTNAME;
            dns.hostname = h;
            host.commitAction(rule, dns);
            return true;
        });
        screen.addPreference(hostPref);
    }

    private static void buildBrightnessEditor(PreferenceScreen screen, Context ctx,
            AutomationRule rule, BrightnessAction ba, boolean isExisting, Host host) {
        final Preference autoPref = new Preference(ctx);
        autoPref.setKey("bright_auto");
        autoPref.setIcon(R.drawable.ic_automation_brightness);
        autoPref.setTitle(R.string.automation_brightness_auto);
        if (isExisting && ba.auto) autoPref.setSummary(R.string.automation_selected);
        autoPref.setOnPreferenceClickListener(p -> {
            ba.auto = true;
            host.commitAction(rule, ba);
            return true;
        });
        screen.addPreference(autoPref);

        addNumberPref(screen, ctx, "bright_manual", R.string.automation_brightness_manual,
                ba.percent, ctx.getString(R.string.automation_percent_value, ba.percent),
                1, 100, val -> {
                    ba.auto = false;
                    ba.percent = val;
                    host.commitAction(rule, ba);
                });
    }

    private static void buildVolumeEditor(PreferenceScreen screen, Context ctx,
            AutomationRule rule, VolumeAction va, boolean isExisting, Host host) {
        final ListPreference streamPref = new ListPreference(ctx);
        streamPref.setKey("vol_stream");
        streamPref.setPersistent(false);
        streamPref.setIcon(R.drawable.ic_automation_volume);
        streamPref.setTitle(R.string.automation_volume_stream);
        streamPref.setEntries(new CharSequence[]{
                ctx.getString(R.string.automation_volume_media),
                ctx.getString(R.string.automation_volume_ring),
                ctx.getString(R.string.automation_volume_alarm),
                ctx.getString(R.string.automation_volume_notification)
        });
        streamPref.setEntryValues(new CharSequence[]{
                String.valueOf(AudioManager.STREAM_MUSIC),
                String.valueOf(AudioManager.STREAM_RING),
                String.valueOf(AudioManager.STREAM_ALARM),
                String.valueOf(AudioManager.STREAM_NOTIFICATION)
        });
        streamPref.setValue(String.valueOf(va.stream));
        streamPref.setSummary(VolumeAction.streamLabelRes(va.stream));
        streamPref.setOnPreferenceChangeListener((p, val) -> {
            va.stream = Integer.parseInt(val.toString());
            streamPref.setSummary(VolumeAction.streamLabelRes(va.stream));
            if (isExisting) host.saveAndReschedule(rule);
            return true;
        });
        screen.addPreference(streamPref);

        addNumberPref(screen, ctx, "vol_pct", R.string.automation_cond_battery_percent,
                va.percent, ctx.getString(R.string.automation_percent_value, va.percent),
                0, 100, val -> {
                    va.percent = val;
                    host.commitAction(rule, va);
                });
    }

    private static void buildAppPicker(PreferenceScreen screen, Context ctx,
            AutomationRule rule, AppAction aa, Host host) {
        final PackageManager pm = ctx.getPackageManager();
        final List<ApplicationInfo> apps = new ArrayList<>();
        for (ApplicationInfo info : pm.getInstalledApplications(0)) {
            if (pm.getLaunchIntentForPackage(info.packageName) != null) {
                apps.add(info);
            }
        }
        apps.sort(Comparator.comparing(a -> a.loadLabel(pm).toString(),
                String.CASE_INSENSITIVE_ORDER));

        for (ApplicationInfo info : apps) {
            final Preference p = new Preference(ctx);
            p.setKey("app_" + info.packageName);
            p.setIcon(info.loadIcon(pm));
            p.setTitle(info.loadLabel(pm));
            p.setSummary(info.packageName);
            p.setOnPreferenceClickListener(pref -> {
                aa.packageName = info.packageName;
                host.commitAction(rule, aa);
                return true;
            });
            screen.addPreference(p);
        }
    }

    private static void buildNotifyEditor(PreferenceScreen screen, Context ctx,
            AutomationRule rule, NotificationAction na, boolean isExisting, Host host) {
        final EditTextPreference titlePref = new EditTextPreference(ctx);
        titlePref.setKey("notify_title");
        titlePref.setPersistent(false);
        titlePref.setTitle(R.string.automation_notify_title);
        titlePref.setText(na.title);
        titlePref.setSummary(na.title);
        titlePref.setOnPreferenceChangeListener((p, val) -> {
            na.title = val.toString().trim();
            titlePref.setSummary(na.title);
            if (isExisting) host.saveAndReschedule(rule);
            return true;
        });
        screen.addPreference(titlePref);

        final EditTextPreference msgPref = new EditTextPreference(ctx);
        msgPref.setKey("notify_msg");
        msgPref.setPersistent(false);
        msgPref.setTitle(R.string.automation_notify_message);
        msgPref.setText(na.message);
        msgPref.setSummary(na.message);
        msgPref.setOnPreferenceChangeListener((p, val) -> {
            na.message = val.toString().trim();
            msgPref.setSummary(na.message);
            if (isExisting) host.saveAndReschedule(rule);
            return true;
        });
        screen.addPreference(msgPref);

        if (!isExisting) {
            addConfirmPref(screen, ctx, "notify_confirm", () -> host.commitAction(rule, na));
        }
    }

    interface BtDeviceConsumer { void accept(String address, String name); }
    interface SsidConsumer { void accept(String ssid); }

    static void addBluetoothDevicePref(PreferenceScreen screen, Context ctx,
            String summary, String currentAddress, BtDeviceConsumer onPicked) {
        final Preference devPref = new Preference(ctx);
        devPref.setKey("bt_device_pick");
        devPref.setIcon(R.drawable.ic_automation_bluetooth_on);
        devPref.setTitle(R.string.automation_bt_device);
        devPref.setSummary(summary);
        devPref.setOnPreferenceClickListener(p -> {
            final List<String> labels = new ArrayList<>();
            final List<String> addrs = new ArrayList<>();
            final List<String> names = new ArrayList<>();
            labels.add(ctx.getString(R.string.automation_bt_any_device));
            addrs.add("");
            names.add("");

            final BluetoothManager bm = ctx.getSystemService(BluetoothManager.class);
            final BluetoothAdapter adapter = bm != null ? bm.getAdapter() : null;
            final Set<BluetoothDevice> bonded = adapter != null ? adapter.getBondedDevices() : null;
            int selected = 0;
            if (bonded != null) {
                for (BluetoothDevice d : bonded) {
                    final String addr = d.getAddress();
                    final String name = TextUtils.isEmpty(d.getName()) ? addr : d.getName();
                    if (addr.equals(currentAddress)) {
                        selected = labels.size();
                    }
                    labels.add(name);
                    addrs.add(addr);
                    names.add(name);
                }
            }
            new MaterialAlertDialogBuilder(materialContext(ctx))
                    .setTitle(R.string.automation_bt_device)
                    .setSingleChoiceItems(labels.toArray(new CharSequence[0]), selected,
                            (dialog, which) -> {
                                onPicked.accept(addrs.get(which), names.get(which));
                                dialog.dismiss();
                            })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return true;
        });
        screen.addPreference(devPref);
    }

    @SuppressWarnings("deprecation")
    static void addWifiSelectorPref(PreferenceScreen screen, Context ctx,
            String summary, String currentSsid, SsidConsumer onPicked) {
        final Preference wifiPref = new Preference(ctx);
        wifiPref.setKey("wifi_ssid_pick");
        wifiPref.setIcon(R.drawable.ic_automation_wifi_on);
        wifiPref.setTitle(R.string.automation_wifi_network);
        wifiPref.setSummary(summary);
        wifiPref.setOnPreferenceClickListener(p -> {
            final Set<String> ssids = new LinkedHashSet<>();
            final String cur = WifiConnectedTrigger.currentWifiSsid(ctx);
            if (!TextUtils.isEmpty(cur)) ssids.add(cur);
            final WifiManager wm = ctx.getSystemService(WifiManager.class);
            if (wm != null) {
                try {
                    final List<WifiConfiguration> configs = wm.getConfiguredNetworks();
                    if (configs != null) {
                        for (WifiConfiguration cfg : configs) {
                            if (cfg.SSID != null && cfg.SSID.length() >= 2) {
                                final String s = cfg.SSID.replaceAll("^\"|\"$", "");
                                if (!s.isEmpty()) ssids.add(s);
                            }
                        }
                    }
                } catch (SecurityException ignored) {
                }
            }

            final List<String> labels = new ArrayList<>();
            final List<String> values = new ArrayList<>();
            labels.add(ctx.getString(R.string.automation_wifi_any_network));
            values.add("");
            int selected = 0;
            for (String s : ssids) {
                if (s.equals(currentSsid)) selected = labels.size();
                labels.add(s);
                values.add(s);
            }
            labels.add(ctx.getString(R.string.automation_wifi_manual_ssid));

            new MaterialAlertDialogBuilder(materialContext(ctx))
                    .setTitle(R.string.automation_wifi_network)
                    .setSingleChoiceItems(labels.toArray(new CharSequence[0]), selected,
                            (dialog, which) -> {
                                dialog.dismiss();
                                if (which == labels.size() - 1) {
                                    promptManualSsid(ctx, currentSsid, onPicked);
                                } else {
                                    onPicked.accept(values.get(which));
                                }
                            })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return true;
        });
        screen.addPreference(wifiPref);
    }

    private static void promptManualSsid(Context ctx, String currentSsid, SsidConsumer onPicked) {
        final android.widget.EditText input = new android.widget.EditText(materialContext(ctx));
        input.setText(currentSsid);
        new MaterialAlertDialogBuilder(materialContext(ctx))
                .setTitle(R.string.automation_wifi_manual_ssid)
                .setView(input)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.ok, (d, w) ->
                        onPicked.accept(input.getText().toString().trim()))
                .show();
    }

    private interface IntConsumer { void accept(int value); }
    private interface TimeConsumer { void accept(int hour, int minute); }
    private interface BooleanConsumer { void accept(boolean value); }

    private static void addTimePref(PreferenceScreen screen, Context ctx, String key,
            int titleRes, int hour, int minute, TimeConsumer onSet) {
        final Preference p = new Preference(ctx);
        p.setKey(key);
        p.setIcon(R.drawable.ic_automation_schedule);
        p.setTitle(titleRes);
        p.setSummary(formatHm(ctx, hour, minute));
        p.setOnPreferenceClickListener(pref -> {
            new TimePickerDialog(ctx, (v, h, m) -> {
                onSet.accept(h, m);
                p.setSummary(formatHm(ctx, h, m));
            }, hour, minute, DateFormat.is24HourFormat(ctx)).show();
            return true;
        });
        screen.addPreference(p);
    }

    private static void addNumberPref(PreferenceScreen screen, Context ctx, String key,
            int titleRes, int current, String summary, int min, int max, IntConsumer onSet) {
        final EditTextPreference p = new EditTextPreference(ctx);
        p.setKey(key);
        p.setPersistent(false);
        p.setTitle(titleRes);
        p.setText(String.valueOf(current));
        p.setSummary(summary);
        p.setOnBindEditTextListener(et -> et.setInputType(InputType.TYPE_CLASS_NUMBER));
        p.setOnPreferenceChangeListener((pref, val) -> {
            try {
                final int parsed = Math.max(min, Math.min(max,
                        Integer.parseInt(val.toString().trim())));
                onSet.accept(parsed);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        });
        screen.addPreference(p);
    }

    private static void addBinaryPrefs(PreferenceScreen screen, Context ctx, int iconRes,
            int trueRes, int falseRes, boolean current, boolean isExisting,
            BooleanConsumer onSelect) {
        addBinaryPrefs(screen, ctx, iconRes, iconRes, trueRes, falseRes,
                current, isExisting, onSelect);
    }

    private static void addBinaryPrefs(PreferenceScreen screen, Context ctx,
            int trueIconRes, int falseIconRes, int trueRes, int falseRes,
            boolean current, boolean isExisting, BooleanConsumer onSelect) {
        final Preference tPref = new Preference(ctx);
        tPref.setKey("opt_true");
        tPref.setIcon(trueIconRes);
        tPref.setTitle(trueRes);
        if (isExisting && current) tPref.setSummary(R.string.automation_selected);
        tPref.setOnPreferenceClickListener(p -> {
            onSelect.accept(true);
            return true;
        });
        screen.addPreference(tPref);

        final Preference fPref = new Preference(ctx);
        fPref.setKey("opt_false");
        fPref.setIcon(falseIconRes);
        fPref.setTitle(falseRes);
        if (isExisting && !current) fPref.setSummary(R.string.automation_selected);
        fPref.setOnPreferenceClickListener(p -> {
            onSelect.accept(false);
            return true;
        });
        screen.addPreference(fPref);
    }

    private static void addConfirmPref(PreferenceScreen screen, Context ctx, String key,
            Runnable onClick) {
        final Preference p = new Preference(ctx);
        p.setKey(key);
        p.setIcon(R.drawable.ic_automation_add);
        p.setTitle(R.string.ok);
        p.setOnPreferenceClickListener(pref -> {
            onClick.run();
            return true;
        });
        screen.addPreference(p);
    }

    private static void addRemoveSection(PreferenceScreen screen, Context ctx, String key,
            Runnable onRemove) {
        final PreferenceCategory cat = new PreferenceCategory(ctx);
        screen.addPreference(cat);

        final Preference p = new Preference(ctx);
        p.setKey(key);
        p.setIcon(R.drawable.ic_automation_delete);
        p.setTitle(R.string.automation_remove);
        p.setOnPreferenceClickListener(pref -> {
            onRemove.run();
            return true;
        });
        cat.addPreference(p);
    }

    private static String formatHm(Context ctx, int hour, int minute) {
        final Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        return DateFormat.getTimeFormat(ctx).format(cal.getTime());
    }
}
