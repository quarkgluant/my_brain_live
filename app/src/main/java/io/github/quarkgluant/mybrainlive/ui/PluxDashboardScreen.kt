package io.github.quarkgluant.mybrainlive.ui

import androidx.compose.runtime.Composable
import io.github.quarkgluant.mybrainlive.bluetooth.PluxViewModel

@Composable
fun PluxDashboardScreen(viewModel: PluxViewModel) {
    EegDashboardScreen(viewModel = viewModel)
}
