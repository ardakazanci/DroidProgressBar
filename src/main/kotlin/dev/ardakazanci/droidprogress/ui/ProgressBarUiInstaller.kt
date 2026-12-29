package dev.ardakazanci.droidprogress.ui

import com.intellij.ide.AppLifecycleListener
import com.intellij.ide.ui.LafManager
import com.intellij.ide.ui.LafManagerListener
import com.intellij.openapi.application.ApplicationActivationListener
import com.intellij.openapi.wm.IdeFrame
import javax.swing.UIManager

class ProgressBarUiInstaller : AppLifecycleListener, LafManagerListener, ApplicationActivationListener {
    init {
        installDroidProgressBarUi()
    }

    override fun lookAndFeelChanged(source: LafManager) {
        installDroidProgressBarUi()
    }

    override fun appFrameCreated(commandLineArgs: List<String>) {
        installDroidProgressBarUi()
    }

    override fun applicationActivated(ideFrame: IdeFrame) {
        installDroidProgressBarUi()
    }
}

internal fun installDroidProgressBarUi() {
    val factoryClass = DroidProgressBarUiFactory::class.java

    UIManager.put(PROGRESS_BAR_UI_KEY, factoryClass.name)
    UIManager.getDefaults()[factoryClass.name] = factoryClass
}

internal const val PROGRESS_BAR_UI_KEY = "ProgressBarUI"
