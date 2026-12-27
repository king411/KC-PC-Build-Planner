package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.Window
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.InrFormatter
import com.example.core.IntentActions
import com.example.core.ShopBranding
import com.example.ui.PlannerFormState
import com.example.ui.components.KingLogoImage
import com.example.ui.theme.BlueBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.WhatsAppGreen

private data class UseCaseOption(
    val id: String,
    val label: String,
    val hindiHint: String,
    val icon: ImageVector,
)

private val USE_CASES = listOf(
    UseCaseOption("Gaming", "Gaming", "Games & FPS", Icons.Outlined.SportsEsports),
    UseCaseOption("Office / Study", "Office / Study", "MS Office, Online Class", Icons.Outlined.Book),
    UseCaseOption("Video Editing", "Video Editing", "Premiere, Reels, 4K", Icons.Outlined.MovieCreation),
    UseCaseOption("Programming", "Programming", "Coding & Dev", Icons.Outlined.Code),
    UseCaseOption("Trading (multi-monitor)", "Trading", "Multi-Monitor Setup", Icons.Outlined.ShowChart),
    UseCaseOption("Custom", "Custom", "Apni Zaroorat Likhein", Icons.Outlined.Edit),
)

private val BUDGET_PRESETS = listOf(25000, 45000, 65000, 100000, 150000)

@Composable
fun PlanPcScreen(
    form: PlannerFormState,
    inStockCount: Int,
    onNameChange: (String) -> Unit,
    onMobileChange: (String) -> Unit,
    onUseCaseSelect: (String) -> Unit,
    onCustomNoteChange: (String) -> Unit,
    onBudgetSlider: (Float) -> Unit,
    onBudgetText: (String) -> Unit,
    onBudgetPreset: (Int) -> Unit,
    onBrandSelect: (String) -> Unit,
    onToggleMonitor: () -> Unit,
    onToggleKeyboardMouse: () -> Unit,
    onToggleUps: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleWindows: () -> Unit,
    onPlanClick: () -> Unit,
) {
    val context = LocalContext.current
    val previewBanner = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_pc_banner)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Hero Banner Header with King Computer logo, illustration, and branding
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(NavyDeep, NavyPrimary, Color(0xFF0F356E))))
        ) {
            AsyncImage(
                model = R.drawable.img_hero_pc_banner,
                contentDescription = stringResource(R.string.cd_hero_banner),
                placeholder = previewBanner,
                error = previewBanner,
                contentScale = ContentScale.Crop,
                alpha = 0.42f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                NavyDeep.copy(alpha = 0.55f),
                                NavyPrimary.copy(alpha = 0.88f),
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    KingLogoImage(size = 54.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ShopBranding.BUSINESS_NAME,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${ShopBranding.APP_TITLE} • ${ShopBranding.SINCE}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF8EC5FF),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = Color.White.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = "$inStockCount in stock",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Build your perfect PC from real shop rates",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                Text(
                    text = "Apna budget aur kaam batayein — AI shop rate list se best PC banayega",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCDE3FF),
                )
                Spacer(Modifier.height(14.dp))
                // Big Call & WhatsApp Shop buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { IntentActions.callShop(context) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("call_shop_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = NavyPrimary,
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                    ) {
                        Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Call Shop", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { IntentActions.openWhatsAppShop(context) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("whatsapp_shop_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                    ) {
                        Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("WhatsApp Shop", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Main Form Container (responsive max width 600dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Step 1: Customer Details
            FormSectionCard(
                stepBadge = "1",
                title = "Customer Details",
                hindiHint = "Naam aur mobile number daalein",
            ) {
                OutlinedTextField(
                    value = form.customerName,
                    onValueChange = onNameChange,
                    label = { Text("Customer Name / Naam") },
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customer_name_input"),
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = form.customerMobile,
                    onValueChange = onMobileChange,
                    label = { Text("Mobile Number (10 digits)") },
                    leadingIcon = { Icon(Icons.Outlined.PhoneAndroid, contentDescription = null) },
                    prefix = { Text("+91 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customer_mobile_input"),
                )
            }

            // Step 2: Use Case
            FormSectionCard(
                stepBadge = "2",
                title = "What will you use this PC for?",
                hindiHint = "Kis kaam ke liye PC chahiye?",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    USE_CASES.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { option ->
                                val selected = form.useCase == option.id
                                UseCaseCard(
                                    option = option,
                                    selected = selected,
                                    onClick = { onUseCaseSelect(option.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                if (form.useCase == "Custom") {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = form.customUseNote,
                        onValueChange = onCustomNoteChange,
                        label = { Text("Describe your use / Apna kaam likhein") },
                        placeholder = { Text("e.g., AutoCAD, Tally Prime, 3D rendering") },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_use_input"),
                    )
                }
            }

            // Step 3: Budget Slider + Number Box
            FormSectionCard(
                stepBadge = "3",
                title = "Target Budget (₹)",
                hindiHint = "₹15,000 se ₹3,00,000 tak budget chunein",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = InrFormatter.formatWithSymbol(form.budgetInr),
                        style = MaterialTheme.typography.headlineMedium,
                        color = BlueBright,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Approx Grand Total",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Slider(
                    value = form.budgetInr.toFloat(),
                    onValueChange = onBudgetSlider,
                    valueRange = 15000f..300000f,
                    colors = SliderDefaults.colors(
                        thumbColor = BlueBright,
                        activeTrackColor = BlueBright,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_slider"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("₹15,000", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹3,00,000", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = form.budgetText,
                    onValueChange = onBudgetText,
                    label = { Text("Enter exact budget in Rupees") },
                    prefix = { Text("₹ ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_number_input"),
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BUDGET_PRESETS.forEach { preset ->
                        val label = if (preset >= 100000) {
                            val lakh = preset / 100000.0
                            "₹${if (lakh % 1.0 == 0.0) lakh.toInt() else lakh}L"
                        } else {
                            "₹${preset / 1000}k"
                        }
                        FilterChip(
                            selected = form.budgetInr == preset,
                            onClick = { onBudgetPreset(preset) },
                            label = { Text(label) },
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
            }

            // Step 4: Optional Preferences & Extras
            FormSectionCard(
                stepBadge = "4",
                title = "Brand & Extras (Optional)",
                hindiHint = "Monitor, Keyboard, UPS, Wi-Fi ya Windows chahiye?",
            ) {
                Text(
                    text = "Preferred CPU Brand",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Any", "Intel", "AMD").forEach { brand ->
                        val selected = form.preferredBrand == brand
                        FilterChip(
                            selected = selected,
                            onClick = { onBrandSelect(brand) },
                            label = {
                                Text(
                                    if (brand == "Any") "No Pref" else brand,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("brand_chip_${brand.lowercase()}"),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Extra Items Included",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExtraToggleChip("Monitor", Icons.Outlined.DesktopWindows, form.needMonitor, onToggleMonitor, Modifier.weight(1f))
                        ExtraToggleChip("Keyboard & Mouse", Icons.Outlined.Keyboard, form.needKeyboardMouse, onToggleKeyboardMouse, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExtraToggleChip("UPS Backup", Icons.Outlined.Power, form.needUps, onToggleUps, Modifier.weight(1f))
                        ExtraToggleChip("Wi-Fi Adapter", Icons.Outlined.Wifi, form.needWifi, onToggleWifi, Modifier.weight(1f))
                    }
                    ExtraToggleChip("Genuine Windows 11 Licence", Icons.Outlined.Window, form.needWindows, onToggleWindows, Modifier.fillMaxWidth())
                }
            }

            if (form.formError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = form.formError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // Primary CTA: Plan My PC
            Button(
                onClick = onPlanClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("plan_my_pc_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BlueBright,
                    contentColor = Color.White,
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Plan My PC",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
            }

            // Trust Footer with Exact King Computer Address & GSTIN
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = ShopBranding.ADDRESS,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${ShopBranding.PHONE_DISPLAY} • ${ShopBranding.WEBSITE} • GSTIN: ${ShopBranding.GSTIN}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FormSectionCard(
    stepBadge: String,
    title: String,
    hindiHint: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stepBadge,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = hindiHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun UseCaseCard(
    option: UseCaseOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val border = if (selected) BlueBright else MaterialTheme.colorScheme.outlineVariant
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("use_case_${option.id.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(if (selected) 2.dp else 1.dp, border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(option.icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = option.hindiHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ExtraToggleChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) BlueBright else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (selected) Icons.Rounded.Check else icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
