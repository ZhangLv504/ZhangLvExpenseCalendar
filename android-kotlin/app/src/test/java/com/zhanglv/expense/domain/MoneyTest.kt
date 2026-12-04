package com.zhanglv.expense.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {

    @Test
    fun `解析合法金额`() {
        assertEquals(500L, Money.parse("5"))
        assertEquals(520L, Money.parse("5.2"))
        assertEquals(520L, Money.parse("5.20"))
        assertEquals(1234L, Money.parse("12.34"))
        assertEquals(5L, Money.parse("0.05"))
        assertEquals(-1L, Money.parse("-0.01"))
        assertEquals(150L, Money.parse("+1.5"))
        assertEquals(1234L, Money.parse("  12.34  "))
        assertEquals(0L, Money.parse("0"))
        assertEquals(0L, Money.parse("0.00"))
    }

    @Test
    fun `拒绝非法金额`() {
        assertNull(Money.parse(""))
        assertNull(Money.parse("   "))
        assertNull(Money.parse("-"))
        assertNull(Money.parse("+"))
        assertNull(Money.parse("."))
        assertNull(Money.parse("-."))
        assertNull(Money.parse("1.234")) // 第三位小数直接拒绝，不四舍五入
        assertNull(Money.parse("1a"))
        assertNull(Money.parse("a1"))
        assertNull(Money.parse("1.2.3"))
        assertNull(Money.parse("1,23"))
        assertNull(Money.parse("1 2"))
        assertNull(Money.parse("99999999999999999999")) // 整数部分溢出
        assertNull(Money.parse("92233720368547759")) // whole*100 溢出
    }

    @Test
    fun `格式化为两位小数元字符串`() {
        assertEquals("12.34", Money.format(1234))
        assertEquals("0.05", Money.format(5))
        assertEquals("0.00", Money.format(0))
        assertEquals("-0.05", Money.format(-5))
        assertEquals("-12.34", Money.format(-1234))
        assertEquals("100.00", Money.format(10000))
        assertEquals("0.10", Money.format(10))
    }

    @Test
    fun `Long 极值不溢出`() {
        assertEquals("92233720368547758.07", Money.format(Long.MAX_VALUE))
        assertEquals("-92233720368547758.08", Money.format(Long.MIN_VALUE))
    }

    @Test
    fun `解析失败返回零`() {
        assertEquals(0L, Money.parseOrZero("abc"))
        assertEquals(1234L, Money.parseOrZero("12.34"))
    }

    @Test
    fun `解析与格式化往返一致`() {
        listOf("0.00", "0.01", "0.10", "1.00", "12.34", "9999.99", "-0.01", "-12.34")
            .forEach { text ->
                val cents = Money.parse(text)
                requireNotNull(cents) { "应能解析：$text" }
                assertEquals(text, Money.format(cents))
            }
    }
}
