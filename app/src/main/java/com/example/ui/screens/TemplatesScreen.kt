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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ViralTemplatesData
import com.example.model.ViralTemplate
import com.example.ui.components.RoyalSectionTitle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalObsidian
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalSurfaceElevated
import com.example.ui.theme.SovereignGold

@Composable
fun TemplatesScreen(
    onUseTemplateOneClick: (ViralTemplate) -> Unit,
) {
    val categories = listOf("All", "Viral", "Royal", "Comedy", "Kids", "News", "Vlog")
    var selectedCategory by remember { mutableStateOf("All") }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") ViralTemplatesData.templates
        else ViralTemplatesData.templates.filter { it.category.equals(selectedCategory, ignoreCase = true) }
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
                .fillMaxSize(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                RoyalSectionTitle(
                    title = "20 Viral Templates",
                    subtitle = "1-Click Generation • Character & Location Locked",
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(categories) { category ->
                    val selected = selectedCategory == category
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SovereignGold,
                            selectedLabelColor = RoyalObsidian,
                            containerColor = RoyalSurfaceElevated,
                            labelColor = IvoryText,
                        ),
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.id }) { template ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                        border = BorderStroke(1.dp, GoldBorderSubtle),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("template_card_${template.id}"),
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = template.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SovereignGold,
                                    )
                                    Text(
                                        text = template.urduTag,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ChampagneGold,
                                    )
                                }
                                Surface(
                                    color = RoyalSurfaceElevated,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, GoldBorderSubtle),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Timer,
                                            contentDescription = null,
                                            tint = SovereignGold,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${template.recommendedSeconds}s • ${template.category}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = IvoryText,
                                        )
                                    }
                                }
                            }

                            Text(
                                text = template.prompt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )

                            Button(
                                onClick = { onUseTemplateOneClick(template) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SovereignGold,
                                    contentColor = RoyalObsidian,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("template_generate_${template.id}"),
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "1-Click Generate (${template.recommendedSeconds}s HD)",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
