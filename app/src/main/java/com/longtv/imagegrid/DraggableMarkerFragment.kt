//package com.longtv.imagegrid
//
//import android.graphics.PointF
//import android.os.Bundle
//import android.os.PersistableBundle
//import android.view.LayoutInflater
//import android.view.MotionEvent
//import android.view.View
//import android.view.ViewGroup
//import androidx.appcompat.app.AppCompatActivity
//import androidx.fragment.app.Fragment
//import com.google.android.material.snackbar.Snackbar
//import com.longtv.imagegrid.DraggableMarkerActivity.Companion
//import com.longtv.imagegrid.databinding.ActivityDraggableMarkerBinding
//import org.maplibre.android.gestures.AndroidGesturesManager
//import org.maplibre.android.gestures.MoveGestureDetector
//import org.maplibre.geojson.Feature
//import org.maplibre.geojson.FeatureCollection
//import org.maplibre.geojson.Point
//import org.maplibre.android.annotations.IconFactory
//import org.maplibre.android.camera.CameraUpdateFactory
//import org.maplibre.android.geometry.LatLng
//import org.maplibre.android.maps.MapView
//import org.maplibre.android.maps.MapLibreMap
//import org.maplibre.android.maps.Style
//import org.maplibre.android.style.layers.PropertyFactory.*
//import org.maplibre.android.style.layers.SymbolLayer
//import org.maplibre.android.style.sources.GeoJsonSource
//
//class DraggableMarkerFragment : Fragment() {
//    companion object {
//        private const val sourceId = "source_draggable"
//        private const val layerId = "layer_draggable"
//        private const val markerImageId = "marker_icon_draggable"
//
//        private var latestId: Long = 0
//        fun generateMarkerId(): String {
//            if (latestId == Long.MAX_VALUE) {
//                throw RuntimeException("You've added too many markers.")
//            }
//            return latestId++.toString()
//        }
//    }
//
//    private var _binding: ActivityDraggableMarkerBinding? = null
//    private val binding get() = _binding!!
//
//    private lateinit var maplibreMap: MapLibreMap
//    private var draggableSymbolsManager: DraggableMarkerActivity.DraggableSymbolsManager? = null
//    private val featureCollection = FeatureCollection.fromFeatures(mutableListOf())
//    private val source = GeoJsonSource(sourceId, featureCollection)
//    private val layer = SymbolLayer(
//        layerId,
//        sourceId
//    )
//        .withProperties(
//            iconImage(markerImageId),
//            iconAllowOverlap(true),
//            iconIgnorePlacement(true)
//        )
//
//
//    override fun onCreateView(
//        inflater: LayoutInflater,
//        container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View {
//        _binding = ActivityDraggableMarkerBinding.inflate(inflater, container, false)
//        return binding.root
//    }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        binding.mapView.onCreate(savedInstanceState)
//        binding.mapView.getMapAsync { map ->
//            maplibreMap = map
//
//            maplibreMap.setStyle(
//                Style.Builder()
//                    .fromUri("https://api.maptiler.com/maps/openstreetmap/style.json?key=YOUR_KEY")
//                    .withImage(
//                        markerImageId,
//                        IconFactory.getInstance(requireContext()).defaultMarker().bitmap
//                    )
//                    .withSource(source)
//                    .withLayer(layer)
//            ) {
//                setupMap(maplibreMap)
//            }
//        }
//    }
//
//    private fun setupMap(map: MapLibreMap) {
//        // Add markers
//        addMarker(LatLng(52.407210, 16.924324))
//        addMarker(LatLng(41.382679, 2.181555))
//        addMarker(LatLng(51.514886, -0.112589))
//
//        // Move camera
//        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(45.0, 8.0), 3.0))
//
//        // Handle click
//        map.addOnMapClickListener {
//            val features = map.queryRenderedSymbols(it, layerId)
//            if (features.isEmpty()) {
//                addMarker(it)
//            } else {
//                Snackbar.make(
//                    binding.mapView,
//                    "Marker: %.4f, %.4f".format(it.latitude, it.longitude),
//                    Snackbar.LENGTH_SHORT
//                ).show()
//            }
//            false
//        }
//
//        // Init draggable manager
//        draggableSymbolsManager = DraggableMarkerActivity.DraggableSymbolsManager(
//            binding.mapView,
//            map,
//            featureCollection,
//            source,
//            layerId,
//            (activity as? AppCompatActivity)?.supportActionBar?.height ?: 0,
//            0
//        )
//
//        draggableSymbolsManager?.addOnSymbolDragListener(object :
//            DraggableMarkerActivity.DraggableSymbolsManager.OnSymbolDragListener {
//            override fun onSymbolDragStarted(id: String) {
//                binding.draggedMarkerPositionTv.visibility = View.VISIBLE
//            }
//
//            override fun onSymbolDrag(id: String) {
//                val point = featureCollection.features()?.find { it.id() == id }?.geometry() as? Point
//                binding.draggedMarkerPositionTv.text =
//                    "Dragged marker: %.4f, %.4f".format(point?.latitude(), point?.longitude())
//            }
//
//            override fun onSymbolDragFinished(id: String) {
//                binding.draggedMarkerPositionTv.visibility = View.GONE
//            }
//        })
//
//        // Forward MotionEvents từ MapView sang draggableSymbolsManager
//        binding.mapView.setOnTouchListener { _, ev ->
//            draggableSymbolsManager?.onParentTouchEvent(ev)
//            false
//        }
//    }
//
//    private fun addMarker(latLng: LatLng) {
//        featureCollection.features()?.add(
//            Feature.fromGeometry(Point.fromLngLat(latLng.longitude, latLng.latitude), null, generateMarkerId())
//        )
//        source.setGeoJson(featureCollection)
//    }
//
//    // ---------------- Lifecycle forwarding ----------------
//    override fun onStart() {
//        super.onStart()
//        binding.mapView.onStart()
//    }
//
//    override fun onResume() {
//        super.onResume()
//        binding.mapView.onResume()
//    }
//
//    override fun onPause() {
//        super.onPause()
//        binding.mapView.onPause()
//    }
//
//    override fun onStop() {
//        super.onStop()
//        binding.mapView.onStop()
//    }
//
//    override fun onDestroyView() {
//        super.onDestroyView()
//        binding.mapView.onDestroy()
//        _binding = null
//    }
//
//    override fun onLowMemory() {
//        super.onLowMemory()
//        binding.mapView.onLowMemory()
//    }
//}
