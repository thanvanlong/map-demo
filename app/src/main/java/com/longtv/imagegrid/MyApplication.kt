package com.longtv.imagegrid

import android.app.Application
import org.maplibre.android.MapLibre

//import com.mapbox.mapboxsdk.Mapbox

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
//        Mapbox.getInstance(this)
        MapLibre.getInstance(this)
    }
}