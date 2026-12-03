/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.ui.utils;

/**
 * Helpers for the AiAi suggest UI client.
 *
 * <p>Stock's static initializer also creates a {@link java.util.Random} that nothing reads; it is
 * left out.
 */
public final class Utils {
    private Utils() {}

    // Name: ???
    public static <T> T checkNotNull(T reference) {
        if (reference == null) {
            throw new NullPointerException();
        }
        return reference;
    }
}
