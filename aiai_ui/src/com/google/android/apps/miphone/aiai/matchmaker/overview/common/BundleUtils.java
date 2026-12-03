/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.common;

import android.app.Notification;
import android.app.contentsuggestions.ContentSuggestionsManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;

import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.ContentParcelables.Contents;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.EntitiesData;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.FeedbackBatch;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.InteractionContextParcelables.InteractionContext;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.ParserParcelables.ParsedViewHierarchy;

import java.util.ArrayList;

/** Builds and parses the request and response Bundles exchanged with the AiAi service. */
public final class BundleUtils {
    // Constant names: ???
    private static final int BUNDLE_VERSION = 4;
    private static final int TYPED_VERSION_SELECTIONS = 3;
    private static final int TYPED_VERSION_CLASSIFICATIONS = 3;
    private static final int TYPED_VERSION_FEEDBACK = 6;
    private static final int CONTEXT_IMAGE_BUNDLE_VERSION = 1;

    // Name: ???
    public Bundle createContextImageRequest(
            String packageName,
            String activityName,
            long captureTimestampMs,
            Uri screenshotUri,
            Bitmap screenshot) {
        Bundle bundle = new Bundle();
        bundle.putInt("CONTEXT_IMAGE_BUNDLE_VERSION_KEY", CONTEXT_IMAGE_BUNDLE_VERSION);
        bundle.putBoolean("CONTEXT_IMAGE_PRIMARY_TASK_KEY", true);
        bundle.putString("CONTEXT_IMAGE_PACKAGE_NAME_KEY", packageName);
        bundle.putString("CONTEXT_IMAGE_ACTIVITY_NAME_KEY", activityName);
        bundle.putLong("CONTEXT_IMAGE_CAPTURE_TIME_MS_KEY", captureTimestampMs);
        bundle.putParcelable("CONTEXT_IMAGE_BITMAP_URI_KEY", screenshotUri);
        bundle.putParcelable(ContentSuggestionsManager.EXTRA_BITMAP, screenshot);
        return bundle;
    }

    public Bundle createSelectionsRequest(
            String packageName,
            String activityName,
            int taskId,
            long captureTimestampMs,
            InteractionContext interactionContext,
            Bundle assistBundle,
            ParsedViewHierarchy parsedViewHierarchy) {
        Bundle bundle = new Bundle();
        bundle.putString("PackageName", packageName);
        bundle.putString("ActivityName", activityName);
        bundle.putInt("TaskId", taskId);
        bundle.putLong("CaptureTimestampMs", captureTimestampMs);
        bundle.putBundle("InteractionContext", interactionContext.writeToBundle());
        bundle.putBundle("AssistBundle", assistBundle);
        bundle.putBundle(
                "ParsedViewHierarchy",
                parsedViewHierarchy == null ? null : parsedViewHierarchy.writeToBundle());
        bundle.putInt("Version", BUNDLE_VERSION);
        bundle.putInt("BundleTypedVersion", TYPED_VERSION_SELECTIONS);
        return bundle;
    }

    public Bundle createClassificationsRequest(
            String packageName,
            String activityName,
            int taskId,
            long captureTimestampMs,
            Bundle assistBundle,
            InteractionContext interactionContext,
            Contents contents) {
        Bundle bundle = new Bundle();
        bundle.putString("PackageName", packageName);
        bundle.putString("ActivityName", activityName);
        bundle.putInt("TaskId", taskId);
        bundle.putLong("CaptureTimestampMs", captureTimestampMs);
        bundle.putBundle("AssistBundle", assistBundle);
        bundle.putBundle("Contents", contents.writeToBundle());
        bundle.putBundle("InteractionContext", interactionContext.writeToBundle());
        bundle.putInt("Version", BUNDLE_VERSION);
        bundle.putInt("BundleTypedVersion", TYPED_VERSION_CLASSIFICATIONS);
        return bundle;
    }

    public Bundle createFeedbackRequest(FeedbackBatch feedbackBatch) {
        Bundle bundle = new Bundle();
        bundle.putBundle("FeedbackBatch", feedbackBatch.writeToBundle());
        bundle.putInt("Version", BUNDLE_VERSION);
        bundle.putInt("BundleTypedVersion", TYPED_VERSION_FEEDBACK);
        return bundle;
    }

    public Contents extractContents(Bundle bundle) {
        Bundle contentsBundle = bundle.getBundle("Contents");
        if (contentsBundle == null) {
            return new Contents();
        }
        return Contents.create(contentsBundle);
    }

    // Name: ???
    public EntitiesData extractEntitiesData(Bundle bundle) {
        bundle.setClassLoader(EntitiesData.class.getClassLoader());
        return bundle.getParcelable("EntitiesData");
    }

    // Name: ???
    public Bundle createScreenshotNotificationActionsResponse(
            ArrayList<Notification.Action> notificationActions) {
        Bundle bundle = new Bundle();
        bundle.putParcelableArrayList("ScreenshotNotificationActions", notificationActions);
        return bundle;
    }
}
