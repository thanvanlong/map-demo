package com.longtv.imagegrid

import android.content.Context
import com.graphhopper.GHRequest
import com.graphhopper.GHResponse
import com.graphhopper.GraphHopper
import com.graphhopper.config.Profile
import com.graphhopper.routing.util.EncodingManager
import com.graphhopper.util.Parameters
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class RoutingEngine(private val context: Context) {
    private val hopper: GraphHopper

    init {

        val filesDir = context.filesDir
        val graphFolder = File(filesDir, "gh-qatar")

        if (!graphFolder.exists()) {
            copyAssets(context,"gh-qatar", graphFolder) // Hàm copy assets → storage
        }

        hopper = GraphHopper()
            .setProfiles(Profile("foot").setVehicle("foot").setWeighting("fastest"))
            .setGraphHopperLocation(graphFolder.absolutePath)
            .importOrLoad()

    }

    fun getRoute(startLat: Double, startLon: Double, endLat: Double, endLon: Double): GHResponse {
        val req = GHRequest(startLat, startLon, endLat, endLon)
            .setProfile("foot")
            .putHint(Parameters.Routing.INSTRUCTIONS, true)
        return hopper.route(req)
    }

    fun copyAssets(context: Context, assetFolder: String, outDir: File) {
        val assetManager = context.assets
        try {
            val assets = assetManager.list(assetFolder) ?: return

            if (!outDir.exists()) outDir.mkdirs()

            for (filename in assets) {
                val assetPath = if (assetFolder.isEmpty()) filename else "$assetFolder/$filename"
                val outFile = File(outDir, filename)

                val subAssets = assetManager.list(assetPath)
                if (subAssets != null && subAssets.isNotEmpty()) {
                    // recursive copy folder
                    copyAssets(context, assetPath, outFile)
                } else {
                    // copy file
                    assetManager.open(assetPath).use { input ->
                        FileOutputStream(outFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

}
