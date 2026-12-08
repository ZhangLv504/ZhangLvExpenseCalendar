package com.zhanglv.expense.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class VoiceJsonDecoderTest {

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
    fun decodesStandardCompactJson() {
        val draft = VoiceJsonDecoder.decodeCompact(
            "今天午饭35块",
            """{"t":"e","a":"35.00","c":1,"d":"2026-12-08","n":"午饭"}""",
            today,
            categories
        )

        assertEquals(TxType.EXPENSE, draft.type)
        assertEquals(3500L, draft.amountCents)
        assertEquals("餐饮", draft.categoryName)
        assertEquals(today, draft.date)
        assertEquals("午饭", draft.note)
        assertTrue(draft.warnings.isEmpty())
    }

    @Test
    fun stripsThinkBlockAndMarkdownCodeFence() {
        val rawResponse = """
            <think>用户说昨晚和朋友吃火锅花了300，AA一半就是150。</think>
            ```json
            {"t":"e","a":"150.00","c":1,"d":"2026-12-07","n":"火锅（AA一半）"}
            ```
        """.trimIndent()

        val draft = VoiceJsonDecoder.decodeCompact("昨天火锅300付一半", rawResponse, today, categories)

        assertEquals(15000L, draft.amountCents)
        assertEquals("餐饮", draft.categoryName)
        assertEquals(LocalDate.of(2026, 12, 7), draft.date)
        assertTrue(draft.warnings.isEmpty())
    }

    @Test
    fun parsesFormattedCurrencyAndNumericAmountsWithoutFloatError() {
        val formatted = VoiceJsonDecoder.decodeCompact(
            "工资五千二百块五",
            """{"t":"i","a":"¥5,200.5","c":6,"d":"2026-12-08","n":"发工资"}""",
            today,
            categories
        )
        val numeric = VoiceJsonDecoder.decodeCompact(
            "12月3号超市88.5",
            """{"t":"e","a":88.5,"c":3,"d":"2026-12-03","n":"超市购物"}""",
            today,
            categories
        )

        assertEquals(TxType.INCOME, formatted.type)
        assertEquals(520050L, formatted.amountCents)
        assertEquals("工资", formatted.categoryName)

        assertEquals(8850L, numeric.amountCents)
        assertEquals("购物", numeric.categoryName)
        assertEquals(LocalDate.of(2026, 12, 3), numeric.date)
    }

    @Test
    fun rejectsExcessDecimalsZeroOrNegativeAmount() {
        val threeDecimals = VoiceJsonDecoder.decodeCompact(
            "咖啡12.345",
            """{"t":"e","a":"12.345","c":1,"d":"2026-12-08","n":"咖啡"}""",
            today,
            categories
        )
        val negative = VoiceJsonDecoder.decodeCompact(
            "减10块",
            """{"t":"e","a":"-10.00","c":1,"d":"2026-12-08","n":"退款"}""",
            today,
            categories
        )

        assertNull(threeDecimals.amountCents)
        assertEquals("咖啡12.345", threeDecimals.note)
        assertTrue(threeDecimals.warnings.any { it.contains("金额") })
        assertNull(negative.amountCents)
        assertTrue(negative.warnings.any { it.contains("金额") })
    }

    @Test
    fun rejectsInvalidOrCrossTypeCategoryIds() {
        val hallucinated = VoiceJsonDecoder.decodeCompact(
            "夜宵40",
            """{"t":"e","a":"40.00","c":99,"d":"2026-12-08","n":"烧烤"}""",
            today,
            categories
        )
        val crossType = VoiceJsonDecoder.decodeCompact(
            "花了500",
            """{"t":"e","a":"500.00","c":6,"d":"2026-12-08","n":"错误分类"}""",
            today,
            categories
        )

        assertNull(hallucinated.categoryName)
        assertTrue(hallucinated.warnings.any { it.contains("分类") })
        assertNull(crossType.categoryName)
        assertTrue(crossType.warnings.any { it.contains("分类") })
    }

    @Test
    fun addsWarningForFutureDate() {
        val draft = VoiceJsonDecoder.decodeCompact(
            "明天房租两千",
            """{"t":"e","a":"2000.00","c":4,"d":"2026-12-09","n":"房租"}""",
            today,
            categories
        )

        assertEquals(LocalDate.of(2026, 12, 9), draft.date)
        assertTrue(draft.warnings.any { it.contains("未来日期") })
    }

    @Test
    fun nullDateHintAllowsLlmToResolveComplexDate() {
        val draft = VoiceJsonDecoder.decodeCompact(
            "上周五午饭35块",
            """{"t":"e","a":"35.00","c":1,"d":"2026-12-04","n":"午饭"}""",
            today,
            categories,
            VoiceDraftHints(type = TxType.EXPENSE)
        )

        assertEquals(LocalDate.of(2026, 12, 4), draft.date)
        assertNull(draft.warnings.firstOrNull { it.contains("未来日期") })
    }

    @Test
    fun knownHintsOverrideModelOutput() {
        val hints = VoiceDraftHints(
            type = TxType.EXPENSE,
            amountCents = 3500L,
            categoryId = 1,
            date = today
        )
        val draft = VoiceJsonDecoder.decodeCompact(
            "今天午饭35块",
            """{"t":"i","a":"99.00","c":6,"d":"2026-12-01","n":"午饭"}""",
            today,
            categories,
            hints
        )

        assertEquals(TxType.EXPENSE, draft.type)
        assertEquals(3500L, draft.amountCents)
        assertEquals(today, draft.date)
        assertTrue(draft.warnings.isEmpty())
    }

    @Test
    fun fallsBackGracefullyWhenLlmReturnsPlainText() {
        val draft = VoiceJsonDecoder.decodeCompact(
            "随便说点什么",
            "抱歉，我没听懂。",
            today,
            categories
        )

        assertNull(draft.amountCents)
        assertNull(draft.categoryName)
        assertEquals("随便说点什么", draft.note)
        assertTrue(draft.warnings.isNotEmpty())
    }

    @Test
    fun promptIncludesArithmeticRulesAndCompactCategoryFormat() {
        val prompt = VoiceJsonDecoder.buildCompactSystemPrompt(
            today,
            categories,
            VoiceDraftHints(type = TxType.EXPENSE, amountCents = 3500L)
        )

        assertTrue(prompt.contains("E:1:餐饮 2:交通"))
        assertTrue(prompt.contains("2026-12-08（星期二）"))
        assertTrue(prompt.contains("算术"))
        assertTrue(prompt.contains("a=35.00"))
        assertTrue(prompt.contains("已知："))
    }
}
