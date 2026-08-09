package dev.ardakazanci.droidprogress.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.swing.JProgressBar
import javax.swing.SwingUtilities
import javax.swing.UIManager

class ProgressBarUiInstallerTest {
    @Test
    fun `installation is idempotent and creates the Droid delegate`() = onEdt {
        val defaults = UIManager.getDefaults()
        val factoryClassName = DroidProgressBarUiFactory::class.java.name
        val previousUiName = defaults[PROGRESS_BAR_UI_KEY]
        val previousFactory = defaults[factoryClassName]

        try {
            installDroidProgressBarUi()
            installDroidProgressBarUi()

            assertEquals(factoryClassName, defaults[PROGRESS_BAR_UI_KEY])
            assertSame(DroidProgressBarUiFactory::class.java, defaults[factoryClassName])

            val progressBar = JProgressBar()
            progressBar.updateUI()
            assertTrue(progressBar.ui is DroidProgressBarUi)
        } finally {
            restoreDefault(PROGRESS_BAR_UI_KEY, previousUiName)
            restoreDefault(factoryClassName, previousFactory)
        }
    }

    private fun restoreDefault(key: String, value: Any?) {
        if (value == null) {
            UIManager.getDefaults().remove(key)
        } else {
            UIManager.getDefaults()[key] = value
        }
    }

    private fun onEdt(block: () -> Unit) {
        if (SwingUtilities.isEventDispatchThread()) {
            block()
        } else {
            SwingUtilities.invokeAndWait(block)
        }
    }

    companion object {
        private const val PROGRESS_BAR_UI_KEY = "ProgressBarUI"
    }
}
