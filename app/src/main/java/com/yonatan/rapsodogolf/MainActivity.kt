package com.yonatan.rapsodogolf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.yonatan.rapsodogolf.ui.navigation.RapsodoGolfNavHost
import com.yonatan.rapsodogolf.ui.theme.RapsodoGolfTheme
import com.yonatan.rapsodogolf.ui.theme.ThemePreferences
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var themeMode by rememberSaveable {
                mutableStateOf(ThemePreferences.read(this))
            }

            RapsodoGolfTheme(
                themeMode = themeMode,
                onThemeModeChange = { selectedMode ->
                    themeMode = selectedMode
                    ThemePreferences.write(this, selectedMode)
                }
            ) {
                RapsodoGolfNavHost()
            }
        }
    }
}
