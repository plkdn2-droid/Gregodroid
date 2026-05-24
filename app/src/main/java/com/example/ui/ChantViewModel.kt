package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.audio.CantusSynth
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class ChantViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        ChantDatabase::class.java,
        "cantus_gregoriano_db"
    ).build()

    private val repository = ChantRepository(db.chantDao())
    private val synth = CantusSynth()

    // Screen navigation state: "LIST" or "EDITOR"
    private val _currentScreen = MutableStateFlow("LIST")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // List of all chants in DB
    val chants: StateFlow<List<ChantScore>> = repository.allChants
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Editor target states
    private val _activeChant = MutableStateFlow<ChantScore?>(null)
    val activeChant: StateFlow<ChantScore?> = _activeChant.asStateFlow()

    private val _neumesList = MutableStateFlow<List<Neume>>(emptyList())
    val neumesList: StateFlow<List<Neume>> = _neumesList.asStateFlow()

    private val _selectedNeumeId = MutableStateFlow<String?>(null)
    val selectedNeumeId: StateFlow<String?> = _selectedNeumeId.asStateFlow()

    // Playback active states
    private val _playingNeumeId = MutableStateFlow<String?>(null)
    val playingNeumeId: StateFlow<String?> = _playingNeumeId.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private var playbackJob: Job? = null

    init {
        // Seed database if empty
        viewModelScope.launch {
            repository.allChants.collect { list ->
                if (list.isEmpty()) {
                    seedDefaultChants()
                }
            }
        }
    }

    private suspend fun seedDefaultChants() {
        val kyrieNeumes = listOf(
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(2), lyric = "Ky"),
            Neume(type = NeumeType.PODATUS, pitches = listOf(2, 4), lyric = "ri"),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(3), lyric = "e"),
            Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.MINOR),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(2), lyric = "e"),
            Neume(type = NeumeType.TORCULUS, pitches = listOf(2, 4, 3), lyric = "le"),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(2), lyric = "i", hasEpisemaHorizontal = true),
            Neume(type = NeumeType.VIRGA, pitches = listOf(1), lyric = "son"),
            Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.MAJOR),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(3), lyric = "Chri"),
            Neume(type = NeumeType.PODATUS, pitches = listOf(3, 5), lyric = "ste"),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(4), lyric = "e"),
            Neume(type = NeumeType.TORCULUS, pitches = listOf(3, 5, 4), lyric = "le"),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(3), lyric = "i", hasEpisemaHorizontal = true),
            Neume(type = NeumeType.VIRGA, pitches = listOf(2), lyric = "son"),
            Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.DOUBLE)
        )

        val aveMariaNeumes = listOf(
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(1), lyric = "A"),
            Neume(type = NeumeType.VIRGA, pitches = listOf(3), lyric = "ve", hasEpisemaHorizontal = true),
            Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.MINIMA),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(3), lyric = "Ma"),
            Neume(type = NeumeType.PODATUS, pitches = listOf(3, 4), lyric = "ri"),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(2), lyric = "a"),
            Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.MINOR),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(3), lyric = "gra"),
            Neume(type = NeumeType.TORCULUS, pitches = listOf(3, 5, 4), lyric = "ti"),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(3), lyric = "a"),
            Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.MINOR),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(4), lyric = "ple"),
            Neume(type = NeumeType.VIRGA, pitches = listOf(5), lyric = "na"),
            Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.DOUBLE)
        )

        val gloriaPatriNeumes = listOf(
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(2), lyric = "Glo"),
            Neume(type = NeumeType.VIRGA, pitches = listOf(4), lyric = "ri"),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(3), lyric = "a"),
            Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.MINIMA),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(2), lyric = "Pa"),
            Neume(type = NeumeType.VIRGA, pitches = listOf(4), lyric = "tri", hasEpisemaHorizontal = true),
            Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.MINOR),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(4), lyric = "et"),
            Neume(type = NeumeType.PODATUS, pitches = listOf(3, 4), lyric = "Fi"),
            Neume(type = NeumeType.PUNCTUM, pitches = listOf(2), lyric = "li"),
            Neume(type = NeumeType.VIRGA, pitches = listOf(3), lyric = "o"),
            Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.DOUBLE)
        )

        repository.insertChant(
            ChantScore(
                title = "Kyrie Eleison",
                mode = "Modo I (Dórico)",
                clefType = "C",
                clefLine = 3,
                neumesSerialized = NeumeSerializer.serialize(kyrieNeumes)
            )
        )

        repository.insertChant(
            ChantScore(
                title = "Ave Maria",
                mode = "Modo I (Dórico)",
                clefType = "C",
                clefLine = 3,
                neumesSerialized = NeumeSerializer.serialize(aveMariaNeumes)
            )
        )

        repository.insertChant(
            ChantScore(
                title = "Gloria Patri",
                mode = "Modo VIII (Hipomixolidio)",
                clefType = "C",
                clefLine = 4,
                neumesSerialized = NeumeSerializer.serialize(gloriaPatriNeumes)
            )
        )
    }

    // Navigation and Loader methods
    fun navigateToList() {
        stopPlayback()
        _currentScreen.value = "LIST"
        _activeChant.value = null
        _neumesList.value = emptyList()
        _selectedNeumeId.value = null
    }

    fun navigateToEditor(chant: ChantScore) {
        stopPlayback()
        _activeChant.value = chant
        _neumesList.value = NeumeSerializer.deserialize(chant.neumesSerialized)
        _selectedNeumeId.value = _neumesList.value.firstOrNull()?.id
        _currentScreen.value = "EDITOR"
    }

    fun createNewChant() {
        viewModelScope.launch {
            val initialNeumes = listOf(
                Neume(type = NeumeType.PUNCTUM, pitches = listOf(2), lyric = "Al"),
                Neume(type = NeumeType.VIRGA, pitches = listOf(3), lyric = "le"),
                Neume(type = NeumeType.PODATUS, pitches = listOf(2, 4), lyric = "lu"),
                Neume(type = NeumeType.PUNCTUM, pitches = listOf(3), lyric = "ia"),
                Neume(type = NeumeType.BAR, pitches = emptyList(), barType = BarType.DOUBLE)
            )
            val newChant = ChantScore(
                title = "Nueva Partitura",
                mode = "Modo I",
                clefType = "C",
                clefLine = 3,
                neumesSerialized = NeumeSerializer.serialize(initialNeumes)
            )
            val insertedId = repository.insertChant(newChant)
            val loaded = repository.getChantById(insertedId)
            if (loaded != null) {
                navigateToEditor(loaded)
            }
        }
    }

    fun deleteChant(chant: ChantScore) {
        viewModelScope.launch {
            repository.deleteChant(chant)
            if (_activeChant.value?.id == chant.id) {
                navigateToList()
            }
        }
    }

    // Editor mutation saving
    private fun autoSave() {
        val chant = _activeChant.value ?: return
        val neumes = _neumesList.value
        viewModelScope.launch {
            val updated = chant.copy(neumesSerialized = NeumeSerializer.serialize(neumes))
            repository.updateChant(updated)
            _activeChant.value = updated
        }
    }

    fun updateChantHeader(title: String, mode: String) {
        val chant = _activeChant.value ?: return
        val updated = chant.copy(title = title, mode = mode)
        _activeChant.value = updated
        viewModelScope.launch {
            repository.updateChant(updated)
        }
    }

    fun updateClef(type: String, line: Int) {
        val chant = _activeChant.value ?: return
        val updated = chant.copy(clefType = type, clefLine = line)
        _activeChant.value = updated
        viewModelScope.launch {
            repository.updateChant(updated)
        }
    }

    fun selectNeume(id: String) {
        _selectedNeumeId.value = id
    }

    // Pitch & Type Mutations
    fun modifySelectedNeumePitch(stepsUp: Int) {
        val targetId = _selectedNeumeId.value ?: return
        var previewFreq = 0.0
        _neumesList.value = _neumesList.value.map { neume ->
            if (neume.id == targetId && neume.type != NeumeType.BAR) {
                val updatedPitches = neume.pitches.map { (it + stepsUp).coerceIn(-4, 10) }
                val updated = neume.copy(pitches = updatedPitches)
                
                // Fetch the last pitch of this neume to play a preview of the new height immediately!
                _activeChant.value?.let { chant ->
                    val midiNotes = updated.getMidiPitches(chant.clefType, chant.clefLine)
                    midiNotes.lastOrNull()?.let { midi ->
                        previewFreq = 440.0 * Math.pow(2.0, (midi - 69.0) / 12.0)
                    }
                }
                
                updated
            } else {
                neume
            }
        }
        autoSave()

        // Sound preview trigger
        if (previewFreq > 0.0) {
            viewModelScope.launch {
                synth.playPitch(previewFreq, 350L, false)
            }
        }
    }

    fun updateSelectedLyric(newLyric: String) {
        val targetId = _selectedNeumeId.value ?: return
        _neumesList.value = _neumesList.value.map {
            if (it.id == targetId) it.copy(lyric = newLyric) else it
        }
        autoSave()
    }

    fun updateSelectedNeumeFlags(horizEpisema: Boolean? = null, vertEpisema: Boolean? = null) {
        val targetId = _selectedNeumeId.value ?: return
        _neumesList.value = _neumesList.value.map {
            if (it.id == targetId) {
                it.copy(
                    hasEpisemaHorizontal = horizEpisema ?: it.hasEpisemaHorizontal,
                    hasEpisemaVertical = vertEpisema ?: it.hasEpisemaVertical
                )
            } else it
        }
        autoSave()
    }

    fun changeSelectedNeumeType(newType: NeumeType) {
        val targetId = _selectedNeumeId.value ?: return
        _neumesList.value = _neumesList.value.map {
            if (it.id == targetId) {
                // Ensure suitable initial pitches based on new type
                val defaultPitches = when (newType) {
                    NeumeType.BAR, NeumeType.FLAT -> emptyList()
                    NeumeType.PODATUS, NeumeType.CLIVIS -> if (it.pitches.size >= 2) it.pitches.take(2) else listOf(2, 4)
                    NeumeType.TORCULUS -> {
                        if (it.pitches.size >= 3) it.pitches.take(3)
                        else if (it.pitches.size == 2) listOf(it.pitches[0], it.pitches[1], it.pitches[0])
                        else listOf(2, 4, 2)
                    }
                    else -> if (it.pitches.isNotEmpty()) listOf(it.pitches[0]) else listOf(2)
                }
                it.copy(
                    type = newType,
                    pitches = defaultPitches,
                    barType = if (newType == NeumeType.BAR) BarType.MAJOR else BarType.NONE
                )
            } else it
        }
        autoSave()
    }

    fun changeSelectedBarType(newBarType: BarType) {
        val targetId = _selectedNeumeId.value ?: return
        _neumesList.value = _neumesList.value.map {
            if (it.id == targetId && it.type == NeumeType.BAR) {
                it.copy(barType = newBarType)
            } else it
        }
        autoSave()
    }

    fun insertNeumeAfterSelected(type: NeumeType) {
        val currentList = _neumesList.value
        val selectedId = _selectedNeumeId.value
        val defaultPitches = when (type) {
            NeumeType.BAR, NeumeType.FLAT -> emptyList()
            NeumeType.PODATUS -> listOf(2, 4)
            NeumeType.CLIVIS -> listOf(4, 2)
            NeumeType.TORCULUS -> listOf(2, 4, 2)
            else -> listOf(3)
        }
        
        val newNeume = Neume(
            type = type,
            pitches = defaultPitches,
            lyric = if (type != NeumeType.BAR && type != NeumeType.FLAT) "" else "",
            barType = if (type == NeumeType.BAR) BarType.MAJOR else BarType.NONE
        )

        val newList = ArrayList<Neume>()
        if (selectedId == null) {
            newList.addAll(currentList)
            newList.add(newNeume)
        } else {
            for (neume in currentList) {
                newList.add(neume)
                if (neume.id == selectedId) {
                    newList.add(newNeume)
                }
            }
        }
        _neumesList.value = newList
        _selectedNeumeId.value = newNeume.id
        autoSave()
    }

    fun deleteSelectedNeume() {
        val currentList = _neumesList.value
        val selectedId = _selectedNeumeId.value ?: return
        if (currentList.size <= 1) return // Keep at least one neume
        
        val targetIdx = currentList.indexOfFirst { it.id == selectedId }
        val newList = currentList.filter { it.id != selectedId }
        _neumesList.value = newList
        
        // Relocate selection
        val nextSelectIdx = if (targetIdx >= newList.size) newList.size - 1 else targetIdx
        _selectedNeumeId.value = newList.getOrNull(nextSelectIdx.coerceAtLeast(0))?.id
        autoSave()
    }

    fun moveNeumeOrder(shiftRight: Boolean) {
        val currentList = _neumesList.value
        val selectedId = _selectedNeumeId.value ?: return
        val index = currentList.indexOfFirst { it.id == selectedId }
        if (index == -1) return
        
        val destination = if (shiftRight) index + 1 else index - 1
        if (destination !in currentList.indices) return
        
        val mutableList = currentList.toMutableList()
        val item = mutableList.removeAt(index)
        mutableList.add(destination, item)
        _neumesList.value = mutableList
        autoSave()
    }

    // Playback Engine
    fun playCurrentChant() {
        if (_isPlaying.value) {
            stopPlayback()
            return
        }

        val chant = _activeChant.value ?: return
        val neumes = _neumesList.value
        if (neumes.isEmpty()) return

        _isPlaying.value = true
        playbackJob = viewModelScope.launch {
            synth.start()
            try {
                for (neume in neumes) {
                    _playingNeumeId.value = neume.id

                    val baseMidiNotes = neume.getMidiPitches(chant.clefType, chant.clefLine)
                    val frequencies = baseMidiNotes.map { midi ->
                        440.0 * Math.pow(2.0, (midi - 69.0) / 12.0)
                    }

                    // Compute duration multiplier due to horizontal episema (slowing/holding the note)
                    val durationMultiplier = if (neume.hasEpisemaHorizontal) 1.55 else 1.0

                    when (neume.type) {
                        NeumeType.BAR -> {
                            val restDur = when (neume.barType) {
                                BarType.MINIMA -> 180L
                                BarType.MINOR -> 350L
                                BarType.MAJOR -> 700L
                                BarType.DOUBLE -> 1000L
                                else -> 200L
                            }
                            synth.playRest((restDur * durationMultiplier).toLong())
                        }
                        NeumeType.FLAT -> {
                            synth.playRest(150L) // negligible pause
                        }
                        NeumeType.PODATUS, NeumeType.CLIVIS -> {
                            // Two note slurs
                            if (frequencies.size >= 2) {
                                // First note relatively quick
                                synth.playPitch(frequencies[0], (220 * durationMultiplier).toLong(), false)
                                // Second note extended
                                synth.playPitch(frequencies[1], (380 * durationMultiplier).toLong(), false)
                            } else if (frequencies.isNotEmpty()) {
                                synth.playPitch(frequencies[0], (450 * durationMultiplier).toLong(), false)
                            }
                        }
                        NeumeType.TORCULUS -> {
                            // Three note slur
                            if (frequencies.size >= 3) {
                                synth.playPitch(frequencies[0], (160 * durationMultiplier).toLong(), false)
                                synth.playPitch(frequencies[1], (160 * durationMultiplier).toLong(), false)
                                synth.playPitch(frequencies[2], (320 * durationMultiplier).toLong(), false)
                            } else {
                                frequencies.forEach { freq ->
                                    synth.playPitch(freq, (220 * durationMultiplier).toLong(), false)
                                }
                            }
                        }
                        NeumeType.VIRGA -> {
                            // Historically prolonged single note
                            if (frequencies.isNotEmpty()) {
                                synth.playPitch(frequencies[0], (600 * durationMultiplier).toLong(), false)
                            }
                        }
                        NeumeType.QUILISMA -> {
                            // Play with a beautiful voice vibrato
                            if (frequencies.isNotEmpty()) {
                                synth.playPitch(frequencies[0], (550 * durationMultiplier).toLong(), true)
                            }
                        }
                        else -> { // PUNCTUM or INCLINATUM (Standard single note)
                            if (frequencies.isNotEmpty()) {
                                synth.playPitch(frequencies[0], (420 * durationMultiplier).toLong(), false)
                            }
                        }
                    }

                    // A brief separation breath gap between successive neumes
                    synth.playRest(90L)
                }
            } catch (e: Exception) {
                // Playback interrupted
            } finally {
                _isPlaying.value = false
                _playingNeumeId.value = null
                synth.stop()
            }
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        _isPlaying.value = false
        _playingNeumeId.value = null
        synth.stop()
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayback()
    }
}
