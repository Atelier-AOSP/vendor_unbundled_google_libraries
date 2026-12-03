/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.wifitrackerlib;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.util.Log;

import androidx.core.util.Preconditions;
import androidx.lifecycle.Lifecycle;

import com.android.wifitrackerlib.WifiEntry;
import com.android.wifitrackerlib.WifiPickerTracker;
import com.android.wsuinterface.NetworkGroupSubscription;

import java.time.Clock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** {@link WifiPickerTracker} that adds WSU sign-up entries as contextual entries. */
public class GoogleWifiPickerTracker extends WifiPickerTracker {
    private static final String TAG = "GoogleWifiPickerTracker";

    public WsuManager mWsuManager;
    private final Map<String, WsuWifiEntry> mWsuWifiEntryCache = new HashMap<>();

    private final WsuManager.WsuProvidersLoadCallback mWsuProvidersLoadCallback =
            () ->
                    mWorkerHandler.post(() -> {
                        if (mWifiManager.getWifiState() == WifiManager.WIFI_STATE_DISABLED) {
                            return;
                        }
                        List<ScanResult> scanResults = mScanResultUpdater.getScanResults();
                        mWsuWifiEntryCache.clear();
                        updateWsuWifiEntryScans(scanResults);
                        updateWifiEntries();
                    });

    private WsuManager.WsuProvisionStatusUpdateCallback mWsuProvisonStatusCallback =
            (wsuProvider, status) ->
                    mWorkerHandler.post(() -> onProvisionStatusChanged(wsuProvider, status));

    public GoogleWifiPickerTracker(
            Lifecycle lifecycle,
            Context context,
            WifiManager wifiManager,
            ConnectivityManager connectivityManager,
            Handler mainHandler,
            Handler workerHandler,
            Clock clock,
            long maxScanAgeMillis,
            long scanIntervalMillis,
            WifiPickerTrackerCallback listener) {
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
                listener);
        mWsuManager = new WsuManager(context, wifiManager, workerHandler);
    }

    private void onProvisionStatusChanged(WsuProvider wsuProvider, int status) {
        Log.d(
                TAG,
                "WSU provision status update: "
                        + status
                        + ", for network: "
                        + wsuProvider.networkGroupIdentity);
        if (status == NetworkGroupSubscription.PROVISION_STATUS_PROVISIONED) {
            List<ScanResult> scanResults = mScanResultUpdater.getScanResults();
            mWsuWifiEntryCache.clear();
            updateWsuWifiEntryScans(scanResults);
            processConfiguredNetworksChanged();
            return;
        }
        WsuWifiEntry entry =
                mWsuWifiEntryCache.get(WsuWifiEntry.generateWsuWifiEntryKey(wsuProvider));
        if (entry != null) {
            entry.notifyProvisionStatusChanged(status);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        mWsuManager.addWsuProvidersLoadCallback(mWsuProvidersLoadCallback);
        mWsuManager.addWsuProvisionStatusUpdateCallback(mWsuProvisonStatusCallback);
        mWsuManager.bindAllServices();
    }

    @Override
    public void onStop() {
        mWsuManager.removeWsuProvidersLoadCallback(mWsuProvidersLoadCallback);
        mWsuManager.removeWsuProvisionStatusUpdateCallback(mWsuProvisonStatusCallback);
        mWsuManager.unbindAllServices();
        super.onStop();
    }

    @Override
    protected List<WifiEntry> getContextualWifiEntries() {
        return mWsuWifiEntryCache.values().stream().collect(Collectors.toList());
    }

    @Override
    protected void updateContextualWifiEntryScans(List<ScanResult> scanResults) {
        updateWsuWifiEntryScans(scanResults);
    }

    private void updateWsuWifiEntryScans(List<ScanResult> scanResults) {
        Preconditions.checkNotNull(scanResults, "Scan Result list should not be null!");
        Map<WsuProvider, List<ScanResult>> matchingProviders =
                mWsuManager.getMatchingWsuProviders(scanResults);
        for (WsuProvider wsuProvider : matchingProviders.keySet()) {
            String key = WsuWifiEntry.generateWsuWifiEntryKey(wsuProvider);
            if (!mWsuWifiEntryCache.containsKey(key)) {
                mWsuWifiEntryCache.put(
                        key, new WsuWifiEntry(mInjector, mMainHandler, wsuProvider, mWifiManager));
            }
            mWsuWifiEntryCache.get(key).updateScanResultInfo(matchingProviders.get(wsuProvider));
            mWsuWifiEntryCache
                    .get(key)
                    .setSignupAction(mWsuManager.createSignupAction(wsuProvider));
        }
        mWsuWifiEntryCache
                .entrySet()
                .removeIf(entry -> entry.getValue().getLevel() == WifiEntry.WIFI_LEVEL_UNREACHABLE);
    }
}
