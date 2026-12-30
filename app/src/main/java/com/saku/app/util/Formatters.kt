package com.saku.app.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val MONTHS = arrayOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

private val SHORT_MONTHS = arrayOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

private val DAYS = arrayOf(
    "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
)

/** A calendar month used for filtering transactions, budgets, and reports. */
data class MonthPeriod(val year: Int, val month: Int) : Comparable<MonthPeriod> {
    val yearMonth: YearMonth get() = YearMonth.of(year, month)
    val start: LocalDate get() = yearMonth.atDay(1)
    val endExclusive: LocalDate get() = yearMonth.plusMonths(1).atDay(1)
    val startEpochDay: Long get() = start.toEpochDay()
    val endEpochDayExclusive: Long get() = endExclusive.toEpochDay()
    val label: String get() = "${MONTHS[month - 1]} $year"
    val shortLabel: String get() = "${SHORT_MONTHS[month - 1]} $year"
    val monthShort: String get() = SHORT_MONTHS[month - 1]
    val key: String get() = "%04d-%02d".format(year, month)

    fun previous(): MonthPeriod {
        val prev = yearMonth.minusMonths(1)
        return MonthPeriod(prev.year, prev.monthValue)
    }

    fun next(): MonthPeriod {
        val next = yearMonth.plusMonths(1)
        return MonthPeriod(next.year, next.monthValue)
    }

    fun contains(epochDay: Long): Boolean = epochDay in startEpochDay until endEpochDayExclusive

    override fun compareTo(other: MonthPeriod): Int =
        compareValuesBy(this, other, { it.year }, { it.month })

    companion object {
        fun of(date: LocalDate): MonthPeriod = MonthPeriod(date.year, date.monthValue)
        fun of(epochDay: Long): MonthPeriod = of(LocalDate.ofEpochDay(epochDay))
        fun now(): MonthPeriod = of(LocalDate.now())
    }
}

/** Format an amount as Indonesian Rupiah, e.g. 1250000 -> "Rp 1.250.000". */
fun formatRupiah(amount: Long): String {
    val sign = if (amount < 0) "-" else ""
    return sign + "Rp " + formatThousands(abs(amount))
}

/** Format a plain number with dots as thousand separators. */
fun formatThousands(value: Long): String {
    val digits = abs(value).toString()
    val builder = StringBuilder()
    for ((index, char) in digits.withIndex()) {
        if (index > 0 && (digits.length - index) % 3 == 0) builder.append('.')
        builder.append(char)
    }
    return if (value < 0) "-$builder" else builder.toString()
}

/** Format raw amount digits ("1250000") into a grouped input ("1.250.000"). */
fun formatAmountInput(digits: String): String {
    if (digits.isEmpty()) return "0"
    return formatThousands(digits.toLongOrNull() ?: 0L)
}

/** Keep only digits, remove leading zeros and cap at 12 digits (up to Rp 999 miliar). */
fun sanitizeAmountDigits(raw: String, maxDigits: Int = 12): String {
    val filtered = raw.filter { it.isDigit() }.trimStart('0')
    return if (filtered.length > maxDigits) filtered.take(maxDigits) else filtered
}

/** Compact Rupiah for charts and narrow spaces, e.g. "Rp 4,2 jt". */
fun formatCompactRupiah(amount: Long): String {
    val absValue = abs(amount)
    val sign = if (amount < 0) "-" else ""
    return when {
        absValue >= 1_000_000_000L -> "$sign" + "Rp " + oneDecimal(absValue / 1_000_000_000.0) + " M"
        absValue >= 1_000_000L -> "$sign" + "Rp " + oneDecimal(absValue / 1_000_000.0) + " jt"
        absValue >= 1_000L -> "$sign" + "Rp " + oneDecimal(absValue / 1_000.0) + " rb"
        else -> "$sign" + "Rp $absValue"
    }
}

private fun oneDecimal(value: Double): String {
    val text = String.format(Locale.US, "%.1f", value)
    return if (text.endsWith(".0")) text.dropLast(2) else text.replace('.', ',')
}

fun formatPercent(fraction: Float): String = "${(fraction * 100f).roundToInt()}%"

fun monthName(month: Int): String = MONTHS[(month - 1).coerceIn(0, 11)]

fun shortMonthName(month: Int): String = SHORT_MONTHS[(month - 1).coerceIn(0, 11)]

fun formatFullDate(epochDay: Long): String {
    val date = LocalDate.ofEpochDay(epochDay)
    return "${dayName(date.dayOfWeek)}, ${date.dayOfMonth} ${MONTHS[date.monthValue - 1]} ${date.year}"
}

fun formatShortDate(epochDay: Long): String {
    val date = LocalDate.ofEpochDay(epochDay)
    return "${date.dayOfMonth} ${SHORT_MONTHS[date.monthValue - 1]} ${date.year}"
}

fun formatDateHeader(epochDay: Long, today: LocalDate = LocalDate.now()): String {
    val date = LocalDate.ofEpochDay(epochDay)
    val day = "${date.dayOfMonth} ${MONTHS[date.monthValue - 1]}"
    return when (epochDay) {
        today.toEpochDay() -> "Hari ini · $day"
        today.minusDays(1).toEpochDay() -> "Kemarin · $day"
        else -> "${dayName(date.dayOfWeek)}, $day"
    }
}

fun formatDayName(epochDay: Long): String = dayName(LocalDate.ofEpochDay(epochDay).dayOfWeek)

private fun dayName(day: DayOfWeek): String = DAYS[day.value - 1]

fun greetingForHour(hour: Int): String = when (hour) {
    in 4..10 -> "Selamat pagi"
    in 11..14 -> "Selamat siang"
    in 15..17 -> "Selamat sore"
    else -> "Selamat malam"
}
