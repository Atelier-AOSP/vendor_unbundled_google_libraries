/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.wifitrackerlib;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Handler;

import androidx.lifecycle.Lifecycle;

import com.android.wifitrackerlib.StandardNetworkDetailsTracker;

import java.time.Clock;

/** {@link StandardNetworkDetailsTracker} with the WSU manage subscription action. */
public class GoogleStandardNetworkDetailsTracker extends StandardNetworkDetailsTracker {
    private final WsuNetworkDetailsController mWsuNetworkDetailsController;

    public GoogleStandardNetworkDetailsTracker(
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
        // Kept from stock, which guards only this tracker: onStart could run before the field
        // was set when BaseWifiTracker added its observer in the constructor (r1 posts it).
        if (mWsuNetworkDetailsController != null) {
            mWsuNetworkDetailsController.onUiStart();
        }
    }

    @Override
    public void onStop() {
        mWsuNetworkDetailsController.onUiStop();
        super.onStop();
    }
}
