package io.github.quarkgluant.mybrainlive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import io.github.quarkgluant.mybrainlive.bluetooth.EegViewModel
import io.github.quarkgluant.mybrainlive.ui.EegDashboardScreen
import io.github.quarkgluant.mybrainlive.ui.theme.MyBrainLiveTheme

class MainActivity : ComponentActivity() {

    private val viewModel: EegViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyBrainLiveTheme {
                EegDashboardScreen(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.checkPermissions()
    }
}
