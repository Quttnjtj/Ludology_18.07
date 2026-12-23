package it.ludology.app

import android.os.Bundle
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
    val games = listOf(
        Game("Autobus colorati", "Libera gli autobus e raccogli i passeggeri", "🚌", Orange),
        Game("Porte colorate", "Libera i blocchi attraverso le porte giuste", "🟦", Sky),
        Game("Sudoku", "Completa la griglia senza ripetizioni", "🔢", Mint),
        Game("Mini cruciverba", "Indovina le parole", "✏️", Color(0xFFFFD5E4)),
        Game("Sfida matematica", "Trova il numero mancante", "➗", Color(0xFFE0D5FF))
    )
    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Color(0xFFF7F6FC))) {
        Scaffold(
            containerColor = Color(0xFFF7F6FC),
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("home" to "Giochi", "rewards" to "Premi", "wallet" to "Portafoglio", "profile" to "Profilo").forEach { (key, label) ->
                        NavigationBarItem(
                            selected = page == key,
                            onClick = { page = key },
                            icon = { Icon(when(key) { "home" -> Icons.Default.SportsEsports; "rewards" -> Icons.Default.CardGiftcard; "wallet" -> Icons.Default.AccountBalanceWallet; else -> Icons.Default.Person }, null) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp).verticalScroll(rememberScrollState())) {
                when (page) {
                    "home" -> HomeScreen(games, coins, onPlay = { selectedGame = it; page = "game" }, onRewards = { page = "rewards" })
                    "game" -> GameScreen(selectedGame, coins, lives,
                        onBack = { page = "home" },
                        onWin = { coins += 5; lives = 3 },
                        onLose = { lives = 0 },
                        onContinue = { coins = (coins - 20).coerceAtLeast(0); lives = 1 })
                    "rewards" -> RewardsScreen(coins, onWatch = { coins += 10 })
                    "wallet" -> WalletScreen(coins)
                    else -> ProfileScreen()
                }
            }
        }
    }
}

@Composable
fun HomeScreen(games: List<Game>, coins: Int, onPlay: (String) -> Unit, onRewards: () -> Unit) {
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
                Text("Guarda un video dimostrativo e ricevi +10 monete", color = Color.White.copy(alpha=.9f), fontSize = 12.sp)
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
        Surface(
            color = game.color,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).clickable { onPlay(game.name) }
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(game.emoji, fontSize = 34.sp, modifier = Modifier.padding(end = 14.dp))
                Column(Modifier.weight(1f)) {
                    Text(game.name, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(game.detail, color = Ink.copy(alpha=.7f), fontSize = 12.sp, lineHeight = 16.sp)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = "Apri gioco", tint = Ink)
            }
        }
    }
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
 * Puzzle Porte colorate:
 * - porte disegnate FUORI dal perimetro della griglia;
 * - ogni porta ha una luce larga quanto il lato corrispondente del blocco;
 * - un blocco esce solo dalla porta del proprio colore e della misura esatta;
 * - blocchi con ombre, fianco scuro e riflesso per un effetto tridimensionale.
 */

private data class PuzzleBlock(
    val id: Int,
    val color: Color,
    val x: Int,
    val y: Int,
    val w: Int,
    val h: Int
)

private data class PuzzleDoor(
    val color: Color,
    // Per left/right: y è la prima riga della porta.
    // Per top/bottom: x è la prima colonna della porta.
    val x: Int,
    val y: Int,
    val span: Int,
    val side: String
)

private data class PuzzleLevel(
    val title: String,
    val columns: Int,
    val rows: Int,
    val shape: String,
    val blocks: List<PuzzleBlock>,
    val doors: List<PuzzleDoor>
)

private val puzzleLevels = listOf(
    PuzzleLevel(
        "1 · Quadrato", 6, 6, "square",
        listOf(
            PuzzleBlock(1, Color(0xFFE84C4F), 1, 1, 1, 1),
            PuzzleBlock(2, Color(0xFFFFC247), 3, 1, 2, 1),
            PuzzleBlock(3, Color(0xFF438BE8), 1, 3, 1, 2),
            PuzzleBlock(4, Color(0xFF42B883), 3, 4, 2, 1)
        ),
        listOf(
            PuzzleDoor(Color(0xFFE84C4F), 0, 1, 1, "right"),
            PuzzleDoor(Color(0xFFFFC247), 3, 0, 2, "top"),
            PuzzleDoor(Color(0xFF438BE8), 0, 3, 2, "left"),
            PuzzleDoor(Color(0xFF42B883), 3, 0, 2, "bottom")
        )
    ),
    PuzzleLevel(
        "2 · Rettangolo", 7, 5, "rectangle",
        listOf(
            PuzzleBlock(1, Color(0xFFE84C4F), 1, 0, 1, 1),
            PuzzleBlock(2, Color(0xFFFFC247), 3, 1, 2, 1),
            PuzzleBlock(3, Color(0xFF438BE8), 1, 2, 1, 2),
            PuzzleBlock(4, Color(0xFF42B883), 4, 3, 2, 1),
            PuzzleBlock(5, Color(0xFF9B62DB), 6, 0, 1, 2)
        ),
        listOf(
            PuzzleDoor(Color(0xFFE84C4F), 0, 0, 1, "right"),
            PuzzleDoor(Color(0xFFFFC247), 2, 0, 2, "top"),
            PuzzleDoor(Color(0xFF438BE8), 0, 2, 2, "left"),
            PuzzleDoor(Color(0xFF42B883), 4, 0, 2, "bottom"),
            PuzzleDoor(Color(0xFF9B62DB), 0, 3, 2, "right")
        )
    ),
    PuzzleLevel(
        "3 · Forma a U", 7, 7, "u",
        listOf(
            PuzzleBlock(1, Color(0xFFE84C4F), 0, 1, 1, 1),
            PuzzleBlock(2, Color(0xFFFFC247), 6, 1, 1, 1),
            PuzzleBlock(3, Color(0xFF438BE8), 1, 5, 2, 1),
            PuzzleBlock(4, Color(0xFF42B883), 4, 5, 2, 1)
        ),
        listOf(
            PuzzleDoor(Color(0xFFE84C4F), 0, 1, 1, "left"),
            PuzzleDoor(Color(0xFFFFC247), 0, 1, 1, "right"),
            PuzzleDoor(Color(0xFF438BE8), 1, 0, 2, "bottom"),
            PuzzleDoor(Color(0xFF42B883), 4, 0, 2, "bottom")
        )
    )
)

private fun isPlayableCell(level: PuzzleLevel, x: Int, y: Int): Boolean {
    if (x !in 0 until level.columns || y !in 0 until level.rows) return false
    return when (level.shape) {
        "u" -> x <= 1 || x >= level.columns - 2 || y >= level.rows - 2
        else -> true
    }
}

private fun blockCells(block: PuzzleBlock): List<Pair<Int, Int>> =
    buildList {
        for (dy in 0 until block.h) {
            for (dx in 0 until block.w) add(block.x + dx to block.y + dy)
        }
    }

private fun isPositionFree(
    level: PuzzleLevel,
    blocks: List<PuzzleBlock>,
    movingId: Int,
    x: Int,
    y: Int
): Boolean {
    val moving = blocks.firstOrNull { it.id == movingId } ?: return false
    val occupied = blocks.filter { it.id != movingId }.flatMap { blockCells(it) }.toSet()
    for (dy in 0 until moving.h) {
        for (dx in 0 until moving.w) {
            val cell = x + dx to y + dy
            if (!isPlayableCell(level, cell.first, cell.second) || cell in occupied) return false
        }
    }
    return true
}

private fun canMoveAlongPath(
    level: PuzzleLevel,
    blocks: List<PuzzleBlock>,
    movingId: Int,
    targetX: Int,
    targetY: Int
): Boolean {
    val block = blocks.firstOrNull { it.id == movingId } ?: return false
    val steps = maxOf(abs(targetX - block.x), abs(targetY - block.y)).coerceAtLeast(1)
    for (step in 1..steps) {
        val x = block.x + ((targetX - block.x).toFloat() * step / steps).roundToInt()
        val y = block.y + ((targetY - block.y).toFloat() * step / steps).roundToInt()
        if (!isPositionFree(level, blocks, movingId, x, y)) return false
    }
    return true
}

private fun matchingDoor(block: PuzzleBlock, doors: List<PuzzleDoor>): PuzzleDoor? =
    doors.firstOrNull { door ->
        door.color == block.color && when (door.side) {
            "left", "right" -> door.span == block.h
            "top", "bottom" -> door.span == block.w
            else -> false
        }
    }

private fun canReachDoor(
    level: PuzzleLevel,
    blocks: List<PuzzleBlock>,
    block: PuzzleBlock,
    door: PuzzleDoor
): Boolean {
    val target = when (door.side) {
        "left" -> if (block.y == door.y && block.h == door.span) 0 to block.y else return false
        "right" -> if (block.y == door.y && block.h == door.span)
            (level.columns - block.w) to block.y else return false
        "top" -> if (block.x == door.x && block.w == door.span) block.x to 0 else return false
        "bottom" -> if (block.x == door.x && block.w == door.span)
            block.x to (level.rows - block.h) else return false
        else -> return false
    }
    return canMoveAlongPath(level, blocks, block.id, target.first, target.second)
}

@Composable
fun DoorsGameScreen(onWin: () -> Unit) {
    var levelIndex by remember { mutableIntStateOf(0) }
    var blocks by remember(levelIndex) { mutableStateOf(puzzleLevels[levelIndex].blocks) }
    var selectedId by remember { mutableIntStateOf(-1) }
    var dragDelta by remember { mutableStateOf(Offset.Zero) }
    var moves by remember(levelIndex) { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Trascina i blocchi verso la porta del loro colore.") }
    var completed by remember { mutableStateOf(false) }
    val level = puzzleLevels[levelIndex]

    fun resetLevel() {
        blocks = level.blocks
        selectedId = -1
        dragDelta = Offset.Zero
        moves = 0
        completed = false
        message = "Trascina i blocchi verso la porta del loro colore."
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🚪 Porte colorate", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Spacer(Modifier.height(5.dp))
        Text("Livello ${levelIndex + 1} di ${puzzleLevels.size} · ${level.title}", color = Purple, fontWeight = FontWeight.Bold)
        Text("Blocchi rimasti: ${blocks.size}   •   Mosse: $moves", color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(
            "Ogni porta è esterna alla griglia e larga quanto il lato del blocco che deve attraversarla.",
            color = Color.Gray,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(14.dp))

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val cell = minOf(maxWidth / (level.columns + 0.7f), 48.dp)
            val boardWidth = cell * level.columns
            val boardHeight = cell * level.rows
            val margin = cell * 0.35f
            val canvasWidth = boardWidth + margin * 2
            val canvasHeight = boardHeight + margin * 2
            val density = androidx.compose.ui.platform.LocalDensity.current
            val cellPx = with(density) { cell.toPx() }
            val marginPx = with(density) { margin.toPx() }

            Canvas(
                modifier = Modifier
                    .size(canvasWidth, canvasHeight)
                    .pointerInput(levelIndex, blocks, completed) {
                        detectDragGestures(
                            onDragStart = { point ->
                                if (completed) return@detectDragGestures
                                val gx = ((point.x - marginPx) / cellPx).toInt()
                                val gy = ((point.y - marginPx) / cellPx).toInt()
                                val hit = blocks.lastOrNull { b ->
                                    gx >= b.x && gx < b.x + b.w && gy >= b.y && gy < b.y + b.h
                                }
                                selectedId = hit?.id ?: -1
                                dragDelta = Offset.Zero
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                if (selectedId != -1 && !completed) dragDelta += amount
                            },
                            onDragEnd = {
                                if (selectedId != -1 && !completed) {
                                    val block = blocks.firstOrNull { it.id == selectedId }
                                    if (block != null) {
                                        val dx = (dragDelta.x / cellPx).roundToInt()
                                        val dy = (dragDelta.y / cellPx).roundToInt()
                                        val targetX = block.x + dx
                                        val targetY = block.y + dy
                                        val door = matchingDoor(block, level.doors)
                                        val outside = targetX < 0 || targetY < 0 ||
                                            targetX + block.w > level.columns ||
                                            targetY + block.h > level.rows
                                        val crossedMatchingSide = door != null && when (door.side) {
                                            "left" -> targetX < 0
                                            "right" -> targetX + block.w > level.columns
                                            "top" -> targetY < 0
                                            "bottom" -> targetY + block.h > level.rows
                                            else -> false
                                        }

                                        if (outside && crossedMatchingSide && door != null &&
                                            canReachDoor(level, blocks, block, door)) {
                                            blocks = blocks.filterNot { it.id == block.id }
                                            moves++
                                            message = "Ottimo! Il blocco è uscito dalla porta della misura giusta."
                                            if (blocks.isEmpty()) {
                                                if (levelIndex < puzzleLevels.lastIndex) {
                                                    levelIndex++
                                                    message = "Livello completato! Continua con il prossimo."
                                                } else {
                                                    completed = true
                                                    message = "🏆 Hai completato tutti i livelli!"
                                                    onWin()
                                                }
                                            }
                                        } else if (!outside && canMoveAlongPath(level, blocks, block.id, targetX, targetY)) {
                                            blocks = blocks.map { if (it.id == block.id) it.copy(x = targetX, y = targetY) else it }
                                            if (dx != 0 || dy != 0) moves++
                                            message = "Bene! Cerca la porta esterna del colore corrispondente."
                                        } else {
                                            message = "Non passa: controlla ostacoli, colore e larghezza della porta."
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
                val cellSize = cellPx
                val left = marginPx
                val top = marginPx
                val right = left + level.columns * cellSize
                val bottom = top + level.rows * cellSize

                // Piano della griglia e caselle giocabili.
                drawRoundRect(
                    color = Color(0xFFE2E0EC),
                    topLeft = Offset(left, top),
                    size = Size(level.columns * cellSize, level.rows * cellSize),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f)
                )
                for (y in 0 until level.rows) {
                    for (x in 0 until level.columns) {
                        if (isPlayableCell(level, x, y)) {
                            drawRoundRect(
                                color = Color(0xFFF7F6FC),
                                topLeft = Offset(left + x * cellSize + 2f, top + y * cellSize + 2f),
                                size = Size(cellSize - 4f, cellSize - 4f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
                            )
                        }
                    }
                }

                // Bordo esterno leggermente più spesso; le porte sono piccoli tunnel colorati all'esterno.
                drawRoundRect(
                    color = Color(0xFF77738D),
                    topLeft = Offset(left, top),
                    size = Size(level.columns * cellSize, level.rows * cellSize),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f),
                    style = Stroke(width = 5f)
                )
                level.doors.forEach { door ->
                    val thickness = cellSize * 0.30f
                    val doorRect = when (door.side) {
                        "left" -> androidx.compose.ui.geometry.Offset(left - thickness, top + door.y * cellSize + 3f) to
                            Size(thickness + 5f, door.span * cellSize - 6f)
                        "right" -> Offset(right - 5f, top + door.y * cellSize + 3f) to
                            Size(thickness + 5f, door.span * cellSize - 6f)
                        "top" -> Offset(left + door.x * cellSize + 3f, top - thickness) to
                            Size(door.span * cellSize - 6f, thickness + 5f)
                        else -> Offset(left + door.x * cellSize + 3f, bottom - 5f) to
                            Size(door.span * cellSize - 6f, thickness + 5f)
                    }
                    drawRoundRect(
                        color = door.color,
                        topLeft = doorRect.first,
                        size = doorRect.second,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(7f),
                        style = Stroke(width = 5f)
                    )
                    drawRoundRect(
                        color = door.color.copy(alpha = 0.16f),
                        topLeft = doorRect.first,
                        size = doorRect.second,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(7f)
                    )
                }

                // I blocchi sono disegnati con ombra, fianco scuro e superficie lucida.
                val ordered = blocks.filter { it.id != selectedId } + blocks.filter { it.id == selectedId }
                ordered.forEach { block ->
                    val isSelected = block.id == selectedId
                    val offsetX = if (isSelected) dragDelta.x else 0f
                    val offsetY = if (isSelected) dragDelta.y else 0f
                    val bx = left + block.x * cellSize + 4f + offsetX
                    val by = top + block.y * cellSize + 4f + offsetY
                    val bw = block.w * cellSize - 8f
                    val bh = block.h * cellSize - 8f
                    val radius = androidx.compose.ui.geometry.CornerRadius(9f)

                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.22f),
                        topLeft = Offset(bx + 3f, by + 5f),
                        size = Size(bw, bh),
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        color = block.color.copy(red = block.color.red * 0.62f, green = block.color.green * 0.62f, blue = block.color.blue * 0.62f),
                        topLeft = Offset(bx + 1f, by + 3f),
                        size = Size(bw, bh),
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(block.color.copy(alpha = 1f), block.color.copy(alpha = 0.78f)),
                            startY = by,
                            endY = by + bh
                        ),
                        topLeft = Offset(bx, by),
                        size = Size(bw - 2f, bh - 3f),
                        cornerRadius = radius
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.65f),
                        start = Offset(bx + 7f, by + 5f),
                        end = Offset(bx + bw - 10f, by + 5f),
                        strokeWidth = 2.5f
                    )
                    if (isSelected) {
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(bx + 2f, by + 2f),
                            size = Size(bw - 6f, bh - 7f),
                            cornerRadius = radius,
                            style = Stroke(width = 2.5f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            message,
            color = if (message.startsWith("Non passa")) Color(0xFFB04444) else Purple,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { resetLevel() }, enabled = !completed) { Text("Ricomincia") }
            if (completed) {
                Button(onClick = {
                    levelIndex = 0
                    blocks = puzzleLevels[0].blocks
                    moves = 0
                    completed = false
                    message = "Nuova partita!"
                }) { Text("Rigioca") }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Le porte sono all'esterno: la loro apertura deve corrispondere al lato del blocco.",
            color = Color.Gray,
            fontSize = 11.sp
        )
    }
}
