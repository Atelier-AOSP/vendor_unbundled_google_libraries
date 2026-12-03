/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.settingslib.dcservice

import android.bluetooth.BluetoothDevice

/** Client of the DC-Service proxy provider hosted by Settings Intelligence. */
interface DcServiceClient {
    fun isHeadTrackingAvailable(device: BluetoothDevice): Boolean

    fun getInvisibleBluetoothProfiles(device: BluetoothDevice): List<String>

    // Stock SystemUIGoogle inlines the Clear Calling calls, so their membership in this
    // interface is inferred.
    fun isClearCallingAvailable(): Boolean

    fun getClearCallingEnableState(): Boolean?

    fun setClearCallingEnableState(state: Boolean): Boolean?
}
