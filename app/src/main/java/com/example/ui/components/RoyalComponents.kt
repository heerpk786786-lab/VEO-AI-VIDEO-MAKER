package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.model.SubscriptionPlan
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonRoyal
import com.example.ui.theme.EmeraldRoyal
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalNight
import com.example.ui.theme.RoyalObsidian
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalSurfaceElevated
import com.example.ui.theme.SovereignGold
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RoyalCrownTopBar(
    plan: SubscriptionPlan,
    remainingToday: Int,
    onPlanClick: () -> Unit,
    onOpenSideMenu: () -> Unit,
    onHiddenAdminTrigger: () -> Unit,
) {
    var tapCount by remember { mutableStateOf(0) }
    var lastTapMs by remember { mutableStateOf(0L) }

    Surface(
        color = RoyalObsidian.copy(alpha = 0.96f),
        border = BorderStroke(0.5.dp, GoldBorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onOpenSideMenu,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("open_side_menu_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Open Side Menu",
                    tint = SovereignGold,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .combinedClickable(
                        onClick = {
                            val now = System.currentTimeMillis()
                            if (now - lastTapMs > 1800L) tapCount = 0
                            lastTapMs = now
                            tapCount++
                            if (tapCount >= 5) {
                                tapCount = 0
                                onHiddenAdminTrigger()
                            }
                        },
                        onLongClick = onHiddenAdminTrigger,
                    )
                    .testTag("royal_brand_header"),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, SovereignGold, CircleShape),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_crown_logo_1797328595261),
                        contentDescription = "SYED VEO KING Crown Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "SYED VEO KING",
                        style = MaterialTheme.typography.titleLarge,
                        color = SovereignGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Veo 3 Fast AI Studio",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                        maxLines = 1,
                    )
                }
            }

            Surface(
                onClick = onPlanClick,
                color = RoyalSurfaceElevated,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
                modifier = Modifier.testTag("header_plan_badge"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = KingIcons.WorkspacePremium,
                        contentDescription = "Active Plan",
                        tint = SovereignGold,
                        modifier = Modifier.size(16.dp),
                    )
                    val quotaLabel = if (plan == SubscriptionPlan.KING) {
                        "KING • ∞"
                    } else {
                        "${plan.id} • $remainingToday left"
                    }
                    Text(
                        text = quotaLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                    )
                }
            }
        }
    }
}

@Composable
fun RoyalExoVideoPlayer(
    filePath: String,
    watermarked: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var playbackError by remember(filePath) { mutableStateOf<String?>(null) }
    val exoPlayer = remember(filePath) {
        try {
            ExoPlayer.Builder(context).build().apply {
                addListener(object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        playbackError = "Video playback issue on device (${error.errorCodeName})"
                    }
                })
                val uri = Uri.fromFile(File(filePath))
                setMediaItem(MediaItem.fromUri(uri))
                repeatMode = Player.REPEAT_MODE_ONE
                playWhenReady = true
                prepare()
            }
        } catch (t: Throwable) {
            playbackError = "Video player unavailable on this device (${t.localizedMessage ?: "codec error"})"
            null
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            try {
                exoPlayer?.stop()
                exoPlayer?.release()
            } catch (_: Throwable) {}
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(9f / 14f)
            .clip(RoundedCornerShape(20.dp))
            .background(RoyalNight)
            .border(1.5.dp, SovereignGold.copy(alpha = 0.75f), RoundedCornerShape(20.dp)),
    ) {
        if (playbackError != null || exoPlayer == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = playbackError ?: "Unable to initialize video player.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampagneGold,
                )
            }
        } else {
            AndroidView(
                factory = { ctx ->
                    val pv = LayoutInflater.from(ctx).inflate(R.layout.royal_player_view, null, false) as PlayerView
                    pv.apply {
                        player = exoPlayer
                        useController = true
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (watermarked) {
            Surface(
                color = RoyalObsidian.copy(alpha = 0.72f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            ) {
                Text(
                    text = "Made with SYED VEO KING",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

fun shareVideoFile(context: Context, filePath: String, title: String) {
    val file = File(filePath)
    if (!file.exists()) return
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "video/mp4"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, "Created with SYED VEO KING")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share Royal Video"))
}

@Composable
fun AdminPasswordDialog(
    onDismiss: () -> Unit,
    onVerifyPassword: (String) -> Boolean,
) {
    var password by remember { mutableStateOf("") }
    var wrongPassword by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalSurface,
        titleContentColor = SovereignGold,
        textContentColor = IvoryText,
        icon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Admin Lock",
                tint = SovereignGold,
            )
        },
        title = {
            Text(
                text = "ADMIN CONTROL ACCESS",
                style = MaterialTheme.typography.headlineLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter Admin Password to manage Easypaisa / JazzCash orders and platform analytics.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver,
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        wrongPassword = false
                    },
                    label = { Text("Admin Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = wrongPassword,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SovereignGold,
                        unfocusedBorderColor = GoldBorderSubtle,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        focusedLabelColor = SovereignGold,
                        unfocusedLabelColor = MutedSilver,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input"),
                )
                if (wrongPassword) {
                    Text(
                        text = "Incorrect admin password.",
                        color = CrimsonRoyal,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (onVerifyPassword(password)) {
                        onDismiss()
                    } else {
                        wrongPassword = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SovereignGold,
                    contentColor = RoyalObsidian,
                ),
                modifier = Modifier.testTag("admin_unlock_button"),
            ) {
                Text("UNLOCK", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedSilver)
            }
        },
    )
}

@Composable
fun RoyalSectionTitle(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = SovereignGold,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSilver,
            )
        }
    }
}

fun formatMmSs(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}
