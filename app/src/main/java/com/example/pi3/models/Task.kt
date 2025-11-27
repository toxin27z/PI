package com.example.pi3.models

data class Task(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String?,
    val frequency: String,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastCompletedDate: String? = null
)
