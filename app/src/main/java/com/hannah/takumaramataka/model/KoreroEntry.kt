package com.hannah.takumaramataka.model

data class KoreroEntry(
    val gregorianDate: String,
    val date: String,
    val phase: String,
    val heading: String,
    val body: String,
    val activities: String = "",
    val korero: String = "",
    val moon: String = ""
)
