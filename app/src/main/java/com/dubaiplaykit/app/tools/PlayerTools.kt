package com.dubaiplaykit.app.tools

import com.dubaiplaykit.app.i18n.loc

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dubaiplaykit.app.data.PersistentStringList
import com.dubaiplaykit.app.data.rememberPersistentList
import com.dubaiplaykit.app.logic.Codec
import com.dubaiplaykit.app.logic.Pairs
import com.dubaiplaykit.app.logic.Teams
import com.dubaiplaykit.app.ui.*

private const val SEP = '\u0004'
private val defaultPlayers = listOf(loc("Oyuncu 1", "Player 1"), loc("Oyuncu 2", "Player 2"), loc("Oyuncu 3", "Player 3"), loc("Oyuncu 4", "Player 4"))

@Composable
fun ScoreTool() {
    val entries = rememberPersistentList("score_entries", listOf(loc("Oyuncu 1${SEP}0", "Player 1${SEP}0"), loc("Oyuncu 2${SEP}0", "Player 2${SEP}0")))
    var newName by remember { mutableStateOf("") }
    var renameIndex by remember { mutableIntStateOf(-1) }
    var confirmReset by remember { mutableStateOf(false) }

    fun nameOf(e: String): String = e.substringBefore(SEP)
    fun scoreOf(e: String): Int = e.substringAfter(SEP, "0").toIntOrNull() ?: 0

    entries.items.toList().forEachIndexed { i, e ->
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(NavyLight).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                nameOf(e),
                modifier = Modifier.weight(1f).clickable { renameIndex = i },
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            RoundBtn("−", 42.dp, Coral) { entries.update(i, nameOf(e) + SEP + (scoreOf(e) - 1)) }
            Text(scoreOf(e).toString(), color = Sun, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.widthIn(min = 52.dp), textAlign = TextAlign.Center)
            RoundBtn("+", 42.dp, Good) { entries.update(i, nameOf(e) + SEP + (scoreOf(e) + 1)) }
            if (entries.items.size > 2) {
                Text("✕", color = Muted, fontSize = 20.sp, modifier = Modifier.clickable { entries.removeAt(i) }.padding(6.dp))
            }
        }
    }
    Text(loc("İsmi değiştirmek için ismin üzerine dokun.", "Tap a name to rename it."), color = Muted, fontSize = 13.sp)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppField(newName, { newName = it }, loc("Yeni oyuncu", "New player"), Modifier.weight(1f))
        SoftButton(loc("Ekle", "Add")) {
            val t = Codec.clean(newName)
            if (t.isNotEmpty()) {
                entries.add(t + SEP + "0")
                newName = ""
            }
        }
    }
    SoftButton(loc("Puanları sıfırla", "Reset scores"), Modifier.fillMaxWidth()) { confirmReset = true }

    if (confirmReset) {
        ConfirmDialog(
            loc("Puanlar sıfırlansın mı?", "Reset scores?"),
            loc("Bütün oyuncuların puanı 0 olacak.", "All players' scores will be set to 0."),
            onConfirm = {
                entries.items.toList().forEachIndexed { i, e -> entries.update(i, nameOf(e) + SEP + "0") }
                confirmReset = false
            },
            onDismiss = { confirmReset = false }
        )
    }
    if (renameIndex in entries.items.indices) {
        val e = entries.items[renameIndex]
        RenameDialog(
            initial = nameOf(e),
            onSave = { n ->
                entries.update(renameIndex, n + SEP + scoreOf(e))
                renameIndex = -1
            },
            onDismiss = { renameIndex = -1 }
        )
    }
}

@Composable
private fun PlayersPanel(players: PersistentStringList) {
    Panel {
        Text(loc("Oyuncular", "Players"), color = Color.White, fontWeight = FontWeight.Bold)
        ListEditor(players, loc("Oyuncu adı", "Player name"))
    }
}

@Composable
fun TeamsTool() {
    val players = rememberPersistentList("players", defaultPlayers)
    var byCount by remember { mutableStateOf(true) }
    var value by remember { mutableIntStateOf(2) }
    var teams by remember { mutableStateOf<List<List<String>>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    PlayersPanel(players)
    Panel {
        ChipSelector(listOf(true, false), byCount, { if (it) loc("Takım sayısı", "Number of teams") else loc("Takım başına oyuncu", "Players per team") }) { byCount = it }
        Stepper(value, 1, 20) { value = it }
    }
    ErrorText(error)
    BigButton(loc("TAKIMLARI OLUŞTUR", "MAKE TEAMS")) {
        val list = players.items.toList()
        if (list.size < 2) {
            error = loc("En az 2 oyuncu ekle.", "Add at least 2 players.")
            teams = emptyList()
        } else {
            val count = if (byCount) value else Teams.teamCountForSize(list.size, value)
            if (count > list.size) {
                error = loc("Takım sayısı oyuncu sayısından fazla olamaz.", "There can't be more teams than players.")
                teams = emptyList()
            } else {
                error = null
                teams = Teams.split(list, count)
            }
        }
    }
    teams.forEachIndexed { i, t ->
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = WheelPalette[i % WheelPalette.size].copy(alpha = 0.28f))
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(loc("Takım ${i + 1} (${t.size} kişi)", "Team ${i + 1} (${t.size} players)"), color = Sun, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                t.forEach { Text("• $it", color = Color.White, fontSize = 16.sp) }
            }
        }
    }
}

@Composable
fun OrderTool() {
    val players = rememberPersistentList("players", defaultPlayers)
    var order by remember { mutableStateOf<List<String>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    PlayersPanel(players)
    ErrorText(error)
    BigButton(if (order.isEmpty()) loc("SIRALA", "SHUFFLE") else loc("YENİDEN SIRALA", "SHUFFLE AGAIN")) {
        val list = players.items.toList()
        if (list.size < 2) {
            error = loc("En az 2 oyuncu ekle.", "Add at least 2 players.")
            order = emptyList()
        } else {
            error = null
            order = list.shuffled()
        }
    }
    if (order.isNotEmpty()) {
        Panel {
            Text(loc("Oyun sırası", "Play order"), color = Sun, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            order.forEachIndexed { i, n ->
                Text("${i + 1}. $n", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PairsTool() {
    val players = rememberPersistentList("players", defaultPlayers)
    var pairs by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var leftOver by remember { mutableStateOf<String?>(null) }
    var done by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    PlayersPanel(players)
    Text(loc("Oyuncu sayısı tekse son kalan oyuncu bu turda dinlenir.", "With an odd number of players, the last one sits out this round."), color = Muted, fontSize = 13.sp)
    ErrorText(error)
    BigButton(if (done) loc("YENİDEN EŞLEŞTİR", "PAIR AGAIN") else loc("EŞLEŞTİR", "PAIR UP")) {
        val list = players.items.toList()
        if (list.size < 2) {
            error = loc("En az 2 oyuncu ekle.", "Add at least 2 players.")
            pairs = emptyList()
            leftOver = null
            done = false
        } else {
            error = null
            val r = Pairs.make(list)
            pairs = r.pairs
            leftOver = r.leftOver
            done = true
        }
    }
    if (done) {
        Panel {
            Text(loc("Eşleşmeler", "Pairs"), color = Sun, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            pairs.forEach { p ->
                Text("${p.first}  ⇄  ${p.second}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            val l = leftOver
            if (l != null) Text(loc("Dinlenen: $l", "Sitting out: $l"), color = Coral, fontWeight = FontWeight.Bold)
        }
    }
}
