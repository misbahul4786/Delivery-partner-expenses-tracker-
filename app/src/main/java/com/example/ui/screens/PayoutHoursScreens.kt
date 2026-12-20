package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.EmiBill
import com.example.data.model.LeaveEntry
import com.example.data.model.PayoutEntry
import com.example.data.model.PayoutStatus
import com.example.data.model.SavingsGoal
import com.example.data.model.WorkShift
import com.example.ui.components.AnimatedRupeeText
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PlatformPill
import com.example.ui.components.ScreenHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.billCategoryLabel
import com.example.ui.i18n.leaveTypeLabel
import com.example.ui.i18n.payoutStatusLabel
import com.example.ui.theme.LocalGigExtraColors
import com.example.ui.viewmodel.GigDashboardData
import com.example.util.formatDate
import com.example.util.formatDateTime
import com.example.util.formatElapsedMillis
import com.example.util.formatHours
import com.example.util.formatInr
import com.example.util.formatInrExact
import com.example.util.formatKm

@Composable
fun PayoutScreen(
    data: GigDashboardData,
    onAddPayout: () -> Unit,
    onMarkReceived: (PayoutEntry) -> Unit,
    onEditPayout: (PayoutEntry) -> Unit,
    onDeletePayout: (PayoutEntry) -> Unit
) {
    val strings = LocalAppStrings.current
    val metrics = data.metrics
    val extra = LocalGigExtraColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = strings.navPayout,
                subtitle = "${strings.pendingPayout} • ${strings.receivedPayout}",
                actionIcon = Icons.Rounded.Add,
                actionDescription = strings.navPayout,
                onActionClick = onAddPayout
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(strings.availableCash, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                AnimatedRupeeText(
                    targetAmount = metrics.actualAvailableMoney,
                    color = if (metrics.actualAvailableMoney >= 0) extra.accentCyan else extra.expense
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PayoutStat(strings.totalPayout, formatInr(metrics.totalPayout), MaterialTheme.colorScheme.onSurface)
                    PayoutStat(strings.pendingPayout, formatInr(metrics.pendingPayout), extra.pending)
                    PayoutStat(strings.receivedPayout, formatInr(metrics.receivedPayout), extra.profit)
                }
                if (metrics.totalDeductions > 0.0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${strings.deductionsLabel}: -${formatInrExact(metrics.totalDeductions)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = extra.expense
                    )
                }
            }
        }

        if (metrics.platformBreakdown.isNotEmpty()) {
            item {
                Text(strings.platformComparison, style = MaterialTheme.typography.titleLarge)
            }
            items(metrics.platformBreakdown) { plat ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlatformPill(platform = plat.platform)
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("${strings.pendingLabel}: ${formatInr(plat.pendingPayout)}", style = MaterialTheme.typography.labelLarge, color = extra.pending)
                            Text("${strings.receivedPayout}: ${formatInr(plat.receivedPayout)}", style = MaterialTheme.typography.labelLarge, color = extra.profit)
                        }
                    }
                }
            }
        }

        item {
            Text(strings.payoutHistory, style = MaterialTheme.typography.titleLarge)
        }

        if (data.payouts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = strings.noRecordsTitle,
                    message = strings.noRecordsSubtitle,
                    ctaLabel = strings.navPayout,
                    onCtaClick = onAddPayout
                )
            }
        } else {
            items(data.payouts, key = { it.id }) { payout ->
                val isReceived = payout.statusEnum() == PayoutStatus.RECEIVED
                val hasDeductions = payout.totalDeductionsAndPenalties() > 0.0 || (payout.adjustmentAmount ?: 0.0) != 0.0
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlatformPill(platform = payout.platform)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = (if (isReceived) extra.profit else extra.pending).copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = strings.payoutStatusLabel(payout.statusEnum()),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isReceived) extra.profit else extra.pending,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = formatInrExact(payout.amount),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (hasDeductions) {
                                Text(
                                    text = "${strings.grossAmountLabel}: ${formatInrExact(payout.effectiveGross())}  •  ${strings.deductionsLabel}: -${formatInrExact(payout.totalDeductionsAndPenalties())}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extra.expense
                                )
                                if (payout.deductionReason.isNotBlank()) {
                                    Text(
                                        text = payout.deductionReason,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = if (isReceived && payout.receivedDateMillis != null) {
                                    formatDate(payout.receivedDateMillis)
                                } else {
                                    formatDate(payout.expectedDateMillis)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (payout.referenceNote.isNotBlank()) {
                                Text(payout.referenceNote, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isReceived) {
                                OutlinedButton(
                                    onClick = { onMarkReceived(payout) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.markReceived)
                                }
                            }
                            IconButton(onClick = { onEditPayout(payout) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.editLabel)
                            }
                            IconButton(onClick = { onDeletePayout(payout) }, modifier = Modifier.minimumInteractiveComponentSize()) {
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
fun WorkingHoursScreen(
    data: GigDashboardData,
    liveShiftElapsedMillis: Long,
    onStartShift: () -> Unit,
    onEndShift: () -> Unit,
    onAddManualShift: () -> Unit,
    onEditShift: (WorkShift) -> Unit,
    onDeleteShift: (WorkShift) -> Unit,
    onUpdateDailyHoursGoal: (Double) -> Unit,
    onAddLeave: () -> Unit,
    onDeleteLeave: (LeaveEntry) -> Unit
) {
    val strings = LocalAppStrings.current
    val isRunning = data.profile.activeShiftStartMillis != null
    val metrics = data.metrics
    val extra = LocalGigExtraColors.current
    var goalText by remember(data.profile.customDailyHoursGoal) {
        mutableStateOf(data.profile.customDailyHoursGoal.takeIf { it > 0.0 }?.toString() ?: "8")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = strings.navHours,
                subtitle = strings.perHourNetProfit,
                actionIcon = Icons.Rounded.Add,
                actionDescription = strings.navHours,
                onActionClick = onAddManualShift
            )
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = if (isRunning) extra.profit else extra.glassBorder
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isRunning) strings.shiftActive else strings.navHours,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isRunning) extra.profit else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isRunning) formatElapsedMillis(liveShiftElapsedMillis) else "00:00:00",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = if (isRunning) onEndShift else onStartShift,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) extra.expense else MaterialTheme.colorScheme.primary,
                            contentColor = if (isRunning) Color.White else MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(if (isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isRunning) strings.endWork else strings.startWork,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PayoutStat(strings.totalWorkingHours, formatHours(metrics.totalWorkingHours), MaterialTheme.colorScheme.primary)
                    PayoutStat(strings.perHourEarnings, formatInr(metrics.perHourEarnings), extra.profit)
                    PayoutStat(strings.perHourNetProfit, formatInr(metrics.perHourNetProfit), extra.accentCyan)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = goalText,
                        onValueChange = { goalText = it },
                        label = { Text(strings.customWorkingHoursGoal) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            goalText.toDoubleOrNull()?.takeIf { it in 1.0..24.0 }?.let { onUpdateDailyHoursGoal(it) }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text(strings.saveLabel)
                    }
                }
            }
        }

        // Leave / Holiday Tracking Section
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.BeachAccess, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Column {
                            Text(strings.leaveAndHolidays, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${data.leaves.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    OutlinedButton(
                        onClick = onAddLeave,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.markLeaveDay)
                    }
                }
                if (data.leaves.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        data.leaves.take(6).forEach { leave ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${strings.leaveTypeLabel(leave.leaveTypeEnum())} • ${formatDate(leave.dateMillis)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (leave.reason.isNotBlank()) {
                                        Text(
                                            text = leave.reason,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteLeave(leave) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.deleteLabel, tint = extra.expense)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (data.shifts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Schedule,
                    title = strings.noRecordsTitle,
                    message = strings.noRecordsSubtitle,
                    ctaLabel = strings.navHours,
                    onCtaClick = onAddManualShift
                )
            }
        } else {
            items(data.shifts, key = { it.id }) { shift ->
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
                                PlatformPill(platform = shift.platform)
                                Text(
                                    text = formatHours(shift.durationMinutes / 60.0),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${formatDateTime(shift.startTimeMillis)} • ${formatKm(shift.distanceKm)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (shift.notes.isNotBlank()) {
                                Text(shift.notes, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row {
                            IconButton(onClick = { onEditShift(shift) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.editLabel)
                            }
                            IconButton(onClick = { onDeleteShift(shift) }, modifier = Modifier.minimumInteractiveComponentSize()) {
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
fun SavingsScreen(
    data: GigDashboardData,
    onAddGoal: () -> Unit,
    onContribute: (SavingsGoal) -> Unit,
    onEditGoal: (SavingsGoal) -> Unit,
    onDeleteGoal: (SavingsGoal) -> Unit
) {
    val strings = LocalAppStrings.current
    val metrics = data.metrics
    val extra = LocalGigExtraColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = strings.navSavings,
                subtitle = strings.savingsGoals,
                actionIcon = Icons.Rounded.Add,
                actionDescription = strings.newGoal,
                onActionClick = onAddGoal
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SavingsPeriodCard(strings.dailySavings, metrics.dailySavings, Modifier.weight(1f))
                SavingsPeriodCard(strings.weeklySavings, metrics.weeklySavings, Modifier.weight(1f))
                SavingsPeriodCard(strings.monthlySavings, metrics.monthlySavings, Modifier.weight(1f))
            }
        }

        if (data.savingsGoals.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Savings,
                    title = strings.noRecordsTitle,
                    message = strings.noRecordsSubtitle,
                    ctaLabel = strings.newGoal,
                    onCtaClick = onAddGoal
                )
            }
        } else {
            items(data.savingsGoals, key = { it.id }) { goal ->
                val progress = (goal.savedAmount / goal.targetAmount.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(goal.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${formatInr(goal.savedAmount)} / ${formatInr(goal.targetAmount)} (${goal.category})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(onClick = { onEditGoal(goal) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.editLabel)
                            }
                            IconButton(onClick = { onDeleteGoal(goal) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.deleteLabel, tint = extra.expense)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = extra.profit,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = extra.profit)
                        OutlinedButton(
                            onClick = { onContribute(goal) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.addSavings)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun BillsScreen(
    data: GigDashboardData,
    onAddBill: () -> Unit,
    onTogglePaid: (EmiBill) -> Unit,
    onEditBill: (EmiBill) -> Unit,
    onDeleteBill: (EmiBill) -> Unit
) {
    val strings = LocalAppStrings.current
    val extra = LocalGigExtraColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = strings.navBills,
                subtitle = "${strings.phoneEmi} • ${strings.bikeEmi} • ${strings.mobileRecharge}",
                actionIcon = Icons.Rounded.Add,
                actionDescription = strings.navBills,
                onActionClick = onAddBill
            )
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PayoutStat(strings.pendingLabel, formatInr(data.metrics.pendingBillsTotal), extra.pending)
                    PayoutStat(strings.paidLabel, formatInr(data.metrics.paidBillsTotal), extra.profit)
                    PayoutStat(strings.navBills, formatInr(data.metrics.pendingBillsTotal + data.metrics.paidBillsTotal), MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        if (data.bills.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = strings.noRecordsTitle,
                    message = strings.noRecordsSubtitle,
                    ctaLabel = strings.navBills,
                    onCtaClick = onAddBill
                )
            }
        } else {
            items(data.bills, key = { it.id }) { bill ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bill.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${strings.billCategoryLabel(bill.categoryEnum())} • ${bill.dueDayOfMonth}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatInrExact(bill.amount),
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (bill.paid) extra.profit else extra.pending,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Switch(checked = bill.paid, onCheckedChange = { onTogglePaid(bill) })
                            Row {
                                IconButton(onClick = { onEditBill(bill) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                    Icon(Icons.Rounded.Edit, contentDescription = strings.editLabel)
                                }
                                IconButton(onClick = { onDeleteBill(bill) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.deleteLabel, tint = extra.expense)
                                }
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
private fun PayoutStat(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun SavingsPeriodCard(label: String, amount: Double, modifier: Modifier = Modifier) {
    val extra = LocalGigExtraColors.current
    GlassCard(modifier = modifier, contentPadding = 12.dp) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = formatInr(amount),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (amount >= 0) extra.profit else extra.expense
        )
    }
}
