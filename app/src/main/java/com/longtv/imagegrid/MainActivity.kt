package com.longtv.imagegrid

import android.os.Bundle

import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionDefinition
import org.maplibre.android.offline.OfflineRegionError
import org.maplibre.android.offline.OfflineRegionStatus
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition

class MainActivity : AppCompatActivity() {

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
            map.setStyle("https://api.maptiler.com/maps/streets/style.json?key=fU3vlMsMn4Jb6dnEIFsx") { style ->
                offlineManager = OfflineManager.getInstance(this)

                // Define region to download
                val bounds = LatLngBounds.Builder()
                    .include(LatLng(37.7749, -122.4194)) // SF NW
                    .include(LatLng(37.7049, -122.3294)) // SF SE
                    .build()

                val definition: OfflineRegionDefinition =
                    OfflineTilePyramidRegionDefinition(
                        style.uri,
                        bounds,
                        10.0, 16.0, // zoom range
                        this.resources.displayMetrics.density
                    )

                val metadata = "{\"regionName\":\"San Francisco\"}".toByteArray()

                offlineManager.createOfflineRegion(definition, metadata,
                    object : OfflineManager.CreateOfflineRegionCallback {
                        override fun onCreate(offlineRegion: OfflineRegion) {
                            offlineRegion.setDownloadState(OfflineRegion.STATE_ACTIVE)
                            Toast.makeText(this@MainActivity, "Downloading region…", Toast.LENGTH_SHORT).show()

                            offlineRegion.setObserver(object : OfflineRegion.OfflineRegionObserver {
                                override fun onStatusChanged(status: OfflineRegionStatus) {
                                    if (status.isComplete) {
                                        Toast.makeText(this@MainActivity, "Download complete!", Toast.LENGTH_SHORT).show()
                                    }
                                }

                                override fun onError(error: OfflineRegionError) {
                                    Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                                }

                                override fun mapboxTileCountLimitExceeded(limit: Long) {
                                    Toast.makeText(this@MainActivity, "Tile limit exceeded: $limit", Toast.LENGTH_SHORT).show()
                                }
                            })
                        }

                        override fun onError(error: String) {
                            Toast.makeText(this@MainActivity, "Error creating region: $error", Toast.LENGTH_SHORT).show()
                        }
                    })
            }
        }
    }

    override fun onStart() { super.onStart(); mapView.onStart() }
    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onPause() { super.onPause(); mapView.onPause() }
    override fun onStop() { super.onStop(); mapView.onStop() }
    override fun onDestroy() { super.onDestroy(); mapView.onDestroy() }
    override fun onLowMemory() { super.onLowMemory(); mapView.onLowMemory() }
}
