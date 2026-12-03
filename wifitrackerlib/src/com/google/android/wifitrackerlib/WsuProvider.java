/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.wifitrackerlib;

import android.text.TextUtils;

import java.util.Objects;

/** A network group offered by one WSU service package. */
public class WsuProvider {
    public final String servicePackageName;
    public final String networkGroupIdentity;
    public final String wsuProviderName;
    public final String helpUriString;

    WsuProvider(
            String servicePackageName,
            String networkGroupIdentity,
            String wsuProviderName,
            String helpUriString) {
        this.wsuProviderName = wsuProviderName;
        this.servicePackageName = servicePackageName;
        this.networkGroupIdentity = networkGroupIdentity;
        this.helpUriString = helpUriString;
    }

    String getWsuIdentity() {
        return servicePackageName + "," + networkGroupIdentity;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof WsuProvider other)) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        return TextUtils.equals(servicePackageName, other.servicePackageName)
                && TextUtils.equals(networkGroupIdentity, other.networkGroupIdentity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(servicePackageName, networkGroupIdentity);
    }

    @Override
    public String toString() {
        return servicePackageName + ":" + networkGroupIdentity + ":" + wsuProviderName;
    }
}
