/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.text.TextUtils;
import android.view.ContextThemeWrapper;
import android.widget.EditText;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.arfox.automations.model.trigger.WifiConnectedTrigger;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Shared picker helpers for triggers, conditions, and actions. */
final class AutomationEditors {

    interface BtDeviceConsumer { void accept(String address, String name); }
    interface SsidConsumer { void accept(String ssid); }

    private AutomationEditors() {}

    static Context materialContext(Context ctx) {
        return new ContextThemeWrapper(ctx,
                com.google.android.material.R.style.Theme_Material3_DynamicColors_DayNight);
    }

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
                    if (addr.equals(currentAddress)) selected = labels.size();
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
        final EditText input = new EditText(materialContext(ctx));
        input.setText(currentSsid);
        new MaterialAlertDialogBuilder(materialContext(ctx))
                .setTitle(R.string.automation_wifi_manual_ssid)
                .setView(input)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.ok, (d, w) ->
                        onPicked.accept(input.getText().toString().trim()))
                .show();
    }
}
