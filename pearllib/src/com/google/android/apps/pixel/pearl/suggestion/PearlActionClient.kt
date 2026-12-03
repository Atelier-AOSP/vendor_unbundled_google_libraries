/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.pixel.pearl.suggestion

import android.app.assist.AssistContent
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri

// Stock lists a PearlActionClientKt facade (R8 removed it); the shared log tag is the only
// top-level declaration the code implies.
internal const val TAG = "PearlActionClient"

interface PearlActionClient {
    enum class AvailabilityStatus {
        UNAVAILABLE,
        AVAILABLE_FULL,
        AVAILABLE_BACKEND_ONLY,
    }

    fun getAvailabilityStatus(): AvailabilityStatus

    suspend fun connect()

    suspend fun disconnect()

    suspend fun saveScreenshotAndProvideActions(
        screenshot: Bitmap,
        topComponent: ComponentName?,
        assistContent: AssistContent?,
        source: Int,
        taskId: Int,
        onSaved: (Long) -> Unit,
        onNewActions: (List<PearlAction>) -> Unit,
    )

    // ??? The names below are not in the APK: SystemUIGoogle inlines every call to them.
    fun onScreenshotUriReady(containerId: Long, uri: Uri)

    fun getReminderButtonAppearance(): Pair<Drawable?, String>

    fun createAddReminderIntent(containerId: Long): Intent

    fun createScreenshotPreviewIntent(uri: Uri, containerId: Long): Intent
}
