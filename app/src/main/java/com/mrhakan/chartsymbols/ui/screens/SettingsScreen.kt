package com.mrhakan.chartsymbols.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mrhakan.chartsymbols.BuildConfig
import com.mrhakan.chartsymbols.study.LanguageChoice
import com.mrhakan.chartsymbols.study.NewCards
import com.mrhakan.chartsymbols.study.Palette
import com.mrhakan.chartsymbols.study.Settings
import com.mrhakan.chartsymbols.ui.LocalStrings
import com.mrhakan.chartsymbols.ui.common.Choice
import com.mrhakan.chartsymbols.ui.common.SecondaryButton
import com.mrhakan.chartsymbols.ui.common.SubBar
import com.mrhakan.chartsymbols.ui.theme.Chart

@Composable
fun SettingsScreen(settings: Settings, onChange: ((Settings) -> Settings) -> Unit, onReset: () -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    var asking by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        SubBar(s.settings, onBack)
        Column(Modifier.widthIn(max = 640.dp).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 28.dp)) {
            Options(s.language, LanguageChoice.entries, settings.language, { v -> onChange { it.copy(language = v) } }) {
                when (it) { LanguageChoice.SYSTEM -> s.followSystem; LanguageChoice.TR -> "Türkçe"; LanguageChoice.EN -> "English" }
            }
            Options(s.palette, Palette.entries, settings.palette, { v -> onChange { it.copy(palette = v) } }, note = s.nightNote) {
                when (it) { Palette.SYSTEM -> s.followSystem; Palette.DAY -> s.day; Palette.DUSK -> s.dusk; Palette.NIGHT -> s.night }
            }
            Options(s.newPerDay, listOf(5, 10, 15, 20, 30), settings.newPerDay, { v -> onChange { it.copy(newPerDay = v) } }) { "$it" }
            Options(s.newFrom, NewCards.entries, settings.newCards, { v -> onChange { it.copy(newCards = v) } }) {
                when (it) { NewCards.STUDY_SHEET -> s.fromSheet; NewCards.PAPER -> s.fromPaper; NewCards.ECDIS -> s.fromEcdis }
            }
            Row(
                Modifier.fillMaxWidth().toggleable(settings.haptics, role = Role.Switch) { v -> onChange { it.copy(haptics = v) } }.padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(s.haptics, style = MaterialTheme.typography.titleMedium, color = Chart.colors.ink)
                    Text(s.hapticsSub, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
                }
                Switch(settings.haptics, null, colors = SwitchDefaults.colors(checkedTrackColor = Chart.colors.accent, checkedThumbColor = Chart.colors.onAccent, uncheckedTrackColor = Chart.colors.wash))
            }
            HorizontalDivider(color = Chart.colors.rule)
            Note(s.lettering, s.letteringText)
            Note(s.sources, "${s.sourcesText}\n${s.notForNavigation}")
            HorizontalDivider(color = Chart.colors.rule)
            Note(s.reset, s.resetSub)
            SecondaryButton(s.reset, { asking = true })
            Spacer(Modifier.height(24.dp))
            Text(s.version(BuildConfig.VERSION_NAME), style = MaterialTheme.typography.bodySmall, color = Chart.colors.quiet)
        }
    }
    if (asking) AlertDialog(
        onDismissRequest = { asking = false }, containerColor = Chart.colors.paper, titleContentColor = Chart.colors.ink, textContentColor = Chart.colors.quiet,
        title = { Text(s.resetAsk, style = MaterialTheme.typography.headlineSmall) }, text = { Text(s.resetSub, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = { TextButton({ asking = false; onReset() }) { Text(s.resetConfirm, color = Chart.colors.wrong, style = MaterialTheme.typography.labelLarge) } },
        dismissButton = { TextButton({ asking = false }) { Text(s.cancel, color = Chart.colors.ink, style = MaterialTheme.typography.labelLarge) } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Options(title: String, values: List<T>, selected: T, onSelect: (T) -> Unit, note: String? = null, label: (T) -> String) {
    Column(Modifier.padding(vertical = 14.dp)) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, color = Chart.colors.ink)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            values.forEach { Choice(label(it), it == selected, { onSelect(it) }) }
        }
        if (note != null) { Spacer(Modifier.height(8.dp)); Text(note, style = MaterialTheme.typography.bodySmall, color = Chart.colors.quiet) }
    }
    HorizontalDivider(color = Chart.colors.rule)
}

@Composable
private fun Note(title: String, text: String) = Column(Modifier.padding(vertical = 14.dp)) {
    Text(title, style = MaterialTheme.typography.titleMedium, color = Chart.colors.ink)
    Text(text, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
}
