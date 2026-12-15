package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.GeneratedVideoRecord
import com.example.ui.DataUiState
import com.example.ui.components.RoyalSectionTitle
import com.example.ui.components.shareVideoFile
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonRoyal
import com.example.ui.theme.EmeraldRoyal
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalObsidian
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalSurfaceElevated
import com.example.ui.theme.SovereignGold
import java.io.File

@Composable
fun MyVideosScreen(
    videosState: DataUiState<List<GeneratedVideoRecord>>,
    onPlayVideo: (GeneratedVideoRecord) -> Unit,
    onDeleteVideo: (GeneratedVideoRecord) -> Unit,
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalObsidian),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                RoyalSectionTitle(
                    title = "My Videos",
                    subtitle = "All your AI creations saved in one royal vault",
                )
            }

            when (videosState) {
                is DataUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SovereignGold)
                    }
                }

                is DataUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = videosState.message,
                            color = CrimsonRoyal,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                is DataUiState.Success -> {
                    val list = videosState.data
                    if (list.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Movie,
                                    contentDescription = null,
                                    tint = SovereignGold.copy(alpha = 0.7f),
                                    modifier = Modifier.size(56.dp),
                                )
                                Text(
                                    text = "No Royal Videos Yet",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SovereignGold,
                                )
                                Text(
                                    text = "Write any Urdu or English prompt in Studio or tap a Viral Template to create your first AI video.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(list, key = { it.id }) { video ->
                                val fileExists = video.localFilePath.isNotBlank() && File(video.localFilePath).exists()
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                                    border = BorderStroke(1.dp, GoldBorderSubtle),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("my_video_card_${video.id}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = video.title,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = SovereignGold,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Surface(
                                                color = RoyalSurfaceElevated,
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, GoldBorderSubtle),
                                            ) {
                                                Text(
                                                    text = "${video.durationSeconds}s • ${video.quality}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ChampagneGold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                )
                                            }
                                        }

                                        Text(
                                            text = video.originalPrompt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = IvoryText,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )

                                        Text(
                                            text = "Seed #${video.seed} • ${video.clipCount} Clips • ${video.actualSizeMb} MB" +
                                                if (video.watermarked) " • Watermarked" else " • Clean HD",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (video.watermarked) MutedSilver else EmeraldRoyal,
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Button(
                                                onClick = { onPlayVideo(video) },
                                                enabled = fileExists,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = SovereignGold,
                                                    contentColor = RoyalObsidian,
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp),
                                            ) {
                                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (fileExists) "Play Video" else "File Not On Device",
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = { shareVideoFile(context, video.localFilePath, video.title) },
                                                enabled = fileExists,
                                                border = BorderStroke(1.dp, GoldBorderSubtle),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.height(48.dp),
                                            ) {
                                                Icon(Icons.Filled.Share, contentDescription = "Share Video", tint = ChampagneGold)
                                            }

                                            IconButton(
                                                onClick = { onDeleteVideo(video) },
                                                modifier = Modifier.size(48.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Delete,
                                                    contentDescription = "Delete Video",
                                                    tint = CrimsonRoyal,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
