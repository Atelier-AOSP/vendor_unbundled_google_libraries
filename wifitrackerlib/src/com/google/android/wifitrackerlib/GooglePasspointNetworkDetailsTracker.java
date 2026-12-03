/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.wifitrackerlib;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Handler;

import androidx.lifecycle.Lifecycle;

import com.android.wifitrackerlib.PasspointNetworkDetailsTracker;

import java.time.Clock;

/** {@link PasspointNetworkDetailsTracker} with the WSU manage subscription action. */
public class GooglePasspointNetworkDetailsTracker extends PasspointNetworkDetailsTracker {
    private final WsuNetworkDetailsController mWsuNetworkDetailsController;

    public GooglePasspointNetworkDetailsTracker(
            Lifecycle lifecycle,
            Context context,
            WifiManager wifiManager,
            ConnectivityManager connectivityManager,
            Handler mainHandler,
            Handler workerHandler,
            Clock clock,
            long maxScanAgeMillis,
            long scanIntervalMillis,
            String key) {
        super(
                lifecycle,
                context,
                wifiManager,
                connectivityManager,
                mainHandler,
                workerHandler,
                clock,
                maxScanAgeMillis,
                scanIntervalMillis,
                key);
        mWsuNetworkDetailsController =
                new WsuNetworkDetailsController(context, wifiManager, workerHandler, this);
    }

    @Override
    public void onStart() {
        super.onStart();
        mWsuNetworkDetailsController.onUiStart();
    }

    @Override
    public void onStop() {
        mWsuNetworkDetailsController.onUiStop();
        super.onStop();
    }
}
