/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.wsuinterface;

import com.android.wsuinterface.IGetNetworkGroupSubscriptionsCallback;
import com.android.wsuinterface.ISubscriptionProvisionStatusListener;

// Stock ships stubs from an older AIDL compiler. The platform compiler also calls
// enforceNoDataAvail() on incoming transactions; the wire format is the same.
oneway interface IWsuService {
    void getNetworkGroupSubscriptions(IGetNetworkGroupSubscriptionsCallback callback);

    void registerSubscriptionProvisionStatusListener(
            ISubscriptionProvisionStatusListener listener);

    void unregisterSubscriptionProvisionStatusListener(
            ISubscriptionProvisionStatusListener listener);
}
