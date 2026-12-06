package com.workbuddy.moneybook.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workbuddy.moneybook.model.DayGroup
import com.workbuddy.moneybook.model.HomeData
import com.workbuddy.moneybook.model.TYPE_INCOME
import com.workbuddy.moneybook.model.Tx
import com.workbuddy.moneybook.ui.components.AmountText
import com.workbuddy.moneybook.ui.components.ConfirmDialog
import com.workbuddy.moneybook.ui.components.EmojiBadge
import com.workbuddy.moneybook.ui.components.EmptyView
import com.workbuddy.moneybook.ui.components.MonthBar
import com.workbuddy.moneybook.ui.components.SectionCard
import com.workbuddy.moneybook.ui.theme.LocalLedgerColors
import com.workbuddy.moneybook.util.Dates
import com.workbuddy.moneybook.util.Money
import java.time.YearMonth

@Composable
fun HomeScreen(
    data: HomeData,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onReset: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Tx) -> Unit,
    onDelete: (Tx) -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<Tx?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            MonthBar(
                month = data.month,
                onPrev = onPrev,
                onNext = onNext,
                onReset = onReset,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(Modifier.height(8.dp))
            SummaryCard(
                data = data,
                modifier = Modifier.padding(horizontal = 14.dp),
                onBudgetClick = onReset,
            )
            Spacer(Modifier.height(10.dp))
            if (data.days.isEmpty()) {
                EmptyView(
                    emoji = "🧾",
                    title = "本月还没有记账",
                    subtitle = "点右下角「记一笔」，随手记下每一笔支出",
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 2.dp,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    data.days.forEach { day ->
                        item(key = "day-${day.date}") { DayHeader(day) }
                        items(day.items.size, key = { day.items[it].id }) { index ->
                            val tx = day.items[index]
                            TxRow(
                                tx = tx,
                                onClick = { onEdit(tx) },
                                onLongClick = { pendingDelete = tx },
                            )
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAdd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp),
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = {
                Text(
                    "+",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            },
            text = {
                Text(
                    "记一笔",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            },
        )
    }

    pendingDelete?.let { tx ->
        ConfirmDialog(
            title = "删除这笔记录？",
            message = "${tx.categoryEmoji} ${tx.categoryName}  ${Money.money(tx.amount)}" +
                if (tx.note.isNotBlank()) "\n备注：${tx.note}" else "",
            confirmText = "删除",
            danger = true,
            onConfirm = { onDelete(tx) },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun SummaryCard(data: HomeData, modifier: Modifier = Modifier, onBudgetClick: () -> Unit) {
    val ledger = LocalLedgerColors.current
    SectionCard(modifier = modifier, padding = 16) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "本月支出",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(3.dp))
                AmountText(cents = data.expense, color = ledger.expense, integerSize = 30)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "收入  " + Money.money(data.income),
                    fontSize = 12.sp,
                    color = ledger.income,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "结余  " + Money.money(data.balance),
                    fontSize = 12.sp,
                    color = if (data.balance < 0) ledger.expense
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        if (data.budget > 0) {
            val used = (data.expense.toFloat() / data.budget.toFloat()).coerceIn(0f, 1f)
            val over = data.expense > data.budget
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "预算 " + Money.money(data.budget),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (over) "已超支 " + Money.money(data.expense - data.budget)
                    else "剩余 " + Money.money(data.budget - data.expense),
                    fontSize = 11.sp,
                    color = if (over) ledger.expense else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(used)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (over) ledger.expense else MaterialTheme.colorScheme.primary),
                )
            }
        } else {
            Text(
                text = "未设置月度预算，去「我的 → 月度预算」设置一个吧",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickableRow(onBudgetClick),
            )
        }
    }
}

private fun Modifier.clickableRow(onClick: () -> Unit): Modifier =
    this.clickable(onClick = onClick)

@Composable
private fun DayHeader(day: DayGroup) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val relative = Dates.relativeDay(day.date)
        Text(
            text = relative ?: Dates.dayLabel(day.date),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (relative != null) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = Dates.dayLabel(day.date),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            )
        }
        Spacer(Modifier.weight(1f))
        if (day.income > 0) {
            Text(
                text = "收 " + Money.plain(day.income),
                fontSize = 11.sp,
                color = LocalLedgerColors.current.income,
            )
            Spacer(Modifier.width(8.dp))
        }
        if (day.expense > 0) {
            Text(
                text = "支 " + Money.plain(day.expense),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TxRow(tx: Tx, onClick: () -> Unit, onLongClick: () -> Unit) {
    val ledger = LocalLedgerColors.current
    val isIncome = tx.type == TYPE_INCOME
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EmojiBadge(tx.categoryEmoji, 40)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = tx.categoryName,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = if (tx.note.isBlank()) Dates.timeText(tx.occurredAt)
                else "${tx.note} · ${Dates.timeText(tx.occurredAt)}",
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = Money.signed(tx.amount, tx.type),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isIncome) ledger.income else ledger.expense,
        )
    }
}