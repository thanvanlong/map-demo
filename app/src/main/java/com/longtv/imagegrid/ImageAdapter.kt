package com.longtv.imagegrid

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load

class ImageAdapter(private val images: List<ImageData>) :
    RecyclerView.Adapter<ImageAdapter.ImageViewHolder>() {

    data class ImageData(val url: String, val width: Int, val height: Int)

    inner class ImageViewHolder(private val imageView: AspectRatioImageView) :
        RecyclerView.ViewHolder(imageView) {
        fun bind(image: ImageData) {
            imageView.setAspectRatio(image.width, image.height)
            imageView.load(image.url)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_image, parent, false) as AspectRatioImageView
        return ImageViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(images[position])
    }

    override fun getItemCount(): Int = images.size
}
