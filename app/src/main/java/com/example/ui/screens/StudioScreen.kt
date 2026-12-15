package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.ClipStage
import com.example.model.GenerationUiState
import com.example.model.SubscriptionPlan
import com.example.model.UserProfile
import com.example.model.VideoQuality
import com.example.ui.components.KingIcons
import com.example.ui.components.RoyalExoVideoPlayer
import com.example.ui.components.formatMmSs
import com.example.ui.components.shareVideoFile
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonRoyal
import com.example.ui.theme.EmeraldRoyal
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalNight
import com.example.ui.theme.RoyalObsidian
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalSurfaceElevated
import com.example.ui.theme.SovereignGold
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioScreen(
    profile: UserProfile,
    remainingToday: Int,
    generationState: GenerationUiState,
    onGenerateClick: (prompt: String, durationSeconds: Int, quality: VideoQuality, referenceBitmap: Bitmap?) -> Unit,
    onResetToIdle: () -> Unit,
    onUpgradeClick: () -> Unit,
) {
    val context = LocalContext.current
    var promptText by rememberSaveable { mutableStateOf("") }
    var durationSeconds by rememberSaveable { mutableIntStateOf(30) }
    var selectedQuality by rememberSaveable { mutableStateOf(VideoQuality.HD) }
    var referenceBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {},
    )

    val legacyPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                referenceBitmap = decodeUriToBitmap(context, uri)
            }
        },
    )

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                referenceBitmap = decodeUriToBitmap(context, uri)
            }
        },
    )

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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (generationState) {
                is GenerationUiState.Generating -> {
                    GeneratingDashboardCard(state = generationState)
                }

                is GenerationUiState.Completed -> {
                    CompletedVideoCard(
                        state = generationState,
                        onCreateAnother = onResetToIdle,
                        onShare = { shareVideoFile(context, generationState.video.localFilePath, generationState.video.title) },
                    )
                }

                is GenerationUiState.Error -> {
                    GenerationErrorCard(
                        message = generationState.message,
                        onRetry = onResetToIdle,
                    )
                }

                is GenerationUiState.Idle -> {
                    // Hero Banner Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(22.dp)),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_royal_studio_banner_1797328596734),
                            contentDescription = "Royal Cinema Studio",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            RoyalObsidian.copy(alpha = 0.92f),
                                            RoyalObsidian.copy(alpha = 0.55f),
                                            RoyalObsidian.copy(alpha = 0.25f),
                                        )
                                    )
                                )
                                .padding(16.dp),
                        ) {
                            Column(
                                modifier = Modifier.align(Alignment.CenterStart),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    color = SovereignGold.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f)),
                                ) {
                                    Text(
                                        text = "VEO 3 FAST • PARALLEL ENGINE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Text(
                                    text = "Create Royal AI Videos",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = IvoryText,
                                )
                                Text(
                                    text = "Urdu or English prompt • 20s to 90s • 100% Face Match",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChampagneGold,
                                )
                            }
                        }
                    }

                    // Daily Quota Notice if low
                    if (profile.subscriptionPlan == SubscriptionPlan.FREE && remainingToday <= 1) {
                        Surface(
                            color = RoyalSurfaceElevated,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (remainingToday == 0) "Daily 3/3 Free Videos Used" else "1 Free Video Left Today",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold,
                                )
                                OutlinedButton(
                                    onClick = onUpgradeClick,
                                    border = BorderStroke(1.dp, SovereignGold),
                                ) {
                                    Text("Upgrade", color = SovereignGold)
                                }
                            }
                        }
                    }

                    // Prompt Input Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                        border = BorderStroke(1.dp, GoldBorderSubtle),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Smart Prompt (Urdu / English)",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SovereignGold,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = KingIcons.AutoAwesome,
                                        contentDescription = null,
                                        tint = ImperialGold,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Auto Veo 3",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold,
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = promptText,
                                onValueChange = { promptText = it },
                                placeholder = {
                                    Text(
                                        "Apna prompt likhen (Urdu ya English mein)... e.g. Is ko Dulha bana do",
                                        color = MutedSilver.copy(alpha = 0.7f),
                                    )
                                },
                                minLines = 3,
                                maxLines = 6,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SovereignGold,
                                    unfocusedBorderColor = GoldBorderSubtle,
                                    focusedTextColor = IvoryText,
                                    unfocusedTextColor = IvoryText,
                                    cursorColor = SovereignGold,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("prompt_input_field"),
                            )

                            // Reference Image Picker
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        } catch (_: Exception) {
                                            try {
                                                legacyPhotoPickerLauncher.launch("image/*")
                                            } catch (_: Exception) {
                                                Toast.makeText(context, "Gallery picker unavailable", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.75f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("reference_image_button"),
                                ) {
                                    Icon(
                                        imageVector = KingIcons.AddPhotoAlternate,
                                        contentDescription = "Upload Reference Image",
                                        tint = SovereignGold,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (referenceBitmap == null) "Upload Reference Image" else "Change Reference Photo",
                                        color = ChampagneGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                if (referenceBitmap != null) {
                                    Box(modifier = Modifier.size(52.dp)) {
                                        Image(
                                            bitmap = referenceBitmap!!.asImageBitmap(),
                                            contentDescription = "Selected Reference Face",
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(1.5.dp, SovereignGold, RoundedCornerShape(12.dp)),
                                            contentScale = ContentScale.Crop,
                                        )
                                        Surface(
                                            color = RoyalObsidian,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .align(Alignment.TopEnd)
                                                .clickable { referenceBitmap = null },
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Remove reference image",
                                                tint = IvoryText,
                                                modifier = Modifier.padding(2.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(visible = referenceBitmap != null) {
                                Surface(
                                    color = EmeraldSurface,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, EmeraldRoyal.copy(alpha = 0.5f)),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = KingIcons.Shield,
                                            contentDescription = null,
                                            tint = EmeraldRoyal,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "100% Face, Outfit & Location Consistency Locked Across All Clips",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = IvoryText,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Video Length Card (20s to 90s)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                        border = BorderStroke(1.dp, GoldBorderSubtle),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = KingIcons.Timer,
                                        contentDescription = null,
                                        tint = SovereignGold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Video Length",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SovereignGold,
                                    )
                                }
                                Text(
                                    text = "$durationSeconds Seconds (${formatMmSs(durationSeconds)})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = ChampagneGold,
                                )
                            }

                            Slider(
                                value = durationSeconds.toFloat(),
                                onValueChange = { durationSeconds = it.roundToInt().coerceIn(20, 90) },
                                valueRange = 20f..90f,
                                colors = SliderDefaults.colors(
                                    thumbColor = SovereignGold,
                                    activeTrackColor = SovereignGold,
                                    inactiveTrackColor = RoyalSurfaceElevated,
                                ),
                                modifier = Modifier.testTag("duration_slider"),
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf(20, 30, 45, 60, 90).forEach { sec ->
                                    val selected = durationSeconds == sec
                                    FilterChip(
                                        selected = selected,
                                        onClick = { durationSeconds = sec },
                                        label = {
                                            Text(if (sec == 90) "90s (1.5m)" else "${sec}s")
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SovereignGold,
                                            selectedLabelColor = RoyalObsidian,
                                            containerColor = RoyalSurfaceElevated,
                                            labelColor = IvoryText,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    // Quality Options Card (FAST / HD / ULTRA HD)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                        border = BorderStroke(1.dp, GoldBorderSubtle),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Quality & Auto-Compress Size",
                                style = MaterialTheme.typography.titleLarge,
                                color = SovereignGold,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                VideoQuality.entries.forEach { quality ->
                                    val isSelected = selectedQuality == quality
                                    val estMb = quality.targetMbForDuration(durationSeconds)
                                    Surface(
                                        onClick = { selectedQuality = quality },
                                        color = if (isSelected) SovereignGold.copy(alpha = 0.16f) else RoyalSurfaceElevated,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) SovereignGold else GoldBorderSubtle,
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("quality_${quality.id.lowercase()}"),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                text = quality.label,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (isSelected) SovereignGold else IvoryText,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                            )
                                            Text(
                                                text = "~$estMb MB",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = ChampagneGold,
                                            )
                                            Text(
                                                text = "(${quality.mbFor90Sec}MB/90s)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedSilver,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Generate CTA
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!granted) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                            onGenerateClick(promptText, durationSeconds, selectedQuality, referenceBitmap)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("generate_video_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = RoyalObsidian,
                        ),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Icon(
                            imageVector = KingIcons.MovieCreation,
                            contentDescription = null,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "GENERATE ROYAL VIDEO",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Text(
                        text = if (profile.subscriptionPlan.hasWatermark) {
                            "Free Plan includes \"Made with SYED VEO KING\" watermark. Upgrade to PRO/KING for clean export."
                        } else {
                            "${profile.subscriptionPlan.title} Active • Clean No-Watermark Export Enabled"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeneratingDashboardCard(state: GenerationUiState.Generating) {
    val animatedProgress by animateFloatAsState(
        targetValue = state.progressFraction.coerceIn(0f, 1f),
        label = "gen_progress",
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalSurface),
        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("generating_dashboard"),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                color = SovereignGold.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f)),
            ) {
                Text(
                    text = "PARALLEL VEO 3 FAST • SEED #${state.seed}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            // Big Timer: 00:00 / 01:30
            Text(
                text = "${formatMmSs(state.elapsedGenSeconds.coerceAtMost(state.durationSeconds))} / ${formatMmSs(state.durationSeconds)}",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = SovereignGold,
                modifier = Modifier.testTag("big_generation_timer"),
            )

            // Progress Bar 0% to 100%
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = SovereignGold,
                    trackColor = RoyalSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50)),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${(animatedProgress * 100).roundToInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = SovereignGold,
                    )
                    Text(
                        text = "${state.quality.label} • ${state.clips.size} Parallel Clips",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                    )
                }
            }

            // Below Timer Remaining Time: "Video Ban Rahi Hai... Bacha Hua Time: 02:10"
            Surface(
                color = RoyalNight,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldBorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "${state.statusHeadline} Bacha Hua Time: ${formatMmSs(state.remainingGenSeconds)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(12.dp)
                        .testTag("remaining_time_banner"),
                )
            }

            // Clip Status Grid: Clip 1 Done, Clip 2 Done...
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Parallel Clip Pipeline",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.clips.forEach { clip ->
                        val isDone = clip.stage == ClipStage.DONE
                        val isActive = clip.stage == ClipStage.GENERATING
                        Surface(
                            color = when {
                                isDone -> EmeraldSurface
                                isActive -> SovereignGold.copy(alpha = 0.16f)
                                else -> RoyalSurfaceElevated
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isDone -> EmeraldRoyal
                                    isActive -> SovereignGold
                                    else -> GoldBorderSubtle
                                },
                            ),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                when {
                                    isDone -> Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldRoyal,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    isActive -> CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        color = SovereignGold,
                                        strokeWidth = 2.dp,
                                    )
                                    else -> Icon(
                                        imageVector = KingIcons.SlowMotionVideo,
                                        contentDescription = null,
                                        tint = MutedSilver,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                                Text(
                                    text = when (clip.stage) {
                                        ClipStage.DONE -> "Clip ${clip.clipIndex + 1} Done"
                                        ClipStage.GENERATING -> "Clip ${clip.clipIndex + 1} Active"
                                        ClipStage.QUEUED -> "Clip ${clip.clipIndex + 1} Queued"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDone) EmeraldRoyal else IvoryText,
                                )
                            }
                        }
                    }
                }
            }

            // Smart Prompt & Character Consistency Lock Summary
            Surface(
                color = RoyalNight,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldBorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Character & Location Consistency Locked",
                        style = MaterialTheme.typography.labelLarge,
                        color = SovereignGold,
                    )
                    Text(
                        text = "Prompt: ${state.englishPrompt}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Character: ${state.characterDescription}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Background: ${state.locationDescription}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Text(
                text = "You can minimize the app — generation continues in background and notifies \"Apki Video Tayyar Hai!\"",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSilver,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CompletedVideoCard(
    state: GenerationUiState.Completed,
    onCreateAnother: () -> Unit,
    onShare: () -> Unit,
) {
    val video = state.video
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("completed_video_view"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            color = EmeraldSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, EmeraldRoyal),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldRoyal,
                    modifier = Modifier.size(24.dp),
                )
                Column {
                    Text(
                        text = "${video.durationSeconds} Second ki Video Tayyar Hai!",
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryText,
                    )
                    Text(
                        text = "00:00 / ${formatMmSs(video.durationSeconds.toInt())} • ${video.quality} • ${video.actualSizeMb} MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                    )
                }
            }
        }

        RoyalExoVideoPlayer(
            filePath = video.localFilePath,
            watermarked = video.watermarked,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onShare,
                border = BorderStroke(1.dp, SovereignGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("share_video_button"),
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, tint = SovereignGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share MP4", color = SovereignGold)
            }
            Button(
                onClick = onCreateAnother,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SovereignGold,
                    contentColor = RoyalObsidian,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("create_another_button"),
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Video", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GenerationErrorCard(
    message: String,
    onRetry: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RoyalSurface),
        border = BorderStroke(1.5.dp, CrimsonRoyal),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("generation_error_card"),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Veo Video Generation Stopped",
                style = MaterialTheme.typography.headlineMedium,
                color = SovereignGold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = IvoryText,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SovereignGold,
                    contentColor = RoyalObsidian,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("error_retry_button"),
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Back to Studio", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun decodeUriToBitmap(context: android.content.Context, uri: Uri): Bitmap? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        var sampleSize = 1
        while (boundsOpts.outWidth / sampleSize > 1080 || boundsOpts.outHeight / sampleSize > 1080) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null
        if (decoded.isMutable) decoded else decoded.copy(Bitmap.Config.ARGB_8888, true)
    } catch (_: Exception) {
        null
    }
}
