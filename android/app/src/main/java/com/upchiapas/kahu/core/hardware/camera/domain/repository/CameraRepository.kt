package com.upchiapas.kahu.core.hardware.camera.domain.repository

import android.graphics.Bitmap
import com.upchiapas.kahu.core.hardware.camera.domain.model.CapturedPhoto

interface CameraRepository {
    suspend fun savePetPhoto(bitmap: Bitmap): CapturedPhoto
}
