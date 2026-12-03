/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.systemui.screenrecord.service.camera

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Region
import android.os.IBinder
import android.os.UserHandle
import android.util.Log
import android.view.Surface
import com.google.android.systemui.screenrecord.service.camera.ScreenRecordCameraManager.BackgroundColorAvailabilityChangedListener
import com.google.android.systemui.screenrecord.service.camera.ScreenRecordCameraManager.ErrorListener
import com.google.android.systemui.screenrecord.service.camera.ScreenRecordCameraManager.ServiceConnectedListener
import com.google.android.systemui.screenrecord.service.camera.ScreenRecordCameraManager.StreamStateListener
import com.google.android.systemui.screenrecord.service.camera.ScreenRecordCameraManager.SubjectRegionListener
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Binds the Pixel Camera stream provider service as [userHandle] and relays its callbacks.
 *
 * SystemUI constructs this with the application context, the selected user at that time, the
 * application scope and the background coroutine context.
 */
class ScreenRecordCameraManagerImpl(
    private val context: Context,
    private val userHandle: UserHandle,
    private val scope: CoroutineScope,
    private val backgroundContext: CoroutineContext,
) : ScreenRecordCameraManager {
    private val lock = Any()
    private val streamStateListenersLock = Any()
    private val streamStateListeners = mutableListOf<StreamStateListener>()
    private val errorListenersLock = Any()
    private val errorListeners = mutableListOf<ErrorListener>()
    // As in stock, the lists below are their own locks.
    private val serviceConnectedListeners = mutableListOf<ServiceConnectedListener>()
    private val subjectRegionListeners = mutableListOf<SubjectRegionListener>()
    private val backgroundColorAvailabilityChangedListeners =
        mutableListOf<BackgroundColorAvailabilityChangedListener>()

    private var cameraService: ICameraStreamProviderService? = null
    private var serviceConnection: ServiceConnection? = null

    override var currentStreamState = ICameraStreamCallback.STREAM_STATE_STOPPED
        private set

    override val isConnected: Boolean
        get() = cameraService != null

    private val callback =
        object : ICameraStreamCallback.Stub() {
            override fun onStreamStateChanged(state: Int) {
                currentStreamState = state
                synchronized(streamStateListenersLock) {
                    streamStateListeners.forEach { it.onStreamStateChanged(state) }
                }
            }

            override fun onError(error: Int) {
                synchronized(errorListenersLock) { errorListeners.forEach { it.onError(error) } }
            }

            override fun onServiceStopped() {
                synchronized(lock) { handleServiceDeath() }
            }

            override fun onSubjectRegionChanged(region: Region?) {
                synchronized(subjectRegionListeners) {
                    subjectRegionListeners.forEach { it.onSubjectRegionChanged(region) }
                }
            }

            override fun onBackgroundColorAvailabilityChanged(available: Boolean) {
                synchronized(backgroundColorAvailabilityChangedListeners) {
                    backgroundColorAvailabilityChangedListeners.forEach {
                        it.onBackgroundColorAvailabilityChanged(available)
                    }
                }
            }
        }

    override fun connect() {
        synchronized(lock) {
            if (serviceConnection != null) {
                Log.d(TAG, "ScreenRecordCameraService already connecting or connected")
                return
            }
            val newServiceConnection =
                object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                        synchronized(lock) {
                            cameraService = ICameraStreamProviderService.Stub.asInterface(service)
                            try {
                                cameraService?.registerCallback(callback)
                            } catch (e: Exception) {
                                Log.e(TAG, "Failed to register callback", e)
                                notifyErrorListeners(ERROR_CONNECTION)
                                disconnect()
                            }
                            notifyServiceConnectedListeners()
                            Log.d(TAG, "ScreenRecordCameraService is connected")
                        }
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        synchronized(lock) { handleServiceDeath() }
                    }

                    override fun onBindingDied(name: ComponentName?) {
                        synchronized(lock) { handleServiceDeath() }
                    }
                }
            serviceConnection = newServiceConnection
            val component = requireNotNull(ComponentName.unflattenFromString(SERVICE_COMPONENT))
            val intent = Intent().setComponent(component).setPackage(component.packageName)
            try {
                if (
                    !context.bindServiceAsUser(
                        intent,
                        newServiceConnection,
                        Context.BIND_AUTO_CREATE,
                        userHandle,
                    )
                ) {
                    Log.e(TAG, "Fail to bind ScreenRecordCameraService", null)
                    notifyErrorListeners(ERROR_CONNECTION)
                    serviceConnection = null
                }
            } catch (e: SecurityException) {
                Log.e(TAG, "Fail to bind ScreenRecordCameraService", e)
                notifyErrorListeners(ERROR_CONNECTION)
                serviceConnection = null
            }
        }
    }

    override fun disconnect() {
        synchronized(lock) {
            serviceConnection?.let {
                try {
                    cameraService?.unregisterCallback()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to unregister callback", e)
                }
                context.unbindService(it)
            }
            serviceConnection = null
            handleServiceDeath()
        }
    }

    override suspend fun getSupportedFeatures(): FeatureSet? =
        withContext(backgroundContext) {
            synchronized(lock) {
                try {
                    cameraService?.supportedFeatures
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to get supported features", e)
                    null
                }
            }
        }

    override suspend fun prepareStream(context: StreamContext): StreamConfiguration? =
        withContext(backgroundContext) {
            synchronized(lock) {
                try {
                    cameraService?.prepareStream(context)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to prepare stream", e)
                    null
                }
            }
        }

    override suspend fun startStream(surface: Surface, size: StreamSize) {
        withContext(backgroundContext) {
            synchronized(lock) {
                try {
                    cameraService?.startStream(surface, size)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to start stream", e)
                    notifyErrorListeners(ERROR_START_STREAM)
                }
            }
        }
    }

    override suspend fun stopStream() {
        withContext(backgroundContext) {
            synchronized(lock) {
                try {
                    cameraService?.stopStream()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to stop stream", e)
                    notifyErrorListeners(ERROR_STOP_STREAM)
                }
            }
        }
    }

    override suspend fun setBackgroundColor(color: Int) {
        withContext(backgroundContext) {
            synchronized(lock) {
                try {
                    cameraService?.setBackgroundColor(color)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to set background color", e)
                    notifyErrorListeners(ERROR_SET_BACKGROUND_COLOR)
                }
            }
        }
    }

    override suspend fun onTap() {
        withContext(backgroundContext) {
            synchronized(lock) {
                try {
                    cameraService?.onTap()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to handle tap", e)
                    notifyErrorListeners(ERROR_TAP)
                }
            }
        }
    }

    override fun addStreamStateListener(listener: StreamStateListener) {
        synchronized(streamStateListenersLock) { streamStateListeners.add(listener) }
    }

    override fun removeStreamStateListener(listener: StreamStateListener) {
        synchronized(streamStateListenersLock) { streamStateListeners.remove(listener) }
    }

    override fun addErrorListener(listener: ErrorListener) {
        synchronized(errorListenersLock) { errorListeners.add(listener) }
    }

    override fun removeErrorListener(listener: ErrorListener) {
        synchronized(errorListenersLock) { errorListeners.remove(listener) }
    }

    override fun addServiceConnectedListener(listener: ServiceConnectedListener) {
        synchronized(serviceConnectedListeners) { serviceConnectedListeners.add(listener) }
    }

    override fun removeServiceConnectedListener(listener: ServiceConnectedListener) {
        synchronized(serviceConnectedListeners) { serviceConnectedListeners.remove(listener) }
    }

    override fun addSubjectRegionListener(listener: SubjectRegionListener) {
        synchronized(subjectRegionListeners) { subjectRegionListeners.add(listener) }
    }

    override fun removeSubjectRegionListener(listener: SubjectRegionListener) {
        synchronized(subjectRegionListeners) { subjectRegionListeners.remove(listener) }
    }

    override fun addBackgroundColorAvailabilityChangedListener(
        listener: BackgroundColorAvailabilityChangedListener
    ) {
        synchronized(backgroundColorAvailabilityChangedListeners) {
            backgroundColorAvailabilityChangedListeners.add(listener)
        }
    }

    override fun removeBackgroundColorAvailabilityChangedListener(
        listener: BackgroundColorAvailabilityChangedListener
    ) {
        synchronized(backgroundColorAvailabilityChangedListeners) {
            backgroundColorAvailabilityChangedListeners.remove(listener)
        }
    }

    /** Called with [lock] held. */
    private fun handleServiceDeath() {
        cameraService = null
        notifyServiceConnectedListeners()
        currentStreamState = ICameraStreamCallback.STREAM_STATE_STOPPED
        synchronized(streamStateListenersLock) {
            streamStateListeners.forEach { it.onStreamStateChanged(currentStreamState) }
        }
    }

    private fun notifyServiceConnectedListeners() {
        synchronized(serviceConnectedListeners) {
            serviceConnectedListeners.forEach { it.onServiceConnectedChanged(isConnected) }
        }
    }

    private fun notifyErrorListeners(error: Int) {
        scope.launch {
            synchronized(errorListenersLock) { errorListeners.forEach { it.onError(error) } }
        }
    }

    companion object {
        private const val TAG = "ScreenRecordCameraManager"

        private const val SERVICE_COMPONENT =
            "com.google.android.apps.camera.services/" +
                "com.google.android.apps.camera.services.streamprovider.service.StreamProviderService"

        // Client-side error codes; the names are reconstructed.
        const val ERROR_CONNECTION = 10001
        const val ERROR_START_STREAM = 10002
        const val ERROR_STOP_STREAM = 10003
        const val ERROR_SET_BACKGROUND_COLOR = 10004
        const val ERROR_TAP = 10005
    }
}
