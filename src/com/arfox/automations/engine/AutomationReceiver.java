/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.engine;

import android.app.NotificationManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.os.PowerManager;

import com.arfox.automations.model.trigger.Trigger;
import com.arfox.automations.model.trigger.WifiConnectedTrigger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Receives scheduled rule alarms and system broadcasts to trigger rules and keep schedules current. */
public final class AutomationReceiver extends BroadcastReceiver {

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static String sLastWifiSsid = "";
    private static boolean sLastWifiConnected = false;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        final String action = intent.getAction();
        if (action == null) return;

        final PendingResult pending = goAsync();
        final Context appCtx = context.getApplicationContext();
        WORKER.execute(() -> {
            try {
                handleAction(appCtx, intent, action);
            } finally {
                pending.finish();
            }
        });
    }

    static void handleAction(Context ctx, Intent intent, String action) {
        switch (action) {
            case AutomationScheduler.ACTION_TRIGGER: {
                final String ruleId = intent.getStringExtra(AutomationScheduler.EXTRA_RULE_ID);
                if (ruleId != null) {
                    AutomationExecutor.onRuleTriggered(ctx, ruleId);
                }
                break;
            }
            case Intent.ACTION_BOOT_COMPLETED:
                AutomationScheduler.rescheduleAll(ctx);
                AutomationExecutor.onBootCompleted(ctx);
                break;
            case Intent.ACTION_TIME_CHANGED:
            case Intent.ACTION_TIMEZONE_CHANGED:
                AutomationScheduler.rescheduleAll(ctx);
                break;
            case Intent.ACTION_POWER_CONNECTED:
                AutomationExecutor.onStateChanged(ctx, Trigger.TYPE_CHARGER, true);
                break;
            case Intent.ACTION_POWER_DISCONNECTED:
                AutomationExecutor.onStateChanged(ctx, Trigger.TYPE_CHARGER, false);
                break;
            case WifiManager.WIFI_STATE_CHANGED_ACTION: {
                final int state = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, -1);
                if (state == WifiManager.WIFI_STATE_ENABLED) {
                    AutomationExecutor.onStateChanged(ctx, Trigger.TYPE_WIFI_STATE, true);
                } else if (state == WifiManager.WIFI_STATE_DISABLED) {
                    AutomationExecutor.onStateChanged(ctx, Trigger.TYPE_WIFI_STATE, false);
                }
                break;
            }
            case BluetoothAdapter.ACTION_STATE_CHANGED: {
                final int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, -1);
                if (state == BluetoothAdapter.STATE_ON) {
                    AutomationExecutor.onStateChanged(ctx, Trigger.TYPE_BLUETOOTH_STATE, true);
                } else if (state == BluetoothAdapter.STATE_OFF) {
                    AutomationExecutor.onStateChanged(ctx, Trigger.TYPE_BLUETOOTH_STATE, false);
                }
                break;
            }
            case BluetoothDevice.ACTION_ACL_CONNECTED: {
                final BluetoothDevice dev = intent.getParcelableExtra(
                        BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class);
                if (dev != null) {
                    AutomationExecutor.onBluetoothConnectionChanged(ctx, dev.getAddress(), true);
                }
                break;
            }
            case BluetoothDevice.ACTION_ACL_DISCONNECTED: {
                final BluetoothDevice dev = intent.getParcelableExtra(
                        BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class);
                if (dev != null) {
                    AutomationExecutor.onBluetoothConnectionChanged(ctx, dev.getAddress(), false);
                }
                break;
            }
            case WifiManager.NETWORK_STATE_CHANGED_ACTION: {
                @SuppressWarnings("deprecation")
                final NetworkInfo info = intent.getParcelableExtra(
                        WifiManager.EXTRA_NETWORK_INFO, NetworkInfo.class);
                final boolean connected = info != null && info.isConnected();
                if (connected && !sLastWifiConnected) {
                    final String ssid = WifiConnectedTrigger.currentWifiSsid(ctx);
                    sLastWifiSsid = ssid;
                    sLastWifiConnected = true;
                    AutomationExecutor.onWifiConnectionChanged(ctx, ssid, true);
                } else if (!connected && sLastWifiConnected) {
                    final String prev = sLastWifiSsid;
                    sLastWifiSsid = "";
                    sLastWifiConnected = false;
                    AutomationExecutor.onWifiConnectionChanged(ctx, prev, false);
                }
                break;
            }
            case Intent.ACTION_AIRPLANE_MODE_CHANGED: {
                final boolean on = intent.getBooleanExtra("state", false);
                AutomationExecutor.onStateChanged(ctx, Trigger.TYPE_AIRPLANE_MODE, on);
                break;
            }
            case NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED: {
                final NotificationManager nm = ctx.getSystemService(NotificationManager.class);
                if (nm != null) {
                    final boolean dnd = nm.getCurrentInterruptionFilter()
                            != NotificationManager.INTERRUPTION_FILTER_ALL;
                    AutomationExecutor.onStateChanged(ctx, Trigger.TYPE_DND, dnd);
                }
                break;
            }
            case Intent.ACTION_BATTERY_LOW:
                AutomationExecutor.onStateChanged(ctx, Trigger.TYPE_BATTERY_LOW, true);
                break;
            case Intent.ACTION_BATTERY_OKAY:
                AutomationExecutor.onStateChanged(ctx, Trigger.TYPE_BATTERY_LOW, false);
                break;
            case PowerManager.ACTION_POWER_SAVE_MODE_CHANGED: {
                final PowerManager pm = ctx.getSystemService(PowerManager.class);
                if (pm != null) {
                    AutomationExecutor.onStateChanged(
                            ctx, Trigger.TYPE_BATTERY_SAVER, pm.isPowerSaveMode());
                }
                break;
            }
        }
    }
}
