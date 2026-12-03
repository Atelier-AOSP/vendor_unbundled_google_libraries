/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2;

import android.os.Bundle;

import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.InteractionType;

/** Bundle-serialized request context sent to Android System Intelligence. */
public final class InteractionContextParcelables {
    private InteractionContextParcelables() {}

    public static final class InteractionContext {
        public int versionCode;
        public InteractionType interactionType;
        public boolean isPrimaryTask;

        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            // Nothing sets these fields, so R8 removed them and stock writes their defaults.
            bundle.putLong("screenSessionId", 0L);
            bundle.putBundle("focusRect", null);
            bundle.putBoolean("expandFocusRect", false);
            bundle.putInt("focusRectExpandPx", 0);
            bundle.putBundle("previousContents", null);
            bundle.putBoolean("requestStats", false);
            bundle.putBoolean("requestDebugInfo", false);
            bundle.putBoolean("isRtlContent", false);
            bundle.putBoolean("disallowCopyPaste", false);
            bundle.putInt("versionCode", versionCode);
            bundle.putParcelableArrayList("interactionEvents", null);
            bundle.putBundle(
                    "interactionType",
                    interactionType == null ? null : interactionType.writeToBundle());
            bundle.putBoolean("isPrimaryTask", isPrimaryTask);
            return bundle;
        }
    }
}
