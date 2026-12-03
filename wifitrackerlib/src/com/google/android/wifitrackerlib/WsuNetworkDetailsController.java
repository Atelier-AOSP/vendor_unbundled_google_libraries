/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.wifitrackerlib;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.Handler;

import com.android.wifitrackerlib.NetworkDetailsTracker;
import com.android.wifitrackerlib.WifiEntry;

/** Adds the WSU manage subscription action to the entry of a network details page. */
public final class WsuNetworkDetailsController {
    private final Handler mWorkerHandler;
    private final NetworkDetailsTracker mNetworkDetailsTracker;
    private final WsuManager mWsuManager;

    private final WsuManager.WsuProvidersLoadCallback mWsuProvidersLoadCallback;

    public WsuNetworkDetailsController(
            Context context,
            WifiManager wifiManager,
            Handler workerHandler,
            NetworkDetailsTracker networkDetailsTracker) {
        mWorkerHandler = workerHandler;
        mNetworkDetailsTracker = networkDetailsTracker;
        mWsuManager = new WsuManager(context, wifiManager, workerHandler);
        mWsuProvidersLoadCallback =
                () -> {
                    WifiEntry.ManageSubscriptionAction action =
                            mWsuManager.tryGetManageSubscriptionAction(
                                    mNetworkDetailsTracker.getWifiEntry());
                    if (action != null) {
                        mNetworkDetailsTracker.getWifiEntry().setManageSubscriptionAction(action);
                    }
                };
    }

    public void onUiStart() {
        mWsuManager.bindAllServices();
        mWsuManager.addWsuProvidersLoadCallback(mWsuProvidersLoadCallback);
    }

    public void onUiStop() {
        mWsuManager.unbindAllServices();
        mWsuManager.removeWsuProvidersLoadCallback(mWsuProvidersLoadCallback);
    }
}
