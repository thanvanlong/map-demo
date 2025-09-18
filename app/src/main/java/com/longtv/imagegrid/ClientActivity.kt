package com.longtv.imagegrid

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView


class ClientActivity : AppCompatActivity() {
    private lateinit var playerView: PlayerView
    private lateinit var player: ExoPlayer
    private val permissions = arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)


    @OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_client)
        val matrixView = findViewById<MirrorMatrixView>(R.id.matrix_view)

        val size = 256

        val data = textToMatrix("Long", size, size)

        matrixView.setMatrix(data)
    }

    private fun textToMatrix(text: String, width: Int, height: Int): Array<IntArray> {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val paint = Paint().apply {
            color = Color.BLACK
            textSize = height * 0.3f  // scale chữ
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        // canh giữa
        val xPos = width / 2f
        val yPos = height / 2f - (paint.descent() + paint.ascent()) / 2
        canvas.drawText(text, xPos, yPos, paint)

        // convert bitmap -> matrix 0/1
        val matrix = Array(height) { IntArray(width) }
        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = bitmap.getPixel(x, y)
                matrix[y][x] = if (pixel == Color.BLACK) 1 else 0
            }
        }
        return matrix
    }

    @OptIn(UnstableApi::class)
    override fun onStop() {
        super.onStop()
//        player.release()
    }

//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
//        setContentView(R.layout.activity_main)
//        if (!hasPermissions(this, *permissions)) {
//            ActivityCompat.requestPermissions(this, permissions, 1)
//        } else {
//            startActivity(Intent(this, CameraDemoActivity::class.java))
//        }
//    }
//
//    private fun hasPermissions(context: Context?, vararg permissions: String): Boolean {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && context != null) {
//            for (permission in permissions) {
//                if (ActivityCompat.checkSelfPermission(context,
//                        permission) != PackageManager.PERMISSION_GRANTED) {
//                    return false
//                }
//            }
//        }
//        return true
//    }
}