/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.wifitrackerlib;

import android.content.Context;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.text.TextUtils;
import android.util.ArraySet;

import com.android.wifitrackerlib.WifiEntry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Talks to every WSU service listed in wifitrackerlib_wsu_service_provider_packages. */
public class WsuManager {
    private final Context mContext;
    private final WifiManager mWifiManager;
    private final Handler mWorkerHandler;
    private final List<WsuServiceClient> mWsuServiceClients = new ArrayList<>();
    private final Set<WsuProvidersLoadCallback> mWsuProvidersLoadCallbacks = new ArraySet<>();
    private final Set<WsuProvisionStatusUpdateCallback> mWsuProvisionStatusUpdateCallbacks =
            new ArraySet<>();

    public interface WsuProvidersLoadCallback {
        void onLoaded();
    }

    public interface WsuProvisionStatusUpdateCallback {
        void onProvisionStatusChanged(WsuProvider wsuProvider, int status);
    }

    public interface WsuSignupAction {
        void onExecute();
    }

    WsuManager(Context context, WifiManager wifiManager, Handler workerHandler) {
        mContext = context;
        mWifiManager = wifiManager;
        mWorkerHandler = workerHandler;
        for (String packageName : loadWsuServicePkgs()) {
            mWsuServiceClients.add(
                    new WsuServiceClient(
                            mContext, mWorkerHandler, mWifiManager, this, packageName));
        }
    }

    private List<String> loadWsuServicePkgs() {
        return Arrays.asList(
                mContext.getResources()
                        .getStringArray(R.array.wifitrackerlib_wsu_service_provider_packages));
    }

    public void bindAllServices() {
        for (WsuServiceClient client : mWsuServiceClients) {
            client.bindWsuService();
        }
    }

    public void unbindAllServices() {
        for (WsuServiceClient client : mWsuServiceClients) {
            client.unbindWsuService();
        }
    }

    public Map<WsuProvider, List<ScanResult>> getMatchingWsuProviders(
            List<ScanResult> scanResults) {
        Map<WsuProvider, List<ScanResult>> providers = new HashMap<>();
        for (WsuServiceClient client : mWsuServiceClients) {
            providers.putAll(client.getMatchingWsuProviders(scanResults));
        }
        return providers;
    }

    public void addWsuProvidersLoadCallback(WsuProvidersLoadCallback callback) {
        synchronized (mWsuProvidersLoadCallbacks) {
            mWsuProvidersLoadCallbacks.add(callback);
        }
    }

    public void removeWsuProvidersLoadCallback(WsuProvidersLoadCallback callback) {
        synchronized (mWsuProvidersLoadCallbacks) {
            mWsuProvidersLoadCallbacks.remove(callback);
        }
    }

    // The misspelling is stock's.
    public void nofityWsuProvidersLoaded() {
        synchronized (mWsuProvidersLoadCallbacks) {
            for (WsuProvidersLoadCallback callback : mWsuProvidersLoadCallbacks) {
                callback.onLoaded();
            }
        }
    }

    public void addWsuProvisionStatusUpdateCallback(WsuProvisionStatusUpdateCallback callback) {
        synchronized (mWsuProvisionStatusUpdateCallbacks) {
            mWsuProvisionStatusUpdateCallbacks.add(callback);
        }
    }

    public void removeWsuProvisionStatusUpdateCallback(WsuProvisionStatusUpdateCallback callback) {
        synchronized (mWsuProvisionStatusUpdateCallbacks) {
            mWsuProvisionStatusUpdateCallbacks.remove(callback);
        }
    }

    public void notifyWsuProvisionStatusUpdated(WsuProvider wsuProvider, int status) {
        synchronized (mWsuProvisionStatusUpdateCallbacks) {
            for (WsuProvisionStatusUpdateCallback callback : mWsuProvisionStatusUpdateCallbacks) {
                callback.onProvisionStatusChanged(wsuProvider, status);
            }
        }
    }

    public WsuSignupAction createSignupAction(WsuProvider wsuProvider) {
        for (WsuServiceClient client : mWsuServiceClients) {
            if (client.getPackageName().equals(wsuProvider.servicePackageName)) {
                return client.createSignupAction(wsuProvider.networkGroupIdentity);
            }
        }
        return null;
    }

    // As in stock, the last service's answer wins, even when it is null.
    public WifiEntry.ManageSubscriptionAction tryGetManageSubscriptionAction(WifiEntry wifiEntry) {
        WifiEntry.ManageSubscriptionAction action = null;
        for (WsuServiceClient client : mWsuServiceClients) {
            action = client.tryGetManageSubscriptionAction(wifiEntry);
        }
        return action;
    }

    public String tryGetOverrideConnectedSummary(WifiEntry wifiEntry) {
        for (WsuServiceClient client : mWsuServiceClients) {
            String summary = client.tryGetOverrideConnectedSummary(wifiEntry);
            if (!TextUtils.isEmpty(summary)) {
                return summary;
            }
        }
        return null;
    }
}
