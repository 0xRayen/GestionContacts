package com.example.gestioncontacts.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.widget.ImageView
import com.example.gestioncontacts.R
import java.io.File
import java.io.FileOutputStream

/**
 * Gère la copie des photos de contact dans le stockage interne (filesDir)
 * afin qu'elles restent lisibles après redémarrage de l'appareil.
 */
object PhotoStorageHelper {

    private const val MAX_IMAGE_DIM = 800

    /**
     * Copie l'image pointée par sourceUri dans filesDir/photos/ et retourne
     * le chemin absolu du fichier local, ou null en cas d'échec.
     */
    fun copierImageStockageInterne(context: Context, sourceUri: Uri): String? {
        return try {
            val dossierPhotos = File(context.filesDir, "photos").apply { mkdirs() }
            val fichierDest = File(dossierPhotos, "contact_${System.currentTimeMillis()}.jpg")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, sourceUri)
                val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    val w = info.size.width
                    val h = info.size.height
                    if (w > MAX_IMAGE_DIM || h > MAX_IMAGE_DIM) {
                        val scale = minOf(MAX_IMAGE_DIM.toFloat() / w, MAX_IMAGE_DIM.toFloat() / h)
                        decoder.setTargetSize(
                            (w * scale).toInt().coerceAtLeast(1),
                            (h * scale).toInt().coerceAtLeast(1)
                        )
                    }
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
                FileOutputStream(fichierDest).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                }
                bitmap.recycle()
                return fichierDest.absolutePath
            }

            val optionsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, optionsBounds)
            }

            if (optionsBounds.outWidth > 0 && optionsBounds.outHeight > 0) {
                val sampleSize = calculerInSampleSize(
                    optionsBounds.outWidth,
                    optionsBounds.outHeight,
                    MAX_IMAGE_DIM,
                    MAX_IMAGE_DIM
                )
                val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val bitmap = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOptions)
                }
                if (bitmap != null) {
                    FileOutputStream(fichierDest).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                    }
                    bitmap.recycle()
                    return fichierDest.absolutePath
                }
            }

            // Repli par copie directe de flux si le décodage Bitmap échoue
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(fichierDest).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            fichierDest.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Charge la photo depuis un chemin interne (filesDir) ou une URI dans l'ImageView,
     * en réinitialisant d'abord l'avatar par défaut pour éviter les artefacts de recyclage.
     */
    fun chargerPhotoContact(imageView: ImageView, photoPathOrUri: String?) {
        imageView.setImageResource(R.drawable.ic_contact_avatar)
        if (photoPathOrUri.isNullOrBlank()) return

        try {
            if (photoPathOrUri.startsWith("/")) {
                val fichier = File(photoPathOrUri)
                if (fichier.exists()) {
                    val bitmap = BitmapFactory.decodeFile(fichier.absolutePath)
                    if (bitmap != null) {
                        imageView.setImageBitmap(bitmap)
                    }
                }
                return
            }

            imageView.setImageURI(Uri.parse(photoPathOrUri))
            if (imageView.drawable == null) {
                imageView.setImageResource(R.drawable.ic_contact_avatar)
            }
        } catch (_: Exception) {
            imageView.setImageResource(R.drawable.ic_contact_avatar)
        }
    }

    private fun calculerInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
