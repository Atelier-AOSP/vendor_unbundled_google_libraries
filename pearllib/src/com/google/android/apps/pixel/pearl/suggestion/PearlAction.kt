/*
 * SPDX-License-Identifier: Apache-2.0
 */

package com.google.android.apps.pixel.pearl.suggestion

import android.app.PendingIntent
import android.graphics.Bitmap
import android.os.Parcel
import android.os.Parcelable

data class PearlAction(
    val icon: Bitmap,
    val label: String,
    val description: String,
    val action: PendingIntent,
    val tint: Boolean,
) : Parcelable {
    override fun describeContents() = 0

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeParcelable(icon, flags)
        dest.writeString(label)
        dest.writeString(description)
        dest.writeParcelable(action, flags)
        dest.writeInt(if (tint) 1 else -1)
    }

    companion object CREATOR : Parcelable.Creator<PearlAction> {
        override fun createFromParcel(parcel: Parcel): PearlAction {
            val icon =
                requireNotNull(
                    parcel.readParcelable(Bitmap::class.java.classLoader, Bitmap::class.java)
                )
            val label = parcel.readString() ?: ""
            val description = parcel.readString() ?: ""
            val action =
                requireNotNull(
                    parcel.readParcelable(
                        PendingIntent::class.java.classLoader,
                        PendingIntent::class.java,
                    )
                )
            // Older senders don't write the tint flag.
            val tint = if (parcel.dataAvail() > 0) parcel.readInt() != -1 else true
            return PearlAction(icon, label, description, action, tint)
        }

        override fun newArray(size: Int) = arrayOfNulls<PearlAction>(size)
    }
}
