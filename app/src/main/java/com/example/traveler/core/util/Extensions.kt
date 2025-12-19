package com.example.traveler.core.util

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

@Composable
fun rememberToastController(): ToastController {
    val context = LocalContext.current
    return ToastController(context)
}

class ToastController(private val context: Context) {
    fun show(message: String) {
        context.showToast(message)
    }
}