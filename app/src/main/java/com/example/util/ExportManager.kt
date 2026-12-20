package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.DashboardMetrics
import com.example.data.model.EmiBill
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntry
import com.example.data.model.IncomeEntry
import com.example.data.model.LeaveEntry
import com.example.data.model.PayoutEntry
import com.example.data.model.ReferralEntry
import com.example.data.model.SavingsGoal
import com.example.data.model.UserProfile
import com.example.data.model.VehicleType
import com.example.data.model.WorkShift
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object ExportManager {

    fun buildBackupJson(
        profile: UserProfile?,
        incomes: List<IncomeEntry>,
        expenses: List<ExpenseEntry>,
        payouts: List<PayoutEntry>,
        shifts: List<WorkShift>,
        goals: List<SavingsGoal>,
        bills: List<EmiBill>,
        leaves: List<LeaveEntry> = emptyList(),
        referrals: List<ReferralEntry> = emptyList()
    ): String {
        val root = JSONObject()
        root.put("version", 2)
        root.put("exportedAtMillis", System.currentTimeMillis())

        profile?.let { p ->
            root.put("profile", JSONObject().apply {
                put("displayName", p.displayName)
                put("mobileNumber", p.mobileNumber)
                put("city", p.city)
                put("languageCode", p.languageCode)
                put("uniqueRiderId", p.uniqueRiderId)
                put("referralCode", p.referralCode)
                put("customDailyHoursGoal", p.customDailyHoursGoal)
                put("vehicleType", p.vehicleType)
                put("vehicleName", p.vehicleName)
                put("odometerKm", p.odometerKm)
                put("darkMode", p.darkMode)
            })
        }

        root.put("incomes", JSONArray().apply {
            incomes.forEach { i ->
                put(JSONObject().apply {
                    put("platform", i.platform)
                    put("baseAmount", i.baseAmount)
                    put("incentiveAmount", i.incentiveAmount)
                    put("tipAmount", i.tipAmount)
                    put("bonusAmount", i.bonusAmount)
                    put("totalAmount", i.totalAmount)
                    put("distanceKm", i.distanceKm)
                    put("ordersCount", i.ordersCount)
                    put("dateMillis", i.dateMillis)
                    put("notes", i.notes)
                })
            }
        })

        root.put("expenses", JSONArray().apply {
            expenses.forEach { e ->
                put(JSONObject().apply {
                    put("category", e.category)
                    put("amount", e.amount)
                    e.petrolPricePerLitre?.let { put("petrolPricePerLitre", it) }
                    e.petrolLitres?.let { put("petrolLitres", it) }
                    e.tripKm?.let { put("tripKm", it) }
                    put("paid", e.paid)
                    put("dateMillis", e.dateMillis)
                    put("notes", e.notes)
                })
            }
        })

        root.put("payouts", JSONArray().apply {
            payouts.forEach { p ->
                put(JSONObject().apply {
                    put("platform", p.platform)
                    put("amount", p.amount)
                    p.grossAmount?.let { put("grossAmount", it) }
                    p.deductionAmount?.let { put("deductionAmount", it) }
                    p.penaltyAmount?.let { put("penaltyAmount", it) }
                    p.adjustmentAmount?.let { put("adjustmentAmount", it) }
                    put("deductionReason", p.deductionReason)
                    put("status", p.status)
                    put("expectedDateMillis", p.expectedDateMillis)
                    p.receivedDateMillis?.let { put("receivedDateMillis", it) }
                    put("referenceNote", p.referenceNote)
                })
            }
        })

        root.put("shifts", JSONArray().apply {
            shifts.forEach { s ->
                put(JSONObject().apply {
                    put("startTimeMillis", s.startTimeMillis)
                    put("endTimeMillis", s.endTimeMillis)
                    put("durationMinutes", s.durationMinutes)
                    put("distanceKm", s.distanceKm)
                    put("platform", s.platform)
                    put("notes", s.notes)
                })
            }
        })

        root.put("savingsGoals", JSONArray().apply {
            goals.forEach { g ->
                put(JSONObject().apply {
                    put("title", g.title)
                    put("targetAmount", g.targetAmount)
                    put("savedAmount", g.savedAmount)
                    g.targetDateMillis?.let { put("targetDateMillis", it) }
                    put("category", g.category)
                })
            }
        })

        root.put("bills", JSONArray().apply {
            bills.forEach { b ->
                put(JSONObject().apply {
                    put("title", b.title)
                    put("category", b.category)
                    put("amount", b.amount)
                    put("dueDayOfMonth", b.dueDayOfMonth)
                    put("dueDateMillis", b.dueDateMillis)
                    put("paid", b.paid)
                    b.paidDateMillis?.let { put("paidDateMillis", it) }
                    put("notes", b.notes)
                })
            }
        })

        root.put("leaves", JSONArray().apply {
            leaves.forEach { l ->
                put(JSONObject().apply {
                    put("dateMillis", l.dateMillis)
                    put("leaveType", l.leaveType)
                    put("reason", l.reason)
                })
            }
        })

        root.put("referrals", JSONArray().apply {
            referrals.forEach { r ->
                put(JSONObject().apply {
                    put("inviteeName", r.inviteeName)
                    put("inviteePhone", r.inviteePhone)
                    put("referralCodeUsed", r.referralCodeUsed)
                    put("status", r.status)
                    put("rewardAmount", r.rewardAmount)
                    put("invitedAtMillis", r.invitedAtMillis)
                })
            }
        })

        return root.toString(2)
    }

    fun buildExcelCsv(
        profile: UserProfile?,
        metrics: DashboardMetrics,
        incomes: List<IncomeEntry>,
        expenses: List<ExpenseEntry>,
        payouts: List<PayoutEntry>,
        shifts: List<WorkShift>,
        bills: List<EmiBill>
    ): String {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        val vehicleType = profile?.vehicleEnum() ?: VehicleType.NONE
        val visibleExpenses = if (vehicleType == VehicleType.EV || vehicleType == VehicleType.OTHER) {
            expenses.filter { it.categoryEnum() != ExpenseCategory.PETROL }
        } else expenses

        sb.appendLine("DELIVERY PARTNER EXPENSES TRACKER REPORT")
        sb.appendLine("Rider,${csvEsc(profile?.displayName ?: "Delivery Partner")}")
        sb.appendLine("Rider ID,${csvEsc(profile?.uniqueRiderId ?: "-")}")
        sb.appendLine("Vehicle Type,${csvEsc(vehicleType.label)}")
        sb.appendLine("Generated On,${csvEsc(formatDateTime(System.currentTimeMillis()))}")
        sb.appendLine()
        sb.appendLine("FINANCIAL SUMMARY,Amount (INR)")
        sb.appendLine("Total Income,${metrics.totalIncome}")
        sb.appendLine("Total Expenses,${metrics.totalExpenses}")
        sb.appendLine("Net Profit,${metrics.netProfit}")
        sb.appendLine("Today's Earnings,${metrics.todayEarnings}")
        sb.appendLine("Total Working Hours,${String.format(Locale.US, "%.2f", metrics.totalWorkingHours)}")
        sb.appendLine("Per Hour Earnings,${String.format(Locale.US, "%.2f", metrics.perHourEarnings)}")
        sb.appendLine("Per Hour Net Profit,${String.format(Locale.US, "%.2f", metrics.perHourNetProfit)}")
        sb.appendLine("Total Distance (KM),${String.format(Locale.US, "%.2f", metrics.totalKm)}")
        sb.appendLine("Earnings Per KM,${String.format(Locale.US, "%.2f", metrics.earningsPerKm)}")
        if (vehicleType == VehicleType.PETROL) {
            sb.appendLine("Total Petrol Cost,${metrics.totalPetrolCost}")
            sb.appendLine("Petrol Cost Per KM,${String.format(Locale.US, "%.2f", metrics.petrolCostPerKm)}")
            sb.appendLine("Bike Mileage (KM/L),${String.format(Locale.US, "%.2f", metrics.bikeMileageKmPerL)}")
        }
        sb.appendLine("Received Payout,${metrics.receivedPayout}")
        sb.appendLine("Pending Payout,${metrics.pendingPayout}")
        sb.appendLine("Total Payout Deductions,${metrics.totalDeductions}")
        sb.appendLine("Actual Available Money,${metrics.actualAvailableMoney}")
        sb.appendLine()

        sb.appendLine("INCOME RECORDS")
        sb.appendLine("Date,Platform,Base,Incentives,Tips,Bonuses,Total,Distance KM,Orders,Notes")
        incomes.forEach { i ->
            sb.appendLine(
                "${csvEsc(formatDate(i.dateMillis))},${csvEsc(i.platform)},${i.baseAmount},${i.incentiveAmount},${i.tipAmount},${i.bonusAmount},${i.totalAmount},${i.distanceKm},${i.ordersCount},${csvEsc(i.notes)}"
            )
        }
        sb.appendLine()

        sb.appendLine("EXPENSE RECORDS")
        sb.appendLine("Date,Category,Amount,Paid,Notes")
        visibleExpenses.forEach { e ->
            sb.appendLine(
                "${csvEsc(formatDate(e.dateMillis))},${csvEsc(e.categoryEnum().label)},${e.amount},${if (e.paid) "Yes" else "No"},${csvEsc(e.notes)}"
            )
        }
        sb.appendLine()

        sb.appendLine("PAYOUT RECORDS")
        sb.appendLine("Platform,Gross,Deductions,Penalties,Adjustments,Net Amount,Status,Expected Date,Received Date,Reference")
        payouts.forEach { p ->
            sb.appendLine(
                "${csvEsc(p.platform)},${p.effectiveGross()},${p.deductionAmount ?: 0.0},${p.penaltyAmount ?: 0.0},${p.adjustmentAmount ?: 0.0},${p.amount},${p.status},${csvEsc(formatDate(p.expectedDateMillis))},${csvEsc(p.receivedDateMillis?.let { formatDate(it) } ?: "-")},${csvEsc(p.referenceNote)}"
            )
        }
        sb.appendLine()

        sb.appendLine("WORKING HOURS")
        sb.appendLine("Date,Platform,Duration (Minutes),Distance KM,Notes")
        shifts.forEach { s ->
            sb.appendLine(
                "${csvEsc(formatDateTime(s.startTimeMillis))},${csvEsc(s.platform)},${s.durationMinutes},${s.distanceKm},${csvEsc(s.notes)}"
            )
        }
        sb.appendLine()

        sb.appendLine("EMI & BILLS")
        sb.appendLine("Title,Category,Amount,Due Day,Paid,Notes")
        bills.forEach { b ->
            sb.appendLine(
                "${csvEsc(b.title)},${csvEsc(b.categoryEnum().label)},${b.amount},${b.dueDayOfMonth},${if (b.paid) "Paid" else "Pending"},${csvEsc(b.notes)}"
            )
        }
        return sb.toString()
    }

    fun generatePdfReportBytes(
        profile: UserProfile?,
        metrics: DashboardMetrics,
        incomes: List<IncomeEntry>,
        expenses: List<ExpenseEntry>,
        payouts: List<PayoutEntry>
    ): ByteArray {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.parseColor("#0D1B2A")
            textSize = 20f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.parseColor("#008F63")
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 11f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = Color.parseColor("#64748B")
            textSize = 10f
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        var y = 48f
        fun ensureSpace(needed: Float = 24f) {
            if (y + needed > pageHeight - 40f) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
        }

        val vehicleType = profile?.vehicleEnum() ?: VehicleType.NONE
        canvas.drawText("Delivery Partner Expenses Tracker — Financial Report", 40f, y, titlePaint)
        y += 20f
        canvas.drawText(
            "Rider: ${profile?.displayName ?: "Partner"} (${profile?.uniqueRiderId ?: "-"})  |  Vehicle: ${vehicleType.label}  |  ${formatDateTime(System.currentTimeMillis())}",
            40f, y, mutedPaint
        )
        y += 14f
        canvas.drawLine(40f, y, pageWidth - 40f, y, linePaint)
        y += 24f

        canvas.drawText("1. Executive Summary", 40f, y, sectionPaint)
        y += 18f
        val summaryLines = buildList {
            add("Total Income: ${formatInrExact(metrics.totalIncome)}    |    Total Expenses: ${formatInrExact(metrics.totalExpenses)}")
            add("Net Profit: ${formatInrExact(metrics.netProfit)}    |    Today's Earnings: ${formatInrExact(metrics.todayEarnings)}")
            add("Working Hours: ${formatHours(metrics.totalWorkingHours)}    |    Per Hour Earnings: ${formatInrExact(metrics.perHourEarnings)}/hr")
            add("Total Distance: ${formatKm(metrics.totalKm)}    |    Earnings Per KM: ${formatInrExact(metrics.earningsPerKm)}/km")
            if (vehicleType == VehicleType.PETROL) {
                add("Petrol Cost: ${formatInrExact(metrics.totalPetrolCost)}    |    Fuel Cost/KM: ${formatInrExact(metrics.petrolCostPerKm)}/km    |    Mileage: ${String.format(Locale.US, "%.1f", metrics.bikeMileageKmPerL)} km/L")
            }
            add("Received Payout: ${formatInrExact(metrics.receivedPayout)}    |    Pending Payout: ${formatInrExact(metrics.pendingPayout)}    |    Deductions: ${formatInrExact(metrics.totalDeductions)}")
            add("Actual Available Money (Received - Paid Expenses): ${formatInrExact(metrics.actualAvailableMoney)}")
        }
        summaryLines.forEach { line ->
            ensureSpace()
            canvas.drawText(line, 40f, y, bodyPaint)
            y += 16f
        }

        y += 12f
        ensureSpace(40f)
        canvas.drawText("2. Platform Comparison", 40f, y, sectionPaint)
        y += 18f
        if (metrics.platformBreakdown.isEmpty()) {
            canvas.drawText("No platform earnings recorded yet.", 40f, y, mutedPaint)
            y += 16f
        } else {
            metrics.platformBreakdown.forEach { p ->
                ensureSpace()
                canvas.drawText(
                    "${p.platform}: ${formatInrExact(p.totalIncome)}  (${p.orders} orders, ${formatKm(p.distanceKm)})",
                    40f, y, bodyPaint
                )
                y += 16f
            }
        }

        y += 12f
        ensureSpace(40f)
        canvas.drawText("3. Recent Income Logs (${incomes.size} total)", 40f, y, sectionPaint)
        y += 18f
        incomes.take(20).forEach { i ->
            ensureSpace()
            canvas.drawText(
                "${formatShortDate(i.dateMillis)}  |  ${i.platform}  |  ${formatInrExact(i.totalAmount)}  (${i.ordersCount} orders, ${formatKm(i.distanceKm)})",
                40f, y, bodyPaint
            )
            y += 15f
        }

        val visibleExpenses = if (vehicleType == VehicleType.EV || vehicleType == VehicleType.OTHER) {
            expenses.filter { it.categoryEnum() != ExpenseCategory.PETROL }
        } else expenses
        y += 12f
        ensureSpace(40f)
        canvas.drawText("4. Recent Expense Logs (${visibleExpenses.size} total)", 40f, y, sectionPaint)
        y += 18f
        visibleExpenses.take(20).forEach { e ->
            ensureSpace()
            canvas.drawText(
                "${formatShortDate(e.dateMillis)}  |  ${e.categoryEnum().label}  |  ${formatInrExact(e.amount)}  |  ${if (e.paid) "Paid" else "Unpaid"}",
                40f, y, bodyPaint
            )
            y += 15f
        }

        y += 12f
        ensureSpace(40f)
        canvas.drawText("5. Payout History (${payouts.size} total)", 40f, y, sectionPaint)
        y += 18f
        payouts.take(15).forEach { p ->
            ensureSpace()
            canvas.drawText(
                "${p.platform}  |  Net: ${formatInrExact(p.amount)}  |  ${p.status}  |  Due: ${formatShortDate(p.expectedDateMillis)}",
                40f, y, bodyPaint
            )
            y += 15f
        }

        pdf.finishPage(page)
        val out = java.io.ByteArrayOutputStream()
        pdf.writeTo(out)
        pdf.close()
        return out.toByteArray()
    }

    fun shareFile(context: Context, fileName: String, mimeType: String, bytes: ByteArray) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { it.write(bytes) }
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share $fileName"))
    }

    private fun csvEsc(raw: String): String {
        val cleaned = raw.replace("\"", "\"\"")
        return "\"$cleaned\""
    }
}
