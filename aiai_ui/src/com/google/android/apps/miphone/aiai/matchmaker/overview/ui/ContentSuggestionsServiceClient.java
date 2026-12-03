/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.ui;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.RemoteAction;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.UserHandle;
import android.os.UserManager;
import android.text.TextUtils;

import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.EntitiesData;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.Feedback;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.FeedbackBatch;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.QuickShareInfo;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.ScreenshotActionFeedback;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.ScreenshotFeedback;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.ScreenshotOp;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.ScreenshotOpFeedback;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.ScreenshotOpStatus;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.InteractionContextParcelables.InteractionContext;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.ParserParcelables.ParsedViewHierarchy;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.Action;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.Entities;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.Entity;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.IntentType;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.InteractionType;
import com.google.android.apps.miphone.aiai.matchmaker.overview.common.BundleUtils;
import com.google.android.apps.miphone.aiai.matchmaker.overview.ui.ContentSuggestionsServiceWrapper.BundleCallback;
import com.google.android.apps.miphone.aiai.matchmaker.overview.ui.utils.LogUtils;
import com.google.android.apps.miphone.aiai.matchmaker.overview.ui.utils.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.Executor;

/**
 * Screenshot notification smart actions from Android System Intelligence (AiAi).
 *
 * <p>Stock R8 inlined the constructor into the Dagger graph and the public methods into {@code
 * ScreenshotNotificationSmartActionsProviderGoogle}.
 */
public class ContentSuggestionsServiceClient {
    // Constant names: ???
    private static final String AIAI_PACKAGE = "com.google.android.as";
    private static final long MIN_AIAI_VERSION_CODE = 660780;
    private static final String AGSA_PACKAGE = "com.google.android.googlequicksearchbox";
    private static final int INTERACTION_CONTEXT_VERSION_CODE = 1;
    private static final String QUICK_SHARE_ACTION_TYPE = "QUICK_SHARE";
    // Same keys and default as AOSP ScreenshotNotificationSmartActionsProvider.
    private static final String ACTION_TYPE = "action_type";
    private static final String DEFAULT_ACTION_TYPE = "Smart Action";
    private static final String ACTION_SCORE = "action_score";
    private static final float SMART_ACTION_SCORE = 1.0f;

    private static final Random random = new Random();

    private final Context context;
    private final ContentSuggestionsServiceWrapper serviceWrapper;
    private final boolean isAiAiVersionSupported;
    private final BundleUtils bundleUtils;
    private final UserManager userManager;

    public ContentSuggestionsServiceClient(
            Context context, Executor asyncExecutor, Handler uiHandler) {
        this.context = context;
        // Stock only null-checks uiHandler: R8 removed whatever used it.
        Objects.requireNonNull(uiHandler);
        SuggestController suggestController = new SuggestController(context, asyncExecutor);
        serviceWrapper = suggestController.getWrapper();
        isAiAiVersionSupported = isVersionCodeSupported(context);
        bundleUtils = new BundleUtils();
        userManager = context.getSystemService(UserManager.class);
    }

    /**
     * Asks AiAi for smart actions on a screenshot. {@code bundleCallback} gets the notification
     * actions under {@code ScreenshotNotificationActions}, or {@link Bundle#EMPTY} on failure.
     */
    // Name: ???
    public void provideScreenshotActions(
            Bitmap screenshot,
            Uri screenshotUri,
            String packageName,
            String className,
            UserHandle userHandle,
            InteractionType interactionType,
            BundleCallback bundleCallback) {
        if (!isAiAiVersionSupported) {
            bundleCallback.onResult(Bundle.EMPTY);
            return;
        }
        int taskId = random.nextInt();
        long captureTimestampMs = System.currentTimeMillis();
        Bundle contextImageRequest =
                bundleUtils.createContextImageRequest(
                        packageName, className, captureTimestampMs, screenshotUri, screenshot);
        InteractionContext interactionContext = new InteractionContext();
        interactionContext.interactionType = interactionType;
        interactionContext.versionCode = INTERACTION_CONTEXT_VERSION_CODE;
        interactionContext.isPrimaryTask = true;
        serviceWrapper.connectAndRunAsync(() -> {
            serviceWrapper.provideContextImage(taskId, contextImageRequest);
            Bundle selectionsRequest =
                    bundleUtils.createSelectionsRequest(
                            packageName,
                            className,
                            taskId,
                            captureTimestampMs,
                            interactionContext,
                            new Bundle(),
                            new ParsedViewHierarchy());
            selectionsRequest.putBoolean(
                    "IsManagedProfile", userManager.isManagedProfile(userHandle.getIdentifier()));
            selectionsRequest.putParcelable("UserHandle", userHandle);
            serviceWrapper.suggestContentSelections(
                    taskId,
                    selectionsRequest,
                    new BundleCallback() {
                        @Override
                        public void onResult(Bundle bundle) {
                            try {
                                Bundle classificationsRequest =
                                        bundleUtils.createClassificationsRequest(
                                                packageName,
                                                className,
                                                taskId,
                                                captureTimestampMs,
                                                new Bundle(),
                                                interactionContext,
                                                bundleUtils.extractContents(bundle));
                                serviceWrapper.classifyContentSelections(
                                        classificationsRequest,
                                        new BundleCallback() {
                                            @Override
                                            public void onResult(Bundle bundle) {
                                                try {
                                                    EntitiesData entitiesData =
                                                            bundleUtils.extractEntitiesData(bundle);
                                                    Entities entities =
                                                            entitiesData.entities() == null
                                                                    ? new Entities()
                                                                    : entitiesData.entities();
                                                    ArrayList<Notification.Action>
                                                            notificationActions = new ArrayList<>();
                                                    if (entities.entities != null) {
                                                        for (Entity entity : entities.entities) {
                                                            Notification.Action notificationAction =
                                                                    generateNotificationAction(
                                                                            context,
                                                                            entity,
                                                                            entitiesData,
                                                                            screenshotUri);
                                                            if (notificationAction != null) {
                                                                notificationActions.add(
                                                                        notificationAction);
                                                            }
                                                        }
                                                    }
                                                    bundleCallback.onResult(
                                                            bundleUtils
                                                                    .createScreenshotNotificationActionsResponse(
                                                                            notificationActions));
                                                } catch (Throwable t) {
                                                    LogUtils.e(
                                                            "Failed to handle"
                                                                    + " classification"
                                                                    + " result while"
                                                                    + " generating smart"
                                                                    + " actions for"
                                                                    + " screenshot"
                                                                    + " notification",
                                                            t);
                                                    bundleCallback.onResult(Bundle.EMPTY);
                                                }
                                            }
                                        });
                            } catch (Throwable t) {
                                LogUtils.e(
                                        "Failed to handle selections response while"
                                                + " generating smart actions for"
                                                + " screenshot notification",
                                        t);
                                bundleCallback.onResult(Bundle.EMPTY);
                            }
                        }
                    });
        });
    }

    /** Reports the outcome and latency of a screenshot smart actions phase. */
    public void notifyOp(
            String screenshotId, ScreenshotOp op, ScreenshotOpStatus status, long durationMs) {
        serviceWrapper.notifyInteractionAsync(
                screenshotId,
                () -> {
                    ScreenshotOpFeedback opFeedback = new ScreenshotOpFeedback();
                    opFeedback.durationMs = durationMs;
                    opFeedback.op = op;
                    opFeedback.status = status;
                    return createScreenshotFeedbackRequest(screenshotId, opFeedback);
                },
                null);
    }

    /** Reports a screenshot notification action the user tapped. */
    public void notifyAction(
            String screenshotId, String actionType, boolean isSmartAction, Intent intent) {
        serviceWrapper.notifyInteractionAsync(
                screenshotId,
                () -> {
                    ScreenshotActionFeedback actionFeedback = new ScreenshotActionFeedback();
                    actionFeedback.actionType = actionType;
                    actionFeedback.isSmartActions = isSmartAction;
                    if (QUICK_SHARE_ACTION_TYPE.equals(actionType)
                            && intent != null
                            && intent.getComponent() != null) {
                        QuickShareInfo quickShareInfo = new QuickShareInfo();
                        Uri contentUri = intent.getParcelableExtra(Intent.EXTRA_STREAM);
                        if (contentUri != null) {
                            quickShareInfo.contentUri = contentUri.toString();
                        }
                        ComponentName component = intent.getComponent();
                        quickShareInfo.targetPackageName = component.getPackageName();
                        quickShareInfo.targetClassName = component.getClassName();
                        quickShareInfo.targetShortcutId =
                                intent.getStringExtra(Intent.EXTRA_SHORTCUT_ID);
                        actionFeedback.quickShareInfo = quickShareInfo;
                    }
                    return createScreenshotFeedbackRequest(screenshotId, actionFeedback);
                },
                null);
    }

    // Name: ???
    private Bundle createScreenshotFeedbackRequest(String screenshotId, Object feedbackPayload) {
        ScreenshotFeedback screenshotFeedback = new ScreenshotFeedback();
        screenshotFeedback.screenshotId = screenshotId;
        screenshotFeedback.screenshotFeedback = feedbackPayload;
        Feedback feedback = new Feedback();
        feedback.feedback = screenshotFeedback;
        List<Feedback> feedbackList = new ArrayList<>();
        feedbackList.add(feedback);
        FeedbackBatch feedbackBatch = new FeedbackBatch();
        feedbackBatch.overviewSessionId = screenshotId;
        feedbackBatch.feedback = feedbackList;
        return bundleUtils.createFeedbackRequest(feedbackBatch);
    }

    private static Notification.Action generateNotificationAction(
            Context context, Entity entity, EntitiesData entitiesData, Uri screenshotUri) {
        if (entity.actions == null || entity.actions.isEmpty()) {
            return null;
        }
        Action action = entity.actions.get(0).mainAction;
        if (action == null || action.id == null) {
            return null;
        }
        if (screenshotUri != null
                && action.hasProxiedIntentInfo
                && Utils.checkNotNull(action.proxiedIntentInfo).intentType == IntentType.LENS) {
            context.grantUriPermission(
                    AGSA_PACKAGE, screenshotUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        Bitmap icon = entitiesData.getBitmap(action.id);
        PendingIntent pendingIntent = entitiesData.getPendingIntent(action.id);
        if (pendingIntent == null || icon == null) {
            return null;
        }
        String title =
                firstNonEmpty(
                        Utils.checkNotNull(action.displayName),
                        Utils.checkNotNull(action.fullDisplayName),
                        Utils.checkNotNull(entity.searchQueryHint));
        if (title == null) {
            return null;
        }
        RemoteAction remoteAction =
                new RemoteAction(Icon.createWithBitmap(icon), title, title, pendingIntent);
        String actionType =
                TextUtils.isEmpty(entity.searchQueryHint)
                        ? DEFAULT_ACTION_TYPE
                        : entity.searchQueryHint;
        Bundle extras = new Bundle();
        extras.putString(ACTION_TYPE, actionType);
        extras.putFloat(ACTION_SCORE, SMART_ACTION_SCORE);
        return new Notification.Action.Builder(
                        remoteAction.shouldShowIcon() ? remoteAction.getIcon() : null,
                        remoteAction.getTitle(),
                        remoteAction.getActionIntent())
                .setContextual(true)
                .addExtras(extras)
                .build();
    }

    // Name: ???
    private static String firstNonEmpty(String... values) {
        for (String value : values) {
            if (!TextUtils.isEmpty(value)) {
                return value;
            }
        }
        return null;
    }

    // Name: ???
    private static boolean isVersionCodeSupported(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(AIAI_PACKAGE, 0).getLongVersionCode()
                    >= MIN_AIAI_VERSION_CODE;
        } catch (PackageManager.NameNotFoundException e) {
            LogUtils.e("Error obtaining package info: ", e);
            return false;
        }
    }
}
