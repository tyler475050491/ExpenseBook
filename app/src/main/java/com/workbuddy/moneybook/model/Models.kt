package com.workbuddy.moneybook.model

import java.time.LocalDate
import java.time.YearMonth

/** 0 = 支出, 1 = 收入 */
const val TYPE_EXPENSE = 0
const val TYPE_INCOME = 1

fun typeName(type: Int): String = if (type == TYPE_INCOME) "收入" else "支出"

/** 分类 */
data class Category(
    val id: Long,
    val name: String,
    val emoji: String,
    val type: Int,
    val sort: Int = 0,
)

/** 一笔账 */
data class Tx(
    val id: Long = 0,
    val amount: Long,             // 金额，单位：分
    val type: Int,
    val categoryId: Long,
    val categoryName: String = "",
    val categoryEmoji: String = "📦",
    val note: String = "",
    val occurredAt: Long,         // 记账时间
)

/** 按天分组（明细页） */
data class DayGroup(
    val date: LocalDate,
    val expense: Long,
    val income: Long,
    val items: List<Tx>,
)

/** 明细页数据 */
data class HomeData(
    val month: YearMonth,
    val expense: Long,
    val income: Long,
    val days: List<DayGroup>,
    val count: Int,
    val budget: Long,
) {
    val balance: Long get() = income - expense
}

/** 分类统计（汇总页） */
data class CatStat(
    val categoryId: Long,
    val name: String,
    val emoji: String,
    val total: Long,
    val count: Int,
)

/** 月度趋势点 */
data class MonthPoint(
    val month: YearMonth,
    val expense: Long,
    val income: Long,
)

/** 汇总页数据 */
data class StatsData(
    val month: YearMonth,
    val type: Int,
    val total: Long,
    val count: Int,
    val avgPerDay: Long,
    val maxSingle: Long,
    val catStats: List<CatStat>,
    val trend: List<MonthPoint>,
)

/** 全局概览 */
data class Overall(
    val txCount: Int = 0,
    val dayCount: Int = 0,
    val firstDate: LocalDate? = null,
) {
    fun sinceText(): String = firstDate?.let { "${it.year}年${it.monthValue}月" } ?: "暂无记录"
}

/** 应用设置 */
data class Settings(
    val themeMode: Int = THEME_SYSTEM,   // 0 跟随系统 1 浅色 2 深色
    val budget: Long = 0,                // 月度预算（分），0 表示未设置
)

const val THEME_SYSTEM = 0
const val THEME_LIGHT = 1
const val THEME_DARK = 2

/** 预设分类：覆盖生活常见场景 */
object DefaultCategories {
    data class Seed(val name: String, val emoji: String)

    val expense: List<Seed> = listOf(
        Seed("餐饮", "🍚"),
        Seed("买菜", "🥬"),
        Seed("零食饮料", "☕"),
        Seed("外卖", "🥡"),
        Seed("交通", "🚌"),
        Seed("打车", "🚕"),
        Seed("加油停车", "⛽"),
        Seed("购物", "🛒"),
        Seed("服饰", "👕"),
        Seed("美妆护肤", "💄"),
        Seed("房租房贷", "🏠"),
        Seed("水电燃气", "💡"),
        Seed("物业", "🏢"),
        Seed("通讯网络", "📱"),
        Seed("娱乐", "🎮"),
        Seed("电影演出", "🎬"),
        Seed("聚会请客", "🍻"),
        Seed("旅行", "✈️"),
        Seed("住宿", "🏨"),
        Seed("医疗", "💊"),
        Seed("教育", "📚"),
        Seed("运动健身", "🏃"),
        Seed("数码", "💻"),
        Seed("宠物", "🐶"),
        Seed("育儿", "👶"),
        Seed("长辈孝顺", "👴"),
        Seed("人情礼金", "🎁"),
        Seed("红包", "🧧"),
        Seed("还款利息", "💳"),
        Seed("税费", "🧾"),
        Seed("办公", "🗂"),
        Seed("家政", "🧹"),
        Seed("会员订阅", "🎫"),
        Seed("捐赠", "❤️"),
        Seed("其他支出", "📦"),
    )

    val income: List<Seed> = listOf(
        Seed("工资", "💰"),
        Seed("奖金", "🏆"),
        Seed("兼职", "💼"),
        Seed("理财收益", "📈"),
        Seed("红包", "🧧"),
        Seed("报销", "💵"),
        Seed("退款", "↩️"),
        Seed("礼金", "🎁"),
        Seed("其他收入", "📦"),
    )
}