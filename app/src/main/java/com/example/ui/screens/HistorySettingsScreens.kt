package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.DefaultPlatforms
import com.example.data.model.ExpenseEntry
import com.example.data.model.IncomeEntry
import com.example.data.model.PayoutEntry
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.ScreenHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.SupportedLanguages
import com.example.ui.i18n.expenseCategoryLabel
import com.example.ui.i18n.payoutStatusLabel
import com.example.ui.i18n.vehicleLabel
import com.example.ui.theme.LocalGigExtraColors
import com.example.ui.viewmodel.GigDashboardData
import com.example.util.formatDateTime
import com.example.util.formatInrExact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class HistoryFilter {
    ALL,
    INCOME,
    EXPENSE,
    PAYOUT
}

private sealed interface HistoryRow {
    val key: String
    val dateMillis: Long
    val title: String
    val subtitle: String
    val amountText: String
    val isPositive: Boolean

    data class IncomeRow(val entry: IncomeEntry, val ordersWord: String) : HistoryRow {
        override val key = "inc_${entry.id}"
        override val dateMillis = entry.dateMillis
        override val title = entry.platform
        override val subtitle = "${formatDateTime(entry.dateMillis)} • ${entry.ordersCount} $ordersWord"
        override val amountText = "+${formatInrExact(entry.totalAmount)}"
        override val isPositive = true
    }

    data class ExpenseRow(val entry: ExpenseEntry, val catLabel: String, val paidWord: String) : HistoryRow {
        override val key = "exp_${entry.id}"
        override val dateMillis = entry.dateMillis
        override val title = catLabel
        override val subtitle = "${formatDateTime(entry.dateMillis)} • $paidWord"
        override val amountText = "-${formatInrExact(entry.amount)}"
        override val isPositive = false
    }

    data class PayoutRow(val entry: PayoutEntry, val statusLabel: String) : HistoryRow {
        override val key = "pay_${entry.id}"
        override val dateMillis = entry.receivedDateMillis ?: entry.expectedDateMillis
        override val title = "${entry.platform} ($statusLabel)"
        override val subtitle = formatDateTime(dateMillis)
        override val amountText = formatInrExact(entry.amount)
        override val isPositive = true
    }
}

@Composable
fun HistoryScreen(
    data: GigDashboardData,
    onEditIncome: (IncomeEntry) -> Unit,
    onEditExpense: (ExpenseEntry) -> Unit,
    onEditPayout: (PayoutEntry) -> Unit,
    onDeleteRecord: (collection: String, docId: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    val extra = LocalGigExtraColors.current

    val rows = remember(data.incomes, data.visibleExpenses, data.payouts, filter, searchQuery, strings) {
        val incRows = data.incomes.map { HistoryRow.IncomeRow(it, strings.ordersLabel) }
        val expRows = data.visibleExpenses.map {
            HistoryRow.ExpenseRow(
                it,
                strings.expenseCategoryLabel(it.categoryEnum()),
                if (it.paid) strings.paidLabel else strings.pendingLabel
            )
        }
        val payRows = data.payouts.map { HistoryRow.PayoutRow(it, strings.payoutStatusLabel(it.statusEnum())) }

        val base: List<HistoryRow> = when (filter) {
            HistoryFilter.ALL -> incRows + expRows + payRows
            HistoryFilter.INCOME -> incRows
            HistoryFilter.EXPENSE -> expRows
            HistoryFilter.PAYOUT -> payRows
        }
        val q = searchQuery.trim().lowercase()
        base.filter {
            q.isEmpty() || it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
        }.sortedByDescending { it.dateMillis }
    }

    if (pendingDelete != null) {
        val (col, docId, label) = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("${strings.deleteLabel}: $label") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRecord(col, docId)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extra.expense)
                ) { Text(strings.deleteLabel) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text(strings.cancelLabel) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = strings.navHistory,
                subtitle = strings.transactionHistory
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(strings.searchPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryFilter.entries.forEach { f ->
                    val label = when (f) {
                        HistoryFilter.ALL -> strings.transactionHistory
                        HistoryFilter.INCOME -> strings.incomeHistory
                        HistoryFilter.EXPENSE -> strings.expenseHistory
                        HistoryFilter.PAYOUT -> strings.payoutHistory
                    }
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (rows.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.History,
                    title = strings.noRecordsTitle,
                    message = strings.noRecordsSubtitle
                )
            }
        } else {
            items(rows, key = { it.key }) { row ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(row.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(row.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = row.amountText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (row.isPositive) extra.profit else extra.expense
                            )
                            IconButton(
                                onClick = {
                                    when (row) {
                                        is HistoryRow.IncomeRow -> onEditIncome(row.entry)
                                        is HistoryRow.ExpenseRow -> onEditExpense(row.entry)
                                        is HistoryRow.PayoutRow -> onEditPayout(row.entry)
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.editLabel)
                            }
                            IconButton(
                                onClick = {
                                    pendingDelete = when (row) {
                                        is HistoryRow.IncomeRow -> Triple("incomes", row.entry.id, row.title)
                                        is HistoryRow.ExpenseRow -> Triple("expenses", row.entry.id, row.title)
                                        is HistoryRow.PayoutRow -> Triple("payouts", row.entry.id, row.title)
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.deleteLabel, tint = extra.expense)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    data: GigDashboardData,
    darkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSaveProfile: (name: String, mobile: String, city: String, photoUri: String?, clearPhoto: Boolean, vehicleName: String, odometerKm: Double) -> Unit,
    onChangeVehicleType: () -> Unit,
    onTogglePlatform: (platform: String, enabled: Boolean) -> Unit,
    onAddCustomPlatform: (String) -> Unit,
    onOpenReferralInvite: () -> Unit,
    onApplyReferralCode: (String) -> Unit,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit,
    onBackupJson: () -> Unit,
    onRestoreJson: () -> Unit,
    onResetAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val extra = LocalGigExtraColors.current

    var nameText by remember(data.profile.displayName) { mutableStateOf(data.profile.displayName) }
    var mobileText by remember(data.profile.mobileNumber) { mutableStateOf(data.profile.mobileNumber) }
    var cityText by remember(data.profile.city) { mutableStateOf(data.profile.city) }
    var photoUri by remember(data.profile.photoUri) { mutableStateOf(data.profile.photoUri) }
    var clearPhotoFlag by remember { mutableStateOf(false) }

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var customPlatformText by remember { mutableStateOf("") }
    var referralInput by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = withContext(Dispatchers.IO) {
                    runCatching {
                        val dest = File(context.filesDir, "profile_avatar.jpg")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            dest.outputStream().use { out -> input.copyTo(out) }
                        }
                        Uri.fromFile(dest).toString()
                    }.getOrNull()
                }
                if (savedPath != null) {
                    photoUri = savedPath
                    clearPhotoFlag = false
                }
            }
        }
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            selectedCode = data.profile.languageCode.ifBlank { "en" },
            onSelect = onSelectLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text(strings.resetConfirmTitle) },
            text = { Text(strings.resetConfirmMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        onResetAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extra.expense)
                ) {
                    Text(strings.resetAccount)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = strings.navSettings,
                subtitle = "${strings.userProfileTitle} • ${strings.languageSettingTitle}"
            )
        }

        // User Profile & Unique Rider ID
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.userProfileTitle, style = MaterialTheme.typography.titleLarge)
                    if (data.profile.uniqueRiderId.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${strings.uniqueRiderIdLabel}: ${data.profile.uniqueRiderId}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                if (data.profile.email.isNotBlank()) {
                    Text(data.profile.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            .clickable {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                    ) {
                        if (!photoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = strings.profilePhotoOptional,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.choosePhoto)
                        }
                        if (!photoUri.isNullOrBlank()) {
                            TextButton(onClick = {
                                photoUri = null
                                clearPhotoFlag = true
                            }) {
                                Text(strings.removePhoto)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it.take(80) },
                    label = { Text(strings.nameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = mobileText,
                    onValueChange = { mobileText = it.take(20) },
                    label = { Text(strings.mobileLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = cityText,
                    onValueChange = { cityText = it.take(60) },
                    label = { Text(strings.cityLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        onSaveProfile(
                            nameText,
                            mobileText,
                            cityText,
                            photoUri,
                            clearPhotoFlag,
                            data.profile.vehicleName,
                            data.profile.odometerKm
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(strings.saveLabel)
                }
            }
        }

        // Language, Vehicle, Theme, Currency
        item {
            val activeLangOption = SupportedLanguages.find(data.profile.languageCode)
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(strings.languageSettingTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${activeLangOption.nativeName} (${activeLangOption.englishName})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showLanguageDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("open_language_picker_btn")
                    ) {
                        Text(strings.editLabel)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.DirectionsBike, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(strings.navVehicle, style = MaterialTheme.typography.titleMedium)
                            Text(strings.vehicleLabel(data.vehicleType), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    OutlinedButton(onClick = onChangeVehicleType, shape = RoundedCornerShape(12.dp)) {
                        Text(strings.editLabel)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(if (darkMode) strings.darkModeLabel else strings.lightModeLabel, style = MaterialTheme.typography.titleMedium)
                    }
                    Switch(
                        checked = darkMode,
                        onCheckedChange = onToggleDarkMode,
                        modifier = Modifier.testTag("theme_mode_switch")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.currencyLabel, style = MaterialTheme.typography.titleMedium)
                    Text(strings.currencyValue, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Delivery Platforms
        item {
            val allPlatforms = remember(data.enabledPlatforms) {
                (DefaultPlatforms.ALL + data.enabledPlatforms).distinct()
            }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(strings.stepPlatforms, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    allPlatforms.forEach { platform ->
                        val enabled = platform in data.enabledPlatforms
                        FilterChip(
                            selected = enabled,
                            onClick = { onTogglePlatform(platform, enabled) },
                            label = { Text(platform) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customPlatformText,
                        onValueChange = { customPlatformText = it.take(40) },
                        label = { Text(strings.addOtherPlatform) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (customPlatformText.isNotBlank()) {
                                onAddCustomPlatform(customPlatformText)
                                customPlatformText = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = strings.addOtherPlatform)
                    }
                }
            }
        }

        // Referral Program Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = extra.profit)
                    Text(strings.referralTitle, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${strings.yourReferralCode}: ${data.profile.referralCode}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${data.referrals.size} • ${formatInrExact(data.metrics.referralEarnings)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val shareText = "${strings.appName} — ${strings.yourReferralCode}: ${data.profile.referralCode}"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, strings.shareInvite))
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.shareInvite)
                    }
                    OutlinedButton(
                        onClick = onOpenReferralInvite,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.trackInvite)
                    }
                }

                if (data.profile.referredByCode.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = referralInput,
                            onValueChange = { referralInput = it.take(32) },
                            label = { Text(strings.applyReferralCode) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (referralInput.isNotBlank()) {
                                    onApplyReferralCode(referralInput.trim())
                                    referralInput = ""
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text(strings.saveLabel)
                        }
                    }
                }
            }
        }

        // Export PDF & Excel + Backup & Restore
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("${strings.exportPdf} • ${strings.backupJson}", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onExportPdf,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("export_pdf_btn")
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.exportPdf)
                    }
                    Button(
                        onClick = onExportExcel,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("export_excel_btn")
                    ) {
                        Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.exportExcel)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackupJson,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.backupJson)
                    }
                    OutlinedButton(
                        onClick = onRestoreJson,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.restoreJson)
                    }
                }
            }
        }

        // Reset Account & Sign Out
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showResetConfirmDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.expense),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("reset_account_btn")
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.resetAccount)
                }

                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.expense),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sign_out_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOut)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
