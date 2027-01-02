package io.github.quarkgluant.mybrainlive.trance

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persistance locale légère (SharedPreferences / JSON) du journal phénoménologique
 * et des signatures EEG de transe / auto-hypnose.
 */
object TranceJournalStorage {

    private const val PREFS_NAME = "mybrainlive_trance_prefs"
    private const val KEY_ENTRIES = "journal_entries_json"
    private const val KEY_SAFETY_ACK = "safety_disclaimer_ack"

    fun isSafetyAcknowledged(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SAFETY_ACK, false)
    }

    fun setSafetyAcknowledged(context: Context, acknowledged: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SAFETY_ACK, acknowledged)
            .apply()
    }

    fun loadEntries(context: Context): List<TranceJournalEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ENTRIES, null) ?: return emptyList()

        return try {
            val arr = JSONArray(raw)
            val result = mutableListOf<TranceJournalEntry>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val protocolName = obj.optString("protocol", TranceProtocol.SOMBRUN_SOUND_LOOPS.name)
                val protocol = try {
                    TranceProtocol.valueOf(protocolName)
                } catch (_: Exception) {
                    TranceProtocol.SOMBRUN_SOUND_LOOPS
                }

                val tagsArr = obj.optJSONArray("tags") ?: JSONArray()
                val tags = mutableListOf<String>()
                for (t in 0 until tagsArr.length()) {
                    tags.add(tagsArr.getString(t))
                }

                val markersArr = obj.optJSONArray("markers") ?: JSONArray()
                val markers = mutableListOf<TranceMarker>()
                for (m in 0 until markersArr.length()) {
                    val mObj = markersArr.getJSONObject(m)
                    val phaseName = mObj.optString("phase", TranceSessionPhase.EXPLORATION.name)
                    val phase = try {
                        TranceSessionPhase.valueOf(phaseName)
                    } catch (_: Exception) {
                        TranceSessionPhase.EXPLORATION
                    }
                    markers.add(
                        TranceMarker(
                            elapsedSeconds = mObj.optInt("elapsedSeconds", 0),
                            phase = phase,
                            label = mObj.optString("label", "Bascule"),
                            depthScore = mObj.optInt("depthScore", 0),
                            thetaAlphaRatio = mObj.optDouble("thetaAlphaRatio", 0.0).toFloat(),
                            aperiodicSlope = mObj.optDouble("aperiodicSlope", 0.0).toFloat(),
                            timestamp = mObj.optLong("timestamp", 0L),
                        ),
                    )
                }

                result.add(
                    TranceJournalEntry(
                        id = obj.optLong("id", System.currentTimeMillis()),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        protocol = protocol,
                        durationSeconds = obj.optInt("durationSeconds", 0),
                        peakDepthScore = obj.optInt("peakDepthScore", 0),
                        avgDepthScore = obj.optInt("avgDepthScore", 0),
                        crossoverCount = obj.optInt("crossoverCount", 0),
                        avgThetaAlphaRatio = obj.optDouble("avgThetaAlphaRatio", 0.0).toFloat(),
                        avgAperiodicSlope = obj.optDouble("avgAperiodicSlope", 0.0).toFloat(),
                        avgSpectralEntropy = obj.optDouble("avgSpectralEntropy", 0.0).toFloat(),
                        inducerNote = obj.optString("inducerNote", ""),
                        phenomenologyTags = tags,
                        markers = markers,
                    ),
                )
            }
            result.take(TranceSessionHistory.MAX_SAVED_SESSIONS)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveEntries(context: Context, entries: List<TranceJournalEntry>) {
        try {
            val arr = JSONArray()
            entries.take(TranceSessionHistory.MAX_SAVED_SESSIONS).forEach { entry ->
                val obj = JSONObject().apply {
                    put("id", entry.id)
                    put("timestamp", entry.timestamp)
                    put("protocol", entry.protocol.name)
                    put("durationSeconds", entry.durationSeconds)
                    put("peakDepthScore", entry.peakDepthScore)
                    put("avgDepthScore", entry.avgDepthScore)
                    put("crossoverCount", entry.crossoverCount)
                    put("avgThetaAlphaRatio", entry.avgThetaAlphaRatio.toDouble())
                    put("avgAperiodicSlope", entry.avgAperiodicSlope.toDouble())
                    put("avgSpectralEntropy", entry.avgSpectralEntropy.toDouble())
                    put("inducerNote", entry.inducerNote)
                    put("tags", JSONArray(entry.phenomenologyTags))
                    val markersArr = JSONArray()
                    entry.markers.forEach { mk ->
                        markersArr.put(
                            JSONObject().apply {
                                put("elapsedSeconds", mk.elapsedSeconds)
                                put("phase", mk.phase.name)
                                put("label", mk.label)
                                put("depthScore", mk.depthScore)
                                put("thetaAlphaRatio", mk.thetaAlphaRatio.toDouble())
                                put("aperiodicSlope", mk.aperiodicSlope.toDouble())
                                put("timestamp", mk.timestamp)
                            },
                        )
                    }
                    put("markers", markersArr)
                }
                arr.put(obj)
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ENTRIES, arr.toString())
                .apply()
        } catch (_: Exception) {
            // Ignore write failures
        }
    }
}
