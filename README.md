# 🧠 My Brain Live

**Real-time Android EEG Monitoring, Neurofeedback, Closed-Loop Trance/Auto-Hypnosis & Neuro-AI Assistant**  
*Suivi EEG temps réel sur Android, Neurofeedback, Transe/Auto-Hypnose en boucle fermée & Assistant Neuro-IA*

[![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Material 3](https://img.shields.io/badge/UI-Material%203-6750A4)](https://m3.material.io/)
[![License: PolyForm Noncommercial 1.0.0](https://img.shields.io/badge/License-PolyForm%20Noncommercial%201.0.0-orange.svg)](LICENSE)

> 🌐 **Language / Langue :** [🇬🇧 English](#-english) | [🇫🇷 Français](#-français)

---

## 🇬🇧 English

### Overview

**My Brain Live** is an Android application built with Kotlin and Jetpack Compose for real-time electroencephalography (EEG) acquisition, visualization, audio biofeedback, scientific data export, and AI-assisted neuro-coaching.

Connect consumer or research Bluetooth EEG headsets, monitor your brainwaves live, train focus or meditation with interactive visual & acoustic feedback, explore closed-loop **Cognitive Trance / Auto-Hypnosis** protocols, and analyze your recordings with local or cloud LLMs.

### Key Highlights

- **Multi-Headset Bluetooth Support** — Classic SPP (RFCOMM) and BLE GATT with live signal-quality monitoring & inline hex/log console.
- **Live EEG Visualization** — 8-band frequency spectrum (Delta to Mid-Gamma), 512 Hz raw-wave oscilloscope, Attention/Meditation time-series, and interactive 10–20 topographical brain map.
- **Neurofeedback & Audio Biofeedback** — Analog VU-meter with needle motion-blur trail, breathing pacer halo, and continuous pitch-shifting or chime feedback (432 Hz / 528 Hz).
- **Closed-Loop Trance & Auto-Hypnosis** — Real-time EEG biomarkers (`Theta/Alpha` crossover, `Theta/HighBeta` letting-go, `1/f` aperiodic slope, spectral entropy), 44.1 kHz stereo binaural + shamanic drum synthesizer, eyes-closed shift markers, and phenomenology journal.
- **Multi-Provider Neuro-AI Coaching** — Chat with Local LLMs (LM Studio / Ollama), Google Gemini, Anthropic Claude, OpenAI, or Mistral using live EEG, recorded sessions, or trance signatures.
- **Scientific Export & Import** — Save, import, and share sessions in **HDF5 (`.h5`)**, **CSV (`.csv`)**, and **JSON (`.json`)**.

### Screenshots

| Brain Map & VU-Meter | Live Oscilloscope & Spectrum | Closed-Loop Trance Mode | Neuro-AI Assistant |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_waves_neurofeedback.png" alt="Brain Map and VU-Meter" width="210"/> | <img src="docs/screenshots/02_live_charts.png" alt="Live Oscilloscope and Spectrum" width="210"/> | <img src="docs/screenshots/03_trance_biofeedback.png" alt="Closed-Loop Trance Mode" width="210"/> | <img src="docs/screenshots/04_neuro_ai.png" alt="Neuro-AI Assistant" width="210"/> |

### Supported Headsets

| Device | Protocol | Default Electrode Mapping (10–20) |
| :--- | :--- | :--- |
| **BrainLink Lite V2.0** *(Macrotellect)* | Bluetooth Classic SPP / BLE | 3-contact frontal headband: `FP1` (EEG), `FPz` (GND), `FP2` (REF) — no ear clip |
| **MindWave Mobile 2** *(NeuroSky)* | Bluetooth Classic SPP (ThinkGear) | Frontal `FP1` + ear-clip reference `A1` |
| **PLUX / BITalino Revolution BT** | Bluetooth Classic SPP / BLE | User-selectable 10–20 node on the interactive brain map |
| **Generic Bluetooth SPP EEG** | Bluetooth Classic SPP | Fronto-median `FPz` + ear-clip reference `A1` |

### Installing the App (No Coding Required)

You do **not** need to be a developer to install **My Brain Live** on your Android phone or tablet (Android 8.0 or newer).

1. **Download the app file (`.apk`)**
   - On your Android phone, open the **[Releases page](https://github.com/quarkgluant/my_brain_live/releases)** on GitHub.
   - Under the latest version, open **Assets** and tap the `.apk` file to download it.  
   *(If no `.apk` file is listed yet, feel free to request one in [Issues](https://github.com/quarkgluant/my_brain_live/issues), or check the "Build & Run" section below if a developer friend can compile it for you.)*
2. **Install it on your phone**
   - Tap the downloaded `.apk` file from your notification bar (or open your **Files / Downloads** app and tap it).
   - Since the app is not downloaded from the Google Play Store, Android will ask for permission: tap **Settings** → enable **Allow from this source**, then go back and tap **Install**.
   - If *Google Play Protect* shows a warning about an unrecognized app, tap **More details → Install anyway**.
3. **Connect your EEG headset**
   - Turn on your EEG headset and pair it once in your phone's **Settings → Bluetooth** *(if asked for a PIN, try `0000` or `1234`)*.
   - Open **My Brain Live** and accept the **Bluetooth** permission *(and **Location** on Android 8–11, which Android requires to detect Bluetooth devices)*.
   - In the **`BT`** tab, tap your headset to connect and start viewing your brainwaves! *(Plug in **stereo headphones** before using the **`Transe`** tab.)*

<details>
<summary><strong>📖 Detailed Documentation (Features, Architecture, Build & Safety)</strong></summary>

### 1. Application Screens (5-Tab Navigation)

1. **`BT` — Bluetooth Connection & Diagnostics**
   - Automatic discovery and filtering of paired and nearby EEG headsets (`All`, `PLUX`, `MindWave`, `BrainLink`).
   - Expandable device cards with connection status, contact/fit quality bar, PLUX start/stop acquisition controls, live event log console, and custom raw Hex command sender.

2. **`Ondes` — Live Brainwaves, Brain Map & Neurofeedback**
   - **Recording Bar**: Start/stop recording, import existing sessions, or export/share via Storage Access Framework (including Google Drive) or Downloads.
   - **Interactive 10–20 Topographical Brain Map**: Real-time heatmap pulsing with Meditation or Concentration score, device-accurate electrode placement (including the BrainLink Lite `FP1–FPz–FP2` frontal arc), and a **Before / Live Comparison Mode**.
   - **Analog VU-Meter & Audio Biofeedback**: Motion-blur needle trail, 4-second breathing pacer halo, configurable 30-second sliding-window thresholds, and two audio modes (*Continuous interactive pitch* or *Periodic chime* at 432 Hz / 528 Hz).
   - **Live 8-Band Power Breakdown**: Attention & Meditation eSense meters plus real-time relative percentages for Delta, Theta, Low/High Alpha, Low/High Beta, and Low/Mid Gamma (or raw analog channels for PLUX).

3. **`Graphes` — Real-Time Time-Series & Spectral Charts**
   - **Raw Waveform Oscilloscope (µV)**: Real-time 512 Hz raw EEG trace with gridlines and live amplitude readout.
   - **Attention & Meditation Timeline (2 min)**: Dual-curve historical chart.
   - **ASIC Frequency Spectrum Analyzer**: Live 8-bar normalized spectral power graph.

4. **`Transe` — Closed-Loop Cognitive Trance (TCAI) & Auto-Hypnosis**
   - **3 Science-Inspired Protocols**:
     - *Alpha/Theta Crossover* (Gruzelier, Jensen) — hypnagogic / auto-hypnosis priming.
     - *Sound Loops (TCAI)* (Corine Sombrun / Univ. of Liège, Hove 2016, Gordon 2026) — organic ~4–4.5 Hz drumming + stereo binaural carrier (100–200 Hz).
     - *Adaptive Auto-Induction* — automatically fades audio support down to 6% after 45 s of sustained trance and gently recovers if the user drops out.
   - **4-Phase Guided Session**: `1. Calibration (60 s baseline)` → `2. Induction` → `3. Exploration` → `4. Re-emergence (90 s ramp-up to 13.5 Hz)`.
   - **Real-Time EEG Biomarkers**:
     - `Theta / Alpha` ratio & automatic **Crossover (`Θ > α`)** detection.
     - **Frontal Letting-Go** index (`Theta / HighBeta`).
     - **Aperiodic `1/f` Spectral Slope (`β`)** via log-log regression on the 8 FFT bands and **Normalized Shannon Spectral Entropy**.
     - Composite **Trance Depth Score (`0–100`)** relative to personal calibration baseline + multi-curve live timeline.
   - **Real-Time Stereo Audio Engine (`44.1 kHz`)**: True stereo `AudioTrack` synthesizing binaural beats, organic frame drum with 4-beat accent, EEG-modulated Alpha/Theta harmonic pads, Paul Kellet pink noise, and non-intrusive crossover micro-chimes.
   - **Eyes-Closed Shift Markers & Phenomenology Journal**: Full-width double-tap pad + quick tags (`Inducteur`, `Mouvement`, `Imagerie`, `Distorsion`) to timestamp exact EEG signatures, persistent local session history, and one-tap **AI Signature Analysis**.

5. **`IA` — Multi-Provider Neuro-AI Coaching**
   - Supports **Local LLMs (LM Studio / Ollama)** for 100% offline privacy, plus **Google Gemini**, **Anthropic Claude**, **OpenAI (ChatGPT)**, and **Mistral AI** (with quick web-portal links and one-tap clipboard API key paste).
   - Switch seamlessly between **Live EEG Telemetry** and **Recorded/Imported Sessions** (automatically enriched with active Trance biomarkers & journal context).

### 2. Built-in Educational Help

Every major scientific panel includes an interactive **Info (`i`)** dialog with **3 progressive levels** (*Beginner*, *Intermediate*, *Advanced / Scientific*) and peer-reviewed references covering EEG biophysics, eSense metrics, frequency bands, audio biofeedback, AI interpretation, and trance/hypnosis neuroscience.

### 3. Project Architecture

```text
app/src/main/java/io/github/quarkgluant/mybrainlive/
├── MainActivity.kt                  # Entry point hosting Compose UI
├── audio/
│   ├── MeditationTonePlayer.kt      # Mono 432 Hz / 528 Hz biofeedback & pitch synth
│   └── TranceAudioEngine.kt         # 44.1 kHz stereo binaural, drum, pads & pink noise engine
├── bluetooth/
│   ├── EegBluetoothManager.kt       # Classic SPP RFCOMM & BLE GATT manager
│   ├── EegViewModel.kt              # Central StateFlow UI state, recording & trance session loop
│   ├── NeuroSkyParser.kt            # ThinkGear packet, eSense & ASIC EEG power parser
│   ├── PluxFrame.kt                 # PLUX / BITalino frame parser
│   └── EegDevice*.kt / EegBands.kt  # Device detection & telemetry data models
├── export/
│   └── EegExporter.kt               # HDF5 (.h5), CSV, JSON export, import & Android share
├── llm/
│   ├── AiMultiProviderClient.kt     # Local, Gemini, Claude, OpenAI & Mistral HTTP client
│   └── LmStudioClient.kt            # Local LM Studio client helper
├── trance/
│   ├── TranceBiomarkers.kt          # Crossover, 1/f slope, Shannon entropy & protocol models
│   └── TranceJournalStorage.kt      # Local JSON persistence for trance journal & safety state
└── ui/
    ├── EegDashboardScreen.kt        # Main 5-tab scaffold, BT, Ondes, Graphes & IA screens
    ├── BrainMapComponent.kt         # 10–20 interactive brain map & analog VU-meter canvas
    ├── TranceBiofeedbackScreen.kt   # Trance & Auto-Hypnosis screen & live timeline chart
    ├── EducationalHelp.kt           # 3-level scientific help dialogs & bibliography
    └── theme/                       # Material 3 dark/light color scheme & typography
```

### 4. Tech Stack & Requirements

- **Language**: Kotlin + Coroutines / `StateFlow`
- **UI**: Jetpack Compose + Material 3 (`material-icons-extended`)
- **Networking**: OkHttp 4.12
- **Android SDK**: `minSdk = 26` (Android 8.0 Oreo), `compileSdk / targetSdk = 37`, Java 11
- **Permissions**: Bluetooth (`BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, legacy BT/Location for discovery), `INTERNET` (for local/cloud LLM requests).

### 5. Developer Setup, Build & Run

#### Prerequisites

- **Git** — to clone the repository.
- **Android Studio** *(recent version supporting **AGP 9.5+ / Gradle 9.6**)* — recommended; it automatically manages the Android SDK, Gradle sync, and device deployment.
- **Android SDK Platform 37** (`compileSdk = 37`) & **Android SDK Build-Tools** — installed via Android Studio (*Settings → Languages & Frameworks → Android SDK*) or `sdkmanager`.
- **JDK 25** *(configured for the Gradle daemon in `gradle/gradle-daemon-jvm.properties`; Gradle automatically downloads it via Foojay if not installed locally, while Java bytecode targets Java 11)*.
- **A physical Android device** *(Android 8.0+ / API 26+)* — strongly recommended over an emulator because Android emulators cannot connect to physical Bluetooth EEG headsets.
  - Enable **Developer Options** on your phone (*Settings → About phone → tap "Build number" 7 times*).
  - Enable **USB debugging** (*Settings → System → Developer options → USB debugging*) and connect your phone via USB (accept the RSA fingerprint prompt on the phone).

#### Option A — Using Android Studio (Recommended)

1. Clone the repository and open the folder in **Android Studio** (*File → Open*).
2. Wait for **Gradle Sync** to finish (it downloads dependencies and SDK components automatically).
3. Select your connected Android phone in the top toolbar and click **Run ▶** (`app`).

#### Option B — From the Command Line

> Make sure `ANDROID_HOME` (or `sdk.dir` in `local.properties`) points to your Android SDK folder.

```bash
# 1. Clone the repository
git clone https://github.com/quarkgluant/my_brain_live.git
cd my_brain_live

# 2. Build the debug APK (output: app/build/outputs/apk/debug/app-debug.apk)
./gradlew :app:assembleDebug

# 3. Install directly onto a USB-connected Android device
./gradlew :app:installDebug

# (Optional) Build a release APK locally
./gradlew :app:assembleRelease
```

### 6. Safety & Medical Disclaimer

- **My Brain Live** is designed for personal exploration, relaxation, wellness, and educational/research prototyping. It is **not a medical device** and must not be used to diagnose, treat, cure, or prevent any medical condition.
- For the **Trance & Auto-Hypnosis** mode: use **stereo headphones**, practice seated or lying down in a quiet environment, **never** while driving or operating machinery, and refrain without medical advice if you have a history of epilepsy or unmanaged dissociative/psychotic disorders.

</details>

### Contributing

Contributions are very welcome — whether it's bug fixes, support for new EEG headsets, translations, UI polish, or scientific/signal-processing improvements!

1. **Fork** the repository using the **Fork** button at the top right of this GitHub page.
2. **Clone** your fork locally:
   ```bash
   git clone https://github.com/<your-username>/my_brain_live.git
   cd my_brain_live
   ```
3. **Create a dedicated branch** for your change:
   ```bash
   git checkout -b feat/my-improvement
   ```
4. **Make your changes** and check that the app compiles cleanly:
   ```bash
   ./gradlew :app:assembleDebug
   ```
5. **Commit** your work with a clear message and **push** your branch:
   ```bash
   git commit -m "Add support for ..."
   git push origin feat/my-improvement
   ```
6. **Open a Pull Request** against the `main` branch, describing *what* you changed and *why* (screenshots are appreciated for UI changes).

> 💡 For larger features or bug reports, feel free to open an **[Issue](https://github.com/quarkgluant/my_brain_live/issues)** first to discuss it. By submitting a Pull Request, you agree that your contribution will be distributed under the project's [PolyForm Noncommercial License 1.0.0](LICENSE).

### License

This project is licensed under the **[PolyForm Noncommercial License 1.0.0](LICENSE)** ([official text](https://polyformproject.org/licenses/noncommercial/1.0.0)).

- ✅ **Permitted**: Any **non-commercial** use, copying, modification, and redistribution (personal exploration, hobby projects, education, public research, charitable/non-profit organizations), provided you retain the license terms and notice below.
- ❌ **Prohibited**: Any **commercial use** without prior written permission from the author.

```text
Required Notice: Copyright Patrice Cadiot (https://github.com/quarkgluant/my_brain_live)
```

---

## 🇫🇷 Français

### Présentation rapide

**My Brain Live** est une application Android développée en Kotlin et Jetpack Compose dédiée au suivi électroencéphalographique (EEG) en temps réel, au neurofeedback visuel et sonore, à l'export scientifique de données et au coaching Neuro-IA.

Connectez votre casque EEG Bluetooth, observez vos ondes cérébrales en direct, entraînez votre concentration ou votre méditation, explorez des protocoles de **Transe Cognitive / Auto-Hypnose en boucle fermée**, et analysez vos séances grâce à une IA locale ou cloud.

### Fonctionnalités principales

- **Multi-casques Bluetooth** — Support Bluetooth Classic SPP (RFCOMM) et BLE GATT avec suivi de la qualité de contact et console de logs / commandes Hex intégrée.
- **Visualisation EEG en direct** — Spectre 8 bandes (Delta à Mid-Gamma), oscilloscope d'onde brute 512 Hz, historique Attention/Méditation et cartographie cérébrale 10–20 interactive.
- **Neurofeedback & Biofeedback sonore** — Vumètre analogique avec rémanence d'aiguille, halo de respiration guidée et retour audio continu ou carillon (432 Hz / 528 Hz).
- **Transe Cognitive & Auto-Hypnose en boucle fermée** — Biomarqueurs EEG temps réel (Crossover `Θ/α`, lâcher-prise frontal `Θ/HighBeta`, pente apériodique `1/f`, entropie spectrale), synthétiseur stéréo 44,1 kHz (binaural + tambour chamanique), marqueurs de bascule yeux fermés et journal phénoménologique.
- **Assistant Neuro-IA multi-fournisseurs** — Compatible IA locale (LM Studio / Ollama), Google Gemini, Anthropic Claude, OpenAI et Mistral AI sur vos données temps réel, sessions enregistrées ou signatures de transe.
- **Export & Import scientifique** — Enregistrement, import et partage en **HDF5 (`.h5`)**, **CSV (`.csv`)** et **JSON (`.json`)**.

### Captures d'écran

| Carte Cérébrale & Vumètre | Oscilloscope & Spectre | Transe & Auto-Hypnose | Assistant Neuro-IA |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_waves_neurofeedback.png" alt="Carte Cérébrale et Vumètre" width="210"/> | <img src="docs/screenshots/02_live_charts.png" alt="Oscilloscope et Spectre" width="210"/> | <img src="docs/screenshots/03_trance_biofeedback.png" alt="Transe et Auto-Hypnose" width="210"/> | <img src="docs/screenshots/04_neuro_ai.png" alt="Assistant Neuro-IA" width="210"/> |

### Casques compatibles

| Appareil | Protocole | Emplacement des électrodes (10–20) |
| :--- | :--- | :--- |
| **BrainLink Lite V2.0** *(Macrotellect)* | Bluetooth Classic SPP / BLE | Bandeau frontal 3 contacts : `FP1` (EEG), `FPz` (Masse), `FP2` (Réf.) — sans clip d'oreille |
| **MindWave Mobile 2** *(NeuroSky)* | Bluetooth Classic SPP (ThinkGear) | Électrode frontale `FP1` + clip de référence oreille `A1` |
| **PLUX / BITalino Revolution BT** | Bluetooth Classic SPP / BLE | Emplacement 10–20 librement sélectionnable sur la carte cérébrale |
| **Capteur EEG Bluetooth SPP générique** | Bluetooth Classic SPP | Électrode fronto-médiane `FPz` + clip de référence oreille `A1` |

### Installer l'application (Sans compétences techniques)

Vous n'avez **pas** besoin d'être développeur pour installer **My Brain Live** sur votre smartphone ou tablette Android (Android 8.0 ou plus récent).

1. **Télécharger le fichier d'installation (`.apk`)**
   - Depuis votre téléphone Android, ouvrez la page **[Releases](https://github.com/quarkgluant/my_brain_live/releases)** sur GitHub.
   - Sous la dernière version, dépliez **Assets** et appuyez sur le fichier `.apk` pour le télécharger.  
   *(Si aucun fichier `.apk` n'y est encore publié, vous pouvez le demander via un ticket dans [Issues](https://github.com/quarkgluant/my_brain_live/issues), ou consulter la section « Prérequis & Compilation » ci-dessous si quelqu'un peut vous le compiler.)*
2. **Installer l'application sur le téléphone**
   - Appuyez sur le fichier `.apk` une fois téléchargé (dans vos notifications ou via l'application **Fichiers / Téléchargements**).
   - Comme l'application ne vient pas du Google Play Store, Android vous demande une autorisation : appuyez sur **Paramètres** → activez **Autoriser cette source**, puis revenez en arrière et appuyez sur **Installer**.
   - Si *Google Play Protect* affiche un avertissement d'application non reconnue, appuyez sur **Plus de détails → Installer quand même**.
3. **Connecter votre casque EEG**
   - Allumez votre casque EEG et associez-le une première fois dans les **Paramètres → Bluetooth** de votre téléphone *(si un code PIN est demandé, essayez `0000` ou `1234`)*.
   - Ouvrez **My Brain Live** et acceptez la permission **Bluetooth** *(ainsi que **Localisation** sur Android 8 à 11, exigée par Android pour détecter les appareils Bluetooth)*.
   - Dans l'onglet **`BT`**, sélectionnez votre casque pour vous connecter et visualiser vos ondes cérébrales ! *(Branchez un **casque audio stéréo** avant d'utiliser l'onglet **`Transe`**.)*

<details>
<summary><strong>📖 Description détaillée (Écrans, Protocoles scientifiques, Architecture & Installation)</strong></summary>

### 1. Les 5 onglets de l'application

1. **`BT` — Connexion Bluetooth & Diagnostic**
   - Scan et filtrage des casques appairés et à proximité (`Tous`, `PLUX`, `MindWave`, `BrainLink`).
   - Fiches extensibles par appareil : état de connexion, jauge de qualité de contact capteur, commandes Démarrer/Arrêter (PLUX), console de logs temps réel et envoi de commandes Hex personnalisées.

2. **`Ondes` — Ondes en direct, Cartographie & Neurofeedback**
   - **Barre d'enregistrement** : démarrer/arrêter une capture, importer une session existante, sauvegarder dans Téléchargements ou vers Google Drive / dossier personnalisé (SAF) et partager.
   - **Cartographie Topographique Cérébrale (10–20)** : carte de chaleur réactive à la Méditation ou à la Concentration, placement fidèle des électrodes selon le casque connecté (dont l'arc frontal `FP1–FPz–FP2` du BrainLink Lite) et **Mode Comparatif Avant / Direct**.
   - **Vumètre Analogique & Biofeedback Sonore** : aiguille avec traînée de rémanence, cercle de respiration guidée (cycle 4 s), seuils configurables sur fenêtre glissante de 30 s et deux modes audio (*Son continu à pitch interactif* ou *Carillon périodique* 432 Hz / 528 Hz).
   - **Détail des 8 bandes fréquentielles** : compteurs eSense Attention & Méditation et répartition en temps réel des bandes Delta, Theta, Low/High Alpha, Low/High Beta et Low/Mid Gamma (ou canaux analogiques bruts pour PLUX).

3. **`Graphes` — Visualisation Graphique Temporelle**
   - **Oscilloscope Onde Brute (µV)** : tracé temps réel à 512 Hz avec grille et affichage numérique instantané.
   - **Évolution Attention & Méditation (2 min)** : double courbe temporelle.
   - **Analyseur du Spectre Fréquentiel (ASIC Power)** : histogramme normalisé des 8 bandes cérébrales en direct.

4. **`Transe` — Transe Cognitive (TCAI) & Auto-Hypnose en Boucle Fermée**
   - **3 protocoles basés sur la littérature scientifique** :
     - *Crossover Alpha/Thêta* (Gruzelier, Jensen) — amorçage hypnotique et imagerie hypnagogique.
     - *Boucles Sonores (TCAI)* (Corine Sombrun / Univ. de Liège, Hove 2016, Gordon 2026) — tambour organique ~4–4,5 Hz et porteuse binaurale stéréo (100–200 Hz).
     - *Auto-Induction adaptative* — estompage progressif du soutien audio jusqu'à 6 % après 45 s stables en transe, avec reprise douce en cas de décrochage.
   - **Séance guidée en 4 phases** : `1. Calibration (baseline 60 s)` → `2. Induction` → `3. Exploration` → `4. Ré-émergence (remontée progressive 90 s vers 13,5 Hz)`.
   - **Biomarqueurs EEG temps réel** :
     - Ratio `Θ / α` avec détection automatique du **Crossover (`Θ > α`)**.
     - Indice de **Lâcher-Prise Frontal** (`Θ / HighBeta`).
     - **Pente apériodique spectrale `1/f` (`β`)** par régression log-log sur les 8 bandes FFT et **Entropie spectrale de Shannon** normalisée.
     - **Indice de Profondeur (`0–100`)** calibré sur la baseline individuelle + graphe multi-courbes en direct.
   - **Moteur Audio Stéréo Temps Réel (`44,1 kHz`)** : synthèse stéréo native (`AudioTrack`) générant battements binauraux, tambour chamanique organique accentué sur 4 temps, nappes harmoniques Alpha/Thêta modulées par l'EEG, bruit rose (Paul Kellet) et micro-carillon discret au crossover.
   - **Marqueurs yeux fermés & Journal d'Inducteurs** : large zone tactile double-tap + tags rapides (`Inducteur`, `Mouvement`, `Imagerie`, `Distorsion`) pour horodater la signature EEG exacte des bascules, historique local persistant et bouton **Analyser via IA**.

5. **`IA` — Analyse & Coaching Neuro-IA Multi-Fournisseurs**
   - Choix entre **IA 100 % locale (LM Studio / Ollama)** pour une confidentialité totale, ou fournisseurs cloud (**Google Gemini**, **Anthropic Claude**, **OpenAI ChatGPT**, **Mistral AI**) avec lien direct vers les consoles API et bouton de collage en un clic.
   - Sélection libre de la source de données envoyée à l'IA : **Télémétrie EEG temps réel** ou **Session enregistrée / importée**, enrichie automatiquement du contexte Transe (biomarqueurs, bascules et journal).

### 2. Aide pédagogique intégrée (3 niveaux)

Chaque module comporte un bouton d'aide **`i`** proposant des explications progressives en **3 niveaux** (*Débutant*, *Intermédiaire*, *Avancé / Scientifique*) accompagnées des références bibliographiques correspondantes (Pfurtscheller, Klimesch, Buzsáki, Gruzelier, Jensen, Hove, Flor-Henry/Sombrun, Gosseries, Oswald/Jerbi/Sombrun, Gordon).

### 3. Architecture du projet

```text
app/src/main/java/io/github/quarkgluant/mybrainlive/
├── MainActivity.kt                  # Activité principale hébergeant l'UI Compose
├── audio/
│   ├── MeditationTonePlayer.kt      # Synthétiseur mono 432 Hz / 528 Hz (continu & carillon)
│   └── TranceAudioEngine.kt         # Moteur stéréo 44,1 kHz (binaural, tambour, nappes, bruit rose)
├── bluetooth/
│   ├── EegBluetoothManager.kt       # Gestionnaire Bluetooth Classic SPP & BLE GATT
│   ├── EegViewModel.kt              # État UI StateFlow, enregistrement & boucle de séance Transe
│   ├── NeuroSkyParser.kt            # Décodeur de paquets ThinkGear, eSense & bandes ASIC
│   ├── PluxFrame.kt                 # Décodeur de trames PLUX / BITalino
│   └── EegDevice*.kt / EegBands.kt  # Détection des appareils et modèles de télémétrie
├── export/
│   └── EegExporter.kt               # Export/Import HDF5 (.h5), CSV, JSON & partage Android
├── llm/
│   ├── AiMultiProviderClient.kt     # Client HTTP Local, Gemini, Claude, OpenAI & Mistral
│   └── LmStudioClient.kt            # Connecteur local LM Studio
├── trance/
│   ├── TranceBiomarkers.kt          # Crossover, pente 1/f, entropie de Shannon & protocoles
│   └── TranceJournalStorage.kt      # Persistance locale JSON du journal et des préférences
└── ui/
    ├── EegDashboardScreen.kt        # Interface principale à 5 onglets (BT, Ondes, Graphes, Transe, IA)
    ├── BrainMapComponent.kt         # Cartographie 10–20 interactive & vumètre analogique
    ├── TranceBiofeedbackScreen.kt   # Écran Transe & Auto-Hypnose et graphe de signature
    ├── EducationalHelp.kt           # Fenêtres d'aide scientifique à 3 niveaux
    └── theme/                       # Thème Material 3 et typographie
```

### 4. Installation Développeur, Prérequis & Compilation

- **Stack** : Kotlin, Jetpack Compose, Material 3, Coroutines/`StateFlow`, OkHttp 4.12
- **SDK Android** : `minSdk = 26` (Android 8.0+), `compileSdk / targetSdk = 37`, bytecode Java 11
- **Permissions** : Bluetooth (`BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, permissions BT/Localisation sur Android ≤ 11), `INTERNET` (requêtes IA locales ou cloud).

#### De quoi avez-vous besoin ?

- **Git** — pour cloner le dépôt.
- **Android Studio** *(version récente compatible **AGP 9.5+ / Gradle 9.6**)* — recommandé, il gère automatiquement le SDK Android, la synchronisation Gradle et le déploiement.
- **Android SDK Platform 37** (`compileSdk = 37`) et **Android SDK Build-Tools** — installables depuis Android Studio (*Settings → Languages & Frameworks → Android SDK*) ou via `sdkmanager`.
- **JDK 25** *(configuré pour le daemon Gradle dans `gradle/gradle-daemon-jvm.properties` ; Gradle le télécharge automatiquement si besoin)*.
- **Un smartphone Android physique** *(Android 8.0+ / API 26+)* — indispensable pour tester le Bluetooth avec un casque EEG réel (les émulateurs Android ne gèrent pas le Bluetooth matériel).
  - Activez les **Options pour les développeurs** (*Paramètres → À propos du téléphone → appuyer 7 fois sur « Numéro de build »*).
  - Activez le **Débogage USB** (*Paramètres → Système → Options pour les développeurs → Débogage USB*), branchez le téléphone en USB et validez la clé RSA affichée sur l'écran.

#### Option A — Via Android Studio (Recommandé)

1. Clonez le dépôt puis ouvrez le dossier dans **Android Studio** (*File → Open*).
2. Laissez **Gradle Sync** télécharger les dépendances et configurer le projet.
3. Sélectionnez votre téléphone Android dans la barre d'outils en haut puis cliquez sur **Run ▶** (`app`).

#### Option B — En ligne de commande

> Assurez-vous que la variable `ANDROID_HOME` (ou `sdk.dir` dans `local.properties`) pointe vers votre dossier Android SDK.

```bash
# 1. Cloner le dépôt
git clone https://github.com/quarkgluant/my_brain_live.git
cd my_brain_live

# 2. Compiler l'APK debug (généré dans app/build/outputs/apk/debug/app-debug.apk)
./gradlew :app:assembleDebug

# 3. Installer directement sur le téléphone Android branché en USB
./gradlew :app:installDebug

# (Optionnel) Compiler un APK release en local
./gradlew :app:assembleRelease
```

### 5. Précautions d'usage & Avertissement

- **My Brain Live** est un outil d'exploration personnelle, de relaxation, de biofeedback et de prototypage pédagogique/scientifique. Ce n'est **pas un dispositif médical** et il ne remplace aucun avis, diagnostic ou traitement médical.
- Pour le mode **Transe & Auto-Hypnose** : utilisez impérativement un **casque audio stéréo**, pratiquez assis ou allongé dans un endroit calme, **jamais** en conduisant ni en utilisant une machine, et abstenez-vous sans avis médical en cas d'antécédents d'épilepsie ou de troubles dissociatifs/psychotiques non suivis.

</details>

### Contribuer

Les contributions sont les bienvenues — corrections de bugs, ajout de nouveaux casques EEG, traductions, améliorations d'interface ou de traitement du signal !

1. **Forkez** le dépôt en cliquant sur le bouton **Fork** en haut à droite de cette page GitHub.
2. **Clonez** votre fork sur votre machine :
   ```bash
   git clone https://github.com/<votre-pseudo>/my_brain_live.git
   cd my_brain_live
   ```
3. **Créez une branche dédiée** à votre modification :
   ```bash
   git checkout -b feat/mon-amelioration
   ```
4. **Effectuez vos modifications** et vérifiez que le projet compile sans erreur :
   ```bash
   ./gradlew :app:assembleDebug
   ```
5. **Commitez** avec un message clair puis **poussez** votre branche :
   ```bash
   git commit -m "Ajoute le support de ..."
   git push origin feat/mon-amelioration
   ```
6. **Ouvrez une Pull Request** vers la branche `main` en décrivant *ce qui* a été modifié et *pourquoi* (n'hésitez pas à joindre des captures d'écran pour les changements visuels).

> 💡 Pour proposer une grosse évolution ou signaler un bug, ouvrez d'abord une **[Issue](https://github.com/quarkgluant/my_brain_live/issues)** pour en discuter. Toute contribution soumise via Pull Request est distribuée sous la licence du projet ([PolyForm Noncommercial License 1.0.0](LICENSE)).

### Licence

Ce projet est distribué sous la licence **[PolyForm Noncommercial License 1.0.0](LICENSE)** ([texte officiel](https://polyformproject.org/licenses/noncommercial/1.0.0)).

- ✅ **Autorisé** : tout usage, copie, modification et redistribution à des fins **strictement non commerciales** (usage personnel, projets amateurs, enseignement, recherche publique, associations/organismes sans but lucratif), sous réserve de conserver la licence et la notice ci-dessous.
- ❌ **Interdit** : toute **utilisation commerciale** sans autorisation écrite préalable de l'auteur.

```text
Required Notice: Copyright Patrice Cadiot (https://github.com/quarkgluant/my_brain_live)
```
