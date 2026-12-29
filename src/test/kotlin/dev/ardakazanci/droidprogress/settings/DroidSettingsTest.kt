package dev.ardakazanci.droidprogress.settings

import com.intellij.openapi.options.Configurable
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.xmlb.XmlSerializer
import dev.ardakazanci.droidprogress.ui.DroidStyle

class DroidSettingsTest : BasePlatformTestCase() {
    override fun tearDown() {
        try {
            DroidSettings.getInstance().style = DroidStyle.DEFAULT
        } finally {
            super.tearDown()
        }
    }

    fun `test Smart Droid is the default`() {
        assertEquals(DroidStyle.SMART, DroidSettings.currentStyle())
    }

    fun `test the choice survives saving and loading`() {
        val saved = DroidSettings().apply { style = DroidStyle.DANCER }

        val restored = DroidSettings()
        restored.loadState(XmlSerializer.deserialize(XmlSerializer.serialize(saved.state), DroidSettings.Options::class.java))

        assertEquals(DroidStyle.DANCER, restored.style)
    }

    fun `test the page is registered under Appearance and Behavior`() {
        val page = Configurable.APPLICATION_CONFIGURABLE.extensionList.single { it.id == DroidSettingsConfigurable.ID }

        assertEquals("appearance", page.parentId)
        assertTrue(page.createConfigurable() is DroidSettingsConfigurable)
    }

    fun `test a picked card is only saved when applied`() {
        val page = DroidSettingsConfigurable()
        val panel = page.createComponent() as DroidPickerPanel
        page.reset()
        assertFalse(page.isModified)

        panel.cards.single { it.style == DroidStyle.BOUNCER }.doClick()
        assertTrue(page.isModified)
        assertEquals(DroidStyle.SMART, DroidSettings.currentStyle())

        page.apply()
        assertFalse(page.isModified)
        assertEquals(DroidStyle.BOUNCER, DroidSettings.currentStyle())
        page.disposeUIResources()
    }

    fun `test reset restores the saved choice`() {
        val page = DroidSettingsConfigurable()
        val panel = page.createComponent() as DroidPickerPanel
        panel.cards.single { it.style == DroidStyle.WALKER }.doClick()

        page.reset()

        assertFalse(page.isModified)
        assertEquals(listOf(DroidStyle.SMART), panel.cards.filter { it.isSelected }.map { it.style })
        page.disposeUIResources()
    }
}
