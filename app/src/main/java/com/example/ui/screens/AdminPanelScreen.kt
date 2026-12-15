package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AppStats
import com.example.model.OrderStatus
import com.example.model.PaymentOrder
import com.example.ui.DataUiState
import com.example.ui.components.KingIcons
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonRoyal
import com.example.ui.theme.EmeraldRoyal
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalObsidian
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalSurfaceElevated
import com.example.ui.theme.SovereignGold

@Composable
fun AdminPanelScreen(
    globalStats: AppStats,
    ordersState: DataUiState<List<PaymentOrder>>,
    onApproveOrder: (PaymentOrder) -> Unit,
    onRejectOrder: (PaymentOrder) -> Unit,
    onBack: () -> Unit,
) {
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedFilter by remember { mutableStateOf<OrderStatus?>(null) }

    BackHandler(onBack = onBack)

    if (previewBitmap != null) {
        Dialog(onDismissRequest = { previewBitmap = null }) {
            Surface(
                color = RoyalSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, SovereignGold),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Image(
                        bitmap = previewBitmap!!.asImageBitmap(),
                        contentDescription = "Receipt Screenshot Full",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { previewBitmap = null },
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = RoyalObsidian),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Close Preview", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalObsidian),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = SovereignGold,
                        )
                    }
                    Column {
                        Text(
                            text = "KING ADMIN PANEL",
                            style = MaterialTheme.typography.headlineLarge,
                            color = SovereignGold,
                        )
                        Text(
                            text = "Live Global Firebase Verification",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSilver,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Admin Unlocked",
                    tint = EmeraldRoyal,
                )
            }

            // Stats Row: Total Users, Total Videos, Total Orders
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AdminStatTile("Total Users", globalStats.totalUsers.toString(), Modifier.weight(1f))
                AdminStatTile("Total Videos", globalStats.totalVideos.toString(), Modifier.weight(1f))
                AdminStatTile("Total Orders", globalStats.totalOrders.toString(), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (ordersState) {
                is DataUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SovereignGold)
                    }
                }

                is DataUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                            border = BorderStroke(1.dp, CrimsonRoyal),
                        ) {
                            Text(
                                text = ordersState.message,
                                color = IvoryText,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(20.dp),
                            )
                        }
                    }
                }

                is DataUiState.Success -> {
                    val allOrders = ordersState.data
                    val pendingCount = allOrders.count { OrderStatus.fromRaw(it.status) == OrderStatus.PENDING }
                    val approvedCount = allOrders.count { OrderStatus.fromRaw(it.status) == OrderStatus.APPROVED }
                    val rejectedCount = allOrders.count { OrderStatus.fromRaw(it.status) == OrderStatus.REJECTED }
                    val orders = if (selectedFilter == null) {
                        allOrders
                    } else {
                        allOrders.filter { OrderStatus.fromRaw(it.status) == selectedFilter }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val filters = listOf(
                            null to "All (${allOrders.size})",
                            OrderStatus.PENDING to "Pending ($pendingCount)",
                            OrderStatus.APPROVED to "Approved ($approvedCount)",
                            OrderStatus.REJECTED to "Rejected ($rejectedCount)",
                        )
                        filters.forEach { (status, label) ->
                            FilterChip(
                                selected = selectedFilter == status,
                                onClick = { selectedFilter = status },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = RoyalSurfaceElevated,
                                    labelColor = ChampagneGold,
                                    selectedContainerColor = SovereignGold,
                                    selectedLabelColor = RoyalObsidian,
                                ),
                            )
                        }
                    }

                    if (orders.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = KingIcons.AutoMirroredReceiptLong,
                                    contentDescription = null,
                                    tint = SovereignGold.copy(alpha = 0.6f),
                                    modifier = Modifier.size(48.dp),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (allOrders.isEmpty()) "No Payment Orders Yet" else "No Orders in This Filter",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SovereignGold,
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(orders, key = { it.id }) { order ->
                                val decodedReceipt = remember(order.screenshotBase64) {
                                    decodeBase64Bitmap(order.screenshotBase64)
                                }
                                val statusEnum = OrderStatus.fromRaw(order.status)
                                val statusColor = when (statusEnum) {
                                    OrderStatus.APPROVED -> EmeraldRoyal
                                    OrderStatus.REJECTED -> CrimsonRoyal
                                    OrderStatus.PENDING -> AmberWarning
                                }

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                                    border = BorderStroke(1.dp, GoldBorderSubtle),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_order_${order.id}"),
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
                                                    text = "${order.userName} (${order.requestedPlan} • Rs. ${order.amountPkr})",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = SovereignGold,
                                                )
                                                Text(
                                                    text = "User Mobile ID: ${order.userId}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    color = MutedSilver,
                                                )
                                            }
                                            Surface(
                                                color = statusColor.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, statusColor),
                                            ) {
                                                Text(
                                                    text = order.status,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = statusColor,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                )
                                            }
                                        }

                                        Text(
                                            text = "Method: ${order.paymentMethod} (${order.receiverNumber})\nSender Number: ${order.senderNumber}\nTransaction ID: ${order.transactionId}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = IvoryText,
                                        )

                                        if (order.backupCode.isNotBlank()) {
                                            Surface(
                                                color = SovereignGold.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text(
                                                    text = "Issued 6-Digit Backup Code: ${order.backupCode}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    color = SovereignGold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                )
                                            }
                                        }

                                        if (decodedReceipt != null) {
                                            Image(
                                                bitmap = decodedReceipt.asImageBitmap(),
                                                contentDescription = "Receipt Screenshot",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(170.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(12.dp))
                                                    .clickable { previewBitmap = decodedReceipt },
                                                contentScale = ContentScale.Crop,
                                            )
                                        }

                                        if (statusEnum == OrderStatus.PENDING) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                OutlinedButton(
                                                    onClick = { onRejectOrder(order) },
                                                    border = BorderStroke(1.dp, CrimsonRoyal),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("reject_order_${order.id}"),
                                                ) {
                                                    Icon(Icons.Filled.Close, contentDescription = null, tint = CrimsonRoyal)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("REJECT", color = CrimsonRoyal, fontWeight = FontWeight.Bold)
                                                }
                                                Button(
                                                    onClick = { onApproveOrder(order) },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = EmeraldRoyal,
                                                        contentColor = RoyalObsidian,
                                                    ),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("approve_order_${order.id}"),
                                                ) {
                                                    Icon(Icons.Filled.Check, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("APPROVE", fontWeight = FontWeight.Bold)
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
}

@Composable
private fun AdminStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = RoyalSurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GoldBorderSubtle),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = JetBrainsMonoFamily,
                color = SovereignGold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold,
            )
        }
    }
}

private fun decodeBase64Bitmap(base64: String): Bitmap? {
    if (base64.isBlank()) return null
    return try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}
