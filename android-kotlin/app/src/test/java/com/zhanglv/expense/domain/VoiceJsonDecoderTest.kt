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
        val draft = decodeSingle(
            "今天午饭35块",
            """{"t":"e","a":"35.00","c":1,"d":"2026-12-08","n":"午饭"}"""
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
            {"items":[{"t":"e","a":"150.00","c":1,"d":"2026-12-07","n":"火锅（AA一半）"}]}
            ```
        """.trimIndent()

        val draft = VoiceJsonDecoder.decodeBatch("昨天火锅300付一半", rawResponse, today, categories).drafts.single()

        assertEquals(15000L, draft.amountCents)
        assertEquals("餐饮", draft.categoryName)
        assertEquals(LocalDate.of(2026, 12, 7), draft.date)
        assertTrue(draft.warnings.isEmpty())
    }

    @Test
    fun parsesFormattedCurrencyAndNumericAmountsWithoutFloatError() {
        val formatted = decodeSingle(
            "工资五千二百块五",
            """{"t":"i","a":"¥5,200.5","c":6,"d":"2026-12-08","n":"发工资"}"""
        )
        val numeric = decodeSingle(
            "12月3号超市88.5",
            """{"t":"e","a":88.5,"c":3,"d":"2026-12-03","n":"超市购物"}"""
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
        val threeDecimals = decodeSingle(
            "咖啡12.345",
            """{"t":"e","a":"12.345","c":1,"d":"2026-12-08","n":"咖啡"}"""
        )
        val negative = decodeSingle(
            "减10块",
            """{"t":"e","a":"-10.00","c":1,"d":"2026-12-08","n":"退款"}"""
        )

        assertNull(threeDecimals.amountCents)
        assertEquals("咖啡12.345", threeDecimals.note)
        assertTrue(threeDecimals.warnings.any { it.contains("金额") })
        assertNull(negative.amountCents)
        assertTrue(negative.warnings.any { it.contains("金额") })
    }

    @Test
    fun rejectsInvalidOrCrossTypeCategoryIds() {
        val hallucinated = decodeSingle(
            "夜宵40",
            """{"t":"e","a":"40.00","c":99,"d":"2026-12-08","n":"烧烤"}"""
        )
        val crossType = decodeSingle(
            "花了500",
            """{"t":"e","a":"500.00","c":6,"d":"2026-12-08","n":"错误分类"}"""
        )

        assertNull(hallucinated.categoryName)
        assertTrue(hallucinated.warnings.any { it.contains("分类") })
        assertNull(crossType.categoryName)
        assertTrue(crossType.warnings.any { it.contains("分类") })
    }

    @Test
    fun addsWarningForFutureDate() {
        val draft = decodeSingle(
            "明天房租两千",
            """{"t":"e","a":"2000.00","c":4,"d":"2026-12-09","n":"房租"}"""
        )

        assertEquals(LocalDate.of(2026, 12, 9), draft.date)
        assertTrue(draft.warnings.any { it.contains("未来日期") })
    }

    @Test
    fun usesDateResolvedByModel() {
        val draft = decodeSingle(
            "上周五午饭35块",
            """{"t":"e","a":"35.00","c":1,"d":"2026-12-04","n":"午饭"}"""
        )

        assertEquals(LocalDate.of(2026, 12, 4), draft.date)
        assertNull(draft.warnings.firstOrNull { it.contains("未来日期") })
    }

    @Test
    fun decodesMixedEntriesIndependentlyAndKeepsAnIncompleteEntry() {
        val raw = "昨天午饭35元，今天工资5000元，还打了车"
        val batch = VoiceJsonDecoder.decodeBatch(
            raw,
            """{"items":[
                {"t":"e","a":"35.00","c":1,"d":"2026-12-07","n":"午饭"},
                {"t":"i","a":"5000.00","c":6,"d":"2026-12-08","n":"工资"},
                {"t":"e","a":null,"c":2,"d":null,"n":"打车"}
            ]}""",
            today,
            categories
        )

        assertEquals(raw, batch.rawText)
        assertEquals(listOf(TxType.EXPENSE, TxType.INCOME, TxType.EXPENSE), batch.drafts.map { it.type })
        assertEquals(listOf(3500L, 500000L, null), batch.drafts.map { it.amountCents })
        assertEquals(listOf("餐饮", "工资", "交通"), batch.drafts.map { it.categoryName })
        assertEquals(listOf(today.minusDays(1), today, today), batch.drafts.map { it.date })
        assertEquals("打车", batch.drafts.last().note)
        assertTrue(batch.drafts.last().warnings.any { it.contains("金额") })
    }

    @Test
    fun refusesTruncatedOrUnexpectedResultsInsteadOfReturningPartialEntries() {
        val invalid = listOf(
            "抱歉，我没听懂。",
            """{"t":"e","a":"35.00"}""",
            """{"items":[]}""",
            """{"items":[{"t":"e","a":"35.00"},null]}""",
            """{"items":[{"t":"e","a":"35.00"},""",
            """{"items":[{"t":"e","a":"35.00"}]}{}"""
        )
        invalid.forEach { text ->
            assertTrue(text, runCatching {
                VoiceJsonDecoder.decodeBatch("午饭35元，打车20元", text, today, categories)
            }.exceptionOrNull() is IllegalStateException)
        }
    }

    @Test
    fun promptIncludesArithmeticRulesAndCompactCategoryFormat() {
        val prompt = VoiceJsonDecoder.buildCompactSystemPrompt(today, categories)

        assertTrue(prompt.contains("E:1:餐饮 2:交通"))
        assertTrue(prompt.contains("2026-12-08（星期二）"))
        assertTrue(prompt.contains("所有独立账目"))
        assertTrue(prompt.contains("\"items\":["))
        assertTrue(prompt.contains("合计不另记"))
    }

    private fun decodeSingle(original: String, row: String): VoiceDraft =
        VoiceJsonDecoder.decodeBatch(original, """{"items":[$row]}""", today, categories).drafts.single()
}
