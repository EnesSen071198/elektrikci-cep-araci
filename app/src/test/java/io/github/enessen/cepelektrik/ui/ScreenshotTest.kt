package io.github.enessen.cepelektrik.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * README ve Play Store için ekran görüntüleri. 1200×2400 px (Play sınırı: uzun kenar ≤ 2 × kısa kenar).
 * Çıktı: app/build/screenshots klasöründe PNG dosyaları. CI: .github/workflows/screenshots.yml
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w400dp-h800dp-xxhdpi")
class ScreenshotTest {

    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun start(theme: String = "LIGHT") {
        ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("ayarlar", Context.MODE_PRIVATE).edit()
            .putBoolean("sorumluluk_kabul", true)
            .putString("tema", theme)
            .commit()
        compose.setContent { App() }
        compose.waitForIdle()
    }

    private fun open(title: String) {
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(title))
        compose.onNode(hasText(title)).performClick()
        compose.waitForIdle()
    }

    private fun shot(name: String) = compose.onRoot().captureRoboImage("build/screenshots/$name.png")

    @Test fun s01_home() { start(); shot("01-ana-ekran") }
    @Test fun s02_homeDark() { start("DARK"); shot("02-ana-ekran-koyu") }
    @Test fun s03_cable() { start(); open("Kablo Kesiti"); shot("03-kablo-kesiti") }
    @Test fun s04_trouble() { start(); open("Motor Arıza Teşhisi"); shot("04-motor-ariza-teshisi") }
    @Test fun s05_short() { start(); open("Kısa Devre & Şalter"); shot("05-kisa-devre") }
    @Test fun s06_faults() { start(); open("ABB Arıza Kodları"); shot("06-abb-ariza-kodlari") }
    @Test fun s07_checklist() { start(); open("Kontrol Listeleri"); shot("07-kontrol-listesi") }
    @Test fun s08_automation() { start("DARK"); open("PLC & Haberleşme"); shot("08-plc-haberlesme-koyu") }
}
