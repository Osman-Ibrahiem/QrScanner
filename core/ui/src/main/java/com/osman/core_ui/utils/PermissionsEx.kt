package com.osman.core_ui.utils

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

fun Context.hasPermission(permission: String): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        permission
    ) == PackageManager.PERMISSION_GRANTED
}

fun Activity.shouldRequestPermission(permission: String): Boolean {
    return ActivityCompat.shouldShowRequestPermissionRationale(
        this,
        permission
    )
}