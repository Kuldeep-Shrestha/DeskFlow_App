package com.example.deskflow.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.deskflow.R

internal val DashboardBg = Color(0xFFF5F7FB)
internal val SoftBlueBg = Color(0xFFEFF6FF)
internal val SoftGreenBg = Color(0xFFECFDF5)
internal val GreenAccent = Color(0xFF16A34A)
internal val SoftPurpleBg = Color(0xFFF3E8FF)
internal val PurpleAccent = Color(0xFF9333EA)
internal val SoftRedBg = Color(0xFFFEF2F2)
internal val RedAccent = Color(0xFFEF4444)
internal val SoftAmberBg = Color(0xFFFFFBEB)
internal val AmberAccent = Color(0xFFD97706)
internal val ChartRed = Color(0xFFF87171)
internal val ChartAmber = Color(0xFFFBBF24)
internal val ChartBlue = Color(0xFF2563EB)

internal enum class DashboardIconType {
    Dashboard,
    Ticket,
    NewTicket,
    Clock,
    Check,
    Person,
    Announcement,
    Settings,
    Logout,
    Search,
    Bell,
    Menu
}

internal data class StatCardData(
    val title: String,
    val value: String,
    val iconType: DashboardIconType,
    val iconBg: Color,
    val iconTint: Color
)

internal data class TicketRowData(
    val id: String,
    val subject: String,
    val priority: String,
    val status: String,
    val createdAt: String,
    val assignedTo: String
)

internal data class ActivityItemData(
    val title: String,
    val subtitle: String,
    val timeAgo: String,
    val iconType: DashboardIconType,
    val iconBg: Color,
    val iconTint: Color
)

@Composable
internal fun DashboardGlyph(
    type: DashboardIconType,
    tint: Color,
    modifier: Modifier = Modifier.size(18.dp)
) {
    when (type) {
        DashboardIconType.Check -> {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = tint,
                modifier = modifier
            )
        }
        DashboardIconType.Person -> {
            Icon(
                painter = painterResource(R.drawable.ic_person_outline),
                contentDescription = null,
                tint = tint,
                modifier = modifier
            )
        }
        else -> {
            Canvas(modifier = modifier) {
                val stroke = Stroke(width = size.minDimension * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val w = size.width
                val h = size.height
                when (type) {
                    DashboardIconType.Menu -> {
                        drawLine(tint, Offset(w * 0.15f, h * 0.28f), Offset(w * 0.85f, h * 0.28f), stroke.width, StrokeCap.Round)
                        drawLine(tint, Offset(w * 0.15f, h * 0.50f), Offset(w * 0.85f, h * 0.50f), stroke.width, StrokeCap.Round)
                        drawLine(tint, Offset(w * 0.15f, h * 0.72f), Offset(w * 0.85f, h * 0.72f), stroke.width, StrokeCap.Round)
                    }
                    DashboardIconType.Search -> {
                        drawCircle(tint, radius = w * 0.28f, center = Offset(w * 0.42f, h * 0.42f), style = stroke)
                        drawLine(tint, Offset(w * 0.64f, h * 0.64f), Offset(w * 0.84f, h * 0.84f), stroke.width, StrokeCap.Round)
                    }
                    DashboardIconType.Bell -> {
                        val path = Path().apply {
                            moveTo(w * 0.25f, h * 0.68f)
                            lineTo(w * 0.75f, h * 0.68f)
                            lineTo(w * 0.68f, h * 0.42f)
                            cubicTo(w * 0.68f, h * 0.24f, w * 0.32f, h * 0.24f, w * 0.32f, h * 0.42f)
                            close()
                        }
                        drawPath(path, tint, style = stroke)
                        drawLine(tint, Offset(w * 0.44f, h * 0.80f), Offset(w * 0.56f, h * 0.80f), stroke.width, StrokeCap.Round)
                    }
                    DashboardIconType.Dashboard -> {
                        val path = Path().apply {
                            moveTo(w * 0.16f, h * 0.48f)
                            lineTo(w * 0.50f, h * 0.18f)
                            lineTo(w * 0.84f, h * 0.48f)
                            lineTo(w * 0.84f, h * 0.84f)
                            lineTo(w * 0.16f, h * 0.84f)
                            close()
                        }
                        drawPath(path, tint, style = stroke)
                    }
                    DashboardIconType.Ticket -> {
                        drawRoundRect(
                            color = tint,
                            topLeft = Offset(w * 0.14f, h * 0.26f),
                            size = Size(w * 0.72f, h * 0.48f),
                            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                            style = stroke
                        )
                        drawLine(tint, Offset(w * 0.36f, h * 0.50f), Offset(w * 0.64f, h * 0.50f), stroke.width, StrokeCap.Round)
                    }
                    DashboardIconType.NewTicket -> {
                        drawRoundRect(
                            color = tint,
                            topLeft = Offset(w * 0.16f, h * 0.16f),
                            size = Size(w * 0.68f, h * 0.68f),
                            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                            style = stroke
                        )
                        drawLine(tint, Offset(w * 0.50f, h * 0.34f), Offset(w * 0.50f, h * 0.66f), stroke.width, StrokeCap.Round)
                        drawLine(tint, Offset(w * 0.34f, h * 0.50f), Offset(w * 0.66f, h * 0.50f), stroke.width, StrokeCap.Round)
                    }
                    DashboardIconType.Clock -> {
                        drawCircle(tint, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                        drawLine(tint, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.50f, h * 0.50f), stroke.width, StrokeCap.Round)
                        drawLine(tint, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.64f, h * 0.58f), stroke.width, StrokeCap.Round)
                    }
                    DashboardIconType.Announcement -> {
                        val path = Path().apply {
                            moveTo(w * 0.18f, h * 0.44f)
                            lineTo(w * 0.78f, h * 0.24f)
                            lineTo(w * 0.78f, h * 0.72f)
                            lineTo(w * 0.18f, h * 0.56f)
                            close()
                        }
                        drawPath(path, tint, style = stroke)
                        drawLine(tint, Offset(w * 0.32f, h * 0.60f), Offset(w * 0.38f, h * 0.80f), stroke.width, StrokeCap.Round)
                    }
                    DashboardIconType.Settings -> {
                        drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                        drawCircle(tint, radius = w * 0.34f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                    }
                    DashboardIconType.Logout -> {
                        val doorPath = Path().apply {
                            moveTo(w * 0.52f, h * 0.18f)
                            lineTo(w * 0.22f, h * 0.18f)
                            lineTo(w * 0.22f, h * 0.82f)
                            lineTo(w * 0.52f, h * 0.82f)
                        }
                        drawPath(doorPath, tint, style = stroke)
                        drawLine(tint, Offset(w * 0.42f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), stroke.width, StrokeCap.Round)
                        drawLine(tint, Offset(w * 0.68f, h * 0.34f), Offset(w * 0.84f, h * 0.50f), stroke.width, StrokeCap.Round)
                        drawLine(tint, Offset(w * 0.68f, h * 0.66f), Offset(w * 0.84f, h * 0.50f), stroke.width, StrokeCap.Round)
                    }
                }
            }
        }
    }
}

@Composable
internal fun StatCardItem(
    data: StatCardData,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(data.iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    DashboardGlyph(type = data.iconType, tint = data.iconTint, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = data.title,
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = data.value,
                color = TextDark,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun TicketsOverviewCard(
    rangeLabel: String,
    values: List<Float>,
    labels: List<String>,
    hasTickets: Boolean,
    onToggleRange: () -> Unit
) {
    val peak = (values.maxOrNull() ?: 0f).toInt()
    val axisMax = maxOf(4, ((peak + 3) / 4) * 4)
    val yTicks = listOf(
        axisMax.toString(),
        (axisMax * 3 / 4).toString(),
        (axisMax / 2).toString(),
        (axisMax / 4).toString(),
        "0"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tickets Overview",
                    color = TextDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.clickable(onClick = onToggleRange)
                ) {
                    Text(
                        text = "$rangeLabel ⌄",
                        color = TextLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .height(150.dp)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    yTicks.forEach { tick ->
                        Text(text = tick, color = TextPlaceholder, fontSize = 10.sp)
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val maxVal = axisMax.toFloat()

                            for (i in 0..4) {
                                val y = h * (i / 4f)
                                drawLine(
                                    color = Color(0xFFF1F5F9),
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            if (values.size >= 2) {
                                val stepX = w / (values.size - 1)
                                val pts = values.mapIndexed { index, v ->
                                    val clamped = if (hasTickets) v.coerceIn(0f, maxVal) else 0f
                                    Offset(
                                        x = index * stepX,
                                        y = h - (clamped / maxVal) * h
                                    )
                                }

                                val linePath = Path().apply {
                                    moveTo(pts.first().x, pts.first().y)
                                    for (i in 0 until pts.lastIndex) {
                                        val p0 = pts[i]
                                        val p1 = pts[i + 1]
                                        val cx = (p0.x + p1.x) / 2f
                                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                                    }
                                }

                                val lineColor = if (hasTickets) ChartBlue else Color(0xFFCBD5E1)
                                if (hasTickets) {
                                    val fillPath = Path().apply {
                                        addPath(linePath)
                                        lineTo(pts.last().x, h)
                                        lineTo(pts.first().x, h)
                                        close()
                                    }

                                    drawPath(
                                        path = fillPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                ChartBlue.copy(alpha = 0.22f),
                                                ChartBlue.copy(alpha = 0.0f)
                                            )
                                        )
                                    )
                                }
                                drawPath(
                                    path = linePath,
                                    color = lineColor,
                                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                                )
                                pts.forEach { pt ->
                                    drawCircle(color = Color.White, radius = 3.dp.toPx(), center = pt)
                                    drawCircle(color = lineColor, radius = 2.2.dp.toPx(), center = pt)
                                }
                            }
                        }

                        if (!hasTickets) {
                            Text(
                                text = "No ticket activity yet",
                                color = TextPlaceholder,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        labels.forEach { day ->
                            Text(text = day, color = TextPlaceholder, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TicketsByPriorityCard(
    total: Int,
    high: Int,
    medium: Int,
    low: Int
) {
    fun formatSlice(count: Int): String {
        val pct = if (total > 0) (count * 100f / total).let { kotlin.math.round(it).toInt() } else 0
        return "$count ($pct%)"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Tickets by Priority",
                color = TextDark,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(
                    modifier = Modifier.size(126.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 22.dp.toPx()
                        val inset = strokeWidth / 2f
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        if (total <= 0) {
                            drawArc(
                                color = Color(0xFFE2E8F0),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                        } else {
                            val slices = listOf(
                                ChartRed to high,
                                ChartAmber to medium,
                                ChartBlue to low
                            ).filter { it.second > 0 }
                            val gap = if (slices.size > 1) 3f else 0f
                            var startAngle = -90f
                            slices.forEach { (color, count) ->
                                val sweep = (count.toFloat() / total.toFloat()) * 360f
                                drawArc(
                                    color = color,
                                    startAngle = startAngle,
                                    sweepAngle = (sweep - gap).coerceAtLeast(1f),
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                                startAngle += sweep
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = total.toString(),
                            color = TextDark,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Total",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PriorityLegendRow(color = ChartRed, label = "High", value = formatSlice(high))
                    PriorityLegendRow(color = ChartAmber, label = "Medium", value = formatSlice(medium))
                    PriorityLegendRow(color = ChartBlue, label = "Low", value = formatSlice(low))
                }
            }
        }
    }
}

@Composable
private fun PriorityLegendRow(color: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = TextLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(56.dp)
        )
        Text(
            text = value,
            color = TextMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
internal fun QuickActionRow(
    title: String,
    iconType: DashboardIconType,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ChartBlue),
                contentAlignment = Alignment.Center
            ) {
                DashboardGlyph(type = iconType, tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                color = TextDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "›",
                color = TextMuted,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
internal fun TicketPill(text: String, bgColor: Color, textColor: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bgColor
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
internal fun TicketMobileRow(ticket: TicketRowData, showDivider: Boolean) {
    val (prioBg, prioText) = when (ticket.priority) {
        "High" -> SoftRedBg to RedAccent
        "Medium" -> SoftAmberBg to AmberAccent
        else -> SoftBlueBg to ChartBlue
    }
    val (statBg, statText) = when (ticket.status) {
        "Resolved" -> SoftGreenBg to GreenAccent
        "In Progress" -> SoftBlueBg to ChartBlue
        else -> SoftBlueBg to BrandBlueMid
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ticket.id,
                    color = LinkBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TicketPill(text = ticket.priority, bgColor = prioBg, textColor = prioText)
                    TicketPill(text = ticket.status, bgColor = statBg, textColor = statText)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = ticket.subject,
                color = TextDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = ticket.createdAt,
                    color = TextPlaceholder,
                    fontSize = 11.sp
                )
                Text(
                    text = ticket.assignedTo,
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(color = Color(0xFFF1F5F9))
        }
    }
}

@Composable
internal fun ActivityMobileRow(item: ActivityItemData, showDivider: Boolean) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(item.iconBg),
                contentAlignment = Alignment.Center
            ) {
                DashboardGlyph(type = item.iconType, tint = item.iconTint, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = TextDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    color = TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = item.timeAgo,
                color = TextPlaceholder,
                fontSize = 10.sp
            )
        }
        if (showDivider) {
            HorizontalDivider(color = Color(0xFFF1F5F9))
        }
    }
}
