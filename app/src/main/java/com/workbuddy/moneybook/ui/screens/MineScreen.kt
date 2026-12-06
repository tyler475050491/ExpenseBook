package com.workbuddy.moneybook.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workbuddy.moneybook.model.Overall
import com.workbuddy.moneybook.model.Settings
import com.workbuddy.moneybook.model.THEME_DARK
import com.workbuddy.moneybook.model.THEME_LIGHT
import com.workbuddy.moneybook.model.THEME_SYSTEM
import com.workbuddy.moneybook.ui.components.ConfirmDialog
import com.workbuddy.moneybook.ui.components.SectionCard
import com.workbuddy.moneybook.ui.components.SettingRow
import com.workbuddy.moneybook.ui.theme.LocalLedgerColors
import com.workbuddy.moneybook.util.Money
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun MineScreen(
    settings: Settings,
    overall: Overall,
    onOpenCategories: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenHelp: () -> Unit,
    onExportJson: (Uri) -> Unit,
    onExportCsv: (Uri) -> Unit,
    onImportJson: (Uri, Boolean) -> Unit,
    onSetTheme: (Int) -> Unit,
    onSetBudget: (Long) -> Unit,
    onClearData: () -> Unit,
) {
    var showBudget by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showClear by remember { mutableStateOf(false) }
    var showImportMode by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<Uri?>(null) }

    val dateTag = remember {
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"))
    }
    val monthTag = remember {
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"))
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { onExportJson(it) } }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> uri?.let { onExportCsv(it) } }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingImport = uri
            showImportMode = true
        }
    }

    val ledger = LocalLedgerColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Spacer(Modifier.height(8.dp))

        // 概览卡片
        SectionCard(padding = 18) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "🧾", fontSize = 24.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "我的账本",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "记录每一笔，看清每分钱",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${overall.txCount}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text("累计笔数", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${overall.dayCount}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text("记账天数", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = overall.sinceText(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text("起始月份", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // 记账设置
        SectionCard(padding = 0) {
            GroupTitle("记账设置")
            SettingRow(
                title = "分类管理",
                subtitle = "自定义每个分类的名称与图标",
                onClick = onOpenCategories,
            )
            SettingRow(
                title = "月度预算",
                trailing = if (settings.budget > 0) Money.money(settings.budget) else "未设置",
                onClick = { showBudget = true },
            )
            SettingRow(
                title = "主题外观",
                trailing = when (settings.themeMode) {
                    THEME_LIGHT -> "浅色"
                    THEME_DARK -> "深色"
                    else -> "跟随系统"
                },
                showDivider = false,
                onClick = { showTheme = true },
            )
        }

        // 数据管理
        SectionCard(padding = 0) {
            GroupTitle("数据管理")
            SettingRow(
                title = "导出备份（JSON）",
                subtitle = "完整保存分类与全部账目，可再导入恢复",
                onClick = { exportJsonLauncher.launch("记账备份_$dateTag.json") },
            )
            SettingRow(
                title = "导出明细（CSV）",
                subtitle = "可用 Excel / WPS 打开查看",
                onClick = { exportCsvLauncher.launch("记账明细_$monthTag.csv") },
            )
            SettingRow(
                title = "导入备份（JSON）",
                subtitle = "从备份文件恢复账目，支持合并或覆盖",
                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
            )
            SettingRow(
                title = "清空所有账目",
                subtitle = "仅清空记账数据，分类保留",
                danger = true,
                showDivider = false,
                onClick = { showClear = true },
            )
        }

        // 关于
        SectionCard(padding = 0) {
            GroupTitle("关于")
            SettingRow(title = "使用说明", onClick = onOpenHelp)
            SettingRow(title = "关于软件", trailing = "v1.0.0", showDivider = false, onClick = onOpenAbout)
        }

        Text(
            text = "手机记账 v1.0.0 · 数据全部保存在本机",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }

    if (showBudget) {
        var text by remember { mutableStateOf(if (settings.budget > 0) Money.toInput(settings.budget) else "") }
        AlertDialog(
            onDismissRequest = { showBudget = false },
            title = { Text("月度预算", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    Text(
                        text = "设置后，明细页会显示本月预算使用进度。填 0 表示关闭预算。",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = text,
                        onValueChange = { v ->
                            if (v.count { it == '.' } <= 1 && v.all { it.isDigit() || it == '.' }) text = v
                        },
                        prefix = { Text("¥") },
                        placeholder = { Text("例如 3000") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSetBudget(Money.parseInput(text))
                    showBudget = false
                }) { Text("保存") }
            },
            dismissButton = { TextButton(onClick = { showBudget = false }) { Text("取消") } },
        )
    }

    if (showTheme) {
        AlertDialog(
            onDismissRequest = { showTheme = false },
            title = { Text("主题外观", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    ThemeOption("跟随系统", settings.themeMode == THEME_SYSTEM) {
                        onSetTheme(THEME_SYSTEM); showTheme = false
                    }
                    ThemeOption("浅色", settings.themeMode == THEME_LIGHT) {
                        onSetTheme(THEME_LIGHT); showTheme = false
                    }
                    ThemeOption("深色", settings.themeMode == THEME_DARK) {
                        onSetTheme(THEME_DARK); showTheme = false
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTheme = false }) { Text("关闭") } },
        )
    }

    if (showClear) {
        ConfirmDialog(
            title = "清空所有账目？",
            message = "共 ${overall.txCount} 笔记录将被删除且无法恢复。建议先导出一份 JSON 备份。",
            confirmText = "确认清空",
            danger = true,
            onConfirm = onClearData,
            onDismiss = { showClear = false },
        )
    }

    if (showImportMode) {
        AlertDialog(
            onDismissRequest = {
                showImportMode = false
                pendingImport = null
            },
            title = { Text("选择导入方式", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    Text(
                        text = "合并：保留现有账目，把备份里的记录追加进来（可能产生重复）。\n覆盖：先清空现有账目与分类，再完整导入备份。",
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingImport?.let { onImportJson(it, true) }
                    showImportMode = false
                    pendingImport = null
                }) { Text("覆盖导入", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        pendingImport?.let { onImportJson(it, false) }
                        showImportMode = false
                        pendingImport = null
                    }) { Text("合并导入") }
                    TextButton(onClick = {
                        showImportMode = false
                        pendingImport = null
                    }) { Text("取消") }
                }
            },
        )
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text = text,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, top = 13.dp, bottom = 3.dp),
    )
}

@Composable
private fun ThemeOption(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            fontSize = 14.5.sp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Text(text = "✓", fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
        }
    }
}