package com.workbuddy.moneybook.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.workbuddy.moneybook.model.Category
import com.workbuddy.moneybook.model.CatStat
import com.workbuddy.moneybook.model.DayGroup
import com.workbuddy.moneybook.model.DefaultCategories
import com.workbuddy.moneybook.model.HomeData
import com.workbuddy.moneybook.model.MonthPoint
import com.workbuddy.moneybook.model.Overall
import com.workbuddy.moneybook.model.StatsData
import com.workbuddy.moneybook.model.TYPE_EXPENSE
import com.workbuddy.moneybook.model.TYPE_INCOME
import com.workbuddy.moneybook.model.Tx
import com.workbuddy.moneybook.util.Dates
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

private const val DB_NAME = "moneybook.db"
private const val DB_VERSION = 1

class LedgerDb(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE category(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                emoji TEXT NOT NULL,
                type INTEGER NOT NULL,
                sort INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE tx(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                amount INTEGER NOT NULL,
                type INTEGER NOT NULL,
                category_id INTEGER NOT NULL DEFAULT -1,
                note TEXT NOT NULL DEFAULT '',
                occurred_at INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_tx_time ON tx(occurred_at)")
        seed(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 后续版本升级在这里做表结构迁移
    }

    private fun seed(db: SQLiteDatabase) {
        DefaultCategories.expense.forEachIndexed { index, s ->
            insertCategory(db, s.name, s.emoji, TYPE_EXPENSE, index)
        }
        DefaultCategories.income.forEachIndexed { index, s ->
            insertCategory(db, s.name, s.emoji, TYPE_INCOME, index)
        }
    }

    private fun insertCategory(db: SQLiteDatabase, name: String, emoji: String, type: Int, sort: Int) {
        val cv = ContentValues().apply {
            put("name", name)
            put("emoji", emoji)
            put("type", type)
            put("sort", sort)
        }
        db.insert("category", null, cv)
    }
}

class LedgerRepository(context: Context) {

    private val helper = LedgerDb(context)
    private val read get() = helper.readableDatabase
    private val write get() = helper.writableDatabase

    // ---------------- 分类 ----------------

    fun categories(): List<Category> {
        val list = ArrayList<Category>()
        read.rawQuery(
            "SELECT id,name,emoji,type,sort FROM category ORDER BY type ASC, sort ASC, id ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(Category(c.getLong(0), c.getString(1), c.getString(2), c.getInt(3), c.getInt(4)))
            }
        }
        return list
    }

    fun addCategory(name: String, emoji: String, type: Int): Long {
        val maxSort = read.rawQuery(
            "SELECT IFNULL(MAX(sort),0) FROM category WHERE type=?", arrayOf(type.toString())
        ).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val cv = ContentValues().apply {
            put("name", name)
            put("emoji", emoji)
            put("type", type)
            put("sort", maxSort + 1)
        }
        return write.insert("category", null, cv)
    }

    fun updateCategory(id: Long, name: String, emoji: String) {
        val cv = ContentValues().apply {
            put("name", name)
            put("emoji", emoji)
        }
        write.update("category", cv, "id=?", arrayOf(id.toString()))
    }

    /** 删除分类，其下流水置为“未分类”，避免数据丢失 */
    fun deleteCategory(id: Long) {
        write.beginTransaction()
        try {
            write.update("tx", ContentValues().apply { put("category_id", -1) }, "category_id=?", arrayOf(id.toString()))
            write.delete("category", "id=?", arrayOf(id.toString()))
            write.setTransactionSuccessful()
        } finally {
            write.endTransaction()
        }
    }

    fun countTxOfCategory(id: Long): Int {
        return read.rawQuery("SELECT COUNT(*) FROM tx WHERE category_id=?", arrayOf(id.toString())).use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    // ---------------- 流水 ----------------

    fun saveTx(tx: Tx): Long {
        val now = System.currentTimeMillis()
        val cv = ContentValues().apply {
            put("amount", tx.amount)
            put("type", tx.type)
            put("category_id", tx.categoryId)
            put("note", tx.note)
            put("occurred_at", tx.occurredAt)
            put("updated_at", now)
        }
        return if (tx.id == 0L) {
            cv.put("created_at", now)
            write.insert("tx", null, cv)
        } else {
            write.update("tx", cv, "id=?", arrayOf(tx.id.toString()))
            tx.id
        }
    }

    fun deleteTx(id: Long) {
        write.delete("tx", "id=?", arrayOf(id.toString()))
    }

    fun clearAllData(keepCategories: Boolean = true) {
        write.beginTransaction()
        try {
            write.delete("tx", null, null)
            if (!keepCategories) write.delete("category", null, null)
            write.setTransactionSuccessful()
        } finally {
            write.endTransaction()
        }
    }

    private fun monthRange(month: YearMonth): Pair<Long, Long> {
        val zone = ZoneId.systemDefault()
        val start = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val end = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return start to end
    }

    private fun queryTx(start: Long, end: Long): List<Tx> {
        val list = ArrayList<Tx>()
        read.rawQuery(
            """
            SELECT t.id, t.amount, t.type, t.category_id, t.note, t.occurred_at,
                   IFNULL(c.name,''), IFNULL(c.emoji,'')
            FROM tx t LEFT JOIN category c ON c.id = t.category_id
            WHERE t.occurred_at >= ? AND t.occurred_at < ?
            ORDER BY t.occurred_at DESC, t.id DESC
            """.trimIndent(),
            arrayOf(start.toString(), end.toString())
        ).use { c ->
            while (c.moveToNext()) {
                val catName = c.getString(6)
                val catEmoji = c.getString(7)
                list.add(
                    Tx(
                        id = c.getLong(0),
                        amount = c.getLong(1),
                        type = c.getInt(2),
                        categoryId = c.getLong(3),
                        categoryName = if (catName.isBlank()) "未分类" else catName,
                        categoryEmoji = if (catEmoji.isBlank()) "❓" else catEmoji,
                        note = c.getString(4),
                        occurredAt = c.getLong(5),
                    )
                )
            }
        }
        return list
    }

    fun loadHome(month: YearMonth, budget: Long): HomeData {
        val (start, end) = monthRange(month)
        val all = queryTx(start, end)
        var expense = 0L
        var income = 0L
        all.forEach {
            if (it.type == TYPE_INCOME) income += it.amount else expense += it.amount
        }
        val groups = LinkedHashMap<LocalDate, MutableList<Tx>>()
        all.forEach { tx ->
            val date = Dates.millisToDate(tx.occurredAt)
            groups.getOrPut(date) { ArrayList() }.add(tx)
        }
        val days = groups.map { (date, items) ->
            var dExp = 0L
            var dInc = 0L
            items.forEach { if (it.type == TYPE_INCOME) dInc += it.amount else dExp += it.amount }
            DayGroup(date, dExp, dInc, items)
        }
        return HomeData(month, expense, income, days, all.size, budget)
    }

    fun loadStats(month: YearMonth, type: Int): StatsData {
        val (start, end) = monthRange(month)
        val all = queryTx(start, end).filter { it.type == type }
        var total = 0L
        var maxSingle = 0L
        val byCat = LinkedHashMap<Long, CatStat>()
        all.forEach { tx ->
            total += tx.amount
            if (tx.amount > maxSingle) maxSingle = tx.amount
            val old = byCat[tx.categoryId]
            byCat[tx.categoryId] = CatStat(
                categoryId = tx.categoryId,
                name = tx.categoryName,
                emoji = tx.categoryEmoji,
                total = (old?.total ?: 0L) + tx.amount,
                count = (old?.count ?: 0) + 1,
            )
        }
        val catStats = byCat.values.sortedByDescending { it.total }
        val divisor = if (month == YearMonth.now()) LocalDate.now().dayOfMonth else month.lengthOfMonth()
        val avg = if (all.isEmpty()) 0L else total / divisor.coerceAtLeast(1)

        // 近 6 个月趋势
        val trendStart = month.minusMonths(5)
        val trendList = queryTrend(Dates.startOfDayMillis(trendStart.atDay(1)), end)

        return StatsData(
            month = month,
            type = type,
            total = total,
            count = all.size,
            avgPerDay = avg,
            maxSingle = maxSingle,
            catStats = catStats,
            trend = trendList,
        )
    }

    private fun queryTrend(startMillis: Long, endMillis: Long): List<MonthPoint> {
        val zone = ZoneId.systemDefault()
        val expense = HashMap<YearMonth, Long>()
        val income = HashMap<YearMonth, Long>()
        read.rawQuery(
            "SELECT amount,type,occurred_at FROM tx WHERE occurred_at >= ? AND occurred_at < ?",
            arrayOf(startMillis.toString(), endMillis.toString())
        ).use { c ->
            while (c.moveToNext()) {
                val amount = c.getLong(0)
                val type = c.getInt(1)
                val ym = YearMonth.from(
                    Instant.ofEpochMilli(c.getLong(2)).atZone(zone).toLocalDate()
                )
                if (type == TYPE_INCOME) income[ym] = (income[ym] ?: 0L) + amount
                else expense[ym] = (expense[ym] ?: 0L) + amount
            }
        }
        val current = YearMonth.from(Instant.ofEpochMilli(endMillis - 1).atZone(zone).toLocalDate())
        return (5 downTo 0).map { back ->
            val ym = current.minusMonths(back.toLong())
            MonthPoint(ym, expense[ym] ?: 0L, income[ym] ?: 0L)
        }
    }

    fun overall(): Overall {
        var count = 0
        var dayCount = 0
        var first: LocalDate? = null
        read.rawQuery(
            "SELECT COUNT(*), COUNT(DISTINCT date(occurred_at/1000,'unixepoch','localtime')), MIN(occurred_at) FROM tx",
            null
        ).use { c ->
            if (c.moveToFirst()) {
                count = c.getInt(0)
                dayCount = c.getInt(1)
                if (!c.isNull(2)) first = Dates.millisToDate(c.getLong(2))
            }
        }
        return Overall(count, dayCount, first)
    }

    // ---------------- 导入 / 导出 ----------------

    fun allTx(): List<Tx> {
        val list = ArrayList<Tx>()
        read.rawQuery(
            """
            SELECT t.id, t.amount, t.type, t.category_id, t.note, t.occurred_at,
                   IFNULL(c.name,''), IFNULL(c.emoji,'')
            FROM tx t LEFT JOIN category c ON c.id = t.category_id
            ORDER BY t.occurred_at ASC
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Tx(
                        id = c.getLong(0),
                        amount = c.getLong(1),
                        type = c.getInt(2),
                        categoryId = c.getLong(3),
                        categoryName = c.getString(6),
                        categoryEmoji = c.getString(7),
                        note = c.getString(4),
                        occurredAt = c.getLong(5),
                    )
                )
            }
        }
        return list
    }

    /** 导入一笔（可指定原分类 id，配合 idMap 复用已有分类） */
    fun insertImported(
        amount: Long,
        type: Int,
        categoryId: Long,
        note: String,
        occurredAt: Long,
    ) {
        val now = System.currentTimeMillis()
        write.insert("tx", null, ContentValues().apply {
            put("amount", amount)
            put("type", type)
            put("category_id", categoryId)
            put("note", note)
            put("occurred_at", occurredAt)
            put("created_at", now)
            put("updated_at", now)
        })
    }

    /** 按名称找分类，找不到则新建，返回实际 id */
    fun findOrCreateCategory(name: String, emoji: String, type: Int): Long {
        read.rawQuery(
            "SELECT id FROM category WHERE name=? AND type=? LIMIT 1",
            arrayOf(name, type.toString())
        ).use { c ->
            if (c.moveToFirst()) return c.getLong(0)
        }
        return addCategory(name.ifBlank { "未分类" }, emoji.ifBlank { "📦" }, type)
    }

    fun categoryExists(id: Long): Boolean {
        return read.rawQuery("SELECT 1 FROM category WHERE id=?", arrayOf(id.toString())).use { it.moveToFirst() }
    }
}