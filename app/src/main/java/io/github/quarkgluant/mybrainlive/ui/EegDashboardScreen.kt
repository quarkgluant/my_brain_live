package io.github.quarkgluant.mybrainlive.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import io.github.quarkgluant.mybrainlive.llm.AiDataSource
import io.github.quarkgluant.mybrainlive.llm.AiProvider
import io.github.quarkgluant.mybrainlive.llm.ChatMessage
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.quarkgluant.mybrainlive.bluetooth.BluetoothConnectionState
import io.github.quarkgluant.mybrainlive.bluetooth.EegDevice
import io.github.quarkgluant.mybrainlive.bluetooth.EegDeviceType
import io.github.quarkgluant.mybrainlive.bluetooth.EegTelemetry
import io.github.quarkgluant.mybrainlive.bluetooth.EegUiState
import io.github.quarkgluant.mybrainlive.bluetooth.EegViewModel
import io.github.quarkgluant.mybrainlive.export.ExportFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EegDashboardScreen(viewModel: EegViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        viewModel.onPermissionsResult(allGranted)
    }

    var activeScreenTab by remember { mutableIntStateOf(0) } // 0 = Connexion BT, 1 = Ondes EEG, 2 = Graphiques

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = "My Brain Live",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when (activeScreenTab) {
                                    0 -> "Connexion Casques & Capteurs BT"
                                    1 -> "Spectre & Métriques EEG"
                                    2 -> "Visualisation Graphique Temporel"
                                    3 -> "Transe Cognitive & Auto-Hypnose"
                                    else -> "Analyse & Coaching Neuro-IA"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    ConnectionStatusBadge(connectionState = uiState.connectionState)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = activeScreenTab == 0,
                    onClick = { activeScreenTab = 0 },
                    icon = { Icon(Icons.Default.Bluetooth, contentDescription = null) },
                    label = { Text("BT", maxLines = 1, softWrap = false) }
                )
                NavigationBarItem(
                    selected = activeScreenTab == 1,
                    onClick = { activeScreenTab = 1 },
                    icon = { Icon(Icons.Default.Psychology, contentDescription = null) },
                    label = { Text("Ondes", maxLines = 1, softWrap = false) }
                )
                NavigationBarItem(
                    selected = activeScreenTab == 2,
                    onClick = { activeScreenTab = 2 },
                    icon = { Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null) },
                    label = { Text("Graphes", maxLines = 1, softWrap = false) }
                )
                NavigationBarItem(
                    selected = activeScreenTab == 3,
                    onClick = { activeScreenTab = 3 },
                    icon = { Icon(Icons.Default.SelfImprovement, contentDescription = null) },
                    label = { Text("Transe", maxLines = 1, softWrap = false) }
                )
                NavigationBarItem(
                    selected = activeScreenTab == 4,
                    onClick = { activeScreenTab = 4 },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                    label = { Text("IA", maxLines = 1, softWrap = false) }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Export Dialog if requested
            if (uiState.showExportDialog) {
                EegExportDialog(uiState = uiState, viewModel = viewModel)
            }
            // Permission Banner if missing
            AnimatedVisibility(visible = !uiState.isPermissionGranted) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Autorisations Bluetooth requises",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Permet de rechercher et se connecter aux casques EEG Bluetooth.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    arrayOf(
                                        Manifest.permission.BLUETOOTH_SCAN,
                                        Manifest.permission.BLUETOOTH_CONNECT,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                } else {
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                }
                                permissionLauncher.launch(permissions)
                            }
                        ) {
                            Text("Accorder", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            when (activeScreenTab) {
                0 -> {
                    // TAB 0: PAGE DÉDIÉE À LA CONNEXION BT
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Filter Chips & Scan Controls (Sleek Compact Bar)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Casques & Capteurs",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        IconButton(
                                            onClick = { viewModel.refreshPairedDevices() },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "Rafraîchir",
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        if (uiState.connectionState is BluetoothConnectionState.Scanning) {
                                            Button(
                                                onClick = { viewModel.stopScan() },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.secondary
                                                ),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(14.dp),
                                                    color = MaterialTheme.colorScheme.onSecondary,
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Arrêter", fontSize = 12.sp, maxLines = 1, softWrap = false)
                                            }
                                        } else {
                                            Button(
                                                onClick = { viewModel.startScan() },
                                                enabled = uiState.isPermissionGranted,
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.BluetoothSearching,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Scanner", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                            }
                                        }
                                    }
                                }

                                // Filter chips
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    itemVerticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FilterList,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )

                                    FilterChip(
                                        selected = uiState.selectedFilter == null,
                                        onClick = { viewModel.setDeviceFilter(null) },
                                        label = { Text("Tous", fontSize = 11.sp, maxLines = 1, softWrap = false) },
                                        modifier = Modifier.height(28.dp)
                                    )
                                    FilterChip(
                                        selected = uiState.selectedFilter == EegDeviceType.PLUX,
                                        onClick = { viewModel.setDeviceFilter(EegDeviceType.PLUX) },
                                        label = { Text("PLUX", fontSize = 11.sp, maxLines = 1, softWrap = false) },
                                        modifier = Modifier.height(28.dp)
                                    )
                                    FilterChip(
                                        selected = uiState.selectedFilter == EegDeviceType.MINDWAVE_MOBILE,
                                        onClick = { viewModel.setDeviceFilter(EegDeviceType.MINDWAVE_MOBILE) },
                                        label = { Text("MindWave", fontSize = 11.sp, maxLines = 1, softWrap = false) },
                                        modifier = Modifier.height(28.dp)
                                    )
                                    FilterChip(
                                        selected = uiState.selectedFilter == EegDeviceType.BRAINLINK_LITE,
                                        onClick = { viewModel.setDeviceFilter(EegDeviceType.BRAINLINK_LITE) },
                                        label = { Text("BrainLink", fontSize = 11.sp, maxLines = 1, softWrap = false) },
                                        modifier = Modifier.height(28.dp)
                                    )
                                }
                            }
                        }

                        // Devices List with expandable inline log encart
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            val pairedList = uiState.filteredPairedDevices
                            val scannedList = uiState.filteredScannedDevices

                            if (pairedList.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Casques Appairés (${pairedList.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                items(pairedList) { device ->
                                    ExpandableDeviceCard(
                                        device = device,
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                }
                            }

                            if (scannedList.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Appareils Découverts à Proximité (${scannedList.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 10.dp)
                                    )
                                }
                                items(scannedList) { device ->
                                    ExpandableDeviceCard(
                                        device = device,
                                        uiState = uiState,
                                        viewModel = viewModel
                                    )
                                }
                            }

                            if (pairedList.isEmpty() && scannedList.isEmpty()) {
                                item {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 16.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Aucun casque EEG trouvé. Allumez votre MindWave 2, BrainLink Lite V2.0 ou PLUX et touchez 'Scanner'.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: PAGE TÉLÉMESURE & METRIQUES EEG
                    val telemetry = uiState.latestTelemetry
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            EegRecordingBar(uiState = uiState, viewModel = viewModel)
                        }

                        item {
                            InteractiveBrainMapCard(uiState = uiState, viewModel = viewModel)
                        }

                        item {
                            NeurofeedbackVuMeterPanel(uiState = uiState, viewModel = viewModel)
                        }

                        item {
                            if (telemetry != null) {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Ondes Cérébrales en Direct",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            DeviceTypeBadge(deviceType = telemetry.deviceType)
                                        }

                                        if (telemetry.deviceType != EegDeviceType.PLUX) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                ESenseMetricBox(
                                                    title = "Attention (Focus)",
                                                    value = telemetry.attention,
                                                    color = Color(0xFF1976D2),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                ESenseMetricBox(
                                                    title = "Méditation (Calme)",
                                                    value = telemetry.meditation,
                                                    color = Color(0xFF7B1FA2),
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }

                                            EegBandRow("Delta (0.5-2.75 Hz - Sommeil/Inconscient)", telemetry.eegBands.delta, telemetry.eegBands.totalPower, Color(0xFF311B92))
                                            EegBandRow("Theta (3.5-6.75 Hz - Rêve/Créativité)", telemetry.eegBands.theta, telemetry.eegBands.totalPower, Color(0xFF4A148C))
                                            EegBandRow("Low Alpha (7.5-9.25 Hz - Relaxation)", telemetry.eegBands.lowAlpha, telemetry.eegBands.totalPower, Color(0xFF006064))
                                            EegBandRow("High Alpha (10-11.75 Hz - Calme Lucide)", telemetry.eegBands.highAlpha, telemetry.eegBands.totalPower, Color(0xFF004D40))
                                            EegBandRow("Low Beta (13-16.75 Hz - Reflexion)", telemetry.eegBands.lowBeta, telemetry.eegBands.totalPower, Color(0xFF1B5E20))
                                            EegBandRow("High Beta (18-29.75 Hz - Focus/Anxiété)", telemetry.eegBands.highBeta, telemetry.eegBands.totalPower, Color(0xFFE65100))
                                            EegBandRow("Low Gamma (31-39.75 Hz - Cognition)", telemetry.eegBands.lowGamma, telemetry.eegBands.totalPower, Color(0xFFBF360C))
                                            EegBandRow("Mid Gamma (41-49.75 Hz - Multi-Reflexe)", telemetry.eegBands.midGamma, telemetry.eegBands.totalPower, Color(0xFF880E4F))

                                        } else {
                                            Text("Canaux Analogiques PLUX:", fontWeight = FontWeight.Bold)
                                            telemetry.pluxChannels.forEachIndexed { idx, val16 ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("Canal A${idx + 1}")
                                                    Text("$val16 raw", fontFamily = FontFamily.Monospace)
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier.padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Aucune donnée de télémesure active. Rendez-vous dans 'Connexion BT' pour sélectionner votre casque.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: PAGE DÉDIÉE VISUALISATION GRAPHIQUE DES ONDES
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            EegRecordingBar(uiState = uiState, viewModel = viewModel)
                        }

                        item {
                            // Graphique 1: Oscilloscope Onde Brute EEG
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = "Oscilloscope Onde Brute (µV)",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            EducationalHelpButton(topic = EducationalTopics.RAW_WAVE)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFF0F172A),
                                            modifier = Modifier.width(100.dp)
                                        ) {
                                            Text(
                                                text = String.format(Locale.US, "%+4d µV", uiState.latestTelemetry?.rawWave ?: 0),
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFF38BDF8),
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    RawWaveformChart(rawHistory = uiState.rawWaveHistory)
                                }
                            }
                        }

                        item {
                            // Graphique 2: Courbes d'Attention & Méditation
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Évolution Temporelle Attention & Méditation (2 min)",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        EducationalHelpButton(topic = EducationalTopics.ATTENTION_MEDITATION)
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF1976D2)))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = String.format(Locale.US, "Attention: %3d/100", uiState.latestTelemetry?.attention ?: 0),
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF9C27B0)))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = String.format(Locale.US, "Méditation: %3d/100", uiState.latestTelemetry?.meditation ?: 0),
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }

                                    AttentionMeditationChart(history = uiState.eSenseHistory)
                                }
                            }
                        }

                        item {
                            // Graphique 3: Analyseur du Spectre Cérébral (Bar Chart)
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Analyseur du Spectre Fréquentiel (ASIC Power)",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        EducationalHelpButton(topic = EducationalTopics.SPECTRUM)
                                    }

                                    BrainwaveSpectrumChart(telemetry = uiState.latestTelemetry)
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // TAB 3: MODE TRANSE COGNITIVE (TCAI) & AUTO-HYPNOSE EN BOUCLE FERMÉE
                    TranceBiofeedbackScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onOpenAiTab = { activeScreenTab = 4 },
                    )
                }

                4 -> {
                    // TAB 4: PAGE DÉDIÉE ANALYSE & DISCUSSION IA MULTI-PROVIDER
                    AiMultiProviderPage(uiState = uiState, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun RawWaveformChart(rawHistory: List<Int>) {
    val points = rawHistory.map { it.toFloat() }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0F172A),
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val width = size.width
            val height = size.height
            val midY = height / 2f

            // Draw oscilloscope grid lines
            val gridColor = Color(0xFF1E293B)
            drawLine(gridColor, Offset(0f, midY), Offset(width, midY), strokeWidth = 1f)
            drawLine(gridColor, Offset(0f, height * 0.25f), Offset(width, height * 0.25f), strokeWidth = 1f)
            drawLine(gridColor, Offset(0f, height * 0.75f), Offset(width, height * 0.75f), strokeWidth = 1f)

            if (points.size >= 2) {
                val minVal = (points.minOrNull() ?: -100f).coerceAtMost(-10f)
                val maxVal = (points.maxOrNull() ?: 100f).coerceAtLeast(10f)
                val range = (maxVal - minVal).coerceAtLeast(1f)

                val dx = width / (points.size - 1).coerceAtLeast(1)
                val path = Path()

                points.forEachIndexed { i, raw ->
                    val x = i * dx
                    val normY = (raw - minVal) / range
                    val y = height - (normY * height)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }

                drawPath(
                    path = path,
                    color = Color(0xFF38BDF8),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun AttentionMeditationChart(history: List<EegTelemetry>) {
    val attPoints = history.map { it.attention.toFloat().coerceIn(0f, 100f) }
    val medPoints = history.map { it.meditation.toFloat().coerceIn(0f, 100f) }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0F172A),
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val width = size.width
            val height = size.height

            // Guide lines (25%, 50%, 75%)
            val gridColor = Color(0xFF1E293B)
            listOf(0.25f, 0.5f, 0.75f).forEach { pct ->
                drawLine(gridColor, Offset(0f, height * (1 - pct)), Offset(width, height * (1 - pct)), strokeWidth = 1f)
            }

            // Draw Attention Line (Blue)
            if (attPoints.isNotEmpty()) {
                val dx = if (attPoints.size > 1) width / (attPoints.size - 1) else width
                val attPath = Path()
                attPoints.forEachIndexed { i, att ->
                    val x = i * dx
                    val y = height - ((att / 100f) * height)
                    if (i == 0) attPath.moveTo(x, y) else attPath.lineTo(x, y)
                }
                if (attPoints.size == 1) {
                    val y = height - ((attPoints[0] / 100f) * height)
                    drawCircle(Color(0xFF1976D2), radius = 6f, center = Offset(width / 2f, y))
                } else {
                    drawPath(
                        path = attPath,
                        color = Color(0xFF1976D2),
                        style = Stroke(width = 5f)
                    )
                }
            }

            // Draw Meditation Line (Purple)
            if (medPoints.isNotEmpty()) {
                val dx = if (medPoints.size > 1) width / (medPoints.size - 1) else width
                val medPath = Path()
                medPoints.forEachIndexed { i, med ->
                    val x = i * dx
                    val y = height - ((med / 100f) * height)
                    if (i == 0) medPath.moveTo(x, y) else medPath.lineTo(x, y)
                }
                if (medPoints.size == 1) {
                    val y = height - ((medPoints[0] / 100f) * height)
                    drawCircle(Color(0xFF9C27B0), radius = 6f, center = Offset(width / 2f, y))
                } else {
                    drawPath(
                        path = medPath,
                        color = Color(0xFF9C27B0),
                        style = Stroke(width = 5f)
                    )
                }
            }
        }
    }
}

@Composable
fun BrainwaveSpectrumChart(telemetry: EegTelemetry?) {
    val bands = telemetry?.eegBands
    val total = bands?.totalPower ?: 0

    val items = listOf(
        Triple("Delta", bands?.delta ?: 0, Color(0xFF7C4DFF)),
        Triple("Theta", bands?.theta ?: 0, Color(0xFFAB47BC)),
        Triple("L-Alpha", bands?.lowAlpha ?: 0, Color(0xFF00E5FF)),
        Triple("H-Alpha", bands?.highAlpha ?: 0, Color(0xFF1DE9B6)),
        Triple("L-Beta", bands?.lowBeta ?: 0, Color(0xFF76FF03)),
        Triple("H-Beta", bands?.highBeta ?: 0, Color(0xFFFFC400)),
        Triple("L-Gamma", bands?.lowGamma ?: 0, Color(0xFFFF9100)),
        Triple("M-Gamma", bands?.midGamma ?: 0, Color(0xFFFF1744))
    )

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0F172A),
        modifier = Modifier
            .fillMaxWidth()
            .height(175.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Bars container with fixed height
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                items.forEach { (_, valInt, color) ->
                    val pct = if (total > 0) (valInt.toFloat() / total.toFloat()).coerceIn(0.08f, 1f) else 0.08f

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Text(
                            text = if (total > 0) "${(pct * 100).toInt()}%" else "-",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .fillMaxHeight(fraction = pct)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(color)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // X-Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEach { (name, _, color) ->
                    Text(
                        text = name,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = color,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun ExpandableDeviceCard(
    device: EegDevice,
    uiState: EegUiState,
    viewModel: EegViewModel
) {
    val isExpanded = uiState.expandedDeviceAddress == device.address
    val isConnected = uiState.connectionState is BluetoothConnectionState.Connected &&
            uiState.connectionState.deviceAddress == device.address
    val isConnecting = uiState.connectionState is BluetoothConnectionState.Connecting &&
            uiState.connectionState.deviceName == device.name

    var customHexCommand by remember { mutableStateOf("01") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isConnected) 2.dp else 1.dp,
                color = if (isConnected) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isConnected)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            else
                MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.toggleDeviceExpanded(device.address) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isConnected) Icons.Default.BluetoothConnected else Icons.Default.Bluetooth,
                        contentDescription = null,
                        tint = if (isConnected) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = device.name,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1
                        )
                        Text(
                            text = device.address,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DeviceTypeBadge(deviceType = device.deviceType)

                    if (isConnecting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else if (isConnected) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF2E7D32)
                        ) {
                            Text(
                                text = "CONNECTÉ",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Ouvrir encart logs et actions",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isConnected) {
                            if (device.deviceType == EegDeviceType.PLUX) {
                                Button(
                                    onClick = { viewModel.startAcquisition() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Démarrer", fontSize = 12.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                }

                                OutlinedButton(
                                    onClick = { viewModel.stopAcquisition() },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Arrêter", fontSize = 12.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            Button(
                                onClick = { viewModel.disconnect() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = if (device.deviceType == EegDeviceType.PLUX) Modifier else Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.BluetoothConnected, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Déconnecter", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        } else {
                            Button(
                                onClick = { viewModel.connect(device.address) },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Se connecter à ${device.name}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (isConnected && uiState.latestTelemetry != null) {
                        val telemetry = uiState.latestTelemetry
                        if (device.deviceType != EegDeviceType.PLUX) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Contact Capteur:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${telemetry.signalFitPercent}% (${if (telemetry.isHeadsetConnected) "Pression OK" else "Ajuster"})",
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { telemetry.signalFitPercent / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (telemetry.signalFitPercent >= 50) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Terminal,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Console de Logs - ${device.name}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { viewModel.clearLogs() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Effacer les logs", modifier = Modifier.size(16.dp))
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .background(Color(0xFF0F172A))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (uiState.logs.isEmpty()) {
                                item {
                                    Text(
                                        text = "> En attente d'événements de connexion ou de données...",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            } else {
                                items(uiState.logs) { log ->
                                    Text(
                                        text = "> $log",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = Color(0xFF38BDF8)
                                    )
                                }
                            }
                        }
                    }

                    if (isConnected) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customHexCommand,
                                onValueChange = { customHexCommand = it },
                                label = { Text("Commande Hex (ex: 01)", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Button(
                                onClick = { viewModel.sendHexCommand(customHexCommand) }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ESenseMetricBox(title: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (value >= 0) "$value / 100" else "--",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun EegBandRow(label: String, value: Int, total: Int, color: Color) {
    val pct = if (total > 0) (value.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$value (${(pct * 100).toInt()}%)",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
        LinearProgressIndicator(
            progress = { pct },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color
        )
    }
}

@Composable
fun DeviceTypeBadge(deviceType: EegDeviceType) {
    val (bgColor, textColor, label) = when (deviceType) {
        EegDeviceType.PLUX -> Triple(Color(0xFF00838F), Color.White, "PLUX")
        EegDeviceType.MINDWAVE_MOBILE -> Triple(Color(0xFF6A1B9A), Color.White, "MindWave 2")
        EegDeviceType.BRAINLINK_LITE -> Triple(Color(0xFFE65100), Color.White, "BrainLink")
        EegDeviceType.GENERIC -> Triple(Color(0xFF546E7A), Color.White, "SPP")
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun ConnectionStatusBadge(connectionState: BluetoothConnectionState) {
    val (color, text, icon) = when (connectionState) {
        is BluetoothConnectionState.Connected -> Triple(Color(0xFF2E7D32), connectionState.deviceName, Icons.Default.BluetoothConnected)
        is BluetoothConnectionState.Connecting -> Triple(Color(0xFFF57C00), "Connexion...", Icons.Default.Bluetooth)
        is BluetoothConnectionState.Scanning -> Triple(Color(0xFF0288D1), "Recherche...", Icons.AutoMirrored.Filled.BluetoothSearching)
        is BluetoothConnectionState.Error -> Triple(MaterialTheme.colorScheme.error, "Erreur", Icons.Default.Warning)
        is BluetoothConnectionState.Disconnected -> Triple(Color.Gray, "Déconnecté", Icons.Default.Bluetooth)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .widthIn(max = 150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            color = color,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MeditationAudioCard(
    uiState: EegUiState,
    viewModel: EegViewModel
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (uiState.isMeditatingState && uiState.audioFeedbackEnabled)
                Color(0xFF1B3A2A) else MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = if (uiState.audioFeedbackEnabled)
                            Color(0xFF7B1FA2) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Retour sonore de méditation",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    EducationalHelpButton(topic = EducationalTopics.BIOFEEDBACK_AUDIO)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = uiState.audioFeedbackEnabled,
                    onCheckedChange = { viewModel.toggleAudioFeedback() }
                )
            }

            // Pourcentage actuel d'échantillons méditatifs sur les 30 dernières secondes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(
                        Locale.US,
                        "Méditatif (30 s) : %d%% / seuil %d%%",
                        uiState.meditationWindowPercent.toInt(),
                        uiState.meditationPercentThreshold
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (uiState.isMeditatingState) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ÉTAT MÉDITATIF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            LinearProgressIndicator(
                progress = { uiState.meditationWindowPercent / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF9C27B0),
            )

            if (uiState.audioFeedbackEnabled) {
                // Seuil eSense par échantillon
                Text(
                    text = "Niveau eSense méditatif : ≥ ${uiState.meditationSampleThreshold}/100",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = uiState.meditationSampleThreshold.toFloat(),
                    onValueChange = { viewModel.setMeditationSampleThreshold(it.toInt()) },
                    valueRange = 20f..90f
                )

                // Pourcentage requis sur la fenêtre
                Text(
                    text = "Pourcentage requis sur 30 s : ≥ ${uiState.meditationPercentThreshold}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = uiState.meditationPercentThreshold.toFloat(),
                    onValueChange = { viewModel.setMeditationPercentThreshold(it.toInt()) },
                    valueRange = 30f..100f
                )
            }
        }
    }
}

@Composable
fun EegRecordingBar(
    uiState: EegUiState,
    viewModel: EegViewModel
) {
    val context = LocalContext.current

    // Document Picker Launcher (Import Session)
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importSessionFromUri(context, uri)
        }
    }

    // Timer & Pulse Animation for Active Recording
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    LaunchedEffect(uiState.isRecording) {
        if (uiState.isRecording) {
            val startTime = uiState.recordingStartTime.takeIf { it > 0 } ?: System.currentTimeMillis()
            while (uiState.isRecording) {
                elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000L
                delay(1000L)
            }
        } else {
            elapsedSeconds = 0L
        }
    }

    val minutes = elapsedSeconds / 60
    val seconds = elapsedSeconds % 60
    val formattedTimer = String.format(Locale.US, "%02d:%02d", minutes, seconds)

    val infiniteTransition = rememberInfiniteTransition(label = "recordingPulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (uiState.isRecording) Color(0xFF450A0A) else MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Active Recording UI State
            if (uiState.isRecording) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444).copy(alpha = dotAlpha))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "REC ",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = formattedTimer,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF87171),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Text(
                                text = "${uiState.recordedSamples.size} éch.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray,
                                fontSize = 10.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.stopRecording() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Arrêter & Exporter", fontSize = 11.sp, maxLines = 1, softWrap = false)
                    }
                }
            } else {
                // Inactive Recording UI State: Sleek compact Bar with 3 action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { viewModel.startRecording() },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1.1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FiberManualRecord,
                            contentDescription = null,
                            tint = Color.Red,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Enregistrer", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = { openDocumentLauncher.launch(arrayOf("*/*")) },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Importer", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = { viewModel.stopRecording() },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1.1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sauvegarder", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Banner when an Imported Session is loaded into the app
            if (uiState.importedSessionName != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Session chargée : ${uiState.importedSessionName} (${uiState.importedSampleCount} échantillons)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        IconButton(
                            onClick = { viewModel.clearImportedSession() },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fermer",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EegExportDialog(
    uiState: EegUiState,
    viewModel: EegViewModel
) {
    val context = LocalContext.current
    var selectedFormat by remember { mutableStateOf(ExportFormat.HDF5) }

    // Custom File Destination Selector via Storage Access Framework (SAF / Google Drive)
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(selectedFormat.mimeType)
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.exportSessionToUri(context, uri, selectedFormat)
        }
    }

    AlertDialog(
        onDismissRequest = { viewModel.dismissExportDialog() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SaveAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sauvegarde / Exportation Session", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            val sampleCount = if (uiState.recordedSamples.isNotEmpty()) uiState.recordedSamples.size else uiState.telemetryHistory.size
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Session enregistrée : $sampleCount échantillons prêts.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Format d'exportation :",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExportFormat.entries.forEach { format ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedFormat == format)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFormat = format }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedFormat == format,
                                    onClick = { selectedFormat = format }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = format.label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = when (format) {
                                            ExportFormat.HDF5 -> "Conteneur scientifique .h5"
                                            ExportFormat.CSV_RAW -> "Données CSV horodatées (Excel/Pandas)"
                                            ExportFormat.JSON -> "Format JSON structuré Web"
                                        },
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.lastExportedFile != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF1E293B),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "✅ Sauvegardé localement dans :",
                                color = Color(0xFF4ADE80),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = uiState.lastExportedFile?.name.orEmpty(),
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Button 1: Custom Destination / Google Drive Picker via SAF
                    Button(
                        onClick = {
                            val timeStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                            createDocumentLauncher.launch("MyBrainLive_EEG_$timeStr.${selectedFormat.extension}")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sélectionner dossier / Google Drive", fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Button 2: Quick Save to Downloads
                    OutlinedButton(
                        onClick = { viewModel.exportSession(context, selectedFormat) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Téléchargements", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }

                    // Button 3: Share sheet (Google Drive, Gmail, etc.)
                    if (uiState.lastExportedFile != null) {
                        OutlinedButton(
                            onClick = { viewModel.shareExportedFile(context) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Partager", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = { viewModel.dismissExportDialog() }
            ) {
                Text("Fermer", maxLines = 1, softWrap = false)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiMultiProviderPage(
    uiState: EegUiState,
    viewModel: EegViewModel
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var inputMessageText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Selector de Fournisseur d'IA
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Choix du Fournisseur d'IA",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        EducationalHelpButton(topic = EducationalTopics.LLM_ANALYSIS)
                    }

                    // Provider Selection FlowRow
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AiProvider.entries.forEach { provider ->
                            val isSelected = uiState.selectedAiProvider == provider
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.clickable { viewModel.setAiProvider(provider) }
                            ) {
                                Text(
                                    text = when (provider) {
                                        AiProvider.LOCAL -> "🖥️ Local"
                                        AiProvider.GOOGLE -> "🔵 Gemini"
                                        AiProvider.ANTHROPIC -> "🟧 Claude"
                                        AiProvider.OPENAI -> "🟩 OpenAI"
                                        AiProvider.MISTRAL -> "🟧 Mistral"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Provider Auth / Connection Box
                    val currentProvider = uiState.selectedAiProvider
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentProvider.displayName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                if (currentProvider != AiProvider.LOCAL) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentProvider.loginUrl))
                                            context.startActivity(intent)
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Connexion Web / API", fontSize = 10.sp, maxLines = 1, softWrap = false)
                                    }
                                }
                            }

                            if (currentProvider == AiProvider.LOCAL) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = uiState.llmHostIp,
                                        onValueChange = { viewModel.setLlmHostIp(it) },
                                        label = { Text("Adresse IP du PC") },
                                        placeholder = { Text("10.0.2.2 ou 192.168.1.X") },
                                        modifier = Modifier.weight(2f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = uiState.llmPort.toString(),
                                        onValueChange = { viewModel.setLlmPort(it) },
                                        label = { Text("Port") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }
                            } else {
                                val currentKey = uiState.aiApiKeys[currentProvider].orEmpty()

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "💡 ÉTAPES DE CONNEXION (${currentProvider.displayName}) :",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 10.sp
                                        )
                                        Text(
                                            text = "1. Cliquez sur 'Connexion Web / API' ci-dessus pour ouvrir le site ${currentProvider.displayName}.\n2. Créez et copiez votre clé API sur le site Web.\n3. Cliquez sur 'Coller' ci-dessous pour insérer votre clé API.",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = currentKey,
                                        onValueChange = { viewModel.setAiApiKey(currentProvider, it) },
                                        label = { Text("Clé API (${currentProvider.name})") },
                                        placeholder = { Text("Collez votre clé API ici...") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )

                                    Button(
                                        onClick = {
                                            val clipText = clipboardManager.getText()?.text
                                            if (!clipText.isNullOrBlank()) {
                                                viewModel.setAiApiKey(currentProvider, clipText.toString().trim())
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Coller", fontSize = 11.sp, maxLines = 1, softWrap = false)
                                    }
                                }

                                if (currentKey.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFF1B3A2A),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "✅ Clé API configurée (${currentKey.take(6)}...${currentKey.takeLast(4)})",
                                            color = Color(0xFF4ADE80),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Data Source Selector (Live EEG vs Recorded Session)
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Source des Données EEG transmises à l'IA",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AiDataSource.entries.forEach { source ->
                            val isSelected = uiState.aiDataSource == source
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setAiDataSource(source) },
                                label = {
                                    Text(
                                        text = source.label,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val telemetry = uiState.latestTelemetry
                            val sourceText = if (uiState.aiDataSource == AiDataSource.LIVE) {
                                if (telemetry != null) {
                                    "📡 En direct: Att=${telemetry.attention}, Méd=${telemetry.meditation}, Qualité=${telemetry.signalFitPercent}%"
                                } else {
                                    "📡 En direct: Aucun casque connecté"
                                }
                            } else {
                                if (uiState.recordedSamples.isNotEmpty()) {
                                    "📂 Session: ${uiState.importedSessionName ?: "Session active"} (${uiState.recordedSamples.size} échantillons)"
                                } else {
                                    "📂 Session: Aucune session enregistrée/importée"
                                }
                            }
                            Text(
                                text = sourceText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 3. Conversation Chat Interface
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Discussion & Bilan Neuro-IA",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        if (uiState.chatHistory.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.clearChatHistory() },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Effacer la discussion",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Prompt suggestion chips
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "Bilan concentration",
                            "Exercice de calme",
                            "Analyse des ondes"
                        ).forEach { suggestion ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.clickable {
                                    viewModel.sendChatMessage("Fais un $suggestion sur mes données EEG actuelles.")
                                }
                            ) {
                                Text(
                                    text = suggestion,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 10.dp),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Chat messages list
                    if (uiState.chatHistory.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Posez une question ou demandez une analyse à l'IA (${uiState.selectedAiProvider.displayName})...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            uiState.chatHistory.forEach { msg ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (msg.isUser) 12.dp else 2.dp,
                                            bottomEnd = if (msg.isUser) 2.dp else 12.dp
                                        ),
                                        color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.fillMaxWidth(0.85f)
                                    ) {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Input & Send button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputMessageText,
                            onValueChange = { inputMessageText = it },
                            placeholder = { Text("Votre question à l'IA...") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (inputMessageText.isNotBlank()) {
                                    viewModel.sendChatMessage(inputMessageText)
                                    inputMessageText = ""
                                }
                            },
                            enabled = inputMessageText.isNotBlank() && !uiState.isAiThinking,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            if (uiState.isAiThinking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Envoyer",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
