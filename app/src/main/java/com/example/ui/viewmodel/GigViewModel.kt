package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.GigRepository
import com.example.data.model.DashboardMetrics
import com.example.data.model.DefaultPlatforms
import com.example.data.model.EmiBill
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntry
import com.example.data.model.IncomeEntry
import com.example.data.model.LeaveEntry
import com.example.data.model.PayoutEntry
import com.example.data.model.PayoutStatus
import com.example.data.model.PlatformBreakdown
import com.example.data.model.ReferralEntry
import com.example.data.model.ReportTimeframe
import com.example.data.model.SavingsGoal
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.VehicleType
import com.example.data.model.WorkShift
import com.example.data.preferences.ThemePreferences
import com.example.util.ExportManager
import com.example.util.isSameMonth
import com.example.util.isSameYear
import com.example.util.isToday
import com.example.util.isWithinLastDays
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class GigDashboardData(
    val profile: UserProfile = UserProfile(),
    val incomes: List<IncomeEntry> = emptyList(),
    val expenses: List<ExpenseEntry> = emptyList(),
    val payouts: List<PayoutEntry> = emptyList(),
    val shifts: List<WorkShift> = emptyList(),
    val savingsGoals: List<SavingsGoal> = emptyList(),
    val bills: List<EmiBill> = emptyList(),
    val leaves: List<LeaveEntry> = emptyList(),
    val referrals: List<ReferralEntry> = emptyList(),
    val metrics: DashboardMetrics = DashboardMetrics()
) {
    val vehicleType: VehicleType get() = profile.vehicleEnum()
    val visibleExpenses: List<ExpenseEntry>
        get() = if (vehicleType == VehicleType.EV || vehicleType == VehicleType.OTHER) {
            expenses.filter { it.categoryEnum() != ExpenseCategory.PETROL }
        } else {
            expenses
        }
    val enabledPlatforms: List<String>
        get() = profile.activePlatforms.ifEmpty { DefaultPlatforms.ALL }
}

class GigViewModel(
    private val repository: GigRepository,
    private val themePreferences: ThemePreferences,
    private val currentUserId: String
) : ViewModel() {

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _liveShiftElapsedMillis = MutableStateFlow(0L)
    val liveShiftElapsedMillis: StateFlow<Long> = _liveShiftElapsedMillis.asStateFlow()

    private val _selectedTimeframe = MutableStateFlow(ReportTimeframe.WEEKLY)
    val selectedTimeframe: StateFlow<ReportTimeframe> = _selectedTimeframe.asStateFlow()

    private val _selectedDateFilterMillis = MutableStateFlow<Long?>(null)
    val selectedDateFilterMillis: StateFlow<Long?> = _selectedDateFilterMillis.asStateFlow()

    val uiState: StateFlow<UiState<GigDashboardData>> = combine(
        combine(
            repository.observeProfile(currentUserId),
            repository.observeIncomes(currentUserId),
            repository.observeExpenses(currentUserId),
            repository.observePayouts(currentUserId)
        ) { profile, incomes, expenses, payouts -> Quad(profile, incomes, expenses, payouts) },
        combine(
            repository.observeShifts(currentUserId),
            repository.observeSavingsGoals(currentUserId),
            repository.observeBills(currentUserId),
            repository.observeLeaves(currentUserId),
            repository.observeReferrals(currentUserId)
        ) { shifts, goals, bills, leaves, referrals -> Quint(shifts, goals, bills, leaves, referrals) }
    ) { left, right ->
        val profile = left.first ?: UserProfile(userId = currentUserId)
        val incomes = left.second
        val expenses = left.third
        val payouts = left.fourth
        val shifts = right.first
        val goals = right.second
        val bills = right.third
        val leaves = right.fourth
        val referrals = right.fifth
        val metrics = computeMetrics(profile, incomes, expenses, payouts, shifts, goals, bills, leaves, referrals)
        GigDashboardData(
            profile = profile,
            incomes = incomes,
            expenses = expenses,
            payouts = payouts,
            shifts = shifts,
            savingsGoals = goals,
            bills = bills,
            leaves = leaves,
            referrals = referrals,
            metrics = metrics
        )
    }
        .flowOn(Dispatchers.Default)
        .map<GigDashboardData, UiState<GigDashboardData>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing GigLedger streams", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to sync your data"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            val defaultDark = themePreferences.darkModeFlow.first()
            val defaultLang = themePreferences.languageCodeFlow.first()
            repository.ensureProfileExists(defaultDark, defaultLang)
        }
        viewModelScope.launch {
            uiState.collect { state ->
                if (state is UiState.Success) {
                    val startMs = state.data.profile.activeShiftStartMillis
                    if (startMs != null && startMs > 0L) {
                        _liveShiftElapsedMillis.value = (System.currentTimeMillis() - startMs).coerceAtLeast(0L)
                    } else {
                        _liveShiftElapsedMillis.value = 0L
                    }
                    themePreferences.setCachedVehicleType(state.data.vehicleType)
                    val profLang = state.data.profile.languageCode.takeIf { it.isNotBlank() }
                    if (profLang != null) {
                        themePreferences.setLanguageCode(profLang)
                    }
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = (uiState.value as? UiState.Success)?.data?.profile?.activeShiftStartMillis
                if (current != null && current > 0L) {
                    _liveShiftElapsedMillis.value = (System.currentTimeMillis() - current).coerceAtLeast(0L)
                }
            }
        }
    }

    fun setReportTimeframe(timeframe: ReportTimeframe) {
        _selectedTimeframe.value = timeframe
    }

    fun setSelectedDateFilter(dateMillis: Long?) {
        _selectedDateFilterMillis.value = dateMillis
    }

    fun updateLanguage(languageCode: String) {
        viewModelScope.launch {
            themePreferences.setLanguageCode(languageCode)
            repository.updateProfile(languageCode = languageCode)
        }
    }

    fun completeOnboarding(
        languageCode: String,
        displayName: String,
        mobileNumber: String,
        city: String,
        photoUri: String?,
        platforms: List<String>,
        vehicleType: VehicleType,
        vehicleName: String,
        odometerKm: Double,
        petrolPricePerLitre: Double?,
        petrolLitres: Double?,
        totalPetrolCost: Double?,
        evChargingCost: Double?,
        referredByCode: String?,
        savedMsg: String
    ) {
        viewModelScope.launch {
            themePreferences.setLanguageCode(languageCode)
            themePreferences.setCachedVehicleType(vehicleType)
            val res = repository.updateProfile(
                displayName = displayName.ifBlank { "Delivery Partner" },
                mobileNumber = mobileNumber,
                city = city,
                photoUri = photoUri,
                vehicleType = vehicleType,
                vehicleName = vehicleName,
                odometerKm = odometerKm,
                activePlatforms = platforms.ifEmpty { DefaultPlatforms.ALL },
                languageCode = languageCode,
                referredByCode = referredByCode,
                onboardingCompleted = true
            )
            if (res.isSuccess) {
                if (vehicleType == VehicleType.PETROL) {
                    val computedTotal = totalPetrolCost ?: ((petrolPricePerLitre ?: 0.0) * (petrolLitres ?: 0.0))
                    if (computedTotal > 0.0) {
                        repository.saveExpense(
                            ExpenseEntry(
                                category = ExpenseCategory.PETROL.name,
                                amount = computedTotal,
                                petrolPricePerLitre = petrolPricePerLitre?.takeIf { it > 0.0 },
                                petrolLitres = petrolLitres?.takeIf { it > 0.0 },
                                paid = true,
                                dateMillis = System.currentTimeMillis(),
                                notes = "Initial petrol entry"
                            )
                        )
                    }
                } else if (vehicleType == VehicleType.EV && evChargingCost != null && evChargingCost > 0.0) {
                    repository.saveExpense(
                        ExpenseEntry(
                            category = ExpenseCategory.CHARGING.name,
                            amount = evChargingCost,
                            paid = true,
                            dateMillis = System.currentTimeMillis(),
                            notes = "Initial battery charging"
                        )
                    )
                }
            }
            emitResultMessage(res, savedMsg)
        }
    }

    fun selectVehicleType(vehicleType: VehicleType, vehicleName: String = "", odometerKm: Double = 0.0, savedMsg: String = "") {
        viewModelScope.launch {
            themePreferences.setCachedVehicleType(vehicleType)
            val result = repository.updateProfile(
                vehicleType = vehicleType,
                vehicleName = vehicleName.ifBlank { null },
                odometerKm = if (odometerKm > 0.0) odometerKm else null
            )
            emitResultMessage(result, savedMsg.ifBlank { vehicleType.label })
        }
    }

    fun updateProfileDetails(
        displayName: String,
        mobileNumber: String,
        city: String,
        photoUri: String? = null,
        clearPhoto: Boolean = false,
        vehicleName: String,
        odometerKm: Double,
        savedMsg: String
    ) {
        viewModelScope.launch {
            val res = repository.updateProfile(
                displayName = displayName,
                mobileNumber = mobileNumber,
                city = city,
                photoUri = photoUri,
                clearPhotoUri = clearPhoto,
                vehicleName = vehicleName,
                odometerKm = odometerKm
            )
            emitResultMessage(res, savedMsg)
        }
    }

    fun updateCustomDailyHoursGoal(hours: Double, savedMsg: String) {
        viewModelScope.launch {
            val res = repository.updateProfile(customDailyHoursGoal = hours)
            emitResultMessage(res, savedMsg)
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            themePreferences.setDarkMode(enabled)
            repository.updateProfile(darkMode = enabled)
        }
    }

    fun togglePlatformEnabled(platform: String, currentlyEnabled: Boolean) {
        val current = (uiState.value as? UiState.Success)?.data?.enabledPlatforms ?: DefaultPlatforms.ALL
        val updated = if (currentlyEnabled) {
            if (current.size <= 1) {
                return
            }
            current.filterNot { it == platform }
        } else {
            (current + platform).distinct()
        }
        viewModelScope.launch {
            repository.updateProfile(activePlatforms = updated)
        }
    }

    fun addCustomPlatform(name: String, savedMsg: String) {
        val trimmed = name.trim().take(40)
        if (trimmed.isEmpty()) return
        val current = (uiState.value as? UiState.Success)?.data?.enabledPlatforms ?: DefaultPlatforms.ALL
        if (current.any { it.equals(trimmed, ignoreCase = true) }) return
        viewModelScope.launch {
            val res = repository.updateProfile(activePlatforms = (current + trimmed).take(15))
            emitResultMessage(res, savedMsg)
        }
    }

    fun startLiveShift() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.setActiveShiftStart(now)
        }
    }

    fun endLiveShift(distanceKm: Double, platform: String, notes: String, savedMsg: String) {
        val startMs = (uiState.value as? UiState.Success)?.data?.profile?.activeShiftStartMillis ?: return
        val endMs = System.currentTimeMillis()
        val durationMinutes = ((endMs - startMs) / 60_000L).coerceIn(1L, 1440L)
        viewModelScope.launch {
            val shiftRes = repository.saveShift(
                WorkShift(
                    startTimeMillis = startMs,
                    endTimeMillis = endMs,
                    durationMinutes = durationMinutes,
                    distanceKm = distanceKm,
                    platform = platform,
                    notes = notes
                )
            )
            if (shiftRes.isSuccess) {
                repository.setActiveShiftStart(null)
                _snackbarEvents.tryEmit(savedMsg)
            } else {
                _snackbarEvents.tryEmit(shiftRes.exceptionOrNull()?.localizedMessage ?: "Error")
            }
        }
    }

    fun saveIncome(entry: IncomeEntry, savedMsg: String) {
        viewModelScope.launch {
            val res = repository.saveIncome(entry)
            emitResultMessage(res, savedMsg)
        }
    }

    fun saveExpense(entry: ExpenseEntry, savedMsg: String) {
        val vehicleType = (uiState.value as? UiState.Success)?.data?.vehicleType ?: VehicleType.NONE
        if ((vehicleType == VehicleType.EV || vehicleType == VehicleType.OTHER) &&
            entry.categoryEnum() == ExpenseCategory.PETROL
        ) {
            return
        }
        viewModelScope.launch {
            val res = repository.saveExpense(entry)
            emitResultMessage(res, savedMsg)
        }
    }

    fun savePayout(entry: PayoutEntry, savedMsg: String) {
        viewModelScope.launch {
            val res = repository.savePayout(entry)
            emitResultMessage(res, savedMsg)
        }
    }

    fun markPayoutReceived(entry: PayoutEntry, savedMsg: String) {
        viewModelScope.launch {
            val res = repository.savePayout(
                entry.copy(
                    status = PayoutStatus.RECEIVED.name,
                    receivedDateMillis = System.currentTimeMillis()
                )
            )
            emitResultMessage(res, savedMsg)
        }
    }

    fun saveShift(shift: WorkShift, savedMsg: String) {
        viewModelScope.launch {
            val res = repository.saveShift(shift)
            emitResultMessage(res, savedMsg)
        }
    }

    fun saveSavingsGoal(goal: SavingsGoal, savedMsg: String) {
        viewModelScope.launch {
            val res = repository.saveSavingsGoal(goal)
            emitResultMessage(res, savedMsg)
        }
    }

    fun contributeToGoal(goal: SavingsGoal, addedAmount: Double, savedMsg: String) {
        if (addedAmount <= 0.0) return
        viewModelScope.launch {
            val res = repository.saveSavingsGoal(
                goal.copy(savedAmount = goal.savedAmount + addedAmount)
            )
            emitResultMessage(res, savedMsg)
        }
    }

    fun saveBill(bill: EmiBill, savedMsg: String) {
        viewModelScope.launch {
            val res = repository.saveBill(bill)
            emitResultMessage(res, savedMsg)
        }
    }

    fun toggleBillPaid(bill: EmiBill, savedMsg: String) {
        viewModelScope.launch {
            val nowPaid = !bill.paid
            val res = repository.saveBill(
                bill.copy(
                    paid = nowPaid,
                    paidDateMillis = if (nowPaid) System.currentTimeMillis() else null
                )
            )
            emitResultMessage(res, savedMsg)
        }
    }

    fun saveLeave(entry: LeaveEntry, savedMsg: String) {
        viewModelScope.launch {
            val res = repository.saveLeave(entry)
            emitResultMessage(res, savedMsg)
        }
    }

    fun saveReferral(entry: ReferralEntry, savedMsg: String) {
        viewModelScope.launch {
            val res = repository.saveReferral(entry)
            emitResultMessage(res, savedMsg)
        }
    }

    fun applyReferralCode(code: String, savedMsg: String) {
        if (code.isBlank()) return
        viewModelScope.launch {
            val res = repository.updateProfile(referredByCode = code)
            emitResultMessage(res, savedMsg)
        }
    }

    fun deleteRecord(collectionName: String, documentId: String, deletedMsg: String) {
        viewModelScope.launch {
            val res = repository.deleteRecord(collectionName, documentId)
            emitResultMessage(res, deletedMsg)
        }
    }

    fun resetAccountData(resetDoneMsg: String) {
        val current = (uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.resetAllUserData(
                keepLanguageCode = current.profile.languageCode.ifBlank { "en" },
                keepDarkMode = current.profile.darkMode
            )
            emitResultMessage(res, resetDoneMsg)
        }
    }

    suspend fun buildBackupJsonBytes(): ByteArray? = withContext(Dispatchers.Default) {
        val data = (uiState.value as? UiState.Success)?.data ?: return@withContext null
        ExportManager.buildBackupJson(
            profile = data.profile,
            incomes = data.incomes,
            expenses = data.expenses,
            payouts = data.payouts,
            shifts = data.shifts,
            goals = data.savingsGoals,
            bills = data.bills,
            leaves = data.leaves,
            referrals = data.referrals
        ).toByteArray(Charsets.UTF_8)
    }

    suspend fun buildExcelCsvBytes(): ByteArray? = withContext(Dispatchers.Default) {
        val data = (uiState.value as? UiState.Success)?.data ?: return@withContext null
        ExportManager.buildExcelCsv(
            profile = data.profile,
            metrics = data.metrics,
            incomes = data.incomes,
            expenses = data.expenses,
            payouts = data.payouts,
            shifts = data.shifts,
            bills = data.bills
        ).toByteArray(Charsets.UTF_8)
    }

    suspend fun buildPdfBytes(): ByteArray? = withContext(Dispatchers.Default) {
        val data = (uiState.value as? UiState.Success)?.data ?: return@withContext null
        ExportManager.generatePdfReportBytes(
            profile = data.profile,
            metrics = data.metrics,
            incomes = data.incomes,
            expenses = data.expenses,
            payouts = data.payouts
        )
    }

    fun restoreFromBackup(jsonString: String, savedMsg: String) {
        viewModelScope.launch {
            val res = repository.restoreFromBackupJson(jsonString)
            if (res.isSuccess) {
                _snackbarEvents.tryEmit("$savedMsg (${res.getOrDefault(0)})")
            } else {
                _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Restore failed")
            }
        }
    }

    fun notifyMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    private fun emitResultMessage(res: Result<Unit>, successMsg: String) {
        if (res.isSuccess) {
            _snackbarEvents.tryEmit(successMsg)
        } else {
            _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Error")
        }
    }

    private fun computeMetrics(
        profile: UserProfile,
        incomes: List<IncomeEntry>,
        expenses: List<ExpenseEntry>,
        payouts: List<PayoutEntry>,
        shifts: List<WorkShift>,
        goals: List<SavingsGoal>,
        bills: List<EmiBill>,
        leaves: List<LeaveEntry>,
        referrals: List<ReferralEntry>
    ): DashboardMetrics {
        val vehicleType = profile.vehicleEnum()
        val visibleExpenses = if (vehicleType == VehicleType.EV || vehicleType == VehicleType.OTHER) {
            expenses.filter { it.categoryEnum() != ExpenseCategory.PETROL }
        } else {
            expenses
        }

        val totalIncome = incomes.sumOf { it.totalAmount }
        val totalExpenses = visibleExpenses.sumOf { it.amount }
        val netProfit = totalIncome - totalExpenses

        val todayIncomes = incomes.filter { isToday(it.dateMillis) }
        val todayExpenseList = visibleExpenses.filter { isToday(it.dateMillis) }
        val todayShifts = shifts.filter { isToday(it.startTimeMillis) }

        val todayEarnings = todayIncomes.sumOf { it.totalAmount }
        val todayExpenses = todayExpenseList.sumOf { it.amount }
        val todayNetProfit = todayEarnings - todayExpenses
        val todayOrders = todayIncomes.sumOf { it.ordersCount }
        val todayKm = (todayIncomes.sumOf { it.distanceKm } + todayShifts.sumOf { it.distanceKm })

        val totalMinutes = shifts.sumOf { it.durationMinutes }
        val totalWorkingHours = totalMinutes / 60.0
        val todayWorkingHours = todayShifts.sumOf { it.durationMinutes } / 60.0

        val incomeKm = incomes.sumOf { it.distanceKm }
        val shiftKm = shifts.sumOf { it.distanceKm }
        val petrolTripKm = if (vehicleType == VehicleType.PETROL) {
            expenses.filter { it.categoryEnum() == ExpenseCategory.PETROL }.sumOf { it.tripKm ?: 0.0 }
        } else 0.0
        val totalKm = maxOf(incomeKm + shiftKm, petrolTripKm)

        val perHourEarnings = if (totalWorkingHours > 0.0) totalIncome / totalWorkingHours else 0.0
        val perHourNetProfit = if (totalWorkingHours > 0.0) netProfit / totalWorkingHours else 0.0
        val earningsPerKm = if (totalKm > 0.0) totalIncome / totalKm else 0.0

        val petrolExpenses = if (vehicleType == VehicleType.PETROL) {
            expenses.filter { it.categoryEnum() == ExpenseCategory.PETROL }
        } else emptyList()
        val totalPetrolCost = petrolExpenses.sumOf { it.amount }
        val totalPetrolLitres = petrolExpenses.sumOf { it.petrolLitres ?: 0.0 }
        val totalChargingCost = visibleExpenses.filter { it.categoryEnum() == ExpenseCategory.CHARGING }.sumOf { it.amount }
        val petrolCostPerKm = if (totalKm > 0.0) totalPetrolCost / totalKm else 0.0
        val mileageKmSource = if (petrolTripKm > 0.0) petrolTripKm else totalKm
        val bikeMileageKmPerL = if (totalPetrolLitres > 0.0 && mileageKmSource > 0.0) {
            mileageKmSource / totalPetrolLitres
        } else 0.0

        val totalPayout = payouts.sumOf { it.amount }
        val totalDeductions = payouts.sumOf { it.totalDeductionsAndPenalties() }
        val pendingPayout = payouts.filter { it.statusEnum() == PayoutStatus.PENDING }.sumOf { it.amount }
        val receivedPayout = payouts.filter { it.statusEnum() == PayoutStatus.RECEIVED }.sumOf { it.amount }
        val expensesPaid = visibleExpenses.filter { it.paid }.sumOf { it.amount } +
            bills.filter { it.paid }.sumOf { it.amount }
        val actualAvailableMoney = receivedPayout - expensesPaid

        val dailySavings = todayNetProfit
        val weeklySavings = incomes.filter { isWithinLastDays(it.dateMillis, 7) }.sumOf { it.totalAmount } -
            visibleExpenses.filter { isWithinLastDays(it.dateMillis, 7) }.sumOf { it.amount }
        val monthlySavings = incomes.filter { isSameMonth(it.dateMillis) }.sumOf { it.totalAmount } -
            visibleExpenses.filter { isSameMonth(it.dateMillis) }.sumOf { it.amount }

        val totalGoalSaved = goals.sumOf { it.savedAmount }
        val totalGoalTarget = goals.sumOf { it.targetAmount }
        val pendingBillsTotal = bills.filter { !it.paid }.sumOf { it.amount }
        val paidBillsTotal = bills.filter { it.paid }.sumOf { it.amount }

        val allPlatformNames = (incomes.map { it.platform } + payouts.map { it.platform }).distinct()
        val platformBreakdown = allPlatformNames.map { platform ->
            val pIncomes = incomes.filter { it.platform.equals(platform, ignoreCase = true) }
            val pPayouts = payouts.filter { it.platform.equals(platform, ignoreCase = true) }
            PlatformBreakdown(
                platform = platform,
                totalIncome = pIncomes.sumOf { it.totalAmount },
                orders = pIncomes.sumOf { it.ordersCount },
                distanceKm = pIncomes.sumOf { it.distanceKm },
                pendingPayout = pPayouts.filter { it.statusEnum() == PayoutStatus.PENDING }.sumOf { it.amount },
                receivedPayout = pPayouts.filter { it.statusEnum() == PayoutStatus.RECEIVED }.sumOf { it.amount }
            )
        }.sortedByDescending { it.totalIncome }

        return DashboardMetrics(
            totalIncome = totalIncome,
            totalExpenses = totalExpenses,
            netProfit = netProfit,
            todayEarnings = todayEarnings,
            todayExpenses = todayExpenses,
            todayNetProfit = todayNetProfit,
            todayOrders = todayOrders,
            todayKm = todayKm,
            todayWorkingHours = todayWorkingHours,
            totalWorkingHours = totalWorkingHours,
            customDailyHoursGoal = profile.customDailyHoursGoal.takeIf { it > 0.0 } ?: 8.0,
            totalKm = totalKm,
            perHourEarnings = perHourEarnings,
            perHourNetProfit = perHourNetProfit,
            earningsPerKm = earningsPerKm,
            totalPetrolCost = totalPetrolCost,
            totalPetrolLitres = totalPetrolLitres,
            totalChargingCost = totalChargingCost,
            petrolCostPerKm = petrolCostPerKm,
            bikeMileageKmPerL = bikeMileageKmPerL,
            totalPayout = totalPayout,
            totalDeductions = totalDeductions,
            pendingPayout = pendingPayout,
            receivedPayout = receivedPayout,
            expensesPaid = expensesPaid,
            actualAvailableMoney = actualAvailableMoney,
            dailySavings = dailySavings,
            weeklySavings = weeklySavings,
            monthlySavings = monthlySavings,
            totalGoalSaved = totalGoalSaved,
            totalGoalTarget = totalGoalTarget,
            pendingBillsTotal = pendingBillsTotal,
            paidBillsTotal = paidBillsTotal,
            leavesCount = leaves.size,
            totalReferrals = referrals.size,
            referralEarnings = referrals.sumOf { it.rewardAmount },
            platformBreakdown = platformBreakdown
        )
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
    private data class Quint<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)

    private companion object {
        const val TAG = "GigViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
