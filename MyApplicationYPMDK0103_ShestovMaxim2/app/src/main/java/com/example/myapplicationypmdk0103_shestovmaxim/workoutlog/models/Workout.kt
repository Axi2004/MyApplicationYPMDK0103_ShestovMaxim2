package com.example.myapplicationypmdk0103_shestovmaxim.workoutlog.models

data class Workout(
    val id: Long = 0,
    val date: String,      // формат: yyyy-MM-dd
    val name: String
)