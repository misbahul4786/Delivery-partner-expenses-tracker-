package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntry
import com.example.data.model.IncomeEntry
import com.example.data.model.VehicleType
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.expenseCategoryLabel
import com.example.ui.theme.LocalGigExtraColors
import com.example.util.formatDate
import com.example.util.formatInrExact
import com.example.util.isSameDay
import java.util.Locale

@Composable
fun VehicleSelectionDialog(
    initialVehicleType: VehicleType,
    initialVehicleName: String,
    initialOdometerKm: Double,
    dismissible: Boolean,
    onConfirm: (VehicleType, String, Double) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedType by remember {
        mutableStateOf(if (initialVehicleType == VehicleType.NONE) VehicleType.EV else initialVehicleType)
    }
    var vehicleName by remember { mutableStateOf(initialVehicleName) }
    var odometerText by remember {
        mutableStateOf(if (initialOdometerKm > 0.0) initialOdometerKm.toString() else "")
    }

    Dialog(
        onDismissRequest = { if (dismissible) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = dismissible, dismissOnClickOutside = dismissible)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            contentPadding = 20.dp
        ) {
            Text(
                text = strings.whichVehiclePrompt,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VehicleOptionCard(
                    title = "EV",
                    subtitle = strings.vehicleEv,
                    icon = Icons.Rounded.ElectricBolt,
                    selected = selectedType == VehicleType.EV,
                    onClick = { selectedType = VehicleType.EV },
                    modifier = Modifier.weight(1f).testTag("select_ev_card")
                )
                VehicleOptionCard(
                    title = strings.catPetrol,
                    subtitle = strings.vehiclePetrol,
                    icon = Icons.Rounded.LocalGasStation,
                    selected = selectedType == VehicleType.PETROL,
                    onClick = { selectedType = VehicleType.PETROL },
                    modifier = Modifier.weight(1f).testTag("select_petrol_card")
                )
                VehicleOptionCard(
                    title = strings.vehicleOther,
                    subtitle = strings.vehicleOther,
                    icon = Icons.Rounded.DirectionsBike,
                    selected = selectedType == VehicleType.OTHER,
                    onClick = { selectedType = VehicleType.OTHER },
                    modifier = Modifier.weight(1f).testTag("select_other_card")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = vehicleName,
                onValueChange = { vehicleName = it.take(60) },
                label = { Text(strings.vehicleModelLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = odometerText,
                onValueChange = { odometerText = it },
                label = { Text(strings.odometerLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (dismissible) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Text(strings.cancelLabel)
                    }
                }
                Button(
                    onClick = {
                        onConfirm(
                            selectedType,
                            vehicleName.trim(),
                            odometerText.toDoubleOrNull() ?: 0.0
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("confirm_vehicle_button")
                ) {
                    Text(strings.saveLabel)
                }
            }
        }
    }
}

@Composable
private fun VehicleOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val border = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    val bg = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(if (selected) 2.dp else 1.dp, border),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeEditorSheet(
    initial: IncomeEntry?,
    platforms: List<String>,
    defaultDateMillis: Long? = null,
    onSave: (IncomeEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var platform by remember { mutableStateOf(initial?.platform ?: platforms.firstOrNull() ?: "Blinkit") }
    var baseText by remember { mutableStateOf(initial?.baseAmount?.takeIf { it > 0 }?.toString() ?: "") }
    var incentiveText by remember { mutableStateOf(initial?.incentiveAmount?.takeIf { it > 0 }?.toString() ?: "") }
    var tipText by remember { mutableStateOf(initial?.tipAmount?.takeIf { it > 0 }?.toString() ?: "") }
    var bonusText by remember { mutableStateOf(initial?.bonusAmount?.takeIf { it > 0 }?.toString() ?: "") }
    var kmText by remember { mutableStateOf(initial?.distanceKm?.takeIf { it > 0 }?.toString() ?: "") }
    var ordersText by remember { mutableStateOf(initial?.ordersCount?.takeIf { it > 0 }?.toString() ?: "") }
    var notesText by remember { mutableStateOf(initial?.notes ?: "") }
    var dateMillis by remember { mutableLongStateOf(initial?.dateMillis ?: defaultDateMillis ?: System.currentTimeMillis()) }

    val baseVal = baseText.toDoubleOrNull() ?: 0.0
    val incVal = incentiveText.toDoubleOrNull() ?: 0.0
    val tipVal = tipText.toDoubleOrNull() ?: 0.0
    val bonusVal = bonusText.toDoubleOrNull() ?: 0.0
    val totalVal = baseVal + incVal + tipVal + bonusVal

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) strings.addIncome else "${strings.editLabel} • ${strings.navIncome}",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(strings.platformLabel, style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                platforms.forEach { p ->
                    FilterChip(
                        selected = platform == p,
                        onClick = { platform = p },
                        label = { Text(p) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = baseText,
                    onValueChange = { baseText = it },
                    label = { Text(strings.basePayLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("income_base_input")
                )
                OutlinedTextField(
                    value = incentiveText,
                    onValueChange = { incentiveText = it },
                    label = { Text(strings.incentivesLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = tipText,
                    onValueChange = { tipText = it },
                    label = { Text(strings.tipsLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = bonusText,
                    onValueChange = { bonusText = it },
                    label = { Text(strings.bonusesLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = kmText,
                    onValueChange = { kmText = it },
                    label = { Text(strings.distanceLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = ordersText,
                    onValueChange = { ordersText = it },
                    label = { Text(strings.ordersCountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            DateQuickChips(selectedMillis = dateMillis, onSelect = { dateMillis = it })

            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it.take(200) },
                label = { Text(strings.notesOptionalLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.totalIncome, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = formatInrExact(totalVal),
                        style = MaterialTheme.typography.titleLarge,
                        color = LocalGigExtraColors.current.profit,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Button(
                onClick = {
                    onSave(
                        (initial ?: IncomeEntry()).copy(
                            platform = platform,
                            baseAmount = baseVal,
                            incentiveAmount = incVal,
                            tipAmount = tipVal,
                            bonusAmount = bonusVal,
                            totalAmount = totalVal,
                            distanceKm = kmText.toDoubleOrNull() ?: 0.0,
                            ordersCount = ordersText.toLongOrNull() ?: 0L,
                            dateMillis = dateMillis,
                            notes = notesText.trim()
                        )
                    )
                    onDismiss()
                },
                enabled = totalVal > 0.0,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_income_button")
            ) {
                Text(strings.saveLabel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseEditorSheet(
    initial: ExpenseEntry?,
    vehicleType: VehicleType,
    defaultDateMillis: Long? = null,
    onSave: (ExpenseEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val availableCategories = remember(vehicleType) { ExpenseCategory.forVehicle(vehicleType) }
    val initialCat = initial?.categoryEnum()?.takeIf { it in availableCategories }
        ?: availableCategories.first()

    var category by remember { mutableStateOf(initialCat) }
    var amountText by remember { mutableStateOf(initial?.amount?.takeIf { it > 0 }?.toString() ?: "") }
    var petrolPriceText by remember { mutableStateOf(initial?.petrolPricePerLitre?.toString() ?: "") }
    var petrolLitresText by remember { mutableStateOf(initial?.petrolLitres?.toString() ?: "") }
    var tripKmText by remember { mutableStateOf(initial?.tripKm?.toString() ?: "") }
    var paid by remember { mutableStateOf(initial?.paid ?: true) }
    var dateMillis by remember { mutableLongStateOf(initial?.dateMillis ?: defaultDateMillis ?: System.currentTimeMillis()) }
    var notesText by remember { mutableStateOf(initial?.notes ?: "") }

    val isPetrolSelected = vehicleType == VehicleType.PETROL && category == ExpenseCategory.PETROL
    val petrolPrice = petrolPriceText.toDoubleOrNull() ?: 0.0
    val petrolLitres = petrolLitresText.toDoubleOrNull() ?: 0.0
    val calculatedPetrolCost = petrolPrice * petrolLitres
    val tripKm = tripKmText.toDoubleOrNull() ?: 0.0
    val finalAmount = if (isPetrolSelected && calculatedPetrolCost > 0.0) {
        calculatedPetrolCost
    } else {
        amountText.toDoubleOrNull() ?: 0.0
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) strings.addExpense else "${strings.editLabel} • ${strings.navExpenses}",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(strings.categoryLabel, style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableCategories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(strings.expenseCategoryLabel(cat)) }
                    )
                }
            }

            AnimatedVisibility(visible = isPetrolSelected) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = petrolPriceText,
                            onValueChange = { petrolPriceText = it },
                            label = { Text(strings.petrolPriceLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("petrol_price_input")
                        )
                        OutlinedTextField(
                            value = petrolLitresText,
                            onValueChange = { petrolLitresText = it },
                            label = { Text(strings.petrolLitresLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("petrol_litres_input")
                        )
                    }
                    OutlinedTextField(
                        value = tripKmText,
                        onValueChange = { tripKmText = it },
                        label = { Text(strings.distanceLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (calculatedPetrolCost > 0.0) {
                        val fuelPerKm = if (tripKm > 0.0) calculatedPetrolCost / tripKm else 0.0
                        val mileage = if (petrolLitres > 0.0 && tripKm > 0.0) tripKm / petrolLitres else 0.0
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${strings.totalPetrolCostLabel}: ${formatInrExact(calculatedPetrolCost)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (tripKm > 0.0) {
                                    Text(
                                        text = "${formatInrExact(fuelPerKm)}/km  •  ${String.format(Locale.US, "%.1f", mileage)} km/L",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!isPetrolSelected || calculatedPetrolCost <= 0.0) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.expensePaidLabel, style = MaterialTheme.typography.titleMedium)
                Switch(checked = paid, onCheckedChange = { paid = it })
            }

            DateQuickChips(selectedMillis = dateMillis, onSelect = { dateMillis = it })

            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it.take(200) },
                label = { Text(strings.notesOptionalLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSave(
                        (initial ?: ExpenseEntry()).copy(
                            category = category.name,
                            amount = finalAmount,
                            petrolPricePerLitre = if (isPetrolSelected && petrolPrice > 0.0) petrolPrice else null,
                            petrolLitres = if (isPetrolSelected && petrolLitres > 0.0) petrolLitres else null,
                            tripKm = if (isPetrolSelected && tripKm > 0.0) tripKm else null,
                            paid = paid,
                            dateMillis = dateMillis,
                            notes = notesText.trim()
                        )
                    )
                    onDismiss()
                },
                enabled = finalAmount > 0.0,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_expense_button")
            ) {
                Text(strings.saveLabel)
            }
        }
    }
}

@Composable
fun DateQuickChips(
    selectedMillis: Long,
    onSelect: (Long) -> Unit
) {
    val strings = LocalAppStrings.current
    val now = remember { System.currentTimeMillis() }
    val yesterday = remember { now - 86_400_000L }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        CustomDatePickerDialog(
            initialDateMillis = selectedMillis,
            onDateSelected = onSelect,
            onDismiss = { showDatePicker = false }
        )
    }

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = isSameDay(selectedMillis, now),
            onClick = { onSelect(now) },
            label = { Text(formatDate(now)) }
        )
        FilterChip(
            selected = isSameDay(selectedMillis, yesterday),
            onClick = { onSelect(yesterday) },
            label = { Text(formatDate(yesterday)) }
        )
        FilterChip(
            selected = !isSameDay(selectedMillis, now) && !isSameDay(selectedMillis, yesterday),
            onClick = { showDatePicker = true },
            leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = {
                Text(
                    if (!isSameDay(selectedMillis, now) && !isSameDay(selectedMillis, yesterday)) {
                        formatDate(selectedMillis)
                    } else {
                        strings.customDateLabel
                    }
                )
            }
        )
    }
}
