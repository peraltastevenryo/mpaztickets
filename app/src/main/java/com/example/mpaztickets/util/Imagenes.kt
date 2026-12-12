package com.example.mpaztickets.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream

fun uriABase64(context: Context, uri: Uri): String? {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null

    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, medidas)
    var muestra = 1
    while (medidas.outWidth / muestra > 1600) muestra *= 2

    val bmp = BitmapFactory.decodeByteArray(
        bytes, 0, bytes.size,
        BitmapFactory.Options().apply { inSampleSize = muestra }
    ) ?: return null

    val ancho = 800
    val chico = if (bmp.width > ancho)
        Bitmap.createScaledBitmap(bmp, ancho, (ancho.toFloat() * bmp.height / bmp.width).toInt(), true)
    else bmp

    val salida = ByteArrayOutputStream()
    chico.compress(Bitmap.CompressFormat.JPEG, 70, salida)
    return Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
}

fun fotoAModel(foto: String): Any =
    if (foto.startsWith("content:") || foto.startsWith("file:")) Uri.parse(foto) // tickets antiguos
    else Base64.decode(foto, Base64.DEFAULT)