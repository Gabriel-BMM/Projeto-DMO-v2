package com.example.app_dmo.util

import android.net.Uri
import android.widget.ImageView
import com.example.app_dmo.R

object ImageHelper {

    // Mostra a foto salva (URI em texto). Se não houver foto, mostra uma imagem padrão.
    fun showImage(imageView: ImageView, imageUri: String?) {
        if (imageUri.isNullOrEmpty()) {
            imageView.setImageResource(R.drawable.ic_trail_placeholder)
            return
        }

        imageView.setImageURI(Uri.parse(imageUri))

        // Se a imagem não puder ser aberta (ex.: foi apagada da galeria), usa a imagem padrão
        if (imageView.drawable == null) {
            imageView.setImageResource(R.drawable.ic_trail_placeholder)
        }
    }
}
