package com.viettel.ta.views

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.longtv.imagegrid.LocationData
import com.longtv.imagegrid.R
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.annotations.Polygon
import org.maplibre.android.annotations.PolygonOptions
import org.maplibre.android.annotations.PolylineOptions
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory.lineColor
import org.maplibre.android.style.layers.PropertyFactory.lineWidth
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.FeatureCollection
import java.text.DecimalFormat

class CustomMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : MapView(context, attrs, defStyleAttr) {
    private var mapRefs: MapRefs? = null

    fun initMap(styleUrl: String, callback: (MapRefs) -> Unit) {
        if (mapRefs != null) {
            mapRefs!!.map.setStyle(styleUrl)
        } else {
            getMapAsync { map ->
                mapRefs = MapRefs(map)
                Log.e("anth", "initMap: check init", )
                map.setStyle(styleUrl) { style ->
                    mapRefs?.let { callback(it) }
                    val featureCollection = FeatureCollection.fromJson("""{"type":"FeatureCollection","bbox":[8.681423,49.414599,8.690123,49.420514],"features":[{"bbox":[8.681423,49.414599,8.690123,49.420514],"type":"Feature","properties":{"segments":[{"distance":1406.6,"duration":281.4,"steps":[{"distance":1.8,"duration":0.4,"type":11,"instruction":"Head west on Gerhart-Hauptmann-Straße","name":"Gerhart-Hauptmann-Straße","way_points":[0,1]},{"distance":313.8,"duration":75.3,"type":1,"instruction":"Turn right onto Wielandtstraße","name":"Wielandtstraße","way_points":[1,6]},{"distance":500.2,"duration":76.3,"type":1,"instruction":"Turn right onto Mönchhofstraße","name":"Mönchhofstraße","way_points":[6,16]},{"distance":250.3,"duration":60.1,"type":0,"instruction":"Turn left onto Erwin-Rohde-Straße","name":"Erwin-Rohde-Straße","way_points":[16,20]},{"distance":126.8,"duration":30.4,"type":1,"instruction":"Turn right onto Moltkestraße","name":"Moltkestraße","way_points":[20,21]},{"distance":83,"duration":7.5,"type":2,"instruction":"Turn sharp left onto Handschuhsheimer Landstraße, B 3","name":"Handschuhsheimer Landstraße, B 3","way_points":[21,23]},{"distance":130.6,"duration":31.4,"type":0,"instruction":"Turn left onto Roonstraße","name":"Roonstraße","way_points":[23,24]},{"distance":0,"duration":0,"type":10,"instruction":"Arrive at Roonstraße, straight ahead","name":"-","way_points":[24,24]}]}],"way_points":[0,24],"summary":{"distance":1406.6,"duration":281.4}},"geometry":{"coordinates":[[8.681495,49.414599],[8.68147,49.414599],[8.681488,49.41465],[8.681423,49.415746],[8.681656,49.41659],[8.681826,49.417081],[8.681881,49.417392],[8.682461,49.417389],[8.682676,49.417387],[8.682781,49.417386],[8.683023,49.417384],[8.683595,49.417372],[8.68536,49.417365],[8.686407,49.417365],[8.68703,49.41736],[8.687467,49.417351],[8.688793,49.417395],[8.68871,49.418194],[8.688647,49.418465],[8.688539,49.418964],[8.688398,49.41963],[8.690123,49.419833],[8.689854,49.420217],[8.689653,49.420514],[8.687871,49.420322]],"type":"LineString"}}],"metadata":{"attribution":"openrouteservice.org | OpenStreetMap contributors","service":"routing","timestamp":1757694690581,"query":{"coordinates":[[8.681495,49.41461],[8.687872,49.420318]],"profile":"driving-car","profileName":"driving-car","format":"json"},"engine":{"version":"9.3.0","build_date":"2025-06-06T15:39:25Z","graph_date":"2025-09-07T11:47:42Z","osm_date":"2025-09-01T00:00:02Z"}}}""")

                    // Add source
                    val source = GeoJsonSource("line-source", featureCollection)
                    style.addSource(source)

                    // Add line layer
                    val lineLayer = LineLayer("line-layer", "line-source").withProperties(
                        lineColor("#33333"),
                        lineWidth(5f)
                    )
                    style.addLayer(lineLayer)
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    fun createSymbol(data: List<LocationData>, pinDrawable: Drawable, callback: () -> Unit = {}) {

        Log.e("anth", "createSymbol: check $mapRefs")
        val safeMapRefs = mapRefs?.copy() ?: return
        val formatter = DecimalFormat("#.#####")
        val listLatLng = data.map {
            LatLng(it.latitude, it.longitude)
        }
        val markerOptionsList: MutableList<MarkerOptions> = ArrayList()
        val markerView = LayoutInflater.from(context).inflate(R.layout.item_marker_weather, null)
        val markerBitmap = createBitmapFromView(context, markerView)

        val icon = IconFactory.getInstance(context).fromBitmap(markerBitmap)
        listLatLng.forEachIndexed { i, latLng ->
            markerOptionsList.add(
                MarkerOptions()
                    .position(latLng)
                    .title(i.toString())
                    .icon(icon)
                    .snippet(formatter.format(latLng.latitude) + ", " + formatter.format(latLng.longitude))
            )
        }

        safeMapRefs.map.apply {
            addMarkers(markerOptionsList)

            setOnMarkerClickListener {
                callback()
                Log.e("anth", "render: " + it.snippet)
                true
            }
        }
    }

    fun createTextDrawable(context: Context, text: String): Drawable {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 20f * context.resources.displayMetrics.density // size theo dp
            textAlign = Paint.Align.LEFT
            typeface = Typeface.DEFAULT_BOLD
        }

        val textBounds = Rect()
        paint.getTextBounds(text, 0, text.length, textBounds)

        // Tạo bitmap với padding
        val bitmap = Bitmap.createBitmap(
            textBounds.width() + 20,
            textBounds.height() + 20,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)


        // Vẽ text
        canvas.drawText(
            text,
            10f,
            textBounds.height().toFloat() + 10f,
            paint
        )

        return BitmapDrawable(context.resources, bitmap)
    }


    @Suppress("DEPRECATION")
    fun drawGrid(map: MapLibreMap, latLng1: LatLng, latLng2: LatLng, rows: Int, cols: Int,  callback: (MapRefs) -> Unit = {}) {
        val north = maxOf(latLng1.latitude, latLng2.latitude)
        val south = minOf(latLng1.latitude, latLng2.latitude)
        val east = maxOf(latLng1.longitude, latLng2.longitude)
        val west = minOf(latLng1.longitude, latLng2.longitude)

        val latStep = (north - south) / rows
        val lngStep = (east - west) / cols

        for (i in 0 until rows) {
            val cellNorth = north - i * latStep
            val cellSouth = cellNorth - latStep
            for (j in 0 until cols) {
                val cellWest = west + j * lngStep
                val cellEast = cellWest + lngStep

                val rectPoints = listOf(
                    LatLng(cellNorth, cellWest),
                    LatLng(cellNorth, cellEast),
                    LatLng(cellSouth, cellEast),
                    LatLng(cellSouth, cellWest)
                )

                map.addPolygon(
                    PolygonOptions()
                        .addAll(rectPoints)
                        .strokeColor(Color.GRAY)
                        .fillColor(Color.argb(50, 0, 0, 255))
                )
                map.addPolyline(
                    PolylineOptions()
                        .addAll(rectPoints + rectPoints[0]) // Đóng hình chữ nhật
                        .color(Color.BLUE)
                        .width(1f)
                )
            }
        }

        map.setOnPolygonClickListener { polygon ->
            val points = polygon.points
            var sumLat = 0.0
            var sumLng = 0.0

            points.forEach { point ->
                sumLat += point.latitude
                sumLng += point.longitude
            }

            val centerLat = sumLat / points.size
            val centerLng = sumLng / points.size

            val center = LatLng(centerLat, centerLng)

            map.addMarker(
                MarkerOptions()
                    .position(center)
            )
        }
    }

    @Suppress("DEPRECATION")
    fun drawPolyline(data: List<LocationData>, mapRefs: MapRefs, callback: (MapRefs) -> Unit = {}) {
        val listLatLng = data.map {
            LatLng(it.latitude, it.longitude)
        }
        val polylineOptions = PolylineOptions()
            .addAll(listLatLng)
            .color(ContextCompat.getColor(context, R.color.black))
            .width(3f)

        mapRefs.map.apply {
            addPolyline(polylineOptions)
        }

        mapRefs.map.setOnPolylineClickListener {
            callback(mapRefs)
        }
    }

    fun drawPolygon(data: List<LatLng>, map: MapLibreMap, callback: (MapRefs) -> Unit = {}) : Polygon {
        val polygonOptions = PolygonOptions()
            .addAll(data)
            .strokeColor(ContextCompat.getColor(context, R.color.black))
            .fillColor(ContextCompat.getColor(context, R.color.white))
            .alpha(0.5f)

        map.apply {
            clear()
            return addPolygon(polygonOptions)
        }
    }

    fun drawGridWithChessLabels(
        map: MapLibreMap,
        latLng1: LatLng,
        latLng2: LatLng,
        rows: Int,
        cols: Int,
        context: Context
    ) {
        val north = maxOf(latLng1.latitude, latLng2.latitude)
        val south = minOf(latLng1.latitude, latLng2.latitude)
        val east = maxOf(latLng1.longitude, latLng2.longitude)
        val west = minOf(latLng1.longitude, latLng2.longitude)

        val latStep = (north - south) / rows
        val lngStep = (east - west) / cols

        // 1. Vẽ lưới (chỉ polygons)
        for (i in 0 until rows) {
            val cellNorth = north - i * latStep
            val cellSouth = cellNorth - latStep
            for (j in 0 until cols) {
                val cellWest = west + j * lngStep
                val cellEast = cellWest + lngStep
                val rectPoints = listOf(
                    LatLng(cellNorth, cellWest),
                    LatLng(cellNorth, cellEast),
                    LatLng(cellSouth, cellEast),
                    LatLng(cellSouth, cellWest)
                )
                map.addPolygon(PolygonOptions().addAll(rectPoints).strokeColor(Color.DKGRAY).fillColor(Color.TRANSPARENT))
            }
        }

        for (i in 0 until rows) {
            val cellNorth = north - i * latStep
            val cellSouth = cellNorth - latStep
            val centerLat = (cellNorth + cellSouth) / 2
            val cellWest = west // cột 0
            val posLeft = LatLng(centerLat, cellWest - lngStep * 0.25)
            val labelBottom = (rows - i).toString()
            val drawable = createTextDrawable(context, labelBottom)
            val icon = IconFactory.getInstance(context).fromBitmap(drawable.toBitmap())
            map.addMarker(MarkerOptions().position(posLeft).icon(icon).title(labelBottom).snippet("is_grid"))
        }

        for (j in 0 until cols) {
            val cellWest = west + j * lngStep
            val cellEast = cellWest + lngStep
            val centerLng = (cellWest + cellEast) / 2
            val posBottom = LatLng(south - latStep * 0.25, centerLng)
            val labelLeft = ('A'.code + j).toChar().toString()
            val drawable = createTextDrawable(context, labelLeft)
            val icon = IconFactory.getInstance(context).fromBitmap(drawable.toBitmap())
            map.addMarker(MarkerOptions().position(posBottom).icon(icon).title(labelLeft).snippet("is_grid"))
        }

        map.addOnCameraMoveListener {
            val zoom = map.cameraPosition.zoom
            Log.e("anth", "drawGridWithChessLabels: $zoom", )
            val showLabels = zoom >= 15f
            map.markers.forEach { marker: Marker ->
                if (marker.snippet == "is_grid") {
                    marker.icon = if (showLabels) {
                        val label = marker.title ?: ""
                        val drawable = createTextDrawable(context, label)
                        IconFactory.getInstance(context).fromBitmap(drawable.toBitmap())
                    } else {
                        val transparentDrawable = BitmapDrawable(context.resources, Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888))
                        IconFactory.getInstance(context).fromBitmap(transparentDrawable.toBitmap())
                    }
                }
            }
        }
    }

    data class MapRefs(
        val map: MapLibreMap,
    )

    fun createBitmapFromView(context: Context, view: View): Bitmap {
        view.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)

        val bitmap = Bitmap.createBitmap(
            view.measuredWidth,
            view.measuredHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        view.draw(canvas)
        return bitmap
    }

}