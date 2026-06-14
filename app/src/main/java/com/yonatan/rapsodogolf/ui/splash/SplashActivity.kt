package com.yonatan.rapsodogolf.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.yonatan.rapsodogolf.MainActivity
import com.yonatan.rapsodogolf.R
import com.yonatan.rapsodogolf.ui.theme.RapsodoGolfTheme
import com.yonatan.rapsodogolf.ui.theme.ThemePreferences

class SplashActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RapsodoGolfTheme(
                themeMode = ThemePreferences.read(this)
            ) {
                SplashActivityRoute(
                    onFinished = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun SplashActivityRoute(
    onFinished: () -> Unit,
    viewModel: SplashActivityViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(viewModel) {
        viewModel.navigationEvent.collect {
            currentOnFinished()
        }
    }

    RapsodoSplashScreen(
        uiState = uiState
    )
}

@Composable
private fun RapsodoSplashScreen(
    uiState: SplashActivityUiState
) {
    val composition by rememberLottieComposition(
        spec = LottieCompositionSpec.Asset(SPLASH_LOTTIE_FILE)
    )

    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = uiState.isAnimationStarted,
        iterations = 1,
        restartOnPlay = false
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.rapsodo_logo),
            contentDescription = "Rapsodo logo",
            modifier = Modifier
                .width(190.dp)
                .height(58.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (composition != null) {
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier
                    .width(230.dp)
                    .height(22.dp)
            )
        } else {
            Spacer(modifier = Modifier.height(22.dp))
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Golf Performance",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Launch monitor analytics",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private const val SPLASH_LOTTIE_FILE = "rapsodo_splash_logo.json"
