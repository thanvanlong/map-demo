//package com.longtv.imagegrid
//
//import android.content.Context
//import android.database.sqlite.SQLiteDatabase
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import java.io.File
//import java.io.FileOutputStream
//
///**
// * Đọc tile từ file MBTiles offline
// */
//class MBTilesTileProvider(context: Context, assetFileName: String) {
//
//    private var database: SQLiteDatabase? = null
//
//    init {
//        // Copy từ assets sang cache (SQLite cần file thật, ko đọc trực tiếp trong assets)
//        val cacheFile = FileUtils.copyMbtilesFromAssets(context, fileName = assetFileName)
//        if (!cacheFile.exists()) {
//            context.assets.open(assetFileName).use { input ->
//                FileOutputStream(cacheFile).use { output ->
//                    input.copyTo(output)
//                }
//            }
//        }
//        database = SQLiteDatabase.openDatabase(cacheFile.path, null, SQLiteDatabase.OPEN_READONLY)
//    }
//
//    /**
//     * Lấy tile (x, y, z) dưới dạng Bitmap
//     */
//    fun getTile(x: Int, y: Int, z: Int): Bitmap? {
//        val cursor = database?.rawQuery(
//            "SELECT tile_data FROM tiles WHERE zoom_level=? AND tile_column=? AND tile_row=?",
//            arrayOf(z.toString(), x.toString(), ((1 shl z) - 1 - y).toString()) // đảo ngược Y
//        )
//        cursor?.use {
//            if (it.moveToFirst()) {
//                val blob = it.getBlob(0)
//                return BitmapFactory.decodeByteArray(blob, 0, blob.size)
//            }
//        }
//        return null
//    }
//}
