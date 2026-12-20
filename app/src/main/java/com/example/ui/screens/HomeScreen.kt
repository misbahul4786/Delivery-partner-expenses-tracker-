package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.VehicleType
import com.example.ui.components.AnimatedRupeeText
import com.example.ui.components.GlassCard
import com.example.ui.components.OnlineStatusPill
import com.example.ui.components.PlatformPill
import com.example.ui.components.StaggeredEntrance
import com.example.ui.i18n.LocalAiStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.vehicleLabel
import com.example.ui.theme.LocalGigExtraColors
import com.example.ui.viewmodel.GigDashboardData
import com.example.util.formatElapsedMillis
import com.example.util.formatHours
import com.example.util.formatInr
import com.example.util.formatKm
import java.util.Locale

object Routes {
    const val HOME = "home"
    const val INCOME = "income"
    const val EXPENSES = "expenses"
    const val VEHICLE = "vehicle"
    const val PAYOUT = "payout"
    const val HOURS = "hours"
    const val REPORTS = "reports"
    const val SAVINGS = "savings"
    const val BILLS = "bills"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val AI_CHAT = "ai_chat"
    const val MAPS_HUB = "maps_hub"
    const val MUSIC_STUDIO = "music_studio"
}

@Composable
fun HomeScreen(
    data: GigDashboardData,
    isOnline: Boolean,
    liveShiftElapsedMillis: Long,
    onStartShift: () -> Unit,
    onStopShift: () -> Unit,
    onQuickAddIncome: () -> Unit,
    onQuickAddExpense: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val aiStrings = LocalAiStrings.current
    val metrics = data.metrics
    val extra = LocalGigExtraColors.current
    val isShiftRunning = data.profile.activeShiftStartMillis != null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            StaggeredEntrance(0) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                    .clickable { onNavigate(Routes.SETTINGS) }
                            ) {
                                if (!data.profile.photoUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = data.profile.photoUri,
                                        contentDescription = data.profile.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = strings.userProfileTitle,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${strings.greetingPrefix}, ${data.profile.displayName.substringBefore(" ")}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        if (data.profile.uniqueRiderId.isNotBlank()) {
                                            append(data.profile.uniqueRiderId)
                                            append(" • ")
                                        }
                                        append(strings.vehicleLabel(data.vehicleType))
                                        data.profile.vehicleName.takeIf { it.isNotBlank() }?.let {
                                            append(" • ")
                                            append(it)
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            onClick = { onNavigate(Routes.VEHICLE) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_vehicle_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = when (data.vehicleType) {
                                        VehicleType.EV -> Icons.Rounded.ElectricBolt
                                        VehicleType.PETROL -> Icons.Rounded.LocalGasStation
                                        else -> Icons.Rounded.DirectionsBike
                                    },
                                    contentDescription = strings.navVehicle,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (data.vehicleType) {
                                        VehicleType.EV -> "EV"
                                        VehicleType.PETROL -> strings.catPetrol
                                        VehicleType.OTHER -> strings.vehicleOther
                                        VehicleType.NONE -> strings.navVehicle
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OnlineStatusPill(isOnline = isOnline)
                        if (data.profile.city.isNotBlank()) {
                            Text(
                                text = data.profile.city,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Hero Net Profit & Income/Expense Overview
        item {
            StaggeredEntrance(1) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.netProfit,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            AnimatedRupeeText(
                                targetAmount = metrics.netProfit,
                                style = MaterialTheme.typography.displayLarge,
                                color = if (metrics.netProfit >= 0) extra.profit else extra.expense
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = extra.accentCyan.copy(alpha = 0.15f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = strings.availableCash,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatInr(metrics.actualAvailableMoney),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = extra.accentCyan
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniBalanceBox(
                            label = strings.totalIncome,
                            amount = metrics.totalIncome,
                            color = extra.profit,
                            onClick = { onNavigate(Routes.INCOME) },
                            modifier = Modifier.weight(1f)
                        )
                        MiniBalanceBox(
                            label = strings.totalExpenses,
                            amount = metrics.totalExpenses,
                            color = extra.expense,
                            onClick = { onNavigate(Routes.EXPENSES) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onQuickAddIncome,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_add_income_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.addIncome, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = onQuickAddExpense,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_add_expense_btn")
                        ) {
                            Icon(Icons.Rounded.TrendingDown, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.addExpense, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Live Shift Banner + Custom Daily Hours Goal
        item {
            StaggeredEntrance(2) {
                val goalHours = metrics.customDailyHoursGoal.coerceAtLeast(1.0)
                val goalProgress = (metrics.todayWorkingHours / goalHours).toFloat().coerceIn(0f, 1f)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigate(Routes.HOURS) },
                    accentBorder = if (isShiftRunning) extra.profit else extra.glassBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            if (isShiftRunning) listOf(extra.profit, extra.accentCyan)
                                            else listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                                            )
                                        )
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = strings.navHours,
                                    tint = if (isShiftRunning) Color.Black else MaterialTheme.colorScheme.primary
                                )
                            }
                            Column {
                                Text(
                                    text = if (isShiftRunning) strings.shiftActive else strings.totalWorkingHours,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isShiftRunning) formatElapsedMillis(liveShiftElapsedMillis)
                                    else "${formatHours(metrics.totalWorkingHours)}  •  ${formatInr(metrics.perHourEarnings)}/hr",
                                    style = if (isShiftRunning) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodyMedium,
                                    color = if (isShiftRunning) extra.profit else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = if (isShiftRunning) onStopShift else onStartShift,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isShiftRunning) extra.expense else MaterialTheme.colorScheme.primary,
                                contentColor = if (isShiftRunning) Color.White else MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_shift_toggle_btn")
                        ) {
                            Icon(
                                imageVector = if (isShiftRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (isShiftRunning) strings.endWork else strings.startWork)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.customWorkingHoursGoal,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${formatHours(metrics.todayWorkingHours)} / ${formatHours(goalHours)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { goalProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = extra.accentCyan,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Core Telemetry Grid
        item {
            StaggeredEntrance(3) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiGridCard(
                            title = strings.todayEarnings,
                            value = formatInr(metrics.todayEarnings),
                            subtitle = "${strings.netProfit}: ${formatInr(metrics.todayNetProfit)}",
                            accent = extra.profit,
                            onClick = { onNavigate(Routes.INCOME) },
                            modifier = Modifier.weight(1f)
                        )
                        KpiGridCard(
                            title = strings.perHourEarnings,
                            value = "${formatInr(metrics.perHourEarnings)}/hr",
                            subtitle = "${strings.netProfit}: ${formatInr(metrics.perHourNetProfit)}/hr",
                            accent = extra.accentCyan,
                            onClick = { onNavigate(Routes.HOURS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiGridCard(
                            title = strings.earningsPerKm,
                            value = "${formatInr(metrics.earningsPerKm, showDecimals = true)}/km",
                            subtitle = formatKm(metrics.totalKm),
                            accent = MaterialTheme.colorScheme.secondary,
                            onClick = { onNavigate(Routes.VEHICLE) },
                            modifier = Modifier.weight(1f)
                        )
                        KpiGridCard(
                            title = strings.totalWorkingHours,
                            value = formatHours(metrics.totalWorkingHours),
                            subtitle = formatHours(metrics.todayWorkingHours),
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = { onNavigate(Routes.HOURS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (data.vehicleType == VehicleType.PETROL) {
                        KpiGridCard(
                            title = strings.totalPetrolCostLabel,
                            value = "${formatInr(metrics.petrolCostPerKm, showDecimals = true)}/km  •  ${String.format(Locale.US, "%.1f", metrics.bikeMileageKmPerL)} km/L",
                            subtitle = "${strings.catPetrol}: ${formatInr(metrics.totalPetrolCost)}",
                            accent = extra.pending,
                            onClick = { onNavigate(Routes.VEHICLE) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Today's Summary Card
        item {
            StaggeredEntrance(4) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = strings.todaysSummary,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryStat(strings.ordersLabel, "${metrics.todayOrders}")
                        SummaryStat(strings.distanceLabel, formatKm(metrics.todayKm))
                        SummaryStat(strings.navExpenses, formatInr(metrics.todayExpenses))
                        SummaryStat(strings.pendingPayLabel, formatInr(metrics.pendingPayout))
                    }
                    if (metrics.platformBreakdown.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(metrics.platformBreakdown) { item ->
                                PlatformPill(platform = "${item.platform} ${formatInr(item.totalIncome)}")
                            }
                        }
                    }
                }
            }
        }

        // All 11 Sections Navigator Grid
        item {
            StaggeredEntrance(5) {
                Text(
                    text = strings.allModules,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        val moduleRows = listOf(
            listOf(
                ModuleTile(strings.navIncome, formatInr(metrics.totalIncome), Icons.Rounded.TrendingUp, Routes.INCOME),
                ModuleTile(strings.navExpenses, formatInr(metrics.totalExpenses), Icons.Rounded.TrendingDown, Routes.EXPENSES)
            ),
            listOf(
                ModuleTile(strings.navVehicle, strings.vehicleLabel(data.vehicleType), Icons.Rounded.DirectionsBike, Routes.VEHICLE),
                ModuleTile(strings.navPayout, formatInr(metrics.pendingPayout), Icons.Rounded.AccountBalanceWallet, Routes.PAYOUT)
            ),
            listOf(
                ModuleTile(strings.navHours, formatHours(metrics.totalWorkingHours), Icons.Rounded.Schedule, Routes.HOURS),
                ModuleTile(strings.navReports, strings.platformComparison, Icons.Rounded.Assessment, Routes.REPORTS)
            ),
            listOf(
                ModuleTile(strings.navSavings, formatInr(metrics.totalGoalSaved), Icons.Rounded.Savings, Routes.SAVINGS),
                ModuleTile(strings.navBills, formatInr(metrics.pendingBillsTotal), Icons.Rounded.ReceiptLong, Routes.BILLS)
            ),
            listOf(
                ModuleTile(strings.navHistory, strings.transactionHistory, Icons.Rounded.History, Routes.HISTORY),
                ModuleTile(strings.navSettings, strings.languageSettingTitle, Icons.Rounded.Settings, Routes.SETTINGS)
            ),
            listOf(
                ModuleTile(aiStrings.navAiCoach, "Gemini AI", Icons.Rounded.AutoAwesome, Routes.AI_CHAT),
                ModuleTile(aiStrings.navMapsHub, "Google Maps", Icons.Rounded.Map, Routes.MAPS_HUB)
            ),
            listOf(
                ModuleTile(aiStrings.navMusicStudio, "Lyria Beats", Icons.Rounded.MusicNote, Routes.MUSIC_STUDIO)
            )
        )

        items(moduleRows) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { tile ->
                    GlassCard(
                        onClick = { onNavigate(tile.route) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("module_${tile.route}"),
                        contentPadding = 14.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = tile.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tile.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tile.subtitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

private data class ModuleTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@Composable
private fun MiniBalanceBox(
    label: String,
    amount: Double,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.12f),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formatInr(amount),
                style = MaterialTheme.typography.titleLarge,
                color = color,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun KpiGridCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        onClick = onClick,
        modifier = modifier,
        contentPadding = 14.dp
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SummaryStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
