package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.*
import kotlin.math.abs

@Composable
fun GoldLuxuryCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GoldHairline,
    backgroundColor: Color = WarmCharcoal,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val base = modifier
        .clip(RoundedCornerShape(16.dp))
        .background(backgroundColor)
        .border(BorderStroke(0.75.dp, borderColor), RoundedCornerShape(16.dp))
    val interactive = if (onClick != null) base.clickable(onClick = onClick) else base
    Column(
        modifier = interactive.padding(contentPadding),
        content = content
    )
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = ChampagneGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampagneMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = BurnishedGold, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .border(0.5.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = tint,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun EmptyLuxuryState(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(GoldSoftTint)
                .border(1.dp, GoldHairline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = IvoryText,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = ChampagneMuted,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianBlack),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BurnishedGold,
            contentColor = ObsidianBlack,
            disabledContainerColor = WarmDivider,
            disabledContentColor = ChampagneMuted
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun GoldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        border = BorderStroke(1.dp, GoldHairline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
        shape = RoundedCornerShape(12.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun LuxuryTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    leadingIcon: ImageVector? = null,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = BurnishedGold) } },
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BurnishedGold,
            unfocusedBorderColor = WarmDivider,
            focusedLabelColor = ChampagneGold,
            unfocusedLabelColor = ChampagneMuted,
            cursorColor = BurnishedGold,
            focusedTextColor = IvoryText,
            unfocusedTextColor = IvoryText,
            focusedContainerColor = SmokedOnyx,
            unfocusedContainerColor = SmokedOnyx
        )
    )
}

@Composable
fun BrandLogoImage(size: Dp, modifier: Modifier = Modifier) {
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_brand_emblem) else null
    AsyncImage(
        model = R.drawable.img_brand_emblem,
        contentDescription = "Ganpati Jewellers Emblem",
        placeholder = preview,
        error = preview,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, GoldHairline, CircleShape)
    )
}

@Composable
fun HeroBannerBackground(modifier: Modifier = Modifier) {
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_gold_banner) else null
    AsyncImage(
        model = R.drawable.img_hero_gold_banner,
        contentDescription = null,
        placeholder = preview,
        error = preview,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
fun BarcodeVisual(code: String, modifier: Modifier = Modifier) {
    val clean = code.ifBlank { "GJ0001" }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
        ) {
            val totalBars = 48
            val barWidth = size.width / totalBars
            val seedBytes = clean.toByteArray()
            for (i in 0 until totalBars) {
                val b = abs(seedBytes[i % seedBytes.size].toInt() + i * 17)
                val isGuard = i == 0 || i == 2 || i == totalBars - 1 || i == totalBars - 3
                val drawBar = isGuard || (b % 3 != 0)
                if (drawBar) {
                    val w = if (isGuard) barWidth * 0.72f else if (b % 5 == 0) barWidth * 0.9f else barWidth * 0.55f
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(i * barWidth, 0f),
                        size = Size(w, if (isGuard) size.height else size.height * 0.88f)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = clean.uppercase(),
            fontFamily = JetBrainsMonoFont,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun AnimatedSplashOverlay(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.76f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        kotlinx.coroutines.delay(950)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1F190D), ObsidianBlack),
                    radius = 900f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .padding(32.dp)
        ) {
            BrandLogoImage(size = 138.dp)
            Spacer(Modifier.height(26.dp))
            Text(
                text = "GANPATI JEWELLERS",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 27.sp, letterSpacing = 3.sp),
                color = ChampagneGold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(1.5.dp)
                    .background(GoldGradientBrush)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "JEWELLERY MANAGEMENT SYSTEM",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.2.sp),
                color = ChampagneMuted,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "शुद्धता • विश्वास • परंपरा",
                style = MaterialTheme.typography.bodySmall,
                color = BurnishedGold.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun OfflineNoticeStrip(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(GoldSoftTint)
            .border(0.5.dp, GoldHairline, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Info, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
    }
}
