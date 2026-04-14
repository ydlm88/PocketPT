package com.example.pocketpt.data

data class Routine (
    val name: String,
    val days: MutableList<String?> = mutableListOf(),
    val routineId: String,
){
}