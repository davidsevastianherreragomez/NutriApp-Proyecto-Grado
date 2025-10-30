package com.proyecto.nutriapp.core

import android.content.Context
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.proyecto.nutriapp.R
import java.io.IOException

class GlideLoader(val context: Context) {


    fun loadUserPicture(image: Any, imageView: ImageView) {
        try{
            Glide
                .with(context)
                .load(image)
                .centerCrop()
                .placeholder(R.drawable.ic_user_background) //
                .into(imageView) //
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}