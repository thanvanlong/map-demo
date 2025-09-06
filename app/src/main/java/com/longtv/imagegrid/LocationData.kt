package com.longtv.imagegrid

import android.os.Parcelable

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val uncertainty: Double?
)