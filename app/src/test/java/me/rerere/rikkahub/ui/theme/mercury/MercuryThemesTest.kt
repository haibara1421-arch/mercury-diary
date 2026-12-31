package me.rerere.rikkahub.ui.theme.mercury

import androidx.compose.ui.graphics.Color
import me.rerere.rikkahub.ui.theme.PresetThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MercuryThemesTest {
    @Test
    fun `mercury IDs do not collide with classic themes`() {
        val classicIds = PresetThemes.map { it.id }.toSet()
        val mercuryIds = MercuryThemes.map { it.id }
        assertEquals(mercuryIds.size, mercuryIds.distinct().size)
        assertFalse(mercuryIds.any { it in classicIds })
        assertNull(findMercuryTheme("sakura"))
        assertNotNull(findMercuryTheme("mercury.morning_rose"))
    }

    @Test
    fun `approved morning rose sidebar colors are preserved`() {
        val colors = requireNotNull(findMercuryTheme("mercury.morning_rose")).lightColors
        // Sidebar background
        assertEquals(Color(0xFFFAF8F7), colors.sidebar.background)
        assertEquals(Color(0xFFF5EAED), colors.sidebar.selectedBackground)
        // Level-1 navigation
        assertEquals(Color(0xFF584A4F), colors.sidebar.primaryNormalText)
        assertEquals(Color(0xFFA16D7E), colors.sidebar.primarySelectedText)
        assertEquals(Color(0xFF8D8084), colors.sidebar.primaryNormalIcon)
        assertEquals(Color(0xFFA16D7E), colors.sidebar.primarySelectedIcon)
        // Level-2 navigation
        assertEquals(Color(0xFF584A4F), colors.sidebar.secondaryNormalText)
        assertEquals(Color(0xFFA77585), colors.sidebar.secondarySelectedText)
        // Group titles
        assertEquals(Color(0xFF90777F), colors.sidebar.groupTitleColor)
        // Chevron
        assertEquals(Color(0xFF948389), colors.sidebar.chevronColor)
        // User profile
        assertEquals(Color(0xFF584A4F), colors.sidebar.nicknameColor)
        assertEquals(Color(0xFF8F7E84), colors.sidebar.greetingColor)
        // Role list
        assertEquals(Color(0xFFFAF8F7), colors.roles.listBackground)
        assertEquals(Color(0xFFF7E9EC), colors.roles.selectedBackground)
        assertEquals(Color(0xFF584A4F), colors.roles.nameContent)
        assertEquals(Color(0xFFAC7181), colors.roles.addIcon)
        assertEquals(Color(0xFFF0EBE9), colors.roles.searchBackground)
        assertEquals(Color(0xFF91898B), colors.roles.searchHint)
        assertEquals(Color(0xFF8D8084), colors.roles.normalIcon)
    }
}
