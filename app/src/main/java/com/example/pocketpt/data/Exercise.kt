package com.example.pocketpt.data

data class Exercise(
    val name: String,
    val weight: Float,
    val reps: Int,
    val sets: Int,
    val routineId: String,
    val eId: String
) {
    // Secondary no-arg constructor for Gson, bcuz gson is dumb and lame
    constructor() : this(
        name = "",
        weight = 0f,
        reps = 0,
        sets = 0,
        routineId = "",
        eId = ""
    )
}
