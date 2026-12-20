package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import com.example.data.model.BillCategory
import com.example.data.model.EmiBill
import com.example.data.model.LeaveEntry
import com.example.data.model.LeaveType
import com.example.data.model.PayoutEntry
import com.example.data.model.PayoutStatus
import com.example.data.model.ReferralEntry
import com.example.data.model.ReferralStatus
import com.example.data.model.SavingsGoal
import com.example.data.model.WorkShift
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.billCategoryLabel
import com.example.ui.i18n.leaveTypeLabel
import com.example.ui.i18n.payoutStatusLabel
import com.example.ui.theme.LocalGigExtraColors
import com.example.util.formatDate
import com.example.util.formatInrExact

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayoutEditorSheet(
    initial: PayoutEntry?,
    platforms: List<String>,
    onSave: (PayoutEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val extra = LocalGigExtraColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var platform by remember { mutableStateOf(initial?.platform ?: platforms.firstOrNull() ?: "Blinkit") }
    var grossText by remember {
        mutableStateOf(
            initial?.effectiveGross()?.takeIf { it > 0 }?.toString() ?: ""
        )
    }
    var deductionText by remember {
        mutableStateOf(initial?.deductionAmount?.takeIf { it > 0 }?.toString() ?: "")
    }
    var penaltyText by remember {
        mutableStateOf(initial?.penaltyAmount?.takeIf { it > 0 }?.toString() ?: "")
    }
    var adjustmentText by remember {
        mutableStateOf(initial?.adjustmentAmount?.takeIf { it != 0.0 }?.toString() ?: "")
    }
    var deductionReason by remember { mutableStateOf(initial?.deductionReason ?: "") }
    var showDeductions by remember {
        mutableStateOf(
            (initial?.deductionAmount ?: 0.0) > 0.0 ||
                (initial?.penaltyAmount ?: 0.0) > 0.0 ||
                (initial?.adjustmentAmount ?: 0.0) != 0.0
        )
    }
    var status by remember { mutableStateOf(initial?.statusEnum() ?: PayoutStatus.PENDING) }
    var expectedMillis by remember { mutableLongStateOf(initial?.expectedDateMillis ?: System.currentTimeMillis()) }
    var noteText by remember { mutableStateOf(initial?.referenceNote ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    val grossVal = grossText.toDoubleOrNull() ?: 0.0
    val dedVal = deductionText.toDoubleOrNull() ?: 0.0
    val penVal = penaltyText.toDoubleOrNull() ?: 0.0
    val adjVal = adjustmentText.toDoubleOrNull() ?: 0.0
    val netVal = (grossVal - dedVal - penVal + adjVal).coerceAtLeast(0.0)

    if (showDatePicker) {
        CustomDatePickerDialog(
            initialDateMillis = expectedMillis,
            onDateSelected = { expectedMillis = it },
            onDismiss = { showDatePicker = false }
        )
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
                text = if (initial == null) strings.navPayout else "${strings.editLabel} • ${strings.navPayout}",
                style = MaterialTheme.typography.headlineMedium
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                platforms.forEach { p ->
                    FilterChip(selected = platform == p, onClick = { platform = p }, label = { Text(p) })
                }
            }

            OutlinedTextField(
                value = grossText,
                onValueChange = { grossText = it },
                label = { Text(strings.grossAmountLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("payout_amount_input")
            )

            // Progressive disclosure for deductions, penalties & adjustments
            TextButton(onClick = { showDeductions = !showDeductions }) {
                Text("${strings.deductionsLabel} / ${strings.penaltyLabel} / ${strings.adjustmentLabel}")
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (showDeductions) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null
                )
            }

            AnimatedVisibility(visible = showDeductions) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = deductionText,
                            onValueChange = { deductionText = it },
                            label = { Text(strings.deductionsLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = penaltyText,
                            onValueChange = { penaltyText = it },
                            label = { Text(strings.penaltyLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = adjustmentText,
                        onValueChange = { adjustmentText = it },
                        label = { Text(strings.adjustmentLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = deductionReason,
                        onValueChange = { deductionReason = it.take(200) },
                        label = { Text(strings.deductionReasonLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.netPayoutLabel, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = formatInrExact(netVal),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = extra.profit
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PayoutStatus.entries.forEach { s ->
                    FilterChip(
                        selected = status == s,
                        onClick = { status = s },
                        label = { Text(strings.payoutStatusLabel(s)) }
                    )
                }
            }

            OutlinedButton(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("${strings.customDateLabel}: ${formatDate(expectedMillis)}")
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it.take(200) },
                label = { Text(strings.notesOptionalLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val recMs = if (status == PayoutStatus.RECEIVED) {
                        initial?.receivedDateMillis ?: System.currentTimeMillis()
                    } else null
                    onSave(
                        (initial ?: PayoutEntry()).copy(
                            platform = platform,
                            grossAmount = grossVal,
                            deductionAmount = dedVal,
                            penaltyAmount = penVal,
                            adjustmentAmount = adjVal,
                            amount = netVal,
                            deductionReason = deductionReason.trim(),
                            status = status.name,
                            expectedDateMillis = expectedMillis,
                            receivedDateMillis = recMs,
                            referenceNote = noteText.trim()
                        )
                    )
                    onDismiss()
                },
                enabled = grossVal > 0.0,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_payout_button")
            ) {
                Text(strings.saveLabel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftEditorSheet(
    initial: WorkShift?,
    platforms: List<String>,
    isEndingLiveShift: Boolean,
    liveElapsedMinutes: Long,
    onSave: (WorkShift) -> Unit,
    onEndLiveShift: (Double, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var platform by remember { mutableStateOf(initial?.platform ?: platforms.firstOrNull() ?: "Blinkit") }
    val initHours = ((initial?.durationMinutes ?: 480L) / 60L).toString()
    val initMins = ((initial?.durationMinutes ?: 480L) % 60L).toString()
    var hoursText by remember { mutableStateOf(if (isEndingLiveShift) "" else initHours) }
    var minsText by remember { mutableStateOf(if (isEndingLiveShift) "" else initMins) }
    var shiftDateMillis by remember { mutableLongStateOf(initial?.startTimeMillis ?: System.currentTimeMillis()) }
    var kmText by remember { mutableStateOf(initial?.distanceKm?.takeIf { it > 0 }?.toString() ?: "") }
    var notesText by remember { mutableStateOf(initial?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        CustomDatePickerDialog(
            initialDateMillis = shiftDateMillis,
            onDateSelected = { shiftDateMillis = it },
            onDismiss = { showDatePicker = false }
        )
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
                text = if (isEndingLiveShift) "${strings.endWork} (${liveElapsedMinutes.coerceAtLeast(1)}m)"
                else strings.navHours,
                style = MaterialTheme.typography.headlineMedium
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                platforms.forEach { p ->
                    FilterChip(selected = platform == p, onClick = { platform = p }, label = { Text(p) })
                }
            }

            if (!isEndingLiveShift) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it },
                        label = { Text(strings.totalWorkingHours) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minsText,
                        onValueChange = { minsText = it },
                        label = { Text("Min (0-59)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.customDateLabel}: ${formatDate(shiftDateMillis)}")
                }
            }

            OutlinedTextField(
                value = kmText,
                onValueChange = { kmText = it },
                label = { Text(strings.distanceLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it.take(200) },
                label = { Text(strings.notesOptionalLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val km = kmText.toDoubleOrNull() ?: 0.0
                    if (isEndingLiveShift) {
                        onEndLiveShift(km, platform, notesText.trim())
                    } else {
                        val h = (hoursText.toLongOrNull() ?: 0L).coerceIn(0L, 24L)
                        val m = (minsText.toLongOrNull() ?: 0L).coerceIn(0L, 59L)
                        val totalMins = (h * 60L + m).coerceIn(1L, 1440L)
                        val startMs = shiftDateMillis
                        val endMs = startMs + totalMins * 60_000L
                        onSave(
                            (initial ?: WorkShift()).copy(
                                startTimeMillis = startMs,
                                endTimeMillis = endMs,
                                durationMinutes = totalMins,
                                distanceKm = km,
                                platform = platform,
                                notes = notesText.trim()
                            )
                        )
                    }
                    onDismiss()
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(strings.saveLabel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveEditorSheet(
    initial: LeaveEntry?,
    onSave: (LeaveEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var leaveType by remember { mutableStateOf(initial?.leaveTypeEnum() ?: LeaveType.LEAVE) }
    var dateMillis by remember { mutableLongStateOf(initial?.dateMillis ?: System.currentTimeMillis()) }
    var reason by remember { mutableStateOf(initial?.reason ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        CustomDatePickerDialog(
            initialDateMillis = dateMillis,
            onDateSelected = { dateMillis = it },
            onDismiss = { showDatePicker = false }
        )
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
            Text(strings.markLeaveDay, style = MaterialTheme.typography.headlineMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LeaveType.entries.forEach { t ->
                    FilterChip(
                        selected = leaveType == t,
                        onClick = { leaveType = t },
                        label = { Text(strings.leaveTypeLabel(t)) }
                    )
                }
            }
            OutlinedButton(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("${strings.customDateLabel}: ${formatDate(dateMillis)}")
            }
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it.take(200) },
                label = { Text(strings.notesOptionalLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onSave(
                        (initial ?: LeaveEntry()).copy(
                            dateMillis = dateMillis,
                            leaveType = leaveType.name,
                            reason = reason.trim()
                        )
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(strings.saveLabel)
            }
        }
    }
}

@Composable
fun ReferralInviteDialog(
    referralCode: String,
    onSaveReferral: (ReferralEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var inviteeName by remember { mutableStateOf("") }
    var inviteePhone by remember { mutableStateOf("") }
    var rewardText by remember { mutableStateOf("100") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.trackInvite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = inviteeName,
                    onValueChange = { inviteeName = it.take(80) },
                    label = { Text(strings.nameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = inviteePhone,
                    onValueChange = { inviteePhone = it.take(20) },
                    label = { Text(strings.mobileLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rewardText,
                    onValueChange = { rewardText = it },
                    label = { Text(strings.bonusesLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (inviteeName.isNotBlank()) {
                        onSaveReferral(
                            ReferralEntry(
                                inviteeName = inviteeName.trim(),
                                inviteePhone = inviteePhone.trim(),
                                referralCodeUsed = referralCode,
                                status = ReferralStatus.INVITED.name,
                                rewardAmount = rewardText.toDoubleOrNull() ?: 0.0,
                                invitedAtMillis = System.currentTimeMillis()
                            )
                        )
                        onDismiss()
                    }
                },
                enabled = inviteeName.isNotBlank()
            ) { Text(strings.saveLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancelLabel) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsGoalEditorSheet(
    initial: SavingsGoal?,
    onSave: (SavingsGoal) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var targetText by remember { mutableStateOf(initial?.targetAmount?.takeIf { it > 0 }?.toString() ?: "") }
    var savedText by remember { mutableStateOf(initial?.savedAmount?.takeIf { it > 0 }?.toString() ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Emergency") }
    val categories = listOf("Emergency", "Vehicle", "Phone", "Family", "General")

    val targetVal = targetText.toDoubleOrNull() ?: 0.0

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
                text = if (initial == null) strings.newGoal else "${strings.editLabel} • ${strings.savingsGoals}",
                style = MaterialTheme.typography.headlineMedium
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(80) },
                label = { Text(strings.nameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    label = { Text(strings.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = savedText,
                    onValueChange = { savedText = it },
                    label = { Text(strings.navSavings) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = {
                    onSave(
                        (initial ?: SavingsGoal()).copy(
                            title = title.trim(),
                            targetAmount = targetVal,
                            savedAmount = savedText.toDoubleOrNull() ?: 0.0,
                            category = category
                        )
                    )
                    onDismiss()
                },
                enabled = title.isNotBlank() && targetVal > 0.0,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(strings.saveLabel)
            }
        }
    }
}

@Composable
fun ContributeSavingsDialog(
    goal: SavingsGoal,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var amountText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.addSavings}: ${goal.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("100", "500", "1000").forEach { preset ->
                        OutlinedButton(onClick = { amountText = preset }) {
                            Text("+₹$preset")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    amountText.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { onConfirm(it) }
                    onDismiss()
                }
            ) { Text(strings.saveLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancelLabel) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillEditorSheet(
    initial: EmiBill?,
    onSave: (EmiBill) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember { mutableStateOf(initial?.categoryEnum() ?: BillCategory.PHONE_EMI) }
    var title by remember { mutableStateOf(initial?.title ?: strings.billCategoryLabel(category)) }
    var amountText by remember { mutableStateOf(initial?.amount?.takeIf { it > 0 }?.toString() ?: "") }
    var dueDayText by remember { mutableStateOf((initial?.dueDayOfMonth ?: 5L).toString()) }
    var paid by remember { mutableStateOf(initial?.paid ?: false) }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    val amountVal = amountText.toDoubleOrNull() ?: 0.0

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
                text = if (initial == null) strings.navBills else "${strings.editLabel} • ${strings.navBills}",
                style = MaterialTheme.typography.headlineMedium
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BillCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = {
                            if (title == strings.billCategoryLabel(category) || title.isBlank()) {
                                title = strings.billCategoryLabel(cat)
                            }
                            category = cat
                        },
                        label = { Text(strings.billCategoryLabel(cat)) }
                    )
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(80) },
                label = { Text(strings.nameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dueDayText,
                    onValueChange = { dueDayText = it },
                    label = { Text("Day (1-31)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.paidLabel, style = MaterialTheme.typography.titleMedium)
                Switch(checked = paid, onCheckedChange = { paid = it })
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(200) },
                label = { Text(strings.notesOptionalLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val dueDay = (dueDayText.toLongOrNull() ?: 5L).coerceIn(1L, 31L)
                    onSave(
                        (initial ?: EmiBill()).copy(
                            title = title.trim().ifBlank { strings.billCategoryLabel(category) },
                            category = category.name,
                            amount = amountVal,
                            dueDayOfMonth = dueDay,
                            dueDateMillis = initial?.dueDateMillis ?: System.currentTimeMillis(),
                            paid = paid,
                            paidDateMillis = if (paid) (initial?.paidDateMillis ?: System.currentTimeMillis()) else null,
                            notes = notes.trim()
                        )
                    )
                    onDismiss()
                },
                enabled = amountVal > 0.0,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(strings.saveLabel)
            }
        }
    }
}
