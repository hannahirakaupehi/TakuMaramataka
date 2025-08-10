package com.hannah.takumaramataka.model

import com.google.gson.annotations.SerializedName

data class MaramatakaEntry(
    @SerializedName("phase") val phase: String,
    @SerializedName("energy") val energy: String = "",
    @SerializedName("activities") val activities: List<String> = emptyList(),
    @SerializedName("kōrero") val korero: String = "", // ✅ fixes missing kōrero
    @SerializedName("notes") val notes: String = "",
    @SerializedName("maramataka") val maramataka: String? = null,
    @SerializedName("moon") val moon: String = "",
    @SerializedName("gregorianDate") val gregorianDate: String = "",
    @SerializedName("userKorero") val userKorero: String? = null,
    @SerializedName("originalPhase") val originalPhase: String? = null,
    @SerializedName("customName") val customName: String? = null

    // optional user reflection
)