package com.workbuddy.moneybook.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object Money {

    /** 分 -> "1,234.56" */
    fun plain(cents: Long): String {
        val neg = cents < 0
        val abs = if (neg) -cents else cents
        val yuan = abs / 100
        val fen = abs % 100
        val intPart = yuan.toString().reversed().chunked(3).joinToString(",").reversed()
        return (if (neg) "-" else "") + intPart + "." + fen.toString().padStart(2, '0')
    }

    /** 分 -> "1234.56"，无千分位，供 CSV 等需要纯数字的场景使用 */
    fun raw(cents: Long): String {
        val neg = cents < 0
        val abs = if (neg) -cents else cents
        val yuan = abs / 100
        val fen = abs % 100
        return (if (neg) "-" else "") + yuan.toString() + "." + fen.toString().padStart(2, '0')
    }

    /** 分 -> "¥1,234.56"，负数为 "-¥1,234.56" */
    fun money(cents: Long, symbol: String = "¥"): String {
        val neg = cents < 0
        return (if (neg) "-" else "") + symbol + plain(if (neg) -cents else cents)
    }

    /** 分 -> 带符号的金额，用于流水行 */
    fun signed(cents: Long, type: Int, symbol: String = "¥"): String {
        val prefix = if (type == 1) "+" else "-"
        return prefix + symbol + plain(cents)
    }

    /** "12.34" 这类输入 -> 分 */
    fun parseInput(input: String): Long {
        if (input.isBlank()) return 0
        val parts = input.split(".")
        val yuan = parts[0].ifBlank { "0" }.toLongOrNull() ?: 0
        val fenPart = if (parts.size > 1) parts[1].take(2).padEnd(2, '0') else "00"
        val fen = fenPart.toLongOrNull() ?: 0
        return yuan * 100 + fen
    }

    /** 分 -> 输入框里的文本（去掉多余的 0） */
    fun toInput(cents: Long): String {
        val yuan = cents / 100
        val fen = cents % 100
        return if (fen == 0L) yuan.toString() else yuan.toString() + "." + fen.toString().padStart(2, '0')
    }
}

object Dates {
    private val weekCn = arrayOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    private val fullFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    fun weekName(date: LocalDate): String = weekCn[date.dayOfWeek.value - 1]

    /** "12月06日 周六" */
    fun dayLabel(date: LocalDate): String =
        "${date.monthValue}月${date.dayOfMonth.toString().padStart(2, '0')}日 ${weekName(date)}"

    /** "2026年12月" */
    fun monthLabel(month: YearMonth): String = "${month.year}年${month.monthValue}月"

    /** "2026-12" */
    fun monthKey(month: YearMonth): String =
        "${month.year}-${month.monthValue.toString().padStart(2, '0')}"

    fun startOfDayMillis(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun millisToDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()

    fun timeText(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalTime().format(timeFmt)

    fun fullText(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDateTime().format(fullFmt)

    fun nowText(): String = LocalDateTime.now().format(fullFmt)

    /** 今天/昨天 判定文案 */
    fun relativeDay(date: LocalDate): String? {
        val today = LocalDate.now()
        return when (date) {
            today -> "今天"
            today.minusDays(1) -> "昨天"
            today.minusDays(2) -> "前天"
            else -> null
        }
    }
}