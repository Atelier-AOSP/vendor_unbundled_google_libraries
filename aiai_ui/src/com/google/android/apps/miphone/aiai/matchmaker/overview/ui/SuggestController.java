/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.ui;

import android.content.Context;
import android.os.Bundle;

import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.FeedbackParcelables.FeedbackBatch;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.InteractionContextParcelables.InteractionContext;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.ErrorCode;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.InteractionType;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.SetupInfo;
import com.google.android.apps.miphone.aiai.matchmaker.overview.common.BundleUtils;
import com.google.android.apps.miphone.aiai.matchmaker.overview.ui.utils.LogUtils;
import com.google.android.apps.miphone.aiai.matchmaker.overview.ui.utils.Utils;

import java.util.concurrent.Executor;

/** Owns the service wrapper and checks on creation that the AiAi service is reachable. */
public class SuggestController {
    private final Context uiContext;
    private final ContentSuggestionsServiceWrapper wrapper;
    private final BundleUtils bundleUtils;

    public SuggestController(Context uiContext, Executor asyncExecutor) {
        this.uiContext = uiContext;
        wrapper =
                new ContentSuggestionsServiceWrapperImpl(
                        uiContext, Runnable::run, asyncExecutor, asyncExecutor);
        bundleUtils = new BundleUtils();
        asyncExecutor.execute(this::connect);
    }

    // Name: ???
    public ContentSuggestionsServiceWrapper getWrapper() {
        return wrapper;
    }

    // listener is unused, as on stock.
    public void reportMetricsToService(
            String sessionId, FeedbackBatch feedbackBatch, SuggestListener listener) {
        if (Utils.checkNotNull(feedbackBatch.feedback).isEmpty()) {
            return;
        }
        wrapper.notifyInteractionAsync(
                sessionId, () -> bundleUtils.createFeedbackRequest(feedbackBatch), feedbackBatch);
    }

    // Name: ???
    private void connect() {
        try {
            LogUtils.i("Connecting to system intelligence module.");
            InteractionContext interactionContext = new InteractionContext();
            interactionContext.interactionType = InteractionType.SETUP;
            wrapper.suggestContentSelections(
                    -1,
                    bundleUtils.createSelectionsRequest(
                            uiContext.getPackageName(), "", -1, -1, interactionContext, null, null),
                    this::onSetupResult);
        } catch (RuntimeException e) {
            LogUtils.e("Error while connecting to system intelligence module.", e);
        }
    }

    // Name: ???
    private void onSetupResult(Bundle bundle) {
        try {
            SetupInfo setupInfo = bundleUtils.extractContents(bundle).setupInfo;
            if (setupInfo == null) {
                LogUtils.e("System intelligence is unavailable.", null);
                return;
            }
            if (setupInfo.errorCode == ErrorCode.ERROR_CODE_SUCCESS) {
                LogUtils.i("Successfully connected to system intelligence: ");
                return;
            }
            LogUtils.e(
                    "Unable to connect to system intelligence: " + setupInfo.errorMesssage, null);
        } catch (RuntimeException e) {
            LogUtils.e("Unable to connect to system intelligence module.", e);
        }
    }
}
