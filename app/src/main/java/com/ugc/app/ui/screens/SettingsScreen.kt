package com.ugc.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ugc.app.i18n.LocalStrings
import com.ugc.app.model.AppData
import com.ugc.app.model.AppLanguage
import com.ugc.app.model.GpaScaleEntry
import com.ugc.app.model.ThemeMode
import com.ugc.app.ui.components.ConfirmDeleteDialog
import com.ugc.app.ui.components.GpaScaleEditorDialog
import com.ugc.app.ui.components.cardHairlineBorder
import com.ugc.app.ui.components.fmt
import com.ugc.app.ui.components.monoChipBorder
import com.ugc.app.ui.components.monoChipColors
import com.ugc.app.ui.components.parseLocalizedDouble

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    data: AppData,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onUpdateDefaultPass: (Double) -> Unit,
    onUpdateGpaScale: (Double, List<GpaScaleEntry>) -> Unit,
    onResetGpaScale: () -> Unit,
    onLoadSample: () -> Unit,
    onClearAll: () -> Unit
) {
    val s = LocalStrings.current
    val settings = data.settings
    var passText by remember(settings.defaultPassingThreshold) {
        mutableStateOf(fmt(settings.defaultPassingThreshold))
    }
    var showScaleEditor by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(s.settingsTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(title = s.appearanceSection) {
                    Text(
                        text = s.languageSetting,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val arSelected = settings.language == AppLanguage.AR
                        FilterChip(
                            selected = arSelected,
                            onClick = { onSetLanguage(AppLanguage.AR) },
                            label = { Text(s.arabicName) },
                            colors = monoChipColors(),
                            border = monoChipBorder(arSelected),
                            modifier = Modifier.weight(1f)
                        )
                        val enSelected = settings.language == AppLanguage.EN
                        FilterChip(
                            selected = enSelected,
                            onClick = { onSetLanguage(AppLanguage.EN) },
                            label = { Text(s.englishName) },
                            colors = monoChipColors(),
                            border = monoChipBorder(enSelected),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = s.themeSetting,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val sysSel = settings.themeMode == ThemeMode.SYSTEM
                        FilterChip(
                            selected = sysSel,
                            onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                            label = { Text(s.themeSystem) },
                            colors = monoChipColors(),
                            border = monoChipBorder(sysSel),
                            modifier = Modifier.weight(1f)
                        )
                        val lightSel = settings.themeMode == ThemeMode.LIGHT
                        FilterChip(
                            selected = lightSel,
                            onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                            label = { Text(s.themeLight) },
                            colors = monoChipColors(),
                            border = monoChipBorder(lightSel),
                            modifier = Modifier.weight(1f)
                        )
                        val darkSel = settings.themeMode == ThemeMode.DARK
                        FilterChip(
                            selected = darkSel,
                            onClick = { onSetThemeMode(ThemeMode.DARK) },
                            label = { Text(s.themeDark) },
                            colors = monoChipColors(),
                            border = monoChipBorder(darkSel),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                SectionCard(title = s.academicSection) {
                    Text(
                        text = s.defaultPassDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = passText,
                        onValueChange = { txt ->
                            passText = txt
                            val parsed = parseLocalizedDouble(txt)
                            if (parsed != null && parsed in 1.0..100.0) {
                                onUpdateDefaultPass(parsed)
                            }
                        },
                        label = { Text(s.defaultPassLabel) },
                        singleLine = true,
                        suffix = { Text("%") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { showScaleEditor = true },
                        shape = RoundedCornerShape(10.dp),
                        border = cardHairlineBorder(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("${s.editGpaScale} (${fmt(settings.maxGpaScale, 1)})")
                    }
                }
            }

            item {
                SectionCard(title = s.dataSection) {
                    Text(
                        text = s.loadSampleDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onLoadSample,
                        shape = RoundedCornerShape(10.dp),
                        border = cardHairlineBorder(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.loadSampleData)
                    }
                    TextButton(
                        onClick = { showClearConfirm = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.clearAllData, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            item {
                SectionCard(title = s.aboutSection) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${s.appName} — ${s.appSubtitle}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.aboutText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "v1.1.0",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showScaleEditor) {
        GpaScaleEditorDialog(
            initialMaxGpa = settings.maxGpaScale,
            initialScale = settings.gpaScale,
            onDismiss = { showScaleEditor = false },
            onSave = { maxG, entries ->
                onUpdateGpaScale(maxG, entries)
                showScaleEditor = false
            },
            onReset = {
                onResetGpaScale()
                showScaleEditor = false
            }
        )
    }

    if (showClearConfirm) {
        ConfirmDeleteDialog(
            title = s.clearAllData,
            message = s.clearAllConfirm,
            onConfirm = {
                onClearAll()
                showClearConfirm = false
            },
            onDismiss = { showClearConfirm = false }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        border = cardHairlineBorder(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = {
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                content()
            }
        )
    }
}
