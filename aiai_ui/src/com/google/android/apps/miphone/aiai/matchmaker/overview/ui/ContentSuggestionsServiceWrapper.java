/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.ui;

import android.os.Bundle;

import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.FeedbackBatch;

import java.util.function.Supplier;

/**
 * Wraps {@link android.app.contentsuggestions.ContentSuggestionsManager}. Stock R8 merged this
 * interface into {@link ContentSuggestionsServiceWrapperImpl}; only {@link BundleCallback} is left.
 */
public interface ContentSuggestionsServiceWrapper {
    /** Receives the service's response Bundle. */
    interface BundleCallback {
        void onResult(Bundle bundle);
    }

    // Name: ???
    void connectAndRunAsync(Runnable runnable);

    // Name: ???
    void provideContextImage(int taskId, Bundle imageContextRequestExtras);

    void suggestContentSelections(int taskId, Bundle selectionsRequest, BundleCallback callback);

    void classifyContentSelections(Bundle classificationsRequest, BundleCallback callback);

    void notifyInteractionAsync(
            String requestId, Supplier<Bundle> bundleSupplier, FeedbackBatch feedbackBatch);
}
