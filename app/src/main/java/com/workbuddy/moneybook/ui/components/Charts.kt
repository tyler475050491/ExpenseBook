package com.workbuddy.moneybook.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workbuddy.moneybook.model.MonthPoint

@Composable
fun DonutChart(
    slices: List<Pair<Long, Color>>,
    centerTitle: String,
    centerValue: String,
    modifier: Modifier = Modifier,
    size: Int = 150,
    ringWidth: Float = 22f,
) {
    val total = slices.sumOf { it.first }
    Box(modifier = modifier.size(size.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size.dp)) {
            val stroke = ringWidth.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            if (total <= 0L) {
                drawArc(
                    color = Color(0x1A808080),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Butt),
                )
            } else {
                var start = -90f
                slices.forEach { slice ->
                    val sweep = slice.first.toFloat() / total.toFloat() * 360f
                    drawArc(
                        color = slice.second,
                        startAngle = start + 1.2f,
                        sweepAngle = (sweep - 2.4f).coerceAtLeast(0.8f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt),
                    )
                    start += sweep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = centerValue,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun TrendBars(
    points: List<MonthPoint>,
    isExpense: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
) {
    val values = points.map { if (isExpense) it.expense else it.income }
    val max = (values.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val lastMonth = points.lastOrNull()?.month
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        points.forEachIndexed { index, p ->
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = shortAmount(values[index]),
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    val fraction = values[index].toFloat() / max.toFloat()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.62f)
                            .heightIn(min = 2.dp)
                            .height((84f * fraction).coerceAtLeast(2f).dp)
                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                            .background(
                                if (values[index] == 0L) MaterialTheme.colorScheme.surfaceVariant else barColor
                            ),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${p.month.monthValue}月",
                    fontSize = 10.sp,
                    color = if (p.month == lastMonth) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (p.month == lastMonth) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}

fun shortAmount(cents: Long): String {
    if (cents <= 0) return "0"
    return if (cents >= 1_000_000L) {
        String.format("%.1f万", cents / 1_000_000.0)
    } else {
        (cents / 100).toString()
    }
}