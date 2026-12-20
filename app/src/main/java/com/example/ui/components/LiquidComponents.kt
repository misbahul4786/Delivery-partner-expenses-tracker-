package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.SupportedLanguages
import com.example.ui.theme.LocalGigExtraColors
import com.example.ui.theme.platformColor
import com.example.util.formatInr
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LiquidGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val extra = LocalGigExtraColors.current
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val secondary = MaterialTheme.colorScheme.secondary

    val infiniteTransition = rememberInfiniteTransition(label = "liquid_bg")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "liquid_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(extra.gradientStart, extra.gradientMid, extra.gradientEnd)
                    )
                )
                val driftX1 = size.width * (0.16f + 0.06f * cos(phase))
                val driftY1 = size.height * (0.10f + 0.04f * sin(phase))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = if (extra.isDark) 0.18f else 0.13f),
                            Color.Transparent
                        ),
                        center = Offset(driftX1, driftY1),
                        radius = size.width * 0.78f
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(driftX1, driftY1)
                )
                val driftX2 = size.width * (0.88f + 0.05f * sin(phase))
                val driftY2 = size.height * (0.36f + 0.05f * cos(phase))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tertiary.copy(alpha = if (extra.isDark) 0.15f else 0.11f),
                            Color.Transparent
                        ),
                        center = Offset(driftX2, driftY2),
                        radius = size.width * 0.68f
                    ),
                    radius = size.width * 0.68f,
                    center = Offset(driftX2, driftY2)
                )
                val driftX3 = size.width * (0.26f + 0.07f * sin(phase * 0.7f))
                val driftY3 = size.height * (0.84f + 0.04f * cos(phase * 0.7f))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondary.copy(alpha = if (extra.isDark) 0.10f else 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(driftX3, driftY3),
                        radius = size.width * 0.64f
                    ),
                    radius = size.width * 0.64f,
                    center = Offset(driftX3, driftY3)
                )
            }
    ) {
        content()
    }
}

@Composable
fun OnlineStatusPill(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val extra = LocalGigExtraColors.current
    val color = if (isOnline) extra.profit else extra.pending
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.38f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = if (isOnline) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isOnline) strings.onlineLabel else strings.offlineSyncLabel,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDatePickerDialog(
    initialDateMillis: Long,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val state = rememberDatePickerState(initialSelectedDateMillis = initialDateMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val picked = state.selectedDateMillis ?: initialDateMillis
                    onDateSelected(picked)
                    onDismiss()
                }
            ) {
                Text(strings.saveLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelLabel)
            }
        }
    ) {
        DatePicker(state = state)
    }
}

@Composable
fun LanguagePickerDialog(
    selectedCode: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var search by remember { mutableStateOf("") }
    val filtered = remember(search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) SupportedLanguages.ALL
        else SupportedLanguages.ALL.filter {
            it.nativeName.lowercase().contains(q) ||
                it.englishName.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp),
            cornerRadius = 26.dp,
            contentPadding = 18.dp
        ) {
            Text(
                text = strings.languageSettingTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(strings.searchPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.code }) { lang ->
                    val isSelected = lang.code == selectedCode
                    Surface(
                        onClick = {
                            onSelect(lang.code)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = lang.englishName + if (lang.isRtl) " (RTL)" else "",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(strings.cancelLabel)
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    accentBorder: Color? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val extra = LocalGigExtraColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val borderCol = accentBorder ?: extra.glassBorder

    Surface(
        modifier = modifier
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onClick)
                } else Modifier
            ),
        shape = shape,
        color = extra.glassSurface,
        tonalElevation = if (extra.isDark) 2.dp else 4.dp,
        shadowElevation = if (extra.isDark) 0.dp else 2.dp,
        border = BorderStroke(1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun StaggeredEntrance(
    index: Int,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(220, delayMillis = (index * 35).coerceAtMost(210))) +
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { it / 6 }
            )
    ) {
        content()
    }
}

@Composable
fun AnimatedRupeeText(
    targetAmount: Double,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineLarge,
    color: Color = MaterialTheme.colorScheme.onSurface,
    showDecimals: Boolean = false
) {
    val animated by animateFloatAsState(
        targetValue = targetAmount.toFloat(),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "rupee_anim"
    )
    Text(
        text = formatInr(animated.toDouble(), showDecimals = showDecimals),
        style = style,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun PlatformPill(
    platform: String,
    modifier: Modifier = Modifier
) {
    val accent = platformColor(platform)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(accent.copy(alpha = 0.16f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = platform,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    actionIcon: ImageVector? = null,
    actionDescription: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionIcon != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = actionDescription ?: title,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (ctaLabel != null && onCtaClick != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onCtaClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(ctaLabel)
                }
            }
        }
    }
}

data class ChartBarDatum(
    val label: String,
    val primaryValue: Double,
    val secondaryValue: Double = 0.0,
    val color: Color
)

@Composable
fun InteractiveBarChart(
    data: List<ChartBarDatum>,
    primaryLabel: String,
    secondaryLabel: String? = null,
    secondaryColor: Color = LocalGigExtraColors.current.expense,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return
    var selectedIndex by remember(data) { mutableIntStateOf(data.lastIndex.coerceAtLeast(0)) }
    val maxVal = remember(data) {
        data.maxOfOrNull { maxOf(it.primaryValue, it.secondaryValue) }?.coerceAtLeast(1.0) ?: 1.0
    }
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "bar_progress"
    )
    val selected = data.getOrNull(selectedIndex)

    Column(modifier = modifier.fillMaxWidth()) {
        if (selected != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selected.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "$primaryLabel: ${formatInr(selected.primaryValue)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = selected.color
                    )
                    if (secondaryLabel != null) {
                        Text(
                            text = "$secondaryLabel: ${formatInr(selected.secondaryValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = secondaryColor
                        )
                    }
                }
            }
        }

        val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        val slotWidth = size.width / data.size.toFloat()
                        val idx = (offset.x / slotWidth).toInt().coerceIn(0, data.lastIndex)
                        selectedIndex = idx
                    }
                }
        ) {
            val slotWidth = size.width / data.size.toFloat()
            val hasSecondary = secondaryLabel != null
            val barWidth = (slotWidth * (if (hasSecondary) 0.28f else 0.46f)).coerceAtMost(28.dp.toPx())
            val chartHeight = size.height - 8.dp.toPx()

            data.forEachIndexed { index, item ->
                val centerX = slotWidth * index + slotWidth / 2f
                val isSelected = index == selectedIndex
                if (isSelected) {
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(slotWidth * index + 4.dp.toPx(), 0f),
                        size = Size(slotWidth - 8.dp.toPx(), chartHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                }

                val h1 = ((item.primaryValue / maxVal).toFloat() * chartHeight * progress).coerceAtLeast(4.dp.toPx())
                val x1 = if (hasSecondary) centerX - barWidth - 2.dp.toPx() else centerX - barWidth / 2f
                drawRoundRect(
                    color = if (isSelected) item.color else item.color.copy(alpha = 0.7f),
                    topLeft = Offset(x1, chartHeight - h1),
                    size = Size(barWidth, h1),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                if (hasSecondary) {
                    val h2 = ((item.secondaryValue / maxVal).toFloat() * chartHeight * progress).coerceAtLeast(4.dp.toPx())
                    val x2 = centerX + 2.dp.toPx()
                    drawRoundRect(
                        color = if (isSelected) secondaryColor else secondaryColor.copy(alpha = 0.65f),
                        topLeft = Offset(x2, chartHeight - h2),
                        size = Size(barWidth, h2),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            data.forEachIndexed { index, item ->
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (index == selectedIndex) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = if (index == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}

data class DonutSlice(
    val label: String,
    val value: Double,
    val color: Color
)

@Composable
fun PlatformDonutChart(
    slices: List<DonutSlice>,
    centerTitle: String,
    centerValue: String,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.value }.coerceAtLeast(1.0)
    val sweepScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "donut_anim"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(132.dp)
        ) {
            val bgTrack = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                val strokeWidth = 16.dp.toPx()
                drawArc(
                    color = bgTrack,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                var startAngle = -90f
                slices.forEach { slice ->
                    val sweep = ((slice.value / total) * 360.0).toFloat() * sweepScale
                    if (sweep > 1f) {
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = centerValue,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            slices.take(5).forEach { slice ->
                val pct = ((slice.value / total) * 100.0).roundToInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(slice.color)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = slice.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

data class FloatingDockItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun UnifiedFloatingDock(
    items: List<FloatingDockItem>,
    selectedRoute: String,
    onSelect: (FloatingDockItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val extra = LocalGigExtraColors.current
    val selectedIndex = items.indexOfFirst { it.route == selectedRoute }
    val hasSelection = selectedIndex >= 0

    val pillShape = RoundedCornerShape(50)
    val dockContainerColor = if (extra.isDark) {
        Color(0xE6141C26)
    } else {
        Color(0xEBFFFFFF)
    }
    val dockBorderBrush = Brush.verticalGradient(
        colors = if (extra.isDark) {
            listOf(
                Color.White.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.08f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.95f),
                Color(0xFF94A3B8).copy(alpha = 0.28f)
            )
        }
    )
    val activePillColor = if (extra.isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    }
    val activePillBorder = if (extra.isDark) {
        Color.White.copy(alpha = 0.18f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = pillShape,
            color = dockContainerColor,
            shadowElevation = if (extra.isDark) 18.dp else 14.dp,
            tonalElevation = if (extra.isDark) 6.dp else 4.dp,
            border = BorderStroke(1.dp, dockBorderBrush),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .height(66.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
            ) {
                val slotWidth = maxWidth / items.size
                val slotHeight = maxHeight

                val indicatorX by animateDpAsState(
                    targetValue = slotWidth * selectedIndex.coerceAtLeast(0),
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "dock_pill_x"
                )
                val indicatorAlpha by animateFloatAsState(
                    targetValue = if (hasSelection) 1f else 0f,
                    animationSpec = tween(durationMillis = 180),
                    label = "dock_pill_alpha"
                )

                if (indicatorAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorX)
                            .width(slotWidth)
                            .height(slotHeight)
                            .clip(pillShape)
                            .background(activePillColor.copy(alpha = activePillColor.alpha * indicatorAlpha))
                            .border(
                                width = 1.dp,
                                color = activePillBorder.copy(alpha = activePillBorder.alpha * indicatorAlpha),
                                shape = pillShape
                            )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val selected = item.route == selectedRoute
                        val iconTint = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else if (extra.isDark) {
                            Color.White.copy(alpha = 0.86f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val labelColor = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else if (extra.isDark) {
                            Color.White.copy(alpha = 0.82f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.08f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "dock_icon_scale_${item.route}"
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(slotHeight)
                                .minimumInteractiveComponentSize()
                                .clip(pillShape)
                                .clickable(
                                    role = Role.Tab,
                                    onClick = { onSelect(item) }
                                )
                                .testTag("dock_tab_${item.route}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = iconTint,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .graphicsLayer(
                                            scaleX = iconScale,
                                            scaleY = iconScale
                                        )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = labelColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

