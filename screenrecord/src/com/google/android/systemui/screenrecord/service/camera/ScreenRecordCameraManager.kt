/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.systemui.screenrecord.service.camera

import android.graphics.Region
import android.view.Surface

/**
 * Connection to the camera stream provider service for the screen recorder's camera overlay.
 *
 * R8 merged this interface and the listener interfaces into their single implementations, so their
 * names and members are reconstructed from ScreenRecordCameraManagerImpl and its callers.
 */
interface ScreenRecordCameraManager {
    fun interface StreamStateListener {
        fun onStreamStateChanged(state: Int)
    }

    fun interface ErrorListener {
        fun onError(error: Int)
    }

    fun interface ServiceConnectedListener {
        fun onServiceConnectedChanged(connected: Boolean)
    }

    fun interface SubjectRegionListener {
        fun onSubjectRegionChanged(region: Region?)
    }

    fun interface BackgroundColorAvailabilityChangedListener {
        fun onBackgroundColorAvailabilityChanged(available: Boolean)
    }

    /** One of the [ICameraStreamCallback] STREAM_STATE_* values. */
    val currentStreamState: Int

    val isConnected: Boolean

    fun connect()

    fun disconnect()

    suspend fun getSupportedFeatures(): FeatureSet?

    suspend fun prepareStream(context: StreamContext): StreamConfiguration?

    suspend fun startStream(surface: Surface, size: StreamSize)

    suspend fun stopStream()

    suspend fun setBackgroundColor(color: Int)

    suspend fun onTap()

    fun addStreamStateListener(listener: StreamStateListener)

    fun removeStreamStateListener(listener: StreamStateListener)

    fun addErrorListener(listener: ErrorListener)

    fun removeErrorListener(listener: ErrorListener)

    fun addServiceConnectedListener(listener: ServiceConnectedListener)

    fun removeServiceConnectedListener(listener: ServiceConnectedListener)

    fun addSubjectRegionListener(listener: SubjectRegionListener)

    fun removeSubjectRegionListener(listener: SubjectRegionListener)

    fun addBackgroundColorAvailabilityChangedListener(
        listener: BackgroundColorAvailabilityChangedListener
    )

    fun removeBackgroundColorAvailabilityChangedListener(
        listener: BackgroundColorAvailabilityChangedListener
    )
}
