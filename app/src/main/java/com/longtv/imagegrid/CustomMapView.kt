package com.longtv.imagegrid

import android.content.Context
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.Gravity
import android.widget.ImageView
import android.graphics.Color
import android.widget.Toast
import androidx.annotation.Px
import androidx.core.content.ContextCompat
import androidx.core.content.res.use
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.marginBottom
import androidx.core.view.marginTop
import androidx.core.view.updateLayoutParams
import com.mapbox.mapboxsdk.geometry.LatLng
import com.mapbox.mapboxsdk.maps.MapView
import com.mapbox.mapboxsdk.maps.MapboxMap
import com.mapbox.mapboxsdk.maps.Style
import com.mapbox.mapboxsdk.plugins.annotation.SymbolManager
import com.mapbox.mapboxsdk.plugins.annotation.SymbolOptions
import com.mapbox.mapboxsdk.style.layers.Property
import com.mapbox.geojson.Feature
import com.mapbox.geojson.FeatureCollection
import com.mapbox.geojson.Polygon
import com.mapbox.mapboxsdk.camera.CameraUpdateFactory
import com.mapbox.mapboxsdk.style.sources.GeoJsonSource
import com.mapbox.mapboxsdk.style.layers.FillLayer
import com.mapbox.mapboxsdk.style.layers.LineLayer
import com.mapbox.mapboxsdk.style.layers.PropertyFactory.*
import com.mapbox.mapboxsdk.geometry.LatLngBounds
import com.mapbox.mapboxsdk.offline.*
import com.mapbox.mapboxsdk.style.layers.RasterLayer
import com.mapbox.mapboxsdk.style.sources.RasterSource

private const val USER_PIN_ID = "user-pin-id"

class CustomMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : MapView(context, attrs, defStyleAttr) {

    private var pendingState: MapState? = null
    private var firstPoint: LatLng? = null
    private var secondPoint: LatLng? = null

    private val GRID_SOURCE_ID = "grid-source"
    private val GRID_FILL_LAYER_ID = "grid-fill-layer"
    private val GRID_LINE_LAYER_ID = "grid-line-layer"
    data class MapRefs(
        val map: MapboxMap,
        val symbolManager: SymbolManager,
        val style: Style
    )

    private val userLocationDrawable by lazy {
        ContextCompat.getDrawable(context, R.drawable.ic_location_user)
    }
    val locateButton by lazy { createLocateButton() }
    private var mapRefs: MapRefs? = null
    private var initZoomDone = false
    private var showLocationButton = false
    private var dimensionConverter: DimensionConverter? = null

    init {
        context.obtainStyledAttributes(
            attrs,
            R.styleable.MapTilerMapView,
            0,
            0
        ).use {
            setLocateButtonVisibility(it)
        }
        dimensionConverter = DimensionConverter(resources)
    }

    private fun setLocateButtonVisibility(typedArray: TypedArray) {
        showLocationButton = typedArray.getBoolean(R.styleable.MapTilerMapView_showLocateButton, false)
    }

    override fun onDestroy() {
        mapRefs?.symbolManager?.onDestroy()
        mapRefs = null
        super.onDestroy()
    }

    /**
     * For location fragments.
     */
    fun initialize(
        url: String,
        locationTargetChangeListener: LocationTargetChangeListener? = null
    ) {
        getMapAsync { map ->
            initMapStyle(map, url)
            initLocateButton(map)
            notifyLocationOfMapCenter(locationTargetChangeListener)
            listenCameraMove(map, locationTargetChangeListener)
        }
    }

    private fun initMapStyle(map: MapboxMap, url: String) {
        map.setStyle(url) { style ->
            val symbolManager = SymbolManager(this, map, style)
            symbolManager.iconAllowOverlap = true
            mapRefs = MapRefs(
                map,
                symbolManager,
                style
            )
            pendingState?.let { render(it) }
            pendingState = null
        }
    }


    private fun initLocateButton(map: MapboxMap) {
        if (showLocationButton) {
            addView(locateButton)
            adjustCompassButton(map)
        }
    }

    private fun createLocateButton(): ImageView =
        ImageView(context).apply {
            setImageDrawable(ContextCompat.getDrawable(context, R.drawable.btn_locate))
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
            updateLayoutParams<MarginLayoutParams> {
                val marginHorizontal =
                    context.resources.getDimensionPixelOffset(R.dimen.location_sharing_locate_button_margin_horizontal)
                val marginVertical =
                    context.resources.getDimensionPixelOffset(R.dimen.location_sharing_locate_button_margin_vertical)
                setMargins(marginHorizontal, marginVertical, marginHorizontal, marginVertical)
            }
            updateLayoutParams<LayoutParams> {
                gravity = Gravity.TOP or Gravity.END
            }
        }

    private fun adjustCompassButton(map: MapboxMap) {
        locateButton.post {
            val marginTop = locateButton.height + locateButton.marginTop + locateButton.marginBottom
            val marginRight = context.resources.getDimensionPixelOffset(R.dimen.location_sharing_compass_button_margin_horizontal)
            map.uiSettings.setCompassMargins(0, marginTop, marginRight, 0)
        }
    }

    private fun listenCameraMove(map: MapboxMap, locationTargetChangeListener: LocationTargetChangeListener?) {
        map.addOnCameraMoveListener {
            notifyLocationOfMapCenter(locationTargetChangeListener)
        }
    }

    private fun notifyLocationOfMapCenter(locationTargetChangeListener: LocationTargetChangeListener?) {
        getLocationOfMapCenter()?.let { target ->
            locationTargetChangeListener?.onLocationTargetChange(target)
        }
    }

    fun render(state: MapState) {
        val safeMapRefs = mapRefs ?: return Unit.also {
            pendingState = state
        }

        safeMapRefs.map.uiSettings.apply {
            setLogoMargins(0, 0, 0, state.logoMarginBottom)
            dimensionConverter?.let {
                setAttributionMargins(it.dpToPx(88), 0, 0, state.logoMarginBottom)
            }
        }

        val pinDrawable = state.pinDrawable ?: userLocationDrawable
        addImageToMapStyle(pinDrawable, state.pinId, safeMapRefs)

        safeMapRefs.symbolManager.deleteAll()
        state.pinLocationData?.let { locationData ->
            if (!initZoomDone || !state.zoomOnlyOnce) {
                zoomToLocation(locationData)
                initZoomDone = true
            }

            if (pinDrawable != null && state.showPin) {
                createSymbol(locationData, state.pinId, safeMapRefs)
            }
        }

        state.userLocationData?.let { locationData ->
            addImageToMapStyle(userLocationDrawable, USER_PIN_ID, safeMapRefs)
            if (userLocationDrawable != null) {
                createSymbol(locationData, USER_PIN_ID, safeMapRefs)
            }
        }
    }

    private fun addImageToMapStyle(image: Drawable?, imageId: String, mapRefs: MapRefs) {
        image?.let { drawable ->
            if (!mapRefs.style.isFullyLoaded || mapRefs.style.getImage(imageId) == null) {
                mapRefs.style.addImage(imageId, drawable.toBitmap())
            }
        }
    }

    private fun createSymbol(locationData: LocationData, imageId: String, mapRefs: MapRefs) {
        mapRefs.symbolManager.create(
            SymbolOptions()
                .withLatLng(LatLng(locationData.latitude, locationData.longitude))
                .withIconImage(imageId)
                .withIconAnchor(Property.ICON_ANCHOR_BOTTOM)
        )
    }

    fun zoomToLocation(locationData: LocationData) {
//        mapRefs?.map?.zoomToLocation(locationData)
    }

    fun getLocationOfMapCenter(): LocationData? =
        mapRefs?.map?.cameraPosition?.target?.let { target ->
            LocationData(
                latitude = target.latitude,
                longitude = target.longitude,
                uncertainty = null
            )
        }
    fun enableGridDrawing(cellSizeLat: Double = 0.001, cellSizeLon: Double = 0.001) {
        getMapAsync { map ->

            map.addOnMapClickListener { point ->
                if (firstPoint == null) {
                    firstPoint = point
                } else {
                    secondPoint = point
                    drawGrid(firstPoint!!, secondPoint!!, cellSizeLat, cellSizeLon)
                    firstPoint = null
                    secondPoint = null
                }
                true
            }
        }
    }

    private fun drawGrid(a: LatLng, b: LatLng, cellSizeLat: Double, cellSizeLon: Double) {
        val latMin = minOf(a.latitude, b.latitude)
        val latMax = maxOf(a.latitude, b.latitude)
        val lonMin = minOf(a.longitude, b.longitude)
        val lonMax = maxOf(a.longitude, b.longitude)

        val features = mutableListOf<Feature>()

        var lat = latMin
        while (lat < latMax) {
            var lon = lonMin
            while (lon < lonMax) {
                val cell = Polygon.fromLngLats(
                    listOf(
                        listOf(
                            com.mapbox.geojson.Point.fromLngLat(lon, lat),
                            com.mapbox.geojson.Point.fromLngLat(lon + cellSizeLon, lat),
                            com.mapbox.geojson.Point.fromLngLat(lon + cellSizeLon, lat + cellSizeLat),
                            com.mapbox.geojson.Point.fromLngLat(lon, lat + cellSizeLat),
                            com.mapbox.geojson.Point.fromLngLat(lon, lat) // close ring
                        )
                    )
                )
                features.add(Feature.fromGeometry(cell))
                lon += cellSizeLon
            }
            lat += cellSizeLat
        }

        val collection = FeatureCollection.fromFeatures(features)
        val source = GeoJsonSource(GRID_SOURCE_ID, collection)

        mapRefs?.style?.let { style ->
            if (style.getSource(GRID_SOURCE_ID) == null) {
                style.addSource(source)
                style.addLayer(FillLayer(GRID_FILL_LAYER_ID, GRID_SOURCE_ID).withProperties(
                    fillColor(Color.parseColor("#00000000")), // trong suốt đỏ nhạt
                    fillOpacity(0.2f)
                ))
                style.addLayer(LineLayer(GRID_LINE_LAYER_ID, GRID_SOURCE_ID).withProperties(
                    lineColor(Color.BLACK),
                    lineWidth(1.0f)
                ))
            } else {
                val s = style.getSourceAs<GeoJsonSource>(GRID_SOURCE_ID)
                s?.setGeoJson(collection)
            }
        }
    }
}

fun downloadOfflineRegion(
    context: Context,
    regionId: String,
    latNorth: Double,
    lonEast: Double,
    latSouth: Double,
    lonWest: Double,
    minZoom: Double,
    maxZoom: Double,
    styleUrl: String,
    onComplete: ((region: OfflineRegion?) -> Unit)? = null
) {
    val offlineManager = OfflineManager.getInstance(context)

    val definition = OfflineTilePyramidRegionDefinition(
        styleUrl,
        LatLngBounds.from(latNorth, lonEast, latSouth, lonWest),
        minZoom,
        maxZoom,
        context.resources.displayMetrics.density
    )

    val metadata = "{\"name\":\"$regionId\"}".toByteArray()

    offlineManager.createOfflineRegion(definition, metadata,
        object : OfflineManager.CreateOfflineRegionCallback {
            override fun onCreate(region: OfflineRegion) {
                region.setDownloadState(OfflineRegion.STATE_ACTIVE)

                region.setObserver(object : OfflineRegion.OfflineRegionObserver {
                    override fun onStatusChanged(status: OfflineRegionStatus) {
                        if (status.isComplete) {
                            onComplete?.invoke(region)
                        }
                    }

                    override fun onError(error: OfflineRegionError) {
                        onComplete?.invoke(null)
                    }

                    override fun mapboxTileCountLimitExceeded(limit: Long) {
                        onComplete?.invoke(null)
                    }
                })
            }

            override fun onError(error: String) {
                onComplete?.invoke(null)
            }
        }
    )
}


interface LocationTargetChangeListener {
    fun onLocationTargetChange(target: LocationData)
}

data class MapState(
    val zoomOnlyOnce: Boolean,
    val pinLocationData: LocationData? = null,
    val pinId: String,
    val pinDrawable: Drawable? = null,
    val showPin: Boolean = true,
    val userLocationData: LocationData? = null,
    @Px val logoMarginBottom: Int = 0,
)
