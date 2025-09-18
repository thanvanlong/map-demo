package com.longtv.imagegrid

import android.os.Bundle
import android.util.Log

import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.maplibre.android.annotations.PolylineOptions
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
    private val tmp = mutableListOf<LatLng>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mapView = MapView(this)
        setContentView(mapView)
        mapView.onCreate(savedInstanceState)
        val routingEngine = RoutingEngine(this)
        val startLat = 20.963736
        val startLon = 105.7642401
        val endLat = 20.9774193
        val endLon = 105.7814597


        mapView.getMapAsync { map ->
            mapLibreMap = map
            map.setStyle("https://api.maptiler.com/maps/streets/style.json?key=fU3vlMsMn4Jb6dnEIFsx") { style ->


                map.addOnMapClickListener {
                    if (tmp.size == 1) {
                        tmp.add(it)
                        val points = routingEngine.getRoute(
                            tmp[0].latitude, tmp[0].longitude,
                            tmp[1].latitude, tmp[1].longitude
                        )
                        val geoPoints = points.best.points.map { LatLng(it.lat, it.lon) }
                        val polylineOptions = PolylineOptions()
                            .addAll(geoPoints)
                            .color(ContextCompat.getColor(this, R.color.black))
                            .width(3f)

                        map.apply {
                            addPolyline(polylineOptions)
                        }

                        map.animateCamera(
                            org.maplibre.android.camera.CameraUpdateFactory.newLatLngBounds(
                                LatLngBounds.Builder()
                                    .includes(geoPoints)
                                    .build(),
                                100,
                                100,
                                100,
                                100
                            ), 2000
                        )
                    } else {
                        tmp.add(it)
                    }
                    true
                }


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
