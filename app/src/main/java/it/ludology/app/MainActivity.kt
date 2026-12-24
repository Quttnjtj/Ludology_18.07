package it.ludology.app

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

private val Ink = Color(0xFF202044)
private val Purple = Color(0xFF7657F6)
private val Mint = Color(0xFFBDF5D5)
private val Orange = Color(0xFFFFB45C)
private val Sky = Color(0xFFB9E6FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LudologyApp() }
    }
}

data class Game(val name: String, val detail: String, val emoji: String, val color: Color)

@Composable
fun LudologyApp() {
    var page by remember { mutableStateOf("home") }
    var selectedGame by remember { mutableStateOf("Autobus colorati") }
    var coins by remember { mutableIntStateOf(120) }
    var lives by remember { mutableIntStateOf(3) }

    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("ludology_daily_play", Context.MODE_PRIVATE)
    }
    var clockNow by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            clockNow = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val zone = remember { ZoneId.of("Europe/Rome") }
    val localNow = remember(clockNow) { Instant.ofEpochMilli(clockNow).atZone(zone) }
    val todayKey = localNow.toLocalDate().toString()
    val nextMidnight = localNow.toLocalDate().plusDays(1).atStartOfDay(zone)
    val secondsLeft = Duration.between(localNow, nextMidnight).seconds.coerceAtLeast(0)
    val countdown = String.format(
        "%02d:%02d:%02d",
        secondsLeft / 3600,
        (secondsLeft % 3600) / 60,
        secondsLeft % 60
    )

    val games = listOf(
        Game("Autobus colorati", "Libera gli autobus e raccogli i passeggeri", "🚌", Orange),
        Game("Porte colorate", "Libera i blocchi attraverso le porte giuste", "🟦", Sky),
        Game("Sudoku", "Completa la griglia senza ripetizioni", "🔢", Mint),
        Game("Mini cruciverba", "Indovina le parole", "✏️", Color(0xFFFFD5E4)),
        Game("Sfida matematica", "Trova il numero mancante", "➗", Color(0xFFE0D5FF))
    )
    val lockedGames = remember(clockNow, todayKey) {
        games.filter { preferences.getString("played_${it.name}", "") == todayKey }
            .map { it.name }
            .toSet()
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Color(0xFFF7F6FC))) {
        Scaffold(
            containerColor = Color(0xFFF7F6FC),
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("home" to "Giochi", "rewards" to "Premi", "wallet" to "Portafoglio", "profile" to "Profilo").forEach { (key, label) ->
                        NavigationBarItem(
                            selected = page == key,
                            onClick = { page = key },
                            icon = {
                                Icon(
                                    when (key) {
                                        "home" -> Icons.Default.SportsEsports
                                        "rewards" -> Icons.Default.CardGiftcard
                                        "wallet" -> Icons.Default.AccountBalanceWallet
                                        else -> Icons.Default.Person
                                    },
                                    null
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp).verticalScroll(rememberScrollState())) {
                when (page) {
                    "home" -> HomeScreen(
                        games = games,
                        coins = coins,
                        lockedGames = lockedGames,
                        countdown = countdown,
                        onPlay = { gameName ->
                            if (gameName !in lockedGames) {
                                preferences.edit().putString("played_$gameName", todayKey).apply()
                                selectedGame = gameName
                                page = "game"
                            }
                        },
                        onRewards = { page = "rewards" }
                    )
                    "game" -> GameScreen(
                        selectedGame, coins, lives,
                        onBack = { page = "home" },
                        onWin = { coins += 5; lives = 3 },
                        onLose = { lives = 0 },
                        onContinue = { coins = (coins - 20).coerceAtLeast(0); lives = 1 }
                    )
                    "rewards" -> RewardsScreen(coins, onWatch = { coins += 10 })
                    "wallet" -> WalletScreen(coins)
                    else -> ProfileScreen()
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    games: List<Game>,
    coins: Int,
    lockedGames: Set<String>,
    countdown: String,
    onPlay: (String) -> Unit,
    onRewards: () -> Unit
) {
    Spacer(Modifier.height(18.dp))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Column {
            Text("Ciao, giocatore! 👋", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            Text("Oggi è una buona giornata per giocare", color = Color.Gray, fontSize = 12.sp)
        }
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
            Text("🪙 $coins", Modifier.padding(horizontal = 12.dp, vertical = 9.dp), color = Ink, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(18.dp))
    Surface(color = Purple, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().clickable { onRewards() }) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Bonus video", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text("Guarda un video dimostrativo e ricevi +10 monete", color = Color.White.copy(alpha = .9f), fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text("SCOPRI I PREMI  →", color = Mint, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Text("🎁", fontSize = 42.sp)
        }
    }
    Spacer(Modifier.height(20.dp))
    Text("Scegli il tuo gioco", fontSize = 19.sp, color = Ink, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    games.forEach { game ->
        val locked = game.name in lockedGames
        Surface(
            color = if (locked) Color(0xFFE8E7ED) else game.color,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                .clickable(enabled = !locked) { onPlay(game.name) }
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(game.emoji, fontSize = 34.sp, modifier = Modifier.padding(end = 14.dp))
                Column(Modifier.weight(1f)) {
                    Text(game.name, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(game.detail, color = Ink.copy(alpha = .7f), fontSize = 12.sp, lineHeight = 16.sp)
                    if (locked) {
                        Spacer(Modifier.height(5.dp))
                        Text("Riprova tra $countdown", color = Color(0xFF9A3D45), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Icon(
                    if (locked) Icons.Default.Lock else Icons.Default.ChevronRight,
                    contentDescription = if (locked) "Gioco già effettuato oggi" else "Apri gioco",
                    tint = Ink
                )
            }
        }
    }
    Text(
        "Il limite giornaliero di questa versione demo è salvato sul dispositivo e si rinnova a mezzanotte italiana.",
        color = Color.Gray,
        fontSize = 11.sp
    )
}

@Composable
fun GameScreen(name: String, coins: Int, lives: Int, onBack: () -> Unit, onWin: () -> Unit, onLose: () -> Unit, onContinue: () -> Unit) {
    var solved by remember(name) { mutableStateOf(false) }
    var answer by remember(name) { mutableStateOf("") }
    var attempts by remember(name) { mutableIntStateOf(0) }
    var sudoku by remember(name) { mutableStateOf(List(9) { if (it in listOf(0,4,8)) (it+1).toString() else "" }) }
    var busStep by remember(name) { mutableIntStateOf(0) }
    Spacer(Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Indietro") }
        Text(name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
    Text("Vite: ❤️ $lives     •     Monete: 🪙 $coins", color = Color.Gray)
    Spacer(Modifier.height(20.dp))
    when (name) {
        "Porte colorate" -> DoorsGameScreen(onWin = {
            if (!solved) {
                solved = true
                onWin()
            }
        })
        "Sfida matematica" -> {
            Text("Completa il calcolo", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(24.dp))
            Text("  18 + 7 = ?", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
            OutlinedTextField(answer, { answer = it.filter(Char::isDigit).take(3) }, label = { Text("La tua risposta") })
            Button(onClick = { if (answer == "25") { solved = true; onWin() } else attempts++ }) { Text("Verifica") }
        }
        "Sudoku" -> {
            Text("Mini Sudoku dimostrativo 3×3", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Completa le caselle vuote con 1, 2 o 3.", color = Color.Gray)
            Spacer(Modifier.height(14.dp))
            Column {
                for (r in 0..2) Row {
                    for (c in 0..2) {
                        val i = r*3+c
                        Surface(color = Color.White, shape = RoundedCornerShape(8.dp), modifier = Modifier.padding(3.dp).size(66.dp).clickable { sudoku = sudoku.toMutableList().also { it[i] = ((it[i].toIntOrNull() ?: 0)%3+1).toString() } }) {
                            Box(contentAlignment = Alignment.Center) { Text(sudoku[i].ifEmpty { "＋" }, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Purple) }
                        }
                    }
                }
            }
            Button(onClick = { if (sudoku == listOf("1","2","3","2","3","1","3","1","2")) { solved=true; onWin() } else attempts++ }) { Text("Controlla griglia") }
        }
        "Autobus colorati" -> {
            Text("Libera la fermata!", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Tocca gli autobus nell'ordine che permette ai passeggeri di salire.", color = Color.Gray)
            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("🚌","🚌","🚌").forEachIndexed { index, bus ->
                    Surface(color = listOf(Orange, Sky, Mint)[index], shape = RoundedCornerShape(18.dp), modifier = Modifier.size(82.dp).clickable { if (index == busStep) { busStep++; if (busStep == 3) { solved=true; onWin() } } else attempts++ }) {
                        Box(contentAlignment = Alignment.Center) { Text(if(index < busStep) "✓" else bus, fontSize = 32.sp) }
                    }
                }
            }
            Text("Autobus liberati: $busStep / 3", color = Ink, modifier = Modifier.padding(top=16.dp))
        }
        else -> {
            Text("Mini cruciverba: completa la parola", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(18.dp))
            Text("Indizio: mezzo di trasporto con quattro ruote", color = Purple, fontSize = 18.sp)
            OutlinedTextField(answer, { answer = it }, label = { Text("Scrivi AUTO") })
            Button(onClick = { if(answer.equals("auto",true)){solved=true;onWin()}else attempts++ }) { Text("Verifica") }
        }
    }
    Spacer(Modifier.height(16.dp))
    if (solved) {
        Surface(color = Mint, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Text("🎉 Complimenti! Hai completato la sfida: +5 monete demo.", Modifier.padding(16.dp), color = Ink, fontWeight = FontWeight.Bold)
        }
    } else if (attempts >= 3 || lives == 0) {
        Surface(color = Color(0xFFFFE0E0), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("Partita terminata", fontWeight = FontWeight.Bold, color = Ink)
                Text("Nel prodotto finale potrai guardare un video premiato per continuare.")
                Button(onClick = onContinue, enabled = coins >= 20) { Text("Usa 20 monete demo e continua") }
            }
        }
    } else {
        Text("Errori: $attempts / 3", color = Color.Gray)
    }
}

@Composable
fun RewardsScreen(coins: Int, onWatch: () -> Unit) {
    Spacer(Modifier.height(22.dp))
    Text("Centro premi 🎁", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
    Text("I video pubblicitari saranno collegati in fase di integrazione.", color = Color.Gray)
    Spacer(Modifier.height(20.dp))
    Surface(color = Color.White, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text("Video premiato", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Esempio prototipo: +10 monete dopo la simulazione.", color = Color.Gray)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onWatch, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.PlayArrow, null); Text(" Simula video e ricevi 10 monete") }
            Text("Saldo attuale: $coins monete", color = Purple, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(14.dp))
    Text("Le monete di questa versione sono dimostrative e non convertibili in denaro.", fontSize = 12.sp, color = Color.Gray)
}

@Composable
fun WalletScreen(coins: Int) {
    Spacer(Modifier.height(24.dp))
    Text("Il mio portafoglio", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
    Spacer(Modifier.height(16.dp))
    Surface(color = Purple, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(22.dp)) {
            Text("Saldo demo", color = Color.White.copy(alpha=.85f))
            Text("🪙 $coins", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
            Text("Nessun prelievo disponibile nel prototipo", color = Color.White, fontSize = 12.sp)
        }
    }
    Spacer(Modifier.height(14.dp))
    Text("Per attivare premi in denaro serviranno un backend verificato, regole antifrode, soglie e condizioni di pagamento, oltre alla verifica legale e delle policy pubblicitarie.", color = Color.Gray)
}

@Composable
fun ProfileScreen() {
    Spacer(Modifier.height(24.dp))
    Text("Profilo giocatore", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
    Spacer(Modifier.height(18.dp))
    Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text("👤  Giocatore demo", fontWeight = FontWeight.Bold, color = Ink)
            Text("Livello 1 • Esploratore", color = Color.Gray)
            Divider(Modifier.padding(vertical=12.dp))
            Text("Partite giocate: demo")
            Text("Classifica: in arrivo")
            Text("Impostazioni e assistenza: in arrivo")
        }
    }
}

/*
 * Porte colorate - prototipo migliorato.
 * I livelli vengono generati con corsie orizzontali separate: ogni blocco ha
 * una corsia libera fino alla propria porta destra. Questo rende la posizione
 * iniziale risolvibile. Il generatore usa al massimo 4 pezzi per livello;
 * il limite di progetto per colore resta 25.
 */

private val DoorPalette = listOf(
    Color(0xFFE84C4F),
    Color(0xFFFFC247),
    Color(0xFF438BE8),
    Color(0xFF42B883),
    Color(0xFF9B62DB)
)

private const val MAX_BLOCKS_PER_COLOR = 25
private const val MAX_MOVES_PER_LEVEL = 20

private data class ShapeBlock(
    val id: Int,
    val color: Color,
    val x: Int,
    val y: Int,
    val cells: List<Pair<Int, Int>>
) {
    val width: Int get() = (cells.maxOfOrNull { it.first } ?: 0) + 1
    val height: Int get() = (cells.maxOfOrNull { it.second } ?: 0) + 1
}

private data class ShapeDoor(
    val color: Color,
    val y: Int,
    val span: Int
)

private data class ShapeLevel(
    val title: String,
    val columns: Int,
    val rows: Int,
    val blocks: List<ShapeBlock>,
    val doors: List<ShapeDoor>
)

private fun randomSolvableLevel(number: Int): ShapeLevel {
    val shapes = listOf(
        listOf(0 to 0, 1 to 0, 0 to 1, 1 to 1),                 // quadrato
        listOf(0 to 0, 1 to 0, 2 to 0),                         // rettangolo
        listOf(0 to 0, 0 to 1, 1 to 1),                         // L
        listOf(0 to 0, 1 to 0, 2 to 0, 1 to 1)                  // T
    )
    val shuffledColors = DoorPalette.shuffled()
    val blocks = mutableListOf<ShapeBlock>()
    val doors = mutableListOf<ShapeDoor>()

    // Ogni pezzo occupa una fascia di righe distinta: la sua corsia verso
    // destra non può essere ostruita dagli altri pezzi nella configurazione iniziale.
    repeat(4) { index ->
        val shape = shapes[(index + number) % shapes.size]
        val maxX = 8 - ((shape.maxOf { it.first }) + 1)
        val x = (1 + index * 2).coerceAtMost(maxX.coerceAtLeast(0))
        val y = index * 2
        val color = shuffledColors[index]
        val block = ShapeBlock(index + 1, color, x, y, shape)
        blocks += block
        doors += ShapeDoor(color, y, block.height)
    }
    return ShapeLevel("Livello $number", 8, 8, blocks, doors)
}

private fun occupiedCells(block: ShapeBlock, x: Int = block.x, y: Int = block.y): Set<Pair<Int, Int>> =
    block.cells.map { (dx, dy) -> (x + dx) to (y + dy) }.toSet()

private fun positionIsFree(
    level: ShapeLevel,
    blocks: List<ShapeBlock>,
    movingId: Int,
    x: Int,
    y: Int
): Boolean {
    val moving = blocks.firstOrNull { it.id == movingId } ?: return false
    val otherCells = blocks.filter { it.id != movingId }.flatMap { occupiedCells(it) }.toSet()
    return occupiedCells(moving, x, y).all { (cx, cy) ->
        cx in 0 until level.columns && cy in 0 until level.rows && (cx to cy) !in otherCells
    }
}

private fun moveToLastFreePosition(
    level: ShapeLevel,
    blocks: List<ShapeBlock>,
    block: ShapeBlock,
    dx: Int,
    dy: Int
): Pair<Int, Int> {
    val steps = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy)).coerceAtLeast(1)
    var lastX = block.x
    var lastY = block.y
    for (step in 1..steps) {
        val x = block.x + (dx.toFloat() * step / steps).roundToInt()
        val y = block.y + (dy.toFloat() * step / steps).roundToInt()
        if (positionIsFree(level, blocks, block.id, x, y)) {
            lastX = x
            lastY = y
        }
    }
    return lastX to lastY
}

@Composable
fun DoorsGameScreen(onWin: () -> Unit) {
    var levelNumber by remember { mutableIntStateOf(1) }
    var level by remember { mutableStateOf(randomSolvableLevel(1)) }
    var blocks by remember { mutableStateOf(level.blocks) }
    var selectedId by remember { mutableIntStateOf(-1) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }
    var moves by remember { mutableIntStateOf(0) }
    var extraMoves by remember { mutableIntStateOf(0) }
    var points by remember { mutableIntStateOf(0) }
    var completed by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var hammerMode by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Trascina i pezzi: puoi muoverli anche in diagonale.") }
    var backgroundChoice by remember { mutableStateOf("Grigio") }
    var levelAwarded by remember { mutableStateOf(false) }

    val boardBackground = when (backgroundChoice) {
        "Bianco" -> Color.White
        "Nero" -> Color(0xFF25252B)
        else -> Color(0xFF777780)
    }
    val gridLine = if (backgroundChoice == "Nero") Color(0xFFB9B9C4) else Color(0xFF555565)
    val cellColor = if (backgroundChoice == "Bianco") Color(0xFFF1F0F6)
        else if (backgroundChoice == "Nero") Color(0xFF393942) else Color(0xFF9696A0)
    val maxMoves = MAX_MOVES_PER_LEVEL + extraMoves
    val remainingMoves = (maxMoves - moves).coerceAtLeast(0)
    val countsByColor = blocks.groupingBy { it.color }.eachCount()
    val colorSummary = DoorPalette.joinToString("  ") { color -> "${countsByColor[color] ?: 0}" }

    fun resetCurrentLevel() {
        blocks = level.blocks
        moves = 0
        extraMoves = 0
        selectedId = -1
        dragDelta = Offset.Zero
        completed = false
        gameOver = false
        hammerMode = false
        levelAwarded = false
        message = "Livello ripristinato. La configurazione è la stessa."
    }

    fun finishLevel() {
        if (!levelAwarded) {
            points += remainingMoves.coerceAtLeast(0)
            levelAwarded = true
        }
        if (levelNumber >= 10) {
            completed = true
            message = "🏆 Hai completato la serie di 10 livelli!"
            onWin()
        } else {
            levelNumber += 1
            level = randomSolvableLevel(levelNumber)
            blocks = level.blocks
            moves = 0
            extraMoves = 0
            levelAwarded = false
            message = "Livello completato! Nuova configurazione generata e risolvibile."
        }
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🚪 Porte colorate", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text("Livello $levelNumber di 10 · ${level.title}", color = Purple, fontWeight = FontWeight.Bold)
        Text("Pezzi rimasti: ${blocks.size}  •  Mosse: $moves / $maxMoves", color = Ink)
        Text("Punti Porte: $points", color = Color(0xFF7950C8), fontWeight = FontWeight.Bold)
        Text("Pezzi per colore (palette in ordine): $colorSummary", color = Color.Gray, fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Sfondo", color = Ink, fontWeight = FontWeight.SemiBold)
            listOf("Bianco", "Nero", "Grigio").forEach { option ->
                FilterChip(
                    selected = backgroundChoice == option,
                    onClick = { backgroundChoice = option },
                    label = { Text(option) }
                )
            }
        }
        Text(
            "Ogni colore presente ha la sua porta; i colori senza pezzi non hanno porte. Massimo previsto: $MAX_BLOCKS_PER_COLOR pezzi per colore.",
            color = Color.Gray,
            fontSize = 11.sp
        )
        Spacer(Modifier.height(8.dp))

        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val cell = minOf(maxWidth / 8.7f, 43.dp)
            val boardSize = cell * 8
            val margin = cell * 0.35f
            val density = androidx.compose.ui.platform.LocalDensity.current
            val cellPx = with(density) { cell.toPx() }
            val marginPx = with(density) { margin.toPx() }

            Canvas(
                Modifier.size(boardSize + margin * 2).pointerInput(level, blocks, completed, gameOver, hammerMode) {
                    detectDragGestures(
                        onDragStart = { point ->
                            if (completed || gameOver) return@detectDragGestures
                            val gx = ((point.x - marginPx) / cellPx).toInt()
                            val gy = ((point.y - marginPx) / cellPx).toInt()
                            val hit = blocks.lastOrNull { block ->
                                occupiedCells(block).any { it.first == gx && it.second == gy }
                            }
                            if (hammerMode && hit != null) {
                                blocks = blocks.filterNot { it.id == hit.id }
                                hammerMode = false
                                selectedId = -1
                                message = "Martello usato: pezzo rimosso. Non è stata consumata una mossa."
                                if (blocks.isEmpty()) finishLevel()
                            } else {
                                selectedId = hit?.id ?: -1
                                dragDelta = Offset.Zero
                            }
                        },
                        onDrag = { change, amount ->
                            change.consume()
                            if (selectedId != -1 && !completed && !gameOver) dragDelta += amount
                        },
                        onDragEnd = {
                            if (selectedId != -1 && !completed && !gameOver) {
                                val block = blocks.firstOrNull { it.id == selectedId }
                                if (block != null) {
                                    val dx = (dragDelta.x / cellPx).roundToInt()
                                    val dy = (dragDelta.y / cellPx).roundToInt()
                                    val (lastX, lastY) = moveToLastFreePosition(level, blocks, block, dx, dy)
                                    val moved = lastX != block.x || lastY != block.y
                                    if (moved) {
                                        val movedBlock = block.copy(x = lastX, y = lastY)
                                        val door = level.doors.firstOrNull {
                                            it.color == block.color && it.y == lastY && it.span == block.height
                                        }
                                        val canExitRight = door != null && lastX + block.width >= level.columns
                                        if (canExitRight) {
                                            blocks = blocks.filterNot { it.id == block.id }
                                            moves += 1
                                            message = "Perfetto! Pezzo uscito dalla porta del suo colore."
                                            if (blocks.isEmpty()) finishLevel()
                                        } else {
                                            blocks = blocks.map { if (it.id == block.id) movedBlock else it }
                                            moves += 1
                                            message = "Mossa valida. Cerca di raggiungere la porta dello stesso colore."
                                        }
                                        if (moves >= maxMoves && blocks.isNotEmpty()) {
                                            gameOver = true
                                            message = "Mosse esaurite. Puoi riprovare lo stesso livello."
                                        }
                                    } else {
                                        message = "Nessuna mossa: il pezzo è rimasto nella posizione valida precedente."
                                    }
                                }
                            }
                            selectedId = -1
                            dragDelta = Offset.Zero
                        },
                        onDragCancel = {
                            selectedId = -1
                            dragDelta = Offset.Zero
                        }
                    )
                }
            ) {
                val left = marginPx
                val top = marginPx
                val right = left + 8 * cellPx
                val bottom = top + 8 * cellPx
                drawRoundRect(
                    color = boardBackground,
                    topLeft = Offset(left, top),
                    size = Size(8 * cellPx, 8 * cellPx),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(9f)
                )
                for (y in 0 until 8) for (x in 0 until 8) {
                    drawRect(
                        color = cellColor,
                        topLeft = Offset(left + x * cellPx + 1.5f, top + y * cellPx + 1.5f),
                        size = Size(cellPx - 3f, cellPx - 3f)
                    )
                    drawRect(
                        color = gridLine.copy(alpha = 0.65f),
                        topLeft = Offset(left + x * cellPx, top + y * cellPx),
                        size = Size(cellPx, cellPx),
                        style = Stroke(width = 1.1f)
                    )
                }
                drawRoundRect(
                    color = if (backgroundChoice == "Nero") Color.White else Color(0xFF343344),
                    topLeft = Offset(left, top),
                    size = Size(8 * cellPx, 8 * cellPx),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(9f),
                    style = Stroke(width = 5f)
                )
                val activeColors = blocks.map { it.color }.toSet()
                level.doors.filter { it.color in activeColors }.forEach { door ->
                    val doorTop = top + door.y * cellPx
                    drawRoundRect(
                        color = door.color,
                        topLeft = Offset(right - 3f, doorTop + 3f),
                        size = Size(cellPx * 0.34f, door.span * cellPx - 6f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f),
                        style = Stroke(width = 5f)
                    )
                }
                blocks.forEach { block ->
                    val isSelected = block.id == selectedId
                    val ox = if (isSelected) dragDelta.x else 0f
                    val oy = if (isSelected) dragDelta.y else 0f
                    block.cells.forEach { (dx, dy) ->
                        val bx = left + (block.x + dx) * cellPx + 3f + ox
                        val by = top + (block.y + dy) * cellPx + 3f + oy
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.25f),
                            topLeft = Offset(bx + 2f, by + 3f),
                            size = Size(cellPx - 8f, cellPx - 8f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(7f)
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(block.color, block.color.copy(alpha = 0.72f)),
                                startY = by,
                                endY = by + cellPx - 8f
                            ),
                            topLeft = Offset(bx, by),
                            size = Size(cellPx - 8f, cellPx - 8f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(7f)
                        )
                        if (isSelected) {
                            drawRoundRect(
                                color = Color.White,
                                topLeft = Offset(bx, by),
                                size = Size(cellPx - 8f, cellPx - 8f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(7f),
                                style = Stroke(width = 2.5f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(message, color = if (gameOver) Color(0xFFB04444) else Purple, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    if (points >= 10 && !completed && !gameOver) {
                        points -= 10
                        extraMoves += 5
                        message = "Hai acquistato 5 mosse aggiuntive."
                    } else {
                        message = "Servono 10 Punti Porte per acquistare 5 mosse."
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = !completed && !gameOver
            ) { Text("+5 mosse · 10 pt") }

            OutlinedButton(
                onClick = {
                    if (points >= 15 && !completed && !gameOver) {
                        points -= 15
                        hammerMode = true
                        message = "Tocca il pezzo che vuoi rimuovere con il martello."
                    } else {
                        message = "Servono 15 Punti Porte per il martello."
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = !completed && !gameOver
            ) { Text("Martello · 15 pt") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { resetCurrentLevel() }, modifier = Modifier.weight(1f)) {
                Text("Riprova livello")
            }
            if (completed) {
                Button(
                    onClick = {
                        levelNumber = 1
                        level = randomSolvableLevel(1)
                        blocks = level.blocks
                        moves = 0
                        extraMoves = 0
                        completed = false
                        gameOver = false
                        points = 0
                        levelAwarded = false
                        message = "Nuova partita iniziata."
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Rigioca") }
            }
        }
        Text(
            "Le mosse contano solo quando rilasci il pezzo in una nuova posizione valida. Il martello è un potenziamento e non consuma mosse.",
            color = Color.Gray,
            fontSize = 11.sp
        )
    }
}
