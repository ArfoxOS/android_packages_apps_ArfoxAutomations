/*
 * Copyright (C) 2026 The ArfoxOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.arfox.automations.engine;

import android.app.job.JobParameters;
import android.app.job.JobService;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Executes periodic and constraint-based JobScheduler automation triggers. */
public final class AutomationJobService extends JobService {

    public static final String EXTRA_RULE_ID = "rule_id";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    @Override
    public boolean onStartJob(JobParameters params) {
        final String ruleId = params.getExtras().getString(EXTRA_RULE_ID);
        if (ruleId == null) return false;
        WORKER.execute(() -> {
            try {
                AutomationExecutor.onRuleTriggered(getApplicationContext(), ruleId);
            } finally {
                jobFinished(params, false);
            }
        });
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }
}
