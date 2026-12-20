package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class VehicleType(val label: String) {
    NONE("Not Selected"),
    EV("EV (Electric Vehicle)"),
    PETROL("Petrol Vehicle"),
    OTHER("Other Vehicle");

    companion object {
        fun fromRaw(raw: String?): VehicleType =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class ExpenseCategory(val label: String) {
    PETROL("Petrol"),
    CHARGING("Battery Charging"),
    FOOD("Food"),
    WATER("Water"),
    MOBILE_RECHARGE("Mobile Recharge"),
    PARKING("Parking"),
    REPAIRS("Repairs"),
    OTHER("Other Expenses");

    companion object {
        fun fromRaw(raw: String?): ExpenseCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER

        fun forVehicle(vehicleType: VehicleType): List<ExpenseCategory> = when (vehicleType) {
            VehicleType.EV -> entries.filter { it != PETROL }
            VehicleType.PETROL -> entries.filter { it != CHARGING }
            VehicleType.OTHER -> entries.filter { it != PETROL }
            VehicleType.NONE -> entries.toList()
        }
    }
}

enum class PayoutStatus(val label: String) {
    PENDING("Pending"),
    RECEIVED("Received");

    companion object {
        fun fromRaw(raw: String?): PayoutStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class BillCategory(val label: String) {
    PHONE_EMI("Phone EMI"),
    BIKE_EMI("Bike EMI"),
    MOBILE_RECHARGE("Mobile Recharge"),
    OTHER_BILL("Other Bills");

    companion object {
        fun fromRaw(raw: String?): BillCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER_BILL
    }
}

enum class LeaveType(val label: String) {
    LEAVE("Personal Leave"),
    HOLIDAY("Holiday"),
    WEEKLY_OFF("Weekly Off"),
    MAINTENANCE("Vehicle Maintenance");

    companion object {
        fun fromRaw(raw: String?): LeaveType =
            entries.firstOrNull { it.name == raw } ?: LEAVE
    }
}

enum class ReferralStatus(val label: String) {
    INVITED("Invited"),
    JOINED("Joined"),
    REWARDED("Rewarded");

    companion object {
        fun fromRaw(raw: String?): ReferralStatus =
            entries.firstOrNull { it.name == raw } ?: INVITED
    }
}

enum class ReportTimeframe(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

object DefaultPlatforms {
    val ALL = listOf(
        "Blinkit",
        "Zomato",
        "Swiggy",
        "Zepto",
        "Instamart",
        "Rapido",
        "Other"
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Delivery Partner",
    val email: String = "",
    val mobileNumber: String = "",
    val city: String = "",
    val photoUri: String? = null,
    val languageCode: String = "en",
    val uniqueRiderId: String = "",
    val referralCode: String = "",
    val referredByCode: String? = null,
    val customDailyHoursGoal: Double = 8.0,
    val onboardingCompleted: Boolean = false,
    val vehicleType: String = VehicleType.NONE.name,
    val vehicleName: String = "",
    val odometerKm: Double = 0.0,
    val activePlatforms: List<String> = DefaultPlatforms.ALL,
    val darkMode: Boolean = true,
    val activeShiftStartMillis: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun vehicleEnum(): VehicleType = VehicleType.fromRaw(vehicleType)
}

@Keep
@IgnoreExtraProperties
data class IncomeEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val platform: String = "Blinkit",
    val baseAmount: Double = 0.0,
    val incentiveAmount: Double = 0.0,
    val tipAmount: Double = 0.0,
    val bonusAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val distanceKm: Double = 0.0,
    val ordersCount: Long = 0L,
    val dateMillis: Long = System.currentTimeMillis(),
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExpenseEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = ExpenseCategory.OTHER.name,
    val amount: Double = 0.0,
    val petrolPricePerLitre: Double? = null,
    val petrolLitres: Double? = null,
    val tripKm: Double? = null,
    val paid: Boolean = true,
    val dateMillis: Long = System.currentTimeMillis(),
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): ExpenseCategory = ExpenseCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class PayoutEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val platform: String = "Blinkit",
    val grossAmount: Double? = null,
    val deductionAmount: Double? = null,
    val penaltyAmount: Double? = null,
    val adjustmentAmount: Double? = null,
    val amount: Double = 0.0,
    val deductionReason: String = "",
    val status: String = PayoutStatus.PENDING.name,
    val expectedDateMillis: Long = System.currentTimeMillis(),
    val receivedDateMillis: Long? = null,
    val referenceNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): PayoutStatus = PayoutStatus.fromRaw(status)
    fun effectiveGross(): Double = grossAmount ?: amount
    fun totalDeductionsAndPenalties(): Double = (deductionAmount ?: 0.0) + (penaltyAmount ?: 0.0)
}

@Keep
@IgnoreExtraProperties
data class WorkShift(
    @DocumentId val id: String = "",
    val userId: String = "",
    val startTimeMillis: Long = System.currentTimeMillis(),
    val endTimeMillis: Long = System.currentTimeMillis(),
    val durationMinutes: Long = 60L,
    val distanceKm: Double = 0.0,
    val platform: String = "Blinkit",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavingsGoal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val targetAmount: Double = 0.0,
    val savedAmount: Double = 0.0,
    val targetDateMillis: Long? = null,
    val category: String = "General",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EmiBill(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = BillCategory.OTHER_BILL.name,
    val amount: Double = 0.0,
    val dueDayOfMonth: Long = 5L,
    val dueDateMillis: Long = System.currentTimeMillis(),
    val paid: Boolean = false,
    val paidDateMillis: Long? = null,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): BillCategory = BillCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class LeaveEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateMillis: Long = System.currentTimeMillis(),
    val leaveType: String = LeaveType.LEAVE.name,
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun leaveTypeEnum(): LeaveType = LeaveType.fromRaw(leaveType)
}

@Keep
@IgnoreExtraProperties
data class ReferralEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val inviteeName: String = "",
    val inviteePhone: String = "",
    val referralCodeUsed: String = "",
    val status: String = ReferralStatus.INVITED.name,
    val rewardAmount: Double = 0.0,
    val invitedAtMillis: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): ReferralStatus = ReferralStatus.fromRaw(status)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class PlatformBreakdown(
    val platform: String,
    val totalIncome: Double,
    val orders: Long,
    val distanceKm: Double,
    val pendingPayout: Double,
    val receivedPayout: Double
)

data class DashboardMetrics(
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val netProfit: Double = 0.0,
    val todayEarnings: Double = 0.0,
    val todayExpenses: Double = 0.0,
    val todayNetProfit: Double = 0.0,
    val todayOrders: Long = 0L,
    val todayKm: Double = 0.0,
    val todayWorkingHours: Double = 0.0,
    val totalWorkingHours: Double = 0.0,
    val customDailyHoursGoal: Double = 8.0,
    val totalKm: Double = 0.0,
    val perHourEarnings: Double = 0.0,
    val perHourNetProfit: Double = 0.0,
    val earningsPerKm: Double = 0.0,
    val totalPetrolCost: Double = 0.0,
    val totalPetrolLitres: Double = 0.0,
    val totalChargingCost: Double = 0.0,
    val petrolCostPerKm: Double = 0.0,
    val bikeMileageKmPerL: Double = 0.0,
    val totalPayout: Double = 0.0,
    val totalDeductions: Double = 0.0,
    val pendingPayout: Double = 0.0,
    val receivedPayout: Double = 0.0,
    val expensesPaid: Double = 0.0,
    val actualAvailableMoney: Double = 0.0,
    val dailySavings: Double = 0.0,
    val weeklySavings: Double = 0.0,
    val monthlySavings: Double = 0.0,
    val totalGoalSaved: Double = 0.0,
    val totalGoalTarget: Double = 0.0,
    val pendingBillsTotal: Double = 0.0,
    val paidBillsTotal: Double = 0.0,
    val leavesCount: Int = 0,
    val totalReferrals: Int = 0,
    val referralEarnings: Double = 0.0,
    val platformBreakdown: List<PlatformBreakdown> = emptyList()
)
