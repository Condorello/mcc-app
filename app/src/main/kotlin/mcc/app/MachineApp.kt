package mcc.app

import android.app.Application
import mcc.app.i18n.L

/** Loads the language before any screen, service or receiver needs a text. */
class MachineApp : Application() {
    override fun onCreate() {
        super.onCreate()
        L.init(assets)
        L.set(Prefs(this).uiLanguage)
    }
}
