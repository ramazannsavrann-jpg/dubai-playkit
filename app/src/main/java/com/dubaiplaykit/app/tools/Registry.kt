package com.dubaiplaykit.app.tools

import com.dubaiplaykit.app.i18n.loc

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.dubaiplaykit.app.ui.Coral
import com.dubaiplaykit.app.ui.Purple
import com.dubaiplaykit.app.ui.Sun
import com.dubaiplaykit.app.ui.Turquoise

class Category(val name: String, val emoji: String, val color: Color, val blurb: String)

object Cats {
    val chance = Category(loc("Şans ve seçim", "Chance & picks"), "🎲", Turquoise, loc("Çark, yazı tura, şişe", "Wheel, coin flip, bottle"))
    val party = Category(loc("Parti oyunları", "Party games"), "🎉", Coral, loc("Görev, gizli seçim, parmak", "Dares, secret vote, fingers"))
    val players = Category(loc("Oyuncular ve takımlar", "Players & teams"), "👥", Purple, loc("Puan, takım, sıra, eşleşme", "Score, teams, order, pairs"))
    val board = Category(loc("Masa oyunları", "Table games"), "♟️", Sun, loc("Zar, kart, domino, XOX", "Dice, cards, dominoes, tic-tac-toe"))
    val timers = Category(loc("Zamanlayıcılar", "Timers"), "⏳", Color(0xFF4FC3F7), loc("Kum saati geri sayım", "Hourglass countdown"))
    val custom = Category(loc("Kendi oyununu oluştur", "Create your own game"), "🛠️", Color(0xFF9CCC65), loc("Kendi listelerin", "Your own lists"))
    val all: List<Category> = listOf(chance, party, players, board, timers, custom)
}

class ToolDef(
    val id: String,
    val title: String,
    val emoji: String,
    val category: Category,
    val desc: String,
    val short: String = title,
    val content: @Composable () -> Unit
)

/** 22 aracın tamamı burada kayıtlıdır. */
val AllTools: List<ToolDef> = listOf(
    // A. Şans ve rastgele seçim (7)
    ToolDef("bottle", loc("Şişe Çevirme", "Spin the Bottle"), "🍾", Cats.chance, loc("Şişeyi çevir, ağzı kime dönerse o seçilir.", "Spin the bottle; whoever it points at is picked.")) { BottleTool() },
    ToolDef("coin", loc("Yazı Tura", "Coin Flip"), "🪙", Cats.chance, loc("Parayı at; YAZI mı TURA mı?", "Flip the coin: HEADS or TAILS?")) { CoinTool() },
    ToolDef("colorwheel", loc("Renk Çarkı", "Color Wheel"), "🎨", Cats.chance, loc("Çarkı çevir, rastgele bir renk seç.", "Spin the wheel to pick a random color.")) { ColorWheelTool() },
    ToolDef("namewheel", loc("İsim ve Seçenek Çarkı", "Name & Choice Wheel"), "🎡", Cats.chance, loc("Kendi isimlerinle çark oluştur ve çevir.", "Build a wheel with your own names and spin it."), short = loc("İsim Çarkı", "Name Wheel")) { NameWheelTool() },
    ToolDef("randnum", loc("Rastgele Sayı", "Random Number"), "🔢", Cats.chance, loc("İstediğin aralıkta rastgele sayı üret.", "Generate a random number in any range.")) { RandomNumberTool() },
    ToolDef("yesno", loc("Evet / Hayır", "Yes / No"), "❓", Cats.chance, loc("Tek dokunuşla EVET veya HAYIR.", "YES or NO with a single tap.")) { YesNoTool() },
    ToolDef("letter", loc("İsim-Şehir Harf Seçici", "Word Game Letter Picker"), "🔤", Cats.chance, loc("Türk alfabesinden rastgele harf seç.", "Pick a random letter for word games."), short = loc("Harf Seçici", "Letter Picker")) { LetterTool() },
    // B. Zar ve masa oyunları (5) + parti (4)
    ToolDef("dice", loc("Zar Atma", "Dice Roller"), "🎲", Cats.board, loc("1-20 arası standart zar at, toplamı gör.", "Roll 1-20 standard dice and see the total.")) { DiceTool() },
    ToolDef("polydice", loc("Çok Yüzlü Zarlar", "Polyhedral Dice"), "🔷", Cats.board, loc("D4, D6, D8, D10, D12 ve D20 zarları.", "D4, D6, D8, D10, D12 and D20 dice."), short = loc("Çok Yüzlü Zar", "Poly Dice")) { PolyDiceTool() },
    ToolDef("cards", loc("İskambil Destesi", "Deck of Cards"), "🃏", Cats.board, loc("52 kartlık deste: kart çek, tekrarını önle.", "52-card deck: draw cards without repeats.")) { CardsTool() },
    ToolDef("domino", loc("Domino", "Dominoes"), "🁣", Cats.board, loc("Çift altılı domino seti, taş çek.", "Double-six domino set: draw tiles.")) { DominoTool() },
    ToolDef("rps", loc("Taş Kâğıt Makas", "Rock Paper Scissors"), "✂️", Cats.party, loc("Tek veya iki telefonla iki oyunculu oyun.", "Two-player game on one or two phones."), short = loc("Taş Kâğıt Makas", "Rock Paper Scissors")) { RpsTool() },
    ToolDef("xox", loc("XOX", "Tic-Tac-Toe"), "❌", Cats.board, loc("İki kişilik klasik XOX.", "Classic two-player tic-tac-toe.")) { XoxTool() },
    ToolDef("hidden", loc("Gizli Seçim Oyunu", "Secret Vote Game"), "🙈", Cats.party, loc("Herkes gizlice seçer, sonunda birlikte açılır.", "Everyone picks in secret, then all are revealed together."), short = loc("Gizli Seçim", "Secret Vote")) { HiddenChoiceTool() },
    ToolDef("fingers", loc("Tek-Çift / Parmak Oyunu", "Odds & Evens / Fingers"), "🖐️", Cats.party, loc("Tek-çift ve parmak oyunu yardımcısı.", "Helper for odds-and-evens finger games."), short = loc("Tek-Çift", "Odds & Evens")) { FingersTool() },
    // C. Oyuncu ve puan araçları (5)
    ToolDef("score", loc("Puan Sayacı", "Score Counter"), "🏆", Cats.players, loc("Oyuncuların puanını tut.", "Keep track of players' scores.")) { ScoreTool() },
    ToolDef("teams", loc("Takım Oluşturucu", "Team Maker"), "👥", Cats.players, loc("Oyuncuları dengeli takımlara ayır.", "Split players into balanced teams.")) { TeamsTool() },
    ToolDef("order", loc("Oyuncu Sıralayıcı", "Player Order"), "🔀", Cats.players, loc("Oyuncuları rastgele sıraya diz.", "Put players in a random order.")) { OrderTool() },
    ToolDef("pairs", loc("Rastgele Eşleştirme", "Random Pairs"), "🤝", Cats.players, loc("Oyuncuları ikili eşleştir.", "Pair players up at random.")) { PairsTool() },
    ToolDef("tasks", loc("Rastgele Görev", "Random Dare"), "📝", Cats.party, loc("Görev seç; kendi görevlerini ekle.", "Pick a dare; add your own dares.")) { TaskTool() },
    // D. Zamanlayıcı ve kişiselleştirme (2)
    ToolDef("hourglass", loc("Kum Saati Geri Sayım", "Hourglass Countdown"), "⏳", Cats.timers, loc("Süreyi belirle, kum akarken geri say.", "Set the time and count down as the sand falls."), short = loc("Kum Saati", "Hourglass")) { HourglassTool() },
    ToolDef("custom", loc("Kendi Oyununu Oluştur", "Create Your Own Game"), "🛠️", Cats.custom, loc("Kendi isim, seçenek ve görev listelerini kaydet.", "Save your own lists of names, choices and dares."), short = loc("Kendi Oyunum", "My Game")) { CustomGameTool() }
)
