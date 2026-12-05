package com.zhanglv.expense.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class AppThemeStyleTest {
    @Test
    fun missingOrUnrecognizedPreferenceDefaultsToZenless() {
        assertEquals(AppThemeStyle.ZENLESS, AppThemeStyle.fromId(null))
        assertEquals(AppThemeStyle.ZENLESS, AppThemeStyle.fromId("missing-theme"))
    }

    @Test
    fun previousVersionsThemeIdsRemainReadable() {
        assertEquals(AppThemeStyle.ARKNIGHTS, AppThemeStyle.fromId("arknights"))
        assertEquals(AppThemeStyle.STAR_RAIL, AppThemeStyle.fromId("star_rail"))
        assertEquals(AppThemeStyle.ZENLESS, AppThemeStyle.fromId("zenless"))
        assertEquals(AppThemeStyle.WUTHERING, AppThemeStyle.fromId("wuthering"))
        assertEquals(AppThemeStyle.GENSHIN, AppThemeStyle.fromId("genshin"))
    }
}
