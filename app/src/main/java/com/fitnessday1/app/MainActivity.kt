package com.fitnessday1.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import java.time.format.TextStyle
import java.util.Locale
import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.asImageBitmap
import android.os.Build
import android.speech.RecognizerIntent
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.style.TextAlign
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.time.LocalTime
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

data class Food(val name: String, val serving: String, val kcal: Double, val p: Double, val c: Double, val f: Double,
                val fiber: Double = -1.0, val sugar: Double = -1.0, val sodium: Double = -1.0)
data class Ex(val date: String, val name: String, val min: Int, val kcal: Int)
data class Prof(val male: Boolean = true, val age: String = "", val ht: String = "", val wt: String = "", val act: Int = 1, val aim: Int = 2, val goalWt: String = "")
data class Row(val date: String, val meal: Int, val food: Food, val qty: Double, val ts: Long = 0L) {
    val k get() = food.kcal * qty
    val p get() = food.p * qty
    val c get() = food.c * qty
    val f get() = food.f * qty
    val fiber get() = food.fiber.coerceAtLeast(0.0) * qty
    val sugar get() = food.sugar.coerceAtLeast(0.0) * qty
    val sodium get() = food.sodium.coerceAtLeast(0.0) * qty
}

fun F(n: String, s: String, k: Number, p: Number, c: Number, f: Number, fi: Number = -1, su: Number = -1, so: Number = -1) =
    Food(n, s, k.toDouble(), p.toDouble(), c.toDouble(), f.toDouble(), fi.toDouble(), su.toDouble(), so.toDouble())

val MEALS = listOf("Breakfast", "Lunch", "Dinner", "Snacks")
val BASE = listOf(
    F("White rice, cooked", "1 cup", 205, 4, 45, 0.4), F("Fried rice", "1 cup", 290, 5, 42, 11),
    F("Egg, fried", "1 egg", 90, 6, 0.4, 7), F("Egg, boiled", "1 egg", 78, 6, 0.6, 5),
    F("Oatmeal, cooked", "1 cup", 160, 6, 28, 3), F("Bread, white", "2 slices", 160, 5, 30, 2),
    F("Pandesal", "1 roll", 80, 3, 15, 1), F("Hotdog", "1 piece", 150, 5, 3, 13),
    F("Tocino", "3 pieces", 210, 12, 16, 11), F("Longganisa", "2 pieces", 240, 11, 10, 18),
    F("Corned beef", "100 g", 210, 15, 3, 15), F("Sardines in tomato sauce", "1 can", 190, 18, 5, 10),
    F("Grilled chicken breast", "100 g", 165, 31, 0, 3.6), F("Fried chicken", "1 piece", 320, 25, 10, 20),
    F("Chicken adobo", "1 serving", 330, 28, 5, 22), F("Pork adobo", "1 serving", 380, 22, 5, 30),
    F("Sinigang (pork)", "1 bowl", 280, 20, 12, 17), F("Tinola (chicken soup)", "1 bowl", 220, 22, 8, 11),
    F("Kare-kare", "1 serving", 420, 25, 14, 30), F("Pinakbet", "1 cup", 120, 5, 14, 5),
    F("Mung bean stew", "1 cup", 190, 10, 24, 6), F("Sisig", "1 serving", 400, 25, 6, 30),
    F("Lumpia shanghai", "4 pieces", 220, 8, 18, 13), F("Pancit canton", "1 plate", 380, 12, 55, 12),
    F("Pancit bihon", "1 plate", 320, 12, 48, 9), F("Filipino spaghetti", "1 plate", 450, 15, 60, 17),
    F("Banana", "1 medium", 105, 1.3, 27, 0.4), F("Mango", "1 cup", 100, 1.4, 25, 0.6),
    F("Apple", "1 medium", 95, 0.5, 25, 0.3), F("Milk", "1 cup", 150, 8, 12, 8),
    F("Coffee, 3-in-1", "1 sachet", 70, 1, 13, 1.5), F("Soft drink", "1 can", 140, 0, 35, 0),
    F("Turon", "1 piece", 190, 1, 32, 7), F("Halo-halo", "1 glass", 350, 5, 70, 6),
    F("Mixed salad", "1 cup", 25, 1, 5, 0.2), F("Peanuts", "30 g", 170, 7, 5, 14)
)

val MORE = """
Champorado|1 bowl|260|5|50|4
Arroz caldo|1 bowl|240|12|34|6
Lugaw|1 bowl|160|5|30|2
Tapsilog|1 plate|620|30|65|25
Tosilog|1 plate|650|25|70|27
Longsilog|1 plate|680|22|68|35
Bangsilog|1 plate|640|32|66|26
Spam|2 slices|180|7|2|16
Ensaymada|1 piece|320|6|38|16
Scrambled eggs|2 eggs|200|13|2|15
Omelet|2 eggs|190|13|2|14
Peanut butter|1 tbsp|95|4|3|8
Cheese slice|1 slice|70|4|1|6
Butter|1 tsp|35|0|0|4
Brown rice, cooked|1 cup|215|5|45|1.8
Lechon kawali|100 g|450|25|0|38
Pork BBQ|1 stick|180|12|10|10
Chicken BBQ|1 piece|290|24|8|18
Grilled pork belly|100 g|330|18|0|28
Beef tapa|100 g|200|24|4|9
Bistek|1 serving|310|27|9|18
Roast chicken|1 quarter|330|30|3|22
Pininyahang manok|1 serving|320|24|14|19
Chicken afritada|1 serving|290|24|12|16
Chicken curry|1 serving|340|25|14|21
Menudo|1 serving|330|22|14|20
Caldereta|1 serving|420|26|14|29
Mechado|1 serving|390|26|13|26
Dinuguan|1 serving|250|18|6|17
Pork giniling|1 serving|300|20|8|20
Embutido|1 slice|140|8|6|9
Fried tilapia|1 piece|220|30|0|11
Grilled tilapia|1 piece|130|26|0|3
Fried galunggong|1 piece|150|20|0|7
Fried shrimp|100 g|240|18|10|14
Tuyo|1 piece|90|12|0|4
Tuna, canned in water|1 can|120|26|0|1
Laing|1 cup|230|6|12|18
Ginataang kalabasa|1 cup|180|5|16|11
Chopsuey|1 cup|130|6|12|7
Adobong kangkong|1 cup|110|3|7|8
Bulalo|1 bowl|380|30|8|25
Batchoy|1 bowl|390|20|42|15
Mami|1 bowl|350|18|45|9
Lomi|1 bowl|420|20|50|15
Palabok|1 plate|480|16|60|19
Sotanghon|1 plate|340|14|50|9
Siopao|1 piece|300|11|42|9
Siomai|4 pieces|180|9|14|9
Fish balls|5 pieces|110|5|16|3
Kwek-kwek|5 pieces|230|8|18|14
Banana cue|1 stick|240|1|45|7
Camote cue|1 stick|220|1|40|7
Puto|1 piece|90|2|18|1
Kutsinta|1 piece|80|1|18|0.5
Suman|1 piece|170|2|36|2
Biko|1 piece|210|3|42|4
Leche flan|1 slice|220|5|30|9
Mais con yelo|1 glass|240|3|52|3
Taho|1 cup|160|7|28|3
Buko juice|1 cup|45|0.5|11|0
Sago't gulaman|1 glass|140|0|35|0
Calamansi juice|1 glass|60|0|15|0
Burger|1 piece|300|15|30|14
French fries|1 medium|380|4|48|19
Pizza|1 slice|285|12|36|10
Instant noodles|1 pack|380|8|52|16
Milk tea|1 medium|350|2|65|9
Chocolate bar|1 bar|230|3|26|13
Crackers|4 pieces|120|2|20|4
Potato chips|1 small pack|150|2|15|10
Ice cream|1 scoop|140|2|16|7
Orange|1 medium|62|1|15|0.2
Watermelon|1 cup|45|1|11|0.2
Papaya|1 cup|60|1|15|0.2
Pineapple|1 cup|80|1|22|0.2
Grapes|1 cup|100|1|27|0.2
Guava|1 piece|40|1|9|0.5
Boiled sweet potato|1 medium|115|2|27|0.1
Corn on the cob|1 ear|90|3|19|1
Fried tofu|100 g|190|12|4|14
Plain yogurt|1 cup|150|8|11|8
Whey protein shake|1 scoop|120|24|3|1.5
Protein bar|1 bar|200|20|22|7
Almonds|30 g|170|6|6|15
Avocado|half|160|2|9|15
Egg whites|3 whites|50|11|0.6|0
Cooking oil|1 tbsp|120|0|0|14
Sugar|1 tsp|16|0|4|0
Nilagang baka|1 bowl|300|28|15|14|3|4|700
Sinigang na hipon|1 bowl|180|18|10|7|2|3|800
Sinampalukang manok|1 bowl|240|22|9|13|2|3|750
Paksiw na isda|1 serving|200|24|4|9|1|2|900
Pesang isda|1 bowl|160|22|6|5|1|2|650
Ginataang gulay|1 cup|200|5|14|14|4|4|450
Ginisang ampalaya|1 cup|110|5|8|7|3|3|480
Ginisang sayote|1 cup|90|3|9|5|2|3|400
Tortang talong|1 piece|170|8|8|12|3|4|380
Tortang giniling|1 piece|230|14|6|16|1|2|500
Ukoy|3 pieces|260|9|24|15|2|2|420
Crispy pata|100 g|420|24|0|36|0|0|500
Bagnet|100 g|480|22|0|43|0|0|550
Fried pork chop|1 piece|320|24|8|21|0|0|500
Pork steak|1 serving|300|24|8|19|1|4|700
Hamonado|1 serving|340|20|20|20|0|18|800
Beef pares|1 bowl|480|26|42|22|2|10|1100
Bicol express|1 serving|420|20|8|36|2|3|750
Pork binagoongan|1 serving|440|22|9|36|2|4|1400
Kinilaw|1 serving|150|22|6|4|1|2|600
Grilled squid|100 g|140|22|3|4|0|0|480
Grilled bangus|1 piece|280|30|2|17|0|0|420
Chicken inasal|1 piece|340|28|6|22|0|2|600
Chicken pastel|1 serving|360|20|22|20|3|4|700
Chicken sopas|1 bowl|300|14|34|11|2|5|800
Chicken nuggets|5 pieces|290|14|18|18|1|0|520
Pancit malabon|1 plate|420|18|52|15|3|3|900
Pancit habhab|1 plate|350|10|52|12|3|3|850
Garlic rice|1 cup|260|4|43|8|1|0|250
Arroz a la cubana|1 plate|620|28|62|28|4|10|950
Puto bumbong|2 pieces|220|3|42|4|2|10|60
Palitaw|3 pieces|180|2|32|5|2|10|50
Cassava cake|1 slice|240|3|38|9|2|18|90
Sapin-sapin|1 slice|200|2|40|4|1|18|80
Maja blanca|1 slice|230|3|35|9|1|16|90
Ginataang bilo-bilo|1 bowl|300|3|52|9|3|22|60
Ube halaya|half cup|230|3|40|7|3|24|60
Buko pie|1 slice|340|4|44|17|2|20|200
Spanish bread|1 piece|230|5|35|8|1|14|230
Monay|1 piece|180|5|33|3|1|3|300
Hopia|1 piece|150|3|23|5|1|9|60
Egg pie|1 slice|290|6|30|16|1|16|230
Balut|1 egg|190|14|1|14|0|0|200
Penoy|1 egg|150|12|1|10|0|0|130
Squid balls|5 pieces|120|6|14|4|0|1|380
Chicharon|30 g|160|9|0|13|0|0|370
Brewed coffee, black|1 cup|2|0|0|0|0|0|5
Coffee with milk and sugar|1 cup|90|2|14|3|0|12|35
Green tea|1 cup|2|0|0|0|0|0|2
Orange juice|1 cup|110|2|26|0|0|21|2
Sports drink|500 ml|110|0|28|0|0|26|200
Chocolate malt drink|1 glass|160|5|28|3|1|20|90
Chocolate milk|1 cup|210|8|26|8|1|24|150
Hotdog sandwich|1 piece|330|12|30|18|1|5|900
Shawarma|1 wrap|450|22|40|22|3|5|900
Burger steak with rice|1 plate|610|26|60|28|2|6|1000
Okra, boiled|1 cup|36|3|7|0.2|3|2|8
Kangkong, cooked|1 cup|20|3|3|0.2|2|1|60
String beans, cooked|1 cup|45|3|9|0.3|4|3|6
Cabbage, cooked|1 cup|35|2|8|0.1|3|4|12
Carrots, cooked|1 cup|55|1|13|0.3|4|6|90
Tomato|1 medium|22|1|5|0.2|1.5|3|6
Cucumber|1 cup|16|1|4|0.2|0.5|2|2
Potato, boiled|1 medium|160|4|37|0.2|4|2|10
Pomelo|1 cup|70|1|18|0.1|1|13|1
Jackfruit|1 cup|155|3|40|0.5|3|32|3
Green mango|1 cup|60|1|15|0.4|2|13|2
Strawberries|1 cup|50|1|12|0.5|3|7|2
Chicken thigh, cooked|100 g|210|26|0|11|0|0|90
Lean ground beef|100 g|215|26|0|12|0|0|75
Pork loin|100 g|190|27|0|8|0|0|60
Salmon|100 g|208|20|0|13|0|0|60
Shrimp, boiled|100 g|99|24|0.2|0.3|0|0|111
Cottage cheese|half cup|90|12|4|2.5|0|3|350
Cheddar cheese|1 slice|110|7|0.5|9|0|0.2|180
Lentils, cooked|1 cup|230|18|40|0.8|16|4|4
Black beans, cooked|1 cup|225|15|41|1|15|0.6|1
Chickpeas, cooked|1 cup|270|15|45|4|12|8|11
Quinoa, cooked|1 cup|220|8|39|3.5|5|2|13
Whole wheat bread|1 slice|80|4|14|1|2|1.5|150
Pasta, cooked|1 cup|220|8|43|1.3|2.5|1|1
Corn flakes|1 cup|100|2|24|0.2|1|3|200
Granola|half cup|220|5|36|7|3|12|10
""".lines().filter { it.isNotBlank() }.map { l -> val x = l.split("|"); F(x[0], x[1], x[2].toDouble(), x[3].toDouble(), x[4].toDouble(), x[5].toDouble(), x.getOrNull(6)?.toDouble() ?: -1.0, x.getOrNull(7)?.toDouble() ?: -1.0, x.getOrNull(8)?.toDouble() ?: -1.0) }
val FOODS = BASE + MORE

val ALIAS = mapOf("kanin" to "rice", "manok" to "chicken", "baboy" to "pork", "baka" to "beef", "isda" to "fish", "itlog" to "egg",
    "gulay" to "vegetable", "prutas" to "fruit", "gatas" to "milk", "tinapay" to "bread", "pansit" to "pancit", "kape" to "coffee")

fun matchScore(name: String, q: String): Int {
    val n = name.lowercase()
    val words = q.lowercase().split(" ", ",").filter { it.isNotBlank() }
    if (words.isEmpty()) return 1
    var score = 0
    for (w in words) {
        val alt = ALIAS[w]
        if (!(n.contains(w) || (alt != null && n.contains(alt)))) return 0
        score += if (n.startsWith(w) || n.contains(" $w") || (alt != null && (n.startsWith(alt) || n.contains(" $alt")))) 2 else 1
    }
    return score
}

fun fmtTime(ts: Long): String = java.time.Instant.ofEpochMilli(ts).atZone(java.time.ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
fun autoMeal() = when (LocalTime.now().hour) { in 0..10 -> 0; in 11..14 -> 1; in 15..16 -> 3; in 17..21 -> 2; else -> 3 }

const val APP_VERSION = "1.9"

val PRIVACY_TEXT = """Your data stays on your phone. FitnessDay1 has no account and does not send your profile, food logs, weight, notes, or exercise to us or to any server we run.

What is stored on your device: your age, sex, height, weight, goals, activity level, food and exercise logs, notes, reminder settings, and your answers during setup. You can delete everything by clearing the app's storage or uninstalling the app.

Barcode scanning: scanning is done by Google Play services on your phone. When you scan a barcode, the barcode number is sent to Open Food Facts (world.openfoodfacts.org) to look up the product. Their servers may log your IP address. We do not send anything else.

Voice search: if you use the microphone button, your phone's speech recognition service handles the audio under its own privacy policy.

Backups: Export saves a file to a place you choose. Restore reads a file you choose.

Notifications: reminders and calorie alerts are created on your phone. They do not use a server.

Ads and tracking: this version has no ads, analytics, or tracking. If that changes, this policy will be updated first.

Age: the app is for people 18 and older.

Contact: zebulljar@gmail.com"""

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutSheet(close: () -> Unit) {
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxHeight(0.92f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("About FitnessDay1", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("Version $APP_VERSION", style = MaterialTheme.typography.bodySmall)
            Text("Health disclaimer", style = MaterialTheme.typography.titleMedium)
            Text("FitnessDay1 gives estimates for general information only. It is not medical advice and does not diagnose or treat any condition. Calorie and nutrient values are approximate. Talk to a doctor or registered dietitian before changing your diet or exercise, especially if you are pregnant, have a medical condition, or have a history of disordered eating. Stop and get help if you feel unwell.")
            Text("Privacy policy", style = MaterialTheme.typography.titleMedium)
            Text(PRIVACY_TEXT)
            Text("Data sources", style = MaterialTheme.typography.titleMedium)
            Text("Barcode product data comes from Open Food Facts (openfoodfacts.org), available under the Open Database License (ODbL). Other food values are estimates.")
        }
    }
}

fun nv(v: Double, u: String) = if (v < 0) "–" else "${v.roundToInt()} $u"

@Composable
fun NutRow(label: String, v: Double, goal: Double, unit: String, limit: Boolean) {
    val over = limit && v > goal
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.width(64.dp), fontSize = 13.sp)
        LinearProgressIndicator(progress = { (v / goal).toFloat().coerceIn(0f, 1f) }, color = if (over) Color(0xFFFF8A65) else MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)))
        Text("${v.roundToInt()}/${goal.roundToInt()} $unit", Modifier.width(96.dp), textAlign = TextAlign.End, fontSize = 12.sp)
    }
}

@Composable
fun RemindersCard() {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Reminders", style = MaterialTheme.typography.titleMedium)
        Reminders.NAMES.forEachIndexed { i, n ->
            key(tick) {
                val on = Reminders.on(ctx, i); val h = Reminders.hour(ctx, i); val m = Reminders.min(ctx, i)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(n, Modifier.weight(1f))
                    TextButton({ android.app.TimePickerDialog(ctx, { _, hh, mm -> Reminders.set(ctx, i, on, hh, mm); tick++ }, h, m, false).show() }) {
                        Text("%d:%02d %s".format(if (h % 12 == 0) 12 else h % 12, m, if (h < 12) "AM" else "PM"))
                    }
                    Switch(on, { v ->
                        if (v && Build.VERSION.SDK_INT >= 33) perm.launch(Manifest.permission.POST_NOTIFICATIONS)
                        Reminders.set(ctx, i, v, h, m); tick++
                    })
                }
            }
        }
        var warnOn by remember { mutableStateOf(ctx.getSharedPreferences("reminders", 0).getBoolean("warn", true)) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Alert me when I pass my calorie limit", Modifier.weight(1f))
            Switch(warnOn, { warnOn = it; ctx.getSharedPreferences("reminders", 0).edit().putBoolean("warn", it).apply() })
        }
        Text("Allow notifications for this app so reminders can show.", style = MaterialTheme.typography.bodySmall)
    } }
}

fun Food.js() = JSONObject().put("n", name).put("s", serving).put("k", kcal).put("p", p).put("c", c).put("f", f).put("fi", fiber).put("su", sugar).put("so", sodium)
fun JSONObject.food() = Food(getString("n"), getString("s"), getDouble("k"), getDouble("p"), getDouble("c"), getDouble("f"), optDouble("fi", -1.0), optDouble("su", -1.0), optDouble("so", -1.0))

fun JSONObject.dmap(k: String, m: MutableMap<String, Double>) { optJSONObject(k)?.let { w -> w.keys().forEach { m[it] = w.getDouble(it) } } }

class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("fitnessday1", 0)
    var goal by mutableIntStateOf(2000)
    var setup by mutableStateOf(false)
    var theme by mutableIntStateOf(0)
    var imperial by mutableStateOf(false)
    var fastStart by mutableLongStateOf(0L)
    val notes = mutableStateMapOf<String, String>()
    val answers = mutableStateMapOf<String, String>()
    val specials = mutableStateListOf<String>()
    var prof by mutableStateOf(Prof())
    val rows = mutableStateListOf<Row>()
    val ex = mutableStateListOf<Ex>()
    val custom = mutableStateListOf<Food>()
    val favs = mutableStateListOf<String>()
    val water = mutableStateMapOf<String, Int>()
    val weights = mutableStateMapOf<String, Double>()
    val waists = mutableStateMapOf<String, Double>()

    init { load(sp.getString("d", "{}")!!) }

    fun load(str: String) {
        runCatching {
            val o = JSONObject(str)
            rows.clear(); ex.clear(); custom.clear(); favs.clear(); water.clear(); weights.clear(); waists.clear(); notes.clear(); answers.clear(); specials.clear()
            goal = o.optInt("goal", 2000); setup = o.optBoolean("setup", false); theme = o.optInt("theme", 0); imperial = o.optBoolean("imp", false); fastStart = o.optLong("fast", 0L)
            o.optJSONObject("notes")?.let { w -> w.keys().forEach { notes[it] = w.getString(it) } }
            o.optJSONObject("answers")?.let { w -> w.keys().forEach { answers[it] = w.getString(it) } }
            o.optJSONArray("sp")?.let { a -> for (i in 0 until a.length()) specials.add(a.getString(i)) }
            o.optJSONObject("prof")?.let { prof = Prof(it.getBoolean("male"), it.getString("age"), it.getString("ht"), it.getString("wt"), it.getInt("act"), it.getInt("aim"), it.optString("goalWt", "")) }
            o.optJSONArray("rows")?.let { a -> for (i in 0 until a.length()) { val r = a.getJSONObject(i)
                rows.add(Row(r.getString("d"), r.getInt("m"), r.getJSONObject("x").food(), r.getDouble("q"), r.optLong("t", 0L))) } }
            o.optJSONArray("ex")?.let { a -> for (i in 0 until a.length()) { val r = a.getJSONObject(i)
                ex.add(Ex(r.getString("d"), r.getString("n"), r.getInt("m"), r.getInt("k"))) } }
            o.optJSONArray("custom")?.let { a -> for (i in 0 until a.length()) custom.add(a.getJSONObject(i).food()) }
            o.optJSONArray("favs")?.let { a -> for (i in 0 until a.length()) favs.add(a.getString(i)) }
            o.optJSONObject("water")?.let { w -> w.keys().forEach { water[it] = w.getInt(it) } }
            o.dmap("weights", weights); o.dmap("waists", waists)
        }
    }

    fun json(): String = JSONObject().put("goal", goal).put("setup", setup).put("theme", theme).put("imp", imperial).put("fast", fastStart).put("notes", JSONObject(notes.toMap())).put("answers", JSONObject(answers.toMap())).put("sp", JSONArray(specials.toList()))
        .put("prof", JSONObject().put("male", prof.male).put("age", prof.age).put("ht", prof.ht).put("wt", prof.wt).put("act", prof.act).put("aim", prof.aim).put("goalWt", prof.goalWt))
        .put("rows", JSONArray(rows.map { JSONObject().put("d", it.date).put("m", it.meal).put("q", it.qty).put("t", it.ts).put("x", it.food.js()) }))
        .put("ex", JSONArray(ex.map { JSONObject().put("d", it.date).put("n", it.name).put("m", it.min).put("k", it.kcal) }))
        .put("custom", JSONArray(custom.map { it.js() })).put("favs", JSONArray(favs.toList()))
        .put("water", JSONObject(water.toMap())).put("weights", JSONObject(weights.toMap())).put("waists", JSONObject(waists.toMap())).toString()

    fun save() { sp.edit().putString("d", json()).apply() }
    fun weightKg() = weights.maxByOrNull { it.key }?.value ?: prof.wt.toDoubleOrNull() ?: 65.0
    fun streak(): Int {
        val days = rows.map { it.date }.toSet(); var d = LocalDate.now(); var n = 0
        if (d.toString() !in days) d = d.minusDays(1)
        while (d.toString() in days) { n++; d = d.minusDays(1) }
        return n
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(applicationContext)
        setContent {
            val dark = when (store.theme) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
            val scheme = if (dark) darkColorScheme(primary = Color(0xFF8DBB0A), onPrimary = Color(0xFF0A0C0D),
                background = Color(0xFF0A0C0D), surface = Color(0xFF0A0C0D), surfaceVariant = Color(0xFF16191B), surfaceContainerHighest = Color(0xFF16191B))
            else lightColorScheme(primary = Color(0xFF5E8200), secondary = Color(0xFF8DBB0A),
                background = Color(0xFFF3F5F0), surface = Color(0xFFF3F5F0), surfaceVariant = Color.White, surfaceContainerHighest = Color.White)
            MaterialTheme(colorScheme = scheme, shapes = Shapes(medium = RoundedCornerShape(22.dp), large = RoundedCornerShape(28.dp))) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { App(store) }
            }
        }
    }
}

@Composable
fun Tile(emoji: String, label: String, color: Color, click: () -> Unit) {
    Column(Modifier.width(72.dp).clickable { click() }, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(color), contentAlignment = Alignment.Center) { Text(emoji, fontSize = 26.sp) }
        Text(label, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(top = 4.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(s: Store) {
    var tab by remember { mutableIntStateOf(0) }
    var day by remember { mutableStateOf(LocalDate.now()) }
    var menu by remember { mutableStateOf(false) }
    var addMeal by remember { mutableIntStateOf(-1) }
    var exSheet by remember { mutableStateOf(false) }
    var dlg by remember { mutableIntStateOf(0) }
    var txt by remember { mutableStateOf("") }
    var goalType by remember { mutableIntStateOf(0) }
    var quick by remember { mutableStateOf(false) }
    var sug by remember { mutableStateOf(false) }
    var share by remember { mutableStateOf(false) }
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(s.setup) { if (s.setup && Build.VERSION.SDK_INT >= 33) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS) }
    if (!s.setup) { Box(Modifier.statusBarsPadding().navigationBarsPadding()) { Onboarding(s) }; return }
    val items = listOf(0 to ("Dashboard" to Icons.Default.Home), 1 to ("Log" to Icons.Default.Edit), -1 to ("" to Icons.Default.Add),
        2 to ("Goals" to Icons.Default.Star), 3 to ("Me" to Icons.Default.Person))
    Scaffold(bottomBar = {
        Box(contentAlignment = Alignment.TopCenter) {
            NavigationBar {
                items.forEach { (i, t) ->
                    if (i < 0) Spacer(Modifier.weight(1f))
                    else NavigationBarItem(tab == i, { tab = i }, { Icon(t.second, null) }, label = { Text(t.first, maxLines = 1, fontSize = 11.sp) })
                }
            }
            FloatingActionButton({ menu = true }, Modifier.offset(y = (-14).dp), shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) { Icon(Icons.Default.Add, "Log") }
        }
    }) { p ->
        Box(Modifier.padding(p).statusBarsPadding()) { when (tab) { 0 -> Dashboard(s); 1 -> Diary(s, day) { day = it }; 2 -> Progress(s); else -> Profile(s) } }
    }
    if (menu) ModalBottomSheet(onDismissRequest = { menu = false }) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button({ menu = false; quick = true; addMeal = autoMeal() }, Modifier.fillMaxWidth()) { Text("⚡ Quick add calories") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton({ menu = false; sug = true }, Modifier.weight(1f)) { Text("🤔 What to eat?", maxLines = 1) }
                OutlinedButton({ menu = false; share = true }, Modifier.weight(1f)) { Text("📤 Share my day", maxLines = 1) }
            }
            Text("Health", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tile("⚖️", "Weight", Color(0xFF3B82F6)) { menu = false; txt = ""; dlg = 1 }
                Tile("📝", "Note", Color(0xFF8B5CF6)) { menu = false; txt = s.notes[day.toString()] ?: ""; dlg = 2 }
                Tile("🎯", "New goal", Color(0xFF65A30D)) { menu = false; txt = ""; goalType = 0; dlg = 3 }
            }
            Text("Food and exercise", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MEALS.forEachIndexed { i, m ->
                    Tile(listOf("🌅", "☀️", "🌙", "🍎")[i], m, listOf(Color(0xFFF59E0B), Color(0xFF06B6D4), Color(0xFF6366F1), Color(0xFFEC4899))[i]) { menu = false; addMeal = i }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tile("🏃", "Exercise", Color(0xFF10B981)) { menu = false; exSheet = true }
                Tile("💧", "Water", Color(0xFF38BDF8)) { val k = day.toString(); s.water[k] = minOf(8, (s.water[k] ?: 0) + 1); s.save(); menu = false }
            }
        }
    }
    if (addMeal >= 0) AddSheet(s, addMeal, day.toString(), if (quick) 2 else 0) { addMeal = -1; quick = false }
    if (exSheet) ExerciseSheet(s, day.toString()) { exSheet = false }
    if (sug) SuggestSheet(s, day.toString()) { sug = false }
    if (share) ShareSheet(s, day.toString()) { share = false }
    if (dlg > 0) AlertDialog(onDismissRequest = { dlg = 0 },
        title = { Text(when (dlg) { 1 -> "Log weight"; 2 -> "Note"; else -> "New goal" }) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (dlg == 3) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(goalType == 0, { goalType = 0 }, { Text("Daily calories") }); FilterChip(goalType == 1, { goalType = 1 }, { Text("Goal weight") }) }
            if (dlg == 2) OutlinedTextField(txt, { txt = it }, Modifier.fillMaxWidth(), placeholder = { Text("How did today go?") })
            else Num(txt, if (dlg == 1) (if (s.imperial) "Weight (lb)" else "Weight (kg)") else if (goalType == 0) "Calories per day" else "Goal weight (kg)", Modifier.fillMaxWidth()) { txt = it }
        } },
        confirmButton = { TextButton({
            when (dlg) {
                1 -> txt.toDoubleOrNull()?.takeIf { it > 0 }?.let { s.weights[LocalDate.now().toString()] = it / (if (s.imperial) 2.20462 else 1.0) }
                2 -> s.notes[day.toString()] = txt
                else -> if (goalType == 0) txt.toIntOrNull()?.takeIf { it in 800..6000 }?.let { s.goal = it }
                        else txt.toDoubleOrNull()?.takeIf { it > 0 }?.let { s.prof = s.prof.copy(goalWt = it.toString()) }
            }
            s.save(); dlg = 0 }) { Text("Save") } },
        dismissButton = { TextButton({ dlg = 0 }) { Text("Cancel") } })
}

@Composable
fun CalBar(s: Store, key: String, k: Double, burned: Int, left: Int) {
    val special = key in s.specials
    val over = left < 0 && !special
    Card(Modifier.fillMaxWidth(), border = if (over) BorderStroke(2.dp, Color(0xFFFF5252)) else if (special) BorderStroke(2.dp, Color(0xFFFFC857)) else null) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (over) Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, "Over limit", tint = Color(0xFFFF5252), modifier = Modifier.size(28.dp))
                Text("  Over your limit by ${abs(left)} kcal", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
            }
            if (special) Text("🎉 Special day. Enjoy it! Tomorrow is a fresh start.", fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${abs(left)}", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                Text(if (left < 0) " kcal over" else " kcal left", Modifier.padding(bottom = 6.dp).weight(1f))
                val st = s.streak(); if (st > 0) Text("🔥 $st", fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = { (k / (s.goal + burned)).toFloat().coerceIn(0f, 1f) },
                color = if (over) Color(0xFFFF8A65) else MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)))
            Row { Text("Goal ${s.goal}", Modifier.weight(1f)); Text("Food ${k.roundToInt()}", Modifier.weight(1f)); Text("Exercise +$burned") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🎉 Special day (fiesta, birthday, Pasko)", Modifier.weight(1f), fontSize = 13.sp)
                Switch(special, { if (it) s.specials.add(key) else s.specials.remove(key); s.save() })
            }
            if (special) Text("Over-limit alerts are paused for this day.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

fun suggest(s: Store, rem: Double): List<List<Food>> {
    val all = (s.custom + FOODS).distinct()
    val staples = all.filter { it.name in listOf("White rice, cooked", "Garlic rice", "Brown rice, cooked", "Pandesal", "Oatmeal, cooked") }
    val mains = all.filter { it.p >= 12 && it.kcal in 120.0..(rem - 100) }
    val pairs = mains.flatMap { m -> staples.map { st -> listOf(m, st) } }
        .filter { l -> l.sumOf { it.kcal } <= rem && l.sumOf { it.kcal } >= rem * 0.5 }
        .sortedByDescending { l -> l.sumOf { it.p } / l.sumOf { it.kcal } }
        .distinctBy { it[0].name }.take(3)
    val singles = all.filter { it.kcal in 60.0..rem && it.kcal >= rem * 0.2 && it.p >= 5 }
        .sortedByDescending { it.p / it.kcal }.take(3).map { listOf(it) }
    return pairs + singles
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuggestSheet(s: Store, date: String, close: () -> Unit) {
    val ctx = LocalContext.current
    val meal = autoMeal()
    val rows = s.rows.filter { it.date == date }
    val rem = s.goal + s.ex.filter { it.date == date }.sumOf { it.kcal } - rows.sumOf { it.k }
    val pLeft = (s.goal * 0.2 / 4 - rows.sumOf { it.p }).coerceAtLeast(0.0)
    val list = remember(rem) { suggest(s, rem) }
    ModalBottomSheet(onDismissRequest = close) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("What should I eat? 🤔", style = MaterialTheme.typography.titleLarge)
            Text("${rem.roundToInt()} kcal left · about ${pLeft.roundToInt()} g protein to go (adds to ${MEALS[meal]})", style = MaterialTheme.typography.bodySmall)
            if (rem < 100 || list.isEmpty()) Text("You are close to your limit. Water, tea, or a few vegetables are light choices.")
            list.forEach { l ->
                Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(l.joinToString(" + ") { it.name }, fontWeight = FontWeight.Bold)
                        Text("${l.sumOf { it.kcal }.roundToInt()} kcal · ${l.sumOf { it.p }.roundToInt()} g protein", style = MaterialTheme.typography.bodySmall)
                    }
                    Button({
                        val now = System.currentTimeMillis()
                        l.forEach { s.rows.add(Row(date, meal, it, 1.0, now)) }
                        s.save(); warnIfOver(ctx, s); close()
                    }) { Text("Add") }
                } }
            }
            Text("Ideas based on your remaining calories. Estimates only, not medical advice.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

fun AndroidCanvas.txt(t: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = false, align: Paint.Align = Paint.Align.CENTER) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.color = color; p.textSize = size; p.textAlign = align
    p.typeface = if (bold) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT
    drawText(t, x, y, p)
}

fun makeCard(ctx: Context, s: Store, date: String, macros: Boolean, water: Boolean, weight: Boolean): Bitmap {
    val w = 1080; val h = 1350
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val lime = 0xFF8DBB0A.toInt(); val white = 0xFFFFFFFF.toInt(); val soft = 0xB3FFFFFF.toInt()
    val amber = 0xFFFFC857.toInt(); val orange = 0xFFFF8A65.toInt(); val teal = 0xFF5EEAD4.toInt()
    p.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), 0xFF0B0D0E.toInt(), 0xFF1B2A06.toInt(), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p); p.shader = null
    val rows = s.rows.filter { it.date == date }
    val eaten = rows.sumOf { it.k }
    val goal = s.goal + s.ex.filter { it.date == date }.sumOf { it.kcal }
    val left = (goal - eaten).roundToInt()
    val special = date in s.specials
    val nm = s.answers["name"]?.takeIf { it.isNotBlank() }
    val accent = if (special) amber else if (left < 0) orange else lime
    val nf = java.text.NumberFormat.getIntegerInstance(Locale.US)
    // header bar with the wordmark
    p.color = 0xFF030305.toInt(); c.drawRoundRect(RectF(60f, 60f, 1020f, 150f), 45f, 45f, p)
    val wm = BitmapFactory.decodeResource(ctx.resources, R.drawable.wordmark)
    val wh = 40f; val ww = wh * wm.width / wm.height
    val bp = Paint(Paint.ANTI_ALIAS_FLAG); bp.isFilterBitmap = true
    c.drawBitmap(wm, null, RectF(100f, 85f, 100f + ww, 85f + wh), bp)
    c.txt(LocalDate.parse(date).format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH)), 980f, 118f, 32f, soft, false, Paint.Align.RIGHT)
    c.txt(if (nm != null) "$nm's day" else "My day", w / 2f, 255f, 72f, white, true)
    // soft glow, ring, and numbers
    val cx = 540f; val cy = 570f
    p.shader = android.graphics.RadialGradient(cx, cy, 330f, (accent and 0x00FFFFFF) or 0x30000000, accent and 0x00FFFFFF, Shader.TileMode.CLAMP)
    c.drawCircle(cx, cy, 330f, p); p.shader = null
    p.color = 0x14FFFFFF; c.drawCircle(cx, cy, 190f, p)
    val rect = RectF(cx - 210f, cy - 210f, cx + 210f, cy + 210f)
    p.style = Paint.Style.STROKE; p.strokeWidth = 44f; p.strokeCap = Paint.Cap.ROUND
    p.color = 0x33FFFFFF; c.drawArc(rect, -90f, 360f, false, p)
    p.color = accent; c.drawArc(rect, -90f, 360f * (eaten / goal).toFloat().coerceIn(0.01f, 1f), false, p)
    p.style = Paint.Style.FILL
    c.txt(nf.format(eaten.roundToInt()), cx, cy + 20f, 104f, white, true)
    c.txt("kcal eaten", cx, cy + 72f, 34f, soft)
    c.txt("goal ${nf.format(goal)}", cx, cy + 118f, 32f, soft)
    // status pill
    val status = if (special) "🎉 Special day. Enjoy!" else if (left >= 0) "${nf.format(left)} kcal left" else "${nf.format(-left)} kcal over today"
    val sp = Paint(Paint.ANTI_ALIAS_FLAG); sp.textSize = 50f; sp.typeface = android.graphics.Typeface.DEFAULT_BOLD
    val pw = sp.measureText(status) + 100f
    p.color = (accent and 0x00FFFFFF) or 0x2A000000
    c.drawRoundRect(RectF(540f - pw / 2f, 835f, 540f + pw / 2f, 925f), 45f, 45f, p)
    c.txt(status, 540f, 898f, 50f, accent, true)
    // stats panel
    val stats = mutableListOf("${s.streak()}" to "day streak")
    if (water) stats.add("${s.water[date] ?: 0}/8" to "glasses of water")
    if (weight) { val wv = s.weightKg(); stats.add((if (s.imperial) "${(wv * 2.20462).roundToInt()}" else "${"%.1f".format(wv)}") to (if (s.imperial) "lb" else "kg")) }
    p.color = 0x1AFFFFFF; c.drawRoundRect(RectF(60f, 955f, 1020f, 1075f), 36f, 36f, p)
    val cw = 960f / stats.size
    stats.forEachIndexed { i, st ->
        val mx = 60f + cw * i + cw / 2f
        c.txt(st.first, mx, 1022f, 52f, white, true)
        c.txt(st.second, mx, 1058f, 26f, soft)
        if (i > 0) { p.color = 0x22FFFFFF; c.drawRect(60f + cw * i - 1f, 975f, 60f + cw * i + 1f, 1055f, p) }
    }
    // macro bars
    if (macros) {
        val items = listOf(Triple("Protein", rows.sumOf { it.p } to s.goal * 0.2 / 4, orange), Triple("Carbs", rows.sumOf { it.c } to s.goal * 0.5 / 4, teal), Triple("Fat", rows.sumOf { it.f } to s.goal * 0.3 / 9, amber))
        items.forEachIndexed { i, m ->
            val y = 1130f + i * 66f
            c.txt(m.first, 60f, y, 34f, white, false, Paint.Align.LEFT)
            p.color = 0x22FFFFFF; c.drawRoundRect(RectF(250f, y - 24f, 800f, y - 4f), 10f, 10f, p)
            val fr = (m.second.first / m.second.second).toFloat().coerceIn(0.02f, 1f)
            p.color = m.third; c.drawRoundRect(RectF(250f, y - 24f, 250f + 550f * fr, y - 4f), 10f, 10f, p)
            c.txt("${m.second.first.roundToInt()} / ${m.second.second.roundToInt()} g", 1020f, y, 30f, soft, false, Paint.Align.RIGHT)
        }
    }
    c.txt("fitnessday1 · free calorie tracker for Filipino meals", w / 2f, 1325f, 28f, 0x99FFFFFF.toInt())
    return bmp
}

fun shareCard(ctx: Context, bmp: Bitmap) {
    val dir = java.io.File(ctx.cacheDir, "shared").apply { mkdirs() }
    val f = java.io.File(dir, "fitnessday1-day.png")
    f.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = androidx.core.content.FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", f)
    val i = Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, uri)
        .putExtra(Intent.EXTRA_TEXT, "My day on FitnessDay1").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    ctx.startActivity(Intent.createChooser(i, "Share my day"))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareSheet(s: Store, date: String, close: () -> Unit) {
    val ctx = LocalContext.current
    var macros by remember { mutableStateOf(true) }
    var water by remember { mutableStateOf(true) }
    var weight by remember { mutableStateOf(false) }
    val bmp = remember(macros, water, weight) { makeCard(ctx, s, date, macros, water, weight) }
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxHeight(0.95f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Share my day", style = MaterialTheme.typography.titleLarge)
            Image(bmp.asImageBitmap(), "Preview", Modifier.fillMaxWidth().aspectRatio(0.8f).clip(RoundedCornerShape(20.dp)))
            Row(verticalAlignment = Alignment.CenterVertically) { Text("Show macros", Modifier.weight(1f)); Switch(macros, { macros = it }) }
            Row(verticalAlignment = Alignment.CenterVertically) { Text("Show water", Modifier.weight(1f)); Switch(water, { water = it }) }
            Row(verticalAlignment = Alignment.CenterVertically) { Text("Show weight", Modifier.weight(1f)); Switch(weight, { weight = it }) }
            Button({ shareCard(ctx, bmp) }, Modifier.fillMaxWidth()) { Text("Share") }
            Text("You choose what to share. The picture is made on your phone and is not uploaded by the app.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun Dashboard(s: Store) {
    val lime = MaterialTheme.colorScheme.primary
    val days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
    val per = days.map { d -> s.rows.filter { it.date == d.toString() } }
    val all = per.flatten(); val logged = per.filter { it.isNotEmpty() }
    val avg = if (logged.isEmpty()) 0 else logged.map { r -> r.sumOf { it.k } }.average().roundToInt()
    val pk = all.sumOf { it.p } * 4; val ck = all.sumOf { it.c } * 4; val fk = all.sumOf { it.f } * 9
    val tot = (pk + ck + fk).coerceAtLeast(1.0)
    val eaten = per.last().sumOf { it.k }
    val burned = s.ex.filter { it.date == LocalDate.now().toString() }.sumOf { it.kcal }
    val left = s.goal - eaten.roundToInt() + burned
    val spToday = LocalDate.now().toString() in s.specials
    val frac = (eaten / (s.goal + burned)).toFloat().coerceIn(0f, 1f)
    val un = if (s.imperial) 2.20462 else 1.0
    val first = s.weights.minByOrNull { it.key }?.value
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF030305)).padding(16.dp, 10.dp)) {
            Image(painterResource(R.drawable.wordmark), "FitnessDay1", Modifier.height(22.dp), alignment = Alignment.CenterStart)
            val nm = s.answers["name"] ?: ""
            if (nm.isNotBlank()) { Spacer(Modifier.weight(1f)); Text("Hi, $nm 👋", color = Color.White, fontSize = 13.sp, modifier = Modifier.align(Alignment.CenterVertically)) }
        }
        Card(Modifier.fillMaxWidth(), border = if (left < 0 && !spToday) BorderStroke(2.dp, Color(0xFFFF5252)) else null) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(124.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val st = Stroke(20f, cap = StrokeCap.Round); val tl = Offset(10f, 10f); val sz = Size(size.width - 20f, size.height - 20f)
                    drawArc(color = lime.copy(alpha = 0.18f), startAngle = -90f, sweepAngle = 360f, useCenter = false, topLeft = tl, size = sz, style = st)
                    drawArc(color = if (left < 0 && !spToday) Color(0xFFFF8A65) else lime, startAngle = -90f, sweepAngle = 360f * frac, useCenter = false, topLeft = tl, size = sz, style = st)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${abs(left)}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Text(if (left < 0) "kcal over" else "kcal left", fontSize = 12.sp)
                }
            }
            Spacer(Modifier.width(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Calories today", style = MaterialTheme.typography.titleMedium)
                Text("Goal ${s.goal}"); Text("Food ${eaten.roundToInt()}"); Text("Exercise +$burned")
                Text("7-day avg $avg kcal", style = MaterialTheme.typography.bodySmall)
                if (spToday) Text("🎉 Special day. Enjoy!", fontWeight = FontWeight.Bold)
                if (left < 0 && !spToday) Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, "Over limit", tint = Color(0xFFFF5252), modifier = Modifier.size(20.dp))
                    Text(" Over by ${abs(left)} kcal", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("This week", style = MaterialTheme.typography.titleMedium)
            val now = LocalDate.now()
            val mon = now.minusDays((now.dayOfWeek.value - 1).toLong())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (d in 0..6) {
                    val date = mon.plusDays(d.toLong())
                    val kc = s.rows.filter { it.date == date.toString() }.sumOf { it.k }
                    val future = date.isAfter(now)
                    val reached = kc >= s.goal * 0.9 && kc <= s.goal * 1.1
                    val sp = date.toString() in s.specials
                    val col = if (sp) Color(0xFFFFC857) else if (kc > s.goal * 1.1) Color(0xFFFF8A65) else if (reached) lime else lime.copy(alpha = 0.45f)
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (sp) "🎉" else if (reached) "✓" else " ", fontSize = 12.sp, color = lime, fontWeight = FontWeight.Bold)
                        Box(Modifier.width(18.dp).height(84.dp).clip(RoundedCornerShape(9.dp)).background(lime.copy(alpha = 0.12f)), contentAlignment = Alignment.BottomCenter) {
                            if (!future && kc > 0) Box(Modifier.fillMaxWidth().fillMaxHeight((kc / s.goal).toFloat().coerceIn(0.02f, 1f)).background(col))
                        }
                        Text(date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH), fontSize = 11.sp, fontWeight = if (date == now) FontWeight.Bold else FontWeight.Normal)
                        Text(if (future || kc == 0.0) "–" else "${kc.roundToInt()}", fontSize = 10.sp)
                    }
                }
            }
            Text("✓ = reached your goal (within 10%). Orange = over.", style = MaterialTheme.typography.bodySmall)
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Macros (7 days)", style = MaterialTheme.typography.titleMedium)
            if (all.isEmpty()) Text("No data yet. Log a meal to see your split.", style = MaterialTheme.typography.bodySmall)
            else listOf(Triple("Protein", pk, Color(0xFFFF8A65)), Triple("Carbs", ck, Color(0xFF5EEAD4)), Triple("Fat", fk, Color(0xFFFFC857))).forEach { m ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(m.first, Modifier.width(64.dp), fontSize = 13.sp)
                    LinearProgressIndicator(progress = { (m.second / tot).toFloat() }, color = m.third, modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)))
                    Text("${(m.second / tot * 100).roundToInt()}%", Modifier.width(44.dp), textAlign = TextAlign.End, fontSize = 13.sp)
                }
            }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Nutrients today", style = MaterialTheme.typography.titleMedium)
            val tr = per.last()
            NutRow("Fiber", tr.sumOf { it.fiber }, 25.0, "g", false)
            NutRow("Sugar", tr.sumOf { it.sugar }, 50.0, "g", true)
            NutRow("Sodium", tr.sumOf { it.sodium }, 2000.0, "mg", true)
            Text("General guides only. Some foods do not have this data yet, so totals may be low.", style = MaterialTheme.typography.bodySmall)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(Modifier.weight(1f)) { Column(Modifier.padding(14.dp)) {
                Text("Streak", style = MaterialTheme.typography.titleMedium)
                Text("${s.streak()}", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold); Text("days logged", style = MaterialTheme.typography.bodySmall) } }
            Card(Modifier.weight(1f)) { Column(Modifier.padding(14.dp)) {
                Text("Weight", style = MaterialTheme.typography.titleMedium)
                Text("${"%.1f".format(s.weightKg() * un)} ${if (s.imperial) "lb" else "kg"}", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text(if (first != null) "${"%+.1f".format((s.weightKg() - first) * un)} since start" else "", style = MaterialTheme.typography.bodySmall) } }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseSheet(s: Store, date: String, close: () -> Unit) {
    var pick by remember { mutableStateOf<Pair<String, Double>?>(null) }
    var mins by remember { mutableStateOf("30") }
    ModalBottomSheet(onDismissRequest = close) {
        Column(Modifier.padding(16.dp).padding(bottom = 24.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Log exercise", style = MaterialTheme.typography.titleLarge)
            val a = pick
            if (a == null) ACTIVITIES.forEach { x -> ListItem(headlineContent = { Text(x.first) }, modifier = Modifier.clickable { pick = x; mins = "30" }) }
            else {
                Text(a.first, style = MaterialTheme.typography.titleMedium)
                Num(mins, "Minutes", Modifier.fillMaxWidth()) { mins = it }
                Button({ mins.toIntOrNull()?.takeIf { it > 0 }?.let { m ->
                    s.ex.add(Ex(date, a.first, m, (a.second * s.weightKg() * m / 60).roundToInt())); s.save(); close() } }, Modifier.fillMaxWidth()) { Text("Log") }
                TextButton({ pick = null }) { Text("Back") }
            }
        }
    }
}

@Composable
fun Diary(s: Store, day: LocalDate, setDay: (LocalDate) -> Unit) {
    var addMeal by remember { mutableIntStateOf(-1) }
    var edit by remember { mutableStateOf<Row?>(null) }
    var exSheet by remember { mutableStateOf(false) }
    var editQty by remember { mutableStateOf("") }
    var saveMeal by remember { mutableIntStateOf(-1) }
    var mealName by remember { mutableStateOf("") }
    var quick by remember { mutableStateOf(false) }
    var sug by remember { mutableStateOf(false) }
    var share by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val key = day.toString()
    val today = s.rows.filter { it.date == key }
    val yRows = s.rows.filter { it.date == day.minusDays(1).toString() }
    val k = today.sumOf { it.k }
    val burned = s.ex.filter { it.date == key }.sumOf { it.kcal }
    val left = s.goal - k.roundToInt() + burned
    val water = s.water[key] ?: 0
    Box(Modifier.fillMaxSize()) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF030305)).padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.wordmark), "FitnessDay1", Modifier.height(22.dp).weight(1f), alignment = Alignment.CenterStart)
                val lime = Color(0xFF8DBB0A)
                TextButton({ setDay(day.minusDays(1)) }, colors = ButtonDefaults.textButtonColors(contentColor = lime)) { Text("‹", fontSize = 20.sp) }
                Text(if (day == LocalDate.now()) "Today" else day.format(DateTimeFormatter.ofPattern("MMM d")), color = Color.White)
                TextButton({ setDay(day.plusDays(1)) }, colors = ButtonDefaults.textButtonColors(contentColor = lime)) { Text("›", fontSize = 20.sp) }
            }
        }
        item { CalBar(s, key, k, burned, left) }
        item { Button({ quick = true; addMeal = autoMeal() }, Modifier.fillMaxWidth()) { Text("⚡ Quick add calories") } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ sug = true }, Modifier.weight(1f)) { Text("🤔 What to eat?", maxLines = 1) }
            OutlinedButton({ share = true }, Modifier.weight(1f)) { Text("📤 Share my day", maxLines = 1) }
        } }
        if (today.isEmpty() && yRows.isNotEmpty()) item {
            OutlinedButton({ yRows.forEach { s.rows.add(it.copy(date = key, ts = System.currentTimeMillis())) }; s.save(); warnIfOver(ctx, s) }, Modifier.fillMaxWidth()) { Text("Copy yesterday's meals") }
        }
        items(4) { i ->
            val es = today.filter { it.meal == i }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row { Text(MEALS[i], style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); Text("${es.sumOf { it.k }.roundToInt()} kcal") }
                    es.forEach { r ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).clickable { edit = r; editQty = r.qty.toString() }) {
                                Text(r.food.name)
                                Text("${"%.1f".format(r.qty)} × ${r.food.serving}", style = MaterialTheme.typography.bodySmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${r.k.roundToInt()} kcal", fontWeight = FontWeight.Bold)
                                if (r.ts > 0) Text(fmtTime(r.ts), style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton({ s.rows.remove(r); s.save() }) { Icon(Icons.Default.Delete, "Delete") }
                        }
                    }
                    OutlinedButton({ addMeal = i }, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("+ Add food") }
                    if (es.size >= 2) TextButton({ saveMeal = i; mealName = "My ${MEALS[i].lowercase()}" }) { Text("Save as my meal") }
                }
            }
        }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
            val exs = s.ex.filter { it.date == key }
            Row { Text("Exercise", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); Text("${exs.sumOf { it.kcal }} kcal") }
            exs.forEach { e -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${e.name} · ${e.min} min · ${e.kcal} kcal", Modifier.weight(1f))
                IconButton({ s.ex.remove(e); s.save() }) { Icon(Icons.Default.Delete, "Delete") } } }
            OutlinedButton({ exSheet = true }, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("+ Add exercise") }
        } } }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Intermittent fasting", style = MaterialTheme.typography.titleMedium)
            val now = System.currentTimeMillis()
            if (s.fastStart > 0) {
                val h = (now - s.fastStart) / 3600000.0
                Text("Fasting: ${"%.1f".format(h)} h of 16 h")
                LinearProgressIndicator(progress = { (h / 16).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                OutlinedButton({ s.fastStart = 0L; s.save() }) { Text("End fast") }
            } else {
                Text("Track a 16:8 fasting window.", style = MaterialTheme.typography.bodySmall)
                Button({ s.fastStart = now; s.save() }) { Text("Start fast now") }
            }
        } } }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
            Text("Daily note", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(s.notes[key] ?: "", { s.notes[key] = it; s.save() }, Modifier.fillMaxWidth(), placeholder = { Text("How did today go?") })
        } } }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Water: $water / 8 glasses", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 1..8) {
                            val teal = Color(0xFF2F8F83)
                            Box(Modifier.size(30.dp, 40.dp).clip(RoundedCornerShape(8.dp))
                                .background(if (i <= water) teal else Color.Transparent)
                                .border(1.5.dp, teal, RoundedCornerShape(8.dp))
                                .clickable { s.water[key] = if (water == i) i - 1 else i; s.save() })
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
    }
    if (addMeal >= 0) AddSheet(s, addMeal, key, if (quick) 2 else 0) { addMeal = -1; quick = false }
    if (exSheet) ExerciseSheet(s, key) { exSheet = false }
    if (sug) SuggestSheet(s, key) { sug = false }
    if (share) ShareSheet(s, key) { share = false }
    edit?.let { r -> AlertDialog(onDismissRequest = { edit = null }, title = { Text(r.food.name) },
        text = { Num(editQty, "Servings (${r.food.serving})", Modifier.fillMaxWidth()) { editQty = it } },
        confirmButton = { TextButton({ editQty.toDoubleOrNull()?.takeIf { it > 0 }?.let { q ->
            val i = s.rows.indexOf(r); if (i >= 0) { s.rows[i] = r.copy(qty = q); s.save(); warnIfOver(ctx, s) }; edit = null } }) { Text("Save") } },
        dismissButton = { TextButton({ edit = null }) { Text("Cancel") } }) }
    if (saveMeal >= 0) AlertDialog(onDismissRequest = { saveMeal = -1 }, title = { Text("Save as my meal") },
        text = { OutlinedTextField(mealName, { mealName = it }, singleLine = true, label = { Text("Meal name") }) },
        confirmButton = { TextButton({
            val es = today.filter { it.meal == saveMeal }
            if (mealName.isNotBlank() && es.isNotEmpty()) {
                val f = F(mealName.trim(), "1 meal", es.sumOf { it.k }, es.sumOf { it.p }, es.sumOf { it.c }, es.sumOf { it.f })
                s.custom.add(0, f); s.favs.add(f.name); s.save()
            }
            saveMeal = -1 }) { Text("Save") } },
        dismissButton = { TextButton({ saveMeal = -1 }) { Text("Cancel") } })
}

@Composable
fun Macro(name: String, v: Double, g: Double) {
    Column(Modifier.padding(vertical = 3.dp)) {
        Row { Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall); Text("${v.roundToInt()} / ${g.roundToInt()} g", style = MaterialTheme.typography.bodySmall) }
        LinearProgressIndicator(progress = { (v / g).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun Num(v: String, label: String, m: Modifier = Modifier, on: (String) -> Unit) =
    OutlinedTextField(v, on, label = { Text(label) }, singleLine = true, modifier = m,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSheet(s: Store, meal0: Int, date: String, startMode: Int = 0, close: () -> Unit) {
    var meal by remember { mutableIntStateOf(meal0) }
    var q by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }
    var pick by remember { mutableStateOf<Food?>(null) }
    var qty by remember { mutableStateOf("1") }
    var mode by remember { mutableIntStateOf(startMode) }
    var added by remember { mutableIntStateOf(0) }
    val done = remember { mutableStateListOf<String>() }
    var cn by remember { mutableStateOf("") }; var ck by remember { mutableStateOf("") }
    var cp by remember { mutableStateOf("") }; var cc by remember { mutableStateOf("") }; var cf by remember { mutableStateOf("") }
    var cfi by remember { mutableStateOf("") }; var csu by remember { mutableStateOf("") }; var cso by remember { mutableStateOf("") }
    var editFood by remember { mutableStateOf<Food?>(null) }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var msg by remember { mutableStateOf("") }
    fun add(f: Food, n: Double) { s.rows.add(Row(date, meal, f, n, System.currentTimeMillis())); s.save(); warnIfOver(ctx, s); added++; done.add(f.name); pick = null; mode = 0 }
    fun scan() {
        msg = ""
        GmsBarcodeScanning.getClient(ctx).startScan().addOnSuccessListener { b ->
            val code = b.rawValue ?: return@addOnSuccessListener
            msg = "Looking up $code…"
            scope.launch(Dispatchers.IO) {
                val f = lookup(code)
                withContext(Dispatchers.Main) { if (f != null) { pick = f; qty = "1"; msg = "" } else msg = "Product not found. Try Create food." }
            }
        }.addOnFailureListener { msg = "Scanner unavailable on this device." }
    }
    val speak = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let { q = it; tab = 0 }
    }
    val recent = s.rows.reversed().map { it.food }.distinct().take(8)
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxHeight(0.92f).padding(horizontal = 16.dp).navigationBarsPadding()) {
            val f = pick
            if (f != null) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(f.name, style = MaterialTheme.typography.titleLarge)
                    Text("${f.serving}: ${f.kcal.roundToInt()} cal · P ${f.p.roundToInt()} g · C ${f.c.roundToInt()} g · F ${f.f.roundToInt()} g")
                    Text("Fiber ${nv(f.fiber, "g")} · Sugar ${nv(f.sugar, "g")} · Sodium ${nv(f.sodium, "mg")}", style = MaterialTheme.typography.bodySmall)
                    Num(qty, "Servings (e.g. 1.5)", Modifier.fillMaxWidth()) { qty = it }
                    Button({ qty.toDoubleOrNull()?.takeIf { it > 0 }?.let { add(f, it) } }, Modifier.fillMaxWidth()) { Text("Add to ${MEALS[meal]}") }
                    TextButton({ if (f.name in s.favs) s.favs.remove(f.name) else s.favs.add(f.name); s.save() }) { Text(if (f.name in s.favs) "★ Favorite" else "☆ Add to favorites") }
                    TextButton({ pick = null }) { Text("Back") }
                }
            } else if (mode == 1) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (editFood != null) "Edit food" else "Create food", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(cn, { cn = it }, label = { Text("Food name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Num(ck, "Calories (kcal)", Modifier.fillMaxWidth()) { ck = it }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Num(cp, "Protein g", Modifier.weight(1f)) { cp = it }
                        Num(cc, "Carbs g", Modifier.weight(1f)) { cc = it }
                        Num(cf, "Fat g", Modifier.weight(1f)) { cf = it }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Num(cfi, "Fiber g", Modifier.weight(1f)) { cfi = it }
                        Num(csu, "Sugar g", Modifier.weight(1f)) { csu = it }
                        Num(cso, "Sodium mg", Modifier.weight(1f)) { cso = it }
                    }
                    Button({
                        val k = ck.toDoubleOrNull()
                        if (cn.isNotBlank() && k != null) {
                            val nf = F(cn.trim(), editFood?.serving ?: "1 serving", k, cp.toDoubleOrNull() ?: 0, cc.toDoubleOrNull() ?: 0, cf.toDoubleOrNull() ?: 0,
                                cfi.toDoubleOrNull() ?: -1, csu.toDoubleOrNull() ?: -1, cso.toDoubleOrNull() ?: -1)
                            val old = editFood
                            if (old != null) {
                                val i = s.custom.indexOf(old); if (i >= 0) s.custom[i] = nf
                                if (old.name in s.favs && old.name != nf.name) { s.favs.remove(old.name); s.favs.add(nf.name) }
                                s.save(); editFood = null; mode = 0
                            } else { s.custom.add(0, nf); add(nf, 1.0) }
                        }
                    }, Modifier.fillMaxWidth()) { Text(if (editFood != null) "Save changes" else "Save and add") }
                    TextButton({ editFood = null; mode = 0 }) { Text("Back") }
                }
            } else if (mode == 2) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick add calories", style = MaterialTheme.typography.titleLarge)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MEALS.forEachIndexed { i, m -> FilterChip(meal == i, { meal = i }, { Text(m, maxLines = 1) }) }
                    }
                    Num(ck, "Calories (kcal)", Modifier.fillMaxWidth()) { ck = it }
                    Button({ ck.toDoubleOrNull()?.let { add(F("Quick add", "calories", it, 0, 0, 0), 1.0); if (startMode == 2) close() } }, Modifier.fillMaxWidth()) { Text("Add") }
                    TextButton({ mode = 0 }) { Text("Back") }
                }
            } else {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MEALS.forEachIndexed { i, m -> FilterChip(meal == i, { meal = i }, { Text(m, maxLines = 1) }) }
                }
                Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton({ msg = ""; runCatching { speak.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)) }.onFailure { msg = "Voice input unavailable on this device." } }, Modifier.weight(1f)) { Text("🎤 Speak") }
                    OutlinedButton({ scan() }, Modifier.weight(1f)) { Text("📷 Scan") }
                    OutlinedButton({ mode = 2; ck = "" }, Modifier.weight(1f)) { Text("⚡ Quick") }
                }
                OutlinedTextField(q, { q = it }, placeholder = { Text("Search foods") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Search", "My foods", "Meals", "Favorites").forEachIndexed { i, t -> FilterChip(tab == i, { tab = i }, { Text(t) }) }
                }
                if (msg.isNotEmpty()) Text(msg, style = MaterialTheme.typography.bodySmall)
                val base = when (tab) {
                    1 -> s.custom.filter { it.serving != "1 meal" }
                    2 -> s.custom.filter { it.serving == "1 meal" }
                    3 -> (s.custom + FOODS).filter { it.name in s.favs }
                    else -> (if (q.isBlank()) recent else emptyList()) + s.custom + FOODS
                }
                val shown = base.distinct().map { it to matchScore(it.name, q) }.filter { it.second > 0 }
                    .sortedWith(compareByDescending<Pair<Food, Int>> { it.second }.thenByDescending { it.first.name in s.favs }).map { it.first }.take(60)
                LazyColumn(Modifier.weight(1f)) {
                    if (shown.isEmpty()) item { Text("Nothing here yet.", Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall) }
                    items(shown) { x ->
                        ListItem(headlineContent = { Text((if (x.name in s.favs) "★ " else "") + x.name) },
                            supportingContent = { Text("${x.kcal.roundToInt()} cal · ${x.serving}") },
                            trailingContent = { Row(verticalAlignment = Alignment.CenterVertically) {
                                if (x.name in done) Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                if (x in s.custom) {
                                    IconButton({
                                        editFood = x; cn = x.name; ck = x.kcal.toString(); cp = x.p.toString(); cc = x.c.toString(); cf = x.f.toString()
                                        cfi = if (x.fiber < 0) "" else x.fiber.toString(); csu = if (x.sugar < 0) "" else x.sugar.toString(); cso = if (x.sodium < 0) "" else x.sodium.toString(); mode = 1
                                    }) { Icon(Icons.Default.Edit, "Edit") }
                                    IconButton({ s.custom.remove(x); s.favs.remove(x.name); s.save() }) { Icon(Icons.Default.Delete, "Delete") }
                                }
                            } },
                            modifier = Modifier.clickable { pick = x; qty = "1" })
                    }
                    item { Row { TextButton({ editFood = null; cn = ""; ck = ""; cp = ""; cc = ""; cf = ""; cfi = ""; csu = ""; cso = ""; mode = 1 }) { Text("Create food") }; TextButton({ mode = 2; ck = "" }) { Text("Quick add calories") } } }
                }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(MEALS[meal] + if (added > 0) " · $added added" else "", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Button({ close() }) { Text("Done") }
            }
        }
    }
}

val ACTIVITIES = listOf("Walking" to 3.5, "Jogging" to 7.0, "Running" to 9.8, "Cycling" to 7.5, "Swimming" to 6.0,
    "Dancing" to 5.0, "Basketball" to 6.5, "Strength training" to 5.0, "Yoga" to 3.0, "Housework" to 3.3)

@Composable
fun Progress(s: Store) {
    var w by remember { mutableStateOf("") }
    var wv by remember { mutableStateOf("") }
    var range by remember { mutableIntStateOf(1) }
    val un = if (s.imperial) 2.20462 else 1.0
    val line = MaterialTheme.colorScheme.primary
    val days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
    val cals = days.map { d -> s.rows.filter { it.date == d.toString() }.sumOf { it.k } }
    val rd = listOf(7, 30, 90, 180, 365, 100000)[range]
    val ws = s.weights.toSortedMap().filterKeys { it >= LocalDate.now().minusDays(rd.toLong()).toString() }.values.toList()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Goals", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("1W", "1M", "3M", "6M", "1Y", "All").forEachIndexed { i, t -> FilterChip(range == i, { range = i }, { Text(t) }) } } }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
            Text("Weight (kg)", style = MaterialTheme.typography.titleMedium)
            if (ws.size >= 2) {
                Canvas(Modifier.fillMaxWidth().height(140.dp).padding(vertical = 8.dp)) {
                    val mn = ws.min() - 1; val mx = ws.max() + 1
                    val pts = ws.mapIndexed { i, v -> Offset(size.width * i / (ws.size - 1), size.height * (1 - ((v - mn) / (mx - mn)).toFloat())) }
                    for (i in 0 until pts.size - 1) drawLine(line, pts[i], pts[i + 1], strokeWidth = 6f)
                    pts.forEach { drawCircle(line, 8f, it) }
                }
            } else Text("Log your weight on 2 different days to see your chart.", style = MaterialTheme.typography.bodySmall)
            Text("Latest: ${"%.1f".format(s.weightKg() * un)} ${if (s.imperial) "lb" else "kg"}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Num(w, "Today's weight", Modifier.weight(1f)) { w = it }
                Button({ w.toDoubleOrNull()?.takeIf { it > 0 }?.let { s.weights[LocalDate.now().toString()] = it / un; s.save(); w = "" } }) { Text("Log") }
            }
        } } }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
            Text("Calories, last 7 days", style = MaterialTheme.typography.titleMedium)
            Canvas(Modifier.fillMaxWidth().height(120.dp).padding(vertical = 8.dp)) {
                val mx = maxOf(s.goal.toDouble(), cals.max()).toFloat() * 1.1f
                val bw = size.width / 7
                cals.forEachIndexed { i, v -> val h = size.height * (v / mx).toFloat(); drawRect(line, Offset(i * bw + bw * 0.15f, size.height - h), Size(bw * 0.7f, h)) }
                val gy = size.height * (1 - s.goal / mx); drawLine(Color.Gray, Offset(0f, gy), Offset(size.width, gy), 3f)
            }
            Text("Gray line = your daily goal", style = MaterialTheme.typography.bodySmall)
        } } }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Reports", style = MaterialTheme.typography.titleMedium)
            Text("Last 7 days: ${stats(s, 7)}"); Text("Last 30 days: ${stats(s, 30)}")
        } } }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Journey", style = MaterialTheme.typography.titleMedium); Text(goalText(s))
            val gw = s.prof.goalWt.toDoubleOrNull(); val st = s.weights.minByOrNull { it.key }?.value
            if (gw != null && st != null && abs(st - gw) > 0.1) {
                LinearProgressIndicator(progress = { ((st - s.weightKg()) / (st - gw)).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                Text("${"%.1f".format(st)} kg start → ${"%.1f".format(gw)} kg goal", style = MaterialTheme.typography.bodySmall)
            }
        } } }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Waist (cm)", style = MaterialTheme.typography.titleMedium)
            Text(s.waists.maxByOrNull { it.key }?.let { "Latest: ${"%.1f".format(it.value)} cm" } ?: "No measurements yet")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Num(wv, "Waist today", Modifier.weight(1f)) { wv = it }
                Button({ wv.toDoubleOrNull()?.takeIf { it > 0 }?.let { s.waists[LocalDate.now().toString()] = it; s.save(); wv = "" } }) { Text("Log") }
            }
        } } }
    }
}

fun stats(s: Store, n: Int): String {
    val by = (0 until n).map { d -> s.rows.filter { it.date == LocalDate.now().minusDays(d.toLong()).toString() } }.filter { it.isNotEmpty() }
    if (by.isEmpty()) return "no data yet"
    return "${by.size} days logged, avg ${by.map { d -> d.sumOf { it.k } }.average().roundToInt()} kcal, ${by.map { d -> d.sumOf { it.p } }.average().roundToInt()} g protein"
}

fun goalText(s: Store): String {
    val gw = s.prof.goalWt.toDoubleOrNull() ?: return "Set your goal weight in Profile to see an estimate."
    val cur = s.weightKg(); val wk = AIMS[s.prof.aim].third * 7 / 7700.0
    if (abs(gw - cur) < 0.3) return "You are at your goal weight. Nice work!"
    if ((gw - cur) * wk <= 0) return "Your current goal does not move you toward ${"%.1f".format(gw)} kg. Change it in Profile."
    val d = LocalDate.now().plusDays(((gw - cur) / wk * 7).toLong())
    return "Target ${"%.1f".format(gw)} kg, about ${d.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))} if you stay on plan (estimate)"
}

fun lookup(code: String): Food? = runCatching {
    val c = URL("https://world.openfoodfacts.org/api/v2/product/$code.json?fields=product_name,nutriments").openConnection() as HttpURLConnection
    c.setRequestProperty("User-Agent", "FitnessDay1/1.0 (Android)"); c.connectTimeout = 8000; c.readTimeout = 8000
    val o = JSONObject(c.inputStream.bufferedReader().readText())
    if (o.optInt("status") != 1) return@runCatching null
    val p = o.getJSONObject("product"); val n = p.getJSONObject("nutriments")
    F(p.optString("product_name").ifBlank { "Scanned product" }, "100 g", n.optDouble("energy-kcal_100g", 0.0),
        n.optDouble("proteins_100g", 0.0), n.optDouble("carbohydrates_100g", 0.0), n.optDouble("fat_100g", 0.0))
}.getOrNull()

val ACTS = listOf(Triple("Not very active", "Mostly sitting, like a desk job", 1.2), Triple("Lightly active", "On your feet a good part of the day, like a teacher or cashier", 1.375),
    Triple("Active", "Some physical activity most of the day, like a waiter or delivery rider", 1.55), Triple("Very active", "Heavy physical work, like a builder or courier", 1.725))
val AIMS = listOf(Triple("Lose weight steadily", "About 0.5 kg per week", -500), Triple("Lose weight slowly", "About 0.25 kg per week", -250),
    Triple("Maintain weight", "Stay where you are", 0), Triple("Build muscle", "Small calorie surplus", 300),
    Triple("Lose weight faster", "About 0.75 kg per week", -750), Triple("Lose weight very fast", "About 1 kg per week. Aggressive, check with a doctor first", -1000))

fun bmr(p: Prof) = 10 * (p.wt.toDoubleOrNull() ?: 0.0) + 6.25 * (p.ht.toDoubleOrNull() ?: 0.0) - 5 * (p.age.toDoubleOrNull() ?: 0.0) + if (p.male) 5 else -161
fun tdee(p: Prof) = bmr(p) * ACTS[p.act].third
fun target(p: Prof) = maxOf(1200, (tdee(p) + AIMS[p.aim].third).roundToInt())
fun commit(s: Store, p: Prof) {
    s.prof = p; s.goal = target(p); s.setup = true
    p.wt.toDoubleOrNull()?.let { s.weights[LocalDate.now().toString()] = it }
    s.save()
}
val HERO = Brush.linearGradient(listOf(Color(0xFF0D1008), Color(0xFF26360A)))
val SOFT = Color(0xB3FFFFFF)

@Composable
fun Hero(s: Store, k: Double, burned: Int, left: Int, today: List<Row>) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(HERO).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(132.dp), contentAlignment = Alignment.Center) {
                val frac = (k / (s.goal + burned)).toFloat().coerceIn(0f, 1f)
                Canvas(Modifier.fillMaxSize()) {
                    val st = Stroke(18f, cap = StrokeCap.Round); val tl = Offset(9f, 9f); val sz = Size(size.width - 18f, size.height - 18f)
                    drawArc(color = Color(0x33FFFFFF), startAngle = -90f, sweepAngle = 360f, useCenter = false, topLeft = tl, size = sz, style = st)
                    drawArc(color = if (left < 0) Color(0xFFFF8A65) else Color(0xFF8DBB0A), startAngle = -90f, sweepAngle = 360f * frac, useCenter = false, topLeft = tl, size = sz, style = st)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${abs(left)}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                    Text(if (left < 0) "kcal over" else "kcal left", color = SOFT, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.width(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Goal  ${s.goal}", color = Color.White); Text("Food  ${k.roundToInt()}", color = Color.White); Text("Exercise  +$burned", color = Color.White)
                val st = s.streak(); if (st > 0) Text("🔥 $st-day streak", color = Color(0xFFFFC857), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("Protein", today.sumOf { it.p }, s.goal * 0.2 / 4, Color(0xFFFF8A65), Modifier.weight(1f))
            Pill("Carbs", today.sumOf { it.c }, s.goal * 0.5 / 4, Color(0xFF5EEAD4), Modifier.weight(1f))
            Pill("Fat", today.sumOf { it.f }, s.goal * 0.3 / 9, Color(0xFFFFC857), Modifier.weight(1f))
        }
    }
}

@Composable
fun Pill(name: String, v: Double, g: Double, col: Color, m: Modifier) {
    Column(m.clip(RoundedCornerShape(16.dp)).background(Color(0x22FFFFFF)).padding(10.dp)) {
        Text(name, color = SOFT, fontSize = 11.sp)
        Text("${v.roundToInt()} / ${g.roundToInt()} g", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(progress = { (v / g).toFloat().coerceIn(0f, 1f) }, color = col, trackColor = Color(0x33FFFFFF), modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun TdeeCard(p: Prof) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(HERO).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Your daily calorie target", color = SOFT)
        Text("${target(p)} kcal", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill2("BMR", bmr(p).roundToInt(), Modifier.weight(1f)); Pill2("TDEE", tdee(p).roundToInt(), Modifier.weight(1f))
        }
        Text("BMR is what your body burns at rest. TDEE (BMR × activity) is what you burn in a full day, so eating at your TDEE keeps your weight steady. Your target adds or removes calories for your goal.", color = SOFT, fontSize = 12.sp)
    }
}

@Composable
fun Pill2(l: String, v: Int, m: Modifier) {
    Column(m.clip(RoundedCornerShape(16.dp)).background(Color(0x22FFFFFF)).padding(12.dp)) {
        Text(l, color = SOFT, fontSize = 12.sp); Text("$v kcal", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

@Composable
fun Choice(title: String, sub: String, on: Boolean, click: () -> Unit) {
    val pr = MaterialTheme.colorScheme.primary
    Card(Modifier.fillMaxWidth().clickable { click() }, border = if (on) BorderStroke(2.dp, pr) else null) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold); if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall) }
            if (on) Icon(Icons.Default.Check, null, tint = pr)
        }
    }
}

val FT = (4..7).flatMap { f -> (0..11).map { i -> f to i } }.filter { it.first < 7 || it.second <= 3 }
fun ftCm(x: Pair<Int, Int>) = (x.first * 30.48 + x.second * 2.54).roundToInt()

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Wheel(items: List<String>, start: Int, modifier: Modifier = Modifier, onPick: (Int) -> Unit) {
    val st = rememberLazyListState(start)
    val fling = rememberSnapFlingBehavior(st)
    val ctr by remember { derivedStateOf {
        val li = st.layoutInfo; val mid = (li.viewportStartOffset + li.viewportEndOffset) / 2
        li.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - mid) }?.index ?: start
    } }
    LaunchedEffect(st.isScrollInProgress) { if (!st.isScrollInProgress) onPick(ctr.coerceIn(items.indices)) }
    Box(modifier.height(132.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)))
        LazyColumn(state = st, flingBehavior = fling, contentPadding = PaddingValues(vertical = 44.dp), modifier = Modifier.fillMaxSize()) {
            itemsIndexed(items) { i, t ->
                Box(Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
                    Text(t, fontSize = if (i == ctr) 22.sp else 16.sp, fontWeight = if (i == ctr) FontWeight.Bold else FontWeight.Normal,
                        color = LocalContentColor.current.copy(alpha = if (i == ctr) 1f else 0.5f))
                }
            }
        }
    }
}

val GOALS = listOf("Lose weight", "Maintain weight", "Gain weight", "Build muscle", "Improve my diet", "Plan meals", "Reduce stress", "Stay active")
val BARRIERS = listOf("Not enough time", "Plans were hard to stick to", "Meals got boring", "Stress about food choices", "Holidays and social events", "Cravings",
    "Slow progress", "Healthy food doesn't taste good", "Healthy food is expensive", "Cooking takes too long", "No real barriers")
val HABITS_REC = listOf("Eat more protein", "Plan meals", "Cook at home", "Eat more fiber", "Move more", "Work out more")
val HABITS_MORE = listOf("Track calories", "Track nutrients", "Eat mindfully", "Eat a balanced diet", "Eat whole foods", "Eat more vegetables", "Eat more fruit",
    "Drink more water", "Sleep better", "Something else", "I'm not sure")
val PLANNING = listOf("Never", "Rarely", "Sometimes", "Often", "Always")
val WEEKLY = listOf(Triple("Lose 0.25 kg per week", "", 1), Triple("Lose 0.5 kg per week", "Recommended", 0), Triple("Lose 0.75 kg per week", "", 4),
    Triple("Lose 1 kg per week", "Aggressive. Check with a doctor first", 5))

fun <T> Set<T>.tog(x: T, max: Int = 99): Set<T> = if (x in this) this - x else if (size < max) this + x else this
fun section(id: String) = when (id) { "name" -> "Welcome"; "goals", "talk", "barriers", "busy", "habits", "small" -> "Goals"; "plan", "kitchen", "activity" -> "Plan"; else -> "You" }

@Composable
fun Inter(emoji: String, title: String, body: String, extra: @Composable () -> Unit = {}) {
    Column(Modifier.fillMaxSize().clip(RoundedCornerShape(28.dp)).background(HERO).padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text(emoji, fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text(title, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 36.sp)
        Spacer(Modifier.height(12.dp))
        Text(body, color = SOFT, fontSize = 16.sp)
        extra()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Chips(items: List<String>, sel: Set<String>, toggle: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        items.forEach { FilterChip(it in sel, { toggle(it) }, { Text(it) }) }
    }
}

@Composable
fun Onboarding(s: Store) {
    var step by remember { mutableIntStateOf(0) }
    var p by remember { mutableStateOf(s.prof) }
    var name by remember { mutableStateOf("") }
    var goals by remember { mutableStateOf(setOf<String>()) }
    var barriers by remember { mutableStateOf(setOf<String>()) }
    var habits by remember { mutableStateOf(setOf<String>()) }
    var planning by remember { mutableStateOf("") }
    var weekly by remember { mutableIntStateOf(0) }
    var hFt by remember { mutableStateOf(false) }
    var wLb by remember { mutableStateOf(false) }
    val lose = "Lose weight" in goals
    val steps = buildList {
        add("name"); add("goals"); if (lose) add("talk"); add("barriers"); add("busy"); add("habits"); add("small"); add("plan"); add("kitchen")
        add("activity"); add("about"); add("body"); if (lose) add("weekly"); add("result")
    }
    val id = steps[step.coerceIn(steps.indices)]
    val hi = name.trim().ifBlank { "there" }
    val aimNow = if (lose) weekly else if ("Gain weight" in goals || "Build muscle" in goals) 3 else 2
    val ok = when (id) {
        "name" -> name.isNotBlank()
        "goals" -> goals.isNotEmpty()
        "about" -> (p.age.toIntOrNull() ?: 0) >= 18
        "body" -> (p.ht.toDoubleOrNull() ?: 0.0) > 50 && (p.wt.toDoubleOrNull() ?: 0.0) > 20
        else -> true
    }
    fun finish() {
        s.answers["name"] = name.trim(); s.answers["goals"] = goals.joinToString("|"); s.answers["barriers"] = barriers.joinToString("|")
        s.answers["habits"] = habits.joinToString("|"); s.answers["planning"] = planning
        s.imperial = wLb; commit(s, p.copy(aim = aimNow))
    }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(section(id), Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
        LinearProgressIndicator(progress = { (step + 1f) / steps.size }, modifier = Modifier.fillMaxWidth())
        when (id) {
            "talk" -> Box(Modifier.weight(1f)) {
                Inter("📉", "Real talk, $hi: losing weight isn't always easy.", "There will be ups and downs. We will keep you going so you can reach your goal. You already did the hardest part: starting.") {
                    Canvas(Modifier.fillMaxWidth().height(110.dp).padding(top = 16.dp)) {
                        val n = 40
                        val pts = (0 until n).map { i -> Offset(size.width * i / (n - 1), size.height * (0.15f + 0.6f * i / (n - 1f) + 0.12f * kotlin.math.sin(i * 0.7f))) }
                        for (i in 0 until n - 1) drawLine(Color(0xFF8DBB0A), pts[i], pts[i + 1], strokeWidth = 6f, cap = StrokeCap.Round)
                    }
                }
            }
            "busy" -> Box(Modifier.weight(1f)) { Inter("⏱️", "We get it, $hi.", "A busy life can get in the way of your goals. Millions of people have worked around that. A few more questions and we will build a plan that fits your day.") }
            "small" -> Box(Modifier.weight(1f)) { Inter("🌱", "Small habits, big change.", "Every healthy habit counts. We will help you collect small wins on the way to your goal.") }
            "kitchen" -> Box(Modifier.weight(1f)) { Inter("🍳", "Your kitchen, your rules.", "Log what you eat your way: search, scan, speak, or quick add. No strict rules, just clear numbers.") }
            else -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val h = MaterialTheme.typography.headlineSmall
                when (id) {
                    "name" -> {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Image(painterResource(R.drawable.logo), "FitnessDay1 logo", Modifier.size(100.dp).clip(RoundedCornerShape(22.dp))) }
                        Text("First, what should we call you?", style = h, fontWeight = FontWeight.ExtraBold)
                        Text("We would like to get to know you.", style = MaterialTheme.typography.bodySmall)
                        OutlinedTextField(name, { name = it }, label = { Text("Preferred first name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    "goals" -> {
                        Text("Hey, $hi! 👋 Let's start with your goals.", style = h, fontWeight = FontWeight.ExtraBold)
                        Text("Select up to three that matter most.", style = MaterialTheme.typography.bodySmall)
                        GOALS.forEach { g -> Choice(g, "", g in goals) { goals = goals.tog(g, 3) } }
                    }
                    "barriers" -> {
                        Text("What has gotten in the way of your goals before?", style = h, fontWeight = FontWeight.ExtraBold)
                        Text("Select all that apply.", style = MaterialTheme.typography.bodySmall)
                        BARRIERS.forEach { b -> Choice(b, "", b in barriers) { barriers = barriers.tog(b) } }
                    }
                    "habits" -> {
                        Text("Which healthy habits matter most to you?", style = h, fontWeight = FontWeight.ExtraBold)
                        Text("Recommended for you", style = MaterialTheme.typography.bodySmall)
                        Chips(HABITS_REC, habits) { habits = habits.tog(it) }
                        Text("More healthy habits", style = MaterialTheme.typography.bodySmall)
                        Chips(HABITS_MORE, habits) { habits = habits.tog(it) }
                    }
                    "plan" -> {
                        Text("How often do you plan your meals in advance?", style = h, fontWeight = FontWeight.ExtraBold)
                        PLANNING.forEach { x -> Choice(x, "", planning == x) { planning = x } }
                    }
                    "activity" -> {
                        Text("What is your baseline activity level?", style = h, fontWeight = FontWeight.ExtraBold)
                        Text("Not including workouts. We count those separately when you log exercise.", style = MaterialTheme.typography.bodySmall)
                        ACTS.forEachIndexed { i, a -> Choice(a.first, a.second, p.act == i) { p = p.copy(act = i) } }
                    }
                    "about" -> {
                        Text("Tell us a little about yourself", style = h, fontWeight = FontWeight.ExtraBold)
                        Text("We use your sex and age to calculate your daily calories (TDEE).", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(p.male, { p = p.copy(male = true) }, { Text("Male") }); FilterChip(!p.male, { p = p.copy(male = false) }, { Text("Female") })
                        }
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Age (18+)", style = MaterialTheme.typography.bodySmall)
                            Wheel((18..80).map { "$it" }, (p.age.toIntOrNull() ?: 25) - 18, Modifier.width(150.dp)) { p = p.copy(age = (18 + it).toString()) }
                        }
                    }
                    "body" -> {
                        Text("Just a few more questions", style = h, fontWeight = FontWeight.ExtraBold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Height", style = MaterialTheme.typography.bodySmall)
                                val cm = p.ht.toIntOrNull() ?: 165
                                key(hFt) {
                                    if (hFt) Wheel(FT.map { "${it.first}'${it.second}\"" }, FT.indices.minByOrNull { abs(ftCm(FT[it]) - cm) } ?: 0) { p = p.copy(ht = ftCm(FT[it]).toString()) }
                                    else Wheel((120..220).map { "$it cm" }, cm.coerceIn(120, 220) - 120) { p = p.copy(ht = (120 + it).toString()) }
                                }
                                TextButton({ hFt = !hFt }) { Text(if (hFt) "Use cm" else "Use ft", fontSize = 12.sp) }
                            }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Weight", style = MaterialTheme.typography.bodySmall)
                                val kg = p.wt.toDoubleOrNull() ?: 70.0
                                key(wLb) {
                                    if (wLb) Wheel((66..440).map { "$it lb" }, (kg * 2.20462).roundToInt().coerceIn(66, 440) - 66) { p = p.copy(wt = (((66 + it) / 2.20462 * 10).roundToInt() / 10.0).toString()) }
                                    else Wheel((30..200).map { "$it kg" }, kg.roundToInt().coerceIn(30, 200) - 30) { p = p.copy(wt = (30 + it).toString()) }
                                }
                                TextButton({ wLb = !wLb }) { Text(if (wLb) "Use kg" else "Use lb", fontSize = 12.sp) }
                            }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Goal weight", style = MaterialTheme.typography.bodySmall)
                                val gk = p.goalWt.toDoubleOrNull() ?: ((p.wt.toDoubleOrNull() ?: 70.0) - if (lose) 5 else 0)
                                key(wLb) {
                                    if (wLb) Wheel((66..440).map { "$it lb" }, (gk * 2.20462).roundToInt().coerceIn(66, 440) - 66) { p = p.copy(goalWt = (((66 + it) / 2.20462 * 10).roundToInt() / 10.0).toString()) }
                                    else Wheel((30..200).map { "$it kg" }, gk.roundToInt().coerceIn(30, 200) - 30) { p = p.copy(goalWt = (30 + it).toString()) }
                                }
                            }
                        }
                        Text("Your goal weight does not change your daily calories, and you can change it later. Goal weight uses the same unit as weight.", style = MaterialTheme.typography.bodySmall)
                    }
                    "weekly" -> {
                        Text("What is your weekly goal?", style = h, fontWeight = FontWeight.ExtraBold)
                        Text("Pick one.", style = MaterialTheme.typography.bodySmall)
                        WEEKLY.forEach { w -> Choice(w.first, w.second, weekly == w.third) { weekly = w.third } }
                    }
                    else -> {
                        Text("Your plan, $hi", style = h, fontWeight = FontWeight.ExtraBold)
                        TdeeCard(p.copy(aim = aimNow))
                        Text("Estimates only, not medical advice. Talk to a doctor before big diet changes.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (step > 0) OutlinedButton({ step-- }, Modifier.weight(1f)) { Text("Back") }
            Button({ if (step < steps.lastIndex) step++ else finish() }, Modifier.weight(2f), enabled = ok) { Text(if (step < steps.lastIndex) "Next" else "Start tracking") }
        }
    }
}

@Composable
fun Profile(s: Store) {
    var p by remember { mutableStateOf(s.prof) }
    var manual by remember { mutableStateOf("") }
    var about by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val exp = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { ctx.contentResolver.openOutputStream(it)?.use { o -> o.write(s.json().toByteArray()) } } }
    val imp = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { ctx.contentResolver.openInputStream(it)?.use { i -> s.load(i.bufferedReader().readText()); s.save() } } }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold) }
        item { TdeeCard(s.prof) }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(p.male, { p = p.copy(male = true) }, { Text("Male") }); FilterChip(!p.male, { p = p.copy(male = false) }, { Text("Female") }) } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Num(p.age, "Age", Modifier.weight(1f)) { p = p.copy(age = it) }; Num(p.ht, "Height cm", Modifier.weight(1f)) { p = p.copy(ht = it) }; Num(p.wt, "Weight kg", Modifier.weight(1f)) { p = p.copy(wt = it) } } }
        item { Text("Activity level", fontWeight = FontWeight.Bold) }
        items(ACTS.size) { i -> Choice(ACTS[i].first, ACTS[i].second, p.act == i) { p = p.copy(act = i) } }
        item { Text("Goal", fontWeight = FontWeight.Bold) }
        items(AIMS.size) { i -> Choice(AIMS[i].first, AIMS[i].second, p.aim == i) { p = p.copy(aim = i) } }
        item { Num(p.goalWt, "Goal weight (kg)", Modifier.fillMaxWidth()) { p = p.copy(goalWt = it) } }
        item { Button({ if (bmr(p) > 0) commit(s, p) }, Modifier.fillMaxWidth()) { Text("Recalculate and save") } }
        item { Num(manual, "Or set your own goal (kcal)", Modifier.fillMaxWidth()) { manual = it } }
        item { OutlinedButton({ manual.toIntOrNull()?.takeIf { it in 800..6000 }?.let { s.goal = it; s.save(); manual = "" } }, Modifier.fillMaxWidth()) { Text("Save my goal") } }
        item { Row(verticalAlignment = Alignment.CenterVertically) { Text("Show weight in lb", Modifier.weight(1f)); Switch(s.imperial, { s.imperial = it; s.save() }) } }
        item { Text("Theme", fontWeight = FontWeight.Bold); Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("System", "Light", "Dark").forEachIndexed { i, t -> FilterChip(s.theme == i, { s.theme = i; s.save() }, { Text(t) }) } } }
        item { RemindersCard() }
        item { Text("Backup", fontWeight = FontWeight.Bold); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ exp.launch("fitnessday1-backup.json") }, Modifier.weight(1f)) { Text("Export") }
            OutlinedButton({ imp.launch(arrayOf("*/*")) }, Modifier.weight(1f)) { Text("Restore") } }
            Text("Export saves all your data to a file you can keep. Restore replaces your current data.", style = MaterialTheme.typography.bodySmall) }
        item { OutlinedButton({ about = true }, Modifier.fillMaxWidth()) { Text("About, privacy and disclaimer") } }
        item { Text("Estimates only, not medical advice. Your data stays on this device.", style = MaterialTheme.typography.bodySmall) }
        item { if (about) AboutSheet { about = false } }
    }
}
