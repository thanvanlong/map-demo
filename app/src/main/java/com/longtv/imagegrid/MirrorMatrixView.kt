package com.longtv.imagegrid

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class MirrorMatrixView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var matrix: Array<IntArray> = arrayOf()
    private val paintOn = Paint().apply { color = Color.BLACK }
    private val paintOff = Paint().apply { color = Color.WHITE }

    fun setMatrix(data: Array<IntArray>) {
        matrix = data
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (matrix.isEmpty()) return

        val rows = matrix.size
        val cols = matrix[0].size
        val cellWidth = width.toFloat() / cols
        val cellHeight = height.toFloat() / rows

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val left = c * cellWidth
                val top = r * cellHeight
                val right = left + cellWidth
                val bottom = top + cellHeight

                val paint = if (matrix[r][c] == 1) paintOn else paintOff
                canvas.drawRect(left, top, right, bottom, paint)
            }
        }
    }
}