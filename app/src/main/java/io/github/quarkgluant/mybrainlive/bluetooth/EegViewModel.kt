package io.github.quarkgluant.mybrainlive.bluetooth

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.quarkgluant.mybrainlive.audio.MeditationTonePlayer
import io.github.quarkgluant.mybrainlive.audio.TranceAudioEngine
import io.github.quarkgluant.mybrainlive.export.EegExporter
import io.github.quarkgluant.mybrainlive.export.ExportFormat
import io.github.quarkgluant.mybrainlive.llm.AiDataSource
import io.github.quarkgluant.mybrainlive.llm.AiMultiProviderClient
import io.github.quarkgluant.mybrainlive.llm.AiProvider
import io.github.quarkgluant.mybrainlive.llm.ChatMessage
import io.github.quarkgluant.mybrainlive.llm.LmStudioClient
import io.github.quarkgluant.mybrainlive.trance.TranceBaseline
import io.github.quarkgluant.mybrainlive.trance.TranceJournalEntry
import io.github.quarkgluant.mybrainlive.trance.TranceJournalStorage
import io.github.quarkgluant.mybrainlive.trance.TranceMarker
import io.github.quarkgluant.mybrainlive.trance.TranceMetrics
import io.github.quarkgluant.mybrainlive.trance.TranceProtocol
import io.github.quarkgluant.mybrainlive.trance.TranceSessionHistory
import io.github.quarkgluant.mybrainlive.trance.TranceSessionPhase
import io.github.quarkgluant.mybrainlive.trance.TranceSignalAnalyzer
import io.github.quarkgluant.mybrainlive.ui.NeurofeedbackTarget
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.ArrayDeque
import java.util.Locale

enum class AudioBiofeedbackMode(val label: String) {
    CONTINUOUS("🔉 Son Continu (Pitch Interactif)"),
    CHIME("🔔 Carillon Périodique (Seuil)")
}

data class TranceUiState(
    val selectedProtocol: TranceProtocol = TranceProtocol.SOMBRUN_SOUND_LOOPS,
    val sessionPhase: TranceSessionPhase = TranceSessionPhase.IDLE,
    val isSessionActive: Boolean = false,
    val isAudioPlaying: Boolean = false,
    val sessionDurationMinutes: Int = 15,
    val calibrationDurationSeconds: Int = 60,
    val reEmergenceDurationSeconds: Int = 90,
    val elapsedSeconds: Int = 0,
    val phaseElapsedSeconds: Int = 0,
    val phaseRemainingSeconds: Int = 0,
    val carrierFreqHz: Float = TranceProtocol.SOMBRUN_SOUND_LOOPS.defaultCarrierHz,
    val currentBeatFreqHz: Float = TranceProtocol.SOMBRUN_SOUND_LOOPS.startBeatHz,
    val drumEnabled: Boolean = true,
    val drumVolume: Float = 0.55f,
    val binauralVolume: Float = 0.48f,
    val pinkNoiseEnabled: Boolean = true,
    val masterVolume: Float = 0.75f,
    val closedLoopAdaptiveEnabled: Boolean = true,
    val crossoverChimeEnabled: Boolean = true,
    val audioSupportLevel: Float = 1.0f,
    val sustainedTranceSeconds: Int = 0,
    val baseline: TranceBaseline = TranceBaseline(),
    val latestMetrics: TranceMetrics = TranceMetrics(),
    val metricsHistory: List<TranceMetrics> = emptyList(),
    val crossoverCount: Int = 0,
    val peakDepthScore: Int = 0,
    val currentSessionMarkers: List<TranceMarker> = emptyList(),
    val journalEntries: List<TranceJournalEntry> = emptyList(),
    val lastAutoSavedEntryId: Long? = null,
    val draftInducerNote: String = "",
    val draftSelectedTags: Set<String> = emptySet(),
    val safetyDisclaimerAcknowledged: Boolean = false,
)

data class EegUiState(
    val connectionState: BluetoothConnectionState = BluetoothConnectionState.Disconnected,
    val pairedDevices: List<EegDevice> = emptyList(),
    val scannedDevices: List<EegDevice> = emptyList(),
    val latestTelemetry: EegTelemetry? = null,
    val totalBytesReceived: Long = 0L,
    val bytesPerSecond: Int = 0,
    val isPermissionGranted: Boolean = false,
    val isStreaming: Boolean = false,
    val logs: List<String> = emptyList(),
    val selectedFilter: EegDeviceType? = null,
    val expandedDeviceAddress: String? = null,
    val telemetryHistory: List<EegTelemetry> = emptyList(),
    val rawWaveHistory: List<Int> = emptyList(),
    val eSenseHistory: List<EegTelemetry> = emptyList(),
    val isRecording: Boolean = false,
    val recordingStartTime: Long = 0L,
    val recordedSamples: List<EegTelemetry> = emptyList(),
    val showExportDialog: Boolean = false,
    val lastExportedFile: File? = null,
    val lastExportedFormat: ExportFormat? = null,
    // Importation de session
    val importedSessionName: String? = null,
    val importedSampleCount: Int = 0,
    // Neurofeedback Target & Sound
    val neurofeedbackTarget: NeurofeedbackTarget = NeurofeedbackTarget.MEDITATION,
    val audioFeedbackEnabled: Boolean = false,
    val audioBiofeedbackMode: AudioBiofeedbackMode = AudioBiofeedbackMode.CONTINUOUS,
    val meditationSampleThreshold: Int = 60,   // eSense >= seuil => échantillon "méditatif/concentré"
    val meditationPercentThreshold: Int = 70,  // % requis sur la fenêtre pour déclencher le son
    val meditationWindowPercent: Float = 0f,   // % actuel d'échantillons qualifiés (30 dernières s)
    val isMeditatingState: Boolean = false,
    // Configuration & Réponses IA / LLM (LM Studio / LM Link / Cloud)
    val llmHostIp: String = "10.0.2.2",
    val llmPort: Int = 1234,
    val llmPromptText: String = "Analyse mon état mental actuel et donne-moi un conseil personnalisé.",
    val llmAnalysisResult: String? = null,
    val isLlmAnalyzing: Boolean = false,
    // Fournisseurs d'IA Multi-Provider (Local, Anthropic, OpenAI, Mistral)
    val selectedAiProvider: AiProvider = AiProvider.LOCAL,
    val aiDataSource: AiDataSource = AiDataSource.LIVE,
    val aiApiKeys: Map<AiProvider, String> = emptyMap(),
    val chatHistory: List<ChatMessage> = emptyList(),
    val isAiThinking: Boolean = false,
    // Mode Transe & Auto-Hypnose (Boucle fermée EEG <-> Audio)
    val trance: TranceUiState = TranceUiState(),
) {
    val filteredPairedDevices: List<EegDevice>
        get() = if (selectedFilter == null) pairedDevices else pairedDevices.filter { it.deviceType == selectedFilter }

    val filteredScannedDevices: List<EegDevice>
        get() = if (selectedFilter == null) scannedDevices else scannedDevices.filter { it.deviceType == selectedFilter }

    val latestFrame: PluxFrame?
        get() = latestTelemetry?.let {
            PluxFrame(
                sequence = it.sequenceNumber,
                digitalInputs = emptyList(),
                analogChannels = it.pluxChannels,
                rawBytesHex = it.rawBytesHex,
                timestamp = it.timestamp,
            )
        }
}

class EegViewModel(application: Application) : AndroidViewModel(application) {

    val bluetoothManager = EegBluetoothManager(application.applicationContext)

    private val _uiState = MutableStateFlow(EegUiState())
    val uiState: StateFlow<EegUiState> = _uiState.asStateFlow()

    // Fenêtre glissante des échantillons de méditation (timestamp ms -> valeur eSense)
    private val meditationWindow = ArrayDeque<Pair<Long, Int>>()
    private var lastChimeTime = 0L

    // État interne du moteur de séance Transe & Auto-Hypnose
    private var tranceTimerJob: Job? = null
    private val calibrationSamples = mutableListOf<TranceMetrics>()
    private var lastCrossoverChimeMs = 0L
    private var lastMetricsSampleMs = 0L
    private var dropoutSeconds = 0

    companion object {
        const val MEDITATION_WINDOW_MS = 30_000L      // fenêtre des 30 dernières secondes
        const val CHIME_REPEAT_INTERVAL_MS = 10_000L  // rappel sonore si l'état persiste
        const val CROSSOVER_CHIME_COOLDOWN_MS = 15_000L
    }

    init {
        loadPersistedTranceData()
        checkPermissions()
        observeManagerFlows()
    }

    private fun loadPersistedTranceData() {
        val ctx = getApplication<Application>().applicationContext
        val savedEntries = TranceJournalStorage.loadEntries(ctx)
        val safetyAck = TranceJournalStorage.isSafetyAcknowledged(ctx)
        _uiState.value = _uiState.value.copy(
            trance = _uiState.value.trance.copy(
                journalEntries = savedEntries,
                safetyDisclaimerAcknowledged = safetyAck,
            ),
        )
    }

    fun checkPermissions() {
        val granted = bluetoothManager.hasPermissions()
        _uiState.value = _uiState.value.copy(isPermissionGranted = granted)
        if (granted) {
            bluetoothManager.refreshPairedDevices()
        }
    }

    fun onPermissionsResult(allGranted: Boolean) {
        _uiState.value = _uiState.value.copy(isPermissionGranted = allGranted)
        if (allGranted) {
            bluetoothManager.refreshPairedDevices()
            addLog("Bluetooth permissions granted.")
        } else {
            addLog("Bluetooth permissions were denied.")
        }
    }

    private fun observeManagerFlows() {
        viewModelScope.launch {
            bluetoothManager.connectionState.collect { state ->
                _uiState.value = _uiState.value.copy(connectionState = state)
            }
        }

        viewModelScope.launch {
            bluetoothManager.pairedDevices.collect { devices ->
                _uiState.value = _uiState.value.copy(pairedDevices = devices)
            }
        }

        viewModelScope.launch {
            bluetoothManager.scannedDevices.collect { devices ->
                _uiState.value = _uiState.value.copy(scannedDevices = devices)
            }
        }

        viewModelScope.launch {
            bluetoothManager.latestTelemetry.collect { telemetry ->
                val history = _uiState.value.telemetryHistory.toMutableList()
                val rawHistory = _uiState.value.rawWaveHistory.toMutableList()
                val eSenseList = _uiState.value.eSenseHistory.toMutableList()
                val recorded = _uiState.value.recordedSamples.toMutableList()

                if (telemetry != null) {
                    history.add(telemetry)
                    if (history.size > 120) {
                        history.removeAt(0)
                    }

                    // Raw Wave Oscilloscope history
                    rawHistory.add(telemetry.rawWave)
                    if (rawHistory.size > 150) {
                        rawHistory.removeAt(0)
                    }

                    // eSense Attention & Meditation timeline history (sampled ~every 800ms)
                    val lastTime = eSenseList.lastOrNull()?.timestamp ?: 0L
                    if ((telemetry.timestamp - lastTime >= 800L) || eSenseList.isEmpty()) {
                        eSenseList.add(telemetry)
                        if (eSenseList.size > 120) {
                            eSenseList.removeAt(0)
                        }
                    }

                    if (_uiState.value.isRecording) {
                        recorded.add(telemetry)
                    }
                }
                val meditationFeedback = updateMeditationFeedback(telemetry)
                val updatedTrance = if (telemetry != null) {
                    processTranceTelemetry(telemetry, _uiState.value.trance)
                } else {
                    _uiState.value.trance
                }
                _uiState.value = _uiState.value.copy(
                    latestTelemetry = telemetry,
                    telemetryHistory = history,
                    rawWaveHistory = rawHistory,
                    eSenseHistory = eSenseList,
                    recordedSamples = recorded,
                    meditationWindowPercent = meditationFeedback.first,
                    isMeditatingState = meditationFeedback.second,
                    trance = updatedTrance,
                )
            }
        }

        viewModelScope.launch {
            bluetoothManager.totalBytesReceived.collect { total ->
                _uiState.value = _uiState.value.copy(totalBytesReceived = total)
            }
        }

        viewModelScope.launch {
            bluetoothManager.bytesPerSecond.collect { rate ->
                _uiState.value = _uiState.value.copy(bytesPerSecond = rate)
            }
        }

        viewModelScope.launch {
            bluetoothManager.logEvents.collect { logMsg ->
                addLog(logMsg)
            }
        }
    }

    /**
     * Met à jour la fenêtre glissante des 30 dernières secondes et détermine
     * si le pourcentage d'échantillons "méditatifs" dépasse le seuil configuré.
     * Retourne (pourcentage actuel, état méditatif actif).
     */
    private fun updateMeditationFeedback(telemetry: EegTelemetry?): Pair<Float, Boolean> {
        val state = _uiState.value
        val now = System.currentTimeMillis()

        val isNeuroSkyDevice = telemetry?.deviceType == EegDeviceType.MINDWAVE_MOBILE ||
                telemetry?.deviceType == EegDeviceType.BRAINLINK_LITE ||
                telemetry?.deviceType == EegDeviceType.GENERIC

        if (telemetry != null && isNeuroSkyDevice && telemetry.isHeadsetConnected) {
            val metricValue = when (state.neurofeedbackTarget) {
                NeurofeedbackTarget.MEDITATION -> telemetry.meditation
                NeurofeedbackTarget.CONCENTRATION -> telemetry.attention
            }
            meditationWindow.addLast(telemetry.timestamp to metricValue)
        }

        // Purge des échantillons plus vieux que la fenêtre
        while (meditationWindow.isNotEmpty() && now - meditationWindow.peekFirst()!!.first > MEDITATION_WINDOW_MS) {
            meditationWindow.removeFirst()
        }

        if (meditationWindow.isEmpty()) {
            return 0f to false
        }

        val qualifyingCount = meditationWindow.count { it.second >= state.meditationSampleThreshold }
        val percent = (qualifyingCount * 100f) / meditationWindow.size
        val isTargetActive = percent >= state.meditationPercentThreshold

        // Déclenchement du retour sonore : à l'entrée dans l'état, puis rappel périodique
        if (state.audioFeedbackEnabled && isTargetActive) {
            val wasActive = state.isMeditatingState
            if (!wasActive || now - lastChimeTime >= CHIME_REPEAT_INTERVAL_MS) {
                val isConcentration = state.neurofeedbackTarget == NeurofeedbackTarget.CONCENTRATION
                MeditationTonePlayer.playTone(isConcentration)
                lastChimeTime = now
                if (!wasActive) {
                    addLog("Biofeedback ${state.neurofeedbackTarget.shortName} atteint (${percent.toInt()}% sur 30 s) — signal sonore.")
                }
            }
        }

        return percent to isTargetActive
    }

    fun setNeurofeedbackTarget(target: NeurofeedbackTarget) {
        meditationWindow.clear()
        _uiState.value = _uiState.value.copy(
            neurofeedbackTarget = target,
            isMeditatingState = false
        )
        addLog("Mode Neurofeedback activé : ${target.label}")
    }

    fun setAudioBiofeedbackMode(mode: AudioBiofeedbackMode) {
        _uiState.value = _uiState.value.copy(audioBiofeedbackMode = mode)
        if (mode == AudioBiofeedbackMode.CHIME) {
            MeditationTonePlayer.stopContinuousTone()
        }
        addLog("Mode sonore configuré sur : ${mode.label}")
    }

    fun toggleAudioFeedback() {
        val enabled = !_uiState.value.audioFeedbackEnabled
        if (!enabled) {
            meditationWindow.clear()
            MeditationTonePlayer.stopContinuousTone()
        }
        _uiState.value = _uiState.value.copy(audioFeedbackEnabled = enabled)
        addLog(if (enabled) "Biofeedback sonore activé." else "Biofeedback sonore désactivé.")
    }

    fun setMeditationSampleThreshold(threshold: Int) {
        _uiState.value = _uiState.value.copy(meditationSampleThreshold = threshold.coerceIn(1, 100))
    }

    fun setMeditationPercentThreshold(percent: Int) {
        _uiState.value = _uiState.value.copy(meditationPercentThreshold = percent.coerceIn(1, 100))
    }

    fun toggleDeviceExpanded(deviceAddress: String) {
        val current = _uiState.value.expandedDeviceAddress
        _uiState.value = _uiState.value.copy(
            expandedDeviceAddress = if (current == deviceAddress) null else deviceAddress
        )
    }

    fun setDeviceFilter(filter: EegDeviceType?) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
    }

    fun startScan() {
        bluetoothManager.startScan()
    }

    fun stopScan() {
        bluetoothManager.stopScan()
    }

    fun refreshPairedDevices() {
        bluetoothManager.refreshPairedDevices()
    }

    fun connect(deviceAddress: String) {
        _uiState.value = _uiState.value.copy(expandedDeviceAddress = deviceAddress)
        bluetoothManager.connectToDevice(deviceAddress)
    }

    fun disconnect() {
        bluetoothManager.disconnect()
        _uiState.value = _uiState.value.copy(isStreaming = false)
    }

    fun startAcquisition() {
        val success = bluetoothManager.startAcquisition()
        if (success) {
            _uiState.value = _uiState.value.copy(isStreaming = true)
        }
    }

    fun stopAcquisition() {
        val success = bluetoothManager.stopAcquisition()
        if (success) {
            _uiState.value = _uiState.value.copy(isStreaming = false)
        }
    }

    fun sendHexCommand(hexString: String) {
        val cleanHex = hexString.replace(" ", "")
        if ((cleanHex.length % 2) != 0) {
            addLog("Invalid hex string length.")
            return
        }
        val bytes = cleanHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        bluetoothManager.sendCommand(bytes)
    }

    fun clearLogs() {
        _uiState.value = _uiState.value.copy(logs = emptyList())
    }

    fun startRecording() {
        _uiState.value = _uiState.value.copy(
            isRecording = true,
            recordingStartTime = System.currentTimeMillis(),
            recordedSamples = emptyList(),
            lastExportedFile = null,
            lastExportedFormat = null
        )
        addLog("Démarrage de l'enregistrement de la session EEG...")
    }

    fun stopRecording() {
        _uiState.value = _uiState.value.copy(
            isRecording = false,
            showExportDialog = true
        )
        addLog("Fin de l'enregistrement (${_uiState.value.recordedSamples.size} échantillons capturés).")
    }

    fun exportSession(context: Context, format: ExportFormat) {
        val listToExport = if (_uiState.value.recordedSamples.isNotEmpty()) {
            _uiState.value.recordedSamples
        } else if (_uiState.value.telemetryHistory.isNotEmpty()) {
            _uiState.value.telemetryHistory
        } else if (_uiState.value.latestTelemetry != null) {
            listOfNotNull(_uiState.value.latestTelemetry)
        } else {
            emptyList()
        }

        val file = EegExporter.exportSession(
            context = context,
            telemetryList = listToExport,
            format = format
        )
        if (file != null) {
            _uiState.value = _uiState.value.copy(
                lastExportedFile = file,
                lastExportedFormat = format
            )
            addLog("Fichier ${format.extension.uppercase()} exporté (${listToExport.size} échantillons) : ${file.name}")
        } else {
            addLog("Échec de l'exportation du fichier.")
        }
    }

    fun exportSessionToUri(context: Context, uri: android.net.Uri, format: ExportFormat) {
        val listToExport = if (_uiState.value.recordedSamples.isNotEmpty()) {
            _uiState.value.recordedSamples
        } else if (_uiState.value.telemetryHistory.isNotEmpty()) {
            _uiState.value.telemetryHistory
        } else if (_uiState.value.latestTelemetry != null) {
            listOfNotNull(_uiState.value.latestTelemetry)
        } else {
            emptyList()
        }

        val success = EegExporter.exportToUri(context, uri, listToExport, format)
        if (success) {
            addLog("Session exportée avec succès vers la destination sélectionnée (${listToExport.size} échantillons).")
        } else {
            addLog("Échec de la sauvegarde vers la destination.")
        }
    }

    fun importSessionFromUri(context: Context, uri: android.net.Uri) {
        val imported = EegExporter.importSessionFromUri(context, uri)
        if (imported != null) {
            val (fileName, samples) = imported
            val rawList = samples.map { it.rawWave }
            val latest = samples.lastOrNull()
            _uiState.value = _uiState.value.copy(
                importedSessionName = fileName,
                importedSampleCount = samples.size,
                recordedSamples = samples,
                telemetryHistory = samples.takeLast(120),
                eSenseHistory = samples.takeLast(120),
                rawWaveHistory = rawList.takeLast(150),
                latestTelemetry = latest ?: _uiState.value.latestTelemetry
            )
            addLog("Session '$fileName' importée avec succès (${samples.size} échantillons).")
        } else {
            addLog("Impossible d'importer le fichier de session sélectionné.")
        }
    }

    private val aiMultiClient = AiMultiProviderClient()

    fun clearImportedSession() {
        _uiState.value = _uiState.value.copy(
            importedSessionName = null,
            importedSampleCount = 0
        )
    }

    fun setAiProvider(provider: AiProvider) {
        _uiState.value = _uiState.value.copy(selectedAiProvider = provider)
    }

    fun setAiDataSource(dataSource: AiDataSource) {
        _uiState.value = _uiState.value.copy(aiDataSource = dataSource)
    }

    fun setAiApiKey(provider: AiProvider, key: String) {
        val currentKeys = _uiState.value.aiApiKeys.toMutableMap()
        currentKeys[provider] = key
        _uiState.value = _uiState.value.copy(aiApiKeys = currentKeys)
    }

    fun sendChatMessage(userText: String) {
        if (userText.isBlank()) return
        val currentState = _uiState.value
        val history = currentState.chatHistory.toMutableList()
        val userMsg = ChatMessage(isUser = true, text = userText.trim())
        history.add(userMsg)

        _uiState.value = currentState.copy(
            chatHistory = history,
            isAiThinking = true
        )

        val apiKey = currentState.aiApiKeys[currentState.selectedAiProvider].orEmpty()

        viewModelScope.launch {
            addLog("Envoi de la requête à l'IA (${currentState.selectedAiProvider.displayName})...")
            val aiResponseText = aiMultiClient.sendMessage(
                provider = currentState.selectedAiProvider,
                apiKey = apiKey,
                hostIp = currentState.llmHostIp,
                port = currentState.llmPort,
                dataSource = currentState.aiDataSource,
                telemetry = currentState.latestTelemetry,
                recordedSamples = currentState.recordedSamples,
                userMessage = userText,
                conversationHistory = history,
                tranceContextSummary = buildTranceAiContext(currentState.trance),
            )

            val updatedHistory = _uiState.value.chatHistory.toMutableList()
            updatedHistory.add(ChatMessage(isUser = false, text = aiResponseText))

            _uiState.value = _uiState.value.copy(
                chatHistory = updatedHistory,
                isAiThinking = false,
                llmAnalysisResult = aiResponseText
            )
            addLog("Réponse reçue de l'IA (${currentState.selectedAiProvider.displayName}).")
        }
    }

    fun clearChatHistory() {
        _uiState.value = _uiState.value.copy(chatHistory = emptyList())
    }

    // =========================================================================
    // MODE TRANSE & AUTO-HYPNOSE (BOUCLE FERMÉE EEG <-> AUDIO STÉRÉO)
    // =========================================================================

    fun acknowledgeTranceSafety() {
        val ctx = getApplication<Application>().applicationContext
        TranceJournalStorage.setSafetyAcknowledged(ctx, true)
        _uiState.value = _uiState.value.copy(
            trance = _uiState.value.trance.copy(safetyDisclaimerAcknowledged = true),
        )
    }

    fun selectTranceProtocol(protocol: TranceProtocol) {
        val cur = _uiState.value.trance
        val updated = cur.copy(
            selectedProtocol = protocol,
            carrierFreqHz = protocol.defaultCarrierHz,
            currentBeatFreqHz = if (cur.isSessionActive) cur.currentBeatFreqHz else protocol.startBeatHz,
            drumEnabled = protocol.usesShamanicDrum,
            audioSupportLevel = 1.0f,
        )
        _uiState.value = _uiState.value.copy(trance = updated)
        if (updated.isAudioPlaying) {
            pushTranceAudioParams(updated)
        }
        addLog("Protocole Transe sélectionné : ${protocol.title}")
    }

    fun setTranceSessionDuration(minutes: Int) {
        _uiState.value = _uiState.value.copy(
            trance = _uiState.value.trance.copy(sessionDurationMinutes = minutes.coerceIn(5, 45)),
        )
    }

    fun setTranceCarrierFreq(hz: Float) {
        val updated = _uiState.value.trance.copy(carrierFreqHz = hz.coerceIn(100f, 200f))
        _uiState.value = _uiState.value.copy(trance = updated)
        if (updated.isAudioPlaying) pushTranceAudioParams(updated)
    }

    fun setTranceDrumEnabled(enabled: Boolean) {
        val updated = _uiState.value.trance.copy(drumEnabled = enabled)
        _uiState.value = _uiState.value.copy(trance = updated)
        if (updated.isAudioPlaying) pushTranceAudioParams(updated)
    }

    fun setTranceDrumVolume(vol: Float) {
        val updated = _uiState.value.trance.copy(drumVolume = vol.coerceIn(0f, 1f))
        _uiState.value = _uiState.value.copy(trance = updated)
        if (updated.isAudioPlaying) pushTranceAudioParams(updated)
    }

    fun setTranceBinauralVolume(vol: Float) {
        val updated = _uiState.value.trance.copy(binauralVolume = vol.coerceIn(0f, 1f))
        _uiState.value = _uiState.value.copy(trance = updated)
        if (updated.isAudioPlaying) pushTranceAudioParams(updated)
    }

    fun setTrancePinkNoiseEnabled(enabled: Boolean) {
        val updated = _uiState.value.trance.copy(pinkNoiseEnabled = enabled)
        _uiState.value = _uiState.value.copy(trance = updated)
        if (updated.isAudioPlaying) pushTranceAudioParams(updated)
    }

    fun setTranceMasterVolume(vol: Float) {
        val updated = _uiState.value.trance.copy(masterVolume = vol.coerceIn(0f, 1f))
        _uiState.value = _uiState.value.copy(trance = updated)
        if (updated.isAudioPlaying) pushTranceAudioParams(updated)
    }

    fun setTranceClosedLoopEnabled(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(
            trance = _uiState.value.trance.copy(closedLoopAdaptiveEnabled = enabled),
        )
    }

    fun setTranceCrossoverChimeEnabled(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(
            trance = _uiState.value.trance.copy(crossoverChimeEnabled = enabled),
        )
    }

    /**
     * Écoute / test direct du moteur audio stéréo (sans lancer le minuteur complet).
     */
    fun toggleTranceAudioPreview() {
        val cur = _uiState.value.trance
        if (cur.isAudioPlaying && !cur.isSessionActive) {
            TranceAudioEngine.stop()
            _uiState.value = _uiState.value.copy(
                trance = cur.copy(isAudioPlaying = false),
            )
            addLog("Aperçu audio stéréo Transe arrêté.")
        } else if (!cur.isSessionActive) {
            val beat = cur.selectedProtocol.targetBeatHz
            val updated = cur.copy(
                isAudioPlaying = true,
                currentBeatFreqHz = beat,
                audioSupportLevel = 1.0f,
            )
            _uiState.value = _uiState.value.copy(trance = updated)
            TranceAudioEngine.start(
                carrierHz = updated.carrierFreqHz,
                initialBeatHz = beat,
                drumEnabled = updated.drumEnabled,
                masterVolume = updated.masterVolume,
            )
            pushTranceAudioParams(updated)
            addLog("Aperçu audio stéréo Transe actif (${updated.selectedProtocol.shortTitle} @ ${String.format(Locale.US, "%.1f", beat)} Hz).")
        }
    }

    /**
     * Démarre une séance guidée complète en 4 phases :
     * 1. Calibration (60s) -> 2. Induction -> 3. Plateau / Transe -> 4. Ré-émergence (90s)
     */
    fun startTranceSession() {
        tranceTimerJob?.cancel()
        calibrationSamples.clear()
        lastCrossoverChimeMs = 0L
        dropoutSeconds = 0

        val cur = _uiState.value.trance
        val protocol = cur.selectedProtocol
        val updated = cur.copy(
            sessionPhase = TranceSessionPhase.CALIBRATION,
            isSessionActive = true,
            isAudioPlaying = true,
            elapsedSeconds = 0,
            phaseElapsedSeconds = 0,
            phaseRemainingSeconds = cur.calibrationDurationSeconds,
            currentBeatFreqHz = protocol.startBeatHz,
            audioSupportLevel = 1.0f,
            sustainedTranceSeconds = 0,
            baseline = TranceBaseline(),
            metricsHistory = emptyList(),
            crossoverCount = 0,
            peakDepthScore = 0,
            currentSessionMarkers = emptyList(),
            lastAutoSavedEntryId = null,
        )
        _uiState.value = _uiState.value.copy(trance = updated)

        TranceAudioEngine.start(
            carrierHz = updated.carrierFreqHz,
            initialBeatHz = protocol.startBeatHz,
            drumEnabled = false, // Pas de tambour pendant la calibration silencieuse
            masterVolume = updated.masterVolume,
        )
        pushTranceAudioParams(updated)
        addLog("Séance ${protocol.title} démarrée (${updated.sessionDurationMinutes} min) — Phase 1 : Calibration.")

        tranceTimerJob = viewModelScope.launch {
            while (isActive && _uiState.value.trance.isSessionActive) {
                delay(1000L)
                advanceTranceSessionOneSecond()
            }
        }
    }

    /**
     * Permet de passer manuellement à la phase suivante (ex. sauter la calibration ou déclencher la ré-émergence).
     */
    fun skipCurrentTrancePhase() {
        val cur = _uiState.value.trance
        if (!cur.isSessionActive) return

        val nextPhase = when (cur.sessionPhase) {
            TranceSessionPhase.CALIBRATION -> {
                val builtBaseline = TranceSignalAnalyzer.buildBaseline(calibrationSamples)
                addLog("Calibration validée (${builtBaseline.sampleCount} éch.) → Phase 2 : Induction.")
                transitionToPhase(cur.copy(baseline = builtBaseline), TranceSessionPhase.INDUCTION)
                return
            }
            TranceSessionPhase.INDUCTION -> TranceSessionPhase.EXPLORATION
            TranceSessionPhase.EXPLORATION -> TranceSessionPhase.RE_EMERGENCE
            TranceSessionPhase.RE_EMERGENCE -> TranceSessionPhase.COMPLETED
            else -> return
        }
        transitionToPhase(cur, nextPhase)
    }

    fun stopTranceSession(withReEmergence: Boolean = false) {
        val cur = _uiState.value.trance
        if (withReEmergence && cur.isSessionActive && cur.sessionPhase != TranceSessionPhase.RE_EMERGENCE) {
            transitionToPhase(cur, TranceSessionPhase.RE_EMERGENCE)
            addLog("Passage anticipé en phase de Ré-émergence sécurisée (90 s).")
            return
        }

        tranceTimerJob?.cancel()
        tranceTimerJob = null
        TranceAudioEngine.stop()

        val finalPhase = if (cur.elapsedSeconds >= 10) TranceSessionPhase.COMPLETED else TranceSessionPhase.IDLE
        val stoppedState = cur.copy(
            sessionPhase = finalPhase,
            isSessionActive = false,
            isAudioPlaying = false,
        )
        val finalState = if (finalPhase == TranceSessionPhase.COMPLETED && cur.lastAutoSavedEntryId == null) {
            autoSaveCompletedTranceSession(stoppedState)
        } else {
            stoppedState
        }
        _uiState.value = _uiState.value.copy(trance = finalState)
        addLog("Séance Transe / Hypnose arrêtée (${cur.elapsedSeconds} s).")
    }

    fun addTranceMarker(label: String = "Bascule ressentie") {
        val cur = _uiState.value.trance
        val m = cur.latestMetrics
        val marker = TranceMarker(
            elapsedSeconds = cur.elapsedSeconds,
            phase = cur.sessionPhase,
            label = label,
            depthScore = m.tranceDepthScore,
            thetaAlphaRatio = m.thetaAlphaRatio,
            aperiodicSlope = m.aperiodicSlope,
        )
        _uiState.value = _uiState.value.copy(
            trance = cur.copy(currentSessionMarkers = cur.currentSessionMarkers + marker),
        )
        addLog("Marqueur posé (${formatSeconds(cur.elapsedSeconds)}) : $label [Profondeur ${m.tranceDepthScore}%, Θ/α=${String.format(Locale.US, "%.2f", m.thetaAlphaRatio)}]")
    }

    fun updateDraftInducerNote(note: String) {
        _uiState.value = _uiState.value.copy(
            trance = _uiState.value.trance.copy(draftInducerNote = note),
        )
    }

    fun toggleDraftPhenomenologyTag(tag: String) {
        val cur = _uiState.value.trance
        val updatedTags = if (tag in cur.draftSelectedTags) {
            cur.draftSelectedTags - tag
        } else {
            cur.draftSelectedTags + tag
        }
        _uiState.value = _uiState.value.copy(
            trance = cur.copy(draftSelectedTags = updatedTags),
        )
    }

    private fun buildTranceJournalEntry(cur: TranceUiState): TranceJournalEntry {
        val hist = cur.metricsHistory
        val avgDepth = if (hist.isNotEmpty()) hist.map { it.tranceDepthScore }.average().toInt() else cur.latestMetrics.tranceDepthScore
        val avgRatio = if (hist.isNotEmpty()) hist.map { it.thetaAlphaRatio }.average().toFloat() else cur.latestMetrics.thetaAlphaRatio
        val avgSlope = if (hist.isNotEmpty()) hist.map { it.aperiodicSlope }.average().toFloat() else cur.latestMetrics.aperiodicSlope
        val avgEntropy = if (hist.isNotEmpty()) hist.map { it.spectralEntropy }.average().toFloat() else cur.latestMetrics.spectralEntropy

        return TranceJournalEntry(
            protocol = cur.selectedProtocol,
            durationSeconds = maxOf(cur.elapsedSeconds, hist.size),
            peakDepthScore = maxOf(cur.peakDepthScore, cur.latestMetrics.tranceDepthScore),
            avgDepthScore = avgDepth,
            crossoverCount = cur.crossoverCount,
            avgThetaAlphaRatio = avgRatio,
            avgAperiodicSlope = avgSlope,
            avgSpectralEntropy = avgEntropy,
            inducerNote = cur.draftInducerNote.trim(),
            phenomenologyTags = cur.draftSelectedTags.toList(),
            markers = cur.currentSessionMarkers,
        )
    }

    private fun autoSaveCompletedTranceSession(cur: TranceUiState): TranceUiState {
        val entry = buildTranceJournalEntry(cur)
        val newEntries = TranceSessionHistory.appendAndTrim(cur.journalEntries, entry)
        val ctx = getApplication<Application>().applicationContext
        TranceJournalStorage.saveEntries(ctx, newEntries)
        addLog(
            "Session de transe enregistrée automatiquement (${newEntries.size}/${TranceSessionHistory.MAX_SAVED_SESSIONS} conservées — ${entry.protocol.shortTitle}).",
        )
        return cur.copy(
            journalEntries = newEntries,
            lastAutoSavedEntryId = entry.id,
        )
    }

    fun saveTranceJournalEntry() {
        val cur = _uiState.value.trance
        val entry = buildTranceJournalEntry(cur)
        val wasUpdate = cur.lastAutoSavedEntryId != null && cur.journalEntries.any { it.id == cur.lastAutoSavedEntryId }
        val newEntries = TranceSessionHistory.upsertAndTrim(
            existing = cur.journalEntries,
            entry = entry,
            targetEntryId = cur.lastAutoSavedEntryId,
        )
        val ctx = getApplication<Application>().applicationContext
        TranceJournalStorage.saveEntries(ctx, newEntries)

        _uiState.value = _uiState.value.copy(
            trance = cur.copy(
                journalEntries = newEntries,
                lastAutoSavedEntryId = null,
                draftInducerNote = "",
                draftSelectedTags = emptySet(),
                sessionPhase = if (cur.sessionPhase == TranceSessionPhase.COMPLETED) TranceSessionPhase.IDLE else cur.sessionPhase,
            ),
        )
        if (wasUpdate) {
            addLog("Notes & ressentis enregistrés sur la dernière séance (${entry.protocol.shortTitle}).")
        } else {
            addLog("Séance & inducteurs enregistrés dans le Journal Transe (${entry.protocol.shortTitle}).")
        }
    }

    fun deleteTranceJournalEntry(entryId: Long) {
        val cur = _uiState.value.trance
        val remaining = cur.journalEntries.filterNot { it.id == entryId }
        val ctx = getApplication<Application>().applicationContext
        TranceJournalStorage.saveEntries(ctx, remaining)
        _uiState.value = _uiState.value.copy(
            trance = cur.copy(
                journalEntries = remaining,
                lastAutoSavedEntryId = if (cur.lastAutoSavedEntryId == entryId) null else cur.lastAutoSavedEntryId,
            ),
        )
    }

    /**
     * Envoie la signature EEG de transe + journal phénoménologique au fournisseur IA configuré.
     */
    fun analyzeTranceSignatureWithAi() {
        val t = _uiState.value.trance
        val prompt = buildString {
            append("Analyse ma signature EEG de transe / auto-hypnose et mes séances enregistrées. ")
            append("Identifie mes meilleurs marqueurs de bascule (ratio Theta/Alpha, lâcher-prise frontal, pente apériodique 1/f, entropie) ")
            append("et propose des réglages précis (protocole, porteuse binaurale, cadence tambour, inducteur personnel) pour faciliter l'auto-induction.")
            if (t.draftInducerNote.isNotBlank()) {
                append(" Note actuelle d'inducteur : \"${t.draftInducerNote.trim()}\".")
            }
        }
        sendChatMessage(prompt)
    }

    private fun buildTranceAiContext(t: TranceUiState): String {
        val m = t.latestMetrics
        val sb = StringBuilder()
        sb.appendLine("- Protocole actif: ${t.selectedProtocol.title} (${t.selectedProtocol.scientificBasis})")
        sb.appendLine("- Phase: ${t.sessionPhase.title} | Fréquence de conduite: ${String.format(Locale.US, "%.2f", t.currentBeatFreqHz)} Hz | Porteuse: ${t.carrierFreqHz.toInt()} Hz | Soutien audio: ${(t.audioSupportLevel * 100).toInt()}%")
        sb.appendLine("- Biomarqueurs actuels: Profondeur=${m.tranceDepthScore}/100, Ratio Theta/Alpha=${String.format(Locale.US, "%.2f", m.thetaAlphaRatio)} (Crossover=${m.isCrossoverActive}), Lâcher-prise frontal=${m.frontalLettingGoIndex}/100, Pente 1/f=${String.format(Locale.US, "%.2f", m.aperiodicSlope)}, Entropie spectrale=${String.format(Locale.US, "%.2f", m.spectralEntropy)}")
        if (t.baseline.isCalibrated) {
            sb.appendLine("- Baseline calibrée (${t.baseline.sampleCount} éch.): Theta/Alpha=${String.format(Locale.US, "%.2f", t.baseline.thetaAlphaRatio)}, Pente 1/f=${String.format(Locale.US, "%.2f", t.baseline.aperiodicSlope)}, Entropie=${String.format(Locale.US, "%.2f", t.baseline.spectralEntropy)}")
        }
        if (t.currentSessionMarkers.isNotEmpty()) {
            sb.appendLine("- Marqueurs de bascule de la séance (${t.currentSessionMarkers.size}):")
            t.currentSessionMarkers.takeLast(5).forEach { mk ->
                sb.appendLine("  * [${formatSeconds(mk.elapsedSeconds)}] ${mk.label} (Profondeur=${mk.depthScore}%, Θ/α=${String.format(Locale.US, "%.2f", mk.thetaAlphaRatio)}, 1/f=${String.format(Locale.US, "%.2f", mk.aperiodicSlope)})")
            }
        }
        if (t.journalEntries.isNotEmpty()) {
            sb.appendLine("- Historique récent du Journal Transe (${t.journalEntries.size} séances):")
            t.journalEntries.take(5).forEach { e ->
                sb.appendLine("  * ${e.protocol.shortTitle} (${e.durationSeconds / 60}m): Pic=${e.peakDepthScore}%, Moy=${e.avgDepthScore}%, Crossovers=${e.crossoverCount}, Θ/α=${String.format(Locale.US, "%.2f", e.avgThetaAlphaRatio)}, 1/f=${String.format(Locale.US, "%.2f", e.avgAperiodicSlope)}, Ressentis=[${e.phenomenologyTags.joinToString()}], Inducteur=\"${e.inducerNote}\"")
            }
        }
        return sb.toString().trim()
    }

    private fun processTranceTelemetry(telemetry: EegTelemetry, cur: TranceUiState): TranceUiState {
        val now = telemetry.timestamp
        // Échantillonner les bandes FFT ~1 fois par seconde (évite la surcharge sur les trames 512 Hz)
        if (now - lastMetricsSampleMs < 750L && cur.metricsHistory.isNotEmpty()) {
            return cur
        }
        lastMetricsSampleMs = now

        val metrics = TranceSignalAnalyzer.analyze(
            telemetry = telemetry,
            baseline = cur.baseline.takeIf { it.isCalibrated },
            currentBeatFreqHz = cur.currentBeatFreqHz,
            audioSupportLevel = cur.audioSupportLevel,
        )

        var newBaseline = cur.baseline
        if (cur.isSessionActive && cur.sessionPhase == TranceSessionPhase.CALIBRATION && telemetry.isHeadsetConnected) {
            calibrationSamples.add(metrics)
            newBaseline = TranceSignalAnalyzer.buildBaseline(calibrationSamples)
        }

        var newCrossoverCount = cur.crossoverCount
        if (metrics.isCrossoverActive && !cur.latestMetrics.isCrossoverActive && cur.isSessionActive) {
            if (now - lastCrossoverChimeMs >= CROSSOVER_CHIME_COOLDOWN_MS) {
                newCrossoverCount++
                lastCrossoverChimeMs = now
                if (cur.crossoverChimeEnabled && cur.sessionPhase != TranceSessionPhase.CALIBRATION) {
                    TranceAudioEngine.triggerCrossoverChime()
                }
            }
        }

        val updatedHistory = (cur.metricsHistory + metrics).takeLast(180)
        val newPeak = if (cur.isSessionActive) maxOf(cur.peakDepthScore, metrics.tranceDepthScore) else cur.peakDepthScore

        val updated = cur.copy(
            baseline = newBaseline,
            latestMetrics = metrics,
            metricsHistory = updatedHistory,
            crossoverCount = newCrossoverCount,
            peakDepthScore = newPeak,
        )

        if (updated.isAudioPlaying) {
            pushTranceAudioParams(updated)
        }
        return updated
    }

    private fun advanceTranceSessionOneSecond() {
        val cur = _uiState.value.trance
        if (!cur.isSessionActive) return

        val totalSec = cur.sessionDurationMinutes * 60
        val calSec = cur.calibrationDurationSeconds
        val reEmSec = cur.reEmergenceDurationSeconds
        val activeBodySec = (totalSec - calSec - reEmSec).coerceAtLeast(120)
        val inductionSec = (activeBodySec * 0.35f).toInt().coerceIn(60, 360)
        val explorationSec = (activeBodySec - inductionSec).coerceAtLeast(60)

        val newElapsed = cur.elapsedSeconds + 1
        val newPhaseElapsed = cur.phaseElapsedSeconds + 1
        val protocol = cur.selectedProtocol
        val m = cur.latestMetrics
        val hasLiveEeg = _uiState.value.latestTelemetry?.isHeadsetConnected == true

        var nextPhase = cur.sessionPhase
        var nextPhaseElapsed = newPhaseElapsed
        var phaseDuration = when (cur.sessionPhase) {
            TranceSessionPhase.CALIBRATION -> calSec
            TranceSessionPhase.INDUCTION -> inductionSec
            TranceSessionPhase.EXPLORATION -> explorationSec
            TranceSessionPhase.RE_EMERGENCE -> reEmSec
            else -> 1
        }

        // Transitions automatiques de phase
        if (newPhaseElapsed >= phaseDuration) {
            when (cur.sessionPhase) {
                TranceSessionPhase.CALIBRATION -> {
                    val built = TranceSignalAnalyzer.buildBaseline(calibrationSamples)
                    nextPhase = TranceSessionPhase.INDUCTION
                    nextPhaseElapsed = 0
                    phaseDuration = inductionSec
                    addLog("Calibration terminée (Θ/α=${String.format(Locale.US, "%.2f", built.thetaAlphaRatio)}, 1/f=${String.format(Locale.US, "%.2f", built.aperiodicSlope)}) → Descente Alpha→Theta.")
                }
                TranceSessionPhase.INDUCTION -> {
                    nextPhase = TranceSessionPhase.EXPLORATION
                    nextPhaseElapsed = 0
                    phaseDuration = explorationSec
                    addLog("Phase 3 : Plateau / Exploration active (${explorationSec / 60} min).")
                }
                TranceSessionPhase.EXPLORATION -> {
                    nextPhase = TranceSessionPhase.RE_EMERGENCE
                    nextPhaseElapsed = 0
                    phaseDuration = reEmSec
                    addLog("Phase 4 : Ré-émergence douce vers 13,5 Hz (${reEmSec} s).")
                }
                TranceSessionPhase.RE_EMERGENCE -> {
                    TranceAudioEngine.triggerReEmergenceChime()
                    viewModelScope.launch {
                        delay(2600L)
                        TranceAudioEngine.stop()
                    }
                    tranceTimerJob?.cancel()
                    tranceTimerJob = null
                    val completedState = cur.copy(
                        sessionPhase = TranceSessionPhase.COMPLETED,
                        isSessionActive = false,
                        isAudioPlaying = false,
                        elapsedSeconds = newElapsed,
                        phaseElapsedSeconds = reEmSec,
                        phaseRemainingSeconds = 0,
                    )
                    val savedState = autoSaveCompletedTranceSession(completedState)
                    _uiState.value = _uiState.value.copy(trance = savedState)
                    addLog("Séance Transe / Hypnose terminée et sauvegardée automatiquement.")
                    return
                }
                else -> {}
            }
        }

        // Calcul de la fréquence de conduite adaptative en boucle fermée
        var newBeatHz = cur.currentBeatFreqHz
        var newSupportGain = cur.audioSupportLevel
        var newSustained = cur.sustainedTranceSeconds

        when (nextPhase) {
            TranceSessionPhase.CALIBRATION -> {
                newBeatHz = protocol.startBeatHz
                newSupportGain = 0.18f // Ambiance très discrète sans battement actif
            }
            TranceSessionPhase.INDUCTION -> {
                val progress = (nextPhaseElapsed.toFloat() / inductionSec.toFloat()).coerceIn(0f, 1f)
                val scheduledBeat = protocol.startBeatHz + (protocol.targetBeatHz - protocol.startBeatHz) * progress
                if (cur.closedLoopAdaptiveEnabled && hasLiveEeg) {
                    // Descente adaptative : si lâcher-prise bon -> descend plus vite vers cible ; si HighBeta élevé -> stabilise
                    val step = when {
                        m.frontalLettingGoIndex >= 60 || m.isCrossoverActive -> -0.08f
                        m.frontalLettingGoIndex >= 42 -> -0.03f
                        else -> +0.02f // Mentation active : ralentit la descente pour raccrocher le sujet
                    }
                    val targetAdapted = (cur.currentBeatFreqHz + step)
                        .coerceIn(protocol.targetBeatHz, protocol.startBeatHz)
                    newBeatHz = (targetAdapted * 0.7f + scheduledBeat * 0.3f)
                } else {
                    newBeatHz = scheduledBeat
                }
                newSupportGain = 1.0f
            }
            TranceSessionPhase.EXPLORATION -> {
                // Maintien fin autour de la fréquence cible (±0.35 Hz selon la profondeur EEG)
                val microShift = if (cur.closedLoopAdaptiveEnabled && hasLiveEeg) {
                    ((50 - m.tranceDepthScore) / 100f) * 0.5f
                } else {
                    0f
                }
                val targetHold = (protocol.targetBeatHz + microShift).coerceIn(3.8f, 6.5f)
                newBeatHz = cur.currentBeatFreqHz * 0.85f + targetHold * 0.15f

                // Mode Auto-Induction (Sombrun) : estompage progressif dès que l'état est stabilisé
                if (protocol.usesAutoFadeOut) {
                    val inState = if (hasLiveEeg) m.isTranceZone else (nextPhaseElapsed >= 45)
                    if (inState) {
                        newSustained++
                        dropoutSeconds = 0
                        if (newSustained >= 45) {
                            // Estompage très doux de 1.0 -> 0.06 sur ~45 secondes
                            newSupportGain = (cur.audioSupportLevel - 0.02f).coerceAtLeast(0.06f)
                        }
                    } else {
                        dropoutSeconds++
                        if (dropoutSeconds >= 10) {
                            // Remontée douce du soutien sonore si décrochage > 10 s
                            newSupportGain = (cur.audioSupportLevel + 0.035f).coerceAtMost(0.95f)
                            newSustained = maxOf(0, newSustained - 2)
                        }
                    }
                } else {
                    if (m.isTranceZone) newSustained++
                    newSupportGain = 1.0f
                }
            }
            TranceSessionPhase.RE_EMERGENCE -> {
                val progress = (nextPhaseElapsed.toFloat() / reEmSec.toFloat()).coerceIn(0f, 1f)
                newBeatHz = protocol.targetBeatHz + (13.5f - protocol.targetBeatHz) * progress
                newSupportGain = (0.55f + 0.30f * progress).coerceIn(0.4f, 0.85f)
            }
            else -> {}
        }

        val updated = cur.copy(
            sessionPhase = nextPhase,
            elapsedSeconds = newElapsed,
            phaseElapsedSeconds = nextPhaseElapsed,
            phaseRemainingSeconds = (phaseDuration - nextPhaseElapsed).coerceAtLeast(0),
            currentBeatFreqHz = newBeatHz,
            audioSupportLevel = newSupportGain,
            sustainedTranceSeconds = newSustained,
        )
        _uiState.value = _uiState.value.copy(trance = updated)
        pushTranceAudioParams(updated)
    }

    private fun transitionToPhase(cur: TranceUiState, targetPhase: TranceSessionPhase) {
        val totalSec = cur.sessionDurationMinutes * 60
        val calSec = cur.calibrationDurationSeconds
        val reEmSec = cur.reEmergenceDurationSeconds
        val activeBodySec = (totalSec - calSec - reEmSec).coerceAtLeast(120)
        val inductionSec = (activeBodySec * 0.35f).toInt().coerceIn(60, 360)
        val explorationSec = (activeBodySec - inductionSec).coerceAtLeast(60)

        if (targetPhase == TranceSessionPhase.COMPLETED) {
            stopTranceSession(withReEmergence = false)
            return
        }

        val phaseDur = when (targetPhase) {
            TranceSessionPhase.CALIBRATION -> calSec
            TranceSessionPhase.INDUCTION -> inductionSec
            TranceSessionPhase.EXPLORATION -> explorationSec
            TranceSessionPhase.RE_EMERGENCE -> reEmSec
            else -> 0
        }
        val updated = cur.copy(
            sessionPhase = targetPhase,
            phaseElapsedSeconds = 0,
            phaseRemainingSeconds = phaseDur,
        )
        _uiState.value = _uiState.value.copy(trance = updated)
        pushTranceAudioParams(updated)
    }

    private fun pushTranceAudioParams(t: TranceUiState) {
        val m = t.latestMetrics
        val phase = t.sessionPhase

        // Pendant la calibration ou la ré-émergence, on coupe le tambour
        val drumActive = t.drumEnabled &&
            phase != TranceSessionPhase.CALIBRATION &&
            phase != TranceSessionPhase.RE_EMERGENCE

        // Mixage dynamique des nappes Alpha / Theta piloté par l'EEG (protocole Gruzelier / Jensen)
        val thetaWeight = (m.thetaAlphaRatio / 1.4f).coerceIn(0.15f, 1.0f)
        val alphaWeight = (1.15f - thetaWeight * 0.65f).coerceIn(0.20f, 0.90f)

        val isAlphaThetaMode = t.selectedProtocol == TranceProtocol.ALPHA_THETA_CROSSOVER
        val alphaPadLvl = if (phase == TranceSessionPhase.CALIBRATION) 0.15f else (if (isAlphaThetaMode) 0.58f else 0.25f) * alphaWeight
        val thetaPadLvl = if (phase == TranceSessionPhase.CALIBRATION) 0.05f else (if (isAlphaThetaMode) 0.72f else 0.35f) * thetaWeight

        val binauralLvl = if (phase == TranceSessionPhase.CALIBRATION) 0.0f else t.binauralVolume
        val pinkLvl = if (t.pinkNoiseEnabled) 0.10f else 0.0f

        TranceAudioEngine.updateClosedLoopParams(
            carrierHz = t.carrierFreqHz,
            beatHz = t.currentBeatFreqHz,
            drumEnabled = drumActive,
            drumLevel = t.drumVolume,
            binauralLevel = binauralLvl,
            alphaPadLevel = alphaPadLvl,
            thetaPadLevel = thetaPadLvl,
            pinkNoiseLevel = pinkLvl,
            supportGain = t.audioSupportLevel,
            masterVolume = t.masterVolume,
        )
    }

    private fun formatSeconds(sec: Int): String {
        val m = sec / 60
        val s = sec % 60
        return String.format(Locale.US, "%02d:%02d", m, s)
    }

    override fun onCleared() {
        val cur = _uiState.value.trance
        if (cur.isSessionActive && cur.elapsedSeconds >= 10 && cur.lastAutoSavedEntryId == null) {
            val entry = buildTranceJournalEntry(cur)
            val newEntries = TranceSessionHistory.appendAndTrim(cur.journalEntries, entry)
            TranceJournalStorage.saveEntries(getApplication<Application>().applicationContext, newEntries)
        }
        super.onCleared()
        tranceTimerJob?.cancel()
        TranceAudioEngine.stop()
        MeditationTonePlayer.stopContinuousTone()
    }

    fun shareExportedFile(context: Context) {
        val file = _uiState.value.lastExportedFile
        val format = _uiState.value.lastExportedFormat
        if ((file != null) && (format != null)) {
            EegExporter.shareFile(context, file, format.mimeType)
        }
    }

    fun dismissExportDialog() {
        _uiState.value = _uiState.value.copy(showExportDialog = false)
    }

    fun setLlmHostIp(ip: String) {
        _uiState.value = _uiState.value.copy(llmHostIp = ip)
    }

    fun setLlmPort(portString: String) {
        val port = portString.toIntOrNull() ?: 1234
        _uiState.value = _uiState.value.copy(llmPort = port)
    }

    fun setLlmPromptText(text: String) {
        _uiState.value = _uiState.value.copy(llmPromptText = text)
    }

    fun analyzeWithLlm() {
        val currentState = _uiState.value
        val client = LmStudioClient(hostIp = currentState.llmHostIp, port = currentState.llmPort)
        _uiState.value = currentState.copy(isLlmAnalyzing = true, llmAnalysisResult = null)

        viewModelScope.launch {
            addLog("Connexion au LLM local (LM Studio @ ${currentState.llmHostIp}:${currentState.llmPort})...")
            val result = client.analyzeEeg(currentState.latestTelemetry, currentState.llmPromptText)
            _uiState.value = _uiState.value.copy(
                isLlmAnalyzing = false,
                llmAnalysisResult = result
            )
            addLog("Analyse LLM terminée.")
        }
    }

    private fun addLog(message: String) {
        val current = _uiState.value.logs.toMutableList()
        current.add(0, message)
        if (current.size > 100) {
            current.removeAt(current.lastIndex)
        }
        _uiState.value = _uiState.value.copy(logs = current)
    }
}
