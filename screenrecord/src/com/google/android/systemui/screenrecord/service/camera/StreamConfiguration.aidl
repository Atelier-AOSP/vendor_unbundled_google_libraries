/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.systemui.screenrecord.service.camera;

import com.google.android.systemui.screenrecord.service.camera.StreamSize;

parcelable StreamConfiguration {
    StreamSize cameraStreamSize;
    StreamSize outputStreamSize;
}
