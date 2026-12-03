/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.wsuinterface;

oneway interface ISubscriptionProvisionStatusListener {
    void onStatusChanged(String uniqueIdentifier, int status);
}
