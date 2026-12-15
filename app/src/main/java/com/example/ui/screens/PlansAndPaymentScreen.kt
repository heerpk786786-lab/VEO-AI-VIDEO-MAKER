package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.PaymentOrder
import com.example.model.SubscriptionPlan
import com.example.model.UserProfile
import com.example.ui.DataUiState
import com.example.ui.components.KingIcons
import com.example.ui.components.RoyalSectionTitle
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonRoyal
import com.example.ui.theme.EmeraldRoyal
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalNight
import com.example.ui.theme.RoyalObsidian
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.RoyalSurfaceElevated
import com.example.ui.theme.SovereignGold

@Composable
fun PlansAndPaymentScreen(
    profile: UserProfile,
    ordersState: DataUiState<List<PaymentOrder>>,
    onSubmitPaymentOrder: (
        requestedPlan: SubscriptionPlan,
        paymentMethod: PaymentMethod,
        senderNumber: String,
        transactionId: String,
        screenshotBitmap: Bitmap?,
        onSuccess: () -> Unit,
    ) -> Unit,
    onRestoreBackupCode: (code: String, onSuccess: () -> Unit) -> Unit,
) {
    val context = LocalContext.current
    var selectedPlanToBuy by rememberSaveable { mutableStateOf(SubscriptionPlan.PRO) }
    var selectedMethod by rememberSaveable { mutableStateOf(PaymentMethod.EASYPAISA) }
    var senderNumber by rememberSaveable { mutableStateOf("") }
    var transactionId by rememberSaveable { mutableStateOf("") }
    var screenshotBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var restoreCodeInput by rememberSaveable { mutableStateOf("") }

    val legacyReceiptPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                screenshotBitmap = decodeReceiptUri(context, uri)
            }
        },
    )

    val receiptPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                screenshotBitmap = decodeReceiptUri(context, uri)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RoyalSectionTitle(
                title = "Royal Plans & Upgrade",
                subtitle = "Mobile ID: ${profile.phoneNumber.ifBlank { profile.userId }} • ${profile.subscriptionPlan.title}",
            )

            if (profile.backupCode.isNotBlank()) {
                Surface(
                    color = RoyalNight,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, SovereignGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("active_backup_code_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = KingIcons.Key,
                                    contentDescription = null,
                                    tint = SovereignGold,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "YOUR UNIQUE 6-DIGIT BACKUP CODE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = profile.backupCode,
                                style = MaterialTheme.typography.displayMedium,
                                fontFamily = JetBrainsMonoFamily,
                                color = SovereignGold,
                            )
                            Text(
                                text = "Save this code to restore your ${profile.subscriptionPlan.title} on any device.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver,
                            )
                        }
                        IconButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("SYED VEO KING Backup Code", profile.backupCode))
                                Toast.makeText(context, "Backup Code ${profile.backupCode} copied!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("copy_backup_code_button"),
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

            // 3 Plan Cards
            PlanComparisonCard(
                plan = SubscriptionPlan.FREE,
                priceLabel = "0 Rs",
                features = listOf(
                    "Daily 3 Videos FREE",
                    "Any Length (20 Sec to 90 Sec)",
                    "Any Quality (FAST / HD / ULTRA HD)",
                    "Watermark: \"Made with SYED VEO KING\"",
                ),
                isCurrent = profile.subscriptionPlan == SubscriptionPlan.FREE,
                isSelectedForPurchase = false,
                onSelect = null,
            )

            PlanComparisonCard(
                plan = SubscriptionPlan.PRO,
                priceLabel = "499 Rs / Month",
                features = listOf(
                    "Daily 10 Videos",
                    "No Watermark",
                    "Any Length (20s–90s) & Ultra HD",
                    "Fast Priority Generation",
                ),
                isCurrent = profile.subscriptionPlan == SubscriptionPlan.PRO,
                isSelectedForPurchase = selectedPlanToBuy == SubscriptionPlan.PRO,
                onSelect = { selectedPlanToBuy = SubscriptionPlan.PRO },
            )

            PlanComparisonCard(
                plan = SubscriptionPlan.KING,
                priceLabel = "999 Rs / Month",
                features = listOf(
                    "Unlimited Daily Videos",
                    "No Watermark",
                    "Fastest Priority Parallel Engine",
                    "VIP Support",
                ),
                isCurrent = profile.subscriptionPlan == SubscriptionPlan.KING,
                isSelectedForPurchase = selectedPlanToBuy == SubscriptionPlan.KING,
                onSelect = { selectedPlanToBuy = SubscriptionPlan.KING },
            )

            // Pakistan Payment System (Easypaisa / JazzCash ONLY)
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_verify_card"),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Upgrade to ${selectedPlanToBuy.title} (Rs. ${selectedPlanToBuy.pricePkr})",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SovereignGold,
                    )
                    Text(
                        text = "Pakistan Payment Only — Select Easypaisa or JazzCash, send Rs. ${selectedPlanToBuy.pricePkr}, then fill Verify Form below.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver,
                    )

                    // Payment Method Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PaymentMethod.entries.forEach { method ->
                            val isSelected = selectedMethod == method
                            Surface(
                                onClick = { selectedMethod = method },
                                color = if (isSelected) SovereignGold.copy(alpha = 0.16f) else RoyalSurfaceElevated,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) SovereignGold else GoldBorderSubtle,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("method_${method.id.lowercase()}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = method.displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (isSelected) SovereignGold else IvoryText,
                                    )
                                    Text(
                                        text = method.accountNumber,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = ChampagneGold,
                                    )
                                }
                            }
                        }
                    }

                    // Receiver Account Card with Copy Button
                    Surface(
                        color = RoyalNight,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Send Rs. ${selectedPlanToBuy.pricePkr} to ${selectedMethod.displayName}:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold,
                                )
                                Text(
                                    text = selectedMethod.accountNumber,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = SovereignGold,
                                )
                                Text(
                                    text = "Account Title: ${selectedMethod.accountTitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSilver,
                                )
                            }
                            IconButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Account Number", selectedMethod.accountNumber))
                                    Toast.makeText(context, "Copied ${selectedMethod.accountNumber}", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = KingIcons.ContentCopy,
                                    contentDescription = "Copy Payment Number",
                                    tint = SovereignGold,
                                )
                            }
                        }
                    }

                    // 1. Screenshot Upload
                    OutlinedButton(
                        onClick = {
                            try {
                                receiptPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            } catch (_: Exception) {
                                try {
                                    legacyReceiptPicker.launch("image/*")
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Gallery picker unavailable", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        border = BorderStroke(1.dp, SovereignGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("upload_receipt_button"),
                    ) {
                        Icon(
                            imageVector = KingIcons.AddPhotoAlternate,
                            contentDescription = "Upload Screenshot",
                            tint = SovereignGold,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (screenshotBitmap == null) "1. Upload Payment Receipt Screenshot" else "Receipt Screenshot Attached ✓ (Tap to Change)",
                            color = ChampagneGold,
                        )
                    }

                    if (screenshotBitmap != null) {
                        Image(
                            bitmap = screenshotBitmap!!.asImageBitmap(),
                            contentDescription = "Payment Receipt Preview",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, GoldBorderSubtle, RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }

                    // 2. Sender Mobile Number
                    OutlinedTextField(
                        value = senderNumber,
                        onValueChange = { senderNumber = it },
                        label = { Text("2. Sender Mobile Number (Jis number se bheja)") },
                        placeholder = { Text("03XXXXXXXXX", color = MutedSilver.copy(alpha = 0.6f)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SovereignGold,
                            unfocusedBorderColor = GoldBorderSubtle,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText,
                            focusedLabelColor = SovereignGold,
                            unfocusedLabelColor = MutedSilver,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sender_number_input"),
                    )

                    // 3. Transaction / Order ID from SMS
                    OutlinedTextField(
                        value = transactionId,
                        onValueChange = { transactionId = it },
                        label = { Text("3. Transaction / Order ID from SMS") },
                        placeholder = { Text("e.g. 241215987654", color = MutedSilver.copy(alpha = 0.6f)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SovereignGold,
                            unfocusedBorderColor = GoldBorderSubtle,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText,
                            focusedLabelColor = SovereignGold,
                            unfocusedLabelColor = MutedSilver,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("transaction_id_input"),
                    )

                    Button(
                        onClick = {
                            onSubmitPaymentOrder(
                                selectedPlanToBuy,
                                selectedMethod,
                                senderNumber,
                                transactionId,
                                screenshotBitmap,
                            ) {
                                senderNumber = ""
                                transactionId = ""
                                screenshotBitmap = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = RoyalObsidian,
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("submit_payment_order_button"),
                    ) {
                        Text(
                            text = "SUBMIT FOR ADMIN APPROVAL",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Recent Orders Status
            if (ordersState is DataUiState.Success && ordersState.data.isNotEmpty()) {
                Text(
                    text = "Your Payment Orders",
                    style = MaterialTheme.typography.titleLarge,
                    color = SovereignGold,
                )
                ordersState.data.forEach { order ->
                    val statusColor = when (OrderStatus.fromRaw(order.status)) {
                        OrderStatus.APPROVED -> EmeraldRoyal
                        OrderStatus.REJECTED -> CrimsonRoyal
                        OrderStatus.PENDING -> AmberWarning
                    }
                    Surface(
                        color = RoyalSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${order.requestedPlan} PLAN • Rs. ${order.amountPkr}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText,
                                )
                                Text(
                                    text = "${order.paymentMethod} • TID: ${order.transactionId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSilver,
                                )
                                if (order.backupCode.isNotBlank()) {
                                    Text(
                                        text = "Backup Code: ${order.backupCode}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = SovereignGold,
                                    )
                                }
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
                    }
                }
            }

            // Restore Plan with 6-Digit Backup Code
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                border = BorderStroke(1.dp, GoldBorderSubtle),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Restore Plan with 6-Digit Backup Code",
                        style = MaterialTheme.typography.titleLarge,
                        color = SovereignGold,
                    )
                    Text(
                        text = "Changed phone or number? Enter your unique 6-digit Backup Code (e.g. 884739) to restore PRO or KING immediately.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver,
                    )
                    OutlinedTextField(
                        value = restoreCodeInput,
                        onValueChange = { raw ->
                            restoreCodeInput = raw.filter { it.isDigit() }.take(6)
                        },
                        label = { Text("Enter 6-Digit Backup Code") },
                        placeholder = { Text("884739", color = MutedSilver.copy(alpha = 0.6f)) },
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
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plans_restore_code_input"),
                    )
                    OutlinedButton(
                        onClick = {
                            onRestoreBackupCode(restoreCodeInput) {
                                restoreCodeInput = ""
                            }
                        },
                        enabled = restoreCodeInput.length == 6,
                        border = BorderStroke(1.dp, SovereignGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("plans_restore_code_button"),
                    ) {
                        Icon(
                            imageVector = KingIcons.Key,
                            contentDescription = null,
                            tint = SovereignGold,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "RESTORE MY PLAN",
                            color = SovereignGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PlanComparisonCard(
    plan: SubscriptionPlan,
    priceLabel: String,
    features: List<String>,
    isCurrent: Boolean,
    isSelectedForPurchase: Boolean,
    onSelect: (() -> Unit)?,
) {
    Card(
        onClick = { onSelect?.invoke() },
        enabled = onSelect != null,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelectedForPurchase) RoyalSurfaceElevated else RoyalSurface,
        ),
        border = BorderStroke(
            width = if (isSelectedForPurchase || isCurrent) 1.5.dp else 1.dp,
            color = when {
                isCurrent -> EmeraldRoyal
                isSelectedForPurchase -> SovereignGold
                else -> GoldBorderSubtle
            },
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = KingIcons.WorkspacePremium,
                        contentDescription = null,
                        tint = SovereignGold,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = SovereignGold,
                    )
                }
                Text(
                    text = priceLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold,
                )
            }

            features.forEach { feat ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldRoyal,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = feat,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText,
                    )
                }
            }

            if (isCurrent) {
                Surface(
                    color = EmeraldSurface,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "ACTIVE PLAN",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldRoyal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            } else if (onSelect != null) {
                Text(
                    text = if (isSelectedForPurchase) "Selected for Upgrade ✓" else "Tap to Select ${plan.title}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelectedForPurchase) SovereignGold else MutedSilver,
                )
            }
        }
    }
}

private fun decodeReceiptUri(context: Context, uri: Uri): Bitmap? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        var sampleSize = 1
        while (boundsOpts.outWidth / sampleSize > 1080 || boundsOpts.outHeight / sampleSize > 1080) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    } catch (_: Exception) {
        null
    }
}
