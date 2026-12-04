package com.upchiapas.kahu.core.hardware.camera.domain.usecase

import android.graphics.Bitmap
import com.upchiapas.kahu.core.hardware.camera.domain.model.CapturedPhoto
import com.upchiapas.kahu.core.hardware.camera.domain.repository.CameraRepository
import javax.inject.Inject

class SavePetPhotoUseCase @Inject constructor(
    private val repository: CameraRepository
) {
    suspend operator fun invoke(bitmap: Bitmap): Result<CapturedPhoto> {
        return runCatching { repository.savePetPhoto(bitmap) }
    }
}
