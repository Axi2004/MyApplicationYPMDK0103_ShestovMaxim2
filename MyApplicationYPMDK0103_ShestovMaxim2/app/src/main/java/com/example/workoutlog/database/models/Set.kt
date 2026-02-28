package com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models

data class Set(
    val id: Long = 0,
    val workoutId: Long,
    val exerciseId: Long,
    val reps: Int,
    val weight: Double,
    val isCompleted: Boolean = false
)