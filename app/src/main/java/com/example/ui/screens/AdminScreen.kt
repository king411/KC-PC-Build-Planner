package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.InrFormatter
import com.example.core.ShopBranding
import com.example.data.PartCategories
import com.example.data.PartEntity
import com.example.data.ShopSettings
import com.example.ui.components.BrandTopHeader
import com.example.ui.theme.BlueBright
import com.example.ui.theme.StatusGreen

@Composable
fun AdminScreen(
    unlocked: Boolean,
    pinError: String?,
    parts: List<PartEntity>,
    settings: ShopSettings,
    onVerifyPin: (String) -> Unit,
    onLock: () -> Unit,
    onSavePart: (PartEntity) -> Unit,
    onToggleStock: (PartEntity) -> Unit,
    onDeletePart: (PartEntity) -> Unit,
    onResetDefaultList: () -> Unit,
    onExportCsv: (Uri) -> Unit,
    onImportCsv: (Uri, Boolean) -> Unit,
    onSaveSettings: (Int, Boolean, Int, Int, String) -> Unit,
    onChangePin: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        BrandTopHeader(
            subtitle = if (unlocked) "Admin Rate List (${parts.size} parts)" else "Admin Access • PIN Required",
            trailing = if (unlocked) {
                {
                    IconButton(onClick = onLock, modifier = Modifier.testTag("admin_lock_button")) {
                        Icon(Icons.Outlined.LockOpen, contentDescription = "Lock admin", tint = Color.White)
                    }
                }
            } else null,
        )

        if (!unlocked) {
            AdminPinGate(
                pinError = pinError,
                isDefaultPin = settings.adminPin == ShopBranding.DEFAULT_ADMIN_PIN,
                onSubmit = onVerifyPin,
            )
        } else {
            AdminDashboard(
                parts = parts,
                settings = settings,
                onSavePart = onSavePart,
                onToggleStock = onToggleStock,
                onDeletePart = onDeletePart,
                onResetDefaultList = onResetDefaultList,
                onExportCsv = onExportCsv,
                onImportCsv = onImportCsv,
                onSaveSettings = onSaveSettings,
                onChangePin = onChangePin,
            )
        }
    }
}

@Composable
private fun AdminPinGate(
    pinError: String?,
    isDefaultPin: Boolean,
    onSubmit: (String) -> Unit,
) {
    var pinInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.widthIn(max = 380.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = BlueBright,
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = "Shop Admin Login",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Rate list, CSV aur GST settings badalne ke liye PIN daalein",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Enter Admin PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = pinError != null,
                    supportingText = if (pinError != null) {
                        { Text(pinError) }
                    } else if (isDefaultPin) {
                        { Text("First-time default PIN: 2017 (change in Settings)") }
                    } else null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input"),
                )
                Button(
                    onClick = { onSubmit(pinInput) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_unlock_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Unlock Admin Panel", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminDashboard(
    parts: List<PartEntity>,
    settings: ShopSettings,
    onSavePart: (PartEntity) -> Unit,
    onToggleStock: (PartEntity) -> Unit,
    onDeletePart: (PartEntity) -> Unit,
    onResetDefaultList: () -> Unit,
    onExportCsv: (Uri) -> Unit,
    onImportCsv: (Uri, Boolean) -> Unit,
    onSaveSettings: (Int, Boolean, Int, Int, String) -> Unit,
    onChangePin: (String) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Rate List", "CSV Import/Export", "Settings")

    var editingPart by remember { mutableStateOf<PartEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            SecondaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminRateListTab(
                    parts = parts,
                    onEdit = { editingPart = it },
                    onToggleStock = onToggleStock,
                    onDelete = onDeletePart,
                )
                1 -> AdminCsvTab(
                    partsCount = parts.size,
                    onExportCsv = onExportCsv,
                    onImportCsv = onImportCsv,
                    onResetDefaultList = onResetDefaultList,
                )
                2 -> AdminSettingsTab(
                    settings = settings,
                    onSaveSettings = onSaveSettings,
                    onChangePin = onChangePin,
                )
            }
        }

        if (selectedTab == 0) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = BlueBright,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_part_fab"),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add part")
            }
        }
    }

    if (showAddDialog) {
        PartEditorDialog(
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = {
                onSavePart(it)
                showAddDialog = false
            },
        )
    }

    editingPart?.let { existing ->
        PartEditorDialog(
            initial = existing,
            onDismiss = { editingPart = null },
            onSave = {
                onSavePart(it)
                editingPart = null
            },
        )
    }
}

@Composable
private fun AdminRateListTab(
    parts: List<PartEntity>,
    onEdit: (PartEntity) -> Unit,
    onToggleStock: (PartEntity) -> Unit,
    onDelete: (PartEntity) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var pendingDelete by remember { mutableStateOf<PartEntity?>(null) }

    val filtered = remember(parts, query, selectedCategory) {
        parts.filter { p ->
            val matchCat = selectedCategory == "All" || p.category == selectedCategory
            val matchQ = query.isBlank() ||
                p.name.contains(query, ignoreCase = true) ||
                p.brand.contains(query, ignoreCase = true) ||
                p.category.contains(query, ignoreCase = true)
            matchCat && matchQ
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search parts or brand") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            (listOf("All") + PartCategories.ALL).forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, maxLines = 1) },
                    modifier = Modifier.height(48.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(filtered, key = { it.id }) { part ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${part.category} • ${part.brand}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = part.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${InrFormatter.formatWithSymbol(part.priceInr)}  •  Warranty: ${part.warranty}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = part.inStock,
                                onCheckedChange = { onToggleStock(part) },
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (part.inStock) "In Stock" else "Out of Stock",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (part.inStock) StatusGreen else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold,
                            )
                            Row {
                                IconButton(onClick = { onEdit(part) }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit part")
                                }
                                IconButton(onClick = { pendingDelete = part }) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete part",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { part ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete part?") },
            text = { Text("Remove \"${part.name}\" from the shop rate list?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(part)
                        pendingDelete = null
                    }
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun AdminCsvTab(
    partsCount: Int,
    onExportCsv: (Uri) -> Unit,
    onImportCsv: (Uri, Boolean) -> Unit,
    onResetDefaultList: () -> Unit,
) {
    var replaceMode by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) onExportCsv(uri) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportCsv(uri, replaceMode) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 1.dp,
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Export Rate List (CSV)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "Save all $partsCount shop parts to a CSV file you can edit in Excel or Google Sheets and back up safely.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = { exportLauncher.launch("king_computer_rate_list.csv") },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("export_csv_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Export CSV File")
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 1.dp,
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Import Rate List (CSV)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "Columns supported: name, category, brand, priceInr, warranty, inStock (plus optional socket, ramType, wattage, formFactor).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Replace existing list on import", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = replaceMode, onCheckedChange = { replaceMode = it })
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*")) },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("import_csv_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Outlined.UploadFile, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (replaceMode) "Import & Replace List" else "Import & Append Parts")
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Restore Default Stock List", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = "Reloads the built-in King Computer Indian PC parts rate list (₹15,000 – ₹3,00,000 builds).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = { confirmReset = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Reset to Default List")
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset rate list?") },
            text = { Text("This will replace all current parts with the default built-in list.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetDefaultList()
                        confirmReset = false
                    }
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun AdminSettingsTab(
    settings: ShopSettings,
    onSaveSettings: (Int, Boolean, Int, Int, String) -> Unit,
    onChangePin: (String) -> Unit,
) {
    var assemblyText by remember(settings.assemblyChargeInr) { mutableStateOf(settings.assemblyChargeInr.toString()) }
    var gstEnabled by remember(settings.gstEnabled) { mutableStateOf(settings.gstEnabled) }
    var gstPercentText by remember(settings.gstPercent) { mutableStateOf(settings.gstPercent.toString()) }
    var validityText by remember(settings.quoteValidityDays) { mutableStateOf(settings.quoteValidityDays.toString()) }
    var termsText by remember(settings.termsText) { mutableStateOf(settings.termsText) }
    var newPin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 1.dp,
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Settings, contentDescription = null, tint = BlueBright)
                    Spacer(Modifier.width(8.dp))
                    Text("Quotation & Tax Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                OutlinedTextField(
                    value = assemblyText,
                    onValueChange = { assemblyText = it.filter(Char::isDigit).take(6) },
                    label = { Text("Assembly Charge (₹)") },
                    prefix = { Text("₹ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Apply GST on Quotes", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("GSTIN: ${ShopBranding.GSTIN}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = gstEnabled, onCheckedChange = { gstEnabled = it })
                }
                if (gstEnabled) {
                    OutlinedTextField(
                        value = gstPercentText,
                        onValueChange = { gstPercentText = it.filter(Char::isDigit).take(2) },
                        label = { Text("GST %") },
                        suffix = { Text("%") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                OutlinedTextField(
                    value = validityText,
                    onValueChange = { validityText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Quote Validity (days)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = termsText,
                    onValueChange = { termsText = it },
                    label = { Text("Terms & Conditions (printed on PDF)") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        onSaveSettings(
                            assemblyText.toIntOrNull() ?: ShopBranding.DEFAULT_ASSEMBLY_CHARGE,
                            gstEnabled,
                            gstPercentText.toIntOrNull() ?: ShopBranding.DEFAULT_GST_PERCENT,
                            validityText.toIntOrNull() ?: ShopBranding.DEFAULT_VALIDITY_DAYS,
                            termsText,
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_settings_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Save Quote Settings", fontWeight = FontWeight.Bold)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 1.dp,
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Change Admin PIN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter(Char::isDigit).take(8) },
                    label = { Text("New PIN (4–8 digits)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = {
                        onChangePin(newPin)
                        newPin = ""
                    },
                    enabled = newPin.length >= 4,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Update PIN")
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PartEditorDialog(
    initial: PartEntity?,
    onDismiss: () -> Unit,
    onSave: (PartEntity) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: PartCategories.CPU) }
    var brand by remember { mutableStateOf(initial?.brand.orEmpty()) }
    var price by remember { mutableStateOf(initial?.priceInr?.toString().orEmpty()) }
    var warranty by remember { mutableStateOf(initial?.warranty ?: "3 Years") }
    var inStock by remember { mutableStateOf(initial?.inStock ?: true) }
    var socket by remember { mutableStateOf(initial?.socket.orEmpty()) }
    var ramType by remember { mutableStateOf(initial?.ramType.orEmpty()) }
    var wattage by remember { mutableStateOf(initial?.wattage?.toString().orEmpty()) }
    var catExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Part" else "Edit Part") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Part Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                ExposedDropdownMenuBox(
                    expanded = catExpanded,
                    onExpandedChange = { catExpanded = !catExpanded },
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = catExpanded,
                        onDismissRequest = { catExpanded = false },
                    ) {
                        PartCategories.ALL.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c) },
                                onClick = {
                                    category = c
                                    catExpanded = false
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter(Char::isDigit).take(7) },
                    label = { Text("Price (₹) *") },
                    prefix = { Text("₹ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = warranty,
                    onValueChange = { warranty = it },
                    label = { Text("Warranty") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("In Stock")
                    Switch(checked = inStock, onCheckedChange = { inStock = it })
                }
                Text(
                    text = "Optional Compatibility Specs (auto-detected if left blank)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = socket,
                    onValueChange = { socket = it },
                    label = { Text("Socket (e.g., LGA1700, AM4, AM5)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = ramType,
                    onValueChange = { ramType = it },
                    label = { Text("RAM Type (DDR4 / DDR5)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = wattage,
                    onValueChange = { wattage = it.filter(Char::isDigit).take(4) },
                    label = { Text("Wattage (PSU W / GPU rec W)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val p = price.toIntOrNull()
                    if (name.isNotBlank() && p != null) {
                        onSave(
                            PartEntity(
                                id = initial?.id ?: 0L,
                                name = name.trim(),
                                category = category,
                                brand = brand.trim().ifBlank { "Generic" },
                                priceInr = p,
                                warranty = warranty.trim().ifBlank { "1 Year" },
                                inStock = inStock,
                                socket = socket.trim().ifBlank { null },
                                ramType = ramType.trim().ifBlank { null },
                                wattage = wattage.toIntOrNull(),
                                hasIntegratedGraphics = initial?.hasIntegratedGraphics ?: true,
                                formFactor = initial?.formFactor,
                                gpuLengthMm = initial?.gpuLengthMm,
                                maxGpuLengthMm = initial?.maxGpuLengthMm,
                            )
                        )
                    }
                },
                enabled = name.isNotBlank() && price.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
