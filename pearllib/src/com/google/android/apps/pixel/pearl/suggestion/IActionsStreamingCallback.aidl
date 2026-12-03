/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.pixel.pearl.suggestion;

import com.google.android.apps.pixel.pearl.suggestion.PearlAction;

oneway interface IActionsStreamingCallback {
    void onNewActions(in List<PearlAction> actions) = 1;
}
