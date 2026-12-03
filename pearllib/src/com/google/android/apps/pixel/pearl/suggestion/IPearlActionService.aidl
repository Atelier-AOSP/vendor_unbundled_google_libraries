/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.pixel.pearl.suggestion;

import android.app.assist.AssistContent;
import android.content.ComponentName;
import android.graphics.Bitmap;
import android.net.Uri;
import com.google.android.apps.pixel.pearl.suggestion.IActionsStreamingCallback;
import com.google.android.apps.pixel.pearl.suggestion.IStatusUpdatedCallback;

// The explicit IDs give stock's transaction codes 2 and 3. Nothing in the APK names a
// method for code 1, so none is declared.
oneway interface IPearlActionService {
    void saveScreenshotAndProvideActions(
            in Bitmap screenshot,
            in ComponentName topComponent,
            in AssistContent assistContent,
            int source,
            int taskId,
            IStatusUpdatedCallback statusCallback,
            IActionsStreamingCallback actionsCallback) = 1;

    // ??? Stock name unknown: SystemUIGoogle inlines the only call site.
    void onScreenshotUriReady(long containerId, in Uri uri) = 2;
}
