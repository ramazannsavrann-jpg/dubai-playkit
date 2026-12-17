package com.dubaiplaykit.app.tools

import com.dubaiplaykit.app.i18n.loc

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dubaiplaykit.app.data.LocalPrefs
import com.dubaiplaykit.app.data.rememberPersistentList
import com.dubaiplaykit.app.logic.*
import com.dubaiplaykit.app.ui.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private val sampleTasks = listOf(
    loc("Bir şarkının nakaratını söyle", "Sing the chorus of a song"),
    loc("30 saniye boyunca hiç gülmeden bak", "Keep a straight face for 30 seconds"),
    loc("Sağındaki kişiye iltifat et", "Compliment the person on your right"),
    loc("Bir hayvanı taklit et, diğerleri bilsin", "Imitate an animal; the others guess"),
    loc("10 saniye tek ayak üstünde dur", "Stand on one foot for 10 seconds"),
    loc("Bir fıkra anlat", "Tell a joke"),
    loc("En sevdiğin filmi sadece mimikle anlat", "Act out your favorite movie without words"),
    loc("Bir dakika boyunca sadece fısıltıyla konuş", "Speak only in whispers for one minute"),
    loc("Telefonundaki son fotoğrafı göster ve anlat", "Show the last photo on your phone and explain it"),
    loc("Beş farklı meyve say (5 saniyede)", "Name five different fruits (in 5 seconds)")
)

@Composable
fun TaskTool() {
    val tasks = rememberPersistentList("tasks_items", sampleTasks)
    val used = remember { mutableStateListOf<String>() }
    var noRepeat by remember { mutableStateOf(true) }
    var current by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val c = current
    if (c != null) ResultCard(c, Coral, Color.White)
    ErrorText(message)
    BigButton(loc("GÖREV SEÇ", "PICK A DARE")) {
        val pick = Picker.pick(tasks.items.toList(), used.toSet(), noRepeat)
        if (pick == null) {
            message = if (tasks.items.isEmpty()) loc("Önce görev ekle.", "Add a dare first.") else loc("Bütün görevler çıktı! Sıfırlayabilirsin.", "All dares have been picked! You can reset.")
        } else {
            message = null
            current = pick
            used.add(pick)
        }
    }
    SwitchRow(loc("Seçilen görev tekrar seçilmesin", "Don't pick the same dare again"), noRepeat) { noRepeat = it }
    SoftButton(loc("Çıkan görevleri sıfırla (${used.size})", "Reset picked dares (${used.size})")) { used.clear(); message = null }
    Panel {
        Text(loc("Görevler (ekle / düzenle / sil)", "Dares (add / edit / delete)"), color = Color.White, fontWeight = FontWeight.Bold)
        ListEditor(tasks, loc("Yeni görev", "New dare"))
    }
}

@Composable
fun HiddenChoiceTool() {
    val prefs = LocalPrefs.current
    val players = rememberPersistentList("hidden_players", listOf(loc("Oyuncu 1", "Player 1"), loc("Oyuncu 2", "Player 2"), loc("Oyuncu 3", "Player 3")))
    val options = rememberPersistentList("hidden_options", listOf(loc("Evet", "Yes"), loc("Hayır", "No"), loc("Belki", "Maybe")))
    var question by remember { mutableStateOf(prefs.getString("hidden_question", loc("Sence hangisi doğru?", "Which one do you think is right?"))) }
    var phase by remember { mutableIntStateOf(0) } // 0 ayar, 1 seçim, 2 devir, 3 sonuç
    var current by remember { mutableIntStateOf(0) }
    var names by remember { mutableStateOf<List<String>>(emptyList()) }
    val picks = remember { mutableStateListOf<String>() }
    var error by remember { mutableStateOf<String?>(null) }

    when (phase) {
        0 -> {
            Panel {
                Text(loc("Soru / görev", "Question / task"), color = Color.White, fontWeight = FontWeight.Bold)
                AppField(question, { question = it }, loc("Soru", "Question"))
            }
            Panel {
                Text(loc("Oyuncular", "Players"), color = Color.White, fontWeight = FontWeight.Bold)
                ListEditor(players, loc("Oyuncu adı", "Player name"))
            }
            Panel {
                Text(loc("Seçenekler", "Choices"), color = Color.White, fontWeight = FontWeight.Bold)
                ListEditor(options, loc("Seçenek", "Choice"))
            }
            ErrorText(error)
            BigButton(loc("OYUNU BAŞLAT", "START GAME")) {
                if (players.items.size < 2) {
                    error = loc("En az 2 oyuncu gerekli.", "At least 2 players needed.")
                } else if (options.items.size < 2) {
                    error = loc("En az 2 seçenek gerekli.", "At least 2 choices needed.")
                } else {
                    error = null
                    prefs.putString("hidden_question", question)
                    names = players.items.toList()
                    picks.clear()
                    current = 0
                    phase = 1
                }
            }
        }
        1 -> {
            Panel {
                Text(names[current], color = Sun, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text(question, color = Color.White, fontSize = 18.sp)
                Text(loc("Seçimin diğerlerine görünmeyecek.", "Your choice won't be visible to others."), color = Muted, fontSize = 13.sp)
            }
            options.items.toList().forEach { opt ->
                BigButton(opt, color = NavyLighter) {
                    picks.add(opt)
                    if (current + 1 < names.size) {
                        current += 1
                        phase = 2
                    } else {
                        phase = 3
                    }
                }
            }
        }
        2 -> {
            Panel {
                Text(loc("Seçim gizlendi ✔", "Choice hidden ✔"), color = Good, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(loc("Telefonu ${names[current]} oyuncusuna ver.", "Hand the phone to ${names[current]}."), color = Color.White)
            }
            BigButton(loc("${names[current]} HAZIR", "${names[current]} READY")) { phase = 1 }
        }
        else -> {
            Panel {
                Text(loc("Sonuçlar", "Results"), color = Sun, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text(question, color = Muted)
                names.forEachIndexed { i, n ->
                    Row(Modifier.fillMaxWidth()) {
                        Text(n, color = Color.White, modifier = Modifier.weight(1f))
                        Text(picks.getOrNull(i) ?: "-", color = Turquoise, fontWeight = FontWeight.Bold)
                    }
                }
            }
            BigButton(loc("AYNI OYUNCULARLA YENİ TUR", "NEW ROUND, SAME PLAYERS")) {
                picks.clear()
                current = 0
                phase = 1
            }
            SoftButton(loc("Ayarlara dön", "Back to settings"), Modifier.fillMaxWidth()) { phase = 0 }
        }
    }
}

@Composable
fun FingersTool() {
    var result by remember { mutableStateOf<String?>(null) }
    var big by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Panel {
        Text(loc("Nasıl oynanır?", "How to play?"), color = Color.White, fontWeight = FontWeight.Bold)
        Text(
            loc("Bir oyuncu TEK, diğeri ÇİFT seçer. İkisi aynı anda 0-5 parmak gösterir. ", "One player picks ODD, the other EVEN. Both show 0-5 fingers at the same time. ") +
                loc("Parmak toplamı tek ise TEK seçen, çift ise ÇİFT seçen kazanır.", "If the total is odd, ODD wins; if even, EVEN wins."),
            color = Muted, fontSize = 14.sp
        )
    }
    val b = big
    if (b != null) {
        Text(b, color = Sun, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
    }
    val r = result
    if (r != null) ResultCard(r, Purple, Color.White)
    BigButton(loc("KİM TEK, KİM ÇİFT?", "WHO IS ODD, WHO IS EVEN?"), enabled = !busy) {
        result = if (Random.nextBoolean()) loc("1. oyuncu TEK\n2. oyuncu ÇİFT", "Player 1 ODD\nPlayer 2 EVEN") else loc("1. oyuncu ÇİFT\n2. oyuncu TEK", "Player 1 EVEN\nPlayer 2 ODD")
        big = null
    }
    BigButton(loc("RASTGELE TEK / ÇİFT", "RANDOM ODD / EVEN"), color = Coral, enabled = !busy) {
        result = if (Random.nextBoolean()) loc("TEK", "ODD") else loc("ÇİFT", "EVEN")
        big = null
    }
    BigButton(loc("3-2-1 PARMAK GÖSTER", "3-2-1 SHOW FINGERS"), color = Sun, enabled = !busy) {
        busy = true
        result = null
        scope.launch {
            for (n in listOf("3", "2", "1")) {
                big = n
                delay(800)
            }
            val fingers = Random.nextInt(0, 6)
            big = loc("GÖSTER!", "SHOW!")
            delay(700)
            big = null
            result = loc("Telefonun parmağı: $fingers\n(", "Phone's fingers: $fingers\n(") + (if (fingers % 2 == 0) loc("ÇİFT", "EVEN") else loc("TEK", "ODD")) + ")"
            busy = false
        }
    }
}
