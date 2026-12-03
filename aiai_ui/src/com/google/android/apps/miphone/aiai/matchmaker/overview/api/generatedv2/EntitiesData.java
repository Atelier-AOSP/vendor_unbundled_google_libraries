/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2;

import android.app.PendingIntent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.Entities;
import com.google.android.apps.miphone.aiai.matchmaker.overview.api.generatedv2.SuggestParcelables.ExtrasInfo;

import java.util.HashMap;
import java.util.Map;

/**
 * Classification result from Android System Intelligence: the entities as a Bundle, followed by the
 * action icons and intents keyed by action id when {@link ExtrasInfo} says they are present.
 */
public class EntitiesData implements Parcelable {
    public static final Parcelable.Creator<EntitiesData> CREATOR =
            new Parcelable.Creator<EntitiesData>() {
                @Override
                public EntitiesData createFromParcel(Parcel parcel) {
                    return read(parcel);
                }

                @Override
                public EntitiesData[] newArray(int size) {
                    return new EntitiesData[size];
                }
            };

    private final Entities entities;
    private final Map<String, Bitmap> bitmapMap;
    private final Map<String, PendingIntent> pendingIntentMap;

    private EntitiesData(
            Entities entities,
            Map<String, Bitmap> bitmapMap,
            Map<String, PendingIntent> pendingIntentMap) {
        this.entities = entities;
        this.bitmapMap = bitmapMap;
        this.pendingIntentMap = pendingIntentMap;
    }

    public static EntitiesData create(Entities entities) {
        return new EntitiesData(entities, new HashMap<>(), new HashMap<>());
    }

    public static EntitiesData create(
            Entities entities,
            Map<String, Bitmap> bitmapMap,
            Map<String, PendingIntent> pendingIntentMap) {
        return new EntitiesData(entities, bitmapMap, pendingIntentMap);
    }

    public static EntitiesData read(Parcel parcel) {
        Entities entities = Entities.create(parcel.readBundle());
        Map<String, Bitmap> bitmapMap = new HashMap<>();
        if (entities.extrasInfo != null && entities.extrasInfo.containsBitmaps) {
            parcel.readMap(bitmapMap, Bitmap.class.getClassLoader());
        }
        Map<String, PendingIntent> pendingIntentMap = new HashMap<>();
        if (entities.extrasInfo != null && entities.extrasInfo.containsPendingIntents) {
            parcel.readMap(pendingIntentMap, PendingIntent.class.getClassLoader());
        }
        return create(entities, bitmapMap, pendingIntentMap);
    }

    public Entities entities() {
        return entities;
    }

    public Bitmap getBitmap(String actionId) {
        return bitmapMap.get(actionId);
    }

    public Map<String, Bitmap> getBitmapMap() {
        return bitmapMap;
    }

    public PendingIntent getPendingIntent(String actionId) {
        return pendingIntentMap.get(actionId);
    }

    public Map<String, PendingIntent> getPendingIntentMap() {
        return pendingIntentMap;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        Bundle bundle = entities.writeToBundle();
        bundle.writeToParcel(parcel, 0);
        if (entities.extrasInfo != null) {
            if (entities.extrasInfo.containsBitmaps) {
                parcel.writeMap(bitmapMap);
            }
            if (entities.extrasInfo.containsPendingIntents) {
                parcel.writeMap(pendingIntentMap);
            }
        }
    }
}
