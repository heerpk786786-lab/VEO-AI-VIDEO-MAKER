package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.media.MediaPlayer
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.ui.theme.JetBrainsMonoFamily
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.R
import com.example.model.UserProfile
import com.example.ui.components.KingIcons
import com.example.ui.components.RoyalSectionTitle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonRoyal
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalNight
import com.example.ui.theme.RoyalObsidian
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalSurfaceElevated
import com.example.ui.theme.SovereignGold
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun SettingsMenuScreen(
    profile: UserProfile,
    onOpenAboutDeveloper: () -> Unit,
    onRestoreBackupCode: (code: String, onSuccess: () -> Unit) -> Unit,
    onLogout: () -> Unit,
    onHiddenAdminTrigger: () -> Unit,
) {
    val context = LocalContext.current
    var versionTapCount by remember { mutableIntStateOf(0) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreCodeInput by rememberSaveable { mutableStateOf("") }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            containerColor = RoyalSurface,
            titleContentColor = SovereignGold,
            textContentColor = IvoryText,
            title = { Text("Restore Plan with 6-Digit Code") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Apna 6-Digit Backup Code likhen (Example: 884739).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver,
                    )
                    OutlinedTextField(
                        value = restoreCodeInput,
                        onValueChange = { restoreCodeInput = it.filter(Char::isDigit).take(6) },
                        label = { Text("6-Digit Backup Code") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SovereignGold,
                            unfocusedBorderColor = GoldBorderSubtle,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText,
                            focusedLabelColor = SovereignGold,
                            unfocusedLabelColor = MutedSilver,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = restoreCodeInput.length == 6,
                    onClick = {
                        onRestoreBackupCode(restoreCodeInput) {
                            restoreCodeInput = ""
                            showRestoreDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = RoyalObsidian),
                ) {
                    Text("RESTORE", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text("Cancel", color = MutedSilver)
                }
            },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalObsidian),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RoyalSectionTitle(
                title = "App Menu & Settings",
                subtitle = "Mobile ID, Backup Code & Developer Tribute",
            )

            // Account Card
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                border = BorderStroke(1.dp, GoldBorderSubtle),
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            color = SovereignGold.copy(alpha = 0.2f),
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, SovereignGold),
                            modifier = Modifier.size(52.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = KingIcons.PhoneAndroid,
                                    contentDescription = "Mobile Profile",
                                    tint = SovereignGold,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.phoneNumber.ifBlank { profile.userId },
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = JetBrainsMonoFamily,
                                color = IvoryText,
                            )
                            Text(
                                text = "User ID: ${profile.userId}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = KingIcons.WorkspacePremium,
                                    contentDescription = null,
                                    tint = SovereignGold,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${profile.subscriptionPlan.title} • ${profile.totalVideosGenerated} Videos Created",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                )
                            }
                        }
                    }

                    if (profile.backupCode.isNotBlank()) {
                        Surface(
                            color = RoyalNight,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = "6-DIGIT BACKUP CODE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold,
                                    )
                                    Text(
                                        text = profile.backupCode,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = SovereignGold,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Backup Code", profile.backupCode))
                                        Toast.makeText(context, "Copied ${profile.backupCode}", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = KingIcons.ContentCopy,
                                        contentDescription = "Copy Backup Code",
                                        tint = SovereignGold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Prominent ABOUT DEVELOPER Button
            Surface(
                onClick = onOpenAboutDeveloper,
                color = RoyalSurfaceElevated,
                border = BorderStroke(1.5.dp, SovereignGold),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_developer_button"),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_crown_logo_1797328595261),
                            contentDescription = "Crown",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .border(1.dp, SovereignGold, CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                        Column {
                            Text(
                                text = "ABOUT DEVELOPER",
                                style = MaterialTheme.typography.titleLarge,
                                color = SovereignGold,
                            )
                            Text(
                                text = "SYED TOHEED ALI • Founder Tribute & Sufi Qawwali",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                            )
                        }
                    }
                    Icon(
                        imageVector = KingIcons.ChevronRight,
                        contentDescription = null,
                        tint = SovereignGold,
                    )
                }
            }

            // Restore Plan via 6-Digit Backup Code
            OutlinedButton(
                onClick = { showRestoreDialog = true },
                border = BorderStroke(1.dp, SovereignGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_restore_backup_button"),
            ) {
                Icon(
                    imageVector = KingIcons.Key,
                    contentDescription = "Restore Plan",
                    tint = SovereignGold,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Restore Plan with 6-Digit Backup Code", color = ChampagneGold, fontWeight = FontWeight.Bold)
            }

            // ADMIN Panel Button
            Surface(
                onClick = onHiddenAdminTrigger,
                color = RoyalSurfaceElevated,
                border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("menu_admin_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = KingIcons.AdminPanelSettings,
                            contentDescription = "ADMIN",
                            tint = SovereignGold,
                            modifier = Modifier.size(28.dp),
                        )
                        Column {
                            Text(
                                text = "ADMIN",
                                style = MaterialTheme.typography.titleLarge,
                                color = SovereignGold,
                            )
                            Text(
                                text = "Orders • APPROVE / REJECT",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                            )
                        }
                    }
                    Icon(
                        imageVector = KingIcons.ChevronRight,
                        contentDescription = null,
                        tint = SovereignGold,
                    )
                }
            }

            // Switch Mobile Number (Logout)
            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.dp, CrimsonRoyal.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
            ) {
                Icon(
                    imageVector = KingIcons.AutoMirroredLogout,
                    contentDescription = "Switch Mobile Number",
                    tint = CrimsonRoyal,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Switch Mobile Number", color = CrimsonRoyal, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Subtle Version Footer with hidden 5-tap Admin trigger
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        versionTapCount++
                        if (versionTapCount >= 5) {
                            versionTapCount = 0
                            onHiddenAdminTrigger()
                        }
                    }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "SYED VEO KING v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MutedSilver.copy(alpha = 0.7f),
                )
                Text(
                    text = "Google Veo 3 Fast Architecture • Android 6.0.1 Edition",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver.copy(alpha = 0.5f),
                )
            }
        }
    }
}

@Composable
fun AboutDeveloperScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isMuted by remember { mutableStateOf(false) }

    val mediaPlayer = remember {
        try {
            MediaPlayer.create(context.applicationContext, R.raw.sufi_qawwali)?.apply {
                isLooping = true
                setVolume(0.85f, 0.85f)
                setOnErrorListener { _, _, _ -> true }
                start()
            }
        } catch (_: Exception) {
            null
        }
    }

    fun stopSongImmediately() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        } catch (_: Exception) {}
    }

    BackHandler {
        stopSongImmediately()
        onBack()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    try {
                        if (mediaPlayer?.isPlaying == true) mediaPlayer.pause()
                    } catch (_: Exception) {}
                }
                Lifecycle.Event.ON_RESUME -> {
                    try {
                        if (mediaPlayer != null && !mediaPlayer.isPlaying && !isMuted) {
                            mediaPlayer.start()
                        }
                    } catch (_: Exception) {}
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stopSongImmediately()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "qawwali_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RoyalObsidian, RoyalNight, RoyalObsidian)
                )
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Top bar with immediate Back stop
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        stopSongImmediately()
                        onBack()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("about_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = SovereignGold,
                    )
                }

                Text(
                    text = "ABOUT DEVELOPER",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SovereignGold,
                )

                IconButton(
                    onClick = {
                        isMuted = !isMuted
                        try {
                            if (isMuted) {
                                mediaPlayer?.setVolume(0f, 0f)
                            } else {
                                mediaPlayer?.setVolume(0.85f, 0.85f)
                                if (mediaPlayer?.isPlaying == false) mediaPlayer.start()
                            }
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = if (isMuted) KingIcons.MusicOff else KingIcons.MusicNote,
                        contentDescription = if (isMuted) "Unmute Qawwali" else "Mute Qawwali",
                        tint = SovereignGold,
                    )
                }
            }

            // Sovereign Crest & Crown
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, SovereignGold, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_founder_crest_1797328599238),
                    contentDescription = "SYED TOHEED ALI Sovereign Crest",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }

            // Founder Identity
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SYED TOHEED ALI",
                    style = MaterialTheme.typography.displayMedium,
                    color = SovereignGold,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = SovereignGold.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, SovereignGold),
                ) {
                    Text(
                        text = "Founder of SYED VEO KING",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }

            // King Style Royal Card
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                border = BorderStroke(1.dp, GoldBorderSubtle),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_crown_logo_1797328595261),
                        contentDescription = "Crown Emblem",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(1.dp, SovereignGold, CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                    Text(
                        text = "Crafting Royal Cinema Intelligence for Creators",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "SYED VEO KING brings next-generation Urdu & English AI video creation, 100% reference face consistency, and parallel clip orchestration to every creator.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Sufi Qawwali Live Indicator
            Surface(
                color = RoyalSurfaceElevated,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = KingIcons.GraphicEq,
                            contentDescription = null,
                            tint = SovereignGold,
                        )
                        Text(
                            text = if (isMuted) "Sufi Qawwali Paused" else "Playing: Sanson Ki Mala Style Sufi Qawwali",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold,
                        )
                    }

                    // Animated Equalizer Bars
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.height(28.dp),
                    ) {
                        for (i in 0..13) {
                            val h = if (isMuted) 4f else (6f + 20f * abs(sin(wavePhase + i * 0.55f)))
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(h.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(SovereignGold),
                            )
                        }
                    }

                    Text(
                        text = "Harmonium + Tabla • Royalty-Free Loop • Stops automatically on Back",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Button(
                onClick = {
                    stopSongImmediately()
                    onBack()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SovereignGold,
                    contentColor = RoyalObsidian,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text("Back to App", fontWeight = FontWeight.Bold)
            }
        }
    }
}
