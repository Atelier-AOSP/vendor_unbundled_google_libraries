/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.wifitrackerlib;

import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;

import androidx.core.util.Preconditions;

import com.android.wifitrackerlib.Utils;
import com.android.wifitrackerlib.WifiEntry;
import com.android.wifitrackerlib.WifiTrackerInjector;
import com.android.wsuinterface.NetworkGroupSubscription;

import java.util.ArrayList;
import java.util.List;

/** Picker entry for a network group a WSU service can sign the user up for. */
class WsuWifiEntry extends WifiEntry {
    private static final String TAG = "WsuWifiEntry";
    private static final String KEY_PREFIX = "WsuWifiEntry:";

    private final Object mLock = new Object();
    private final List<ScanResult> mCurrentScanResults = new ArrayList<>();
    private final String mKey;
    private final WsuProvider mWsuProvider;
    private int mProvisionStatus = NetworkGroupSubscription.PROVISION_STATUS_NOT_PROVISIONED;
    private WsuManager.WsuSignupAction mSignupAction;

    WsuWifiEntry(
            WifiTrackerInjector injector,
            Handler callbackHandler,
            WsuProvider wsuProvider,
            WifiManager wifiManager) {
        super(injector, callbackHandler, wifiManager, false /* forSavedNetworksPage */);
        mWsuProvider = wsuProvider;
        mKey = generateWsuWifiEntryKey(wsuProvider);
    }

    static String generateWsuWifiEntryKey(WsuProvider wsuProvider) {
        Preconditions.checkNotNull(wsuProvider, "Cannot create key with null WsuProvider!");
        return KEY_PREFIX + wsuProvider.getWsuIdentity();
    }

    @Override
    public String getKey() {
        return mKey;
    }

    @Override
    public String getTitle() {
        return mWsuProvider.wsuProviderName;
    }

    void notifyProvisionStatusChanged(int provisionStatus) {
        if (mProvisionStatus != provisionStatus) {
            mProvisionStatus = provisionStatus;
            notifyOnUpdated();
        }
    }

    @Override
    public String getSummary() {
        return getSummary(true /* concise */);
    }

    @Override
    public String getSummary(boolean concise) {
        switch (mProvisionStatus) {
            case NetworkGroupSubscription.PROVISION_STATUS_NOT_PROVISIONED:
            case 4: // ??? Status not named in the APK; shown as not provisioned.
                return mContext.getResources()
                        .getString(R.string.wifitrackerlib_wsu_entry_summary_not_provisioned);
            case NetworkGroupSubscription.PROVISION_STATUS_PROVISIONING:
                return mContext.getResources()
                        .getString(R.string.wifitrackerlib_wsu_entry_summary_provisioning);
            case NetworkGroupSubscription.PROVISION_STATUS_PROVISION_ERROR:
                return mContext.getResources()
                        .getString(R.string.wifitrackerlib_wsu_entry_summary_provision_error);
            default:
                String summary =
                        mContext.getResources()
                                .getString(
                                        R.string.wifitrackerlib_wsu_entry_summary_not_provisioned);
                Log.e(TAG, "unhandled provision status: " + mProvisionStatus);
                return summary;
        }
    }

    @Override
    public String getHelpUriString() {
        if (TextUtils.isEmpty(mWsuProvider.helpUriString)) {
            return null;
        }
        return mWsuProvider.helpUriString;
    }

    @Override
    public String getSsid() {
        return "";
    }

    @Override
    public boolean canConnect() {
        return getLevel() != WIFI_LEVEL_UNREACHABLE
                && getConnectedState() == CONNECTED_STATE_DISCONNECTED;
    }

    @Override
    public void connect(ConnectCallback callback) {
        if (mSignupAction != null) {
            mSignupAction.onExecute();
        }
    }

    void setSignupAction(WsuManager.WsuSignupAction signupAction) {
        mSignupAction = signupAction;
    }

    @Override
    public boolean canDisconnect() {
        return false;
    }

    @Override
    public void disconnect(DisconnectCallback callback) {
        throw new IllegalStateException("This shouldn't be called.");
    }

    @Override
    public boolean canForget() {
        return false;
    }

    @Override
    public void forget(ForgetCallback callback) {
        throw new IllegalStateException("This shouldn't be called.");
    }

    @Override
    public boolean canSignIn() {
        return false;
    }

    @Override
    public void signIn(SignInCallback callback) {}

    @Override
    public boolean canShare() {
        return false;
    }

    @Override
    public boolean canEasyConnect() {
        return false;
    }

    @Override
    public int getSecurity() {
        return SECURITY_NONE;
    }

    @Override
    public String getSecurityString(boolean concise) {
        return "";
    }

    @Override
    public String getMacAddress() {
        return null;
    }

    @Override
    public boolean isMetered() {
        return false;
    }

    @Override
    public boolean isSaved() {
        return false;
    }

    @Override
    public boolean isSuggestion() {
        return false;
    }

    @Override
    public boolean isSubscription() {
        return false;
    }

    @Override
    public WifiConfiguration getWifiConfiguration() {
        return null;
    }

    @Override
    public boolean canSetMeteredChoice() {
        return false;
    }

    @Override
    public int getMeteredChoice() {
        return METERED_CHOICE_AUTO;
    }

    @Override
    public void setMeteredChoice(int meteredChoice) {}

    @Override
    public boolean canSetPrivacy() {
        return false;
    }

    @Override
    public int getPrivacy() {
        return PRIVACY_UNKNOWN;
    }

    @Override
    public void setPrivacy(int privacy) {}

    @Override
    public boolean isAutoJoinEnabled() {
        return false;
    }

    @Override
    public boolean canSetAutoJoinEnabled() {
        return false;
    }

    @Override
    public void setAutoJoinEnabled(boolean enabled) {}

    @Override
    public boolean isExpired() {
        return false;
    }

    void updateScanResultInfo(List<ScanResult> scanResults) {
        if (scanResults == null) {
            scanResults = new ArrayList<>();
        }
        synchronized (mLock) {
            mCurrentScanResults.clear();
            mCurrentScanResults.addAll(scanResults);
        }
        ScanResult bestScanResult = Utils.getBestScanResultByLevel(scanResults);
        if (getConnectedState() == CONNECTED_STATE_DISCONNECTED) {
            mScanResultLevel =
                    bestScanResult != null
                            ? mWifiManager.calculateSignalLevel(bestScanResult.level)
                            : WIFI_LEVEL_UNREACHABLE;
        }
        notifyOnUpdated();
    }

    @Override
    protected String getScanResultDescription() {
        return "";
    }
}
