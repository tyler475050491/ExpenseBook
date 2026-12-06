package com.workbuddy.moneybook.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workbuddy.moneybook.model.Category
import com.workbuddy.moneybook.model.TYPE_EXPENSE
import com.workbuddy.moneybook.model.Tx
import com.workbuddy.moneybook.ui.components.BackHeader
import com.workbuddy.moneybook.ui.components.ConfirmDialog
import com.workbuddy.moneybook.ui.components.TypeToggle
import com.workbuddy.moneybook.ui.theme.LocalLedgerColors
import com.workbuddy.moneybook.util.Dates
import com.workbuddy.moneybook.util.Money
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTxScreen(
    allCategories: List<Category>,
    editing: Tx?,
    defaultMonth: YearMonth,
    onBack: () -> Unit,
    onSubmit: (Tx) -> Unit,
    onDelete: (Tx) -> Unit,
) {
    var type by remember { mutableStateOf(editing?.type ?: TYPE_EXPENSE) }
    var input by remember { mutableStateOf(editing?.let { Money.toInput(it.amount) } ?: "") }
    var categoryId by remember { mutableStateOf(editing?.categoryId ?: -1L) }
    var date by remember {
        mutableStateOf(
            editing?.let { Dates.millisToDate(it.occurredAt) }
                ?: if (defaultMonth == YearMonth.now()) LocalDate.now()
                else defaultMonth.atDay(1)
        )
    }
    var note by remember { mutableStateOf(editing?.note ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val cats = allCategories.filter { it.type == type }
    LaunchedEffect(type, allCategories.size) {
        if (cats.none { it.id == categoryId }) {
            categoryId = cats.firstOrNull()?.id ?: -1L
        }
    }

    val ledger = LocalLedgerColors.current
    val amountColor = if (type == 1) ledger.income else ledger.expense

    Column(Modifier.fillMaxSize()) {
        BackHeader(
            title = if (editing == null) "记一笔" else "编辑记录",
            onBack = onBack,
            action = {
                if (editing != null) {
                    Text(
                        text = "删除",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showDelete = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            },
        )

        Column(Modifier.padding(horizontal = 16.dp)) {
            TypeToggle(type = type, onChange = { type = it }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))

            // 金额显示
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "¥",
                    fontSize = 20.sp,
                    color = amountColor,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 6.dp, end = 4.dp),
                )
                val shown = if (input.isBlank()) "0.00" else input
                Text(
                    text = shown,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (input.isBlank()) amountColor.copy(alpha = 0.45f) else amountColor,
                )
                Spacer(Modifier.weight(1f))
                if (error != null) {
                    Text(text = error!!, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                }
            }

            // 分类网格
            if (cats.isEmpty()) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = "还没有${if (type == 0) "支出" else "收入"}分类，去「我的 → 分类管理」添加",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 6.dp),
                ) {
                    items(cats.size) { index ->
                        val c = cats[index]
                        CategoryCell(
                            category = c,
                            selected = c.id == categoryId,
                            onClick = {
                                categoryId = c.id
                                error = null
                            },
                        )
                    }
                }
            }

            // 日期与备注
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ChipItem(
                    label = "日期",
                    value = Dates.relativeDay(date) ?: "${date.monthValue}月${date.dayOfMonth}日",
                    modifier = Modifier.weight(1f),
                    onClick = { showDatePicker = true },
                )
                ChipItem(
                    label = "备注",
                    value = note.ifBlank { "添加备注" },
                    modifier = Modifier.weight(1f),
                    muted = note.isBlank(),
                    onClick = { showNoteDialog = true },
                )
            }
            Spacer(Modifier.height(10.dp))

            // 数字键盘
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(".", "0", "⌫"),
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                keys.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { key ->
                            KeyButton(key, Modifier.weight(1f)) {
                                error = null
                                input = applyKey(input, key)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    val cents = Money.parseInput(input)
                    when {
                        cents <= 0 -> error = "请输入金额"
                        categoryId <= 0 -> error = "请选择分类"
                        else -> {
                            val occurred = if (date == LocalDate.now()) {
                                System.currentTimeMillis()
                            } else {
                                date.atTime(LocalTime.NOON)
                                    .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                            }
                            onSubmit(
                                Tx(
                                    id = editing?.id ?: 0L,
                                    amount = cents,
                                    type = type,
                                    categoryId = categoryId,
                                    note = note.trim(),
                                    occurredAt = occurred,
                                )
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(if (editing == null) "保存" else "保存修改", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(14.dp))
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { ms ->
                        date = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            },
        ) {
            DatePicker(state = pickerState, showModeToggle = false)
        }
    }

    if (showNoteDialog) {
        var temp by remember { mutableStateOf(note) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("备注", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                OutlinedTextField(
                    value = temp,
                    onValueChange = { if (it.length <= 60) temp = it },
                    placeholder = { Text("例如：和朋友吃火锅", fontSize = 14.sp) },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    note = temp.trim()
                    showNoteDialog = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("取消") }
            },
        )
    }

    if (showDelete && editing != null) {
        ConfirmDialog(
            title = "删除这笔记录？",
            message = "删除后不可恢复",
            confirmText = "删除",
            danger = true,
            onConfirm = {
                onDelete(editing)
                onBack()
            },
            onDismiss = { showDelete = false },
        )
    }
}

private fun applyKey(input: String, key: String): String {
    return when (key) {
        "⌫" -> if (input.isNotEmpty()) input.dropLast(1) else ""
        "." -> if (input.contains(".")) input else if (input.isEmpty()) "0." else "$input."
        else -> {
            val dot = input.indexOf('.')
            if (dot >= 0 && input.length - dot > 2) return input
            if (dot < 0 && input.length >= 8) return input
            if (input == "0") key else input + key
        }
    }
}

@Composable
private fun CategoryCell(category: Category, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
                .border(
                    width = if (selected) 1.6.dp else 0.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = category.emoji, fontSize = 21.sp)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = category.name,
            fontSize = 11.sp,
            maxLines = 1,
            color = if (selected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun KeyButton(key: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = key,
            fontSize = if (key == "⌫") 18.sp else 21.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ChipItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    muted: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            maxLines = 1,
            color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}