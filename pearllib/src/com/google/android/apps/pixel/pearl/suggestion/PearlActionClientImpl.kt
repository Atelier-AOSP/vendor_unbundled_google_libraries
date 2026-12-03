/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.pixel.pearl.suggestion

import android.app.assist.AssistContent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.IBinder
import android.os.UserHandle
import android.provider.Settings
import android.util.Log
import com.google.android.apps.pixel.pearl.R
import com.google.android.apps.pixel.pearl.suggestion.PearlActionClient.AvailabilityStatus
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class PearlActionClientImpl(private val context: Context, private val userHandle: UserHandle) :
    PearlActionClient {
    private val mutex = Mutex()
    private val scope = CoroutineScope(Dispatchers.Main)
    private var actionService: IPearlActionService? = null
    private var serviceConnection: ServiceConnection? = null

    override fun getAvailabilityStatus(): AvailabilityStatus {
        return try {
            val contentResolver = context.createContextAsUser(userHandle, 0).contentResolver
            if (Settings.Secure.getInt(contentResolver, PEARL_ENABLED) == 0) {
                return AvailabilityStatus.UNAVAILABLE
            }
            val pearlPackage = context.getString(R.string.config_pearl_package)
            if (pearlPackage.isBlank()) {
                return AvailabilityStatus.UNAVAILABLE
            }
            try {
                val appInfo =
                    context.packageManager.getApplicationInfoAsUser(
                        pearlPackage,
                        PackageManager.GET_META_DATA,
                        userHandle,
                    )
                if (appInfo.enabled) AvailabilityStatus.AVAILABLE_FULL
                else AvailabilityStatus.UNAVAILABLE
            } catch (e: PackageManager.NameNotFoundException) {
                AvailabilityStatus.UNAVAILABLE
            }
        } catch (e: Settings.SettingNotFoundException) {
            AvailabilityStatus.UNAVAILABLE
        }
    }

    override suspend fun connect() {
        if (actionService != null) {
            Log.d(TAG, "PearlActionService already connected")
            return
        }
        val serviceComponent = context.getString(R.string.config_action_service)
        if (serviceComponent.isBlank()) {
            Log.e(TAG, "Action service component name is blank")
            return
        }
        mutex.withLock {
            suspendCoroutine { continuation ->
                var resumed = false
                serviceConnection =
                    object : ServiceConnection {
                        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                            actionService = IPearlActionService.Stub.asInterface(service)
                            Log.d(TAG, "PearlActionService is connected")
                            if (!resumed) {
                                resumed = true
                                continuation.resume(Unit)
                            }
                        }

                        override fun onServiceDisconnected(name: ComponentName?) {
                            actionService = null
                        }

                        override fun onBindingDied(name: ComponentName?) {
                            actionService = null
                        }
                    }
                val intent =
                    Intent().apply {
                        component = ComponentName.unflattenFromString(serviceComponent)
                    }
                if (
                    !context.bindServiceAsUser(
                        intent,
                        requireNotNull(serviceConnection),
                        Context.BIND_AUTO_CREATE,
                        userHandle,
                    )
                ) {
                    Log.e(TAG, "Fail to bind PearlActionService")
                    if (!resumed) {
                        resumed = true
                        continuation.resume(Unit)
                    }
                }
            }
        }
        scope.launch {
            delay(AUTO_DISCONNECT_TIMEOUT_MS)
            Log.d(TAG, "Auto disconnect service after timeout")
            disconnect()
        }
    }

    override suspend fun disconnect() {
        mutex.withLock {
            serviceConnection?.let {
                try {
                    context.unbindService(it)
                } catch (e: IllegalArgumentException) {
                    Log.w(TAG, "Service not registered: $e")
                }
                serviceConnection = null
                actionService = null
            }
        }
    }

    override suspend fun saveScreenshotAndProvideActions(
        screenshot: Bitmap,
        topComponent: ComponentName?,
        assistContent: AssistContent?,
        source: Int,
        taskId: Int,
        onSaved: (Long) -> Unit,
        onNewActions: (List<PearlAction>) -> Unit,
    ) {
        mutex.withLock {
            actionService?.saveScreenshotAndProvideActions(
                screenshot,
                topComponent,
                assistContent,
                source,
                taskId,
                object : IStatusUpdatedCallback.Stub() {
                    override fun onUpdated(containerId: Long) {
                        Log.d(TAG, "Result received: $containerId")
                        onSaved(containerId)
                    }
                },
                object : IActionsStreamingCallback.Stub() {
                    override fun onNewActions(actions: List<PearlAction>) {
                        Log.d(TAG, "Actions received: $actions")
                        onNewActions(actions)
                    }
                },
            )
        }
    }

    override fun onScreenshotUriReady(containerId: Long, uri: Uri) {
        actionService?.onScreenshotUriReady(containerId, uri)
    }

    override fun getReminderButtonAppearance(): Pair<Drawable?, String> =
        Pair(
            context.getDrawable(R.drawable.notification_24),
            context.getString(R.string.reminder_description),
        )

    override fun createAddReminderIntent(containerId: Long): Intent {
        val pearlPackage = context.getString(R.string.config_pearl_package)
        if (pearlPackage.isBlank()) {
            Log.e(TAG, "Pearl package name is blank")
            return Intent()
        }
        return Intent().apply {
            action = ACTION_ADD_REMINDER
            setPackage(pearlPackage)
            putExtra(EXTRA_CONTAINER_ID, containerId)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    override fun createScreenshotPreviewIntent(uri: Uri, containerId: Long): Intent {
        val pearlPackage = context.getString(R.string.config_pearl_package)
        if (pearlPackage.isBlank()) {
            Log.e(TAG, "Pearl package name is blank")
            return Intent()
        }
        return Intent().apply {
            action = ACTION_SCREENSHOT_PREVIEW
            setPackage(pearlPackage)
            data = uri
            putExtra(EXTRA_CONTAINER_ID, containerId)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
    }

    private companion object {
        const val PEARL_ENABLED = "pearl_enabled"
        const val ACTION_ADD_REMINDER = "com.google.android.apps.pixel.pearl.ACTION_ADD_REMINDER"
        const val ACTION_SCREENSHOT_PREVIEW =
            "com.google.android.apps.pixel.pearl.ACTION_SCREENSHOT_PREVIEW"
        const val EXTRA_CONTAINER_ID = "container_id"
        const val AUTO_DISCONNECT_TIMEOUT_MS = 10_000L
    }
}
