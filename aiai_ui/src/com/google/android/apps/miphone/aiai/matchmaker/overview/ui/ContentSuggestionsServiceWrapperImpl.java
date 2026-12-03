/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.ui;

import android.app.contentsuggestions.ClassificationsRequest;
import android.app.contentsuggestions.ContentSuggestionsManager;
import android.app.contentsuggestions.SelectionsRequest;
import android.content.Context;
import android.os.Bundle;

import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.FeedbackBatch;
import com.google.android.apps.miphone.aiai.matchmaker.overview.ui.utils.LogUtils;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/**
 * Calls {@link ContentSuggestionsManager} and holds its callbacks until the service answers.
 *
 * <p>Stock also allocates a {@code ConcurrentLinkedQueue} in a field that R8 removed because
 * nothing reads it; it is left out.
 */
public class ContentSuggestionsServiceWrapperImpl implements ContentSuggestionsServiceWrapper {
    static final int MAX_CONTENT_SELECTIONS_WAIT_DURATION_MS = 1000;

    private final ContentSuggestionsManager contentSuggestionsManager;
    private final Executor callbackExecutor;
    private final Executor asyncExecutor;
    private final Executor loggingExecutor;
    private final Map<Object, BundleCallback> pendingCallbacks =
            Collections.synchronizedMap(new WeakHashMap<>());

    public ContentSuggestionsServiceWrapperImpl(
            Context context,
            Executor callbackExecutor,
            Executor asyncExecutor,
            Executor loggingExecutor) {
        this.callbackExecutor = callbackExecutor;
        this.asyncExecutor = asyncExecutor;
        this.loggingExecutor = loggingExecutor;
        contentSuggestionsManager = context.getSystemService(ContentSuggestionsManager.class);
    }

    @Override
    public void connectAndRunAsync(Runnable runnable) {
        asyncExecutor.execute(runnable);
    }

    @Override
    public void provideContextImage(int taskId, Bundle imageContextRequestExtras) {
        imageContextRequestExtras.putLong("CAPTURE_TIME_MS", System.currentTimeMillis());
        try {
            contentSuggestionsManager.provideContextImage(taskId, imageContextRequestExtras);
        } catch (Throwable t) {
            LogUtils.e("Failed to provideContextImage", t);
        }
    }

    @Override
    public void suggestContentSelections(
            int taskId, Bundle selectionsRequest, BundleCallback callback) {
        SelectionsRequest request =
                new SelectionsRequest.Builder(taskId).setExtras(selectionsRequest).build();
        try {
            BundleCallbackWrapper callbackWrapper = new BundleCallbackWrapper(callback, this);
            contentSuggestionsManager.suggestContentSelections(
                    request,
                    callbackExecutor,
                    (statusCode, selections) ->
                            callbackWrapper.onResult(selections.get(0).getExtras()));
        } catch (Throwable t) {
            LogUtils.e("Failed to suggestContentSelections", t);
        }
    }

    @Override
    public void classifyContentSelections(Bundle classificationsRequest, BundleCallback callback) {
        try {
            ClassificationsRequest request =
                    new ClassificationsRequest.Builder(new ArrayList<>())
                            .setExtras(classificationsRequest)
                            .build();
            BundleCallbackWrapper callbackWrapper = new BundleCallbackWrapper(callback, this);
            contentSuggestionsManager.classifyContentSelections(
                    request,
                    callbackExecutor,
                    (statusCode, classifications) ->
                            callbackWrapper.onResult(classifications.get(0).getExtras()));
        } catch (Throwable t) {
            LogUtils.e("Failed to classifyContentSelections", t);
        }
    }

    // feedbackBatch is unused, as on stock.
    @Override
    public void notifyInteractionAsync(
            String requestId, Supplier<Bundle> bundleSupplier, FeedbackBatch feedbackBatch) {
        loggingExecutor.execute(() -> {
            try {
                contentSuggestionsManager.notifyInteraction(requestId, bundleSupplier.get());
            } catch (Throwable t) {
                LogUtils.e("Failed to notifyInteraction", t);
            }
        });
    }

    /**
     * Forwards a result to the callback registered under its key, at most once. It holds the
     * wrapper weakly, so a pending service callback doesn't keep the wrapper alive.
     */
    private static class BundleCallbackWrapper implements BundleCallback {
        private final Object key = new Object();
        private final WeakReference<ContentSuggestionsServiceWrapperImpl> parentRef;

        BundleCallbackWrapper(
                BundleCallback callback, ContentSuggestionsServiceWrapperImpl parent) {
            parent.pendingCallbacks.put(key, callback);
            parentRef = new WeakReference<>(parent);
        }

        @Override
        public void onResult(Bundle bundle) {
            ContentSuggestionsServiceWrapperImpl parent = parentRef.get();
            if (parent == null) {
                return;
            }
            BundleCallback callback = parent.pendingCallbacks.remove(key);
            if (callback != null) {
                callback.onResult(bundle);
            }
        }
    }
}
