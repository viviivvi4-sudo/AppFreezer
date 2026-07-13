package com.freezer.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.freezer.app.shell.ShellExecutor
import com.freezer.app.shell.ShizukuBridge
import com.freezer.app.ui.theme.DangerRed
import com.freezer.app.ui.theme.MintAccent
import com.freezer.app.ui.theme.SurfaceElevated
import com.freezer.app.ui.theme.TextSecondary
import com.freezer.app.ui.theme.Violet
import kotlinx.coroutines.launch

private data class TerminalLine(val text: String, val isCommand: Boolean, val isError: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }
    val history = remember { mutableStateListOf<TerminalLine>() }
    var running by remember { mutableStateOf(false) }
    val shizukuReady = remember { ShizukuBridge.hasPermission() }
    var useShizuku by remember { mutableStateOf(shizukuReady) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shell") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (shizukuReady) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Shizuku", style = MaterialTheme.typography.bodyMedium, color = Violet)
                            Switch(
                                checked = useShizuku,
                                onCheckedChange = { useShizuku = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = Violet),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                items(history) { line ->
                    Text(
                        text = (if (line.isCommand) "$ " else "") + line.text,
                        fontFamily = FontFamily.Monospace,
                        color = when {
                            line.isCommand -> MintAccent
                            line.isError -> DangerRed
                            else -> TextSecondary
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp)),
                    placeholder = { Text("e.g. pm list packages -3") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = SurfaceElevated,
                        focusedContainerColor = SurfaceElevated,
                    ),
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    enabled = input.isNotBlank() && !running,
                    onClick = {
                        val command = input
                        input = ""
                        history.add(TerminalLine(command, isCommand = true))
                        running = true
                        scope.launch {
                            val result = if (useShizuku) {
                                ShizukuBridge.run(command)
                            } else {
                                ShellExecutor.run(command)
                            }
                            history.add(
                                TerminalLine(
                                    text = result.output.ifBlank { "(no output, exit ${result.exitCode})" },
                                    isCommand = false,
                                    isError = result.exitCode != 0,
                                ),
                            )
                            running = false
                            listState.animateScrollToItem((history.size - 1).coerceAtLeast(0))
                        }
                    },
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Run", tint = MintAccent)
                }
            }
        }
    }
}
