package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppStrings
import com.example.ui.components.BrandLogoImage
import com.example.ui.components.GoldLuxuryCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryTextField
import com.example.ui.theme.*

@Composable
fun FirstRunAdminSetupScreen(
    strings: AppStrings,
    onCreateAdmin: (name: String, pin: String) -> Unit,
    onToggleLanguage: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1B160C), ObsidianBlack, ObsidianBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TextButton(
            onClick = onToggleLanguage,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .testTag("setup_language_toggle")
        ) {
            Text(strings.languageLabel, color = ChampagneGold, fontWeight = FontWeight.SemiBold)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BrandLogoImage(size = 86.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = strings.appName.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (strings.isHindi) "प्रथम बार एडमिन सुरक्षा सेटअप" else "First-Time Admin Security Setup",
                style = MaterialTheme.typography.bodyMedium,
                color = ChampagneMuted,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 20.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (strings.isHindi) "मालिक का खाता बनाएं" else "Create Owner Account",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (strings.isHindi) "आपका पिन एन्क्रिप्टेड रूप से सुरक्षित रहता है। कोई डिफ़ॉल्ट पिन नहीं है।" else "Your PIN is hashed securely on-device. No default password is stored.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampagneMuted
                )
                Spacer(Modifier.height(16.dp))
                LuxuryTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = if (strings.isHindi) "एडमिन / मालिक का नाम" else "Admin / Owner Name",
                    leadingIcon = Icons.Outlined.Person,
                    modifier = Modifier.testTag("admin_name_input")
                )
                Spacer(Modifier.height(12.dp))
                LuxuryTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { pin = it; error = null } },
                    label = if (strings.isHindi) "4-6 अंकों का PIN सेट करें" else "Create 4–6 Digit PIN",
                    leadingIcon = Icons.Outlined.Lock,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.testTag("admin_pin_input")
                )
                Spacer(Modifier.height(12.dp))
                LuxuryTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { confirmPin = it; error = null } },
                    label = if (strings.isHindi) "PIN की पुष्टि करें" else "Confirm PIN",
                    leadingIcon = Icons.Outlined.Lock,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.testTag("admin_confirm_pin_input")
                )
                if (error != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(error!!, color = CrimsonDue, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(20.dp))
                GoldPrimaryButton(
                    text = if (strings.isHindi) "शुरू करें" else "Activate Secure App",
                    onClick = {
                        when {
                            name.isBlank() -> error = if (strings.isHindi) "कृपया नाम दर्ज करें" else "Please enter admin name"
                            pin.length < 4 -> error = if (strings.isHindi) "PIN कम से कम 4 अंकों का हो" else "PIN must be at least 4 digits"
                            pin != confirmPin -> error = if (strings.isHindi) "PIN मेल नहीं खाता" else "PINs do not match"
                            else -> onCreateAdmin(name.trim(), pin)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_admin_button")
                )
            }
        }
    }
}

@Composable
fun PinLockScreen(
    strings: AppStrings,
    onSubmitPin: (String) -> Boolean,
    onToggleLanguage: () -> Unit
) {
    var entered by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }

    fun submit(pinValue: String) {
        if (pinValue.length >= 4) {
            if (!onSubmitPin(pinValue)) {
                invalid = true
                entered = ""
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A150B), ObsidianBlack)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TextButton(
            onClick = onToggleLanguage,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .testTag("lock_language_toggle")
        ) {
            Text(strings.languageLabel, color = ChampagneGold, fontWeight = FontWeight.SemiBold)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 380.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BrandLogoImage(size = 82.dp)
            Spacer(Modifier.height(14.dp))
            Text(
                text = strings.appName.uppercase(),
                style = MaterialTheme.typography.headlineSmall,
                color = ChampagneGold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (strings.isHindi) "अपना सुरक्षा पिन दर्ज करें" else "Enter Security PIN to Unlock",
                style = MaterialTheme.typography.bodyMedium,
                color = ChampagneMuted
            )
            Spacer(Modifier.height(26.dp))

            // PIN Dots
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                val dotCount = maxOf(4, entered.length)
                for (i in 0 until dotCount) {
                    val filled = i < entered.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled) BurnishedGold else Color.Transparent)
                            .border(1.5.dp, if (invalid) CrimsonDue else if (filled) ChampagneGold else GoldHairline, CircleShape)
                    )
                }
            }
            if (invalid) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (strings.isHindi) "गलत पिन। कृपया पुनः प्रयास करें।" else "Invalid PIN. Please try again.",
                    color = CrimsonDue,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(30.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("OK", "0", "DEL")
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(if (key == "OK") BurnishedGold else SmokedOnyx)
                                    .border(BorderStroke(0.75.dp, GoldHairline), CircleShape)
                                    .clickable {
                                        invalid = false
                                        when (key) {
                                            "DEL" -> if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                            "OK" -> submit(entered)
                                            else -> if (entered.length < 6) {
                                                entered += key
                                                if (entered.length == 4 && onSubmitPin(entered)) {
                                                    entered = ""
                                                }
                                            }
                                        }
                                    }
                                    .testTag("pin_key_$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                when (key) {
                                    "DEL" -> Icon(
                                        Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Backspace",
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    "OK" -> Text(
                                        text = "OK",
                                        color = ObsidianBlack,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    else -> Text(
                                        text = key,
                                        fontFamily = JetBrainsMonoFont,
                                        fontSize = 24.sp,
                                        color = IvoryText,
                                        fontWeight = FontWeight.SemiBold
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
