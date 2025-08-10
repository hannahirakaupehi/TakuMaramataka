    package com.hannah.takumaramataka.storage

    import android.content.Context
    import android.util.Log
    import java.io.File
    import com.hannah.takumaramataka.storage.KoreroExporter
    import com.hannah.takumaramataka.model.KoreroEntry


    object UserKoreroStore {

        fun saveKorero(context: Context, entry: KoreroEntry) {
            val timestamp = System.currentTimeMillis()
            val safePhase = entry.phase.replace(" ", "_")
            val filename = "Korero_${safePhase}_${timestamp}.txt"

            val file = File(context.filesDir, filename)
            val content = buildString {
                appendLine("🌙 Moon Phase: ${entry.phase}")
                appendLine("📅 Date: ${entry.date}")
                appendLine("📝 Heading: ${entry.heading}")
                appendLine("🔍 Body:\n${entry.body}")
            }

            file.writeText(content)
            Log.d("UserKoreroStore", "Saved kōrero: $entry")

            Log.i("UserKoreroStore", "✅ Saved kōrero to ${file.absolutePath}")
        }

        fun deleteKorero(context: Context, filename: String): Boolean {
            val file = File(context.filesDir, filename)
            return if (file.exists()) {
                val deleted = file.delete()
                if (deleted) {
                    Log.i("UserKoreroStore", "🗑️ Deleted kōrero file: $filename")
                } else {
                    Log.e("UserKoreroStore", "❌ Failed to delete kōrero file: $filename")
                }
                deleted
            } else {
                Log.e("UserKoreroStore", "❌ File not found: $filename")
                false
            }
        }
        fun exportAll(context: Context): List<Pair<String, KoreroEntry>> {
            val files = context.filesDir.listFiles { file ->
                file.name.startsWith("Korero_") && file.name.endsWith(".txt")
            } ?: emptyArray()

            Log.d("UserKoreroStore", "🧪 Found ${files.size} kōrero files")

            return files.mapNotNull { file ->
                try {
                    val lines = file.readLines()

                    if (lines.size < 4) {
                        Log.e("UserKoreroStore", "❌ File too short: ${file.name}")
                        return@mapNotNull null
                    }

                    Log.d("UserKoreroStore", "🧪 Raw lines from ${file.name}:")
                    lines.forEachIndexed { index, line ->
                        Log.d("UserKoreroStore", "[$index] $line")
                    }

                    val date = lines.find { it.startsWith("📅 Date: ") }?.removePrefix("📅 Date: ")
                    val moonPhase = lines.find { it.startsWith("🌙 Moon Phase: ") }?.removePrefix("🌙 Moon Phase: ")
                    val heading = lines.find { it.startsWith("📝 Heading: ") }?.removePrefix("📝 Heading: ") ?: ""
                    val bodyStartIndex = lines.indexOfFirst { it.startsWith("🔍 Body:") }
                    val body = if (bodyStartIndex != -1) {
                        lines.drop(bodyStartIndex + 1).joinToString("\n")
                    } else {
                        ""
                    }

                    if (moonPhase == null || date == null) {
                        Log.e("UserKoreroStore", "❌ Missing phase or date in ${file.name}")
                        return@mapNotNull null
                    }

                    val entry = KoreroEntry(
                        gregorianDate = date ?: "", // 👈 new line
                        date = date ?: "",
                        phase = moonPhase,
                        heading = heading,
                        body = body
                    )

                    Log.d("UserKoreroStore", "✅ Parsed ${file.name}")
                    file.name to entry
                } catch (e: Exception) {
                    Log.e("UserKoreroStore", "❌ Failed to parse ${file.name}", e)
                    null

                }

            }
        }
        fun exportAllToSingleFile(
            context: Context,
            koreroList: List<Pair<String, KoreroEntry>>,
            filename: String
        ): Boolean {
            val exportText = buildString {
                appendLine("📚 Kōrero Archive Export")
                appendLine("────────────────────────────")
                koreroList.forEach { (_, entry) ->
                    appendLine("📅 Date: ${entry.date}")
                    appendLine("🌙 Phase: ${entry.phase}")
                    appendLine("📝 Heading: ${entry.heading}")
                    appendLine("💬 Body: ${entry.body}")
                    appendLine("────────────────────────────")
                }
            }

            return KoreroExporter.exportKoreroToFile(
                context,
                filename,
                exportText
            )
        }
    }