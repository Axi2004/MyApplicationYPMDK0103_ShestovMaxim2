package com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models

data class Exercise(
    val id: Long = 0,
    val name: String,
    val category: String? = null  // может быть пустым
)