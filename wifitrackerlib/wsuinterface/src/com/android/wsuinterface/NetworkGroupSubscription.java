/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.wsuinterface;

import android.app.PendingIntent;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiNetworkSuggestion;
import android.net.wifi.hotspot2.PasspointConfiguration;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

/** A group of networks a WSU service can provision a subscription for. */
public final class NetworkGroupSubscription implements Parcelable {
    // The provision status names are reconstructed (javac inlined them); they follow the
    // wifitrackerlib_wsu_entry_summary_* strings each status shows.
    public static final int PROVISION_STATUS_NOT_PROVISIONED = 0;
    public static final int PROVISION_STATUS_PROVISIONING = 1;
    public static final int PROVISION_STATUS_PROVISIONED = 2;
    public static final int PROVISION_STATUS_PROVISION_ERROR = 3;

    /** Written by senders that predate the sign-up and manage subscription actions. */
    public static final int API_VERSION_LEGACY = -1;

    /** First version that carries the sign-up and manage subscription actions. */
    public static final int API_VERSION_ACTIONS = 2;

    public static final Creator<NetworkGroupSubscription> CREATOR =
            new Creator<NetworkGroupSubscription>() {
                @Override
                public NetworkGroupSubscription createFromParcel(Parcel in) {
                    String uniqueIdentifier = in.readString();
                    String subscriptionAuthenticator = in.readString();
                    String subscriptionProviderName = in.readString();
                    String helpUriString = in.readString();
                    int provisionStatus = in.readInt();
                    List<PasspointConfiguration> passpointConfigurations = new ArrayList<>();
                    in.readParcelableList(
                            passpointConfigurations, PasspointConfiguration.class.getClassLoader());
                    List<WifiConfiguration> wifiConfigurations = new ArrayList<>();
                    in.readParcelableList(
                            wifiConfigurations, WifiConfiguration.class.getClassLoader());
                    List<WifiNetworkSuggestion> matchingSuggestions = new ArrayList<>();
                    in.readParcelableList(
                            matchingSuggestions, WifiNetworkSuggestion.class.getClassLoader());

                    int apiVersion = API_VERSION_LEGACY;
                    PendingIntent signUpAction = null;
                    PendingIntent manageSubscriptionAction = null;
                    if (in.dataAvail() > 0) {
                        apiVersion = in.readInt();
                        signUpAction = in.readParcelable(PendingIntent.class.getClassLoader());
                        manageSubscriptionAction =
                                in.readParcelable(PendingIntent.class.getClassLoader());
                    }

                    NetworkGroupSubscription subscription =
                            new NetworkGroupSubscription(
                                    uniqueIdentifier,
                                    subscriptionAuthenticator,
                                    subscriptionProviderName,
                                    helpUriString,
                                    matchingSuggestions,
                                    signUpAction,
                                    manageSubscriptionAction);
                    subscription.setProvisionStatus(provisionStatus);
                    subscription.updateProvisionedWifiConfigurations(wifiConfigurations);
                    subscription.updateProvisionedPasspointConfigurations(passpointConfigurations);
                    subscription.mApiVersion = apiVersion;
                    return subscription;
                }

                @Override
                public NetworkGroupSubscription[] newArray(int size) {
                    return new NetworkGroupSubscription[size];
                }
            };

    public final String uniqueIdentifier;
    public final String subscriptionAuthenticator;
    public final String subscriptionProviderName;
    public final String helpUriString;
    public final List<WifiNetworkSuggestion> matchingSuggestions;

    private List<PasspointConfiguration> mProvisionedPasspointConfigurations = new ArrayList<>();
    private List<WifiConfiguration> mProvisionedWifiConfigurations = new ArrayList<>();
    private int mProvisionStatus = PROVISION_STATUS_NOT_PROVISIONED;
    private int mApiVersion = API_VERSION_ACTIONS;
    private PendingIntent mSignUpAction;
    private PendingIntent mManageSubscriptionAction;

    private NetworkGroupSubscription(
            String uniqueIdentifier,
            String subscriptionAuthenticator,
            String subscriptionProviderName,
            String helpUriString,
            List<WifiNetworkSuggestion> matchingSuggestions,
            PendingIntent signUpAction,
            PendingIntent manageSubscriptionAction) {
        this.uniqueIdentifier = uniqueIdentifier;
        this.subscriptionAuthenticator = subscriptionAuthenticator;
        this.subscriptionProviderName = subscriptionProviderName;
        this.helpUriString = helpUriString;
        this.matchingSuggestions = matchingSuggestions;
        mSignUpAction = signUpAction;
        mManageSubscriptionAction = manageSubscriptionAction;
    }

    public int getApiVersion() {
        return mApiVersion;
    }

    public PendingIntent getSignUpAction() {
        return mSignUpAction;
    }

    public PendingIntent getManageSubscriptionAction() {
        return mManageSubscriptionAction;
    }

    public void updateProvisionedWifiConfigurations(List<WifiConfiguration> configurations) {
        mProvisionedWifiConfigurations = configurations;
    }

    public void updateProvisionedPasspointConfigurations(
            List<PasspointConfiguration> configurations) {
        mProvisionedPasspointConfigurations = configurations;
    }

    public void setProvisionStatus(int provisionStatus) {
        mProvisionStatus = provisionStatus;
    }

    public int getProvisionStatus() {
        return mProvisionStatus;
    }

    public List<WifiConfiguration> getProvisionedWifiConfigurations() {
        return mProvisionedWifiConfigurations;
    }

    public List<PasspointConfiguration> getProvisionedPasspoints() {
        return mProvisionedPasspointConfigurations;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof NetworkGroupSubscription other) {
            return TextUtils.equals(uniqueIdentifier, other.uniqueIdentifier);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return uniqueIdentifier.hashCode();
    }

    @Override
    public String toString() {
        return "WSU - Service Identifier: "
                + uniqueIdentifier
                + "Account Authenticator: "
                + subscriptionAuthenticator
                + "Service Provider: "
                + subscriptionProviderName;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(uniqueIdentifier);
        dest.writeString(subscriptionAuthenticator);
        dest.writeString(subscriptionProviderName);
        dest.writeString(helpUriString);
        dest.writeInt(mProvisionStatus);
        dest.writeParcelableList(mProvisionedPasspointConfigurations, flags);
        dest.writeParcelableList(mProvisionedWifiConfigurations, flags);
        dest.writeParcelableList(matchingSuggestions, flags);
        dest.writeInt(mApiVersion);
        dest.writeParcelable(mSignUpAction, flags);
        dest.writeParcelable(mManageSubscriptionAction, flags);
    }
}
