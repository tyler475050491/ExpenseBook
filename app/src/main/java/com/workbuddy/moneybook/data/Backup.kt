package com.workbuddy.moneybook.data

import com.workbuddy.moneybook.model.Category
import com.workbuddy.moneybook.model.TYPE_INCOME
import com.workbuddy.moneybook.model.Tx
import com.workbuddy.moneybook.util.Dates
import com.workbuddy.moneybook.util.Money
import org.json.JSONArray
import org.json.JSONObject

/** JSON 备份与 CSV 导出 */
object Backup {

    const val APP_TAG = "手机记账"

    fun toJson(categories: List<Category>, txs: List<Tx>): String {
        val root = JSONObject()
        root.put("app", APP_TAG)
        root.put("version", 1)
        root.put("exportedAt", Dates.nowText())

        val catArr = JSONArray()
        categories.forEach { c ->
            catArr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("emoji", c.emoji)
                    put("type", c.type)
                    put("sort", c.sort)
                }
            )
        }
        root.put("categories", catArr)

        val txArr = JSONArray()
        txs.forEach { t ->
            txArr.put(
                JSONObject().apply {
                    put("amount", t.amount)
                    put("type", t.type)
                    put("categoryId", t.categoryId)
                    put("categoryName", t.categoryName)
                    put("categoryEmoji", t.categoryEmoji)
                    put("note", t.note)
                    put("occurredAt", t.occurredAt)
                }
            )
        }
        root.put("transactions", txArr)
        return root.toString(2)
    }

    data class Parsed(val categories: List<Category>, val txs: List<Tx>)

    fun parseJson(text: String): Parsed {
        val root = JSONObject(text)
        val cats = ArrayList<Category>()
        root.optJSONArray("categories")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                cats.add(
                    Category(
                        id = o.optLong("id", 0L),
                        name = o.optString("name", "未分类"),
                        emoji = o.optString("emoji", "📦"),
                        type = o.optInt("type", 0),
                        sort = o.optInt("sort", 0),
                    )
                )
            }
        }
        val txs = ArrayList<Tx>()
        root.optJSONArray("transactions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                txs.add(
                    Tx(
                        id = 0L,
                        amount = o.optLong("amount", 0L),
                        type = o.optInt("type", 0),
                        categoryId = o.optLong("categoryId", -1L),
                        categoryName = o.optString("categoryName", ""),
                        categoryEmoji = o.optString("categoryEmoji", ""),
                        note = o.optString("note", ""),
                        occurredAt = o.optLong("occurredAt", System.currentTimeMillis()),
                    )
                )
            }
        }
        return Parsed(cats, txs)
    }

    /** CSV 带 BOM，Excel 直接打开不乱码 */
    fun toCsv(txs: List<Tx>): String {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.append("日期,时间,类型,分类,金额(元),备注\r\n")
        txs.forEach { t ->
            val date = Dates.millisToDate(t.occurredAt)
            val dateStr = "%04d-%02d-%02d".format(date.year, date.monthValue, date.dayOfMonth)
            sb.append(csv(dateStr)).append(',')
                .append(csv(Dates.timeText(t.occurredAt))).append(',')
                .append(csv(if (t.type == TYPE_INCOME) "收入" else "支出")).append(',')
                .append(csv(t.categoryName)).append(',')
                .append(csv(Money.raw(t.amount))).append(',')
                .append(csv(t.note)).append("\r\n")
        }
        return sb.toString()
    }

    private fun csv(value: String): String {
        val v = value.replace("\"", "\"\"")
        return if (v.contains(',') || v.contains('\n') || v.contains('"')) "\"$v\"" else v
    }
}