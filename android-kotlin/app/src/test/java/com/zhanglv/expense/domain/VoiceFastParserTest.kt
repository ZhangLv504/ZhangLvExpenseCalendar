package com.zhanglv.expense.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class VoiceFastParserTest {

    private val today = LocalDate.of(2026, 12, 8)
    private val categories = mapOf(
        TxType.EXPENSE to listOf(
            VoiceCategoryOption(1, "餐饮"),
            VoiceCategoryOption(2, "交通"),
            VoiceCategoryOption(3, "购物"),
            VoiceCategoryOption(4, "居住"),
            VoiceCategoryOption(5, "宠物")
        ),
        TxType.INCOME to listOf(
            VoiceCategoryOption(6, "工资"),
            VoiceCategoryOption(7, "奖金"),
            VoiceCategoryOption(8, "红包"),
            VoiceCategoryOption(9, "其他")
        )
    )

    @Test
    fun parsesSimpleExpenseLocally() {
        val result = VoiceFastParser.parse("今天午饭35块", today, categories)

        assertTrue(result.highConfidence)
        assertEquals(TxType.EXPENSE, result.draft.type)
        assertEquals(3500L, result.draft.amountCents)
        assertEquals("餐饮", result.draft.categoryName)
        assertEquals(today, result.draft.date)
    }

    @Test
    fun parsesChineseAmountAndRelativeDate() {
        val result = VoiceFastParser.parse("昨天打车十二块五", today, categories)

        assertTrue(result.highConfidence)
        assertEquals(1250L, result.draft.amountCents)
        assertEquals("交通", result.draft.categoryName)
        assertEquals(LocalDate.of(2026, 12, 7), result.draft.date)
    }

    @Test
    fun parsesIncomeWithChineseAmount() {
        val result = VoiceFastParser.parse("工资五千", today, categories)

        assertTrue(result.highConfidence)
        assertEquals(TxType.INCOME, result.draft.type)
        assertEquals(500000L, result.draft.amountCents)
        assertEquals("工资", result.draft.categoryName)
    }

    @Test
    fun parsesMonthDayAndArabicAmount() {
        val result = VoiceFastParser.parse("12月3号超市购物88.5元", today, categories)

        assertTrue(result.highConfidence)
        assertEquals(8850L, result.draft.amountCents)
        assertEquals(LocalDate.of(2026, 12, 3), result.draft.date)
        assertEquals("购物", result.draft.categoryName)
    }

    @Test
    fun parsesHalfPaymentWithCustomCategory() {
        val result = VoiceFastParser.parse("买猫粮两百四我付了一半", today, categories)

        assertTrue(result.highConfidence)
        assertEquals(12000L, result.draft.amountCents)
        assertEquals("宠物", result.draft.categoryName)
    }

    @Test
    fun parsesStandardChineseLargeNumbers() {
        assertEquals(24500L, VoiceFastParser.parse("两百四十五块", today, categories).draft.amountCents)
        assertEquals(120000L, VoiceFastParser.parse("一千二百块", today, categories).draft.amountCents)
        assertEquals(350000L, VoiceFastParser.parse("三千五", today, categories).draft.amountCents)
        assertEquals(1200000L, VoiceFastParser.parse("一万二", today, categories).draft.amountCents)
    }

    @Test
    fun ignoresNonCurrencyChineseNumbers() {
        assertEquals(30000L, VoiceFastParser.parse("双十一买衣服300块", today, categories).draft.amountCents)
        assertEquals(
            LocalDate.of(2026, 10, 5),
            VoiceFastParser.parse("十月五号午饭35块", today, categories).draft.date
        )
        assertEquals(1500L, VoiceFastParser.parse("买十个包子15块", today, categories).draft.amountCents)
        assertEquals(8800L, VoiceFastParser.parse("去百货超市买东西88块", today, categories).draft.amountCents)
        assertEquals(4500L, VoiceFastParser.parse("吃千层蛋糕45块", today, categories).draft.amountCents)
        assertNull(VoiceFastParser.parse("千万别忘了买咖啡", today, categories).draft.amountCents)
        assertNull(VoiceFastParser.parse("万一明天买咖啡", today, categories).draft.amountCents)
        assertNull(VoiceFastParser.parse("买东西两三百块", today, categories).draft.amountCents)
    }

    @Test
    fun leavesComplexArithmeticToLlm() {
        listOf(
            "火锅320打八折三人AA",
            "买三杯咖啡每杯18块",
            "午饭25块奶茶15块",
            "打车25加停车10块",
            "火锅320块券减50三人AA",
            "买猫粮两百四券减40我付了一半"
        ).forEach { text ->
            val result = VoiceFastParser.parse(text, today, categories)
            assertFalse("$text should fall back to LLM", result.highConfidence)
            assertNull("$text should not guess amount", result.draft.amountCents)
        }
    }

    @Test
    fun excludesDateNumbersFromHalfPayment() {
        val result = VoiceFastParser.parse("12月3号火锅320我付了一半", today, categories)

        assertTrue(result.highConfidence)
        assertEquals(16000L, result.draft.amountCents)
        assertEquals(LocalDate.of(2026, 12, 3), result.draft.date)
    }

    @Test
    fun unsupportedDateIsNotForcedToLlmAsToday() {
        val result = VoiceFastParser.parse("上周五午饭35块", today, categories)

        assertFalse(result.highConfidence)
        assertNull(result.explicitDate)
        assertEquals(today, result.draft.date)
    }

    @Test
    fun outgoingRedPacketIsExpenseAndUnmatchedCategoryFallsBack() {
        val redPacket = VoiceFastParser.parse("发红包200块", today, categories)
        assertEquals(TxType.EXPENSE, redPacket.draft.type)
        assertFalse(redPacket.highConfidence)

        val headphones = VoiceFastParser.parse("买耳机199块", today, categories)
        assertFalse(headphones.highConfidence)
        assertNull(headphones.draft.categoryName)

        val thermos = VoiceFastParser.parse("买了个保温杯50块", today, categories)
        assertFalse(thermos.highConfidence)
        assertNull(thermos.draft.categoryName)
    }

    @Test
    fun leavesVagueTextToLlm() {
        val result = VoiceFastParser.parse("随便说点什么", today, categories)

        assertFalse(result.highConfidence)
        assertNull(result.draft.amountCents)
        assertTrue(result.draft.warnings.isNotEmpty())
    }

    @Test
    fun parsesSeparateEntriesInOrderAndInheritsDateUntilExplicitChange() {
        val entries = requireNotNull(VoiceFastParser.parseIndependentEntries(
            "昨天午饭35块，打车20块；今天工资五千。", today, categories
        ))

        assertTrue(entries.all { it.highConfidence })
        assertEquals(listOf(3500L, 2000L, 500000L), entries.map { it.draft.amountCents })
        assertEquals(listOf("餐饮", "交通", "工资"), entries.map { it.draft.categoryName })
        assertEquals(listOf(today.minusDays(1), today.minusDays(1), today), entries.map { it.draft.date })
        assertEquals(TxType.INCOME, entries.last().draft.type)
    }

    @Test
    fun keepsSingleEntryAndDistinguishesDecimalPointFromEntryBoundary() {
        val single = requireNotNull(VoiceFastParser.parseIndependentEntries("午饭35.5元。", today, categories))
        assertEquals(3550L, single.single().draft.amountCents)
        val multi = requireNotNull(VoiceFastParser.parseIndependentEntries("午饭35.5元\n打车12.6元", today, categories))
        assertEquals(listOf(3550L, 1260L), multi.map { it.draft.amountCents })
    }

    @Test
    fun leavesJoinedEntriesAndLinkedAmountsForContextualParsing() {
        listOf(
            "午饭35元打车20",
            "午饭35元打车二十",
            "午饭35元打车",
            "午饭35元，然后打车",
            "火锅320元，三人AA",
            "咖啡每杯18元，买了两杯",
            "午饭35元，打车20元，一共55元",
            "午饭35元，餐饮实付20元",
            "上周五午饭35元，今天打车20元"
        ).forEach { text ->
            assertNull(text, VoiceFastParser.parseIndependentEntries(text, today, categories))
        }
    }
}
