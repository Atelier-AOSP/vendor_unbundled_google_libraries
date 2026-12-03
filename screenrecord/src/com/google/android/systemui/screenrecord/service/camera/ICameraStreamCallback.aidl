/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.systemui.screenrecord.service.camera;

import android.graphics.Region;

// Only onStreamStateChanged keeps its name in the APK; the other method names follow the
// SystemUI listener lists each one feeds. The constant names follow SystemUI's CameraState.
oneway interface ICameraStreamCallback {
    const int STREAM_STATE_STARTING = 0;
    const int STREAM_STATE_STARTED = 1;
    const int STREAM_STATE_STOPPING = 2;
    const int STREAM_STATE_STOPPED = 3;
    const int STREAM_STATE_UNAVAILABLE = 4;

    void onStreamStateChanged(int state);

    void onError(int error);

    // ??? Name unknown; SystemUI treats it like the service dying.
    void onServiceStopped();

    void onSubjectRegionChanged(in Region region);

    void onBackgroundColorAvailabilityChanged(boolean available);
}
