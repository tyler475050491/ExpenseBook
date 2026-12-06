package com.workbuddy.moneybook.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.workbuddy.moneybook.data.AppPrefs
import com.workbuddy.moneybook.data.Backup
import com.workbuddy.moneybook.data.LedgerRepository
import com.workbuddy.moneybook.model.Category
import com.workbuddy.moneybook.model.HomeData
import com.workbuddy.moneybook.model.MonthPoint
import com.workbuddy.moneybook.model.Overall
import com.workbuddy.moneybook.model.StatsData
import com.workbuddy.moneybook.model.TYPE_EXPENSE
import com.workbuddy.moneybook.model.Tx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

class LedgerViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = LedgerRepository(app)
    private val prefs = AppPrefs(app)

    val settings = prefs.settings

    private val monthFlow = MutableStateFlow(YearMonth.now())
    private val tickFlow = MutableStateFlow(0)
    private val statsTypeFlow = MutableStateFlow(TYPE_EXPENSE)

    val month: StateFlow<YearMonth> = monthFlow.asStateFlow()
    val statsType: StateFlow<Int> = statsTypeFlow.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    private fun notify(message: String) {
        _messages.tryEmit(message)
    }

    private fun bump() {
        tickFlow.value = tickFlow.value + 1
    }

    // ---------------- 明细 ----------------

    val home: StateFlow<HomeData> =
        combine(monthFlow, tickFlow, prefs.settings) { m, _, s -> m to s.budget }
            .map { (m, budget) -> repo.loadHome(m, budget) }
            .flowOn(Dispatchers.IO)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                HomeData(YearMonth.now(), 0, 0, emptyList(), 0, 0),
            )

    // ---------------- 汇总 ----------------

    val stats: StateFlow<StatsData> =
        combine(monthFlow, statsTypeFlow, tickFlow) { m, t, _ -> m to t }
            .map { (m, t) -> repo.loadStats(m, t) }
            .flowOn(Dispatchers.IO)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyStats(YearMonth.now(), TYPE_EXPENSE),
            )

    private fun emptyStats(m: YearMonth, t: Int) = StatsData(
        month = m,
        type = t,
        total = 0,
        count = 0,
        avgPerDay = 0,
        maxSingle = 0,
        catStats = emptyList(),
        trend = (5 downTo 0).map { MonthPoint(m.minusMonths(it.toLong()), 0, 0) },
    )

    // ---------------- 分类 / 概览 ----------------

    val categories: StateFlow<List<Category>> =
        tickFlow
            .map { repo.categories() }
            .flowOn(Dispatchers.IO)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val overall: StateFlow<Overall> =
        tickFlow
            .map { repo.overall() }
            .flowOn(Dispatchers.IO)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Overall())

    // ---------------- 月份切换 ----------------

    fun setMonth(value: YearMonth) {
        monthFlow.value = value
    }

    fun prevMonth() {
        monthFlow.value = monthFlow.value.minusMonths(1)
    }

    fun nextMonth() {
        monthFlow.value = monthFlow.value.plusMonths(1)
    }

    fun resetMonth() {
        monthFlow.value = YearMonth.now()
    }

    fun setStatsType(type: Int) {
        statsTypeFlow.value = type
    }

    // ---------------- 记账 ----------------

    fun saveTx(tx: Tx, onDone: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repo.saveTx(tx)
                bump()
                notify(if (tx.id == 0L) "已记一笔" else "已保存修改")
                launch(Dispatchers.Main) { onDone(true) }
            } catch (e: Exception) {
                launch(Dispatchers.Main) { onDone(false) }
            }
        }
    }

    fun deleteTx(tx: Tx) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteTx(tx.id)
            bump()
            notify("已删除这笔记录")
        }
    }

    // ---------------- 分类管理 ----------------

    fun addCategory(name: String, emoji: String, type: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.addCategory(name, emoji, type)
            bump()
            notify("分类「$name」已添加")
        }
    }

    fun updateCategory(id: Long, name: String, emoji: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.updateCategory(id, name, emoji)
            bump()
            notify("分类已更新")
        }
    }

    fun deleteCategory(id: Long, name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteCategory(id)
            bump()
            notify("分类「$name」已删除")
        }
    }

    fun categoryUsage(id: Long, onResult: (Int) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val n = repo.countTxOfCategory(id)
            launch(Dispatchers.Main) { onResult(n) }
        }
    }

    // ---------------- 设置 ----------------

    fun setThemeMode(mode: Int) = prefs.setThemeMode(mode)

    fun setBudget(cents: Long) = prefs.setBudget(cents)

    // ---------------- 导入 / 导出 ----------------

    fun exportJson(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val json = Backup.toJson(repo.categories(), repo.allTx())
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use {
                    it.write(json.toByteArray(Charsets.UTF_8))
                } ?: throw IllegalStateException("无法写入文件")
                notify("备份已导出")
            } catch (e: Exception) {
                notify("导出失败：${e.message}")
            }
        }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val csv = Backup.toCsv(repo.allTx())
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use {
                    it.write(csv.toByteArray(Charsets.UTF_8))
                } ?: throw IllegalStateException("无法写入文件")
                notify("明细已导出 CSV")
            } catch (e: Exception) {
                notify("导出失败：${e.message}")
            }
        }
    }

    fun importJson(uri: Uri, replace: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val text = getApplication<Application>().contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: throw IllegalStateException("无法读取文件")
                val parsed = Backup.parseJson(text)
                if (parsed.txs.isEmpty() && parsed.categories.isEmpty()) {
                    notify("文件里没有可导入的数据")
                    return@launch
                }
                if (replace) {
                    repo.clearAllData(keepCategories = false)
                }
                val idMap = HashMap<Long, Long>()
                parsed.categories.forEach { c ->
                    val newId = repo.findOrCreateCategory(c.name, c.emoji, c.type)
                    idMap[c.id] = newId
                }
                var count = 0
                parsed.txs.forEach { t ->
                    val newCatId = idMap[t.categoryId]
                        ?: if (t.categoryName.isNotBlank()) {
                            repo.findOrCreateCategory(t.categoryName, t.categoryEmoji, t.type)
                        } else -1L
                    repo.insertImported(t.amount, t.type, newCatId, t.note, t.occurredAt)
                    count++
                }
                bump()
                notify("导入完成，共 $count 笔")
            } catch (e: Exception) {
                notify("导入失败：${e.message}")
            }
        }
    }

    fun clearData() {
        viewModelScope.launch(Dispatchers.IO) {
            repo.clearAllData(keepCategories = true)
            bump()
            notify("已清空所有账目")
        }
    }

    fun allTxCount(onResult: (Int) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val n = repo.allTx().size
            launch(Dispatchers.Main) { onResult(n) }
        }
    }
}