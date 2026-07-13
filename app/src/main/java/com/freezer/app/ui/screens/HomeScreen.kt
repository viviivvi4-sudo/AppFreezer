package com.freezer.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.freezer.app.shell.ActivationState
import com.freezer.app.ui.theme.MintAccent
import com.freezer.app.ui.theme.TextSecondary
import com.freezer.app.ui.theme.Violet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenActivation: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenTerminal: () -> Unit,
) {
    val context = LocalContext.current
    val activated = remember { ActivationState.isFullyActivated(context) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AppFreezer", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(4.dp))
            StatusCard(activated = activated, onOpenActivation = onOpenActivation)

            Text(
                "Quick actions",
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp),
            )

            ActionCard(
                icon = Icons.Default.AcUnit,
                title = "Frozen apps",
                subtitle = "Pick which background apps get frozen",
                accent = MintAccent,
                onClick = onOpenApps,
            )
            ActionCard(
                icon = Icons.Default.Terminal,
                title = "Shell",
                subtitle = "Run ordinary shell commands, just like adb shell",
                accent = Violet,
                onClick = onOpenTerminal,
            )
            ActionCard(
                icon = Icons.Default.Bolt,
                title = "Activation",
                subtitle = if (activated) "Active — tap to review" else "Not active — one-time ADB step",
                accent = if (activated) MintAccent else MaterialTheme.colorScheme.error,
                onClick = onOpenActivation,
            )
        }
    }
}

@Composable
private fun StatusCard(activated: Boolean, onOpenActivation: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = if (activated) {
                        listOf(MintAccent.copy(alpha = 0.25f), Violet.copy(alpha = 0.18f))
                    } else {
                        listOf(
                            MaterialTheme.colorScheme.error.copy(alpha = 0.22f),
                            MaterialTheme.colorScheme.surfaceVariant,
                        )
                    },
                ),
            )
            .padding(20.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (activated) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = if (activated) MintAccent else MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (activated) "Fully activated" else "Activation required",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                if (activated) {
                    "Freeze permissions granted via ADB. All features are ready."
                } else {
                    "Run a one-time adb command to unlock freezing and app-management features."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            if (!activated) {
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(onClick = onOpenActivation) {
                    Text("Activate now")
                }
            }
        }
    }
}

@Composable
private fun ActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
        }
    }
}
