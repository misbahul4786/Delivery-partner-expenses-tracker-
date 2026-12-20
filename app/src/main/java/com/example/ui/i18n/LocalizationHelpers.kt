package com.example.ui.i18n

import com.example.data.model.BillCategory
import com.example.data.model.ExpenseCategory
import com.example.data.model.LeaveType
import com.example.data.model.PayoutStatus
import com.example.data.model.ReportTimeframe
import com.example.data.model.VehicleType

fun AppStrings.vehicleLabel(type: VehicleType): String = when (type) {
    VehicleType.NONE -> stepVehicle
    VehicleType.EV -> vehicleEv
    VehicleType.PETROL -> vehiclePetrol
    VehicleType.OTHER -> vehicleOther
}

fun AppStrings.expenseCategoryLabel(cat: ExpenseCategory): String = when (cat) {
    ExpenseCategory.PETROL -> catPetrol
    ExpenseCategory.CHARGING -> catCharging
    ExpenseCategory.FOOD -> catFood
    ExpenseCategory.WATER -> catWater
    ExpenseCategory.MOBILE_RECHARGE -> catMobileRecharge
    ExpenseCategory.PARKING -> catParking
    ExpenseCategory.REPAIRS -> catRepairs
    ExpenseCategory.OTHER -> catOther
}

fun AppStrings.payoutStatusLabel(status: PayoutStatus): String = when (status) {
    PayoutStatus.PENDING -> pendingLabel
    PayoutStatus.RECEIVED -> receivedPayout
}

fun AppStrings.billCategoryLabel(cat: BillCategory): String = when (cat) {
    BillCategory.PHONE_EMI -> phoneEmi
    BillCategory.BIKE_EMI -> bikeEmi
    BillCategory.MOBILE_RECHARGE -> mobileRecharge
    BillCategory.OTHER_BILL -> otherBills
}

fun AppStrings.leaveTypeLabel(type: LeaveType): String = when (type) {
    LeaveType.LEAVE -> leaveTypeLeave
    LeaveType.HOLIDAY -> leaveTypeHoliday
    LeaveType.WEEKLY_OFF -> leaveTypeWeeklyOff
    LeaveType.MAINTENANCE -> leaveTypeMaintenance
}

fun AppStrings.reportTimeframeLabel(tf: ReportTimeframe): String = when (tf) {
    ReportTimeframe.DAILY -> dailyReport
    ReportTimeframe.WEEKLY -> weeklyReport
    ReportTimeframe.MONTHLY -> monthlyReport
    ReportTimeframe.YEARLY -> yearlyReport
}
