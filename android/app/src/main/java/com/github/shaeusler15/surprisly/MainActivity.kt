package com.github.shaeusler15.surprisly

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Shapes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme(
                    primary = Color(0xFFFB7185),
                    onPrimary = Color(0xFF4C0519),
                    primaryContainer = Color(0xFF881337),
                    onPrimaryContainer = Color(0xFFFFE4E6),
                    secondary = Color(0xFFFB923C),
                    onSecondary = Color(0xFF431407),
                    secondaryContainer = Color(0xFF7C2D12),
                    onSecondaryContainer = Color(0xFFFFEDD5),
                    background = Color(0xFF1C0A10),
                    onBackground = Color(0xFFFFE4E6),
                    surface = Color(0xFF2A1219),
                    onSurface = Color(0xFFFFE4E6),
                    surfaceVariant = Color(0xFF4A1F2B),
                    onSurfaceVariant = Color(0xFFFECDD3),
                    outline = Color(0xFF7F1D3A),
                ) else lightColorScheme(
                    primary = Color(0xFFE11D48),
                    onPrimary = Color.White,
                    primaryContainer = Color(0xFFFFE4E6),
                    onPrimaryContainer = Color(0xFF881337),
                    secondary = Color(0xFFEA580C),
                    onSecondary = Color.White,
                    secondaryContainer = Color(0xFFFFEDD5),
                    onSecondaryContainer = Color(0xFF7C2D12),
                    background = Color(0xFFFFF7ED),
                    onBackground = Color(0xFF431407),
                    surface = Color.White,
                    onSurface = Color(0xFF431407),
                    surfaceVariant = Color(0xFFFFE4E6),
                    onSurfaceVariant = Color(0xFF9F1239),
                    outline = Color(0xFFFECDD3),
                ),
                shapes = Shapes(
                    small = RoundedCornerShape(12.dp),
                    medium = RoundedCornerShape(20.dp),
                    large = RoundedCornerShape(28.dp),
                ),
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SurprislyApp()
                }
            }
        }
    }
}

private sealed interface Screen {
    data object Dashboard : Screen
    data object Wizard : Screen
    data class Editor(val surpriseId: String) : Screen
    data class Preview(val surpriseId: String) : Screen
}

/**
 * Local-first Creator app: no account, no server. Data lives in
 * internal storage (Storage), sharing happens through the exported
 * HTML file; the web viewer under /s/[token] stays the optional
 * link-based alternative for later.
 */
@Composable
private fun SurprislyApp() {
    val context = LocalContext.current
    val surprises = remember {
        mutableStateListOf<Surprise>().apply {
            addAll(Storage.load(context) ?: demoSurprises())
        }
    }
    var screen by remember { mutableStateOf<Screen>(Screen.Dashboard) }

    // Persist every change (small JSON, written off the main thread).
    val snapshot = surprises.toList()
    LaunchedEffect(snapshot) {
        withContext(Dispatchers.IO) { Storage.save(context, snapshot) }
    }

    fun update(updated: Surprise) {
        val index = surprises.indexOfFirst { it.id == updated.id }
        if (index >= 0) surprises[index] = updated
    }

    when (val current = screen) {
        is Screen.Dashboard -> DashboardScreen(
            surprises = surprises,
            onOpen = { screen = Screen.Editor(it) },
            onNew = {
                val surprise = newSurprise()
                surprises.add(0, surprise)
                screen = Screen.Editor(surprise.id)
            },
            onNewWithWizard = { screen = Screen.Wizard },
            onDuplicate = { id ->
                surprises.firstOrNull { it.id == id }?.let { surprises.add(0, it.duplicated()) }
            },
            onDelete = { id -> surprises.removeAll { it.id == id } },
            onRestore = { imported, replaceAll ->
                val restored = if (replaceAll) {
                    imported
                } else {
                    mergeSurprises(surprises.toList(), imported)
                }
                surprises.clear()
                surprises.addAll(restored)
            },
        )

        is Screen.Wizard -> {
            BackHandler { screen = Screen.Dashboard }
            WizardScreen(
                onCancel = { screen = Screen.Dashboard },
                onCreate = { surprise ->
                    surprises.add(0, surprise)
                    screen = Screen.Editor(surprise.id)
                },
            )
        }

        is Screen.Editor -> {
            val surprise = surprises.firstOrNull { it.id == current.surpriseId }
            if (surprise == null) {
                screen = Screen.Dashboard
            } else {
                BackHandler { screen = Screen.Dashboard }
                EditorScreen(
                    surprise = surprise,
                    onChange = ::update,
                    onBack = { screen = Screen.Dashboard },
                    onPreview = { screen = Screen.Preview(surprise.id) },
                )
            }
        }

        is Screen.Preview -> {
            val surprise = surprises.firstOrNull { it.id == current.surpriseId }
            if (surprise == null) {
                screen = Screen.Dashboard
            } else {
                BackHandler { screen = Screen.Editor(surprise.id) }
                PreviewScreen(
                    surprise = surprise,
                    onClose = { screen = Screen.Editor(surprise.id) },
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Dashboard
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardScreen(
    surprises: List<Surprise>,
    onOpen: (String) -> Unit,
    onNew: () -> Unit,
    onNewWithWizard: () -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onRestore: (imported: List<Surprise>, replaceAll: Boolean) -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<Surprise?>(null) }
    var showNewDialog by remember { mutableStateOf(false) }
    var showAiDialog by remember { mutableStateOf(false) }
    if (showAiDialog) {
        AiModelsDialog(onDismiss = { showAiDialog = false })
    }

    // Full backup (ZIP: data + images) and restore, via system dialogs.
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingImport by remember { mutableStateOf<List<Surprise>?>(null) }
    var backupMessage by remember { mutableStateOf<String?>(null) }
    var updateVersion by remember { mutableStateOf<String?>(null) }

    // One anonymous check against GitHub Releases; failures stay silent.
    LaunchedEffect(Unit) {
        val latest = withContext(Dispatchers.IO) { UpdateCheck.fetchLatestVersion() }
        if (latest != null &&
            isNewerVersion(latest, UpdateCheck.currentVersion(context)) &&
            !UpdateCheck.isDismissed(context, latest)
        ) {
            updateVersion = latest
        }
    }

    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri != null) {
            val snapshot = surprises.toList()
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            Storage.writeBackup(context, snapshot, output)
                        } ?: error("Datei konnte nicht geöffnet werden.")
                    }
                }
                backupMessage = if (result.isSuccess) {
                    "Backup gespeichert (${snapshot.size} Überraschungen inkl. Bilder)."
                } else {
                    "Backup fehlgeschlagen: ${result.exceptionOrNull()?.message}"
                }
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            Storage.readBackup(context, input)
                        } ?: error("Datei konnte nicht geöffnet werden.")
                    }
                }
                result.onSuccess { pendingImport = it }
                result.onFailure {
                    backupMessage = it.message ?: "Restore fehlgeschlagen."
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🎁 Surprisly", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = { backupLauncher.launch(Storage.backupFileName()) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) { Text("💾 Full-Backup") }
                    OutlinedButton(
                        onClick = { showAiDialog = true },
                        modifier = Modifier.height(52.dp),
                    ) { Text("🤖 KI") }
                    OutlinedButton(
                        onClick = {
                            restoreLauncher.launch(
                                arrayOf("application/zip", "application/octet-stream"),
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) { Text("📥 Restore") }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNewDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Text("＋  Neue Überraschung", fontWeight = FontWeight.SemiBold)
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            updateVersion?.let { version ->
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    ) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "✨ Update verfügbar: Version $version",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Eine neue Surprisly-Version ist da. Herunterladen und einfach drüber installieren – deine Überraschungen bleiben erhalten.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        context.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse(UpdateCheck.RELEASES_PAGE_URL),
                                            ),
                                        )
                                    },
                                ) { Text("Update ansehen") }
                                TextButton(
                                    onClick = {
                                        UpdateCheck.dismiss(context, version)
                                        updateVersion = null
                                    },
                                ) { Text("Später") }
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    "Meine Überraschungen 🎁",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Erstellen, remixen und als HTML-Datei verschenken – " +
                        "lokal auf diesem Gerät, ohne Konto.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
            }

            if (surprises.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("🎁", fontSize = 44.sp)
                            Text(
                                "Noch nichts hier",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "Tippe auf „＋ Neue Überraschung“ und der Assistent " +
                                    "hilft dir beim ersten Geschenk.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            items(surprises, key = { it.id }) { surprise ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(surprise.id) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                ) {
                    // Theme gradient strip on top of each card.
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(Brush.horizontalGradient(surprise.theme.gradient)),
                    )
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.verticalGradient(surprise.theme.gradient)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("🎁", fontSize = 20.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    surprise.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${surprise.cards.size} Karten · ${surprise.theme.name}" +
                                        if (surprise.sourceSurpriseId != null) " · Remix" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            StatusChip(surprise.status)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { onDuplicate(surprise.id) }) {
                                Text("Duplizieren (Remix)")
                            }
                            TextButton(onClick = { pendingDelete = surprise }) {
                                Text("Löschen")
                            }
                            TextButton(onClick = { onOpen(surprise.id) }) {
                                Text("Bearbeiten")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Surprisly ${UpdateCheck.currentVersion(context)} · " +
                        "lokal & ohne Konto · MIT-Lizenz",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }

    if (showNewDialog) {
        AlertDialog(
            onDismissRequest = { showNewDialog = false },
            title = { Text("Neue Überraschung") },
            text = {
                Text(
                    "Der Assistent stellt dir ein paar Fragen und baut daraus " +
                        "eine fertige Überraschung, die du nur noch anpassen musst.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showNewDialog = false
                    onNewWithWizard()
                }) { Text("✨ Mit Assistent") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showNewDialog = false
                        onNew()
                    }) { Text("Leer starten") }
                    TextButton(onClick = { showNewDialog = false }) { Text("Abbrechen") }
                }
            },
        )
    }

    pendingDelete?.let { surprise ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Überraschung löschen?") },
            text = { Text("„${surprise.title}“ wird gelöscht. Das lässt sich nicht rückgängig machen.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(surprise.id)
                    pendingDelete = null
                }) { Text("Löschen") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Abbrechen") }
            },
        )
    }

    pendingImport?.let { imported ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("Backup wiederherstellen?") },
            text = {
                Text(
                    "Das Backup enthält ${imported.size} Überraschung(en) inkl. Bilder.\n\n" +
                        "„Zusammenführen“ behält deine aktuellen ${surprises.size} und fügt " +
                        "die aus dem Backup hinzu. „Alles ersetzen“ löscht den aktuellen " +
                        "Stand und übernimmt nur das Backup.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRestore(imported, false)
                    pendingImport = null
                    backupMessage = "Backup zusammengeführt."
                }) { Text("Zusammenführen") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onRestore(imported, true)
                        pendingImport = null
                        backupMessage = "Backup wiederhergestellt (alles ersetzt)."
                    }) { Text("Alles ersetzen") }
                    TextButton(onClick = { pendingImport = null }) { Text("Abbrechen") }
                }
            },
        )
    }

    backupMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { backupMessage = null },
            title = { Text("Backup") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { backupMessage = null }) { Text("OK") }
            },
        )
    }
}

@Composable
private fun StatusChip(status: SurpriseStatus) {
    val (background, foreground) = when (status) {
        SurpriseStatus.PUBLISHED -> Color(0xFFDCFCE7) to Color(0xFF166534)
        SurpriseStatus.DRAFT -> Color(0xFFF3F4F6) to Color(0xFF4B5563)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(status.label, color = foreground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ---------------------------------------------------------------------------
// Editor
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorScreen(
    surprise: Surprise,
    onChange: (Surprise) -> Unit,
    onBack: () -> Unit,
    onPreview: () -> Unit,
) {
    var selectedIndex by remember(surprise.id) { mutableIntStateOf(0) }

    // Drag & drop in the card strip (long-press, then drag sideways).
    var draggingCardId by remember { mutableStateOf<String?>(null) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    val currentSurprise by rememberUpdatedState(surprise)
    val cardStepPx = with(LocalDensity.current) { 84.dp.toPx() }
    val safeIndex = selectedIndex.coerceIn(0, (surprise.cards.size - 1).coerceAtLeast(0))
    val selectedCard = surprise.cards.getOrNull(safeIndex)

    // HTML export: one self-contained file, shareable without any server.
    val context = LocalContext.current
    var showExportDialog by remember { mutableStateOf(false) }
    var showColorDialog by remember { mutableStateOf(false) }
    var pendingExportHtml by remember { mutableStateOf<String?>(null) }
    val saveHtmlLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/html"),
    ) { uri ->
        val html = pendingExportHtml
        pendingExportHtml = null
        if (uri != null && html != null) {
            context.contentResolver.openOutputStream(uri)?.use { output ->
                output.write(html.toByteArray(Charsets.UTF_8))
            }
        }
    }

    fun exportHtml(): String =
        HtmlExporter.export(
            surprise,
            Images.dataUrisFor(context, surprise),
            Audio.dataUrisFor(context, surprise),
        )

    fun shareHtmlFile() {
        val html = exportHtml()
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, HtmlExporter.fileName(surprise))
        file.writeText(html, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/html"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Eine Überraschung für dich 🎁")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Überraschung als HTML-Datei teilen"))
    }

    fun updateCard(card: StoryCard) {
        onChange(surprise.copy(cards = surprise.cards.map { if (it.id == card.id) card else it }))
    }

    // Photo picker: image is copied locally, compressed to max 1600 px.
    val scope = rememberCoroutineScope()
    var pendingImageCardId by rememberSaveable { mutableStateOf<String?>(null) }
    var imageError by remember { mutableStateOf<String?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val cardId = pendingImageCardId
        pendingImageCardId = null
        if (uri != null && cardId != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        Images.importImage(context, uri, cardId)
                    }
                }
                val card = surprise.cards.firstOrNull { it.id == cardId }
                result.onSuccess { fileName ->
                    if (card != null) {
                        updateCard(card.copy(imageUri = fileName))
                    } else {
                        imageError = "Die Karte wurde nicht mehr gefunden."
                    }
                }
                result.onFailure { error ->
                    imageError = error.message
                        ?: "Das Bild konnte nicht übernommen werden."
                }
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val haptics = LocalHapticFeedback.current

    // Voice note recording/playback for VOICE cards.
    var recorder by remember { mutableStateOf<VoiceRecorder?>(null) }
    var recordingCardId by remember { mutableStateOf<String?>(null) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var voiceError by remember { mutableStateOf<String?>(null) }
    val voicePlayer = remember { VoicePlayer() }
    var playingCardId by remember { mutableStateOf<String?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            recorder?.cancel()
            voicePlayer.stop()
        }
    }
    LaunchedEffect(recordingCardId) {
        if (recordingCardId != null) {
            recordingSeconds = 0
            while (recordingSeconds < Audio.MAX_SECONDS) {
                kotlinx.coroutines.delay(1000)
                recordingSeconds++
            }
            // Max duration reached: finish like a manual stop.
            val cardId = recordingCardId
            val active = recorder
            recorder = null
            recordingCardId = null
            if (cardId != null && active != null && active.stop()) {
                surprise.cards.firstOrNull { it.id == cardId }?.let { card ->
                    updateCard(card.copy(audioUri = Audio.fileNameFor(cardId)))
                }
            }
        }
    }

    fun startRecording(card: StoryCard) {
        voicePlayer.stop()
        playingCardId = null
        val target = Audio.file(context, Audio.fileNameFor(card.id))
        val newRecorder = VoiceRecorder(context, target)
        runCatching { newRecorder.start() }
            .onSuccess {
                recorder = newRecorder
                recordingCardId = card.id
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            .onFailure {
                voiceError = "Aufnahme konnte nicht gestartet werden. " +
                    "Ist das Mikrofon vielleicht gerade belegt?"
            }
    }

    fun stopRecording() {
        val cardId = recordingCardId ?: return
        val active = recorder
        recorder = null
        recordingCardId = null
        if (active != null && active.stop()) {
            surprise.cards.firstOrNull { it.id == cardId }?.let { card ->
                updateCard(card.copy(audioUri = Audio.fileNameFor(cardId)))
            }
        } else {
            voiceError = "Die Aufnahme war zu kurz oder konnte nicht gespeichert werden."
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val card = selectedCard
        if (granted && card != null && card.type == CardType.VOICE) {
            startRecording(card)
        } else if (!granted) {
            voiceError = "Ohne Mikrofon-Erlaubnis kann ich nichts aufnehmen. " +
                "Du kannst sie in den App-Einstellungen nachträglich erlauben."
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editor", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("‹ Zurück") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = { showExportDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                    ) { Text("📄 Exportieren") }
                    Button(
                        onClick = onPreview,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                    ) { Text("▶ Vorschau") }
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = surprise.title,
                onValueChange = { onChange(surprise.copy(title = it)) },
                label = { Text("Titel") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🎨 Stimmung / Theme", fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SurpriseThemes, key = { it.slug }) { theme ->
                        FilterChip(
                            selected = surprise.themeSlug == theme.slug,
                            onClick = { onChange(surprise.copy(themeSlug = theme.slug)) },
                            label = { Text(theme.name) },
                        )
                    }
                }
                Text("Eigene Akzentfarbe", fontWeight = FontWeight.SemiBold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item {
                        FilterChip(
                            selected = surprise.customAccentColor == null,
                            onClick = { onChange(surprise.copy(customAccentColor = null)) },
                            label = { Text("Standard") },
                        )
                    }
                    items(AccentPalette, key = { it }) { hex ->
                        val color = parseHexColor(hex) ?: Color.Gray
                        val selected = surprise.customAccentColor.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(50))
                                .background(color)
                                .then(
                                    if (selected) {
                                        Modifier.border(3.dp, Color(0xFF171717), RoundedCornerShape(50))
                                    } else {
                                        Modifier.border(1.dp, Color(0xFFD4D4D8), RoundedCornerShape(50))
                                    },
                                )
                                .clickable {
                                    onChange(surprise.copy(customAccentColor = hex))
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Text("✓", color = color.readableOnColor(), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    item {
                        OutlinedButton(onClick = { showColorDialog = true }) {
                            Text("🎨 Eigene Farbe")
                        }
                    }
                }
            }

            // Live phone preview; tap left/right to flip through the cards.
            StoryPreview(
                surprise = surprise,
                index = safeIndex,
                onIndexChange = { selectedIndex = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "🃏 Karten (${surprise.cards.size})",
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "Antippen zum Bearbeiten, lange drücken und ziehen zum Sortieren.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val cardStripState = rememberLazyListState()
                LaunchedEffect(safeIndex) {
                    if (draggingCardId == null) {
                        cardStripState.animateScrollToItem(safeIndex)
                    }
                }
                LazyRow(
                    state = cardStripState,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(surprise.cards, key = { _, card -> card.id }) { index, card ->
                        val selected = index == safeIndex
                        val dragging = draggingCardId == card.id
                        Box(
                            modifier = Modifier
                                // No placement animation for the dragged card:
                                // its layout slot snaps while dragOffsetX is
                                // compensated, keeping it glued to the finger.
                                // Animating it too caused a visible jump.
                                .animateItem(
                                    fadeInSpec = if (dragging) null else tween(220),
                                    placementSpec = if (dragging) null else tween(220),
                                    fadeOutSpec = if (dragging) null else tween(220),
                                )
                                .size(width = 76.dp, height = 104.dp)
                                .zIndex(if (dragging) 1f else 0f)
                                .graphicsLayer {
                                    if (dragging) {
                                        translationX = dragOffsetX
                                        scaleX = 1.06f
                                        scaleY = 1.06f
                                        shadowElevation = 12f
                                    }
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.verticalGradient(surprise.theme.gradient))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) {
                                        surprise.theme.accentColor
                                    } else {
                                        Color.Black.copy(alpha = 0.12f)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { selectedIndex = index }
                                .pointerInput(card.id) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            draggingCardId = card.id
                                            dragOffsetX = 0f
                                            selectedIndex = currentSurprise.cards
                                                .indexOfFirst { it.id == card.id }
                                        },
                                        onDragEnd = {
                                            draggingCardId = null
                                            dragOffsetX = 0f
                                        },
                                        onDragCancel = {
                                            draggingCardId = null
                                            dragOffsetX = 0f
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffsetX += dragAmount.x
                                            val steps = (dragOffsetX / cardStepPx)
                                                .roundToInt()
                                            if (steps != 0) {
                                                val cards = currentSurprise.cards
                                                val from = cards.indexOfFirst {
                                                    it.id == card.id
                                                }
                                                val to = (from + steps).coerceIn(
                                                    0,
                                                    cards.lastIndex,
                                                )
                                                if (from >= 0 && to != from) {
                                                    onChange(
                                                        currentSurprise.copy(
                                                            cards = cards.moved(from, to),
                                                        ),
                                                    )
                                                    selectedIndex = to
                                                    dragOffsetX -=
                                                        (to - from) * cardStepPx
                                                }
                                            }
                                        },
                                    )
                                }
                                .padding(8.dp),
                        ) {
                            Column {
                                Text(card.type.emoji, fontSize = 20.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    card.headline.ifBlank { card.type.label },
                                    color = surprise.theme.textColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    "${index + 1}",
                                    color = surprise.theme.mutedColor,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CardType.entries, key = { it.name }) { type ->
                        OutlinedButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onChange(surprise.copy(cards = surprise.cards + newCard(type)))
                                selectedIndex = surprise.cards.size
                            },
                            modifier = Modifier.height(52.dp),
                        ) {
                            Text("＋ ${type.emoji} ${type.label}")
                        }
                    }
                }
            }

            if (selectedCard != null) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Karte ${safeIndex + 1}: ${selectedCard.type.emoji} ${selectedCard.type.label}",
                        fontWeight = FontWeight.SemiBold,
                    )

                    if (selectedCard.type == CardType.IMAGE ||
                        selectedCard.type == CardType.TEXT_IMAGE
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                pendingImageCardId = selectedCard.id
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly,
                                    ),
                                )
                            }) {
                                Text(
                                    if (selectedCard.imageUri == null) {
                                        "🖼️ Bild auswählen"
                                    } else {
                                        "🖼️ Bild ändern"
                                    },
                                )
                            }
                            if (selectedCard.imageUri != null) {
                                OutlinedButton(
                                    onClick = {
                                        updateCard(selectedCard.copy(imageUri = null))
                                    },
                                ) { Text("Bild entfernen") }
                            }
                        }
                        Text(
                            "Das Bild wird lokal gespeichert, auf max. 1600 px " +
                                "komprimiert und in die HTML-Datei eingebettet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (selectedCard.type == CardType.VOICE) {
                        val isRecording = recordingCardId == selectedCard.id
                        val hasRecording = Audio.exists(context, selectedCard.audioUri)
                        val duration = selectedCard.audioUri?.let {
                            Audio.durationSeconds(context, it)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isRecording) {
                                Button(onClick = { stopRecording() }) {
                                    Text("⏹ Stopp (${recordingSeconds}s)")
                                }
                            } else {
                                OutlinedButton(onClick = {
                                    if (context.checkSelfPermission(
                                            Manifest.permission.RECORD_AUDIO,
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        startRecording(selectedCard)
                                    } else {
                                        micPermissionLauncher.launch(
                                            Manifest.permission.RECORD_AUDIO,
                                        )
                                    }
                                }) {
                                    Text(
                                        if (hasRecording) {
                                            "🎙️ Neu aufnehmen"
                                        } else {
                                            "🎙️ Aufnehmen"
                                        },
                                    )
                                }
                            }
                            if (hasRecording && !isRecording) {
                                OutlinedButton(onClick = {
                                    if (playingCardId == selectedCard.id) {
                                        voicePlayer.stop()
                                        playingCardId = null
                                    } else {
                                        playingCardId = selectedCard.id
                                        voicePlayer.play(
                                            Audio.file(
                                                context,
                                                selectedCard.audioUri!!,
                                            ),
                                        ) { playingCardId = null }
                                    }
                                }) {
                                    Text(
                                        if (playingCardId == selectedCard.id) {
                                            "⏸ Stopp"
                                        } else {
                                            "▶ Anhören" +
                                                (duration?.let { " (${it}s)" } ?: "")
                                        },
                                    )
                                }
                                OutlinedButton(onClick = {
                                    voicePlayer.stop()
                                    playingCardId = null
                                    selectedCard.audioUri?.let {
                                        Audio.file(context, it).delete()
                                    }
                                    updateCard(selectedCard.copy(audioUri = null))
                                }) { Text("Löschen") }
                            }
                        }
                        Text(
                            if (isRecording) {
                                "Aufnahme läuft … max. ${Audio.MAX_SECONDS} Sekunden."
                            } else {
                                "Deine Stimme wird lokal gespeichert und in die " +
                                    "HTML-Datei eingebettet – der Empfänger drückt " +
                                    "einfach auf Play."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        voiceError?.let { message ->
                            Text(
                                message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    if (selectedCard.type != CardType.IMAGE) {
                        OutlinedTextField(
                            value = selectedCard.headline,
                            onValueChange = { updateCard(selectedCard.copy(headline = it)) },
                            label = { Text("Überschrift") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = selectedCard.bodyText,
                            onValueChange = { updateCard(selectedCard.copy(bodyText = it)) },
                            label = { Text("Text") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onChange(
                                    surprise.copy(cards = surprise.cards.moved(safeIndex, safeIndex - 1)),
                                )
                                selectedIndex = (safeIndex - 1).coerceAtLeast(0)
                            },
                            enabled = safeIndex > 0,
                        ) { Text("← Nach vorne") }
                        OutlinedButton(
                            onClick = {
                                onChange(
                                    surprise.copy(cards = surprise.cards.moved(safeIndex, safeIndex + 1)),
                                )
                                selectedIndex = (safeIndex + 1)
                                    .coerceAtMost(surprise.cards.lastIndex)
                            },
                            enabled = safeIndex < surprise.cards.lastIndex,
                        ) { Text("Nach hinten →") }
                        OutlinedButton(
                            onClick = {
                                val deletedCard = selectedCard
                                val deletedIndex = safeIndex
                                val before = surprise
                                onChange(
                                    surprise.copy(
                                        cards = surprise.cards.filterNot { it.id == deletedCard.id },
                                    ),
                                )
                                selectedIndex = (safeIndex - 1).coerceAtLeast(0)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Karte gelöscht",
                                        actionLabel = "Rückgängig",
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        onChange(before)
                                        selectedIndex = deletedIndex
                                    }
                                }
                            },
                            enabled = surprise.cards.size > 1,
                        ) { Text("Löschen") }
                    }
                }
            }

            Text(
                "Die HTML-Datei enthält die komplette Überraschung und läuft offline " +
                    "im Browser – einfach per WhatsApp, Mail oder Datei teilen. " +
                    "Alles wird lokal auf diesem Gerät gespeichert. " +
                    "Ein Full-Backup findest du auf dem Dashboard.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showColorDialog) {
        val start = parseHexColor(surprise.customAccentColor) ?: surprise.theme.accentColor
        var red by remember { mutableFloatStateOf(start.red) }
        var green by remember { mutableFloatStateOf(start.green) }
        var blue by remember { mutableFloatStateOf(start.blue) }
        val picked = Color(red, green, blue)
        AlertDialog(
            onDismissRequest = { showColorDialog = false },
            title = { Text("Eigene Akzentfarbe") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(picked),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            picked.toHex(),
                            color = picked.readableOnColor(),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text("Rot", style = MaterialTheme.typography.bodySmall)
                    Slider(value = red, onValueChange = { red = it }, valueRange = 0f..1f)
                    Text("Grün", style = MaterialTheme.typography.bodySmall)
                    Slider(value = green, onValueChange = { green = it }, valueRange = 0f..1f)
                    Text("Blau", style = MaterialTheme.typography.bodySmall)
                    Slider(value = blue, onValueChange = { blue = it }, valueRange = 0f..1f)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onChange(surprise.copy(customAccentColor = picked.toHex()))
                    showColorDialog = false
                }) { Text("Übernehmen") }
            },
            dismissButton = {
                TextButton(onClick = { showColorDialog = false }) { Text("Abbrechen") }
            },
        )
    }

    imageError?.let { message ->
        AlertDialog(
            onDismissRequest = { imageError = null },
            title = { Text("Bild konnte nicht übernommen werden") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { imageError = null }) { Text("OK") }
            },
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Als HTML-Datei exportieren") },
            text = {
                Text(
                    "Die Datei enthält die komplette Überraschung und funktioniert " +
                        "ohne Server und ohne Internet.\n\n" +
                        "Wichtig: Eine Datei kann keinen Code-Schutz und kein " +
                        "Ablaufdatum erzwingen – wer die Datei hat, kann alles sehen " +
                        "und sie weiterleiten. Für geschützte Überraschungen ist " +
                        "später der private Link da.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExportDialog = false
                    shareHtmlFile()
                }) { Text("Teilen") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showExportDialog = false
                        pendingExportHtml = exportHtml()
                        saveHtmlLauncher.launch(HtmlExporter.fileName(surprise))
                    }) { Text("Speichern") }
                    TextButton(onClick = { showExportDialog = false }) { Text("Abbrechen") }
                }
            },
        )
    }
}

// ---------------------------------------------------------------------------
// Story preview (editor + fullscreen share the same rendering)
// ---------------------------------------------------------------------------

@Composable
private fun StoryPreview(
    surprise: Surprise,
    index: Int,
    onIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    fullscreen: Boolean = false,
    onClose: (() -> Unit)? = null,
) {
    val theme = surprise.theme
    val card = surprise.cards.getOrNull(index) ?: return
    val context = LocalContext.current
    val voicePlayer = remember { VoicePlayer() }
    var voicePlaying by remember { mutableStateOf(false) }
    LaunchedEffect(index) {
        voicePlayer.stop()
        voicePlaying = false
    }
    DisposableEffect(Unit) {
        onDispose { voicePlayer.stop() }
    }

    Box(
        modifier = modifier
            .clip(if (fullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(theme.gradient)),
    ) {
        // Soft decorative light circles behind the card content.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(220.dp)
                .graphicsLayer { translationX = 70f; translationY = -70f }
                .clip(CircleShape)
                .background(theme.accentColor.copy(alpha = 0.14f)),
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .size(180.dp)
                .graphicsLayer { translationX = -60f; translationY = 60f }
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f)),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                surprise.cards.forEachIndexed { segmentIndex, _ ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (segmentIndex <= index) {
                                    theme.accentColor
                                } else {
                                    theme.textColor.copy(alpha = 0.22f)
                                },
                            ),
                    )
                }
            }

            // Direction-aware slide + fade between cards, like the web viewer.
            var previousIndex by remember(surprise.id) { mutableIntStateOf(index) }
            val direction = if (index >= previousIndex) 1 else -1
            LaunchedEffect(index) { previousIndex = index }
            AnimatedContent(
                targetState = index,
                transitionSpec = {
                    (slideInHorizontally(tween(320)) { it / 3 * direction } +
                        fadeIn(tween(320))) togetherWith
                        (slideOutHorizontally(tween(320)) { -it / 3 * direction } +
                            fadeOut(tween(320)))
                },
                label = "cardTransition",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { animatedIndex ->
                val animatedCard = surprise.cards.getOrNull(animatedIndex)
                if (animatedCard != null) {
                    StoryCardContent(
                        card = animatedCard,
                        theme = theme,
                        // In fullscreen the real button is an overlay above
                        // the tap zones (see below); the editor preview
                        // shows the decorative pill inside the card.
                        showActionPill = !fullscreen,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        if (fullscreen && card.type == CardType.FINALE) {
            ConfettiOverlay(
                colors = theme.gradient + theme.accentColor,
                restartKey = card.id to index,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Tap zones: left 35% back, rest forward — same as the web viewer.
        Row(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.35f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onIndexChange((index - 1).coerceAtLeast(0)) },
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.65f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onIndexChange((index + 1).coerceAtMost(surprise.cards.lastIndex)) },
            )
        }

        // Real primary button ABOVE the tap zones — inside the card it
        // would never receive the click (tap zones cover the screen).
        if (fullscreen &&
            (card.type == CardType.COVER || card.type == CardType.FINALE)
        ) {
            Button(
                onClick = {
                    if (card.type == CardType.COVER) {
                        onIndexChange(
                            (index + 1).coerceAtMost(surprise.cards.lastIndex),
                        )
                    } else {
                        onIndexChange(0)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 56.dp),
            ) {
                Text(
                    if (card.type == CardType.COVER) "Öffnen" else "Nochmal ansehen",
                    fontSize = 17.sp,
                )
            }
        }

        if (fullscreen && card.type == CardType.VOICE && card.audioUri != null) {
            Button(
                onClick = {
                    if (voicePlaying) {
                        voicePlayer.stop()
                        voicePlaying = false
                    } else {
                        voicePlaying = true
                        voicePlayer.play(Audio.file(context, card.audioUri)) {
                            voicePlaying = false
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 56.dp),
            ) {
                Text(
                    if (voicePlaying) "⏸ Pause" else "▶ Sprachnachricht anhören",
                    fontSize = 17.sp,
                )
            }
        }

        // Card counter chip, bottom right.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 20.dp)
                .clip(RoundedCornerShape(50))
                .background(theme.textColor.copy(alpha = 0.16f))
                .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
            Text(
                "${index + 1} / ${surprise.cards.size}",
                color = theme.textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        if (onClose != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 20.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.textColor.copy(alpha = 0.16f))
                    .clickable { onClose() }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text("✕ Schließen", color = theme.textColor, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun PreviewScreen(surprise: Surprise, onClose: () -> Unit) {
    var index by remember(surprise.id) { mutableIntStateOf(0) }
    StoryPreview(
        surprise = surprise,
        index = index.coerceIn(0, surprise.cards.lastIndex.coerceAtLeast(0)),
        onIndexChange = { index = it },
        modifier = Modifier.fillMaxSize(),
        fullscreen = true,
        onClose = onClose,
    )
}

@Composable
private fun StoryCardContent(
    card: StoryCard,
    theme: SurpriseTheme,
    showActionPill: Boolean,
    modifier: Modifier = Modifier,
) {
    val headline: @Composable () -> Unit = {
        if (card.headline.isNotBlank()) {
            Text(
                card.headline,
                color = theme.textColor,
                fontFamily = theme.fontFamily,
                fontSize = 34.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
    val body: @Composable () -> Unit = {
        if (card.bodyText.isNotBlank()) {
            Text(
                card.bodyText,
                color = theme.mutedColor,
                fontFamily = theme.fontFamily,
                fontSize = 17.sp,
                lineHeight = 24.sp,
            )
        }
    }
    val context = LocalContext.current
    val bitmap = remember(card.imageUri) {
        card.imageUri?.let { Images.loadBitmap(context, it) }
    }
    val imagePlaceholder: @Composable (Modifier) -> Unit = { imageModifier ->
        Box(
            modifier = imageModifier
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF312E81), Color(0xFFBE185D), Color(0xFFF97316)),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🌅", fontSize = 64.sp)
                    Text(
                        "Bild auswählen",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }

    when (card.type) {
        CardType.COVER, CardType.FINALE -> Column(
            modifier = modifier,
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(if (card.type == CardType.COVER) "🎁" else "✨", fontSize = 56.sp)
            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        card.headline,
                        color = theme.textColor,
                        fontFamily = theme.fontFamily,
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    if (card.bodyText.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            card.bodyText,
                            color = theme.mutedColor,
                            fontFamily = theme.fontFamily,
                            fontSize = 17.sp,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            if (showActionPill) {
                val label = if (card.type == CardType.COVER) {
                    "Öffnen"
                } else {
                    "Nochmal ansehen"
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(theme.accentColor)
                        .padding(horizontal = 32.dp, vertical = 14.dp),
                ) {
                    Text(label, color = theme.onAccentColor, fontWeight = FontWeight.SemiBold)
                }
            } else {
                // Keeps the layout stable; the real button is an overlay.
                Spacer(Modifier.height(52.dp))
            }
        }

        CardType.IMAGE -> Column(modifier = modifier.padding(vertical = 16.dp)) {
            imagePlaceholder(Modifier.fillMaxSize())
        }

        CardType.TEXT_IMAGE -> Column(
            modifier = modifier.padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            imagePlaceholder(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            headline()
            body()
        }

        CardType.VOICE -> Column(
            modifier = modifier,
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🎙️", fontSize = 56.sp)
            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        card.headline,
                        color = theme.textColor,
                        fontFamily = theme.fontFamily,
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    if (card.bodyText.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            card.bodyText,
                            color = theme.mutedColor,
                            fontFamily = theme.fontFamily,
                            fontSize = 17.sp,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            if (card.audioUri == null) {
                Text(
                    "Noch keine Aufnahme – im Editor aufnehmen.",
                    color = theme.mutedColor,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
            } else if (showActionPill) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(theme.accentColor)
                        .padding(horizontal = 32.dp, vertical = 14.dp),
                ) {
                    Text(
                        "▶ Anhören",
                        color = theme.onAccentColor,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            } else {
                Spacer(Modifier.height(52.dp))
            }
        }

        CardType.TEXT -> Column(
            modifier = modifier,
            verticalArrangement = Arrangement.Center,
        ) {
            headline()
            Spacer(Modifier.height(14.dp))
            body()
        }
    }
}
