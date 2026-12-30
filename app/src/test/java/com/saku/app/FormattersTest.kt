package com.saku.app

import com.saku.app.util.MonthPeriod
import com.saku.app.util.formatAmountInput
import com.saku.app.util.formatCompactRupiah
import com.saku.app.util.formatDateHeader
import com.saku.app.util.formatFullDate
import com.saku.app.util.formatPercent
import com.saku.app.util.formatRupiah
import com.saku.app.util.formatShortDate
import com.saku.app.util.formatThousands
import com.saku.app.util.greetingForHour
import com.saku.app.util.sanitizeAmountDigits
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FormattersTest {

    @Test
    fun formatRupiah_formatsIndonesianThousands() {
        assertEquals("Rp 0", formatRupiah(0))
        assertEquals("Rp 1.250.000", formatRupiah(1_250_000))
        assertEquals("-Rp 45.000", formatRupiah(-45_000))
        assertEquals("Rp 999.999.999.999", formatRupiah(999_999_999_999))
    }

    @Test
    fun formatThousands_groupsCorrectly() {
        assertEquals("1", formatThousands(1))
        assertEquals("999", formatThousands(999))
        assertEquals("1.000", formatThousands(1_000))
        assertEquals("12.345", formatThousands(12_345))
        assertEquals("1.234.567", formatThousands(1_234_567))
    }

    @Test
    fun amountInput_sanitizesAndFormats() {
        assertEquals("1250000", sanitizeAmountDigits("Rp 1.250.000"))
        assertEquals("0", sanitizeAmountDigits("0000").ifEmpty { "0" })
        assertEquals("", sanitizeAmountDigits("abc"))
        assertEquals("123456789012", sanitizeAmountDigits("1234567890123"))
        assertEquals("0", formatAmountInput(""))
        assertEquals("1.250.000", formatAmountInput("1250000"))
    }

    @Test
    fun compactRupiah_usesIndonesianSuffixes() {
        assertEquals("Rp 950", formatCompactRupiah(950))
        assertEquals("Rp 12,5 rb", formatCompactRupiah(12_500))
        assertEquals("Rp 1,5 jt", formatCompactRupiah(1_500_000))
        assertEquals("Rp 4,2 jt", formatCompactRupiah(4_200_000))
        assertEquals("Rp 12 jt", formatCompactRupiah(12_000_000))
        assertEquals("Rp 1,3 M", formatCompactRupiah(1_250_000_000))
        assertEquals("-Rp 2 jt", formatCompactRupiah(-2_000_000))
    }

    @Test
    fun percentRoundsToOnePercent() {
        assertEquals("0%", formatPercent(0f))
        assertEquals("75%", formatPercent(0.75f))
        assertEquals("33%", formatPercent(0.333f))
        assertEquals("125%", formatPercent(1.25f))
    }

    @Test
    fun monthPeriodLabels_areIndonesian() {
        assertEquals("Desember 2026", MonthPeriod(2026, 12).label)
        assertEquals("Des 2026", MonthPeriod(2026, 12).shortLabel)
        assertEquals("Mei", MonthPeriod(2026, 5).monthShort)
        assertEquals("Agu", MonthPeriod(2026, 8).monthShort)
        assertEquals("Okt", MonthPeriod(2026, 10).monthShort)
    }

    @Test
    fun dateFormatters_areDeterministic() {
        val wednesday = LocalDate.of(2026, 12, 30).toEpochDay()
        assertEquals("Rabu, 30 Desember 2026", formatFullDate(wednesday))
        assertEquals("30 Des 2026", formatShortDate(wednesday))
        assertEquals("Hari ini · 30 Desember", formatDateHeader(wednesday, LocalDate.of(2026, 12, 30)))
        assertEquals("Kemarin · 29 Desember", formatDateHeader(wednesday - 1, LocalDate.of(2026, 12, 30)))
        assertEquals("Senin, 28 Desember", formatDateHeader(wednesday - 2, LocalDate.of(2026, 12, 30)))
    }

    @Test
    fun greeting_changesByHour() {
        assertEquals("Selamat pagi", greetingForHour(7))
        assertEquals("Selamat siang", greetingForHour(12))
        assertEquals("Selamat sore", greetingForHour(16))
        assertEquals("Selamat malam", greetingForHour(21))
        assertEquals("Selamat malam", greetingForHour(2))
    }
}
