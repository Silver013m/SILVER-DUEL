package com.silver.duel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Black = Color(0xFF090909)
private val Panel = Color(0xFF191510)
private val Gold = Color(0xFFD4AF37)
private val Cream = Color(0xFFF2E8CF)

data class DuelCard(val name: String, val cost: Int, val power: Int, val type: String, val text: String) {
    val rarity: String
        get() = when (name) {
            "رستم دستان", "آنوبیس" -> "افسانه‌ای"
            "سیمرغ افسانه‌ای", "امپراتور", "ابوالهول", "مار آشوب" -> "حماسی"
            "فرمانده شاهنشاهی", "فیل جنگی", "آتش مقدس", "ژنرال افسانه‌ای", "ایزیس", "خشم رع" -> "نادر"
            "سواره‌نظام سنگین", "شاهزاده پارسی", "گارد امپراتوری", "منجنیق جنگی", "عقاب امپراتوری", "کاهن اسرارآمیز", "مومیایی نفرین‌شده", "فرعون بزرگ" -> "غیرمعمول"
            else -> "معمولی"
        }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SilverDuelApp() }
    }
}

@Composable
fun SilverDuelApp() {
    val cards = remember { CardCatalog.cards }
    var screen by remember { mutableStateOf("home") }
    var civilization by remember { mutableStateOf("ایران باستان") }
    var playerHp by remember { mutableIntStateOf(30) }
    var enemyHp by remember { mutableIntStateOf(30) }
    var energy by remember { mutableIntStateOf(3) }
    var turn by remember { mutableIntStateOf(1) }
    var shield by remember { mutableIntStateOf(0) }
    var nextCardBonus by remember { mutableIntStateOf(0) }
    var burnDamage by remember { mutableIntStateOf(0) }
    var burnTurns by remember { mutableIntStateOf(0) }
    var enemyIntent by rememberSaveable { mutableStateOf("آماده‌سازی") }
    val initialEnemyDeck = remember { cards.shuffled() }
    var enemyHand by remember { mutableStateOf(initialEnemyDeck.take(5)) }
    var enemyDrawPile by remember { mutableStateOf(initialEnemyDeck.drop(5)) }
    var enemyDiscardPile by remember { mutableStateOf(emptyList<DuelCard>()) }
    var enemyEnergy by rememberSaveable { mutableIntStateOf(3) }
    var enemyShield by rememberSaveable { mutableIntStateOf(0) }
    var enemyNextBonus by rememberSaveable { mutableIntStateOf(0) }
    var enemyBurnDamage by rememberSaveable { mutableIntStateOf(0) }
    var enemyBurnTurns by rememberSaveable { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("تمدن خود را انتخاب کن و وارد نبرد شو.") }
    val initialPlayerDeck = remember { cards.shuffled() }
    var hand by remember { mutableStateOf(initialPlayerDeck.take(5)) }
    var playerDrawPile by remember { mutableStateOf(initialPlayerDeck.drop(5)) }
    var playerDiscardPile by remember { mutableStateOf(emptyList<DuelCard>()) }
    var campaignUnlocked by rememberSaveable { mutableIntStateOf(1) }
    var campaignMission by rememberSaveable { mutableIntStateOf(1) }
    var campaignMode by remember { mutableStateOf(false) }
    var coins by rememberSaveable { mutableIntStateOf(100) }
    var upgradeData by rememberSaveable { mutableStateOf("") }
    var clearedMissions by rememberSaveable { mutableStateOf("") }

    fun resetCardPiles() {
        val playerShuffled = cards.shuffled()
        val enemyShuffled = cards.shuffled()
        hand = playerShuffled.take(5).map { applyCardUpgrade(it, upgradeData) }
        playerDrawPile = playerShuffled.drop(5)
        playerDiscardPile = emptyList()
        enemyHand = enemyShuffled.take(5)
        enemyDrawPile = enemyShuffled.drop(5)
        enemyDiscardPile = emptyList()
    }

    fun drawPlayerCard(): DuelCard? {
        if (playerDrawPile.isEmpty() && playerDiscardPile.isNotEmpty()) {
            playerDrawPile = playerDiscardPile.shuffled()
            playerDiscardPile = emptyList()
        }
        val baseCard = playerDrawPile.firstOrNull() ?: return null
        playerDrawPile = playerDrawPile.drop(1)
        return applyCardUpgrade(baseCard, upgradeData)
    }

    fun drawEnemyCard(): DuelCard? {
        if (enemyDrawPile.isEmpty() && enemyDiscardPile.isNotEmpty()) {
            enemyDrawPile = enemyDiscardPile.shuffled()
            enemyDiscardPile = emptyList()
        }
        val card = enemyDrawPile.firstOrNull() ?: return null
        enemyDrawPile = enemyDrawPile.drop(1)
        return card
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Black, surface = Panel)) {
        Column(Modifier.fillMaxSize().background(Black).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("SILVER DUEL", color = Gold, fontSize = 30.sp, fontWeight = FontWeight.Black)
            Text("THE AGE OF ANCIENT WARRIORS", color = Cream, fontSize = 10.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(24.dp))
            when (screen) {
                "home" -> {
                    Text("نبرد تمدن‌های باستانی", color = Cream, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(20.dp))
                    listOf("کمپین داستانی" to "campaign", "نبرد آزاد" to "civil", "مجموعه کارت‌ها" to "collection", "ارتقای کارت‌ها" to "upgrade", "آنلاین (به‌زودی)" to "online").forEach { (label, target) ->
                        GoldButton(label, Modifier.fillMaxWidth().padding(vertical = 6.dp)) { screen = target }
                    }
                    Spacer(Modifier.weight(1f))
                    Text("نسخه آزمایشی 0.1.0", color = Color.Gray)
                }
                "campaign" -> {
                    Text("کمپین: افسانه سه تمدن", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("مأموریت‌ها را به ترتیب فتح کن و به نبردهای دشوارتر برس.", color = Cream, fontSize = 12.sp)
                    Spacer(Modifier.height(14.dp))
                    val missions = listOf("آزمون جنگجویان", "محاصره دژ باستانی", "نبرد فرماندهان", "دروازه امپراتوری", "افسانه قهرمانان")
                    missions.forEachIndexed { index, title ->
                        val level = index + 1
                        val unlocked = level <= campaignUnlocked
                        GoldButton("${if (unlocked) "مرحله $level" else "🔒 مرحله $level"}  •  $title", Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            if (unlocked) {
                                campaignMission = level; campaignMode = true
                                playerHp = 30; enemyHp = 24 + level * 6; energy = 3; turn = 1; shield = 0; nextCardBonus = 0; burnDamage = 0; burnTurns = 0; enemyIntent = "آماده‌سازی"
                                resetCardPiles(); enemyEnergy = 3; enemyShield = 0; enemyNextBonus = 0; enemyBurnDamage = 0; enemyBurnTurns = 0
                                enemyIntent = describeEnemyIntent(chooseEnemyCard(enemyHand, enemyEnergy, playerHp, enemyHp))
                                message = "مأموریت $level آغاز شد."; screen = "civil"
                            }
                        }
                    }
                    Text("بالاترین مرحله بازشده: $campaignUnlocked از ۵", color = Gold, modifier = Modifier.padding(8.dp))
                    TextButton(onClick = { screen = "home" }) { Text("بازگشت", color = Cream) }
                }
                "civil" -> {
                    Text("انتخاب تمدن", color = Gold, fontSize = 22.sp)
                    listOf("ایران باستان", "امپراتوری روم", "مصر باستان").forEach { name ->
                        GoldButton(name, Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            civilization = name; playerHp = 30; if (!campaignMode) enemyHp = 30; energy = 3; turn = 1; shield = 0; nextCardBonus = 0; burnDamage = 0; burnTurns = 0; enemyIntent = "آماده‌سازی"; resetCardPiles(); enemyEnergy = 3; enemyShield = 0; enemyNextBonus = 0; enemyBurnDamage = 0; enemyBurnTurns = 0; enemyIntent = describeEnemyIntent(chooseEnemyCard(enemyHand, enemyEnergy, playerHp, enemyHp)); screen = "battle"
                        }
                    }
                    TextButton(onClick = { screen = "home" }) { Text("بازگشت", color = Cream) }
                }
                "battle" -> {
                    Text("${if (campaignMode) "مرحله $campaignMission کمپین" else "نبرد آزاد"} • $civilization", color = Gold, fontSize = 17.sp)
                    Text(when (civilization) { "ایران باستان" -> "توان تمدن: حمله‌ها +۱ قدرت"; "امپراتوری روم" -> "توان تمدن: دفاع‌ها +۱ سپر"; else -> "توان تمدن: جادوها +۱ آسیب" }, color = Gold, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    HealthPanel("حریف هوش مصنوعی", enemyHp, if (campaignMode) 24 + campaignMission * 6 else 30)
                    Spacer(Modifier.height(10.dp))
                    HealthPanel("قهرمان تو", playerHp)
                    Text("نوبت $turn  •  انرژی: $energy", color = Gold, fontSize = 18.sp, modifier = Modifier.padding(12.dp))
                    Text(message, color = Cream, fontSize = 13.sp)
                    Text("کارت آماده حریف: $enemyIntent  •  انرژی: $enemyEnergy  •  سپر: $enemyShield", color = Color(0xFF75B9E8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text("کارت‌های دست تو  •  دسته: ${playerDrawPile.size}  •  دورریز: ${playerDiscardPile.size}", color = Gold, fontWeight = FontWeight.Bold)
                    Text("دسته حریف: ${enemyDrawPile.size}  •  دورریز حریف: ${enemyDiscardPile.size}", color = Color.Gray, fontSize = 10.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                        items(hand) { card ->
                            CardTile(card, enabled = energy >= card.cost && playerHp > 0 && enemyHp > 0) {
                                energy -= card.cost
                                val factionBonus = when {
                                    civilization == "ایران باستان" && card.type == "حمله" -> 1
                                    civilization == "مصر باستان" && card.type == "جادو" -> 1
                                    else -> 0
                                }
                                val effectivePower = card.power + nextCardBonus + factionBonus
                                when (card.type) {
                                    "حمله", "جادو" -> {
                                        val pierce = if (card.name == "کماندار پارسی") minOf(enemyShield, 2, effectivePower) else 0
                                        enemyShield -= pierce
                                        val blocked = minOf(enemyShield, (effectivePower - pierce).coerceAtLeast(0))
                                        enemyShield -= blocked
                                        val dealt = effectivePower - blocked
                                        enemyHp = (enemyHp - dealt).coerceAtLeast(0)
                                        message = "${card.name}، $dealt آسیب وارد کرد؛ $pierce سپر را دور زد و $blocked دفع شد."
                                        nextCardBonus = 0
                                        if (card.name in listOf("آتش مقدس", "خشم رع", "کاهن اسرارآمیز", "مومیایی نفرین‌شده", "مار آشوب")) {
                                            burnDamage = maxOf(burnDamage, 2)
                                            burnTurns = maxOf(burnTurns, 2)
                                            message += " اثر آتش/نفرین برای ۲ نوبت فعال شد."
                                        }
                                    }
                                    "دفاع" -> {
                                        val defense = effectivePower + (if (card.name == "دیوار سپرها") 2 else 0) + (if (civilization == "امپراتوری روم") 1 else 0)
                                        shield += defense
                                        nextCardBonus = 0
                                        message = "${defense} واحد سپر فعال شد."
                                    }
                                    "درمان" -> {
                                        val healing = effectivePower + if (card.name == "ایزیس") 2 else 0
                                        playerHp = (playerHp + healing).coerceAtMost(30)
                                        nextCardBonus = 0
                                        message = "${healing} واحد سلامتی بازیابی شد."
                                    }
                                    "ترکیبی" -> {
                                        val blocked = minOf(enemyShield, effectivePower)
                                        enemyShield -= blocked
                                        enemyHp = (enemyHp - (effectivePower - blocked)).coerceAtLeast(0)
                                        playerHp = (playerHp + 3).coerceAtMost(30)
                                        nextCardBonus = 0
                                        message = "${card.name}: حمله و بازیابی ۳ سلامتی."
                                    }
                                    "تقویت" -> {
                                        nextCardBonus += 2
                                        message = "کارت بعدی تو ${nextCardBonus} قدرت اضافه می‌گیرد."
                                    }
                                }
                                hand = hand - card
                                playerDiscardPile = playerDiscardPile + cards.first { it.name == card.name }
                                if (enemyHp == 0) { message = "پیروز شدی! تمدن تو فاتح میدان شد."; if (campaignMode) {
                                    campaignUnlocked = maxOf(campaignUnlocked, (campaignMission + 1).coerceAtMost(5))
                                    if (!clearedMissions.split(",").contains(campaignMission.toString())) {
                                        coins += 50
                                        clearedMissions = listOf(clearedMissions, campaignMission.toString()).filter { it.isNotBlank() }.joinToString(",")
                                        message += "  •  ۵۰ سکه پاداش گرفتی!"
                                    }
                                } }
                                else if (hand.isEmpty()) repeat(5) { drawPlayerCard()?.let { hand = hand + it } }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    GoldButton("پایان نوبت و حمله حریف", Modifier.fillMaxWidth()) {
                        if (enemyHp > 0 && playerHp > 0) {
                            if (enemyBurnDamage > 0 && enemyBurnTurns > 0) {
                                enemyHp = (enemyHp - enemyBurnDamage).coerceAtLeast(0)
                                enemyBurnTurns -= 1
                                message = "آتش/نفرین روی حریف ${enemyBurnDamage} آسیب وارد کرد؛ ${enemyBurnTurns} نوبت باقی ماند."
                                if (enemyBurnTurns == 0) enemyBurnDamage = 0
                            }
                            if (burnDamage > 0 && burnTurns > 0) {
                                val burnBlocked = minOf(enemyShield, burnDamage)
                                enemyShield -= burnBlocked
                                enemyHp = (enemyHp - (burnDamage - burnBlocked)).coerceAtLeast(0)
                                burnTurns -= 1
                                message = "اثر آتش و نفرین ${burnDamage} آسیب وارد کرد؛ $burnTurns نوبت باقی ماند."
                                if (burnTurns == 0) burnDamage = 0
                            }
                            if (enemyHp == 0) {
                                message = "پیروز شدی! اثر ویژه کارت دشمن را از پا درآورد."
                                if (campaignMode) {
                                    campaignUnlocked = maxOf(campaignUnlocked, (campaignMission + 1).coerceAtMost(5))
                                    if (!clearedMissions.split(",").contains(campaignMission.toString())) {
                                        coins += 50
                                        clearedMissions = listOf(clearedMissions, campaignMission.toString()).filter { it.isNotBlank() }.joinToString(",")
                                        message += "  •  ۵۰ سکه پاداش گرفتی!"
                                    }
                                }
                            } else {
                                val announcedCardName = enemyIntent.substringBefore(" (")
                                val enemyCard = enemyHand.firstOrNull { it.name == announcedCardName && it.cost <= enemyEnergy }
                                    ?: chooseEnemyCard(enemyHand, enemyEnergy, playerHp, enemyHp)
                                if (enemyCard != null) {
                                    enemyEnergy -= enemyCard.cost
                                    val power = enemyCard.power + enemyNextBonus
                                    enemyNextBonus = 0
                                    when (enemyCard.type) {
                                        "حمله", "جادو" -> {
                                            val pierce = if (enemyCard.name == "کماندار پارسی") minOf(shield, 2, power) else 0
                                            shield -= pierce
                                            val blocked = minOf(shield, (power - pierce).coerceAtLeast(0))
                                            shield -= blocked
                                            val dealt = power - blocked
                                            playerHp = (playerHp - dealt).coerceAtLeast(0)
                                            message = "حریف کارت ${enemyCard.name} را بازی کرد: $dealt آسیب؛ $pierce سپر را دور زد و $blocked دفع شد."
                                            if (enemyCard.name in listOf("آتش مقدس", "خشم رع", "کاهن اسرارآمیز", "مومیایی نفرین‌شده", "مار آشوب")) {
                                                enemyBurnDamage = maxOf(enemyBurnDamage, 2)
                                                enemyBurnTurns = maxOf(enemyBurnTurns, 2)
                                                message += " اثر آتش/نفرین روی تو فعال شد."
                                            }
                                        }
                                        "دفاع" -> {
                                            enemyShield += power + if (enemyCard.name == "دیوار سپرها") 2 else 0
                                            message = "حریف با ${enemyCard.name}، $power واحد سپر ساخت."
                                        }
                                        "درمان" -> {
                                            enemyHp = (enemyHp + power).coerceAtMost(if (campaignMode) 24 + campaignMission * 6 else 30)
                                            message = "حریف با ${enemyCard.name}، $power سلامتی بازیابی کرد."
                                        }
                                        "ترکیبی" -> {
                                            val blocked = minOf(shield, power)
                                            shield -= blocked
                                            playerHp = (playerHp - (power - blocked)).coerceAtLeast(0)
                                            enemyHp = (enemyHp + 3).coerceAtMost(if (campaignMode) 24 + campaignMission * 6 else 30)
                                            message = "حریف ${enemyCard.name} را بازی کرد: ${power - blocked} آسیب و ۳ درمان."
                                        }
                                        "تقویت" -> {
                                            enemyNextBonus += 2
                                            message = "حریف ${enemyCard.name} را بازی کرد و کارت حمله بعدی‌اش تقویت شد."
                                        }
                                    }
                                    enemyHand = enemyHand - enemyCard
                                    enemyDiscardPile = enemyDiscardPile + enemyCard
                                } else {
                                    val rawDamage = if (playerHp <= 12) Random.nextInt(5, 8) else Random.nextInt(2, 5)
                                    val blocked = minOf(shield, rawDamage)
                                    shield -= blocked
                                    playerHp = (playerHp - (rawDamage - blocked)).coerceAtLeast(0)
                                    message = "حریف حمله پایه انجام داد: ${rawDamage - blocked} آسیب؛ سپر تو $blocked را دفع کرد."
                                }
                                turn += 1
                                energy = (energy + 2).coerceAtMost(10)
                                enemyEnergy = (enemyEnergy + 2).coerceAtMost(10)
                                if (enemyHand.size < 5) drawEnemyCard()?.let { enemyHand = enemyHand + it }
                                if (playerHp == 0) message = "شکست خوردی؛ دوباره تلاش کن."
                                else {
                                    enemyIntent = describeEnemyIntent(chooseEnemyCard(enemyHand, enemyEnergy, playerHp, enemyHp))
                                    message += " نوبت توست."
                                    drawPlayerCard()?.let { drawn ->
                                        if (hand.size < 7) hand = hand + drawn
                                        else playerDiscardPile = playerDiscardPile + cards.first { it.name == drawn.name }
                                    }
                                }
                            }
                        }
                    }
                    TextButton(onClick = { campaignMode = false; screen = "home" }) { Text("خروج از نبرد", color = Cream) }
                    if (playerHp == 0 || enemyHp == 0) GoldButton("نبرد دوباره", Modifier.fillMaxWidth()) { playerHp = 30; enemyHp = if (campaignMode) 24 + campaignMission * 6 else 30; energy = 3; turn = 1; shield = 0; nextCardBonus = 0; burnDamage = 0; burnTurns = 0; enemyIntent = "آماده‌سازی"; resetCardPiles(); enemyEnergy = 3; enemyShield = 0; enemyNextBonus = 0; enemyBurnDamage = 0; enemyBurnTurns = 0; message = "نبرد تازه آغاز شد." }
                }
                "upgrade" -> {
                    Text("کارگاه ارتقای کارت", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("سکه‌ها: $coins  •  هر ارتقا ۳۰ سکه • حداکثر ۳ سطح", color = Gold, fontSize = 12.sp)
                    Text("با پیروزی در هر مأموریت کمپین، ۵۰ سکه دریافت می‌کنی.", color = Cream, fontSize = 11.sp)
                    LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                        items(cards) { card ->
                            val level = upgradeData.split("~").count { it == card.name }
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    .background(Panel, RoundedCornerShape(10.dp))
                                    .border(1.dp, rarityColor(card.rarity), RoundedCornerShape(10.dp))
                                    .padding(9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(card.name, color = Gold, fontWeight = FontWeight.Bold)
                                    Text("قدرت پایه ${card.power}  •  سطح ارتقا $level/3", color = Cream, fontSize = 10.sp)
                                }
                                Button(
                                    onClick = {
                                        if (coins >= 30 && level < 3) {
                                            coins -= 30
                                            upgradeData = if (upgradeData.isBlank()) card.name else "$upgradeData~${card.name}"
                                        }
                                    },
                                    enabled = coins >= 30 && level < 3,
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Black, disabledContainerColor = Color.DarkGray)
                                ) { Text(if (level == 3) "حداکثر" else "ارتقا +۱") }
                            }
                        }
                    }
                    TextButton(onClick = { screen = "home" }) { Text("بازگشت", color = Cream) }
                }
                "collection" -> {
                    Text("مجموعه کارت‌ها", color = Gold, fontSize = 22.sp)
                    Text("۳۰ کارت از سه تمدن • ۵ سطح کمیابی", color = Cream, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf("معمولی", "غیرمعمول", "نادر", "حماسی", "افسانه‌ای").forEach { rarity ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${cards.count { it.rarity == rarity }}", color = rarityColor(rarity), fontWeight = FontWeight.Bold)
                                Text(rarity, color = Cream, fontSize = 8.sp)
                            }
                        }
                    }
                    LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                        items(cards) { card ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    .background(Panel, RoundedCornerShape(10.dp))
                                    .border(1.dp, rarityColor(card.rarity).copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(card.name, color = Gold, fontWeight = FontWeight.Bold)
                                    Text("${card.type} • ${card.rarity}", color = rarityColor(card.rarity), fontSize = 11.sp)
                                }
                                Text("انرژی ${card.cost}  |  قدرت ${card.power + upgradeData.split("~").count { it == card.name }}", color = Cream, fontSize = 10.sp)
                            }
                        }
                    }
                    TextButton(onClick = { screen = "home" }) { Text("بازگشت", color = Cream) }
                }
                else -> {
                    Text("نبرد آنلاین در مرحله بعد با سرور و همگام‌سازی بازیکنان فعال می‌شود.", color = Cream)
                    TextButton(onClick = { screen = "home" }) { Text("بازگشت", color = Gold) }
                }
            }
        }
    }
}

private fun chooseEnemyCard(hand: List<DuelCard>, energy: Int, playerHp: Int, enemyHp: Int): DuelCard? {
    return hand.filter { it.cost <= energy }.maxByOrNull { card ->
        val tactical = when (card.type) {
            "حمله", "جادو" -> 5 + if (playerHp <= 12) 7 else if (playerHp <= 20) 3 else 0
            "دفاع" -> if (enemyHp <= 12) 7 else 0
            "درمان" -> if (enemyHp <= 10) 14 else if (enemyHp <= 18) 9 else -10
            "ترکیبی" -> if (enemyHp <= 20) 8 else 4
            "تقویت" -> if (hand.any { it.type == "حمله" && it.cost <= energy - card.cost }) 5 else -5
            else -> -10
        }
        tactical + card.power - card.cost
    }
}

private fun describeEnemyIntent(card: DuelCard?): String = card?.let { "${it.name} (${it.type})" } ?: "در حال جمع‌آوری انرژی"

private fun chooseEnemyIntent(playerHp: Int, enemyHp: Int, playerShield: Int): String {
    val roll = Random.nextInt(100)
    return when {
        playerHp <= 12 && playerShield < 4 && roll < 65 -> "ضربه سنگین"
        enemyHp <= 10 && roll < 55 -> "دفاع تاکتیکی"
        roll < 35 -> "ضربه سنگین"
        roll < 60 -> "دفاع تاکتیکی"
        else -> "حمله سریع"
    }
}

private fun applyCardUpgrade(card: DuelCard, upgradeData: String): DuelCard {
    val level = upgradeData.split("~").count { it == card.name }.coerceAtMost(3)
    return if (level == 0) card else card.copy(power = card.power + level)
}

private fun rarityColor(rarity: String): Color = when (rarity) {
    "افسانه‌ای" -> Color(0xFFFFD700)
    "حماسی" -> Color(0xFFB47BDE)
    "نادر" -> Color(0xFF4FA3D9)
    "غیرمعمول" -> Color(0xFF62B879)
    else -> Color(0xFFB8B8B8)
}

@Composable
fun GoldButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Black), shape = RoundedCornerShape(12.dp)) { Text(label, fontWeight = FontWeight.Bold) }
}

@Composable
fun HealthPanel(label: String, hp: Int, maxHp: Int = 30) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Cream); Text("$hp / $maxHp", color = Gold, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(progress = { (hp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), color = Gold, trackColor = Color.DarkGray)
    }
}

@Composable
fun CardTile(card: DuelCard, enabled: Boolean, onClick: () -> Unit) {
    val accent = when (card.type) {
        "حمله" -> Color(0xFFC65A45)
        "دفاع" -> Color(0xFF5795B5)
        "درمان" -> Color(0xFF6DAD75)
        "جادو" -> Color(0xFF9B78C9)
        "تقویت" -> Color(0xFFD4AF37)
        else -> Color(0xFFCE9A50)
    }
    val emblem = when (card.type) {
        "حمله" -> "⚔"
        "دفاع" -> "🛡"
        "درمان" -> "✚"
        "جادو" -> "✦"
        "تقویت" -> "♛"
        else -> "☼"
    }
    Column(
        Modifier.width(154.dp).height(222.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF30271B), Color(0xFF100F0D), Color(0xFF070707))))
            .border(2.dp, rarityColor(card.rarity), RoundedCornerShape(15.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("✦ ${card.rarity} ✦", color = rarityColor(card.rarity), fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.size(27.dp).background(Gold, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                Text("${card.cost}", color = Black, fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(5.dp))
        Box(
            Modifier.fillMaxWidth().height(78.dp)
                .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.35f), Color(0xFF17130F))), RoundedCornerShape(8.dp))
                .border(1.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) { Text(emblem, color = accent, fontSize = 42.sp, fontWeight = FontWeight.Black) }
        Spacer(Modifier.height(6.dp))
        Text(card.name, color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1)
        Text(card.type, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(card.text, color = Cream, fontSize = 9.sp, lineHeight = 12.sp, maxLines = 2, minLines = 2)
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("قدرت ${card.power}", color = Cream, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("✧ باستانی", color = Gold, fontSize = 9.sp)
        }
    }
}
