package com.longtv.imagegrid

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition

class MainActivity2 : AppCompatActivity() {
    private lateinit var mapView: MapView
    private lateinit var mapLibreMap: MapLibreMap
    private lateinit var offlineManager: OfflineManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mapView = MapView(this)
        setContentView(mapView)
        mapView.onCreate(savedInstanceState)

        mapView.getMapAsync { map ->
            mapLibreMap = map
            offlineManager = OfflineManager.getInstance(this)

            // List all downloaded regions
            offlineManager.listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
                override fun onList(offlineRegions: Array<OfflineRegion>?) {
                    if (offlineRegions?.isNullOrEmpty() == true) {
                        Toast.makeText(this@MainActivity2, "No offline regions found", Toast.LENGTH_SHORT).show()
                        return
                    }

                    // Pick the first region for demo
                    val offlineRegion = offlineRegions[0]

                    // Get metadata (we stored name in JSON during download)
                    val metadata = offlineRegion.metadata
                    val regionName = metadata?.toString(Charsets.UTF_8) ?: "Unnamed region"

                    Toast.makeText(this@MainActivity2, "Loading $regionName", Toast.LENGTH_SHORT).show()

                    // Load style from region definition
                    val definition = offlineRegion.definition
                    val styleUrl = definition.styleURL

                    mapLibreMap.setStyle(styleUrl) { style ->
                        // Zoom to region bounds
                        if (definition is OfflineTilePyramidRegionDefinition) {
                            val bounds = definition.bounds
                            val center = bounds?.center
                            mapLibreMap.cameraPosition = CameraPosition.Builder()
                                .target(center)
                                .zoom(definition.minZoom)
                                .build()
                        }
                    }
                }

                override fun onError(error: String) {
                    Toast.makeText(this@MainActivity2, "Error: $error", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    override fun onStart() { super.onStart(); mapView.onStart() }
    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onPause() { super.onPause(); mapView.onPause() }
    override fun onStop() { super.onStop(); mapView.onStop() }
    override fun onDestroy() { super.onDestroy(); mapView.onDestroy() }
    override fun onLowMemory() { super.onLowMemory(); mapView.onLowMemory() }
}
