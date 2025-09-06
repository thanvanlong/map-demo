package com.longtv.imagegrid

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.widget.AppCompatImageView
import coil.ImageLoader
import coil.load
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min

class MessageImageGrid @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    init {
        orientation = VERTICAL
    }

    fun setImages(images: List<String>) {
        removeAllViews()

        if (images.isEmpty()) return

        val spacing = dpToPx(context, 2)
        val showCount = min(4, images.size)
        var row = createRow()

        for (i in 0 until showCount) {
            CoroutineScope(Dispatchers.Main).launch {
                val imageView = createRatioImageView(images[i])

                if (i == 3 && images.size > 4) {
                    val frame = FrameLayout(context)
                    frame.layoutParams = imageView.layoutParams
                    frame.addView(imageView)

                    val overlay = TextView(context).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        text = "+${images.size - 4}"
                        setBackgroundColor(Color.parseColor("#80000000"))
                        setTextColor(Color.WHITE)
                        textSize = 24f
                        gravity = Gravity.CENTER
                    }
                    frame.addView(overlay)
                    row.addView(frame)
                } else {
                    row.addView(imageView)
                }

                if ((i == 1 && images.size == 2) ||
                    (i == 1 && images.size == 3) ||
                    (i == 3) ||
                    (i == showCount - 1 && images.size <= 2)) {
                    addView(row)
                    row = createRow()
                }
            }
        }

        if (row.childCount > 0) addView(row)
    }

    private fun createRow(): LinearLayout = LinearLayout(context).apply {
        orientation = HORIZONTAL
        layoutParams = LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dpToPx(context, 2)
        }
    }

    private suspend fun createRatioImageView(url: String): ImageView {
        val imageView = AppCompatImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
        }

        val imageSize = getImageSize(url)
        val width = dpToPx(context, 120)
        val height = if (imageSize.second != 0) width * imageSize.second / imageSize.first else width

        imageView.layoutParams = LayoutParams(width, height).apply {
            rightMargin = dpToPx(context, 2)
        }
        imageView.load(url)
        return imageView
    }

    private suspend fun getImageSize(url: String): Pair<Int, Int> = withContext(Dispatchers.IO) {
        val loader = ImageLoader(context)
        val request = ImageRequest.Builder(context)
            .data(url)
            .allowHardware(false)
            .build()
        val result = loader.execute(request)
        if (result is SuccessResult) {
            val bitmap = result.drawable
            val width = bitmap.intrinsicWidth
            val height = bitmap.intrinsicHeight
            return@withContext Pair(width, height)
        } else {
            return@withContext Pair(1, 1)
        }
    }

    private fun dpToPx(context: Context, dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }
}
