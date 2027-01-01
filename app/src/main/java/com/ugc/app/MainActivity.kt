package com.ugc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ugc.app.i18n.LocalStrings
import com.ugc.app.i18n.stringsFor
import com.ugc.app.model.AppLanguage
import com.ugc.app.ui.navigation.UgcNavHost
import com.ugc.app.ui.state.UgcViewModel
import com.ugc.app.ui.theme.UgcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: UgcViewModel = viewModel()
            val data by vm.state.collectAsStateWithLifecycle()
            val strings = stringsFor(data.settings.language)
            val direction = if (data.settings.language == AppLanguage.AR) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(
                LocalStrings provides strings,
                LocalLayoutDirection provides direction
            ) {
                UgcTheme(themeMode = data.settings.themeMode) {
                    UgcNavHost(data = data, viewModel = vm)
                }
            }
        }
    }
}
