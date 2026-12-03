/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2;

import android.os.Bundle;

/** Bundle-serialized view hierarchy sent to Android System Intelligence. */
public final class ParserParcelables {
    private ParserParcelables() {}

    public static final class ParsedViewHierarchy {
        public Bundle writeToBundle() {
            Bundle bundle = new Bundle();
            // Nothing sets these fields, so R8 removed them and stock writes their defaults.
            bundle.putLong("acquisitionStartTime", 0L);
            bundle.putLong("acquisitionEndTime", 0L);
            bundle.putBoolean("isHomeActivity", false);
            bundle.putParcelableArrayList("windows", null);
            bundle.putBoolean("hasKnownIssues", false);
            bundle.putString("packageName", null);
            bundle.putString("activityClassName", null);
            bundle.putBundle("insetsRect", null);
            return bundle;
        }
    }
}
