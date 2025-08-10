package com.hannah.takumaramataka.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hannah.takumaramataka.model.MaramatakaEntry

fun loadMaramatakaFromAssets(context: Context): List<MaramatakaEntry> {
    val json = context.assets.open("maramataka.json")
        .bufferedReader()
        .use { it.readText() }

    val type = object : TypeToken<List<MaramatakaEntry>>() {}.type
    return Gson().fromJson(json, type)
}