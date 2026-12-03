/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2;

import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;

/**
 * Bundle-serialized feedback types sent to Android System Intelligence. SystemUI only writes them,
 * so stock has no readers.
 */
public final class FeedbackParcelables {
    private FeedbackParcelables() {}

    public static final class FeedbackBatch {
        public List<Feedback> feedback;
        public String overviewSessionId;

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            if (feedback == null) {
                bundle.putParcelableArrayList("feedback", null);
            } else {
                ArrayList<Bundle> feedbackBundles = new ArrayList<>(feedback.size());
                for (Feedback item : feedback) {
                    feedbackBundles.add(item == null ? null : item.writeToBundle());
                }
                bundle.putParcelableArrayList("feedback", feedbackBundles);
            }
            // Nothing sets screenSessionId, so R8 removed the field and stock writes its default.
            bundle.putLong("screenSessionId", 0L);
            bundle.putString("overviewSessionId", overviewSessionId);
            return bundle;
        }
    }

    public static final class Feedback {
        /** One of the feedback types; SystemUI only sends {@link ScreenshotFeedback}. */
        public Object feedback;

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            if (feedback instanceof ScreenshotFeedback) {
                bundle.putInt("feedback#tag", 11);
                bundle.putBundle("feedback", ((ScreenshotFeedback) feedback).writeToBundle());
            }
            // Nothing sets these fields, so R8 removed them and stock writes their defaults.
            bundle.putString("id", null);
            bundle.putLong("timestampMs", 0L);
            bundle.putBundle("suggestionAction", null);
            bundle.putBundle("interactionContext", null);
            return bundle;
        }
    }

    public static final class ScreenshotFeedback {
        /** Either a {@link ScreenshotOpFeedback} or a {@link ScreenshotActionFeedback}. */
        public Object screenshotFeedback;

        public String screenshotId;

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            if (screenshotFeedback instanceof ScreenshotOpFeedback) {
                bundle.putInt("screenshotFeedback#tag", 2);
                bundle.putBundle(
                        "screenshotFeedback",
                        ((ScreenshotOpFeedback) screenshotFeedback).writeToBundle());
            }
            if (screenshotFeedback instanceof ScreenshotActionFeedback) {
                bundle.putInt("screenshotFeedback#tag", 3);
                bundle.putBundle(
                        "screenshotFeedback",
                        ((ScreenshotActionFeedback) screenshotFeedback).writeToBundle());
            }
            bundle.putString("screenshotId", screenshotId);
            return bundle;
        }
    }

    public static final class ScreenshotOpFeedback {
        public ScreenshotOp op;
        public ScreenshotOpStatus status;
        public long durationMs;

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putBundle("op", op.writeToBundle());
            bundle.putBundle("status", status.writeToBundle());
            bundle.putLong("durationMs", durationMs);
            return bundle;
        }
    }

    public static final class ScreenshotActionFeedback {
        public String actionType;
        // R8 removed this field: AOSP's SmartActionsReceiver always passes true.
        public boolean isSmartActions;
        public QuickShareInfo quickShareInfo;

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("actionType", actionType);
            bundle.putBoolean("isSmartActions", isSmartActions);
            bundle.putBundle(
                    "quickShareInfo",
                    quickShareInfo == null ? null : quickShareInfo.writeToBundle());
            return bundle;
        }
    }

    public static final class QuickShareInfo {
        public String contentUri;
        public String targetPackageName;
        public String targetClassName;
        public String targetShortcutId;

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putString("contentUri", contentUri);
            bundle.putString("targetPackageName", targetPackageName);
            bundle.putString("targetClassName", targetClassName);
            bundle.putString("targetShortcutId", targetShortcutId);
            return bundle;
        }
    }

    public enum ScreenshotOp {
        OP_UNKNOWN(0),
        RETRIEVE_SMART_ACTIONS(1),
        REQUEST_SMART_ACTIONS(2),
        WAIT_FOR_SMART_ACTIONS(3);

        public final int value;

        ScreenshotOp(int value) {
            this.value = value;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putInt("value", value);
            return bundle;
        }
    }

    public enum ScreenshotOpStatus {
        OP_STATUS_UNKNOWN(0),
        SUCCESS(1),
        ERROR(2),
        TIMEOUT(3);

        public final int value;

        ScreenshotOpStatus(int value) {
            this.value = value;
        }

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            bundle.putInt("value", value);
            return bundle;
        }
    }
}
