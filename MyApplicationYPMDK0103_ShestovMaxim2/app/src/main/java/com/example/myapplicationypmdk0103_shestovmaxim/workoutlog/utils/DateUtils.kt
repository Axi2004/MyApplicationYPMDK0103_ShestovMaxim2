package com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale("ru"))

    fun getCurrentDate(): String {
        return dateFormat.format(Date())
    }

    fun formatForDisplay(dateString: String): String {
        return try {
            val date = dateFormat.parse(dateString)
            displayFormat.format(date!!)
        } catch (e: Exception) {
            dateString
        }
    }

    fun getStartOfWeek(): String {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        return dateFormat.format(calendar.time)
    }

    fun getStartOfMonth(): String {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        return dateFormat.format(calendar.time)
    }
}