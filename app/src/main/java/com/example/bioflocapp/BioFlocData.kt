package com.example.bioflocapp

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class BioflocData(
    val ph: Float = 0f,
    val tds: Float = 0f,
    val turbidity: Float = 0f,
    val ammonia: Float = 0f,
    val co: Float = 0f,
    val waterTemp: Float = 0f,
    val humidity: Float = 0f,
    val externalTemp: Float = 0f,
    val timestamp: Long = 0L
)