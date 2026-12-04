package com.upchiapas.kahu.core.hardware.camera.data

import android.content.Context
import android.graphics.Bitmap
import com.upchiapas.kahu.core.hardware.camera.domain.model.CapturedPhoto
import com.upchiapas.kahu.core.hardware.camera.domain.repository.CameraRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class LocalCameraRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : CameraRepository {

    override suspend fun savePetPhoto(bitmap: Bitmap): CapturedPhoto = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "pet_photos").apply { mkdirs() }
        val file = File(dir, "pet_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        }
        CapturedPhoto(filePath = file.absolutePath)
    }
}
