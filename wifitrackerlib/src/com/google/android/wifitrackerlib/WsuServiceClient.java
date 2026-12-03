/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.wifitrackerlib;

import android.app.ActivityOptions;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.net.wifi.hotspot2.PasspointConfiguration;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;

import com.android.wifitrackerlib.PasspointWifiEntry;
import com.android.wifitrackerlib.Utils;
import com.android.wifitrackerlib.WifiEntry;
import com.android.wsuinterface.IGetNetworkGroupSubscriptionsCallback;
import com.android.wsuinterface.ISubscriptionProvisionStatusListener;
import com.android.wsuinterface.IWsuService;
import com.android.wsuinterface.NetworkGroupSubscription;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Client of the WSU service of one package. */
public class WsuServiceClient {
    private static final String TAG = "WsuServiceClient";

    private static final String ACTION_WSU_SERVICE = "android.net.wifi.wsu.WsuService";
    private static final String ACTION_SHOW_WSU_MANAGE_DIALOG =
            "android.net.wifi.wsu.action.SHOW_WSU_MANAGE_DIALOG";
    private static final String ACTION_SHOW_WSU_PROVISION_DIALOG =
            "android.net.wifi.wsu.action.SHOW_WSU_PROVISION_DIALOG";
    private static final String EXTRA_NGS_UNIQUE_IDENTIFIER =
            "android.net.wifi.wsu.extra.NGS_UNIQUE_IDENTIFIER";

    // WsuHandler messages; the names are reconstructed.
    private static final int MSG_LOAD_NETWORK_GROUPS = 0;
    private static final int MSG_NETWORK_GROUPS_LOADED = 1;
    private static final int MSG_PROVISION_STATUS_CHANGED = 2;

    private final Context mContext;
    private final Handler mHandler;
    private final String mPackageName;
    private final WifiManager mWifiManager;
    private final WsuManager mWsuManager;
    private boolean mIsBound;

    private final ISubscriptionProvisionStatusListener mProvisionStatusListener =
            new ISubscriptionProvisionStatusListener.Stub() {
                @Override
                public void onStatusChanged(String uniqueIdentifier, int status) {
                    mHandler.sendMessage(
                            mHandler.obtainMessage(
                                    MSG_PROVISION_STATUS_CHANGED, status, -1, uniqueIdentifier));
                }
            };

    private Map<String, NetworkGroupSubscription> mNetworkGroups = new HashMap<>();
    private ServiceConnection mServiceConnection = null;
    private IWsuService mWsuService = null;
    private Map<String, WsuProvider> mWsuProviderCache = new HashMap<>();

    WsuServiceClient(
            Context context,
            Handler workerHandler,
            WifiManager wifiManager,
            WsuManager wsuManager,
            String packageName) {
        mContext = context;
        mWifiManager = wifiManager;
        mPackageName = packageName;
        mHandler = new WsuHandler(workerHandler.getLooper());
        mWsuManager = wsuManager;
    }

    Map<WsuProvider, List<ScanResult>> getMatchingWsuProviders(List<ScanResult> scanResults) {
        Map<WsuProvider, List<ScanResult>> providers = new HashMap<>();
        for (NetworkGroupSubscription subscription : mNetworkGroups.values()) {
            if (subscription.getProvisionStatus()
                    == NetworkGroupSubscription.PROVISION_STATUS_PROVISIONED) {
                continue;
            }
            List<ScanResult> matchingScans = new ArrayList<>();
            for (List<ScanResult> scans :
                    mWifiManager
                            .getMatchingScanResults(subscription.matchingSuggestions, scanResults)
                            .values()) {
                matchingScans.addAll(scans);
            }
            if (matchingScans.size() != 0) {
                providers.put(getWsuProvider(subscription), matchingScans);
            }
        }
        return providers;
    }

    WifiEntry.ManageSubscriptionAction tryGetManageSubscriptionAction(WifiEntry wifiEntry) {
        for (NetworkGroupSubscription subscription : mNetworkGroups.values()) {
            if (isManagedWifiEntry(wifiEntry, subscription)) {
                logd(
                        "WifiEntry - "
                                + wifiEntry.getKey()
                                + ", managed by: "
                                + subscription.uniqueIdentifier);
                return createManageSubscriptionAction(subscription);
            }
        }
        return null;
    }

    String tryGetOverrideConnectedSummary(WifiEntry wifiEntry) {
        for (NetworkGroupSubscription subscription : mNetworkGroups.values()) {
            if (isManagedWifiEntry(wifiEntry, subscription)) {
                logd(
                        "Summary for WifiEntry - "
                                + wifiEntry.getKey()
                                + ", managed by: "
                                + subscription.uniqueIdentifier);
                return mContext.getString(
                        R.string.wifitrackerlib_connected_with_wsu_authenticator,
                        subscription.subscriptionAuthenticator);
            }
        }
        return null;
    }

    private boolean isManagedWifiEntry(WifiEntry wifiEntry, NetworkGroupSubscription subscription) {
        if (subscription.getApiVersion() >= NetworkGroupSubscription.API_VERSION_ACTIONS
                && subscription.getManageSubscriptionAction() == null) {
            return false;
        }
        if (wifiEntry instanceof PasspointWifiEntry passpointWifiEntry) {
            PasspointConfiguration entryConfig = passpointWifiEntry.getPasspointConfig();
            for (PasspointConfiguration provisioned : subscription.getProvisionedPasspoints()) {
                if (entryConfig != null) {
                    if (TextUtils.equals(provisioned.getUniqueId(), entryConfig.getUniqueId())) {
                        return true;
                    }
                } else {
                    WifiConfiguration wifiConfig = wifiEntry.getWifiConfiguration();
                    if (wifiConfig != null
                            && TextUtils.equals(provisioned.getUniqueId(), wifiConfig.getKey())) {
                        return true;
                    }
                }
            }
        } else if (wifiEntry.getWifiConfiguration() != null
                && (!wifiEntry.getWifiConfiguration().isEphemeral()
                        || wifiEntry.getWifiConfiguration().fromWifiNetworkSuggestion)) {
            for (WifiConfiguration provisioned : subscription.getProvisionedWifiConfigurations()) {
                if (TextUtils.equals(
                        provisioned.getKey(), wifiEntry.getWifiConfiguration().getKey())) {
                    return true;
                }
            }
        }
        return false;
    }

    private WifiEntry.ManageSubscriptionAction createManageSubscriptionAction(
            NetworkGroupSubscription subscription) {
        logd("create ManageSubscriptionAction for: " + subscription.uniqueIdentifier);
        if (subscription.getApiVersion() >= NetworkGroupSubscription.API_VERSION_ACTIONS) {
            return () -> {
                try {
                    subscription
                            .getManageSubscriptionAction()
                            .send(createBackgroundActivityStartOptions());
                } catch (PendingIntent.CanceledException e) {
                    loge("The sign up action was canceled. " + e);
                }
            };
        }
        return () -> {
            Intent intent = new Intent(ACTION_SHOW_WSU_MANAGE_DIALOG);
            intent.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
            intent.setPackage(mPackageName);
            intent.putExtra(EXTRA_NGS_UNIQUE_IDENTIFIER, subscription.uniqueIdentifier);
            if (mContext.getPackageManager().resolveActivity(intent, 0) == null) {
                logd("the specified wsu settings activity is not installed.");
            } else {
                mContext.startActivity(intent);
            }
        };
    }

    WsuManager.WsuSignupAction createSignupAction(String uniqueIdentifier) {
        logd("create WsuSignupAction for: " + uniqueIdentifier);
        NetworkGroupSubscription subscription = mNetworkGroups.get(uniqueIdentifier);
        if (subscription == null) {
            // As in stock, a missing subscription is only logged and then dereferenced.
            logd("no NetworkGroupSubscription for " + uniqueIdentifier);
        }
        if (subscription.getApiVersion() >= NetworkGroupSubscription.API_VERSION_ACTIONS) {
            return () -> {
                try {
                    subscription.getSignUpAction().send(createBackgroundActivityStartOptions());
                } catch (PendingIntent.CanceledException e) {
                    loge("The manage subscription acton was canceled." + e);
                }
            };
        }
        return () -> {
            Intent intent = new Intent(ACTION_SHOW_WSU_PROVISION_DIALOG);
            intent.setPackage(mPackageName);
            intent.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
            intent.putExtra(EXTRA_NGS_UNIQUE_IDENTIFIER, uniqueIdentifier);
            if (mContext.getPackageManager().resolveActivity(intent, 0) == null) {
                logd("the specified sign up activity is not installed.");
            } else {
                mContext.startActivity(intent);
            }
        };
    }

    private static Bundle createBackgroundActivityStartOptions() {
        return ActivityOptions.makeBasic()
                .setPendingIntentBackgroundActivityStartMode(
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
                .toBundle();
    }

    private class WsuHandler extends Handler {
        WsuHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_LOAD_NETWORK_GROUPS:
                    loadNetworkGroups();
                    return;
                case MSG_NETWORK_GROUPS_LOADED:
                    onNetworkGroupsLoaded((NetworkGroupsLoadResult) msg.obj);
                    return;
                case MSG_PROVISION_STATUS_CHANGED:
                    onProvisionStatusChanged((String) msg.obj, msg.arg1);
                    return;
                default:
                    logd("Unknown message : " + msg.what);
            }
        }

        private void onNetworkGroupsLoaded(NetworkGroupsLoadResult result) {
            mNetworkGroups = new HashMap<>();
            int apiVersion = 0;
            for (NetworkGroupSubscription subscription : result.loadedNetworkGroups) {
                mNetworkGroups.put(subscription.uniqueIdentifier, subscription);
                apiVersion = subscription.getApiVersion();
            }
            if (result.firstProvisionedNetworkGroupId != null
                    && apiVersion < NetworkGroupSubscription.API_VERSION_ACTIONS) {
                logd("connect to the provisioned profile for api version 1.");
                tryToConnectBestMatchingProvisionedNetwork(
                        mNetworkGroups.get(result.firstProvisionedNetworkGroupId));
            }
            mWsuManager.nofityWsuProvidersLoaded();
        }

        private void onProvisionStatusChanged(String uniqueIdentifier, int status) {
            NetworkGroupSubscription subscription = mNetworkGroups.get(uniqueIdentifier);
            if (subscription == null) {
                // Stock logs the null subscription rather than the identifier.
                logd(
                        "The status of NetworkGroupSubscription of "
                                + subscription
                                + " is not loaded!");
                return;
            }
            if (subscription.getProvisionStatus()
                            != NetworkGroupSubscription.PROVISION_STATUS_PROVISIONED
                    && status == NetworkGroupSubscription.PROVISION_STATUS_PROVISIONED) {
                loadNetworkGroups(subscription.uniqueIdentifier);
            }
            subscription.setProvisionStatus(status);
            mWsuManager.notifyWsuProvisionStatusUpdated(getWsuProvider(subscription), status);
        }
    }

    private void tryToConnectBestMatchingProvisionedNetwork(NetworkGroupSubscription subscription) {
        if (subscription == null) {
            logd("no just provisioned network, this shouldn't be called.");
            return;
        }
        // Stock reads the scan results here without using them.
        mWifiManager.getScanResults();
        Pair<WifiConfiguration, ScanResult> bestHome = null;
        Pair<WifiConfiguration, ScanResult> bestRoaming = null;
        for (PasspointConfiguration passpoint : subscription.getProvisionedPasspoints()) {
            String uniqueId = passpoint.getUniqueId();
            for (Pair<WifiConfiguration, Map<Integer, List<ScanResult>>> match :
                    mWifiManager.getAllMatchingWifiConfigs(mWifiManager.getScanResults())) {
                WifiConfiguration config = match.first;
                if (!TextUtils.equals(config.getKey(), uniqueId)) {
                    continue;
                }
                List<ScanResult> homeScans = match.second.get(WifiManager.PASSPOINT_HOME_NETWORK);
                List<ScanResult> roamingScans =
                        match.second.get(WifiManager.PASSPOINT_ROAMING_NETWORK);
                if (homeScans != null && !homeScans.isEmpty()) {
                    ScanResult best = Utils.getBestScanResultByLevel(homeScans);
                    if (bestHome == null || bestHome.second.level < best.level) {
                        bestHome = new Pair<>(config, best);
                    }
                }
                if (roamingScans != null && !roamingScans.isEmpty()) {
                    ScanResult best = Utils.getBestScanResultByLevel(roamingScans);
                    if (bestRoaming == null || bestRoaming.second.level < best.level) {
                        bestRoaming = new Pair<>(config, best);
                    }
                }
            }
        }

        WifiConfiguration config = null;
        if (bestHome != null) {
            config = bestHome.first;
            config.SSID = "\"" + bestHome.second.SSID + "\"";
        } else if (bestRoaming != null) {
            config = bestRoaming.first;
            config.SSID = "\"" + bestRoaming.second.SSID + "\"";
        }
        if (config != null) {
            logd(
                    "connect to network: "
                            + config.getKey()
                            + ", provided by "
                            + subscription.uniqueIdentifier);
            mWifiManager.connect(config, null);
        }
    }

    private WsuProvider getWsuProvider(NetworkGroupSubscription subscription) {
        return mWsuProviderCache.computeIfAbsent(
                subscription.uniqueIdentifier,
                id ->
                        new WsuProvider(
                                mPackageName,
                                subscription.uniqueIdentifier,
                                subscription.subscriptionProviderName,
                                subscription.helpUriString));
    }

    public String getPackageName() {
        return mPackageName;
    }

    private void loadNetworkGroups() {
        loadNetworkGroups(null);
    }

    private void loadNetworkGroups(String firstProvisionedNetworkGroupId) {
        if (mWsuService == null) {
            logd("service is not available to load networks.");
            return;
        }
        try {
            mWsuService.getNetworkGroupSubscriptions(
                    new IGetNetworkGroupSubscriptionsCallback.Stub() {
                        @Override
                        public void onAvailable(List<NetworkGroupSubscription> subscriptions) {
                            mHandler.sendMessage(
                                    mHandler.obtainMessage(
                                            MSG_NETWORK_GROUPS_LOADED,
                                            new NetworkGroupsLoadResult(
                                                    subscriptions,
                                                    firstProvisionedNetworkGroupId)));
                        }
                    });
        } catch (RemoteException e) {
            logd("load network groups failed, caused by: " + e);
        }
    }

    void bindWsuService() {
        logd("Binding to " + mPackageName);
        Intent intent = new Intent(ACTION_WSU_SERVICE);
        intent.setPackage(mPackageName);
        if (mContext.getPackageManager().resolveService(intent, 0) == null) {
            logd("the specified wsu service is not installed.");
            return;
        }
        WsuServiceConnection connection = new WsuServiceConnection();
        mServiceConnection = connection;
        try {
            mIsBound = mContext.bindService(intent, connection, Context.BIND_AUTO_CREATE);
        } catch (SecurityException e) {
            loge("failed to bind the WsuService: " + mPackageName + ", caused by: " + e);
        }
    }

    void unbindWsuService() {
        if (mWsuService != null) {
            try {
                mWsuService.unregisterSubscriptionProvisionStatusListener(mProvisionStatusListener);
            } catch (RemoteException e) {
                loge("unregister provision status listener failed, caused by: " + e);
            }
            mWsuService = null;
        }
        if (!mIsBound || mServiceConnection == null) {
            return;
        }
        mIsBound = false;
        try {
            mContext.unbindService(mServiceConnection);
        } catch (IllegalArgumentException e) {
            loge("already unbound? caused by: " + e);
        }
    }

    private class WsuServiceConnection implements ServiceConnection {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            logd("WsuService connected.");
            mWsuService = IWsuService.Stub.asInterface(service);
            try {
                mWsuService.registerSubscriptionProvisionStatusListener(mProvisionStatusListener);
            } catch (RemoteException e) {
                logd("register provision status listener failed, caused by: " + e);
            }
            mHandler.sendMessage(mHandler.obtainMessage(MSG_LOAD_NETWORK_GROUPS, service));
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            logd("Disconnected from WsuService app: " + name.flattenToShortString());
            mWsuService = null;
        }

        @Override
        public void onBindingDied(ComponentName name) {
            logd("Binding died from WsuService app: " + name.flattenToShortString());
            mWsuService = null;
        }

        @Override
        public void onNullBinding(ComponentName name) {
            logd("Null binding from WsuService app: " + name.flattenToShortString());
            mWsuService = null;
        }
    }

    private static final class NetworkGroupsLoadResult {
        final List<NetworkGroupSubscription> loadedNetworkGroups;
        final String firstProvisionedNetworkGroupId;

        NetworkGroupsLoadResult(
                List<NetworkGroupSubscription> loadedNetworkGroups,
                String firstProvisionedNetworkGroupId) {
            this.loadedNetworkGroups = loadedNetworkGroups;
            this.firstProvisionedNetworkGroupId = firstProvisionedNetworkGroupId;
        }
    }

    private void logd(String msg) {
        Log.d(TAG, msg);
    }

    private void loge(String msg) {
        Log.e(TAG, msg);
    }
}
