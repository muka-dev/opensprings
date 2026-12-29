package de.opensprings.app.android

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.opensprings.app.Message
import de.opensprings.app.RoomInfo

// Farben des Brunnenzeichens. Die Oberfläche selbst nimmt die Farben des Systems, wo es welche gibt.
private val Water = Color(0xFF12779A)
private val Dawn = Color(0xFFF2994A)

// Für Geräte vor Android 12, die keine eigenen Systemfarben mitbringen.
private val Light = lightColorScheme(
    primary = Color(0xFF0E6885), onPrimary = Color.White,
    primaryContainer = Color(0xFFC2E8F7), onPrimaryContainer = Color(0xFF001F2A),
    secondaryContainer = Color(0xFFD5E5EC), onSecondaryContainer = Color(0xFF0E1D23),
    tertiary = Color(0xFF8B4F10), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDCC0), onTertiaryContainer = Color(0xFF2D1600),
    background = Color(0xFFF8FAFB), onBackground = Color(0xFF181C1E),
    surface = Color(0xFFF8FAFB), onSurface = Color(0xFF181C1E),
    surfaceVariant = Color(0xFFDCE4E8), onSurfaceVariant = Color(0xFF40484C),
    surfaceContainerLow = Color(0xFFF1F4F6), surfaceContainer = Color(0xFFECEFF1),
    surfaceContainerHigh = Color(0xFFE6E9EB), surfaceContainerHighest = Color(0xFFE0E3E5),
    outline = Color(0xFF70787C), outlineVariant = Color(0xFFC0C8CC),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF8ACFEA), onPrimary = Color(0xFF003546),
    primaryContainer = Color(0xFF004D65), onPrimaryContainer = Color(0xFFC2E8F7),
    secondaryContainer = Color(0xFF3A4A50), onSecondaryContainer = Color(0xFFD5E5EC),
    tertiary = Color(0xFFFFB877), onTertiary = Color(0xFF4A2800),
    tertiaryContainer = Color(0xFF6A3B00), onTertiaryContainer = Color(0xFFFFDCC0),
    background = Color(0xFF101416), onBackground = Color(0xFFE0E3E5),
    surface = Color(0xFF101416), onSurface = Color(0xFFE0E3E5),
    surfaceVariant = Color(0xFF40484C), onSurfaceVariant = Color(0xFFC0C8CC),
    surfaceContainerLow = Color(0xFF181C1E), surfaceContainer = Color(0xFF1C2022),
    surfaceContainerHigh = Color(0xFF272B2D), surfaceContainerHighest = Color(0xFF313537),
    outline = Color(0xFF8A9296), outlineVariant = Color(0xFF40484C),
)

/**
 * Hell oder dunkel wie das System. Ab Android 12 kommen auch die Farben vom System (aus dem Hintergrundbild),
 * damit die App aussieht wie ein Teil des Geräts. [dynamic] aus heißt: immer die eigenen Farben, etwa für Tests.
 */
@Composable
fun SpringTheme(dark: Boolean = isSystemInDarkTheme(), dynamic: Boolean = true, content: @Composable () -> Unit) {
    val colors = when {
        dynamic && Build.VERSION.SDK_INT >= 31 ->
            if (dark) dynamicDarkColorScheme(LocalContext.current) else dynamicLightColorScheme(LocalContext.current)
        dark -> Dark
        else -> Light
    }
    MaterialTheme(colorScheme = colors, content = content)
}

/** Das Zeichen: ein Tropfen über einer Brunnenschale. Flach, ohne Glanz. */
@Composable
fun SpringEmblem(size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(Water)
        val drop = Path().apply {
            moveTo(w * 0.5f, h * 0.17f)
            cubicTo(w * 0.5f, h * 0.17f, w * 0.33f, h * 0.38f, w * 0.33f, h * 0.48f)
            cubicTo(w * 0.33f, h * 0.60f, w * 0.41f, h * 0.66f, w * 0.5f, h * 0.66f)
            cubicTo(w * 0.59f, h * 0.66f, w * 0.67f, h * 0.60f, w * 0.67f, h * 0.48f)
            cubicTo(w * 0.67f, h * 0.38f, w * 0.5f, h * 0.17f, w * 0.5f, h * 0.17f)
            close()
        }
        drawPath(drop, Color.White)
        drawArc(
            Dawn, startAngle = 20f, sweepAngle = 140f, useCenter = false,
            topLeft = Offset(w * 0.2f, h * 0.36f), size = Size(w * 0.6f, h * 0.46f),
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round),
        )
    }
}

/** Der Pfeil zurück, oben links, wie auf Android üblich. */
@Composable
private fun BackArrow(onBack: () -> Unit) {
    val color = LocalContentColor.current
    IconButton(onBack, Modifier.semantics { contentDescription = "Zurück" }) {
        Canvas(Modifier.size(20.dp)) {
            val w = size.width
            val width = w * 0.1f
            drawLine(color, Offset(w * 0.1f, w * 0.5f), Offset(w * 0.9f, w * 0.5f), width, StrokeCap.Round)
            drawLine(color, Offset(w * 0.1f, w * 0.5f), Offset(w * 0.45f, w * 0.15f), width, StrokeCap.Round)
            drawLine(color, Offset(w * 0.1f, w * 0.5f), Offset(w * 0.45f, w * 0.85f), width, StrokeCap.Round)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Bar(title: String, onBack: (() -> Unit)? = null, actions: @Composable () -> Unit = {}) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = { if (onBack != null) BackArrow(onBack) },
        actions = { actions() },
    )
}

@Composable
private fun ErrorLine(error: String?) {
    if (error != null) Text(
        error, Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.errorContainer).padding(16.dp, 10.dp),
        color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
fun LoginScreen(busy: Boolean, error: String?, onLogin: (String, String, String) -> Unit) {
    var server by remember { mutableStateOf("springs.cloudheimat.de") }
    var user by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    val ready = !busy && user.isNotBlank() && password.isNotEmpty()
    Scaffold { inner ->
        Column(
            Modifier.padding(inner).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(32.dp))
            SpringEmblem(64.dp)
            Text("OpenSprings", style = MaterialTheme.typography.headlineMedium)
            Text("Melde dich an deinem Brunnen an.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            OutlinedTextField(server, { server = it }, Modifier.fillMaxWidth(), label = { Text("Brunnen") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next))
            OutlinedTextField(user, { user = it }, Modifier.fillMaxWidth(), label = { Text("Name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false,
                    imeAction = ImeAction.Next))
            OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Passwort") },
                singleLine = true,
                visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = { TextButton({ show = !show }) { Text(if (show) "Verbergen" else "Zeigen") } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (ready) onLogin(server, user, password) }))
            Button({ onLogin(server, user, password) }, Modifier.fillMaxWidth().height(52.dp), enabled = ready) {
                Text(if (busy) "Melde an …" else "Anmelden")
            }
        }
    }
}

/** Beitreten über einen Link, eine Raumadresse oder einen QR-Code. */
@Composable
fun JoinBox(busy: Boolean, onJoin: (String) -> Unit, onScan: () -> Unit) {
    var link by remember { mutableStateOf("") }
    Column(Modifier.padding(16.dp, 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(link, { link = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Link oder Raumadresse") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { if (!busy && link.isNotBlank()) { onJoin(link); link = "" } }))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledTonalButton({ onJoin(link); link = "" }, enabled = !busy && link.isNotBlank()) { Text("Beitreten") }
            TextButton(onScan, enabled = !busy) { Text("QR-Code scannen") }
        }
    }
}

/** Zeigt den Raum-Link als QR-Code. [matrix] ist das Punktmuster: true heißt dunkel. */
@Composable
fun InviteCard(link: String, matrix: List<List<Boolean>>, onShare: () -> Unit = {}, onClose: () -> Unit) {
    Scaffold(topBar = { Bar("Einladen", onClose) }) { inner ->
        Column(
            Modifier.padding(inner).fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Ein QR-Code bleibt schwarz auf weiß, auch im dunklen Design: So liest ihn jede Kamera.
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Canvas(Modifier.padding(16.dp).size(232.dp).semantics { contentDescription = "QR-Code zum Raum" }) {
                    val cell = size.width / matrix.size
                    matrix.forEachIndexed { y, row ->
                        row.forEachIndexed { x, dark ->
                            if (dark) drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell + 0.5f, cell + 0.5f))
                        }
                    }
                }
            }
            Text("Mit der Kamera scannen. Wer OpenSprings hat, landet im Raum. Wer noch keine App hat, " +
                "bekommt eine angeboten. Beitreten geht, wenn der Raum offen ist oder die Person eingeladen wurde.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            Button(onShare, Modifier.fillMaxWidth().height(52.dp)) { Text("Link teilen") }
            Text(link, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun RoomsScreen(
    userId: String, rooms: List<RoomInfo>, busy: Boolean, error: String?,
    onOpen: (RoomInfo) -> Unit, onLogout: () -> Unit, footer: @Composable () -> Unit = {},
    extra: @Composable () -> Unit = {},
) {
    var asking by remember { mutableStateOf(false) }
    if (asking) AlertDialog(
        onDismissRequest = { asking = false },
        title = { Text("Abmelden?") },
        text = { Text("Dieses Gerät vergisst dabei seine Schlüssel. Ältere Nachrichten sind danach hier nicht mehr lesbar.") },
        confirmButton = { TextButton({ asking = false; onLogout() }) { Text("Abmelden") } },
        dismissButton = { TextButton({ asking = false }) { Text("Bleiben") } },
    )
    Scaffold(topBar = { Bar("Räume") }) { inner ->
        LazyColumn(Modifier.padding(inner).fillMaxSize()) {
            item { ErrorLine(error) }
            if (rooms.isEmpty()) item {
                Text("Noch kein Raum. Sobald dich jemand einlädt, erscheint die Einladung hier.",
                    Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(rooms, key = { it.id }) { room ->
                val colors = MaterialTheme.colorScheme
                ListItem(
                    modifier = Modifier.clickable(enabled = !busy) { onOpen(room) },
                    leadingContent = {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape)
                                .background(if (room.invited) colors.tertiaryContainer else colors.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text((room.name ?: "Raum").trimStart('#', '!').take(1).uppercase(),
                                color = if (room.invited) colors.onTertiaryContainer else colors.onPrimaryContainer,
                                style = MaterialTheme.typography.titleMedium)
                        }
                    },
                    headlineContent = { Text(room.name ?: "Raum ohne Namen", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = if (room.invited) {
                        { Text("Einladung. Tippen, um beizutreten.", color = colors.tertiary) }
                    } else null,
                )
            }
            // Die Räume stehen oben, denn ihretwegen öffnet man die App. Beitreten und Abmelden sind seltener.
            item {
                HorizontalDivider(Modifier.padding(top = 8.dp))
                Text("Einem Raum beitreten", Modifier.padding(16.dp, 16.dp, 16.dp, 0.dp),
                    style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
            item { extra() }
            item {
                HorizontalDivider(Modifier.padding(top = 8.dp))
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Angemeldet als $userId", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton({ asking = true }, enabled = !busy) { Text("Abmelden") }
                }
            }
            item { footer() }
        }
    }
}

@Composable
fun ChatScreen(
    title: String, userId: String, messages: List<Message>, error: String?,
    onBack: () -> Unit, onSend: (String) -> Unit, onInvite: () -> Unit = {},
) {
    val list = rememberLazyListState()
    var draft by remember { mutableStateOf("") }
    LaunchedEffect(messages.size) { if (messages.isNotEmpty()) list.scrollToItem(messages.lastIndex) }
    Scaffold(
        topBar = { Bar(title, onBack) { TextButton(onInvite) { Text("Einladen") } } },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp, 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(draft, { draft = it }, Modifier.weight(1f), placeholder = { Text("Nachricht") },
                        shape = RoundedCornerShape(24.dp), maxLines = 4,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
                    Button({ onSend(draft.trim()); draft = "" }, enabled = draft.isNotBlank()) { Text("Senden") }
                }
            }
        },
    ) { inner ->
        Column(Modifier.padding(inner).fillMaxSize()) {
            ErrorLine(error)
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = list, contentPadding = PaddingValues(16.dp, 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (messages.isEmpty()) item {
                    Text("Noch keine Nachricht. Schreib die erste.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(messages) { Bubble(it, own = it.sender == userId) }
            }
        }
    }
}

@Composable
private fun Bubble(message: Message, own: Boolean) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp, 18.dp, if (own) 4.dp else 18.dp, if (own) 18.dp else 4.dp)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = if (own) Alignment.End else Alignment.Start) {
        if (!own) Text(message.sender.substringBefore(':').removePrefix("@"),
            Modifier.padding(start = 12.dp, bottom = 2.dp), style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant)
        Surface(
            Modifier.widthIn(max = 300.dp), shape = shape,
            color = if (own) colors.primaryContainer else colors.surfaceContainerHigh,
            contentColor = if (own) colors.onPrimaryContainer else colors.onSurface,
        ) {
            Text(message.text ?: "Nicht lesbar. Die Nachricht ist älter als diese Anmeldung.",
                Modifier.padding(14.dp, 9.dp),
                color = if (message.text == null) colors.onSurfaceVariant else LocalContentColor.current)
        }
    }
}

/** Die App selbst: Fassung, Aktualisierung vom eigenen Brunnen, Lizenzen. */
@Composable
fun AppBox(
    version: String, state: UpdateState, auto: Boolean,
    onCheck: () -> Unit, onInstall: () -> Unit, onAuto: (Boolean) -> Unit, onLicenses: () -> Unit,
) {
    Column {
        HorizontalDivider()
        Text("App", Modifier.padding(16.dp, 16.dp, 16.dp, 0.dp),
            style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        ListItem(
            headlineContent = {
                Text(when (state) {
                    is UpdateState.Ready -> "Fassung ${state.version} liegt bereit"
                    UpdateState.Checking -> "Sehe am Brunnen nach …"
                    UpdateState.Current -> "Fassung $version, aktuell"
                    UpdateState.Failed -> "Nachsehen hat nicht geklappt"
                    UpdateState.Idle -> "Fassung $version"
                })
            },
            supportingContent = if (state is UpdateState.Ready) {
                { Text("Installiert ist $version. Android fragt beim ersten Mal nach.") }
            } else null,
            trailingContent = {
                if (state is UpdateState.Ready) Button(onInstall) { Text("Installieren") }
                else TextButton(onCheck, enabled = state != UpdateState.Checking) { Text("Nachsehen") }
            },
        )
        ListItem(
            modifier = Modifier.toggleable(auto, role = Role.Switch, onValueChange = onAuto),
            headlineContent = { Text("Automatisch aktualisieren") },
            supportingContent = { Text("Sieht zweimal am Tag am Brunnen nach und installiert neue Fassungen.") },
            trailingContent = { Switch(auto, onCheckedChange = null) },
        )
        ListItem(modifier = Modifier.clickable(onClick = onLicenses), headlineContent = { Text("Lizenzen") },
            supportingContent = { Text("Die verwendeten Bibliotheken und ihre Lizenzen.") })
    }
}

/** Die Lizenzhinweise, wie der Bau sie aus den Bibliotheken gelesen hat. */
@Composable
fun LicensesScreen(text: String, onBack: () -> Unit) {
    Scaffold(topBar = { Bar("Lizenzen", onBack) }) { inner ->
        Text(text, Modifier.padding(inner).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun StartingScreen() {
    Surface(Modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.Center) { SpringEmblem(72.dp) }
    }
}
