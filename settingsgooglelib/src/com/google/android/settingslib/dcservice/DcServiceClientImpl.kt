/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.settingslib.dcservice

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothDevice.METADATA_HARDWARE_VERSION
import android.bluetooth.BluetoothDevice.METADATA_MODEL_NAME
import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import com.android.settingslib.bluetooth.LocalBluetoothManager
import com.android.settingslib.bluetooth.LocalBluetoothProfileManager
import java.nio.charset.StandardCharsets

class DcServiceClientImpl(
    private val context: Context,
    private val bluetoothManager: LocalBluetoothManager,
) : DcServiceClient {
    private val contentResolver: ContentResolver = context.contentResolver
    private val profileManager: LocalBluetoothProfileManager = bluetoothManager.profileManager

    override fun isHeadTrackingAvailable(device: BluetoothDevice): Boolean {
        Log.i(TAG, "Query head tracking state through DC-Service for ${device.address}")
        val extras =
            Bundle().apply {
                putString(KEY_BLUETOOTH_ADDRESS, device.address)
                putString(KEY_HARDWARE_VERSION, device.getMetadataString(METADATA_HARDWARE_VERSION))
                putBoolean(
                    KEY_IS_LE_AUDIO,
                    profileManager.leAudioProfile?.isEnabled(device) ?: false,
                )
            }
        return try {
            acquireProxyClient().use {
                it.call(METHOD_IS_HEAD_TRACKING_AVAILABLE, null, extras)!!.getBoolean(
                    KEY_HEAD_TRACKING_AVAILABLE
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "isHeadTrackingAvailable: error happens when calling DcService.")
            true
        }
    }

    override fun getInvisibleBluetoothProfiles(device: BluetoothDevice): List<String> {
        Log.i(TAG, "Query invisible BT profiles through DC-Service for ${device.address}")
        val invisibleProfiles = mutableListOf<String>()
        try {
            val leAudioProfile = profileManager.leAudioProfile ?: return invisibleProfiles
            val uiAccessibleProfiles =
                bluetoothManager.cachedDeviceManager?.findDevice(device)?.uiAccessibleProfiles
            if (
                uiAccessibleProfiles != null &&
                    uiAccessibleProfiles.none { it.toString() == leAudioProfile.toString() }
            ) {
                Log.i(
                    TAG,
                    "Device ${device.address} doesn't support LeAudio, skip calling Dc-Service.",
                )
                return invisibleProfiles
            }
            if (leAudioProfile.isEnabled(device)) {
                Log.i(
                    TAG,
                    "Device ${device.address} has already enabled LeAudio, skip calling Dc-Service.",
                )
                return invisibleProfiles
            }
            val extras =
                Bundle().apply {
                    putString(KEY_BLUETOOTH_ADDRESS, device.address)
                    putString(
                        KEY_HARDWARE_VERSION,
                        device.getMetadataString(METADATA_HARDWARE_VERSION),
                    )
                    putString(KEY_MODEL_NAME, device.getMetadataString(METADATA_MODEL_NAME))
                }
            val result =
                acquireProxyClient().use { it.call(METHOD_IS_LE_AUDIO_AVAILABLE, null, extras)!! }
            if (!result.getBoolean(KEY_LE_AUDIO_AVAILABLE)) {
                invisibleProfiles.add(leAudioProfile.toString())
            }
        } catch (e: Exception) {
            Log.w(TAG, "getInvisibleBluetoothProfiles: error happens when calling DcService.")
        }
        return invisibleProfiles
    }

    override fun isClearCallingAvailable(): Boolean {
        Log.i(TAG, "Query Clear Calling availability through DC-Service")
        val extras = Bundle()
        return try {
            val result =
                acquireProxyClient().use {
                    it.call(METHOD_IS_CLEAR_CALLING_AVAILABLE, null, extras)!!
                }
            result.getBoolean(KEY_CLEAR_CALLING_AVAILABLE)
        } catch (e: Exception) {
            Log.w(TAG, "isClearCallingAvailable: error happens when calling DcService.")
            false
        }
    }

    override fun getClearCallingEnableState(): Boolean? {
        Log.i(TAG, "Query Clear Calling state through DC-Service")
        val extras = Bundle()
        return try {
            val result =
                acquireProxyClient().use { it.call(METHOD_GET_CLEAR_CALLING_STATE, null, extras)!! }
            result.getBoolean(KEY_CLEAR_CALLING_ENABLE_STATE)
        } catch (e: Exception) {
            Log.w(TAG, "getClearCallingEnableState: error happens when calling DcService.")
            null
        }
    }

    override fun setClearCallingEnableState(state: Boolean): Boolean? {
        Log.i(TAG, "Set Clear Calling state to $state through DC-Service")
        val extras = Bundle().apply { putBoolean(KEY_CLEAR_CALLING_ENABLE_STATE, state) }
        return try {
            val result =
                acquireProxyClient().use { it.call(METHOD_SET_CLEAR_CALLING_STATE, null, extras)!! }
            result.getBoolean(KEY_CLEAR_CALLING_ENABLE_STATE)
        } catch (e: Exception) {
            Log.w(TAG, "setClearCallingEnableState: error happens when calling DcService.")
            null
        }
    }

    private fun acquireProxyClient() =
        contentResolver.acquireUnstableContentProviderClient(PROXY_AUTHORITY)!!

    private fun BluetoothDevice.getMetadataString(key: Int) =
        String(getMetadata(key) ?: ByteArray(0), StandardCharsets.UTF_8)

    companion object {
        private const val TAG = "DcServiceClientImpl"

        private val PROXY_AUTHORITY: Uri =
            Uri.Builder()
                .scheme("content")
                .authority("com.google.android.settings.intelligence.provider.dcservice")
                .build()

        private const val METHOD_IS_HEAD_TRACKING_AVAILABLE = "method_is_head_tracking_available"
        private const val METHOD_IS_LE_AUDIO_AVAILABLE = "method_is_le_audio_available"
        private const val METHOD_IS_CLEAR_CALLING_AVAILABLE = "method_is_clear_calling_available"
        private const val METHOD_GET_CLEAR_CALLING_STATE = "method_get_clear_calling_state"
        private const val METHOD_SET_CLEAR_CALLING_STATE = "method_set_clear_calling_state"

        private const val KEY_BLUETOOTH_ADDRESS = "bluetooth_address"
        private const val KEY_HARDWARE_VERSION = "hardware_version"
        private const val KEY_MODEL_NAME = "model_name"
        private const val KEY_IS_LE_AUDIO = "is_le_audio"
        private const val KEY_HEAD_TRACKING_AVAILABLE = "head_tracking_available"
        private const val KEY_LE_AUDIO_AVAILABLE = "le_audio_available"
        private const val KEY_CLEAR_CALLING_AVAILABLE = "clear_calling_available"
        private const val KEY_CLEAR_CALLING_ENABLE_STATE = "clear_calling_enable_state"
    }
}
