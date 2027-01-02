package io.github.quarkgluant.mybrainlive.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.quarkgluant.mybrainlive.bluetooth.EegUiState
import io.github.quarkgluant.mybrainlive.bluetooth.EegViewModel
import io.github.quarkgluant.mybrainlive.trance.PhenomenologyCatalog
import io.github.quarkgluant.mybrainlive.trance.TranceJournalEntry
import io.github.quarkgluant.mybrainlive.trance.TranceMarker
import io.github.quarkgluant.mybrainlive.trance.TranceMetrics
import io.github.quarkgluant.mybrainlive.trance.TranceProtocol
import io.github.quarkgluant.mybrainlive.trance.TranceSessionHistory
import io.github.quarkgluant.mybrainlive.trance.TranceSessionPhase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TranceBiofeedbackScreen(
    uiState: EegUiState,
    viewModel: EegViewModel,
    onOpenAiTab: () -> Unit,
) {
    val trance = uiState.trance
    val hasLiveEeg = uiState.latestTelemetry?.isHeadsetConnected == true
    var showAudioMixer by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // 1. Précautions & Casque Stéréo
        if (!trance.safetyDisclaimerAcknowledged) {
            item {
                TranceSafetyCard(onAcknowledge = { viewModel.acknowledgeTranceSafety() })
            }
        } else {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Headphones,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Casque stéréo requis pour les battements binauraux • Pratiquer assis ou allongé, yeux fermés.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        EducationalHelpButton(topic = EducationalTopics.TRANCE_HYPNOSIS)
                    }
                }
            }
        }

        // 2. Sélecteur de Protocole Scientifique
        item {
            TranceProtocolCard(
                selectedProtocol = trance.selectedProtocol,
                onSelectProtocol = { viewModel.selectTranceProtocol(it) },
            )
        }

        // 3. Contrôleur de Séance en 4 Phases + Boucle Fermée
        item {
            TranceSessionControllerCard(
                uiState = uiState,
                hasLiveEeg = hasLiveEeg,
                viewModel = viewModel,
            )
        }

        // 4. Zone Tactile Yeux Fermés (Double-Tap Marqueur de Bascule)
        if (trance.isSessionActive || trance.currentSessionMarkers.isNotEmpty()) {
            item {
                EyesClosedMarkerZoneCard(
                    isSessionActive = trance.isSessionActive,
                    markers = trance.currentSessionMarkers,
                    onAddMarker = { label -> viewModel.addTranceMarker(label) },
                )
            }
        }

        // 5. Biomarqueurs Scientifiques en Temps Réel & Signature EEG
        item {
            TranceBiomarkersCard(
                uiState = uiState,
                hasLiveEeg = hasLiveEeg,
            )
        }

        // 6. Mixeur Audio Stéréo en Boucle Fermée (Binaural, Tambour 4Hz, Bruit rose)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAudioMixer = !showAudioMixer },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = Color(0xFF00E5FF),
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Mixeur Audio Stéréo & Boucle Fermée",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Porteuse ${trance.carrierFreqHz.toInt()} Hz • Tempo ${String.format(Locale.US, "%.1f", trance.currentBeatFreqHz)} Hz • ${if (trance.drumEnabled) "Tambour ON" else "Tambour OFF"}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = if (showAudioMixer) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                        )
                    }

                    AnimatedVisibility(visible = showAudioMixer) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Boucle fermée adaptative (EEG → Tempo)", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text("Adapte la descente au lâcher-prise frontal", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = trance.closedLoopAdaptiveEnabled,
                                    onCheckedChange = { viewModel.setTranceClosedLoopEnabled(it) },
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Micro-carillon doux au Crossover Θ > α", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text("Signal discret non intrusif (cooldown 15 s)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = trance.crossoverChimeEnabled,
                                    onCheckedChange = { viewModel.setTranceCrossoverChimeEnabled(it) },
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Tambour chamanique synthétisé (~4–4,5 Hz)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = trance.drumEnabled,
                                    onCheckedChange = { viewModel.setTranceDrumEnabled(it) },
                                )
                            }

                            if (trance.drumEnabled) {
                                Text(
                                    text = "Niveau Tambour : ${(trance.drumVolume * 100).toInt()}%",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Slider(
                                    value = trance.drumVolume,
                                    onValueChange = { viewModel.setTranceDrumVolume(it) },
                                    valueRange = 0f..1f,
                                )
                            }

                            Text(
                                text = "Porteuse Binaurale (Sombrun 100–200 Hz) : ${trance.carrierFreqHz.toInt()} Hz",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                value = trance.carrierFreqHz,
                                onValueChange = { viewModel.setTranceCarrierFreq(it) },
                                valueRange = 100f..200f,
                            )

                            Text(
                                text = "Niveau Battement Binaural : ${(trance.binauralVolume * 100).toInt()}%",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                value = trance.binauralVolume,
                                onValueChange = { viewModel.setTranceBinauralVolume(it) },
                                valueRange = 0f..1f,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Bruit rose doux (découplage perceptif)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = trance.pinkNoiseEnabled,
                                    onCheckedChange = { viewModel.setTrancePinkNoiseEnabled(it) },
                                )
                            }

                            Text(
                                text = "Volume Général Stéréo : ${(trance.masterVolume * 100).toInt()}%",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                value = trance.masterVolume,
                                onValueChange = { viewModel.setTranceMasterVolume(it) },
                                valueRange = 0.05f..1f,
                            )
                        }
                    }
                }
            }
        }

        // 7. Journal Phénoménologique, Inducteurs & Analyse IA
        item {
            TranceJournalDraftCard(
                uiState = uiState,
                viewModel = viewModel,
                onAnalyzeAi = {
                    viewModel.analyzeTranceSignatureWithAi()
                    onOpenAiTab()
                },
            )
        }

        // 8. Historique des 5 dernières séances enregistrées automatiquement
        if (trance.journalEntries.isNotEmpty()) {
            item {
                Text(
                    text = "5 dernières séances enregistrées (${trance.journalEntries.size}/${TranceSessionHistory.MAX_SAVED_SESSIONS})",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
            items(trance.journalEntries, key = { it.id }) { entry ->
                TranceJournalHistoryItem(
                    entry = entry,
                    onDelete = { viewModel.deleteTranceJournalEntry(entry.id) },
                )
            }
        }
    }
}

@Composable
private fun TranceSafetyCard(onAcknowledge: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Précautions & Bon Usage",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                EducationalHelpButton(topic = EducationalTopics.TRANCE_HYPNOSIS)
            }
            Text(
                text = "• Utilisez un casque audio stéréo (obligatoire pour les battements binauraux).\n" +
                    "• Pratiquez assis ou allongé dans un environnement calme, jamais en conduisant ni en opérant une machine.\n" +
                    "• Déconseillé sans avis médical en cas d'antécédents d'épilepsie ou de troubles dissociatifs/psychotiques non suivis.",
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Button(
                onClick = onAcknowledge,
                modifier = Modifier.align(Alignment.End),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Text("J'ai compris", fontSize = 12.sp, maxLines = 1, softWrap = false)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranceProtocolCard(
    selectedProtocol: TranceProtocol,
    onSelectProtocol: (TranceProtocol) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Default.SelfImprovement,
                        contentDescription = null,
                        tint = Color(0xFFE879F9),
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Protocole d'Induction",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                EducationalHelpButton(topic = EducationalTopics.TRANCE_HYPNOSIS)
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TranceProtocol.entries.forEach { protocol ->
                    val isSelected = selectedProtocol == protocol
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectProtocol(protocol) },
                        label = {
                            Text(
                                text = protocol.shortTitle,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = selectedProtocol.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Réf. : ${selectedProtocol.scientificBasis}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = selectedProtocol.description,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranceSessionControllerCard(
    uiState: EegUiState,
    hasLiveEeg: Boolean,
    viewModel: EegViewModel,
) {
    val trance = uiState.trance
    val phase = trance.sessionPhase

    val phaseColor = when (phase) {
        TranceSessionPhase.CALIBRATION -> Color(0xFF38BDF8)
        TranceSessionPhase.INDUCTION -> Color(0xFFA855F7)
        TranceSessionPhase.EXPLORATION -> Color(0xFF10B981)
        TranceSessionPhase.RE_EMERGENCE -> Color(0xFFFFB300)
        TranceSessionPhase.COMPLETED -> Color(0xFF22C55E)
        TranceSessionPhase.IDLE -> MaterialTheme.colorScheme.primary
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header & Phase Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Séance Guidée (4 Phases)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${phase.title} — ${phase.subtitle}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = phaseColor.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = if (trance.isSessionActive) {
                            "${formatMinSec(trance.elapsedSeconds)} / ${trance.sessionDurationMinutes}:00"
                        } else if (trance.isAudioPlaying) {
                            "APERÇU AUDIO"
                        } else {
                            if (hasLiveEeg) "EEG ACTIF" else "AUDIO SEUL"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = phaseColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            // 4-Phase Stepper Bar
            val orderedPhases = listOf(
                TranceSessionPhase.CALIBRATION to "1. Calib.",
                TranceSessionPhase.INDUCTION to "2. Induct.",
                TranceSessionPhase.EXPLORATION to "3. Transe",
                TranceSessionPhase.RE_EMERGENCE to "4. Retour",
            )
            val currentIdx = orderedPhases.indexOfFirst { it.first == phase }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                orderedPhases.forEachIndexed { idx, (_, shortLabel) ->
                    val isDone = phase == TranceSessionPhase.COMPLETED || (currentIdx > idx)
                    val isCurrent = currentIdx == idx
                    val barColor = when {
                        isCurrent -> phaseColor
                        isDone -> Color(0xFF10B981)
                        else -> MaterialTheme.colorScheme.surfaceContainerHighest
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(barColor),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = shortLabel,
                            fontSize = 9.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCurrent || isDone) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Duration selector when IDLE/COMPLETED
            if (!trance.isSessionActive) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Durée :",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                    listOf(10, 15, 25).forEach { mins ->
                        FilterChip(
                            selected = trance.sessionDurationMinutes == mins,
                            onClick = { viewModel.setTranceSessionDuration(mins) },
                            label = {
                                Text(
                                    text = "$mins min",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            },
                        )
                    }
                }
            } else {
                // Active session live acoustic telemetry bar
                Surface(
                    color = Color(0xFF0B132B),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Tempo : ${String.format(Locale.US, "%.2f", trance.currentBeatFreqHz)} Hz",
                                color = Color(0xFF00E5FF),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reste : ${formatMinSec(trance.phaseRemainingSeconds)}",
                                color = Color(0xFFCBD5E1),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }

                        if (trance.selectedProtocol.usesAutoFadeOut) {
                            val supportPct = (trance.audioSupportLevel * 100).toInt()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (supportPct < 90) {
                                        "✨ Estompage Auto-Induction actif (${trance.sustainedTranceSeconds} s)"
                                    } else {
                                        "Soutien sonore initial (estompage après 45 s en transe)"
                                    },
                                    color = Color(0xFFFDE047),
                                    fontSize = 10.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "$supportPct%",
                                    color = Color(0xFFFDE047),
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { trance.audioSupportLevel.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = Color(0xFFFDE047),
                            )
                        }
                    }
                }
            }

            // Primary action buttons
            if (!trance.isSessionActive) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { viewModel.startTranceSession() },
                        modifier = Modifier.weight(1.3f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Démarrer la séance",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = { viewModel.toggleTranceAudioPreview() },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = if (trance.isAudioPlaying) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (trance.isAudioPlaying) "Stop son" else "Écouter",
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedButton(
                        onClick = { viewModel.skipCurrentTrancePhase() },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Suiv.", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    if (phase != TranceSessionPhase.RE_EMERGENCE) {
                        OutlinedButton(
                            onClick = { viewModel.stopTranceSession(withReEmergence = true) },
                            modifier = Modifier.weight(1.1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        ) {
                            Text("Retour 90s", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Button(
                        onClick = { viewModel.stopTranceSession(withReEmergence = false) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Arrêter", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun EyesClosedMarkerZoneCard(
    isSessionActive: Boolean,
    markers: List<TranceMarker>,
    onAddMarker: (String) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (isSessionActive) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF1E1B4B), Color(0xFF311042)),
                            ),
                        )
                        .border(1.dp, Color(0xFFE879F9).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = { onAddMarker("Bascule ressentie (double-tap)") },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            tint = Color(0xFFFDE047),
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Double-tapez ici (yeux fermés) pour marquer une bascule",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Horodate la signature EEG exacte (Θ/α, 1/f, Profondeur)",
                            color = Color(0xFFCBD5E1),
                            fontSize = 10.sp,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("Inducteur", "Mouvement", "Imagerie", "Distorsion").forEach { quickLabel ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1E293B),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onAddMarker(quickLabel) },
                        ) {
                            Text(
                                text = "+ $quickLabel",
                                color = Color(0xFF38BDF8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (markers.isNotEmpty()) {
                Text(
                    text = "Marqueurs de bascule (${markers.size}) :",
                    color = Color(0xFFFDE047),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                markers.takeLast(4).reversed().forEach { mk ->
                    Text(
                        text = "• [${formatMinSec(mk.elapsedSeconds)}] ${mk.label} — Prof. ${mk.depthScore}%, Θ/α=${String.format(Locale.US, "%.2f", mk.thetaAlphaRatio)}, 1/f=${String.format(Locale.US, "%.2f", mk.aperiodicSlope)}",
                        color = Color(0xFFE2E8F0),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranceBiomarkersCard(
    uiState: EegUiState,
    hasLiveEeg: Boolean,
) {
    val trance = uiState.trance
    val m = trance.latestMetrics
    val baseline = trance.baseline

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Biomarqueurs EEG de Transe",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasLiveEeg) "Signal Live" else "En attente EEG",
                    fontSize = 10.sp,
                    color = if (hasLiveEeg) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            // Bandeau horizontal fixe de statut Crossover (hauteur constante, ne saute jamais)
            val crossoverBg = if (m.isCrossoverActive) {
                Color(0xFF10B981).copy(alpha = 0.20f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
            val crossoverTextColor = if (m.isCrossoverActive) {
                Color(0xFF10B981)
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(
                color = crossoverBg,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (m.isCrossoverActive) {
                            "✨ CROSSOVER Θ > α ACTIF"
                        } else {
                            "Crossover Θ > α : en attente"
                        },
                        color = crossoverTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Θ/α = ${String.format(Locale.US, "%.2f", m.thetaAlphaRatio)}",
                        color = crossoverTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            // Composite Depth Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Profondeur : ${m.tranceDepthScore} / 100",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (m.isTranceZone) Color(0xFF10B981) else Color(0xFF38BDF8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pic ${trance.peakDepthScore}% • Crossovers ${trance.crossoverCount}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            LinearProgressIndicator(
                progress = { m.tranceDepthScore / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (m.isTranceZone) Color(0xFF10B981) else Color(0xFF38BDF8),
            )

            // 4 Scientific Metric Tiles (2x2 grid)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BiomarkerTile(
                    title = "Ratio Θ / α",
                    value = String.format(Locale.US, "%.2f", m.thetaAlphaRatio),
                    subtitle = if (baseline.isCalibrated) {
                        "Base: ${String.format(Locale.US, "%.2f", baseline.thetaAlphaRatio)}"
                    } else {
                        "Seuil Crossover ≥ 1.0"
                    },
                    accentColor = Color(0xFF00E5FF),
                    modifier = Modifier.weight(1f),
                )
                BiomarkerTile(
                    title = "Lâcher-Prise Frontal",
                    value = "${m.frontalLettingGoIndex}%",
                    subtitle = "Θ / HighBeta (FP1/FPz)",
                    accentColor = Color(0xFFE879F9),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BiomarkerTile(
                    title = "Pente Apériodique 1/f",
                    value = String.format(Locale.US, "β=%.2f", m.aperiodicSlope),
                    subtitle = if (baseline.isCalibrated) {
                        val delta = m.aperiodicSlope - baseline.aperiodicSlope
                        val sign = if (delta >= 0f) "+" else ""
                        "Δ Base: $sign${String.format(Locale.US, "%.2f", delta)}"
                    } else {
                        "Oswald & Sombrun 2025"
                    },
                    accentColor = Color(0xFFFBBF24),
                    modifier = Modifier.weight(1f),
                )
                BiomarkerTile(
                    title = "Entropie Spectrale",
                    value = String.format(Locale.US, "%.2f", m.spectralEntropy),
                    subtitle = if (baseline.isCalibrated) {
                        "Base: ${String.format(Locale.US, "%.2f", baseline.spectralEntropy)}"
                    } else {
                        "Complexité (0..1)"
                    },
                    accentColor = Color(0xFF34D399),
                    modifier = Modifier.weight(1f),
                )
            }

            // Live Signature Chart
            TranceSignatureTimelineCanvas(
                history = trance.metricsHistory,
                markers = trance.currentSessionMarkers,
            )

            // Legend
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                LegendDot(color = Color(0xFF10B981), label = "Profondeur")
                LegendDot(color = Color(0xFF00E5FF), label = "Ratio Θ/α")
                LegendDot(color = Color(0xFFE879F9), label = "Lâcher-prise")
                LegendDot(color = Color(0xFFFDE047), label = "Bascules")
            }
        }
    }
}

@Composable
private fun BiomarkerTile(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = accentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun TranceSignatureTimelineCanvas(
    history: List<TranceMetrics>,
    markers: List<TranceMarker>,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0B132B)),
    ) {
        if (history.size < 2) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Courbe en direct : connectez un casque EEG pour tracer votre signature de transe",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
            ) {
                val w = size.width
                val h = size.height

                // Horizontal threshold line at 60% (Zone Transe / Hypnose)
                val thresholdY = h * (1f - 0.60f)
                drawLine(
                    color = Color(0xFF10B981).copy(alpha = 0.35f),
                    start = Offset(0f, thresholdY),
                    end = Offset(w, thresholdY),
                    strokeWidth = 1.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                )

                val stepX = w / (history.size - 1).coerceAtLeast(1)

                val depthPath = Path()
                val ratioPath = Path()
                val lettingGoPath = Path()

                history.forEachIndexed { idx, pt ->
                    val x = idx * stepX
                    val yDepth = h * (1f - (pt.tranceDepthScore / 100f).coerceIn(0f, 1f))
                    val yRatio = h * (1f - (pt.thetaAlphaRatio / 2.0f).coerceIn(0f, 1f))
                    val yLet = h * (1f - (pt.frontalLettingGoIndex / 100f).coerceIn(0f, 1f))

                    if (idx == 0) {
                        depthPath.moveTo(x, yDepth)
                        ratioPath.moveTo(x, yRatio)
                        lettingGoPath.moveTo(x, yLet)
                    } else {
                        depthPath.lineTo(x, yDepth)
                        ratioPath.lineTo(x, yRatio)
                        lettingGoPath.lineTo(x, yLet)
                    }
                }

                // Vertical shift markers
                val minTs = history.first().timestamp
                val maxTs = history.last().timestamp
                val spanTs = (maxTs - minTs).coerceAtLeast(1L)
                markers.forEach { mk ->
                    if (mk.timestamp in minTs..maxTs) {
                        val mx = ((mk.timestamp - minTs).toFloat() / spanTs.toFloat()) * w
                        drawLine(
                            color = Color(0xFFFDE047).copy(alpha = 0.75f),
                            start = Offset(mx, 0f),
                            end = Offset(mx, h),
                            strokeWidth = 2.5f,
                        )
                        drawCircle(
                            color = Color(0xFFFDE047),
                            radius = 4f,
                            center = Offset(mx, 6f),
                        )
                    }
                }

                drawPath(
                    path = lettingGoPath,
                    color = Color(0xFFE879F9).copy(alpha = 0.75f),
                    style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawPath(
                    path = ratioPath,
                    color = Color(0xFF00E5FF).copy(alpha = 0.85f),
                    style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawPath(
                    path = depthPath,
                    color = Color(0xFF10B981),
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranceJournalDraftCard(
    uiState: EegUiState,
    viewModel: EegViewModel,
    onAnalyzeAi: () -> Unit,
) {
    val trance = uiState.trance

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Journal d'Inducteurs & Phénoménologie",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Repérez votre déclencheur personnel (méthode Sombrun / Vanhaudenhuyse)",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PhenomenologyCatalog.TAGS.forEach { tag ->
                    val isSelected = tag in trance.draftSelectedTags
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.toggleDraftPhenomenologyTag(tag) },
                        label = {
                            Text(
                                text = tag,
                                fontSize = 10.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }

            OutlinedTextField(
                value = trance.draftInducerNote,
                onValueChange = { viewModel.updateDraftInducerNote(it) },
                label = { Text("Mon inducteur / ressenti de bascule", fontSize = 12.sp) },
                placeholder = {
                    Text(
                        text = "Ex: balancement léger des épaules, expiration profonde, sensation de flottement...",
                        fontSize = 11.sp,
                    )
                },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )

            if (trance.lastAutoSavedEntryId != null) {
                Text(
                    text = "✓ Séance enregistrée automatiquement — ajoutez vos ressentis ci-dessus pour la compléter.",
                    fontSize = 11.sp,
                    color = Color(0xFF10B981),
                    fontWeight = FontWeight.Medium,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val isUpdatingAutoSaved = trance.lastAutoSavedEntryId != null &&
                    trance.journalEntries.any { it.id == trance.lastAutoSavedEntryId }
                Button(
                    onClick = { viewModel.saveTranceJournalEntry() },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isUpdatingAutoSaved) "Compléter" else "Enregistrer",
                        fontSize = 12.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onAnalyzeAi,
                    modifier = Modifier.weight(1.1f),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Analyser via IA", fontSize = 12.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun TranceJournalHistoryItem(
    entry: TranceJournalEntry,
    onDelete: () -> Unit,
) {
    val dateStr = remember(entry.timestamp) {
        SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE).format(Date(entry.timestamp))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$dateStr • ${entry.protocol.shortTitle} (${formatMinSec(entry.durationSeconds)})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Supprimer l'entrée",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Text(
                text = "Pic ${entry.peakDepthScore}% • Moy ${entry.avgDepthScore}% • Crossovers ${entry.crossoverCount} • Θ/α=${String.format(Locale.US, "%.2f", entry.avgThetaAlphaRatio)} • 1/f=${String.format(Locale.US, "%.2f", entry.avgAperiodicSlope)} • H=${String.format(Locale.US, "%.2f", entry.avgSpectralEntropy)}",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (entry.phenomenologyTags.isNotEmpty()) {
                Text(
                    text = entry.phenomenologyTags.joinToString(" • "),
                    fontSize = 10.sp,
                    color = Color(0xFF10B981),
                    fontWeight = FontWeight.Medium,
                )
            }

            if (entry.inducerNote.isNotBlank()) {
                Text(
                    text = "Inducteur : \"${entry.inducerNote}\"",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (entry.markers.isNotEmpty()) {
                Text(
                    text = "${entry.markers.size} marqueur(s) de bascule horodaté(s)",
                    fontSize = 10.sp,
                    color = Color(0xFFF59E0B),
                )
            }
        }
    }
}

private fun formatMinSec(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}
