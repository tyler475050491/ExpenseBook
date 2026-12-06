package com.workbuddy.moneybook.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workbuddy.moneybook.model.StatsData
import com.workbuddy.moneybook.model.TYPE_INCOME
import com.workbuddy.moneybook.ui.components.AmountText
import com.workbuddy.moneybook.ui.components.DonutChart
import com.workbuddy.moneybook.ui.components.EmojiBadge
import com.workbuddy.moneybook.ui.components.EmptyView
import com.workbuddy.moneybook.ui.components.MonthBar
import com.workbuddy.moneybook.ui.components.SectionCard
import com.workbuddy.moneybook.ui.components.ThinDivider
import com.workbuddy.moneybook.ui.components.TrendBars
import com.workbuddy.moneybook.ui.components.TypeToggle
import com.workbuddy.moneybook.ui.components.catColor
import com.workbuddy.moneybook.ui.theme.LocalLedgerColors
import com.workbuddy.moneybook.util.Money

@Composable
fun StatsScreen(
    data: StatsData,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onReset: () -> Unit,
    onTypeChange: (Int) -> Unit,
) {
    val ledger = LocalLedgerColors.current
    val isExpense = data.type != TYPE_INCOME
    val mainColor = if (isExpense) ledger.expense else ledger.income
    val typeWord = if (isExpense) "支出" else "收入"

    Column(Modifier.fillMaxSize()) {
        MonthBar(month = data.month, onPrev = onPrev, onNext = onNext, onReset = onReset, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(8.dp))
        TypeToggle(
            type = data.type,
            onChange = onTypeChange,
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 总览
            SectionCard(padding = 16) {
                Text(
                    text = "本月$typeWord",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                AmountText(cents = data.total, color = mainColor, integerSize = 30)
                Spacer(Modifier.height(14.dp))
                ThinDivider()
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    MiniStat("笔数", "${data.count} 笔", Modifier.weight(1f))
                    MiniStat("日均", Money.plain(data.avgPerDay), Modifier.weight(1f))
                    MiniStat("最大单笔", Money.plain(data.maxSingle), Modifier.weight(1f))
                }
            }

            if (data.total <= 0) {
                SectionCard {
                    EmptyView(
                        emoji = "📊",
                        title = "本月还没有${typeWord}记录",
                        subtitle = "记几笔账，这里会自动生成分类占比和月度趋势",
                    )
                }
            } else {
                // 分类占比
                SectionCard {
                    Text(
                        text = "分类占比",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DonutChart(
                            slices = data.catStats.mapIndexed { i, s -> s.total to catColor(i) },
                            centerTitle = typeWord,
                            centerValue = Money.plain(data.total),
                            size = 132,
                            ringWidth = 20f,
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            val top = data.catStats.take(5)
                            top.forEachIndexed { i, s ->
                                val percent = s.total.toFloat() / data.total.toFloat() * 100f
                                LegendRow(s.emoji, s.name, percent, catColor(i))
                            }
                            if (data.catStats.size > 5) {
                                val rest = data.catStats.drop(5).sumOf { it.total }
                                val percent = rest.toFloat() / data.total.toFloat() * 100f
                                LegendRow("…", "其他 ${data.catStats.size - 5} 类", percent, catColor(9))
                            }
                        }
                    }
                }

                // 排行
                SectionCard {
                    Text(
                        text = "分类排行",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(10.dp))
                    data.catStats.forEachIndexed { index, stat ->
                        if (index > 0) {
                            Spacer(Modifier.height(4.dp))
                            ThinDivider()
                            Spacer(Modifier.height(4.dp))
                        }
                        RankRow(
                            rank = index + 1,
                            emoji = stat.emoji,
                            name = stat.name,
                            count = stat.count,
                            total = stat.total,
                            percent = stat.total.toFloat() / data.total.toFloat(),
                            color = catColor(index),
                            amountColor = mainColor,
                        )
                    }
                }

                // 趋势
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "近 6 个月${typeWord}趋势",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "合计 " + Money.money(data.trend.sumOf { if (isExpense) it.expense else it.income }),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    TrendBars(
                        points = data.trend,
                        isExpense = isExpense,
                        modifier = Modifier.fillMaxWidth(),
                        barColor = mainColor.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(3.dp))
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LegendRow(emoji: String, name: String, percent: Float, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$emoji $name",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = String.format("%.0f%%", percent),
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun RankRow(
    rank: Int,
    emoji: String,
    name: String,
    count: Int,
    total: Long,
    percent: Float,
    color: androidx.compose.ui.graphics.Color,
    amountColor: androidx.compose.ui.graphics.Color,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$rank",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (rank <= 3) color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.width(16.dp),
            )
            EmojiBadge(emoji, 30)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$count 笔 · " + String.format("%.1f%%", percent * 100f),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = Money.money(total),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = amountColor,
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(percent.coerceIn(0f, 1f))
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
        }
    }
}