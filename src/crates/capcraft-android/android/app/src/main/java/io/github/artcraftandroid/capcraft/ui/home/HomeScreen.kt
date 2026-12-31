package io.github.artcraftandroid.capcraft.ui.home

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.artcraftandroid.capcraft.core.ProjectSummary
import io.github.artcraftandroid.capcraft.core.createProject
import io.github.artcraftandroid.capcraft.core.deleteProject
import io.github.artcraftandroid.capcraft.core.listTrash
import io.github.artcraftandroid.capcraft.core.restoreProject
import io.github.artcraftandroid.capcraft.core.trashProject
import io.github.artcraftandroid.capcraft.core.duplicateProject
import io.github.artcraftandroid.capcraft.core.listProjects
import io.github.artcraftandroid.capcraft.core.renameProject
import io.github.artcraftandroid.capcraft.engine.Threads
import io.github.artcraftandroid.capcraft.engine.clock
import io.github.artcraftandroid.capcraft.engine.userMessage
import io.github.artcraftandroid.capcraft.ui.Glyph
import io.github.artcraftandroid.capcraft.ui.LucideIcons
import io.github.artcraftandroid.capcraft.ui.MaterialIcons
import io.github.artcraftandroid.capcraft.ui.Palette
import io.github.artcraftandroid.capcraft.ui.Type
import io.github.artcraftandroid.capcraft.ui.common.Toast
import io.github.artcraftandroid.capcraft.ui.common.glass
import io.github.artcraftandroid.capcraft.ui.common.glassSpring
import io.github.artcraftandroid.capcraft.ui.common.pressClickable
import io.github.artcraftandroid.capcraft.ui.common.pressScale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The home screens' colours: light, as the reference's are, or dark while the phone is in dark mode.
 * The editor is dark either way.
 */
private class HomeColors(
    val dark: Boolean,
    val Background: Color,
    val Ink: Color,
    /** A glyph on an [Ink] square. */
    val OnInk: Color,
    val Muted: Color,
    val Hairline: Color,
    val Tile: Color,
    /** The create cards over the picture. */
    val Card: Color,
    /** Sheets and dialogs over the tabs. */
    val Sheet: Color,
    /** Text fields and Cancel buttons. */
    val Field: Color,
    /** The handle at the top of a sheet. */
    val Grabber: Color,
    /** Tick rings, the clear button and small rules. */
    val Ring: Color,
    /** The card at the end of the recent strip. */
    val More: Color,
    /** The tools pages' wash, top to bottom, and their round buttons. */
    val Wash: List<Color>,
    val Round: Color,
)

private val LightHome = HomeColors(
    dark = false,
    Background = Color(0xFFF2F2F7),
    Ink = Color(0xFF000000),
    OnInk = Color.White,
    Muted = Color(0xFF8E8E93),
    Hairline = Color(0xFFD8D8DE),
    Tile = Color.White,
    Card = Color(0xD9FFFFFF),
    Sheet = Color(0xFFF2F2F7),
    Field = Color(0xFFE3E3E8),
    Grabber = Color(0xFFC7C7CC),
    Ring = Color(0xFFC7C7CC),
    More = Palette.Accent,
    Wash = listOf(Color(0xFFDCEBFF), Color(0xFFF2F2F7)),
    Round = Color(0xFFE9E9EE),
)

/** The same pages in the editor's blacks and greys. */
private val DarkHome = HomeColors(
    dark = true,
    Background = Palette.Black,
    Ink = Palette.Text,
    OnInk = Palette.Black,
    Muted = Color(0xFF9A9BA1),
    Hairline = Palette.Divider,
    Tile = Palette.Card,
    Card = Color(0xD91C1C1E),
    Sheet = Palette.Panel,
    Field = Palette.CardPressed,
    Grabber = Palette.DockBack,
    Ring = Color(0xFF5C5C60),
    More = Palette.CardPressed,
    Wash = listOf(Color(0xFF10233A), Color(0xFF000000)),
    Round = Color(0xFF2C2C2E),
)

private val Home: HomeColors
    @Composable @ReadOnlyComposable get() = if (isSystemInDarkTheme()) DarkHome else LightHome

@Composable
@ReadOnlyComposable
private fun ink(size: Float, weight: FontWeight = FontWeight.Normal, color: Color = Home.Ink) =
    TextStyle(color = color, fontSize = size.sp, fontWeight = weight)

/** A new project's title: the date and a count for the day, as phone editors name new drafts ("1016-02"). */
private fun newProjectName(existing: List<ProjectSummary>): String {
    val day = SimpleDateFormat("MMdd", Locale.US).format(Date())
    val used = existing.mapNotNull { Regex("^$day-(\\d+)$").find(it.name)?.groupValues?.get(1)?.toIntOrNull() }
    return "%s-%02d".format(Locale.US, day, (used.maxOrNull() ?: 0) + 1)
}

/** A home shortcut: the tool that opens on the media picked for it. */
private class Shortcut(val id: String, val label: String, val icon: ImageVector, val videoOnly: Boolean = true)

/**
 * The home tools, in the order the reference lists the ones that work on the phone alone. Shoot and
 * record hands over to the phone's camera; Audio tools opens a list of its own.
 */
private val SHORTCUTS = listOf(
    Shortcut("autocut", "AutoCut", LucideIcons.Clapperboard, videoOnly = false),
    Shortcut("retouch", "Retouch", LucideIcons.Smile, videoOnly = false),
    Shortcut("phototools", "Alat foto", LucideIcons.Image, videoOnly = false),
    Shortcut("camera", "Rekam video", LucideIcons.Camera),
    Shortcut("enhance", "Perbagus otomatis", LucideIcons.WandSparkles, videoOnly = false),
    Shortcut("cover", "Pembuat sampul", LucideIcons.ImagePlay),
    Shortcut("captions", "Subtitle otomatis", LucideIcons.Captions),
    Shortcut("removebg", "Hapus latar", LucideIcons.UserRoundX, videoOnly = false),
    Shortcut("speed", "Atur kecepatan", LucideIcons.Gauge),
    Shortcut("audiotools", "Alat audio", LucideIcons.AudioLines),
)

/** Photo tools' list: each a tool, with what it does in a line. */
private val PHOTO_TOOLS = listOf(
    Triple("collage", "Kolase", "Susun dua sampai sembilan foto atau video sekaligus."),
    Triple("lighting", "Pencahayaan pintar", "Cerahkan foto gelap dalam sekali ketuk."),
    Triple("framecapture", "Ambil bingkai", "Simpan satu bingkai video sebagai foto."),
)

/** Audio tools' list: each a tool the picked video opens on, with what it does in a line. */
private val AUDIO_TOOLS = listOf(
    Triple("record", "Rekam", "Bicara mengisi video yang sedang diputar."),
    Triple("noise", "Kurangi noise", "Redam desis dan dengung di balik suara."),
    Triple("enhancevoice", "Perjelas suara", "Buat suara lebih jernih dan dekat."),
    Triple("extract", "Ekstrak audio", "Ambil suara video jadi klip tersendiri."),
)

@Composable
fun HomeScreen(
    shared: List<Uri>,
    consumeShared: () -> Unit,
    open: (path: String, incoming: List<Uri>, then: String?) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var projects by remember { mutableStateOf<List<ProjectSummary>?>(null) }
    var refresh by remember { mutableStateOf(0) }
    var menuFor by remember { mutableStateOf<ProjectSummary?>(null) }
    var renaming by remember { mutableStateOf<ProjectSummary?>(null) }
    var deleting by remember { mutableStateOf<ProjectSummary?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var licences by remember { mutableStateOf(false) }
    var about by remember { mutableStateOf(false) }
    /** 0 Edit, 1 Projects, 2 Me. */
    var tab by remember { mutableIntStateOf(0) }
    var searching by remember { mutableStateOf(false) }
    /** Projects ticked in Select; null when not selecting. */
    var managing by remember { mutableStateOf<Set<String>?>(null) }
    var deletingMany by remember { mutableStateOf(false) }
    /** The trash: projects deleted in the last thirty days. */
    var trash by remember { mutableStateOf<List<ProjectSummary>?>(null) }
    var showingTrash by remember { mutableStateOf(false) }
    var trashMenu by remember { mutableStateOf<ProjectSummary?>(null) }
    var purging by remember { mutableStateOf<ProjectSummary?>(null) }

    // the Projects tab, however it is reached, takes the mark of the project just edited off
    LaunchedEffect(tab) { if (tab == 1) JustEdited.path = null }

    // a project opened here is the one the Projects tab shows on coming back
    fun edit(path: String, incoming: List<Uri>, then: String?) {
        JustEdited.path = path
        open(path, incoming, then)
    }

    LaunchedEffect(refresh) {
        projects = withContext(Threads.commands) { runCatching { listProjects() }.getOrDefault(emptyList()) }
        trash = withContext(Threads.commands) { runCatching { listTrash() }.getOrDefault(emptyList()) }
    }

    // Light bars over the light pages, light icons over the picture at the top of Edit and over the
    // dark pages; dark again for the editor.
    val activity = LocalContext.current as? ComponentActivity
    val overPicture = tab == 0 && !licences && !about
    val dark = Home.dark
    DisposableEffect(activity, overPicture, dark) {
        activity?.enableEdgeToEdge(
            statusBarStyle = if (overPicture || dark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            },
            navigationBarStyle = if (dark) {
                SystemBarStyle.dark(android.graphics.Color.BLACK)
            } else {
                SystemBarStyle.light(android.graphics.Color.WHITE, android.graphics.Color.WHITE)
            },
        )
        onDispose {
            activity?.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
                navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
            )
        }
    }

    /** The tool the next picked media is for (a shortcut), or null for a plain new project. */
    var tool by remember { mutableStateOf<String?>(null) }

    fun startProject(uris: List<Uri>, then: String?) {
        if (uris.isEmpty()) return
        scope.launch {
            runCatching {
                withContext(Threads.commands) {
                    val existing = projects ?: runCatching { listProjects() }.getOrDefault(emptyList())
                    createProject(newProjectName(existing), 1080u, 1920u, 30u)
                }
            }.onSuccess { edit(it.path, uris, then) }
                .onFailure { message = it.userMessage }
        }
    }

    // Files shared to the app become a project of their own.
    LaunchedEffect(shared) {
        if (shared.isNotEmpty()) {
            val uris = shared
            consumeShared()
            // shared files open plainly, whatever shortcut was last begun
            startProject(uris, null)
        }
    }

    /** The media picker for a new project; the shortcut belongs to this pick only, a cancelled pick forgets it. */
    fun pick(kinds: io.github.artcraftandroid.capcraft.ui.common.MediaKinds) =
        io.github.artcraftandroid.capcraft.ui.common.MediaPick.open(kinds, multiple = true, onCancel = { tool = null }) { uris ->
            val then = tool
            tool = null
            startProject(uris, then)
        }
    fun newVideo() = pick(io.github.artcraftandroid.capcraft.ui.common.MediaKinds.BOTH)
    fun shortcut(id: String, videoOnly: Boolean) {
        tool = id
        pick(if (videoOnly) io.github.artcraftandroid.capcraft.ui.common.MediaKinds.VIDEO else io.github.artcraftandroid.capcraft.ui.common.MediaKinds.BOTH)
    }

    var audioTools by remember { mutableStateOf(false) }
    var photoTools by remember { mutableStateOf(false) }
    // Shoot and record: the phone's camera records into our cache, and what it records starts a project
    val homeContext = LocalContext.current
    var capture by remember { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.CaptureVideo()) { recorded ->
        val uri = capture
        capture = null
        if (recorded && uri != null) startProject(listOf(uri), null)
    }
    fun shoot() {
        val folder = java.io.File(homeContext.cacheDir, "captures").apply { mkdirs() }
        val file = java.io.File(folder, "capture-${System.currentTimeMillis()}.mp4")
        val uri = androidx.core.content.FileProvider.getUriForFile(homeContext, homeContext.packageName + ".files", file)
        capture = uri
        runCatching { camera.launch(uri) }.onFailure {
            capture = null
            message = "Tidak ada aplikasi kamera untuk merekam"
        }
    }

    androidx.activity.compose.BackHandler(enabled = tab != 0 || managing != null || searching) {
        when {
            managing != null -> managing = null
            searching -> searching = false
            else -> tab = 0
        }
    }

    Box(Modifier.fillMaxSize().background(Home.Background)) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (slideInHorizontally(glassSpring()) { dir * it / 6 } + fadeIn(glassSpring())) togetherWith
                            (slideOutHorizontally(glassSpring()) { -dir * it / 6 } + fadeOut(glassSpring()))
                    },
                    label = "home-tab",
                    modifier = Modifier.fillMaxSize(),
                ) { current ->
                when (current) {
                    0 -> EditTab(
                        projects = projects.orEmpty(),
                        onNewVideo = ::newVideo,
                        onCaptions = {
                            // Edit photo: a photo of the phone's, opened as the editor's picture
                            tool = "photo"
                            io.github.artcraftandroid.capcraft.ui.common.MediaPick.open(
                                io.github.artcraftandroid.capcraft.ui.common.MediaKinds.IMAGE,
                                multiple = false,
                                onCancel = { tool = null },
                                // the picker's second tab, as the reference's photo editor has it
                                onCollage = { uris ->
                                    tool = null
                                    startProject(uris, "collage")
                                },
                            ) { uris ->
                                tool = null
                                startProject(uris, "photo")
                            }
                        },
                        onShortcut = {
                            when (it.id) {
                                "camera" -> shoot()
                                "audiotools" -> audioTools = true
                                "phototools" -> photoTools = true
                                else -> shortcut(it.id, it.videoOnly)
                            }
                        },
                        onOpen = { edit(it.path, emptyList(), null) },
                        onAllProjects = { tab = 1 },
                        onSearch = { tab = 1; searching = true },
                    )
                    1 -> ProjectsTab(
                        projects = projects,
                        searching = searching,
                        onSearching = { searching = it },
                        managing = managing,
                        onManaging = { managing = it },
                        onOpen = { edit(it.path, emptyList(), null) },
                        onMenu = { menuFor = it },
                        onCreate = ::newVideo,
                        trash = trash,
                        showingTrash = showingTrash,
                        onShowTrash = { showingTrash = it; managing = null },
                        onTrashMenu = { trashMenu = it },
                    )
                    else -> MeTab(onLicences = { licences = true }, onAbout = { about = true }, onCleared = { message = it })
                }
                }
            }
            val picked = managing
            if (picked != null && tab == 1) {
                SelectBar(
                    all = picked.size == projects.orEmpty().size,
                    count = picked.size,
                    onAll = { managing = if (picked.size == projects.orEmpty().size) emptySet() else projects.orEmpty().map { it.path }.toSet() },
                    onDelete = { deletingMany = true },
                )
            } else {
                BottomBar(tab, latest = projects?.firstOrNull { it.path == JustEdited.path }) {
                    tab = it
                    searching = false
                }
            }
        }

        if (audioTools) {
            ToolsSheet("Alat audio", AUDIO_TOOLS, onClose = { audioTools = false }) { id ->
                audioTools = false
                shortcut(id, videoOnly = true)
            }
        }
        if (photoTools) {
            ToolsSheet("Alat foto", PHOTO_TOOLS, onClose = { photoTools = false }) { id ->
                photoTools = false
                val kinds = when (id) {
                    "collage" -> io.github.artcraftandroid.capcraft.ui.common.MediaKinds.BOTH
                    "lighting" -> io.github.artcraftandroid.capcraft.ui.common.MediaKinds.IMAGE
                    else -> io.github.artcraftandroid.capcraft.ui.common.MediaKinds.VIDEO
                }
                io.github.artcraftandroid.capcraft.ui.common.MediaPick.open(kinds, multiple = id == "collage", onCancel = {}) { uris ->
                    startProject(uris.take(9), id)
                }
            }
        }

        if (deletingMany) {
            val picked = managing.orEmpty()
            HomeConfirm(
                text = "Pindah ${picked.size} proyek ke Sampah? Proyek disimpan di sana selama 30 hari.",
                confirm = "Pindah",
                onDismiss = { deletingMany = false },
            ) {
                deletingMany = false
                managing = null
                scope.launch {
                    withContext(Threads.commands) { picked.forEach { runCatching { trashProject(it) } } }
                    message = "Dipindah ke Sampah"
                    refresh++
                }
            }
        }
        menuFor?.let { p ->
            ProjectSheet(
                p,
                onDismiss = { menuFor = null },
                onRename = { menuFor = null; renaming = p },
                onDuplicate = {
                    menuFor = null
                    scope.launch {
                        runCatching { withContext(Threads.commands) { duplicateProject(p.path, p.name) } }
                            .onFailure { message = it.userMessage }
                        refresh++
                    }
                },
                onDelete = { menuFor = null; deleting = p },
                onToggleFavorite = {
                    val now = !isFavorite(p)
                    setFavorite(p, now)
                    message = if (now) "Ditambah ke Favorit" else "Dihapus dari Favorit"
                    refresh++
                },
            )
        }
        renaming?.let { p ->
            RenameSheet(p.name, onDismiss = { renaming = null }) { name ->
                renaming = null
                scope.launch {
                    runCatching { withContext(Threads.commands) { renameProject(p.path, name) } }
                        .onFailure { message = it.userMessage }
                    refresh++
                }
            }
        }
        deleting?.let { p ->
            HomeConfirm(
                text = "Pindah proyek ini ke Sampah? Proyek disimpan di sana selama 30 hari.",
                confirm = "Pindah",
                onDismiss = { deleting = null },
            ) {
                deleting = null
                scope.launch {
                    runCatching { withContext(Threads.commands) { trashProject(p.path) } }
                        .onSuccess { message = "Dipindah ke Sampah" }
                        .onFailure { message = it.userMessage }
                    refresh++
                }
            }
        }
        trashMenu?.let { p ->
            TrashSheet(
                p,
                onDismiss = { trashMenu = null },
                onRestore = {
                    trashMenu = null
                    scope.launch {
                        runCatching { withContext(Threads.commands) { restoreProject(p.path) } }
                            .onSuccess { message = "Dipulihkan" }
                            .onFailure { message = it.userMessage }
                        refresh++
                    }
                },
                onDelete = { trashMenu = null; purging = p },
            )
        }
        purging?.let { p ->
            HomeConfirm(
                text = "Hapus proyek ini permanen? Tindakan ini tidak bisa dibatalkan.",
                confirm = "Hapus",
                onDismiss = { purging = null },
            ) {
                purging = null
                scope.launch {
                    runCatching { withContext(Threads.commands) { deleteProject(p.path) } }
                        .onFailure { message = it.userMessage }
                    refresh++
                }
            }
        }
        if (about) AboutScreen(onBack = { about = false })
        if (licences) LicencesScreen(onBack = { licences = false })
        Toast(message) { message = null }
    }
}

// ── Edit ──

@Composable
private fun EditTab(
    projects: List<ProjectSummary>,
    onNewVideo: () -> Unit,
    onCaptions: () -> Unit,
    onShortcut: (Shortcut) -> Unit,
    onOpen: (ProjectSummary) -> Unit,
    onAllProjects: () -> Unit,
    onSearch: () -> Unit,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth()) {
            HeroArt(Modifier.matchParentSize())
            Column(Modifier.fillMaxWidth().statusBarsPadding()) {
                Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("NazzCut", style = ink(34f, FontWeight.Bold, Color.White), modifier = Modifier.weight(1f))
                    Box(
                        Modifier.size(40.dp).glass(RoundedCornerShape(percent = 50), tint = Color(0x33FFFFFF), border = Color(0x40FFFFFF), elevation = 0.dp)
                            .clickable(onClick = onSearch),
                        contentAlignment = Alignment.Center,
                    ) {
                        Glyph(LucideIcons.Search, Color.White, size = 20.dp, description = "Cari proyek")
                    }
                }
                Spacer(Modifier.height(150.dp))
                Column(Modifier.padding(horizontal = 16.dp).clickable(onClick = onNewVideo)) {
                    Text("Siap kapan pun kamu mau", style = ink(14f, color = Color.White.copy(alpha = 0.92f)))
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Buat video berikutnya", style = ink(28f, FontWeight.Bold, Color.White))
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.size(22.dp).clip(RoundedCornerShape(percent = 50)).background(Color.White.copy(alpha = 0.28f)), contentAlignment = Alignment.Center) {
                            Glyph(LucideIcons.ChevronRight, Color.White, size = 14.dp)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth().height(116.dp).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CreateCard("Proyek Baru", Modifier.weight(1.7f), onNewVideo, primary = true) {
                        Glyph(LucideIcons.Plus, Color.White, size = 20.dp)
                    }
                    CreateCard("Edit foto", Modifier.weight(1f), onCaptions) {
                        Glyph(LucideIcons.Image, Home.Ink, size = 18.dp)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        if (projects.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Terakhir diedit", style = ink(20f, FontWeight.Bold), modifier = Modifier.weight(1f))
                Text(
                    "Lihat semua",
                    style = ink(15f, color = Palette.Accent),
                    modifier = Modifier.clickable(onClick = onAllProjects).padding(4.dp),
                )
            }
            // the recent projects scroll under a narrow card pinned at the right that opens them all
            Box(Modifier.fillMaxWidth()) {
                LazyRow(
                    contentPadding = PaddingValues(start = 16.dp, end = 70.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(projects.take(12), key = { it.path }) { p -> StripTile(p) { onOpen(p) } }
                }
                Box(
                    Modifier.align(Alignment.CenterEnd).padding(end = 16.dp).size(46.dp, 70.dp)
                        .clip(RoundedCornerShape(16.dp)).background(Home.Tile)
                        .border(0.5.dp, Home.Hairline, RoundedCornerShape(16.dp))
                        .clickable(onClick = onAllProjects),
                    contentAlignment = Alignment.Center,
                ) { Glyph(LucideIcons.ChevronRight, Home.Ink, size = 24.dp, description = "Semua proyek") }
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text("Alat cepat", style = ink(20f, FontWeight.Bold), modifier = Modifier.padding(start = 16.dp, bottom = 10.dp))
        Column(
            Modifier.padding(horizontal = 16.dp)
                .glass(RoundedCornerShape(24.dp), tint = Home.Tile, border = if (Home.dark) Palette.GlassBorder else Color(0x14000000), elevation = 8.dp)
                .padding(horizontal = 8.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SHORTCUTS.chunked(4).forEach { line ->
                Row(Modifier.fillMaxWidth()) {
                    line.forEach { s ->
                        Column(
                            Modifier.weight(1f).height(68.dp)
                                .pressClickable(pressedScale = 0.93f) { onShortcut(s) }
                                .padding(horizontal = 2.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Glyph(s.icon, Home.Ink, size = 24.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                s.label,
                                style = ink(12f, FontWeight.Medium),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                    repeat(4 - line.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

/**
 * Audio tools: a frosted page over Home, its tools listed at the foot with a line each, and a round
 * button to close it, as the reference shows its own.
 */
@Composable
private fun ToolsSheet(title: String, tools: List<Triple<String, String, String>>, onClose: () -> Unit, onTool: (String) -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onClose)
    Box(
        Modifier.fillMaxSize()
            .background(Home.Background)
            .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {},
    ) {
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 24.dp)) {
            Text(title, style = ink(28f, FontWeight.Bold))
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier.fillMaxWidth()
                    .glass(RoundedCornerShape(24.dp), tint = Home.Tile, border = if (Home.dark) Palette.GlassBorder else Color(0x14000000), elevation = 8.dp),
            ) {
            tools.forEachIndexed { index, (id, name, line) ->
                if (index > 0) Box(Modifier.fillMaxWidth().padding(start = 60.dp).height(0.5.dp).background(Home.Hairline))
                Row(
                    Modifier.fillMaxWidth().pressClickable(pressedScale = 0.98f) { onTool(id) }.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(28.dp), contentAlignment = Alignment.CenterStart) {
                        Glyph(
                            when (id) {
                                "record" -> LucideIcons.Mic
                                "noise" -> LucideIcons.AudioWaveform
                                "enhancevoice" -> LucideIcons.MicVocal
                                "collage" -> LucideIcons.LayoutTemplate
                                "lighting" -> LucideIcons.Lightbulb
                                "framecapture" -> LucideIcons.ImagePlay
                                else -> LucideIcons.AudioLines
                            },
                            Home.Ink,
                            size = 22.dp,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(name, style = ink(16f, FontWeight.Medium))
                        Text(line, style = ink(13f, color = Home.Muted))
                    }
                    Glyph(LucideIcons.ChevronRight, Home.Muted, size = 18.dp)
                }
            }
            }
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.size(52.dp).glass(RoundedCornerShape(percent = 50), tint = Home.Tile, border = if (Home.dark) Palette.GlassBorder else Color(0x14000000))
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) { Glyph(LucideIcons.X, Home.Ink, size = 20.dp, description = "Tutup") }
        }
    }
}

/**
 * The picture at the top of Edit, our own: a cyan-to-violet wash with a few tilted frames, as of
 * clips on a timeline, fading to the page's colour at the bottom.
 */
@Composable
private fun HeroArt(modifier: Modifier) {
    val page = Home.Background
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(Palette.Accent)
        drawCircle(Brush.radialGradient(listOf(Color(0x66FFFFFF), Color.Transparent), Offset(w * 0.85f, h * 0.12f), w * 0.5f), w * 0.5f, Offset(w * 0.85f, h * 0.12f))
        drawCircle(Brush.radialGradient(listOf(Color(0x33FFFFFF), Color.Transparent), Offset(w * 0.1f, h * 0.45f), w * 0.45f), w * 0.45f, Offset(w * 0.1f, h * 0.45f))
        // a strip of frames running up the picture
        rotate(-14f, Offset(w * 0.6f, h * 0.3f)) {
            val fw = w * 0.2f
            val fh = fw * 0.62f
            for (row in 0 until 2) {
                for (i in -1 until 6) {
                    val x = i * (fw + w * 0.025f) + row * fw * 0.5f
                    val y = h * 0.16f + row * (fh + w * 0.03f)
                    drawRoundRect(Color.White.copy(alpha = if ((i + row) % 3 == 0) 0.34f else 0.16f), Offset(x, y), Size(fw, fh), CornerRadius(fw * 0.08f))
                }
            }
        }
        // the page coming up under the cards
        drawRect(Brush.verticalGradient(listOf(page.copy(alpha = 0f), page), startY = h * 0.68f, endY = h))
    }
}

/** A create card over the picture: a dark rounded square with the glyph, the label under it. */
@Composable
private fun CreateCard(label: String, modifier: Modifier, onClick: () -> Unit, primary: Boolean = false, glyph: @Composable () -> Unit) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Column(
        modifier.fillMaxSize()
            .pressScale(interaction)
            .glass(
                RoundedCornerShape(24.dp),
                tint = if (primary) Palette.Accent else Home.Card,
                border = if (primary) Color(0x40FFFFFF) else Color(0x33FFFFFF),
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(percent = 50))
                .background(if (primary) Color.White.copy(alpha = 0.24f) else Home.Field),
            contentAlignment = Alignment.Center,
        ) { glyph() }
        Spacer(Modifier.height(10.dp))
        Text(label, style = ink(16f, FontWeight.SemiBold, if (primary) Color.White else Home.Ink), maxLines = 1)
    }
}

/** A recent project in the strip: its cover, its name over the bottom. */
@Composable
private fun StripTile(p: ProjectSummary, onClick: () -> Unit) {
    val cover = rememberCover(p)
    Box(Modifier.size(76.dp).clip(RoundedCornerShape(16.dp)).background(Home.Tile).clickable(onClick = onClick)) {
        cover?.let { Image(it.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
        Box(Modifier.fillMaxWidth().height(28.dp).align(Alignment.BottomCenter).background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99000000)))))
        Row(Modifier.align(Alignment.BottomStart).padding(horizontal = 5.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Glyph(if (isPhoto(p)) LucideIcons.Image else LucideIcons.Scissors, Color.White, size = 10.dp)
            Spacer(Modifier.width(3.dp))
            Text(p.name.ifBlank { "Tanpa judul" }, style = ink(10.5f, FontWeight.Medium, Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun rememberCover(p: ProjectSummary): android.graphics.Bitmap? {
    val cover by produceState<android.graphics.Bitmap?>(null, p.cover, p.modifiedMs) {
        value = p.cover?.let { path ->
            withContext(Threads.thumbnails) {
                runCatching { BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = 2 }) }.getOrNull()
            }
        }
    }
    return cover
}

// ── Projects ──

@Composable
private fun ProjectsTab(
    projects: List<ProjectSummary>?,
    searching: Boolean,
    onSearching: (Boolean) -> Unit,
    managing: Set<String>?,
    onManaging: (Set<String>?) -> Unit,
    onOpen: (ProjectSummary) -> Unit,
    onMenu: (ProjectSummary) -> Unit,
    onCreate: () -> Unit,
    trash: List<ProjectSummary>?,
    showingTrash: Boolean,
    onShowTrash: (Boolean) -> Unit,
    onTrashMenu: (ProjectSummary) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    // Semua, Video, Foto, Favorit
    var kind by remember { mutableIntStateOf(0) }
    // 0 terbaru, 1 nama, 2 ukuran, 3 durasi
    var sort by remember { mutableIntStateOf(0) }
    val shown = projects?.let { list ->
        val filtered = when (kind) {
            1 -> list.filter { !isPhoto(it) }
            2 -> list.filter { isPhoto(it) }
            3 -> list.filter { isFavorite(it) }
            else -> list
        }
        val sorted = when (sort) {
            1 -> filtered.sortedBy { it.name.lowercase() }
            2 -> filtered.sortedByDescending { it.sizeBytes }
            3 -> filtered.sortedByDescending { it.durationUs }
            else -> filtered.sortedByDescending { it.modifiedMs }
        }
        if (searching && query.isNotBlank()) sorted.filter { it.name.contains(query.trim(), ignoreCase = true) } else sorted
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(60.dp).padding(start = 16.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (searching) {
                    val focus = remember { FocusRequester() }
                    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
                    Row(
                        Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(percent = 50)).background(Home.Field).padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Glyph(LucideIcons.Search, Home.Muted, size = 18.dp)
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) Text("Cari proyek", style = ink(15f, color = Home.Muted))
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = ink(15f),
                                cursorBrush = SolidColor(Palette.Accent),
                                modifier = Modifier.fillMaxWidth().focusRequester(focus),
                            )
                        }
                    }
                    Text(
                        "Batal",
                        style = ink(15f),
                        modifier = Modifier.clickable { query = ""; onSearching(false) }.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                } else {
                    Text("Proyek", style = ink(34f, FontWeight.Bold), modifier = Modifier.weight(1f))
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(22.dp)).clickable { onSearching(true) }, contentAlignment = Alignment.Center) {
                        Glyph(LucideIcons.Search, Home.Ink, size = 24.dp, description = "Cari proyek")
                    }
                }
            }
            // Lokal / Sampah as an iOS segmented control
            BoxWithConstraints(
                Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth()
                    .clip(RoundedCornerShape(percent = 50)).background(Home.Field).padding(3.dp),
            ) {
                val slot = maxWidth / 2
                val position by animateFloatAsState(if (showingTrash) 1f else 0f, glassSpring(), label = "segmented")
                Box(
                    Modifier.offset(x = slot * position).width(slot).height(36.dp)
                        .clip(RoundedCornerShape(percent = 50)).background(Palette.Accent),
                )
                Row(Modifier.fillMaxWidth()) {
                    listOf("Lokal" to false, "Sampah" to true).forEach { (label, isTrash) ->
                        val on = showingTrash == isTrash
                        val inkColor by animateColorAsState(if (on) Color.White else Home.Muted, glassSpring(), label = "segmented-ink")
                        Box(
                            Modifier.weight(1f).height(36.dp)
                                .pressClickable(pressedScale = 0.97f) { onShowTrash(isTrash) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(label, style = ink(14f, FontWeight.SemiBold, inkColor))
                        }
                    }
                }
            }
            if (showingTrash) {
                Text(
                    "Proyek di sini dihapus permanen setelah 30 hari.",
                    style = ink(13f, color = Home.Muted),
                    modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 4.dp),
                )
                val bin = trash
                when {
                    bin == null -> Unit
                    bin.isEmpty() -> Box(Modifier.fillMaxWidth().padding(top = 96.dp), contentAlignment = Alignment.Center) {
                        Text("Sampah kosong", style = ink(14f, color = Home.Muted))
                    }
                    else -> LazyColumn(Modifier.fillMaxSize()) {
                        items(bin, key = { it.path }) { p -> ProjectRow(p, ticked = null, onOpen = { onTrashMenu(p) }, onMenu = { onTrashMenu(p) }, modifier = Modifier.animateItem()) }
                    }
                }
                return@Column
            }
            if (!projects.isNullOrEmpty()) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Semua", "Video", "Foto", "Favorit").forEachIndexed { i, name ->
                        val fill by animateColorAsState(if (i == kind) Palette.Accent else Home.Field, glassSpring(), label = "chip-fill")
                        val inkColor by animateColorAsState(if (i == kind) Color.White else Home.Ink, glassSpring(), label = "chip-ink")
                        Box(
                            Modifier.height(34.dp).clip(RoundedCornerShape(percent = 50))
                                .background(fill)
                                .pressClickable { kind = i }.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(name, style = ink(14f, FontWeight.SemiBold, inkColor))
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Urut:", style = ink(13f, color = Home.Muted))
                    listOf("Terbaru", "Nama", "Ukuran", "Durasi").forEachIndexed { i, name ->
                        val inkColor by animateColorAsState(if (i == sort) Palette.Accent else Home.Muted, glassSpring(), label = "sort-ink")
                        Text(
                            name,
                            style = ink(13f, if (i == sort) FontWeight.SemiBold else FontWeight.Normal, inkColor),
                            modifier = Modifier.pressClickable { sort = i }.padding(vertical = 4.dp),
                        )
                    }
                }
                val count = shown?.size ?: projects.size
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("$count proyek", style = ink(16f, FontWeight.SemiBold), modifier = Modifier.weight(1f))
                    Text(
                        if (managing == null) "Pilih" else "Selesai",
                        style = ink(15f, color = Palette.Accent),
                        modifier = Modifier.clickable { onManaging(if (managing == null) emptySet() else null) }.padding(8.dp),
                    )
                }
            }
            when {
                shown == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Palette.Accent, modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
                }
                shown.isEmpty() -> Box(Modifier.fillMaxWidth().padding(top = 96.dp), contentAlignment = Alignment.Center) {
                    Text(if (searching && query.isNotBlank()) "Proyek tidak ditemukan" else if (kind == 3) "Belum ada proyek favorit" else "Belum ada proyek", style = ink(14f, color = Home.Muted))
                }
                else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp)) {
                    items(shown, key = { it.path }) { p ->
                        ProjectRow(
                            modifier = Modifier.animateItem(),
                            p,
                            ticked = managing?.contains(p.path),
                            onOpen = {
                                val m = managing
                                if (m != null) onManaging(if (p.path in m) m - p.path else m + p.path) else onOpen(p)
                            },
                            onMenu = { onMenu(p) },
                        )
                    }
                }
            }
        }
        if (managing == null && !showingTrash) {
            Row(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 14.dp)
                    .height(48.dp)
                    .glass(RoundedCornerShape(percent = 50), tint = Palette.Accent, border = Color(0x40FFFFFF))
                    .clickable(onClick = onCreate)
                    .padding(start = 14.dp, end = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Glyph(LucideIcons.Plus, Color.White, size = 20.dp)
                Spacer(Modifier.width(8.dp))
                Text("Proyek Baru", style = ink(16f, FontWeight.SemiBold, Color.White))
            }
        }
    }
}

/** Whether [p] was made as a photo (Edit photo, Smart lighting, a collage of photos). */
private fun isPhoto(p: ProjectSummary) = java.io.File(p.path, io.github.artcraftandroid.capcraft.ui.editor.PHOTO_MARK).exists()

/** A favourite project carries a marker file in its folder, as a photo project carries its own. */
private const val FAVORITE_MARK = "favorite.txt"

private fun isFavorite(p: ProjectSummary) = java.io.File(p.path, FAVORITE_MARK).exists()

private fun setFavorite(p: ProjectSummary, on: Boolean) {
    val mark = java.io.File(p.path, FAVORITE_MARK)
    if (on) runCatching { mark.writeText("1") } else runCatching { mark.delete() }
}

@Composable
private fun ProjectRow(p: ProjectSummary, ticked: Boolean?, onOpen: () -> Unit, onMenu: () -> Unit, modifier: Modifier = Modifier) {
    val cover = rememberCover(p)
    val tickFill by animateColorAsState(if (ticked == true) Palette.Accent else Color.Transparent, glassSpring(), label = "tick")
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp)
            .glass(RoundedCornerShape(20.dp), tint = Home.Tile, border = if (Home.dark) Palette.GlassBorder else Color(0x0F000000), elevation = 4.dp)
            .pressClickable(pressedScale = 0.98f, onClick = onOpen).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(70.dp).clip(RoundedCornerShape(14.dp)).background(Home.Field), contentAlignment = Alignment.Center) {
            if (cover != null) {
                Image(cover.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Glyph(LucideIcons.Film, Home.Muted, size = 24.dp)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(p.name.ifBlank { "Tanpa judul" }, style = ink(16f, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(stamp(p.modifiedMs), style = ink(13f, color = Home.Muted))
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                // a photo project shows a picture and its size alone, as the reference lists them
                val photo = isPhoto(p)
                Glyph(if (photo) LucideIcons.Image else LucideIcons.Scissors, Home.Muted, size = 12.dp)
                Spacer(Modifier.width(4.dp))
                Text(size(p.sizeBytes), style = ink(13f, color = Home.Muted))
                if (!photo) {
                    Box(Modifier.padding(horizontal = 6.dp).size(1.dp, 10.dp).background(Home.Ring))
                    Text(clock(p.durationUs), style = ink(13f, color = Home.Muted))
                }
            }
        }
        if (isFavorite(p)) {
            Glyph(LucideIcons.Star, Home.Ink, size = 17.dp, description = "Favorit")
            Spacer(Modifier.width(2.dp))
        }
        if (ticked == null) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)).pressClickable(onClick = onMenu), contentAlignment = Alignment.Center) {
                Glyph(LucideIcons.Ellipsis, Home.Muted, size = 20.dp, description = "Lainnya")
            }
        } else {
            Box(
                Modifier.size(24.dp).clip(RoundedCornerShape(12.dp))
                    .background(tickFill)
                    .then(if (ticked) Modifier else Modifier.border(1.5.dp, Home.Ring, RoundedCornerShape(12.dp))),
                contentAlignment = Alignment.Center,
            ) {
                if (ticked) Glyph(LucideIcons.Check, Color.White, size = 16.dp)
            }
            Spacer(Modifier.width(8.dp))
        }
    }
}

/** When a project was last changed, in the phone's own order of day, month and year. */
private fun stamp(ms: Long): String {
    val pattern = android.text.format.DateFormat.getBestDateTimePattern(Locale.getDefault(), "MMddyyyyHHmm").replace(", ", " ")
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(ms))
}

private fun size(bytes: Long): String = when {
    bytes >= 1L shl 30 -> "%.0fGB".format(bytes / (1L shl 30).toDouble())
    bytes >= 1L shl 20 -> "%.0fMB".format(bytes / (1L shl 20).toDouble())
    else -> "%.0fKB".format(bytes / 1024.0)
}

/** In Select, in place of the tab bar: all or none, and delete the ticked. */
@Composable
private fun SelectBar(all: Boolean, count: Int, onAll: () -> Unit, onDelete: () -> Unit) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
            Modifier.fillMaxWidth()
                .glass(RoundedCornerShape(percent = 50), tint = if (Home.dark) Palette.Glass else Color(0xE6FFFFFF), border = if (Home.dark) Palette.GlassBorder else Color(0x14000000))
                .height(56.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(if (all) "Batal pilih semua" else "Pilih semua", style = ink(15f), modifier = Modifier.clickable(onClick = onAll).padding(8.dp))
            Spacer(Modifier.weight(1f))
            Text(
                "Hapus ($count)",
                style = ink(15f, FontWeight.SemiBold, if (count == 0) Home.Muted else Palette.Danger),
                modifier = Modifier.clickable(enabled = count > 0, onClick = onDelete).padding(8.dp),
            )
        }
    }
}

/** The project last opened in the editor this run, until the Projects tab is opened. */
private object JustEdited {
    var path by mutableStateOf<String?>(null)
}

/**
 * The tabs along the bottom. Projects shows the cover of the project just edited until it is opened,
 * and a filled folder while it is the one open, and Edit solid scissors while open, as the
 * reference's bar does.
 */
@Composable
private fun BottomBar(tab: Int, latest: ProjectSummary?, onTab: (Int) -> Unit) {
    val cover = latest?.let { rememberCover(it) }
    val tabs = listOf(
        Triple("Edit", LucideIcons.Scissors, 0),
        Triple("Proyek", LucideIcons.Folder, 1),
        Triple("Saya", LucideIcons.UserRound, 2),
    )
    // one solid blue pill slides to the open tab, stretching a little while it travels
    val position by animateFloatAsState(
        targetValue = tab.toFloat(),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "tab-pill",
    )
    val stretch = 1f + 0.22f * minOf(kotlin.math.abs(tab - position), 1f)
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp)) {
        BoxWithConstraints(
            Modifier.fillMaxWidth()
                .glass(
                    RoundedCornerShape(percent = 50),
                    tint = if (Home.dark) Palette.Glass else Color(0xE6FFFFFF),
                    border = if (Home.dark) Palette.GlassBorder else Color(0x14000000),
                )
                .height(64.dp).padding(5.dp),
        ) {
            val slot = maxWidth / tabs.size
            Box(
                Modifier.offset(x = slot * position).width(slot).fillMaxHeight()
                    .graphicsLayer { scaleX = stretch }
                    .clip(RoundedCornerShape(percent = 50)).background(Palette.Accent),
            )
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                tabs.forEach { (label, icon, i) ->
                    val on = tab == i
                    val tint by animateColorAsState(
                        targetValue = if (on) Color.White else Home.Muted,
                        label = "tab-tint",
                    )
                    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    Column(
                        Modifier.weight(1f).fillMaxHeight()
                            .pressScale(interaction, 0.94f)
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable(interactionSource = interaction, indication = null) { onTab(i) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        when {
                            i == 1 && on -> Glyph(MaterialIcons.FolderFill, tint, size = 24.dp)
                            i == 0 && on -> Glyph(MaterialIcons.ContentCut, tint, size = 23.dp)
                            i == 1 && cover != null -> Image(
                                cover.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(23.dp).clip(RoundedCornerShape(7.dp)),
                            )
                            else -> Glyph(icon, tint, size = 23.dp)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(label, style = ink(11f, if (on) FontWeight.SemiBold else FontWeight.Medium, tint))
                    }
                }
            }
        }
    }
}

// ── Me ──

/** The app's settings: one tall row a setting, its value or a chevron at the right. */
@Composable
private fun MeTab(onLicences: () -> Unit, onAbout: () -> Unit, onCleared: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val version = remember { appVersion(context) }
    var cache by remember { mutableStateOf<Long?>(null) }
    var clearing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { cache = withContext(Threads.commands) { cacheSize(context) } }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Pengaturan", style = ink(34f, FontWeight.Bold))
        }
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Column(
                Modifier.fillMaxWidth()
                    .glass(RoundedCornerShape(24.dp), tint = Home.Tile, border = if (Home.dark) Palette.GlassBorder else Color(0x0F000000), elevation = 4.dp),
            ) {
                SettingRow("Hapus cache", cache?.let(::size) ?: "") { clearing = true }
                SettingRow("Lisensi", null, onLicences)
                SettingRow("Tentang NazzCut", null, onAbout)
                SettingRow("Versi", version, null)
            }
        }
    }
    if (clearing) {
        HomeConfirm(
            text = "Hapus cache? Pratinjau dan gelombang suara dibuat lagi saat dibutuhkan; proyek tetap aman.",
            confirm = "Hapus",
            onDismiss = { clearing = false },
        ) {
            clearing = false
            scope.launch {
                val freed = withContext(Threads.commands) { clearCaches(context) }
                cache = withContext(Threads.commands) { cacheSize(context) }
                onCleared("Terhapus ${size(freed)}")
            }
        }
    }
}

private fun appVersion(context: android.content.Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""

/** One settings row: the label, then a value or (when it opens something) a chevron. */
@Composable
private fun SettingRow(label: String, value: String?, onClick: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = ink(16f), modifier = Modifier.weight(1f))
            if (!value.isNullOrEmpty()) Text(value, style = ink(15f, color = Home.Muted))
            if (onClick != null && value == null) Glyph(LucideIcons.ChevronRight, Home.Muted, size = 20.dp)
        }
        Box(Modifier.fillMaxWidth().padding(start = 18.dp).height(0.5.dp).background(Home.Hairline))
    }
}

/** A page over the tabs, with a back chevron and a title. */
@Composable
private fun Page(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onBack)
    Column(Modifier.fillMaxSize().background(Home.Background).statusBarsPadding().navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(50.dp), contentAlignment = Alignment.Center) {
            Text(title, style = ink(17f, FontWeight.SemiBold))
            Box(
                Modifier.align(Alignment.CenterStart).padding(start = 12.dp).size(40.dp)
                    .glass(RoundedCornerShape(percent = 50), tint = Home.Tile, border = if (Home.dark) Palette.GlassBorder else Color(0x14000000), elevation = 4.dp)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Glyph(LucideIcons.ChevronLeft, Home.Ink, size = 22.dp, description = "Kembali")
            }
        }
        content()
    }
}

/** Where the app's source lives. */
private const val SOURCE_URL = "https://github.com/artcraft-android/capcraft-android"

/** What CapCraft is, who made the engine under it, and that it is nobody else's app. */
@Composable
private fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember { appVersion(context) }
    Page("Tentang NazzCut", onBack) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            Text("NazzCut", style = ink(26f, FontWeight.Bold))
            Spacer(Modifier.height(6.dp))
            Text("Versi $version", style = ink(13f, color = Home.Muted))
            Spacer(Modifier.height(28.dp))
            Text(
                "A free video editor that keeps your work on your phone. Built on Concat's engine; free " +
                    "software under the GNU Affero General Public License, version 3 or later.",
                style = ink(13f, color = Home.Muted).copy(textAlign = androidx.compose.ui.text.style.TextAlign.Center),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Not affiliated with or endorsed by ByteDance or CapCut.",
                style = ink(13f, color = Home.Muted).copy(textAlign = androidx.compose.ui.text.style.TextAlign.Center),
            )
            Spacer(Modifier.height(28.dp))
            // the source, as the licence asks of every copy handed on
            Text("Kode sumber", style = ink(13f, color = Home.Muted))
            Spacer(Modifier.height(4.dp))
            Text(
                SOURCE_URL.removePrefix("https://"),
                style = ink(14f, FontWeight.SemiBold).copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline),
                modifier = Modifier.clickable {
                    runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(SOURCE_URL))) }
                }.padding(8.dp),
            )
        }
    }
}

/** How much the engine could make again if it were deleted (see [clearCaches]). */
private fun cacheSize(context: android.content.Context): Long {
    fun sizeOf(f: java.io.File): Long = if (f.isDirectory) f.listFiles().orEmpty().sumOf { sizeOf(it) } else f.length()
    val app = context.cacheDir.listFiles().orEmpty().filter { it.name != "exports" }.sumOf { sizeOf(it) }
    val projects = java.io.File(context.filesDir, "projects").listFiles().orEmpty().sumOf { p ->
        java.io.File(p, "cache").listFiles().orEmpty().filterNot(::kept).sumOf(::sizeOf)
    }
    return app + projects
}

/** A file in a project's cache that a clip shows instead of its media (a reversed, enhanced or steadied copy): never cleared. */
private fun kept(f: java.io.File): Boolean = listOf("reverse-", "enhance-", "stabilize-").any { f.name.startsWith(it) } && !f.name.contains(".part.")

/** Deletes what the engine can make again: the app's cache and each project's cache folder. */
private fun clearCaches(context: android.content.Context): Long {
    fun sizeOf(f: java.io.File): Long = if (f.isDirectory) f.listFiles().orEmpty().sumOf { sizeOf(it) } else f.length()
    var freed = 0L
    context.cacheDir.listFiles().orEmpty().filter { it.name != "exports" }.forEach { freed += sizeOf(it); it.deleteRecursively() }
    java.io.File(context.filesDir, "projects").listFiles().orEmpty().forEach { p ->
        java.io.File(p, "cache").listFiles().orEmpty().filterNot(::kept).forEach { freed += sizeOf(it); it.deleteRecursively() }
    }
    return freed
}

/** The licences the app ships with, one after another. */
@Composable
private fun LicencesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val files = listOf(
        "NOTICE.md" to "CapCraft",
        "LICENSE.txt" to "GNU Affero General Public License",
        "THIRD_PARTY_NOTICES.md" to "Pemberitahuan pihak ketiga mesin",
        "LICENSE-lucide.txt" to "Ikon Lucide",
        "LICENSE-material-symbols.txt" to "Material Symbols",
    )
    var open by remember { mutableStateOf<String?>(null) }
    Page(files.firstOrNull { it.first == open }?.second ?: "Licences", onBack = { if (open != null) open = null else onBack() }) {
        val file = open
        if (file == null) {
            files.forEach { (name, title) ->
                SettingRow(title, null) { open = name }
            }
        } else {
            val text = remember(file) {
                runCatching { context.assets.open("licences/$file").bufferedReader().readText() }.getOrDefault("")
            }
            androidx.compose.foundation.text.selection.SelectionContainer {
                Text(
                    text,
                    style = ink(12f).copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                )
            }
        }
    }
}

// ── Sheets and dialogs ──

/** A dimmed backdrop that closes what sits on it when tapped. */
@Composable
private fun Scrim(onDismiss: () -> Unit, alignment: Alignment, content: @Composable () -> Unit) {
    androidx.activity.compose.BackHandler(onBack = onDismiss)
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    val dim by animateFloatAsState(if (shown.targetState) 1f else 0f, glassSpring(), label = "scrim-dim")
    Box(
        Modifier.fillMaxSize().background(Color(0x66000000).copy(alpha = 0.4f * dim)).clickable(
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
        ),
        contentAlignment = alignment,
    ) {
        AnimatedVisibility(
            visibleState = shown,
            enter = if (alignment == Alignment.BottomCenter) {
                slideInVertically(glassSpring()) { it } + fadeIn(glassSpring())
            } else {
                scaleIn(glassSpring(), initialScale = 0.92f) + fadeIn(glassSpring())
            },
            exit = fadeOut(glassSpring()),
        ) {
            Box(Modifier.clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {}) {
                content()
            }
        }
    }
}

/** How long ago a project was changed, briefly. */
private fun ago(ms: Long): String {
    val minutes = (System.currentTimeMillis() - ms) / 60_000
    return when {
        minutes < 1 -> "baru saja"
        minutes < 60 -> "${minutes} mnt lalu"
        minutes < 60 * 24 -> "${minutes / 60} jam lalu"
        minutes < 60 * 24 * 30 -> "${minutes / (60 * 24)} hari lalu"
        else -> stamp(ms).substringBefore(' ')
    }
}

/** A trashed project's menu: put it back, or delete it for good. */
@Composable
private fun TrashSheet(p: ProjectSummary, onDismiss: () -> Unit, onRestore: () -> Unit, onDelete: () -> Unit) {
    val cover = rememberCover(p)
    Scrim(onDismiss, Alignment.BottomCenter) {
        Column(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), tint = Home.Sheet, border = if (Home.dark) Palette.GlassBorder else Color(0x14000000))
                .navigationBarsPadding().padding(bottom = 12.dp),
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp).size(38.dp, 5.dp).clip(RoundedCornerShape(percent = 50)).background(Home.Grabber))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(6.dp)).background(Home.Tile)) {
                    cover?.let { Image(it.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(p.name.ifBlank { "Tanpa judul" }, style = ink(15f, FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Text(size(p.sizeBytes), style = ink(12f, color = Home.Muted))
                }
            }
            Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp).height(1.dp).background(Home.Hairline))
            SheetRow(LucideIcons.RotateCcw, "Pulihkan", onClick = onRestore)
            SheetRow(LucideIcons.Trash2, "Hapus permanen", destructive = true, divider = false, onClick = onDelete)
        }
    }
}

/** A project's menu: its cover and name at the top, then one row an action. */
@Composable
private fun ProjectSheet(p: ProjectSummary, onDismiss: () -> Unit, onRename: () -> Unit, onDuplicate: () -> Unit, onDelete: () -> Unit, onToggleFavorite: () -> Unit) {
    val cover = rememberCover(p)
    Scrim(onDismiss, Alignment.BottomCenter) {
        Column(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), tint = Home.Sheet, border = if (Home.dark) Palette.GlassBorder else Color(0x14000000))
                .navigationBarsPadding().padding(bottom = 12.dp),
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp).size(38.dp, 5.dp).clip(RoundedCornerShape(percent = 50)).background(Home.Grabber))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).clip(RoundedCornerShape(6.dp)).background(Home.Tile)) {
                    cover?.let { Image(it.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(p.name.ifBlank { "Tanpa judul" }, style = ink(15f, FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Text("${size(p.sizeBytes)} · Diperbarui ${ago(p.modifiedMs)}", style = ink(12f, color = Home.Muted))
                }
            }
            Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp).height(1.dp).background(Home.Hairline))
            SheetRow(LucideIcons.Star, if (isFavorite(p)) "Hapus dari Favorit" else "Tambah ke Favorit", onClick = onToggleFavorite)
            SheetRow(LucideIcons.Pencil, "Ganti nama", onClick = onRename)
            SheetRow(LucideIcons.Copy, "Duplikat", onClick = onDuplicate)
            SheetRow(LucideIcons.Trash2, "Hapus", destructive = true, divider = false, onClick = onDelete)
        }
    }
}

@Composable
private fun SheetRow(icon: ImageVector, label: String, destructive: Boolean = false, divider: Boolean = true, onClick: () -> Unit) {
    val tint = if (destructive) Palette.Danger else Home.Ink
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(56.dp).pressClickable(pressedScale = 0.98f, onClick = onClick).padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(28.dp), contentAlignment = Alignment.CenterStart) {
                Glyph(icon, tint, size = 22.dp)
            }
            Spacer(Modifier.width(14.dp))
            Text(label, style = ink(16f, FontWeight.Medium, tint))
        }
        if (divider) Box(Modifier.fillMaxWidth().padding(start = 62.dp).height(0.5.dp).background(Home.Hairline))
    }
}

/** Renaming, in a sheet over the keyboard: the name to change and a Confirm button. */
@Composable
private fun RenameSheet(current: String, onDismiss: () -> Unit, onDone: (String) -> Unit) {
    var text by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(current, androidx.compose.ui.text.TextRange(current.length))) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    Scrim(onDismiss, Alignment.BottomCenter) {
        Column(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), tint = Home.Sheet, border = if (Home.dark) Palette.GlassBorder else Color(0x14000000))
                .navigationBarsPadding().imePadding().padding(horizontal = 16.dp).padding(bottom = 12.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(50.dp), contentAlignment = Alignment.Center) {
                Text("Ganti nama", style = ink(16f, FontWeight.Bold))
                Box(Modifier.align(Alignment.CenterEnd).size(40.dp).clickable(onClick = onDismiss), contentAlignment = Alignment.CenterEnd) {
                    Glyph(LucideIcons.X, Home.Ink, size = 22.dp, description = "Tutup")
                }
            }
            Row(
                Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(14.dp)).background(Home.Field).padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = { text = it.copy(text = it.text.take(50)) },
                    singleLine = true,
                    textStyle = ink(15f),
                    cursorBrush = SolidColor(Palette.Accent),
                    modifier = Modifier.weight(1f).focusRequester(focus),
                )
                if (text.text.isNotEmpty()) {
                    Box(Modifier.size(34.dp).clickable { text = androidx.compose.ui.text.input.TextFieldValue("") }, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(18.dp).clip(RoundedCornerShape(9.dp)).background(Home.Ring), contentAlignment = Alignment.Center) {
                            Glyph(LucideIcons.X, Color.White, size = 12.dp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            val ok = text.text.isNotBlank()
            Box(
                Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(percent = 50))
                    .background(if (ok) Palette.Accent else Palette.Accent.copy(alpha = 0.4f))
                    .clickable(enabled = ok) { onDone(text.text.trim()) },
                contentAlignment = Alignment.Center,
            ) { Text("Konfirmasi", style = ink(15f, FontWeight.Medium, Color.White)) }
        }
    }
}

/** A question in a card: Cancel, or the action. */
@Composable
private fun HomeConfirm(text: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Scrim(onDismiss, Alignment.Center) {
        Column(
            Modifier.padding(horizontal = 32.dp).fillMaxWidth().glass(RoundedCornerShape(28.dp), tint = Home.Sheet, border = if (Home.dark) Palette.GlassBorder else Color(0x14000000)).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text, style = ink(16f).copy(textAlign = androidx.compose.ui.text.style.TextAlign.Center))
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(percent = 50)).background(Home.Field).clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) { Text("Batal", style = ink(15f, FontWeight.Medium)) }
                Box(
                    Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(percent = 50)).background(Palette.Danger).clickable(onClick = onConfirm),
                    contentAlignment = Alignment.Center,
                ) { Text(confirm, style = ink(15f, FontWeight.Medium, Color.White)) }
            }
        }
    }
}
