package com.example.data

import androidx.annotation.Keep
import java.util.UUID

enum class NeumeType {
    PUNCTUM,        // Basic single square note
    VIRGA,          // Single square note with vertical right-side tail (stem)
    PODATUS,        // Two notes stacked vertically (sung low to high)
    CLIVIS,         // Two notes descending (sung high to low)
    TORCULUS,       // Three notes: low, high, low
    QUILISMA,       // Wavy jagged note indicating vocal tremolo/vibrato
    INCLINATUM,     // Rotated diamond square note
    FLAT,           // B-flat accidental sign
    BAR             // Separation bar/pause
}

enum class BarType {
    NONE,
    MINIMA,   // Single short tick crossing the top line (short breath/pause)
    MINOR,    // Single line crossing the middle two lines (half section boundary)
    MAJOR,    // Single line crossing all four lines (full section boundary/breath)
    DOUBLE    // Double line crossing all four lines (final or chorus boundary)
}

@Keep
data class Neume(
    val id: String = UUID.randomUUID().toString(),
    val type: NeumeType,
    val pitches: List<Int>, // Indices relative to bottom staff line (0 = line 1, 1 = space 1...)
    val lyric: String = "", // Lyric text associated with this neume
    val barType: BarType = BarType.NONE,
    val hasEpisemaHorizontal: Boolean = false, // Lengthen note
    val hasEpisemaVertical: Boolean = false    // Accent/rhythmic pulse
) {
    /**
     * Converts the neume's pitches into MIDI notes using the score's clef system.
     * Transposes notes into a comforting, resonant baritone/tenor vocal sweetspot.
     */
    fun getMidiPitches(clefType: String, clefLine: Int): List<Int> {
        val rootIndex = (clefLine - 1) * 2
        return pitches.map { pitchIdx ->
            val diatonicStep = if (clefType == "C") {
                // Do clef: clefLine defines 'Do' (Diatonic C, step 7)
                7 + (pitchIdx - rootIndex)
            } else {
                // Fa clef: clefLine defines 'Fa' (Diatonic F, step 3)
                3 + (pitchIdx - rootIndex)
            }
            diatonicToMidi(diatonicStep, type == NeumeType.FLAT)
        }
    }

    private fun diatonicToMidi(step: Int, forceFlat: Boolean): Int {
        val octave = Math.floorDiv(step, 7)
        val noteInOctave = Math.floorMod(step, 7)
        
        // Diatonic scale indices: 0: C, 1: D, 2: E, 3: F, 4: G, 5: A, 6: B
        val semitoneOffset = when (noteInOctave) {
            0 -> 0  // C (Do)
            1 -> 2  // D (Re)
            2 -> 4  // E (Mi)
            3 -> 5  // F (Fa)
            4 -> 7  // G (Sol)
            5 -> 9  // A (La)
            6 -> if (forceFlat) 10 else 11 // B-flat or B-natural (Si)
            else -> 0
        }
        
        // C4 is 60. We transpose -12 semitones (1 octave lower) to give a beautiful, deep monastic voice.
        return 60 + octave * 12 + semitoneOffset - 12
    }
}

object NeumeSerializer {
    /**
     * Serializes a list of neumes into a stable, direct-parse semicolon string.
     */
    fun serialize(list: List<Neume>): String {
        return list.joinToString(";") { neume ->
            val pitchesStr = neume.pitches.joinToString(",")
            val cleanLyric = neume.lyric.replace(",", "").replace(";", "").replace("|", "")
            "${neume.id}|${neume.type.name}|${pitchesStr}|${cleanLyric}|${neume.barType.name}|${neume.hasEpisemaHorizontal}|${neume.hasEpisemaVertical}"
        }
    }

    /**
     * Safely deserializes a list of neumes. Falls back to empty list on corruption.
     */
    fun deserialize(str: String?): List<Neume> {
        if (str.isNullOrBlank()) return emptyList()
        return try {
            str.split(";").mapNotNull { block ->
                val tokens = block.split("|")
                if (tokens.size < 7) return@mapNotNull null
                val id = tokens[0]
                val type = try { NeumeType.valueOf(tokens[1]) } catch (e: Exception) { NeumeType.PUNCTUM }
                val pitches = tokens[2].split(",").mapNotNull { it.toIntOrNull() }
                val lyric = tokens[3]
                val barType = try { BarType.valueOf(tokens[4]) } catch (e: Exception) { BarType.NONE }
                val hasEpisemaHorizontal = tokens[5].toBoolean()
                val hasEpisemaVertical = tokens[6].toBoolean()
                Neume(
                    id = id,
                    type = type,
                    pitches = pitches,
                    lyric = lyric,
                    barType = barType,
                    hasEpisemaHorizontal = hasEpisemaHorizontal,
                    hasEpisemaVertical = hasEpisemaVertical
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
