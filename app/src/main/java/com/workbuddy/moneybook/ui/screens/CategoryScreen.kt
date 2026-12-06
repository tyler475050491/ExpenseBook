package com.workbuddy.moneybook.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workbuddy.moneybook.model.Category
import com.workbuddy.moneybook.model.TYPE_EXPENSE
import com.workbuddy.moneybook.ui.components.BackHeader
import com.workbuddy.moneybook.ui.components.ConfirmDialog
import com.workbuddy.moneybook.ui.components.EmojiBadge
import com.workbuddy.moneybook.ui.components.TypeToggle
import com.workbuddy.moneybook.ui.components.ThinDivider

private val emojiPalette = listOf(
    "🍚", "🥬", "🥡", "☕", "🍻", "🍰", "🍜", "🍖", "🍎", "🧊",
    "🚌", "🚇", "🚕", "🚗", "⛽", "🅿️", "✈️", "🚄", "🚲", "🛵",
    "🛒", "👕", "👟", "💄", "💍", "👜", "👓", "🧴", "🎁", "🧸",
    "🏠", "💡", "🚿", "🛋", "🧹", "🏢", "🔧", "📦", "🗂", "📄",
    "📱", "💻", "🎧", "📷", "🔌", "🖨", "💾", "⌚", "🖥", "🎮",
    "🎬", "🎤", "🎨", "🎳", "🎯", "🏸", "🏃", "🏊", "🚴", "⚽",
    "💊", "🏥", "🦷", "📚", "✏️", "🎓", "👶", "👴", "🐶", "🐱",
    "🧧", "💰", "🏆", "💼", "📈", "💵", "↩️", "💳", "🧾", "❤️",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    categories: List<Category>,
    onBack: () -> Unit,
    onAdd: (String, String, Int) -> Unit,
    onUpdate: (Long, String, String) -> Unit,
    onDelete: (Category) -> Unit,
    onUsageCheck: (Long, (Int) -> Unit) -> Unit,
) {
    var type by remember { mutableStateOf(TYPE_EXPENSE) }
    var editorTarget by remember { mutableStateOf<Category?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Category?>(null) }
    var usage by remember { mutableStateOf<Int?>(null) }

    val list = categories.filter { it.type == type }

    LaunchedEffect(pendingDelete) {
        val target = pendingDelete
        usage = null
        if (target != null) {
            onUsageCheck(target.id) { usage = it }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            BackHeader(title = "分类管理", onBack = onBack)
            TypeToggle(
                type = type,
                onChange = { type = it },
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "共 ${list.size} 个${if (type == TYPE_EXPENSE) "支出" else "收入"}分类，点击可改名或换图标",
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 14.dp, end = 14.dp, bottom = 96.dp
                ),
            ) {
                items(list.size) { index ->
                    val cat = list[index]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable {
                                editorTarget = cat
                                showEditor = true
                            }
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        EmojiBadge(cat.emoji, 38)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = cat.name,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "编辑",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = {
                editorTarget = null
                showEditor = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp),
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Text("+", fontSize = 20.sp, color = MaterialTheme.colorScheme.onPrimary) },
            text = {
                Text(
                    "新增分类",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            },
        )
    }

    if (showEditor) {
        CategoryEditor(
            target = editorTarget,
            type = type,
            onDismiss = { showEditor = false },
            onSave = { name, emoji ->
                if (editorTarget == null) onAdd(name, emoji, type)
                else onUpdate(editorTarget!!.id, name, emoji)
                showEditor = false
            },
            onDelete = {
                pendingDelete = editorTarget
                showEditor = false
            },
        )
    }

    pendingDelete?.let { target ->
        ConfirmDialog(
            title = "删除分类「${target.name}」？",
            message = when {
                usage == null -> "正在统计该分类下的记录…"
                usage!! > 0 -> "该分类下有 ${usage} 笔记录，删除后这些记录会显示为「未分类」，账目本身不会丢失。"
                else -> "该分类下暂无记录，可以放心删除。"
            },
            confirmText = "删除",
            danger = true,
            onConfirm = { onDelete(target) },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun CategoryEditor(
    target: Category?,
    type: Int,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onDelete: () -> Unit,
) {
    var name by remember { mutableStateOf(target?.name ?: "") }
    var emoji by remember { mutableStateOf(target?.emoji ?: emojiPalette.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (target == null) "新增分类" else "编辑分类",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = emoji, fontSize = 24.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 8) name = it },
                        placeholder = { Text("分类名称") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "选择图标",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(8),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(emojiPalette.size) { index ->
                        val e = emojiPalette[index]
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (e == emoji) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface
                                )
                                .clickable { emoji = e },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = e, fontSize = 18.sp)
                        }
                    }
                }
                if (target != null) {
                    Spacer(Modifier.height(10.dp))
                    ThinDivider()
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "删除这个分类",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onDelete() }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onSave(name.trim(), emoji) },
                enabled = name.isNotBlank(),
            ) { Text("保存", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}