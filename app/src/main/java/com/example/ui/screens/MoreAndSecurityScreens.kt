package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.domain.AppStrings
import com.example.domain.ExportUtils
import com.example.domain.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun MoreHubScreen(
    strings: AppStrings,
    settings: ShopSettings,
    currentStaff: StaffAccountEntity?,
    onOpenCustomers: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenOldGold: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenShopSettings: () -> Unit,
    onOpenSetupGuide: () -> Unit,
    onToggleLanguage: () -> Unit,
    onLockApp: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 14.dp)
    ) {
        item {
            SectionHeader(title = strings.navMore, subtitle = "${currentStaff?.name ?: "Owner"} • ${currentStaff?.role ?: "ADMIN"}")
            Spacer(Modifier.height(6.dp))
        }
        item { MoreRowItem(strings.customers, "Profiles, history & WhatsApp reminders", Icons.Outlined.People, onOpenCustomers) }
        item { MoreRowItem(strings.payments, "Cash/UPI/Card/Bank receipts & pending dues", Icons.Outlined.Payments, onOpenPayments) }
        item { MoreRowItem(strings.oldGoldExchange, "Purity, melting deduction & valuation", Icons.Outlined.CurrencyExchange, onOpenOldGold) }
        item { MoreRowItem(strings.reports, "Sales, P&L, Stock Value, PDF & Excel", Icons.Outlined.Assessment, onOpenReports) }
        item { MoreRowItem(strings.security, "Admin PIN, staff roles & permissions", Icons.Outlined.Shield, onOpenSecurity) }
        item { MoreRowItem(strings.backupRestore, "Auto local backup, JSON export & restore", Icons.Outlined.CloudUpload, onOpenBackup) }
        item { MoreRowItem(strings.shopSettings, "Shop name, GSTIN, invoice prefix & terms", Icons.Outlined.Storefront, onOpenShopSettings) }
        item { MoreRowItem(strings.setupGuide, "Quick start & offline/backup instructions", Icons.Outlined.HelpOutline, onOpenSetupGuide) }
        item {
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), onClick = onToggleLanguage, contentPadding = 14.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Language, contentDescription = null, tint = BurnishedGold)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Language / भाषा", color = IvoryText, style = MaterialTheme.typography.titleMedium)
                            Text(if (settings.language == "hi") "हिंदी (सक्रिय)" else "English (Active)", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    StatusBadge(strings.languageLabel, ChampagneGold, GoldSoftTint)
                }
            }
        }
        item {
            GoldOutlinedButton(text = strings.lockApp, icon = Icons.Outlined.Lock, onClick = onLockApp, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun MoreRowItem(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), onClick = onClick, contentPadding = 14.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = IvoryText, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = ChampagneMuted)
        }
    }
}

@Composable
fun SecurityStaffScreen(
    strings: AppStrings,
    settings: ShopSettings,
    staffList: List<StaffAccountEntity>,
    onTogglePinLock: (Boolean) -> Unit,
    onSaveStaff: (Long, String, String, String, Int, Boolean) -> Unit,
    onDeleteStaff: (StaffAccountEntity) -> Unit,
    onBack: () -> Unit
) {
    var editing by remember { mutableStateOf<StaffAccountEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianBlack,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showDialog = true },
                containerColor = BurnishedGold,
                contentColor = ObsidianBlack
            ) { Icon(Icons.Outlined.PersonAdd, contentDescription = "Add Staff") }
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            item {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold) }
                    SectionHeader(title = strings.security, subtitle = "PIN hashed with PBKDF2-HMAC-SHA256", modifier = Modifier.weight(1f))
                }
            }
            item {
                GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Require PIN on Launch", color = IvoryText, style = MaterialTheme.typography.titleMedium)
                            Text("Protects shop records when app opens", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = settings.pinLockEnabled, onCheckedChange = onTogglePinLock)
                    }
                }
            }
            items(staffList, key = { it.id }) { staff ->
                GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(staff.name, color = IvoryText, style = MaterialTheme.typography.titleMedium)
                            Text("${staff.role} • ${if (staff.isActive) "Active" else "Disabled"}", color = ChampagneGold, style = MaterialTheme.typography.bodySmall)
                        }
                        Row {
                            IconButton(onClick = { editing = staff; showDialog = true }) { Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = ChampagneGold) }
                            IconButton(onClick = { onDeleteStaff(staff) }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = CrimsonDue) }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var name by remember { mutableStateOf(editing?.name ?: "") }
        var role by remember { mutableStateOf(editing?.role ?: StaffRole.BILLING) }
        var pin by remember { mutableStateOf("") }
        var active by remember { mutableStateOf(editing?.isActive ?: true) }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = WarmCharcoal,
            title = { Text(if (editing == null) "Add Staff Member" else "Edit Staff", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LuxuryTextField(name, { name = it }, "Staff Name *")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StaffRole.all.forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    LuxuryTextField(
                        pin,
                        { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                        if (editing == null) "PIN (4–6 digits) *" else "New PIN (leave blank to keep)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = active, onCheckedChange = { active = it })
                        Text("Account Active", color = IvoryText)
                    }
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Save",
                    enabled = name.isNotBlank() && (editing != null || pin.length >= 4),
                    onClick = {
                        onSaveStaff(editing?.id ?: 0L, name, role, pin, StaffPermission.defaultMaskFor(role), active)
                        showDialog = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel", color = ChampagneMuted) } }
        )
    }
}

@Composable
fun BackupRestoreScreen(
    strings: AppStrings,
    settings: ShopSettings,
    onToggleAutoBackup: (Boolean) -> Unit,
    onRunLocalBackup: () -> Unit,
    onExportBackupJson: ((String) -> Unit) -> Unit,
    onRestoreBackupJson: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!json.isNullOrBlank()) onRestoreBackupJson(json)
            } catch (_: Exception) { }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold) }
            SectionHeader(title = strings.backupRestore, subtitle = "Offline SQLite + Exportable JSON Snapshots", modifier = Modifier.weight(1f))
        }
        OfflineNoticeStrip("Cloud sync via Firebase is currently disabled. Use Export Backup to save your JSON snapshot to Google Drive or WhatsApp anytime.")
        GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Automatic Local Backup", color = IvoryText, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (settings.lastBackupTimestamp > 0) "Last backup: ${Formatters.dateTime(settings.lastBackupTimestamp)}" else "No backup created yet",
                        color = ChampagneMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(checked = settings.autoBackupEnabled, onCheckedChange = onToggleAutoBackup)
            }
            Spacer(Modifier.height(14.dp))
            GoldPrimaryButton(text = "Backup Now (On-Device)", icon = Icons.Outlined.Save, onClick = onRunLocalBackup, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            GoldOutlinedButton(
                text = "Export Backup File (Drive / Share)",
                icon = Icons.Outlined.Share,
                onClick = { onExportBackupJson { json -> ExportUtils.shareBackupJsonFile(context, json) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            GoldOutlinedButton(
                text = "Restore From Backup JSON",
                icon = Icons.Outlined.Restore,
                onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain")) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ShopSettingsScreen(
    strings: AppStrings,
    settings: ShopSettings,
    onSave: (String, String, String, String, String, Double, String) -> Unit,
    onBack: () -> Unit
) {
    var name by remember(settings) { mutableStateOf(settings.shopName) }
    var address by remember(settings) { mutableStateOf(settings.shopAddress) }
    var phone by remember(settings) { mutableStateOf(settings.shopPhone) }
    var gstin by remember(settings) { mutableStateOf(settings.gstin) }
    var prefix by remember(settings) { mutableStateOf(settings.invoicePrefix) }
    var gst by remember(settings) { mutableStateOf(settings.defaultGstPercent.toString()) }
    var terms by remember(settings) { mutableStateOf(settings.termsText) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold) }
            SectionHeader(title = strings.shopSettings, subtitle = "Appears on PDF Invoices & Receipts", modifier = Modifier.weight(1f))
        }
        GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LuxuryTextField(name, { name = it }, "Shop Name")
                LuxuryTextField(address, { address = it }, "Shop Address", singleLine = false)
                LuxuryTextField(phone, { phone = it }, "Shop Phone", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                LuxuryTextField(gstin, { gstin = it }, "GSTIN")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryTextField(prefix, { prefix = it }, "Invoice Prefix", modifier = Modifier.weight(1f))
                    LuxuryTextField(gst, { gst = it }, "Default GST %", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                LuxuryTextField(terms, { terms = it }, "Invoice Terms & Conditions", singleLine = false)
                Spacer(Modifier.height(6.dp))
                GoldPrimaryButton(
                    text = strings.save,
                    onClick = { onSave(name, address, phone, gstin, prefix, gst.toDoubleOrNull() ?: 3.0, terms) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SetupGuideScreen(strings: AppStrings, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold) }
            SectionHeader(title = strings.setupGuide, subtitle = "Ganpati Jewellers Business Setup", modifier = Modifier.weight(1f))
        }
        val steps = listOf(
            "1. Shop Details & GSTIN" to "Open More → Shop Settings to enter your shop address, phone, GSTIN, and invoice prefix.",
            "2. Set Today's Live Bullion Rates" to "On the Dashboard, tap Edit Rates to enter 24K, 22K, 18K gold, silver 999, and diamond per-carat rates.",
            "3. Add Inventory & Barcodes" to "Go to Inventory to enter gold, silver, and diamond stock with weights, purchase/selling price, and low-stock alert thresholds.",
            "4. Add Customers & Create GST Bills" to "Use Billing to generate accurate GST invoices (CGST+SGST), apply making charges & old gold exchange, and share PDFs via WhatsApp.",
            "5. Backup & Safety" to "All data is stored offline in Room SQLite with PBKDF2 PIN protection. Export a JSON backup file regularly to Google Drive or WhatsApp.",
            "6. Hindi & English Support" to "Toggle between English and हिंदी anytime from the Dashboard header or More menu."
        )
        steps.forEach { (title, body) ->
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Text(title, color = ChampagneGold, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(body, color = IvoryText, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
