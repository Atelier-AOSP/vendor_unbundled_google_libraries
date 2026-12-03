/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.wsuinterface;

import com.android.wsuinterface.NetworkGroupSubscription;

oneway interface IGetNetworkGroupSubscriptionsCallback {
    void onAvailable(in List<NetworkGroupSubscription> subscriptions);
}
