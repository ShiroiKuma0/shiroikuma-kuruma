package shiroikuma.kuruma

import org.junit.Assert.assertEquals
import org.junit.Test

class SkKanjiClockTest {
    @Test fun `numerals are written as 自由作業盤 writes them`() {
        assertEquals("〇", SkKanji.numeral(0))
        assertEquals("九", SkKanji.numeral(9))
        assertEquals("十", SkKanji.numeral(10))
        assertEquals("十一", SkKanji.numeral(11))
        assertEquals("二十", SkKanji.numeral(20))
        assertEquals("二十一", SkKanji.numeral(21))
        assertEquals("三十九", SkKanji.numeral(39))
        assertEquals("五十九", SkKanji.numeral(59))
    }

    @Test fun `the hour is on a 12-hour clock and always two glyphs`() {
        assertEquals("〇時", SkKanji.hour(0))
        assertEquals("〇時", SkKanji.hour(12))
        assertEquals("四時", SkKanji.hour(16))
        assertEquals("十時", SkKanji.hour(22))
        assertEquals("十一", SkKanji.hour(11))
        assertEquals("十一", SkKanji.hour(23))
        (0..23).forEach { assertEquals(2, SkKanji.hour(it).length) }
    }

    @Test fun `the minutes, with the hour and the half by name`() {
        assertEquals("丁度", SkKanji.minutes(0))
        assertEquals("半", SkKanji.minutes(30))
        assertEquals("五分", SkKanji.minutes(5))
        assertEquals("三十九分", SkKanji.minutes(39))
    }

    @Test fun `the year, the date and the weekday`() {
        assertEquals("令和八年", SkKanji.year(2026))
        assertEquals("令和元年", SkKanji.year(2019))
        assertEquals("十二月二十二日", SkKanji.date(12, 22))
        assertEquals("一月一日", SkKanji.date(1, 1))
        assertEquals('月', SkKanji.weekday(1))
        assertEquals('火', SkKanji.weekday(2))
        assertEquals('日', SkKanji.weekday(7))
    }

    @Test fun `the words of every form, in the order they are laid out`() {
        fun words(layout: Int) = skKanjiWords(skKanjiCard(layout, 2026, 12, 22, 2, 16, 39))
        assertEquals(listOf("四時", "三十九分", "（火）", "令和八年", "十二月二十二日"), words(SK_KANJI_LOW))
        assertEquals(listOf("四時", "三十九分", "火曜日", "十二月二十二日", "令和八年"), words(SK_KANJI_TALL))
        assertEquals(listOf("四時", "三十九分", "火曜日", "十二月", "二十二日", "令和八年"), words(SK_KANJI_LINES_YEAR))
        assertEquals(listOf("四時", "三十九分", "火曜日", "十二月", "二十二日"), words(SK_KANJI_LINES))
        assertEquals(listOf("四", "時", "三十九分", "火曜日", "十二月二十二日"), words(SK_KANJI_GIANT))
        assertEquals(listOf("四時", "三十九分", "火曜日", "十二月二十二日"), words(SK_KANJI_COLUMNS))
        assertEquals(listOf("四時", "三十九分", "火曜日", "十二月二十二日", "令和八年"), words(SK_KANJI_SHORT))
        assertEquals(listOf("四時", "三十九分", "火曜日", "十二月二十二日", "令和八年"), words(SK_KANJI_WIDE_LINE))
        assertEquals(listOf("四時", "三十九分", "火曜日", "十二月二十二日"), words(SK_KANJI_WIDE_RIGHT))
        assertEquals(listOf("四時", "三十九分", "火曜日", "十二月二十二日"), words(SK_KANJI_WIDE_UPRIGHT))
        assertEquals(listOf("四時", "三十九分", "火曜日", "十二月", "二十二日", "令和八年"), words(SK_KANJI_WIDE_STACK))
        assertEquals(listOf("四時", "三十九分", "火曜日", "令和八年", "十二月二十二日"), words(SK_KANJI_WIDE_UNDER))
    }

    @Test fun `eleven keeps two glyphs in the giant form, an unknown form is the low one, and every form has a tile`() {
        assertEquals(listOf("十", "一"), skKanjiWords(skKanjiCard(SK_KANJI_GIANT, 2026, 12, 22, 2, 23, 5)).take(2))
        assertEquals(skKanjiWords(skKanjiCard(SK_KANJI_LOW, 2026, 12, 22, 2, 16, 39)), skKanjiWords(skKanjiCard(99, 2026, 12, 22, 2, 16, 39)))
        assertEquals(SK_KANJI_FORMS, FORM_NAMES.distinct().size)
    }

    @Test fun `the thin forms, from top to bottom`() {
        fun words(form: Int) = skKanjiWords(skKanjiCard(form, 2026, 12, 22, 2, 16, 39))
        assertEquals(listOf("午後", "四", "時", "三十九分", "火曜日", "十二月", "二十二日"), words(SK_KANJI_THIN_A))
        assertEquals(listOf("午後", "四", "時", "三十", "九分", "火曜日", "十二月", "二十二日", "令和", "八年"), words(SK_KANJI_THIN_C))
        assertEquals(listOf("十二月", "二十二日", "火曜日", "四", "時", "三十", "九分", "午後"), words(SK_KANJI_THIN_DATE_B))
        assertEquals("午前", skKanjiWords(skKanjiCard(SK_KANJI_THIN_B, 2026, 12, 22, 2, 0, 5)).first())
    }
}
