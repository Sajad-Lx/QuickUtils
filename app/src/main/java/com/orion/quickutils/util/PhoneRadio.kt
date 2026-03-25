package com.orion.quickutils.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

fun startPhoneInfoActivity(context: Context, intent: Intent) {
    try {
        Log.d("PhoneInfo", "Attempting to start RadioInfo activity.")
        val startTime = System.nanoTime()

        context.startActivity(intent)

        val elapsedTime = (System.nanoTime() - startTime) / 1_000_000
        // Logging: Measure the time taken to execute startActivity.
        Log.i("PhoneInfo", "RadioInfo activity started successfully in ${elapsedTime}ms.")

    } catch (e: ActivityNotFoundException) {
        Log.e(
            "PhoneInfo",
            "Failed to start RadioInfo activity. It may not be available on this device.",
            e
        )
        Toast.makeText(context, "Feature not available on this device", Toast.LENGTH_SHORT).show()
    }
}