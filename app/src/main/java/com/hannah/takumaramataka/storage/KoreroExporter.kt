package com.hannah.takumaramataka.storage

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

object KoreroExporter {

    fun exportKoreroToFile(context: Context, fileName: String, content: String): Boolean {
        println("🧪 Starting exportKoreroToFile")

        return try {
            // Use internal app storage
            val dir = context.filesDir
            println("🧪 Internal storage path: ${dir.absolutePath}")

            // Create file with .txt extension
            val file = File(dir, "$fileName.txt")
            println("🧪 Target file path: ${file.absolutePath}")

            // Write content to file
            FileOutputStream(file).use { stream ->
                stream.write(content.toByteArray())
                println("✅ File write completed")
            }

            true
        } catch (e: Exception) {
            println("❌ Export failed: ${e.message}")
            e.printStackTrace()
            false
        }
    }
}