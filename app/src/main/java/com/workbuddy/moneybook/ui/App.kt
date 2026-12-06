package com.workbuddy.moneybook.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.workbuddy.moneybook.model.Settings
import com.workbuddy.moneybook.model.THEME_DARK
import com.workbuddy.moneybook.model.THEME_LIGHT
import com.workbuddy.moneybook.model.Tx
import com.workbuddy.moneybook.ui.screens.AboutScreen
import com.workbuddy.moneybook.ui.screens.CategoryScreen
import com.workbuddy.moneybook.ui.screens.EditTxScreen
import com.workbuddy.moneybook.ui.screens.HelpScreen
import com.workbuddy.moneybook.ui.screens.HomeScreen
import com.workbuddy.moneybook.ui.screens.MineScreen
import com.workbuddy.moneybook.ui.screens.StatsScreen
import com.workbuddy.moneybook.ui.theme.MoneyBookTheme
import com.workbuddy.moneybook.util.Dates
import java.time.YearMonth

private enum class Page { Tabs, Edit, Categories, About, Help }

@Composable
fun MoneyBookApp(vm: LedgerViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val dark = when (settings.themeMode) {
        THEME_LIGHT -> false
        THEME_DARK -> true
        else -> isSystemInDarkTheme()
    }
    MoneyBookTheme(darkTheme = dark) {
        LedgerRoot(vm, settings)
    }
}

@Composable
private fun LedgerRoot(vm: LedgerViewModel, settings: Settings) {
    val context = LocalContext.current
    val home by vm.home.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val overall by vm.overall.collectAsStateWithLifecycle()
    val month by vm.month.collectAsStateWithLifecycle()

    var page by remember { mutableStateOf(Page.Tabs) }
    var tab by remember { mutableStateOf(0) }
    var editing by remember { mutableStateOf<Tx?>(null) }

    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler(enabled = page != Page.Tabs || tab != 0) {
        if (page != Page.Tabs) {
            page = Page.Tabs
            editing = null
        } else {
            tab = 0
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (page == Page.Tabs) {
                BottomBar(selected = tab, onSelect = { tab = it })
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (page) {
                Page.Tabs -> when (tab) {
                    0 -> HomeScreen(
                        data = home,
                        onPrev = vm::prevMonth,
                        onNext = vm::nextMonth,
                        onReset = vm::resetMonth,
                        onAdd = {
                            editing = null
                            page = Page.Edit
                        },
                        onEdit = { tx ->
                            editing = tx
                            page = Page.Edit
                        },
                        onDelete = vm::deleteTx,
                    )

                    1 -> StatsScreen(
                        data = stats,
                        onPrev = vm::prevMonth,
                        onNext = vm::nextMonth,
                        onReset = vm::resetMonth,
                        onTypeChange = vm::setStatsType,
                    )

                    else -> MineScreen(
                        settings = settings,
                        overall = overall,
                        onOpenCategories = { page = Page.Categories },
                        onOpenAbout = { page = Page.About },
                        onOpenHelp = { page = Page.Help },
                        onExportJson = vm::exportJson,
                        onExportCsv = vm::exportCsv,
                        onImportJson = { uri, replace -> vm.importJson(uri, replace) },
                        onSetTheme = vm::setThemeMode,
                        onSetBudget = vm::setBudget,
                        onClearData = vm::clearData,
                    )
                }

                Page.Edit -> EditTxScreen(
                    allCategories = categories,
                    editing = editing,
                    defaultMonth = month,
                    onBack = {
                        page = Page.Tabs
                        editing = null
                    },
                    onSubmit = { tx ->
                        vm.saveTx(tx) { ok ->
                            if (ok) {
                                page = Page.Tabs
                                editing = null
                            }
                        }
                        vm.setMonth(YearMonth.from(Dates.millisToDate(tx.occurredAt)))
                    },
                    onDelete = { tx -> vm.deleteTx(tx) },
                )

                Page.Categories -> CategoryScreen(
                    categories = categories,
                    onBack = { page = Page.Tabs },
                    onAdd = { name, emoji, type -> vm.addCategory(name, emoji, type) },
                    onUpdate = { id, name, emoji -> vm.updateCategory(id, name, emoji) },
                    onDelete = { cat -> vm.deleteCategory(cat.id, cat.name) },
                    onUsageCheck = { id, cb -> vm.categoryUsage(id, cb) },
                )

                Page.About -> AboutScreen(onBack = { page = Page.Tabs })
                Page.Help -> HelpScreen(onBack = { page = Page.Tabs })
            }
        }
    }
}

@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val labels = listOf("明细", "汇总", "我的")
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 10.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(58.dp),
        ) {
            labels.forEachIndexed { index, label ->
                val active = index == selected
                val tint = if (active) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    TabIcon(index = index, color = tint)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        color = tint,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

/** 底部导航图标：矢量手绘，避免不同机型 emoji 字体风格不一致 */
@Composable
private fun TabIcon(index: Int, color: androidx.compose.ui.graphics.Color) {
    androidx.compose.foundation.Canvas(
        modifier = Modifier.size(21.dp),
    ) {
        val w = size.width
        val h = size.height
        val sw = w * 0.095f
        when (index) {
            0 -> {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.2f, h * 0.1f)
                    lineTo(w * 0.8f, h * 0.1f)
                    lineTo(w * 0.8f, h * 0.9f)
                    lineTo(w * 0.65f, h * 0.79f)
                    lineTo(w * 0.5f, h * 0.9f)
                    lineTo(w * 0.35f, h * 0.79f)
                    lineTo(w * 0.2f, h * 0.9f)
                    close()
                }
                drawPath(
                    path = path,
                    color = color,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = sw,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round,
                    ),
                )
                drawLine(
                    color, androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.34f),
                    androidx.compose.ui.geometry.Offset(w * 0.65f, h * 0.34f), sw,
                    androidx.compose.ui.graphics.StrokeCap.Round,
                )
                drawLine(
                    color, androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.52f),
                    androidx.compose.ui.geometry.Offset(w * 0.56f, h * 0.52f), sw,
                    androidx.compose.ui.graphics.StrokeCap.Round,
                )
            }

            1 -> {
                drawLine(
                    color, androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.78f),
                    androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.52f), sw * 1.5f,
                    androidx.compose.ui.graphics.StrokeCap.Round,
                )
                drawLine(
                    color, androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.78f),
                    androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.26f), sw * 1.5f,
                    androidx.compose.ui.graphics.StrokeCap.Round,
                )
                drawLine(
                    color, androidx.compose.ui.geometry.Offset(w * 0.7f, h * 0.78f),
                    androidx.compose.ui.geometry.Offset(w * 0.7f, h * 0.42f), sw * 1.5f,
                    androidx.compose.ui.graphics.StrokeCap.Round,
                )
            }

            else -> {
                drawCircle(
                    color = color,
                    radius = w * 0.17f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.31f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = sw),
                )
                drawArc(
                    color = color,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.2f, h * 0.52f),
                    size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.44f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = sw,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    ),
                )
            }
        }
    }
}