package com.hannah.takumaramataka.model

data class UserPhaseDetails(
    val phaseId: String, // e.g. "Whiro", "Rākaunui"
    val customName: String? = null,
    val customEnergy: String? = null, // 🌱 New field
    val customActivities: List<String>? = null,
    val customKorero: String? = null,
    val customNotes: String? = null
)
