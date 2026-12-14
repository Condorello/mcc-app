package mcc.phone

import mcc.app.i18n.L
import mcc.app.i18n.Texts
import org.junit.Assert.assertFalse
import org.junit.Test

/** Every phone text the code asks for is in en.properties, and every language file works (see LanguageFilesTest). */
class PhoneStringsTest {
    @Test fun englishHasEveryText() {
        val en = L::class.java.classLoader!!.getResourceAsStream("i18n/en.properties")!!.use { Texts.read("en", it) }
        val dump = PhoneTextDump.dump(PhoneStrings(en))
        assertFalse(dump.lines().filter { "IllegalStateException" in it }.joinToString("\n"), "IllegalStateException" in dump)
    }

    @Test fun everyLanguageWorks() {
        for (code in L.codes) {
            val dump = PhoneTextDump.dump(PhoneStrings(L.texts(code)))
            assertFalse("$code: " + dump.lines().filter { "!" in it }, "IllegalStateException" in dump)
        }
    }
}
