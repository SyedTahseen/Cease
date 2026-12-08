package com.cease.io

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun PickerScreen(vm: MainViewModel) {
    BackHandler { vm.closePicker() }

    val shown = vm.pickerApps()
    var sortMenu by remember { mutableStateOf(false) }
    val colors = CeaseTheme.colors

    MessageToast(vm)
    Scaffold(containerColor = colors.panel) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Column(Modifier.fillMaxWidth().background(colors.bar)) {
                CeaseSearchField(
                    value = vm.query,
                    onValueChange = { vm.query = it },
                    placeholder = "Search…",
                    onClose = { vm.closePicker() },
                )

                StatsBar(vm.allApps)

                Row(
                    Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    UnderlineTab(
                        "APPS",
                        selected = !vm.showSystem,
                        modifier = Modifier.clickableNoIndication { vm.selectPickerTab(false) },
                    )
                    UnderlineTab(
                        "SYSTEM",
                        selected = vm.showSystem,
                        modifier = Modifier.clickableNoIndication { vm.selectPickerTab(true) },
                    )
                    Box(Modifier.weight(1f))

                    Box(Modifier.padding(bottom = 4.dp)) {
                        IconButton(onClick = { sortMenu = true }) { SortGlyph() }
                        CeaseMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                            MenuHeader("Sort by")
                            RadioItem("Name", !vm.sortByUpdate) { vm.sortByUpdate = false }
                            RadioItem("Update time", vm.sortByUpdate) { vm.sortByUpdate = true }
                            MenuHeader("Options")
                            CheckItem("Selected first", vm.sortSelectedFirst) { vm.sortSelectedFirst = !vm.sortSelectedFirst }
                            CheckItem("Only frozen", vm.onlyFrozen) {
                                vm.onlyFrozen = !vm.onlyFrozen
                                if (vm.onlyFrozen) { vm.onlyNotFrozen = false; vm.onlyRunning = false }
                            }
                            CheckItem("Only not frozen", vm.onlyNotFrozen) {
                                vm.onlyNotFrozen = !vm.onlyNotFrozen
                                if (vm.onlyNotFrozen) { vm.onlyFrozen = false; vm.onlyRunning = false }
                            }
                            CheckItem("Only running", vm.onlyRunning) {
                                vm.onlyRunning = !vm.onlyRunning
                                if (vm.onlyRunning) { vm.onlyFrozen = false; vm.onlyNotFrozen = false }
                            }
                        }
                    }
                }
            }

            if (vm.showSystem && vm.showSystemWarning) {
                SystemWarningPanel(vm)
            } else if (vm.allLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = colors.accent, strokeCap = StrokeCap.Round) }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(shown, key = { it.packageName }) { app ->
                        val checked = app.packageName in vm.listPkgs
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .clip(CeaseShapes.Card)
                                .background(if (app.isFrozen) colors.rowFrozen else colors.row)
                                .clickable { vm.togglePick(app) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box {
                                AppIcon(app.packageName, 48.dp)

                                if (!app.isFrozen && !app.isStopped) {
                                    RunningBadge(Modifier.align(Alignment.BottomEnd))
                                }
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                                Text(
                                    app.label,
                                    color = colors.rowTitle,
                                    style = Type.Body,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    app.packageName,
                                    color = colors.rowSubtitle,
                                    style = Type.Small,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { vm.togglePick(app) },
                                colors = ceaseCheckboxColors(),
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RunningBadge(modifier: Modifier = Modifier) {
    Box(modifier.size(8.dp).background(StatusGreen, CircleShape))
}

@Composable
private fun SystemWarningPanel(vm: MainViewModel) {
    val colors = CeaseTheme.colors
    var dontShow by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Default.Info, contentDescription = null, tint = colors.rowSubtitle, modifier = Modifier.size(72.dp))
        Text(
            "Freezing system apps may break your device. Proceed at your own risk.",
            color = colors.rowSubtitle,
            style = Type.Subheadline,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 24.dp),
        )
        Row(
            Modifier.padding(top = 8.dp).clip(CeaseShapes.Placeholder).clickable { dontShow = !dontShow }.padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = dontShow, onCheckedChange = { dontShow = it }, colors = ceaseCheckboxColors())
            Text("Don't show again", color = colors.rowTitle, style = Type.Body)
        }
        DialogButton("OK", { vm.dismissSystemWarning(dontShow) })
    }
}

@Composable
private fun MenuHeader(title: String) {
    Text(title, color = CeaseTheme.colors.accent, style = Type.Small, modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 8.dp))
}

@Composable
private fun RadioItem(text: String, selected: Boolean, onClick: () -> Unit) {
    CeaseMenuItem(
        text = { Row(Modifier.width(200.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, Modifier.weight(1f)); RadioButton(
                selected = selected,
                onClick = null,
                colors = ceaseRadioColors(CeaseTheme.colors.menuMuted),
            )
        } },
        onClick = onClick,
    )
}

@Composable
private fun CheckItem(text: String, checked: Boolean, onClick: () -> Unit) {
    CeaseMenuItem(
        text = { Row(Modifier.width(200.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, Modifier.weight(1f)); Checkbox(checked = checked, onCheckedChange = null, colors = ceaseCheckboxColors())
        } },
        onClick = onClick,
    )
}

@Composable
private fun SortGlyph() {
    val ink = CeaseTheme.colors.barIcon
    Column(verticalArrangement = Arrangement.spacedBy(5.dp), horizontalAlignment = Alignment.Start) {
        Box(Modifier.width(24.dp).height(2.dp).background(ink))
        Box(Modifier.width(16.dp).height(2.dp).background(ink))
        Box(Modifier.width(8.dp).height(2.dp).background(ink))
    }
}
