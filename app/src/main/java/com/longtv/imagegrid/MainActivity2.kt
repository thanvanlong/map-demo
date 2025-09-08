// MainActivity2.kt
package com.longtv.imagegrid

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mapbox.mapboxsdk.camera.CameraUpdateFactory
import com.mapbox.mapboxsdk.geometry.LatLngBounds
import com.mapbox.mapboxsdk.maps.MapView
import com.mapbox.mapboxsdk.maps.Style
import com.mapbox.mapboxsdk.offline.OfflineManager
import com.mapbox.mapboxsdk.offline.OfflineRegion
import com.mapbox.mapboxsdk.offline.OfflineTilePyramidRegionDefinition

//import com.mapbox.mapboxsdk.geometry.LatLng
//import com.mapbox.mapboxsdk.camera.CameraUpdateFactory
//import com.mapbox.mapboxsdk.offline.*

class MainActivity2 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val mapView = findViewById<CustomMapView>(R.id.map_view)
//        mapView.initialize("https://api.maptiler.com/maps/streets/style.json?key=fU3vlMsMn4Jb6dnEIFsx")
        val offlineManager = OfflineManager.getInstance(this)
//
//
//// Lấy danh sách region đã tải
        offlineManager.listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
            override fun onError(error: String) {
                TODO("Not yet implemented")
            }

            override fun onList(offlineRegions: Array<OfflineRegion>?) {
                if (offlineRegions == null || offlineRegions.isEmpty()) {
                    Toast.makeText(this@MainActivity2, "Chưa có offline region nào", Toast.LENGTH_SHORT).show()
                    return
                }

                // Ví dụ: chọn region đầu tiên
                val definition = OfflineTilePyramidRegionDefinition(
                    "https://api.maptiler.com/maps/streets/style.json?key=fU3vlMsMn4Jb6dnEIFsx",   // style có đường phố
                    LatLngBounds.from(16.08, 108.18, 15.88, 107.98),
                    10.0, // min zoom
                    16.0, // max zoom
                    resources.displayMetrics.density
                )
//                val definition = region.definition as OfflineTilePyramidRegionDefinition

                mapView.getMapAsync { map ->
                    map.setStyle(Style.Builder().fromUri(definition.styleURL.orEmpty())) {
                        val bounds = definition.bounds
                        bounds?.let {
                            map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 50))
                        }
                    }
                }
            }

        })

    }
}

