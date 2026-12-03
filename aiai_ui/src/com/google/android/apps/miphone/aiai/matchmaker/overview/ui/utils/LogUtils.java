/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.ui.utils;

import android.util.Log;

/** Logging for the AiAi suggest UI client. */
public final class LogUtils {
    private static final String TAG = "AiAiSuggestUi";

    private LogUtils() {}

    public static void i(String message) {
        Log.i(TAG, message);
    }

    public static void e(String message, Throwable throwable) {
        Log.e(TAG, message, throwable);
    }
}
