package com.osman.home_domain.use_case

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class HasCameraPermissionUseCaseImp @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : HasCameraPermissionUseCase {

    override fun invoke(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
}