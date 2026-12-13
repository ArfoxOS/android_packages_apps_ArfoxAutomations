/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.engine;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.WifiManager;
import android.os.IBinder;
import android.os.PowerManager;

import com.arfox.automations.R;
import com.arfox.automations.model.AutomationRule;
import com.arfox.automations.model.trigger.BluetoothConnectedTrigger;
import com.arfox.automations.model.trigger.StateTrigger;
import com.arfox.automations.model.trigger.WifiConnectedTrigger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** On-demand foreground listener active only while event-based automation rules are enabled. */
public final class TriggerService extends Service {

    private static final String CHANNEL_ID = "automations_triggers";
    private static final int NOTIF_ID = 1001;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || isInitialStickyBroadcast()) return;
            final String action = intent.getAction();
            if (action == null) return;
            final Context appCtx = context.getApplicationContext();
            WORKER.execute(() -> AutomationReceiver.handleAction(appCtx, intent, action));
        }
    };

    private boolean mRegistered;

    public static void sync(Context context) {
        final Context appCtx = context.getApplicationContext();
        final Intent serviceIntent = new Intent(appCtx, TriggerService.class);
        if (hasEnabledEventRule(appCtx)) {
            appCtx.startForegroundService(serviceIntent);
        } else {
            appCtx.stopService(serviceIntent);
        }
    }

    private static boolean hasEnabledEventRule(Context context) {
        for (AutomationRule rule : AutomationStore.loadAll(context)) {
            if (!rule.enabled || rule.trigger == null) continue;
            if (rule.trigger instanceof StateTrigger
                    || rule.trigger instanceof WifiConnectedTrigger
                    || rule.trigger instanceof BluetoothConnectedTrigger) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startForeground(NOTIF_ID, buildNotification());
        final IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        filter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        filter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        filter.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
        filter.addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED);
        filter.addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED);
        filter.addAction(Intent.ACTION_BATTERY_LOW);
        filter.addAction(Intent.ACTION_BATTERY_OKAY);
        filter.addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED);
        registerReceiver(mReceiver, filter, Context.RECEIVER_EXPORTED);
        mRegistered = true;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!hasEnabledEventRule(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (mRegistered) {
            unregisterReceiver(mReceiver);
            mRegistered = false;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private Notification buildNotification() {
        final NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
            final NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.automation_trigger_service_channel),
                    NotificationManager.IMPORTANCE_MIN);
            ch.setShowBadge(false);
            nm.createNotificationChannel(ch);
        }
        return new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.arfox_automation)
                .setContentTitle(getString(R.string.automations_title))
                .setContentText(getString(R.string.automation_trigger_service_desc))
                .setOngoing(true)
                .build();
    }
}
