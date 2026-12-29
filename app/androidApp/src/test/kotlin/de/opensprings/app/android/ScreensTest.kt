package de.opensprings.app.android

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.captureRoboImage
import de.opensprings.app.Message
import de.opensprings.app.RoomInfo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Prüft die Bildschirme ohne Gerät und legt von jedem ein Bild nach build/screens. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreensTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun `anmelden geht erst mit Name und Passwort und gibt die Eingaben weiter`() {
        var eingabe: Triple<String, String, String>? = null
        compose.setContent { SpringTheme(dynamic = false) { LoginScreen(false, null) { s, u, p -> eingabe = Triple(s, u, p) } } }
        compose.onRoot().captureRoboImage("build/screens/1-anmelden.png")

        compose.onNodeWithText("Anmelden").performClick()
        assertEquals(null, eingabe)

        compose.onNodeWithText("Name").performTextInput("anna")
        compose.onNodeWithText("Passwort").performTextInput("geheim")
        compose.onNodeWithText("Anmelden").performClick()
        assertEquals(Triple("springs.cloudheimat.de", "anna", "geheim"), eingabe)
    }

    @Test
    fun `raeume zeigen Einladungen und geben den getippten Raum weiter`() {
        val rooms = listOf(
            RoomInfo("!a:springs.cloudheimat.de", "Garten am Mittwoch", invited = false),
            RoomInfo("!b:springs.cloudheimat.de", "Nilas Brunnen", invited = true),
        )
        var offen: RoomInfo? = null
        var link: String? = null
        compose.setContent {
            SpringTheme(dynamic = false) {
                RoomsScreen("@anna:springs.cloudheimat.de", rooms, false, null, { offen = it }, {}) {
                    JoinBox(false, { link = it }, {})
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screens/2-raeume.png")

        compose.onNodeWithText("Einladung. Tippen, um beizutreten.").assertExists()
        compose.onNodeWithText("Tippen, um zu lesen und zu schreiben.").assertDoesNotExist()
        compose.onNodeWithText("Nilas Brunnen").performClick()
        assertEquals(rooms[1], offen)

        compose.onNodeWithText("Beitreten").assertIsNotEnabled()
        compose.onNodeWithText("Link oder Raumadresse").performTextInput("matrix:r/garten:springs.cloudheimat.de")
        compose.onNodeWithText("Beitreten").performClick()
        assertEquals("matrix:r/garten:springs.cloudheimat.de", link)
    }

    @Test
    fun `einladen zeigt den Link als QR-Code`() {
        val link = "https://springs.cloudheimat.de/einladen#%23garten:springs.cloudheimat.de"
        val matrix = qrMatrix(link)
        // Ein QR-Code ist quadratisch und beginnt oben links mit einem dunklen Suchmuster (Rand 1).
        assertEquals(matrix.size, matrix[0].size)
        assertEquals(true, matrix[1][1])
        var geteilt = 0
        var zu = 0
        compose.setContent { SpringTheme(dynamic = false) { InviteCard(link, matrix, onShare = { geteilt++ }) { zu++ } } }
        compose.onRoot().captureRoboImage("build/screens/4-einladen.png")
        compose.onNodeWithText(link).assertExists()
        compose.onNodeWithText("Link teilen").performClick()
        compose.onNodeWithContentDescription("Zurück").performClick()
        assertEquals(1 to 1, geteilt to zu)
    }

    @Test
    fun `nachrichten zeigen Eigenes, Fremdes und Unlesbares, senden leert das Feld`() {
        val messages = listOf(
            Message("@ben:springs.cloudheimat.de", null),
            Message("@ben:springs.cloudheimat.de", "Wer bringt am Mittwoch die Setzlinge mit?"),
            Message("@anna:springs.cloudheimat.de", "Ich. Tomaten und Basilikum."),
            Message("@ben:springs.cloudheimat.de", "Danke. Ich gieße vorher."),
        )
        var gesendet: String? = null
        var zurueck = 0
        compose.setContent {
            SpringTheme(dynamic = false) {
                ChatScreen("Garten am Mittwoch", "@anna:springs.cloudheimat.de", messages, null, { zurueck++ }, { gesendet = it })
            }
        }
        compose.onNodeWithContentDescription("Zurück").performClick()
        assertEquals(1, zurueck)
        compose.onNodeWithText("Senden").assertIsNotEnabled()
        compose.onNodeWithText("Nachricht").performTextInput("Bis Mittwoch")
        compose.onRoot().captureRoboImage("build/screens/3-nachrichten.png")
        compose.onNodeWithText("Senden").assertIsEnabled().performClick()
        assertEquals("Bis Mittwoch", gesendet)
        compose.onNodeWithText("Bis Mittwoch").assertDoesNotExist()
    }

    @Test
    fun `abmelden fragt erst nach`() {
        var abgemeldet = 0
        compose.setContent { SpringTheme(dynamic = false) { RoomsScreen("@anna:springs.cloudheimat.de", emptyList(), false, null, {}, { abgemeldet++ }) } }
        compose.onNodeWithText("Abmelden").performClick()
        assertEquals(0, abgemeldet)
        compose.onAllNodes(isRoot()).onLast().captureRoboImage("build/screens/5-abmelden.png")
        compose.onNodeWithText("Bleiben").performClick()
        assertEquals(0, abgemeldet)
        compose.onNodeWithText("Abmelden").performClick()
        compose.onAllNodesWithText("Abmelden")[1].performClick()
        assertEquals(1, abgemeldet)
    }

    @Test
    fun `ein leerer Raum sagt, was zu tun ist`() {
        compose.setContent { SpringTheme(dynamic = false) { ChatScreen("Neu", "@anna:springs.cloudheimat.de", emptyList(), null, {}, {}) } }
        compose.onNodeWithText("Noch keine Nachricht. Schreib die erste.").assertExists()
    }

    @Test
    fun `dunkles Design zeigt dieselben Inhalte`() {
        val rooms = listOf(
            RoomInfo("!a:springs.cloudheimat.de", "Garten am Mittwoch", invited = false),
            RoomInfo("!b:springs.cloudheimat.de", "Nilas Brunnen", invited = true),
        )
        val messages = listOf(
            Message("@ben:springs.cloudheimat.de", "Wer bringt am Mittwoch die Setzlinge mit?"),
            Message("@anna:springs.cloudheimat.de", "Ich. Tomaten und Basilikum."),
        )
        var screen by mutableStateOf(0)
        compose.setContent {
            SpringTheme(dark = true, dynamic = false) {
                when (screen) {
                    0 -> RoomsScreen("@anna:springs.cloudheimat.de", rooms, false, null, {}, {}) { JoinBox(false, {}, {}) }
                    1 -> ChatScreen("Garten am Mittwoch", "@anna:springs.cloudheimat.de", messages, null, {}, {})
                    else -> LoginScreen(false, "Anmelden hat nicht geklappt. Bitte Brunnen, Name und Passwort prüfen.") { _, _, _ -> }
                }
            }
        }
        compose.onNodeWithText("Nilas Brunnen").assertExists()
        compose.onRoot().captureRoboImage("build/screens/8-raeume-dunkel.png")
        screen = 1
        compose.onNodeWithText("Ich. Tomaten und Basilikum.").assertExists()
        compose.onRoot().captureRoboImage("build/screens/9-nachrichten-dunkel.png")
        screen = 2
        compose.onNodeWithText("Anmelden").assertExists()
        compose.onRoot().captureRoboImage("build/screens/10-anmelden-dunkel.png")
    }

    @Test
    fun `die App bietet eine neue Fassung an und laesst sich auf automatisch stellen`() {
        var state by mutableStateOf<UpdateState>(UpdateState.Idle)
        var auto by mutableStateOf(false)
        var nachgesehen = 0
        var installiert = 0
        var lizenzen = 0
        compose.setContent {
            SpringTheme(dynamic = false) {
                RoomsScreen("@anna:springs.cloudheimat.de", emptyList(), false, null, {}, {}, footer = {
                    AppBox("0.5.0", state, auto, { nachgesehen++ }, { installiert++ }, { auto = it }, { lizenzen++ })
                })
            }
        }
        compose.onNodeWithText("Fassung 0.5.0").assertExists()
        compose.onNodeWithText("Nachsehen").performClick()
        assertEquals(1, nachgesehen)
        state = UpdateState.Ready("0.6.0")
        compose.onNodeWithText("Fassung 0.6.0 liegt bereit").assertExists()
        compose.onRoot().captureRoboImage("build/screens/13-app.png")
        compose.onNodeWithText("Installieren").performClick()
        assertEquals(1, installiert)
        compose.onNodeWithText("Automatisch aktualisieren").performClick()
        assertEquals(true, auto)
        compose.onNodeWithText("Lizenzen").performClick()
        assertEquals(1, lizenzen)
    }

    @Test
    fun `die Lizenzen sind lesbar und fuehren zurueck`() {
        var zurueck = 0
        compose.setContent { SpringTheme(dynamic = false) { LicensesScreen("Apache-2.0\n  de.connect2x.trixnity:trixnity-client 5.13.0") { zurueck++ } } }
        compose.onNodeWithText("trixnity-client", substring = true).assertExists()
        compose.onNodeWithContentDescription("Zurück").performClick()
        assertEquals(1, zurueck)
    }
}
