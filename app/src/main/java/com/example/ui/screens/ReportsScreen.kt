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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ReportTimeframe
import com.example.ui.components.ChartBarDatum
import com.example.ui.components.DonutSlice
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveBarChart
import com.example.ui.components.PlatformDonutChart
import com.example.ui.components.PlatformPill
import com.example.ui.components.ScreenHeader
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.reportTimeframeLabel
import com.example.ui.theme.LocalGigExtraColors
import com.example.ui.theme.platformColor
import com.example.ui.viewmodel.GigDashboardData
import com.example.util.formatHours
import com.example.util.formatInr
import com.example.util.formatInrExact
import com.example.util.formatKm
import com.example.util.isSameMonth
import com.example.util.isSameYear
import com.example.util.isToday
import com.example.util.isWithinLastDays
import com.example.util.startOfDayMillis
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(
    data: GigDashboardData,
    selectedTimeframe: ReportTimeframe,
    onSelectTimeframe: (ReportTimeframe) -> Unit
) {
    val strings = LocalAppStrings.current
    val extra = LocalGigExtraColors.current
    val visibleExpenses = data.visibleExpenses

    val filteredIncomes = remember(data.incomes, selectedTimeframe) {
        data.incomes.filter { matchesPeriod(it.dateMillis, selectedTimeframe) }
    }
    val filteredExpenses = remember(visibleExpenses, selectedTimeframe) {
        visibleExpenses.filter { matchesPeriod(it.dateMillis, selectedTimeframe) }
    }
    val filteredShifts = remember(data.shifts, selectedTimeframe) {
        data.shifts.filter { matchesPeriod(it.startTimeMillis, selectedTimeframe) }
    }

    val incomeTotal = filteredIncomes.sumOf { it.totalAmount }
    val expenseTotal = filteredExpenses.sumOf { it.amount }
    val profitTotal = incomeTotal - expenseTotal
    val hoursTotal = filteredShifts.sumOf { it.durationMinutes } / 60.0
    val hourlyEarnings = if (hoursTotal > 0.0) incomeTotal / hoursTotal else 0.0
    val hourlyProfit = if (hoursTotal > 0.0) profitTotal / hoursTotal else 0.0

    val chartBars = remember(filteredIncomes, filteredExpenses, selectedTimeframe, extra) {
        buildChartBars(filteredIncomes, filteredExpenses, selectedTimeframe, extra.profit)
    }

    val platformList = remember(filteredIncomes) {
        filteredIncomes.groupBy { it.platform }
            .map { (plat, list) ->
                Triple(plat, list.sumOf { it.totalAmount }, list.sumOf { it.ordersCount })
            }
            .sortedByDescending { it.second }
    }

    val donutSlices = remember(platformList) {
        platformList.map { (plat, total, _) ->
            DonutSlice(label = plat, value = total, color = platformColor(plat))
        }
    }

    val tfLabel = strings.reportTimeframeLabel(selectedTimeframe)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenHeader(
                title = strings.navReports,
                subtitle = "${strings.incomeReport} • ${strings.expenseReport} • ${strings.profitReport}"
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportTimeframe.entries.forEach { tf ->
                    FilterChip(
                        selected = selectedTimeframe == tf,
                        onClick = { onSelectTimeframe(tf) },
                        label = { Text(strings.reportTimeframeLabel(tf)) }
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReportMetricCard(strings.incomeReport, formatInr(incomeTotal), "${filteredIncomes.size}", extra.profit, Modifier.weight(1f))
                    ReportMetricCard(strings.expenseReport, formatInr(expenseTotal), "${filteredExpenses.size}", extra.expense, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReportMetricCard(strings.profitReport, formatInr(profitTotal), tfLabel, if (profitTotal >= 0) extra.profit else extra.expense, Modifier.weight(1f))
                    ReportMetricCard(strings.hourlyReport, "${formatInr(hourlyEarnings)}/hr", "${formatInr(hourlyProfit)}/hr • ${formatHours(hoursTotal)}", extra.accentCyan, Modifier.weight(1f))
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${strings.navIncome} / ${strings.navExpenses} ($tfLabel)",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (chartBars.all { it.primaryValue == 0.0 && it.secondaryValue == 0.0 }) {
                    Text(
                        text = strings.noRecordsSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    InteractiveBarChart(
                        data = chartBars,
                        primaryLabel = strings.navIncome,
                        secondaryLabel = strings.navExpenses,
                        secondaryColor = extra.expense
                    )
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(strings.platformComparison, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                if (donutSlices.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Assessment,
                        title = strings.noRecordsTitle,
                        message = strings.noRecordsSubtitle
                    )
                } else {
                    PlatformDonutChart(
                        slices = donutSlices,
                        centerTitle = tfLabel,
                        centerValue = formatInr(incomeTotal)
                    )
                }
            }
        }

        items(platformList) { (platform, total, orders) ->
            val platKm = filteredIncomes.filter { it.platform == platform }.sumOf { it.distanceKm }
            val perKm = if (platKm > 0.0) total / platKm else 0.0
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PlatformPill(platform = platform)
                        Text(
                            text = "$orders ${strings.ordersLabel} • ${formatKm(platKm)} • ${formatInrExact(perKm)}/km",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatInrExact(total),
                        style = MaterialTheme.typography.titleLarge,
                        color = extra.profit,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ReportMetricCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, contentPadding = 14.dp) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent)
        Spacer(modifier = Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun matchesPeriod(millis: Long, timeframe: ReportTimeframe): Boolean = when (timeframe) {
    ReportTimeframe.DAILY -> isToday(millis)
    ReportTimeframe.WEEKLY -> isWithinLastDays(millis, 7)
    ReportTimeframe.MONTHLY -> isSameMonth(millis)
    ReportTimeframe.YEARLY -> isSameYear(millis)
}

private fun buildChartBars(
    incomes: List<com.example.data.model.IncomeEntry>,
    expenses: List<com.example.data.model.ExpenseEntry>,
    timeframe: ReportTimeframe,
    primaryColor: Color
): List<ChartBarDatum> {
    val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
    val monthFmt = SimpleDateFormat("MMM", Locale.getDefault())
    val todayStart = startOfDayMillis()

    return when (timeframe) {
        ReportTimeframe.DAILY -> {
            listOf("00-06", "06-12", "12-18", "18-24").mapIndexed { idx, label ->
                val rangeStart = todayStart + idx * 6 * 3_600_000L
                val rangeEnd = rangeStart + 6 * 3_600_000L
                ChartBarDatum(
                    label = label,
                    primaryValue = incomes.filter { it.dateMillis in rangeStart until rangeEnd }.sumOf { it.totalAmount },
                    secondaryValue = expenses.filter { it.dateMillis in rangeStart until rangeEnd }.sumOf { it.amount },
                    color = primaryColor
                )
            }
        }
        ReportTimeframe.WEEKLY -> {
            (6 downTo 0).map { offset ->
                val dayStart = todayStart - offset * 86_400_000L
                val dayEnd = dayStart + 86_400_000L
                ChartBarDatum(
                    label = dayFmt.format(Date(dayStart)),
                    primaryValue = incomes.filter { it.dateMillis in dayStart until dayEnd }.sumOf { it.totalAmount },
                    secondaryValue = expenses.filter { it.dateMillis in dayStart until dayEnd }.sumOf { it.amount },
                    color = primaryColor
                )
            }
        }
        ReportTimeframe.MONTHLY -> {
            (3 downTo 0).map { weekOffset ->
                val wStart = todayStart - (weekOffset * 7 + 6) * 86_400_000L
                val wEnd = todayStart - (weekOffset * 7 - 1) * 86_400_000L
                ChartBarDatum(
                    label = "W${4 - weekOffset}",
                    primaryValue = incomes.filter { it.dateMillis in wStart until wEnd }.sumOf { it.totalAmount },
                    secondaryValue = expenses.filter { it.dateMillis in wStart until wEnd }.sumOf { it.amount },
                    color = primaryColor
                )
            }
        }
        ReportTimeframe.YEARLY -> {
            val groupedInc = incomes.groupBy { monthFmt.format(Date(it.dateMillis)) }
            val groupedExp = expenses.groupBy { monthFmt.format(Date(it.dateMillis)) }
            val keys = (groupedInc.keys + groupedExp.keys).distinct()
                .ifEmpty { listOf(monthFmt.format(Date())) }
            keys.takeLast(6).map { m ->
                ChartBarDatum(
                    label = m,
                    primaryValue = groupedInc[m]?.sumOf { it.totalAmount } ?: 0.0,
                    secondaryValue = groupedExp[m]?.sumOf { it.amount } ?: 0.0,
                    color = primaryColor
                )
            }
        }
    }
}
