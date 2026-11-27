package com.example.app_dmo.util

import android.content.Context
import com.example.app_dmo.R

object DurationFormatter {

    // Ex.: 45 -> "45 min" e 90 -> "1 h 30 min"
    fun format(context: Context, totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours == 0) {
            context.getString(R.string.duration_minutes_format, minutes)
        } else {
            context.getString(R.string.duration_hours_minutes_format, hours, minutes)
        }
    }
}
