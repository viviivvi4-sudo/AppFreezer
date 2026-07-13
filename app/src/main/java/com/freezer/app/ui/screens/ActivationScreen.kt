package com.freezer.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.freezer.app.shell.ActivationState
import com.freezer.app.shell.ExecScriptInstaller
import com.freezer.app.shell.ShizukuBridge
import com.freezer.app.ui.theme.DangerRed
import com.freezer.app.ui.theme.MintAccent
import com.freezer.app.ui.theme.SurfaceElevated
import com.freezer.app.ui.theme.TextSecondary
import com.freezer.app.ui.theme.Violet

private enum class ActivationMethod(val label: String) {
    Usb("USB"),
    Wireless("Wireless"),
    Otg("OTG (2nd phone)"),
    Shizuku("Shizuku"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivationScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var method by remember { mutableStateOf(ActivationMethod.Usb) }
    var activated by remember { mutableStateOf(ActivationState.isFullyActivated(context)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Activation") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                "Pick whichever way is easiest for you — all of them end with " +
                    "the same one-time permission grant.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
            )

            MethodTabs(selected = method, onSelect = { method = it })

            when (method) {
                ActivationMethod.Usb -> UsbSection(context)
                ActivationMethod.Wireless -> WirelessSection(context)
                ActivationMethod.Otg -> OtgSection(context)
                ActivationMethod.Shizuku -> ShizukuSection()
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { activated = ActivationState.isFullyActivated(context) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (activated) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                }
                Text(if (activated) "Activated" else "I ran it — check again")
            }
        }
    }
}

@Composable
private fun MethodTabs(selected: ActivationMethod, onSelect: (ActivationMethod) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceElevated)
            .padding(4.dp),
    ) {
        ActivationMethod.entries.forEach { m ->
            val isSelected = m == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) MintAccent.copy(alpha = 0.18f) else Color.Transparent)
                    .clickable { onSelect(m) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    m.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSelected) MintAccent else TextSecondary,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun UsbSection(context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel("Fastest — one command")
        InstructionStep("1. Enable Developer options → USB debugging.")
        InstructionStep("2. Plug this phone into a computer with a USB cable.")
        InstructionStep("3. Run this single command (it runs a small bundled activation script, same idea as Brevent's setup):")
        val quickCommand = remember { ExecScriptInstaller.adbCommand(context) }
        quickCommand?.let { CommandRow(it, context) }
            ?: Text("Open the app once first so the script can be prepared, then come back here.", color = TextSecondary)

        SectionLabel("Prefer typing it out manually?")
        ActivationState.adbCommands(context).forEach { cmd -> CommandRow(cmd, context) }
    }
}

@Composable
private fun WirelessSection(context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel("No cable needed (Android 11+)")
        InstructionStep("1. Settings → Developer options → Wireless debugging → turn it on.")
        InstructionStep("2. Tap \"Pair device with pairing code\" — note the IP:port and 6-digit code shown.")
        InstructionStep("3. From a computer (or the terminal app on a second phone), run:")
        CommandRow("adb pair <ip>:<pairing-port>", context)
        InstructionStep("4. Enter the 6-digit code when prompted, then connect:")
        CommandRow("adb connect <ip>:<connect-port>", context)
        InstructionStep("5. Finally, run the same activation command as the USB tab:")
        val quickCommand = remember { ExecScriptInstaller.adbCommand(context) }
        quickCommand?.let { CommandRow(it, context) }
    }
}

@Composable
private fun OtgSection(context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel("Activate from a second phone, no computer")
        InstructionStep("1. On this phone: Developer options → USB debugging → on.")
        InstructionStep("2. Connect this phone to a second Android phone with a USB-OTG cable.")
        InstructionStep("3. On the second phone, open a WebUSB-capable ADB tool in Chrome (plug in your own site here if you host one) and connect to this device.")
        InstructionStep("4. Once connected, run the same activation command as the USB tab from that tool's shell:")
        val quickCommand = remember { ExecScriptInstaller.adbCommand(context) }
        quickCommand?.let { CommandRow(it, context) }
        Text(
            "Tip: any tool that gives you an interactive adb shell over WebUSB works here " +
                "— the command is identical either way.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
    }
}

@Composable
private fun ShizukuSection() {
    var status by remember { mutableStateOf(shizukuStatus()) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel("Already using Shizuku?")
        InstructionStep(
            "If Shizuku is installed and running (started once via its own ADB/root " +
                "instructions), AppFreezer can ask it directly instead — no separate ADB step here.",
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SurfaceElevated)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (status == ShizukuStatus.Granted) MintAccent else DangerRed,
            )
            Spacer(Modifier.width(10.dp))
            Text(status.message, color = TextSecondary, modifier = Modifier.weight(1f))
        }

        Button(
            onClick = {
                if (status != ShizukuStatus.NotInstalled) {
                    ShizukuBridge.requestPermission()
                }
                status = shizukuStatus()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Violet),
        ) {
            Text(
                when (status) {
                    ShizukuStatus.NotInstalled -> "Install / open Shizuku first"
                    ShizukuStatus.Granted -> "Permission already granted"
                    else -> "Request permission via Shizuku"
                },
            )
        }
    }
}

private enum class ShizukuStatus(val message: String) {
    NotInstalled("Shizuku isn't running on this device."),
    NotGranted("Shizuku is running but hasn't granted AppFreezer permission yet."),
    Granted("Shizuku permission granted — freezing works through Shizuku."),
}

private fun shizukuStatus(): ShizukuStatus = when {
    !ShizukuBridge.isAvailable() -> ShizukuStatus.NotInstalled
    !ShizukuBridge.hasPermission() -> ShizukuStatus.NotGranted
    else -> ShizukuStatus.Granted
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = MintAccent)
}

@Composable
private fun InstructionStep(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
}

@Composable
private fun CommandRow(command: String, context: Context) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            command,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { copyToClipboard(context, command) }) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = MintAccent)
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("adb command", text))
}
