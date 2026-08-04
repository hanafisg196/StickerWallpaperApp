package com.animestickerappforwhatsapp.anime_sticker.utils

import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.graphics.toColorInt

fun showErrorToast(context: Context, message: String) {
    showStyledToast(context, message, "#E53935") // merah
}

fun showSuccessToast(context: Context, message: String) {
    showStyledToast(context, message, "#43A047") // hijau
}

private fun showStyledToast(context: Context, message: String, colorHex: String) {
    val toast = Toast(context)

    val textView = TextView(context).apply {
        text = message
        setTextColor(android.graphics.Color.WHITE)
        textSize = 14f
        setPadding(32, 24, 32, 24)
    }

    val container = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = android.graphics.drawable.GradientDrawable().apply {
            setColor(colorHex.toColorInt())
            cornerRadius = 24f
        }
        addView(textView)
    }

    toast.view = container
    toast.duration = Toast.LENGTH_LONG
    toast.setGravity(Gravity.BOTTOM, 0, 200)
    toast.show()
}