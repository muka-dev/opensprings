package de.opensprings.app.android

import android.Manifest
import android.app.Application
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import de.opensprings.app.RoomInfo
import de.opensprings.app.roomFromLink
import de.opensprings.app.inviteLink
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Zustand der Oberfläche. Die Sitzung selbst liegt in [Session], die Arbeit macht [Spring]. */
class AppModel(app: Application) : AndroidViewModel(app) {
    var room by mutableStateOf<RoomInfo?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var starting by mutableStateOf(true)
        private set

    init {
        // Beim Start: gespeicherte Sitzung fortsetzen, ohne Passwort.
        work {
            Session.ensure(getApplication())
            starting = false
        }
    }

    fun login(server: String, user: String, password: String) = work {
        val url = server.trim().let { if ("://" in it) it else "https://$it" }
        Session.login(getApplication(), url, user.trim(), password)
            .onFailure { error = "Anmelden hat nicht geklappt. Bitte Brunnen, Name und Passwort prüfen." }
    }

    fun logout() = work {
        room = null
        Session.logout(getApplication())
    }

    fun open(target: RoomInfo) = work {
        if (target.invited) {
            Session.spring.value?.join(target.id)?.onFailure {
                error = "Beitreten hat nicht geklappt."
                return@work
            }
        }
        show(target)
    }

    private fun show(target: RoomInfo) {
        room = target
        Session.show(getApplication(), target.id)
    }

    /** Öffnet einen Raum, in dem man schon ist, etwa aus dem Widget. Alles andere bleibt ohne Wirkung. */
    fun openJoined(roomId: String) = work {
        Session.spring.value?.rooms()?.first()?.find { it.id == roomId && !it.invited }?.let(::show)
    }

    /**
     * Ein Link von außen: aus einer anderen App, einer Webseite oder einem gescannten Code.
     * Beigetreten wird erst nach einer Rückfrage, denn wer beitritt, zeigt dem Raum seinen Namen.
     */
    fun fromOutside(link: String) = work {
        val target = roomFromLink(link)
        val known = Session.spring.value?.rooms()?.first()?.find { it.id == target && !it.invited }
        when {
            target == null -> error = "Das ist kein Link zu einem Raum."
            known != null -> show(known)
            else -> asking = target
        }
    }

    /** Der Raum aus einem Link von außen, der auf die Rückfrage wartet. */
    var asking by mutableStateOf<String?>(null)

    /** Ein Raum, den Widget oder Mitteilung öffnen wollen. Er wartet, bis jemand angemeldet ist. */
    var pendingRoom by mutableStateOf<String?>(null)

    /** Beitreten über einen Link, eine Raumadresse oder den Inhalt eines QR-Codes. */
    fun join(text: String) = work {
        val spring = Session.spring.value ?: return@work
        spring.join(text)
            .onSuccess { id ->
                show(spring.rooms().first().find { it.id == id } ?: RoomInfo(id, null, invited = false))
            }
            .onFailure {
                error = if (roomFromLink(text) == null) "Das ist kein Link zu einem Raum."
                else "Beitreten hat nicht geklappt. Ist der Raum nicht offen, bitte um eine Einladung."
            }
    }

    /** Ein Link, der die App geöffnet hat. Er wartet, bis jemand angemeldet ist. */
    var pendingLink by mutableStateOf<String?>(null)

    var inviting by mutableStateOf(false)

    /** Ob gerade die Lizenzhinweise zu sehen sind. */
    var licenses by mutableStateOf(false)

    var autoUpdate by mutableStateOf(Updater.auto(app))
        private set

    fun setAuto(on: Boolean) {
        Updater.setAuto(getApplication(), on)
        autoUpdate = on
    }

    // Eigene Aufträge, damit die Oberfläche beim Laden der neuen Fassung bedienbar bleibt.
    fun checkUpdate() {
        val userId = Session.spring.value?.userId ?: return
        viewModelScope.launch { Updater.check(getApplication(), userId) }
    }

    fun installUpdate() {
        viewModelScope.launch { Updater.install(getApplication()) }
    }

    fun leaveRoom() {
        inviting = false
        room = null
        Session.show(getApplication(), null)
    }

    fun send(text: String) = work {
        runCatching { Session.spring.value?.send(room!!.id, text) }.onFailure { error = "Senden hat nicht geklappt." }
    }

    private fun work(block: suspend () -> Unit) {
        viewModelScope.launch {
            busy = true
            error = null
            block()
            busy = false
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onStart() {
        super.onStart()
        Session.appVisible = true
    }

    override fun onStop() {
        Session.appVisible = false
        super.onStop()
    }

    private val model: AppModel by viewModels()

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        take(intent)
    }

    private fun take(intent: Intent) {
        intent.dataString?.let { model.pendingLink = it }
        intent.getStringExtra(EXTRA_ROOM)?.let { model.pendingRoom = it }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inhalt bis unter Status- und Navigationsleiste, deren Symbole passen sich an hell und dunkel an.
        enableEdgeToEdge()
        if (savedInstanceState == null) take(intent)
        setContent {
            SpringTheme {
                Surface(Modifier.fillMaxSize().imePadding()) { App() }
            }
        }
    }
}

@Composable
private fun App(model: AppModel = viewModel()) {
    val spring by Session.spring.collectAsState()
    // Ab Android 13 fragt das System, ob die App Mitteilungen zeigen darf. Einmal fragen, sobald jemand angemeldet ist.
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(spring != null) {
        if (spring != null && Build.VERSION.SDK_INT >= 33) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    val session = spring
    val room = model.room
    val scan = rememberLauncherForActivityResult(ScanContract()) { result -> result.contents?.let(model::fromOutside) }
    val context = LocalContext.current
    LaunchedEffect(session != null, model.pendingLink) {
        val link = model.pendingLink
        if (session != null && link != null) {
            model.pendingLink = null
            model.fromOutside(link)
        }
    }
    LaunchedEffect(session != null, model.pendingRoom) {
        val target = model.pendingRoom
        if (session != null && target != null) {
            model.pendingRoom = null
            model.openJoined(target)
        }
    }
    model.asking?.let { target ->
        AlertDialog(
            onDismissRequest = { model.asking = null },
            title = { Text("Raum beitreten?") },
            text = { Text("$target\n\nWer beitritt, ist für alle im Raum mit Namen sichtbar.") },
            confirmButton = { TextButton({ model.asking = null; model.join(target) }) { Text("Beitreten") } },
            dismissButton = { TextButton({ model.asking = null }) { Text("Nicht beitreten") } },
        )
    }
    when {
        model.starting -> StartingScreen()
        session == null -> LoginScreen(model.busy, model.error, model::login)
        model.licenses -> {
            BackHandler { model.licenses = false }
            val text = remember {
                runCatching { context.assets.open("lizenzen.txt").bufferedReader().use { it.readText() } }
                    .getOrDefault("Die Liste fehlt in dieser Fassung.")
            }
            LicensesScreen(text) { model.licenses = false }
        }
        room == null -> {
            val rooms by remember(session) { session.rooms() }.collectAsState(emptyList())
            val update by Updater.state.collectAsState()
            RoomsScreen(session.userId, rooms, model.busy, model.error, model::open, model::logout, footer = {
                AppBox(BuildConfig.VERSION_NAME, update, model.autoUpdate, model::checkUpdate, model::installUpdate,
                    model::setAuto) { model.licenses = true }
            }) {
                JoinBox(model.busy, model::join) {
                    scan.launch(ScanOptions().setDesiredBarcodeFormats(ScanOptions.QR_CODE).setBeepEnabled(false)
                        .setOrientationLocked(false).setPrompt("QR-Code des Raums in den Rahmen halten"))
                }
            }
        }
        model.inviting -> {
            BackHandler { model.inviting = false }
            val link = inviteLink(session.userId, room.id)
            InviteCard(link, remember(link) { qrMatrix(link) }, onShare = {
                context.startActivity(Intent.createChooser(
                    Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, link), null))
            }) { model.inviting = false }
        }
        else -> {
            BackHandler { model.leaveRoom() }
            val messages by remember(session, room.id) { session.messages(room.id) }.collectAsState(emptyList())
            ChatScreen(room.name ?: "Raum", session.userId, messages, model.error, model::leaveRoom, model::send) {
                model.inviting = true
            }
        }
    }
}

/** Das Punktmuster eines QR-Codes für [text]. */
fun qrMatrix(text: String): List<List<Boolean>> {
    val bits = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, mapOf(EncodeHintType.MARGIN to 1))
    return List(bits.height) { y -> List(bits.width) { x -> bits.get(x, y) } }
}
