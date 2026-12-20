package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntry
import com.example.data.model.IncomeEntry
import com.example.data.model.VehicleType
import com.example.ui.components.AnimatedRupeeText
import com.example.ui.components.CustomDatePickerDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PlatformPill
import com.example.ui.components.ScreenHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.expenseCategoryLabel
import com.example.ui.i18n.vehicleLabel
import com.example.ui.theme.LocalGigExtraColors
import com.example.ui.viewmodel.GigDashboardData
import com.example.util.formatDate
import com.example.util.formatInr
import com.example.util.formatInrExact
import com.example.util.formatKm
import com.example.util.isSameDay
import java.util.Locale

@Composable
fun IncomeScreen(
    data: GigDashboardData,
    selectedDateFilterMillis: Long?,
    onSelectDateFilter: (Long?) -> Unit,
    onAddIncome: () -> Unit,
    onEditIncome: (IncomeEntry) -> Unit,
    onDeleteIncome: (IncomeEntry) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedPlatform by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val extra = LocalGigExtraColors.current

    if (showDatePicker) {
        CustomDatePickerDialog(
            initialDateMillis = selectedDateFilterMillis ?: System.currentTimeMillis(),
            onDateSelected = { onSelectDateFilter(it) },
            onDismiss = { showDatePicker = false }
        )
    }

    val filtered = remember(data.incomes, selectedPlatform, selectedDateFilterMillis) {
        data.incomes.filter { entry ->
            val platOk = selectedPlatform == null || entry.platform.equals(selectedPlatform, ignoreCase = true)
            val dateOk = selectedDateFilterMillis == null || isSameDay(entry.dateMillis, selectedDateFilterMillis)
            platOk && dateOk
        }
    }

    val totalFiltered = filtered.sumOf { it.totalAmount }
    val totalIncentives = filtered.sumOf { it.incentiveAmount }
    val totalTips = filtered.sumOf { it.tipAmount }
    val totalBonuses = filtered.sumOf { it.bonusAmount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = strings.navIncome,
                subtitle = data.enabledPlatforms.joinToString(" • "),
                actionIcon = Icons.Rounded.Add,
                actionDescription = strings.addIncome,
                onActionClick = onAddIncome
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(strings.totalIncome, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                AnimatedRupeeText(targetAmount = totalFiltered, color = extra.profit)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BreakdownPill(strings.incentivesLabel, totalIncentives)
                    BreakdownPill(strings.tipsLabel, totalTips)
                    BreakdownPill(strings.bonusesLabel, totalBonuses)
                }
            }
        }

        // Custom Date Filter Row
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedDateFilterMillis == null,
                    onClick = { onSelectDateFilter(null) },
                    label = { Text(strings.allDatesLabel) }
                )
                FilterChip(
                    selected = selectedDateFilterMillis != null,
                    onClick = { showDatePicker = true },
                    leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = {
                        Text(
                            if (selectedDateFilterMillis != null) formatDate(selectedDateFilterMillis)
                            else strings.filterByDateLabel
                        )
                    }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedPlatform == null,
                    onClick = { selectedPlatform = null },
                    label = { Text(strings.allDatesLabel.substringBefore(" ")) }
                )
                data.enabledPlatforms.forEach { p ->
                    FilterChip(
                        selected = selectedPlatform == p,
                        onClick = { selectedPlatform = p },
                        label = { Text(p) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Payments,
                    title = strings.noRecordsTitle,
                    message = strings.noRecordsSubtitle,
                    ctaLabel = strings.addIncome,
                    onCtaClick = onAddIncome
                )
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlatformPill(platform = item.platform)
                        Text(
                            text = formatDate(item.dateMillis),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = formatInrExact(item.totalAmount),
                                style = MaterialTheme.typography.headlineMedium,
                                color = extra.profit,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${formatInr(item.baseAmount)} + ${formatInr(item.incentiveAmount)} + ${formatInr(item.tipAmount)} + ${formatInr(item.bonusAmount)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${item.ordersCount} ${strings.ordersLabel} • ${formatKm(item.distanceKm)}" +
                                    (if (item.notes.isNotBlank()) " • ${item.notes}" else ""),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { onEditIncome(item) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.editLabel)
                            }
                            IconButton(
                                onClick = { onDeleteIncome(item) },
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

@Composable
fun ExpensesScreen(
    data: GigDashboardData,
    selectedDateFilterMillis: Long?,
    onSelectDateFilter: (Long?) -> Unit,
    onAddExpense: () -> Unit,
    onEditExpense: (ExpenseEntry) -> Unit,
    onDeleteExpense: (ExpenseEntry) -> Unit,
    onOpenVehicle: () -> Unit
) {
    val strings = LocalAppStrings.current
    val vehicleType = data.vehicleType
    val availableCategories = remember(vehicleType) { ExpenseCategory.forVehicle(vehicleType) }
    var selectedCategory by remember(vehicleType) { mutableStateOf<ExpenseCategory?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        CustomDatePickerDialog(
            initialDateMillis = selectedDateFilterMillis ?: System.currentTimeMillis(),
            onDateSelected = { onSelectDateFilter(it) },
            onDismiss = { showDatePicker = false }
        )
    }

    val visibleExpenses = data.visibleExpenses
    val filtered = remember(visibleExpenses, selectedCategory, selectedDateFilterMillis) {
        visibleExpenses.filter { entry ->
            val catOk = selectedCategory == null || entry.categoryEnum() == selectedCategory
            val dateOk = selectedDateFilterMillis == null || isSameDay(entry.dateMillis, selectedDateFilterMillis)
            catOk && dateOk
        }
    }
    val extra = LocalGigExtraColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = strings.navExpenses,
                subtitle = strings.vehicleLabel(vehicleType),
                actionIcon = Icons.Rounded.Add,
                actionDescription = strings.addExpense,
                onActionClick = onAddExpense
            )
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenVehicle
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.totalExpenses} (${strings.vehicleLabel(vehicleType)})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AnimatedRupeeText(
                            targetAmount = filtered.sumOf { it.amount },
                            color = extra.expense
                        )
                        if (vehicleType == VehicleType.EV) {
                            Text(
                                text = "${strings.catCharging}: ${formatInr(data.metrics.totalChargingCost)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else if (vehicleType == VehicleType.PETROL) {
                            Text(
                                text = "${strings.catPetrol}: ${formatInr(data.metrics.totalPetrolCost)} • ${formatInrExact(data.metrics.petrolCostPerKm)}/km",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.pending
                            )
                        }
                    }
                    Icon(
                        imageVector = when (vehicleType) {
                            VehicleType.EV -> Icons.Rounded.ElectricBolt
                            VehicleType.PETROL -> Icons.Rounded.LocalGasStation
                            else -> Icons.Rounded.DirectionsBike
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        // Custom Date Filter Row
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedDateFilterMillis == null,
                    onClick = { onSelectDateFilter(null) },
                    label = { Text(strings.allDatesLabel) }
                )
                FilterChip(
                    selected = selectedDateFilterMillis != null,
                    onClick = { showDatePicker = true },
                    leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = {
                        Text(
                            if (selectedDateFilterMillis != null) formatDate(selectedDateFilterMillis)
                            else strings.filterByDateLabel
                        )
                    }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(strings.allDatesLabel.substringBefore(" ")) }
                )
                availableCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(strings.expenseCategoryLabel(cat)) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Receipt,
                    title = strings.noRecordsTitle,
                    message = strings.noRecordsSubtitle,
                    ctaLabel = strings.addExpense,
                    onCtaClick = onAddExpense
                )
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val cat = item.categoryEnum()
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.expenseCategoryLabel(cat),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = (if (item.paid) extra.profit else extra.pending).copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = if (item.paid) strings.paidLabel else strings.pendingLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (item.paid) extra.profit else extra.pending,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = formatInrExact(item.amount),
                                style = MaterialTheme.typography.headlineMedium,
                                color = extra.expense,
                                fontWeight = FontWeight.Bold
                            )
                            if (vehicleType == VehicleType.PETROL && cat == ExpenseCategory.PETROL && item.petrolLitres != null) {
                                Text(
                                    text = "${String.format(Locale.US, "%.2f", item.petrolLitres)} L @ ${formatInrExact(item.petrolPricePerLitre ?: 0.0)}/L" +
                                        (item.tripKm?.let { " • ${formatKm(it)}" } ?: ""),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatDate(item.dateMillis) + (if (item.notes.isNotBlank()) " • ${item.notes}" else ""),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { onEditExpense(item) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.editLabel)
                            }
                            IconButton(
                                onClick = { onDeleteExpense(item) },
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

@Composable
fun VehicleScreen(
    data: GigDashboardData,
    onChangeVehicleClick: () -> Unit,
    onLogPetrolExpense: (Double, Double, Double) -> Unit
) {
    val strings = LocalAppStrings.current
    val vehicleType = data.vehicleType
    val metrics = data.metrics
    val extra = LocalGigExtraColors.current

    var calcPrice by remember { mutableStateOf("105") }
    var calcLitres by remember { mutableStateOf("") }
    var calcKm by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = strings.navVehicle,
                subtitle = strings.stepVehicle,
                actionIcon = Icons.Rounded.DirectionsBike,
                actionDescription = strings.navVehicle,
                onActionClick = onChangeVehicleClick
            )
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.stepVehicle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = strings.vehicleLabel(vehicleType),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        if (data.profile.vehicleName.isNotBlank()) {
                            Text(
                                text = "${strings.vehicleModelLabel}: ${data.profile.vehicleName}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(
                            text = "${strings.odometerLabel}: ${formatKm(data.profile.odometerKm)} • ${formatKm(metrics.totalKm)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onChangeVehicleClick,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("switch_vehicle_btn")
                    ) {
                        Text(strings.editLabel)
                    }
                }
            }
        }

        if (vehicleType == VehicleType.EV || vehicleType == VehicleType.OTHER) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = if (vehicleType == VehicleType.EV) Icons.Rounded.ElectricBolt else Icons.Rounded.DirectionsBike,
                            contentDescription = null,
                            tint = extra.profit,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(strings.vehicleLabel(vehicleType), style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${strings.earningsPerKm}: ${formatInrExact(metrics.earningsPerKm)}/km",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BreakdownPill(strings.distanceLabel, metrics.totalKm, suffix = " km", formatCurrency = false)
                        BreakdownPill(strings.earningsPerKm, metrics.earningsPerKm)
                        BreakdownPill(strings.catCharging, metrics.totalChargingCost)
                    }
                }
            }
        } else {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.catPetrol, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BreakdownPill(strings.totalPetrolCostLabel, metrics.totalPetrolCost)
                        BreakdownPill(strings.catPetrol + "/KM", metrics.petrolCostPerKm)
                        BreakdownPill("km/L", metrics.bikeMileageKmPerL, suffix = " km/L", formatCurrency = false)
                    }
                }
            }

            item {
                val p = calcPrice.toDoubleOrNull() ?: 0.0
                val l = calcLitres.toDoubleOrNull() ?: 0.0
                val km = calcKm.toDoubleOrNull() ?: 0.0
                val totalCost = p * l
                val costPerKm = if (km > 0.0) totalCost / km else 0.0
                val mileage = if (l > 0.0 && km > 0.0) km / l else 0.0

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.totalPetrolCostLabel, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = calcPrice,
                            onValueChange = { calcPrice = it },
                            label = { Text(strings.petrolPriceLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = calcLitres,
                            onValueChange = { calcLitres = it },
                            label = { Text(strings.petrolLitresLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = calcKm,
                        onValueChange = { calcKm = it },
                        label = { Text(strings.distanceLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BreakdownPill(strings.totalPetrolCostLabel, totalCost)
                        BreakdownPill(strings.catPetrol + "/KM", costPerKm)
                        BreakdownPill("km/L", mileage, suffix = " km/L", formatCurrency = false)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            if (totalCost > 0.0) {
                                onLogPetrolExpense(p, l, km)
                                calcLitres = ""
                                calcKm = ""
                            }
                        },
                        enabled = totalCost > 0.0,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(strings.saveLabel)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun BreakdownPill(
    label: String,
    value: Double,
    suffix: String = "",
    formatCurrency: Boolean = true
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = if (formatCurrency) formatInrExact(value) else "${String.format(Locale.US, "%.1f", value)}$suffix",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
