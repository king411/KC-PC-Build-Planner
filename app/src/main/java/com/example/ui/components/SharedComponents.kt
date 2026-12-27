package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.Window
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.InrFormatter
import com.example.core.ShopBranding
import com.example.data.PartCategories
import com.example.domain.CompatibilityReport
import com.example.ui.theme.BlueBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberContainerLight
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenContainerLight

@Composable
fun KingLogoImage(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_king_logo)
    } else {
        null
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(NavyPrimary)
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = R.drawable.img_king_logo,
            contentDescription = stringResource(R.string.cd_king_logo),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size),
        )
    }
}

@Composable
fun BrandTopHeader(
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(NavyDeep, NavyPrimary, Color(0xFF10346B))
                )
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KingLogoImage(size = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ShopBranding.BUSINESS_NAME,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle ?: "${ShopBranding.APP_TITLE} • ${ShopBranding.SINCE}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA8CEFF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (trailing != null) {
                trailing()
            }
        }
    }
}

@Composable
fun CompatibilityBadge(
    isCompatible: Boolean,
    modifier: Modifier = Modifier,
) {
    val bg = if (isCompatible) StatusGreenContainerLight else StatusAmberContainerLight
    val fg = if (isCompatible) StatusGreen else StatusAmber
    val icon = if (isCompatible) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber
    val text = if (isCompatible) "Compatible" else "Check Warning"

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = fg,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun CompatibilityDetailCard(report: CompatibilityReport) {
    val containerColor = if (report.isCompatible) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        StatusAmberContainerLight
    }
    val accent = if (report.isCompatible) {
        MaterialTheme.colorScheme.tertiary
    } else {
        StatusAmber
    }
    val titleColor = if (report.isCompatible) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        Color(0xFF5D3400)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (report.isCompatible) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (report.isCompatible) {
                        "All Parts Compatible ✓"
                    } else {
                        "Compatibility Warning — Kripya Check Karein"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = titleColor,
                    fontWeight = FontWeight.Bold,
                )
            }
            report.checks.forEach { check ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = if (check.passed) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = if (check.passed) accent else StatusAmber,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(15.dp),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "${check.title}: ${check.detail}",
                        style = MaterialTheme.typography.bodySmall,
                        color = titleColor,
                    )
                }
            }
        }
    }
}

@Composable
fun PriceBreakdownCard(
    subtotalInr: Int,
    assemblyChargeInr: Int,
    gstEnabled: Boolean,
    gstPercent: Int,
    gstAmountInr: Int,
    grandTotalInr: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BreakdownRow("Parts Subtotal", InrFormatter.formatWithSymbol(subtotalInr))
            BreakdownRow("Assembly & Testing", InrFormatter.formatWithSymbol(assemblyChargeInr))
            if (gstEnabled) {
                BreakdownRow("GST ($gstPercent%)", InrFormatter.formatWithSymbol(gstAmountInr))
            } else {
                BreakdownRow("GST", "Off / Not Applied")
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Grand Total",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = InrFormatter.toWords(grandTotalInr),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                }
                Text(
                    text = InrFormatter.formatWithSymbol(grandTotalInr),
                    style = MaterialTheme.typography.headlineSmall,
                    color = BlueBright,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun CategoryIconChip(category: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = categoryIcon(category),
            contentDescription = category,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}

fun categoryIcon(category: String): ImageVector {
    return when (PartCategories.normalize(category)) {
        PartCategories.CPU -> Icons.Outlined.Memory
        PartCategories.MOTHERBOARD -> Icons.Outlined.DeveloperBoard
        PartCategories.RAM -> Icons.Outlined.Speed
        PartCategories.SSD, PartCategories.HDD -> Icons.Outlined.Storage
        PartCategories.GPU -> Icons.Outlined.GraphicEq
        PartCategories.PSU -> Icons.Outlined.Bolt
        PartCategories.CABINET -> Icons.Outlined.Inventory2
        PartCategories.COOLER -> Icons.Rounded.AcUnit
        PartCategories.MONITOR -> Icons.Outlined.DesktopWindows
        PartCategories.KEYBOARD_MOUSE -> Icons.Outlined.Keyboard
        PartCategories.UPS -> Icons.Outlined.Bolt
        PartCategories.WIFI -> Icons.Outlined.Wifi
        PartCategories.WINDOWS -> Icons.Outlined.Window
        else -> Icons.Outlined.Computer
    }
}
