package io.github.quarkgluant.mybrainlive.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun AdaptiveIconFrame(
    title: String,
    subtitle: String,
    iconSize: Dp = 140.dp,
    drawIcon: DrawScope.() -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(RoundedCornerShape(percent = 24)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawIcon()
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            color = Color(0xFF94A3B8),
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Variation 1 : Néon Cyber-Neuro
 * Fond bleu nuit profond, hémisphère gauche cyan, hémisphère droit magenta/violet,
 * et impulsion EEG dorée lumineuse au centre.
 */
private fun DrawScope.drawVariation1NeonCyber() {
    val w = size.width
    val h = size.height
    val s = w / 108f

    // Background gradient
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF070B19), Color(0xFF131F3F), Color(0xFF1D1138)),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        ),
    )

    // Subtle radial glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.22f), Color.Transparent),
            center = Offset(44f * s, 52f * s),
            radius = 38f * s,
        ),
        radius = 38f * s,
        center = Offset(44f * s, 52f * s),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFD946EF).copy(alpha = 0.22f), Color.Transparent),
            center = Offset(64f * s, 52f * s),
            radius = 38f * s,
        ),
        radius = 38f * s,
        center = Offset(64f * s, 52f * s),
    )

    val strokeMain = Stroke(width = 3.4f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val strokeInner = Stroke(width = 2.6f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Left Hemisphere (Cyan #00E5FF)
    val leftOuter = Path().apply {
        moveTo(51f * s, 26f * s)
        cubicTo(37f * s, 26f * s, 26f * s, 36f * s, 26f * s, 52f * s)
        cubicTo(26f * s, 68f * s, 36f * s, 80f * s, 47f * s, 80f * s)
        cubicTo(50f * s, 80f * s, 51f * s, 78f * s, 51f * s, 74f * s)
        lineTo(51f * s, 26f * s)
    }
    drawPath(leftOuter, color = Color(0xFF00E5FF), style = strokeMain)

    val leftGyri = Path().apply {
        moveTo(33f * s, 39f * s)
        cubicTo(39f * s, 36f * s, 44f * s, 41f * s, 48f * s, 38f * s)
        moveTo(29f * s, 50f * s)
        cubicTo(36f * s, 47f * s, 41f * s, 54f * s, 48f * s, 50f * s)
        moveTo(30f * s, 62f * s)
        cubicTo(37f * s, 59f * s, 42f * s, 66f * s, 48f * s, 63f * s)
        moveTo(36f * s, 72f * s)
        cubicTo(41f * s, 70f * s, 45f * s, 74f * s, 48f * s, 72f * s)
    }
    drawPath(leftGyri, color = Color(0xFF38BDF8), style = strokeInner)

    // Right Hemisphere (Magenta/Violet #E879F9)
    val rightOuter = Path().apply {
        moveTo(57f * s, 26f * s)
        cubicTo(71f * s, 26f * s, 82f * s, 36f * s, 82f * s, 52f * s)
        cubicTo(82f * s, 68f * s, 72f * s, 80f * s, 61f * s, 80f * s)
        cubicTo(58f * s, 80f * s, 57f * s, 78f * s, 57f * s, 74f * s)
        lineTo(57f * s, 26f * s)
    }
    drawPath(rightOuter, color = Color(0xFFE879F9), style = strokeMain)

    val rightGyri = Path().apply {
        moveTo(75f * s, 39f * s)
        cubicTo(69f * s, 36f * s, 64f * s, 41f * s, 60f * s, 38f * s)
        moveTo(79f * s, 50f * s)
        cubicTo(72f * s, 47f * s, 67f * s, 54f * s, 60f * s, 50f * s)
        moveTo(78f * s, 62f * s)
        cubicTo(71f * s, 59f * s, 66f * s, 66f * s, 60f * s, 63f * s)
        moveTo(72f * s, 72f * s)
        cubicTo(67f * s, 70f * s, 63f * s, 74f * s, 60f * s, 72f * s)
    }
    drawPath(rightGyri, color = Color(0xFFC084FC), style = strokeInner)

    // Live EEG Pulse Wave across center (Gold #FBBF24 / Emerald)
    val eegWave = Path().apply {
        moveTo(16f * s, 54f * s)
        lineTo(31f * s, 54f * s)
        lineTo(36f * s, 46f * s)
        lineTo(42f * s, 63f * s)
        lineTo(49f * s, 35f * s)
        lineTo(55f * s, 71f * s)
        lineTo(61f * s, 41f * s)
        lineTo(67f * s, 60f * s)
        lineTo(72f * s, 50f * s)
        lineTo(76f * s, 54f * s)
        lineTo(92f * s, 54f * s)
    }
    // Glow behind wave
    drawPath(
        path = eegWave,
        color = Color(0xFFFBBF24).copy(alpha = 0.35f),
        style = Stroke(width = 7f * s, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
        path = eegWave,
        color = Color(0xFFFDE047),
        style = Stroke(width = 3.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

/**
 * Variation 2 : Zen & Bandeau BrainLink 3 Capteurs
 * Fond émeraude/océan profond, cerveau zen, bandeau frontal doré avec les 3 électrodes
 * (FP1, FPz, FP2) et ondes Alpha harmonieuses.
 */
private fun DrawScope.drawVariation2ZenBrainLink() {
    val w = size.width
    val h = size.height
    val s = w / 108f

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF041C24), Color(0xFF0A3641), Color(0xFF062825)),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        ),
    )

    // Alpha resonance rings
    drawCircle(
        color = Color(0xFF10B981).copy(alpha = 0.14f),
        radius = 40f * s,
        center = Offset(54f * s, 55f * s),
        style = Stroke(width = 1.8f * s),
    )
    drawCircle(
        color = Color(0xFF34D399).copy(alpha = 0.22f),
        radius = 33f * s,
        center = Offset(54f * s, 55f * s),
        style = Stroke(width = 1.8f * s),
    )

    // Brain Silhouette Filled + Stroke
    val brainPath = Path().apply {
        moveTo(54f * s, 28f * s)
        cubicTo(36f * s, 28f * s, 26f * s, 40f * s, 26f * s, 56f * s)
        cubicTo(26f * s, 72f * s, 38f * s, 83f * s, 54f * s, 83f * s)
        cubicTo(70f * s, 83f * s, 82f * s, 72f * s, 82f * s, 56f * s)
        cubicTo(82f * s, 40f * s, 72f * s, 28f * s, 54f * s, 28f * s)
        close()
    }
    drawPath(brainPath, color = Color(0xFF0F293A))
    drawPath(
        brainPath,
        color = Color(0xFF34D399),
        style = Stroke(width = 3.0f * s),
    )

    // Smooth Alpha + Theta Sine Waves inside brain
    val alphaWave = Path().apply {
        moveTo(30f * s, 56f * s)
        cubicTo(38f * s, 42f * s, 46f * s, 70f * s, 54f * s, 56f * s)
        cubicTo(62f * s, 42f * s, 70f * s, 70f * s, 78f * s, 56f * s)
    }
    drawPath(
        alphaWave,
        color = Color(0xFF34D399),
        style = Stroke(width = 3.2f * s, cap = StrokeCap.Round),
    )

    val thetaWave = Path().apply {
        moveTo(32f * s, 66f * s)
        cubicTo(40f * s, 56f * s, 46f * s, 76f * s, 54f * s, 66f * s)
        cubicTo(62f * s, 56f * s, 68f * s, 76f * s, 76f * s, 66f * s)
    }
    drawPath(
        thetaWave,
        color = Color(0xFF38BDF8),
        style = Stroke(width = 2.6f * s, cap = StrokeCap.Round),
    )

    // Frontal Headband Arc (FP1 - FPz - FP2)
    val bandArc = Path().apply {
        moveTo(34f * s, 37f * s)
        cubicTo(44f * s, 29f * s, 64f * s, 29f * s, 74f * s, 37f * s)
    }
    drawPath(
        bandArc,
        color = Color(0xFFFFB300),
        style = Stroke(width = 3.8f * s, cap = StrokeCap.Round),
    )

    // 3 Gold Sensors: FP1, FPz, FP2
    val sensors = listOf(
        Offset(37f * s, 35.5f * s), // FP1
        Offset(54f * s, 31.2f * s), // FPz
        Offset(71f * s, 35.5f * s), // FP2
    )
    sensors.forEach { pt ->
        drawCircle(color = Color.White, radius = 5.2f * s, center = pt)
        drawCircle(color = Color(0xFFFFB300), radius = 3.2f * s, center = pt)
    }
}

/**
 * Variation 3 : Topographie 10-20 & Heatmap Corticale
 * Inspiré directement de la carte topographique de l'app :
 * fond #0B132B, heatmap frontale émeraude/or et réseau de nœuds EEG.
 */
private fun DrawScope.drawVariation3TopoHeatmap() {
    val w = size.width
    val s = w / 108f

    drawRect(color = Color(0xFF0B132B))

    val brainPath = Path().apply {
        moveTo(54f * s, 22f * s)
        cubicTo(35f * s, 22f * s, 25f * s, 37f * s, 25f * s, 54f * s)
        cubicTo(25f * s, 72f * s, 36f * s, 86f * s, 54f * s, 86f * s)
        cubicTo(72f * s, 86f * s, 83f * s, 72f * s, 83f * s, 54f * s)
        cubicTo(83f * s, 37f * s, 73f * s, 22f * s, 54f * s, 22f * s)
        close()
    }
    drawPath(brainPath, color = Color(0xFF1C2541))

    // Frontal Heatmap Glow (FP1 / FPz / FP2 active zone)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFD54F).copy(alpha = 0.85f),
                Color(0xFF10B981).copy(alpha = 0.65f),
                Color(0xFF00E5FF).copy(alpha = 0.25f),
                Color.Transparent,
            ),
            center = Offset(54f * s, 36f * s),
            radius = 30f * s,
        ),
        radius = 30f * s,
        center = Offset(54f * s, 36f * s),
    )

    // Brain Contour & Midline
    drawPath(
        brainPath,
        color = Color(0xFF64748B),
        style = Stroke(width = 3.2f * s),
    )
    drawLine(
        color = Color(0xFF475569),
        start = Offset(54f * s, 23f * s),
        end = Offset(54f * s, 85f * s),
        strokeWidth = 2.0f * s,
    )
    drawLine(
        color = Color(0xFF475569),
        start = Offset(26f * s, 54f * s),
        end = Offset(82f * s, 54f * s),
        strokeWidth = 2.0f * s,
    )

    // Frontal Headband Arc
    val bandPath = Path().apply {
        moveTo(39f * s, 34f * s)
        quadraticTo(54f * s, 26f * s, 69f * s, 34f * s)
    }
    drawPath(
        bandPath,
        color = Color(0xFFFFB300),
        style = Stroke(width = 3.2f * s, cap = StrokeCap.Round),
    )

    // 3 Active Frontal Electrodes (FP1, FPz, FP2)
    val activeNodes = listOf(
        Offset(39f * s, 34f * s),
        Offset(54f * s, 30f * s),
        Offset(69f * s, 34f * s),
    )
    activeNodes.forEach { pt ->
        drawCircle(color = Color.White, radius = 5.2f * s, center = pt)
        drawCircle(color = Color(0xFFFFB300), radius = 3.0f * s, center = pt)
    }

    // Secondary 10-20 Nodes
    val passiveNodes = listOf(
        Offset(36f * s, 54f * s),
        Offset(54f * s, 54f * s),
        Offset(72f * s, 54f * s),
        Offset(41f * s, 71f * s),
        Offset(54f * s, 71f * s),
        Offset(67f * s, 71f * s),
    )
    passiveNodes.forEach { pt ->
        drawCircle(color = Color(0xFFCBD5E1), radius = 3.2f * s, center = pt)
    }
}

/**
 * Variation 4 : Minimaliste Moderne & Spectre
 * Fond dégradé indigo-violet intense, cerveau vectoriel blanc épuré très lisible,
 * traversé par les 3 ondes spectrales (Alpha, Beta, Theta) bien intégrées.
 */
private fun DrawScope.drawVariation4MinimalModern() {
    val w = size.width
    val h = size.height
    val s = w / 108f

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF1E1B4B), Color(0xFF311042), Color(0xFF0F172A)),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        ),
    )

    // Clean modern brain lobes (white silhouette with deep cutout)
    val strokeBrain = Stroke(width = 4.0f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)

    val leftLobe = Path().apply {
        moveTo(50f * s, 30f * s)
        cubicTo(36f * s, 28f * s, 25f * s, 38f * s, 26f * s, 52f * s)
        cubicTo(27f * s, 66f * s, 37f * s, 78f * s, 50f * s, 76f * s)
    }
    val rightLobe = Path().apply {
        moveTo(58f * s, 30f * s)
        cubicTo(72f * s, 28f * s, 83f * s, 38f * s, 82f * s, 52f * s)
        cubicTo(81f * s, 66f * s, 71f * s, 78f * s, 58f * s, 76f * s)
    }
    drawPath(leftLobe, color = Color.White, style = strokeBrain)
    drawPath(rightLobe, color = Color.White, style = strokeBrain)

    // Minimalist symmetric inner curves
    val innerCurves = Path().apply {
        moveTo(34f * s, 43f * s)
        quadraticTo(42f * s, 38f * s, 46f * s, 45f * s)
        moveTo(34f * s, 62f * s)
        quadraticTo(42f * s, 68f * s, 46f * s, 60f * s)

        moveTo(74f * s, 43f * s)
        quadraticTo(66f * s, 38f * s, 62f * s, 45f * s)
        moveTo(74f * s, 62f * s)
        quadraticTo(66f * s, 68f * s, 62f * s, 60f * s)
    }
    drawPath(
        innerCurves,
        color = Color.White.copy(alpha = 0.85f),
        style = Stroke(width = 3.2f * s, cap = StrokeCap.Round),
    )

    // Vertical central EEG pulse (replacing the central fissure!)
    val verticalPulse = Path().apply {
        moveTo(54f * s, 20f * s)
        lineTo(54f * s, 34f * s)
        lineTo(46f * s, 40f * s)
        lineTo(62f * s, 48f * s)
        lineTo(44f * s, 56f * s)
        lineTo(60f * s, 64f * s)
        lineTo(54f * s, 70f * s)
        lineTo(54f * s, 86f * s)
    }
    drawPath(
        path = verticalPulse,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF00E5FF), Color(0xFF10B981), Color(0xFFFFB300)),
        ),
        style = Stroke(width = 3.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

@Preview(name = "Comparatif des 4 Variations d'Icône", widthDp = 360, heightDp = 420, showBackground = true)
@Composable
fun AllIconVariationsPreview() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            AdaptiveIconFrame(
                title = "1. Néon Cyber-Neuro",
                subtitle = "Bicolore + Impulsion EEG",
            ) {
                drawVariation1NeonCyber()
            }
            AdaptiveIconFrame(
                title = "2. Zen & BrainLink",
                subtitle = "3 capteurs dorés + Ondes Alpha",
            ) {
                drawVariation2ZenBrainLink()
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            AdaptiveIconFrame(
                title = "3. Topographie 10-20",
                subtitle = "Heatmap frontale + Nœuds",
            ) {
                drawVariation3TopoHeatmap()
            }
            AdaptiveIconFrame(
                title = "4. Minimaliste Moderne",
                subtitle = "Scissure-Onde & Contraste",
            ) {
                drawVariation4MinimalModern()
            }
        }
    }
}
