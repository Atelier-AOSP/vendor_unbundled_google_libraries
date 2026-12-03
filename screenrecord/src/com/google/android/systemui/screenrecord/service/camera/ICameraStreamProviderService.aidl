/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.systemui.screenrecord.service.camera;

import android.view.Surface;
import com.google.android.systemui.screenrecord.service.camera.FeatureSet;
import com.google.android.systemui.screenrecord.service.camera.ICameraStreamCallback;
import com.google.android.systemui.screenrecord.service.camera.StreamConfiguration;
import com.google.android.systemui.screenrecord.service.camera.StreamContext;
import com.google.android.systemui.screenrecord.service.camera.StreamSize;

// Declaration order gives stock's transaction codes 1 to 8.
interface ICameraStreamProviderService {
    void registerCallback(ICameraStreamCallback callback);

    void unregisterCallback();

    FeatureSet getSupportedFeatures();

    StreamConfiguration prepareStream(in StreamContext context);

    void startStream(in Surface surface, in StreamSize size);

    void setBackgroundColor(int color);

    void onTap();

    void stopStream();
}
