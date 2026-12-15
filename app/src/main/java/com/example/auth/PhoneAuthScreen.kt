package com.example.auth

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserRepository
import com.example.model.UserProfile
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonRoyal
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoyalNight
import com.example.ui.theme.RoyalObsidian
import com.example.ui.theme.RoyalSurface
import com.example.ui.theme.SovereignGold
import kotlinx.coroutines.launch

@Composable
fun PhoneAuthScreen(
    onLoginSuccess: (UserProfile) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { UserRepository(context) }

    var phoneInput by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showRestoreDialog by remember { mutableStateOf(false) }
    var backupCodeInput by rememberSaveable { mutableStateOf("") }
    var restoreError by remember { mutableStateOf<String?>(null) }
    var isRestoring by remember { mutableStateOf(false) }

    fun submitPhoneLogin() {
        val normalized = PhoneSessionStore.normalizePhoneUserId(phoneInput)
        if (!PhoneSessionStore.isValidPhoneUserId(normalized)) {
            errorMessage = "Sahi Mobile Number likhen (e.g. 0300-1234567)"
            return
        }
        errorMessage = null
        isLoading = true
        scope.launch {
            val result = repository.loginOrCreateByPhone(normalized)
            isLoading = false
            result.onSuccess { profile ->
                PhoneSessionStore.savePhoneUserId(context, profile.userId)
                onLoginSuccess(profile)
            }.onFailure { err ->
                errorMessage = err.localizedMessage ?: "Login nahi ho saka, dobara koshish karen."
            }
        }
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { if (!isRestoring) showRestoreDialog = false },
            containerColor = RoyalSurface,
            titleContentColor = SovereignGold,
            textContentColor = IvoryText,
            title = {
                Text(
                    text = "Restore Account with 6-Digit Code",
                    style = MaterialTheme.typography.headlineSmall,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Apna 6-Digit Backup Code likhen (Example: 884739) jo aapko plan approve hone par mila tha.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver,
                    )
                    OutlinedTextField(
                        value = backupCodeInput,
                        onValueChange = { raw ->
                            backupCodeInput = raw.filter { it.isDigit() }.take(6)
                            restoreError = null
                        },
                        label = { Text("6-Digit Backup Code") },
                        placeholder = { Text("884739", color = MutedSilver.copy(alpha = 0.6f)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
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
                            .testTag("login_restore_code_input"),
                    )
                    if (restoreError != null) {
                        Text(
                            text = restoreError.orEmpty(),
                            color = CrimsonRoyal,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isRestoring && backupCodeInput.length == 6,
                    onClick = {
                        isRestoring = true
                        restoreError = null
                        scope.launch {
                            val res = repository.restoreByBackupCode(
                                rawCode = backupCodeInput,
                                targetPhoneUserId = null,
                            )
                            isRestoring = false
                            res.onSuccess { restoredProfile ->
                                PhoneSessionStore.savePhoneUserId(context, restoredProfile.userId)
                                showRestoreDialog = false
                                onLoginSuccess(restoredProfile)
                            }.onFailure { err ->
                                restoreError = err.localizedMessage ?: "Invalid 6-Digit Backup Code."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = RoyalObsidian,
                    ),
                    modifier = Modifier.testTag("confirm_login_restore_button"),
                ) {
                    if (isRestoring) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = RoyalObsidian,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("RESTORE", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isRestoring,
                    onClick = { showRestoreDialog = false },
                ) {
                    Text("Cancel", color = MutedSilver)
                }
            },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RoyalObsidian, RoyalNight, RoyalObsidian)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(118.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, SovereignGold, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_crown_logo_1797328595261),
                    contentDescription = "SYED VEO KING Crown Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SYED VEO KING",
                    style = MaterialTheme.typography.displayMedium,
                    color = SovereignGold,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Royal AI Video Generator • Veo 3 Fast",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold,
                    textAlign = TextAlign.Center,
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RoyalSurface),
                border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(22.dp),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "Apna Mobile Number Likhen",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SovereignGold,
                    )
                    Text(
                        text = "No OTP • No Password • No Email. Apna number likhen aur seedha studio kholen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver,
                    )

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { raw ->
                            phoneInput = raw.filter { it.isDigit() || it == '-' || it == '+' || it == ' ' }.take(18)
                            errorMessage = null
                        },
                        label = { Text("Mobile Number") },
                        placeholder = {
                            Text(
                                text = "0300-1234567",
                                fontFamily = JetBrainsMonoFamily,
                                color = MutedSilver.copy(alpha = 0.55f),
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.PhoneAndroid,
                                contentDescription = "Mobile Number",
                                tint = SovereignGold,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { submitPhoneLogin() }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SovereignGold,
                            unfocusedBorderColor = GoldBorderSubtle,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText,
                            focusedLabelColor = SovereignGold,
                            unfocusedLabelColor = MutedSilver,
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phone_number_input"),
                    )

                    if (errorMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = IvoryText,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }

                    Button(
                        onClick = { submitPhoneLogin() },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("phone_login_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = RoyalObsidian,
                        ),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = RoyalObsidian,
                                strokeWidth = 2.5.dp,
                            )
                        } else {
                            Text(
                                text = "CONTINUE",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    backupCodeInput = ""
                    restoreError = null
                    showRestoreDialog = true
                },
                border = BorderStroke(1.dp, GoldBorderSubtle),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_restore_backup_dialog_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Key,
                    contentDescription = "Backup Code",
                    tint = SovereignGold,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Restore with 6-Digit Backup Code",
                    color = ChampagneGold,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
