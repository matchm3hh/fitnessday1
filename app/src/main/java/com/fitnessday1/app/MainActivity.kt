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
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

data class Food(val name: String, val serving: String, val kcal: Double, val p: Double, val c: Double, val f: Double)
data class Ex(val date: String, val name: String, val min: Int, val kcal: Int)
data class Prof(val male: Boolean = true, val age: String = "", val ht: String = "", val wt: String = "", val act: Int = 1, val aim: Int = 1)
data class Row(val date: String, val meal: Int, val food: Food, val qty: Double) {
    val k get() = food.kcal * qty
    val p get() = food.p * qty
    val c get() = food.c * qty
    val f get() = food.f * qty
}

fun F(n: String, s: String, k: Number, p: Number, c: Number, f: Number) =
    Food(n, s, k.toDouble(), p.toDouble(), c.toDouble(), f.toDouble())

val MEALS = listOf("Breakfast", "Lunch", "Dinner", "Snacks")
val FOODS = listOf(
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

fun Food.js() = JSONObject().put("n", name).put("s", serving).put("k", kcal).put("p", p).put("c", c).put("f", f)
fun JSONObject.food() = Food(getString("n"), getString("s"), getDouble("k"), getDouble("p"), getDouble("c"), getDouble("f"))

class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("fitnessday1", 0)
    var goal by mutableIntStateOf(2000)
    var setup by mutableStateOf(false)
    var prof by mutableStateOf(Prof())
    val rows = mutableStateListOf<Row>()
    val ex = mutableStateListOf<Ex>()
    val custom = mutableStateListOf<Food>()
    val water = mutableStateMapOf<String, Int>()
    val weights = mutableStateMapOf<String, Double>()

    init {
        runCatching {
            val o = JSONObject(sp.getString("d", "{}")!!)
            goal = o.optInt("goal", 2000); setup = o.optBoolean("setup", false)
            o.optJSONObject("prof")?.let { prof = Prof(it.getBoolean("male"), it.getString("age"), it.getString("ht"), it.getString("wt"), it.getInt("act"), it.getInt("aim")) }
            o.optJSONArray("rows")?.let { a -> for (i in 0 until a.length()) { val r = a.getJSONObject(i)
                rows.add(Row(r.getString("d"), r.getInt("m"), r.getJSONObject("x").food(), r.getDouble("q"))) } }
            o.optJSONArray("ex")?.let { a -> for (i in 0 until a.length()) { val r = a.getJSONObject(i)
                ex.add(Ex(r.getString("d"), r.getString("n"), r.getInt("m"), r.getInt("k"))) } }
            o.optJSONArray("custom")?.let { a -> for (i in 0 until a.length()) custom.add(a.getJSONObject(i).food()) }
            o.optJSONObject("water")?.let { w -> w.keys().forEach { water[it] = w.getInt(it) } }
            o.optJSONObject("weights")?.let { w -> w.keys().forEach { weights[it] = w.getDouble(it) } }
        }
    }

    fun save() {
        val o = JSONObject().put("goal", goal).put("setup", setup)
            .put("prof", JSONObject().put("male", prof.male).put("age", prof.age).put("ht", prof.ht).put("wt", prof.wt).put("act", prof.act).put("aim", prof.aim))
            .put("rows", JSONArray(rows.map { JSONObject().put("d", it.date).put("m", it.meal).put("q", it.qty).put("x", it.food.js()) }))
            .put("ex", JSONArray(ex.map { JSONObject().put("d", it.date).put("n", it.name).put("m", it.min).put("k", it.kcal) }))
            .put("custom", JSONArray(custom.map { it.js() }))
            .put("water", JSONObject(water.toMap())).put("weights", JSONObject(weights.toMap()))
        sp.edit().putString("d", o.toString()).apply()
    }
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
            val scheme = if (isSystemInDarkTheme()) darkColorScheme(primary = Color(0xFF5EEAD4), onPrimary = Color(0xFF042F2A),
                background = Color(0xFF0A1513), surface = Color(0xFF0A1513), surfaceVariant = Color(0xFF13241F), surfaceContainerHighest = Color(0xFF13241F))
            else lightColorScheme(primary = Color(0xFF0F766E), secondary = Color(0xFFFFC857),
                background = Color(0xFFF2F7F6), surface = Color(0xFFF2F7F6), surfaceVariant = Color.White, surfaceContainerHighest = Color.White)
            MaterialTheme(colorScheme = scheme, shapes = Shapes(medium = RoundedCornerShape(22.dp), large = RoundedCornerShape(28.dp))) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { App(store) }
            }
        }
    }
}

@Composable
fun App(s: Store) {
    var tab by remember { mutableIntStateOf(0) }
    if (!s.setup) { Box(Modifier.statusBarsPadding().navigationBarsPadding()) { Onboarding(s) }; return }
    val tabs = listOf("Diary" to Icons.Default.Home, "Exercise" to Icons.Default.Favorite, "Progress" to Icons.Default.Star, "Profile" to Icons.Default.Person)
    Scaffold(bottomBar = {
        NavigationBar { tabs.forEachIndexed { i, t -> NavigationBarItem(tab == i, { tab = i }, { Icon(t.second, null) }, label = { Text(t.first) }) } }
    }) { p -> Box(Modifier.padding(p).statusBarsPadding()) { when (tab) { 0 -> Diary(s); 1 -> Exercise(s); 2 -> Progress(s); else -> Profile(s) } } }
}

@Composable
fun Diary(s: Store) {
    var day by remember { mutableStateOf(LocalDate.now()) }
    var addMeal by remember { mutableIntStateOf(-1) }
    val key = day.toString()
    val today = s.rows.filter { it.date == key }
    val yRows = s.rows.filter { it.date == day.minusDays(1).toString() }
    val k = today.sumOf { it.k }
    val burned = s.ex.filter { it.date == key }.sumOf { it.kcal }
    val left = s.goal - k.roundToInt() + burned
    val water = s.water[key] ?: 0
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("FitnessDay1", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton({ day = day.minusDays(1) }) { Text("‹") }
                Text(if (day == LocalDate.now()) "Today" else day.format(DateTimeFormatter.ofPattern("MMM d")))
                TextButton({ day = day.plusDays(1) }) { Text("›") }
            }
        }
        item { Hero(s, k, burned, left, today) }
        if (today.isEmpty() && yRows.isNotEmpty()) item {
            OutlinedButton({ yRows.forEach { s.rows.add(it.copy(date = key)) }; s.save() }, Modifier.fillMaxWidth()) { Text("Copy yesterday's meals") }
        }
        items(4) { i ->
            val es = today.filter { it.meal == i }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row { Text(MEALS[i], style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); Text("${es.sumOf { it.k }.roundToInt()} kcal") }
                    es.forEach { r ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(r.food.name)
                                Text("${"%.1f".format(r.qty)} × ${r.food.serving} · ${r.k.roundToInt()} kcal", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton({ s.rows.remove(r); s.save() }) { Icon(Icons.Default.Delete, "Delete") }
                        }
                    }
                    OutlinedButton({ addMeal = i }, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("+ Add food") }
                }
            }
        }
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
        item { Spacer(Modifier.height(8.dp)) }
    }
    if (addMeal >= 0) AddSheet(s, addMeal, key) { addMeal = -1 }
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
fun AddSheet(s: Store, meal: Int, date: String, close: () -> Unit) {
    var q by remember { mutableStateOf("") }
    var pick by remember { mutableStateOf<Food?>(null) }
    var qty by remember { mutableStateOf("1") }
    var mode by remember { mutableIntStateOf(0) }
    var cn by remember { mutableStateOf("") }; var ck by remember { mutableStateOf("") }
    var cp by remember { mutableStateOf("") }; var cc by remember { mutableStateOf("") }; var cf by remember { mutableStateOf("") }
    fun add(f: Food, n: Double) { s.rows.add(Row(date, meal, f, n)); s.save(); close() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var msg by remember { mutableStateOf("") }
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
    val recent = s.rows.reversed().map { it.food }.distinct().take(8)
    ModalBottomSheet(onDismissRequest = close) {
        Column(Modifier.padding(16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(MEALS[meal], style = MaterialTheme.typography.titleLarge)
            val f = pick
            if (f != null) {
                Text("${f.name} (${f.serving}): ${f.kcal.roundToInt()} kcal")
                Num(qty, "Servings (e.g. 1.5)", Modifier.fillMaxWidth()) { qty = it }
                Button({ qty.toDoubleOrNull()?.takeIf { it > 0 }?.let { add(f, it) } }, Modifier.fillMaxWidth()) { Text("Add to ${MEALS[meal]}") }
                TextButton({ pick = null }) { Text("Back") }
            } else if (mode == 1) {
                OutlinedTextField(cn, { cn = it }, label = { Text("Food name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Num(ck, "Calories (kcal)", Modifier.fillMaxWidth()) { ck = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Num(cp, "Protein g", Modifier.weight(1f)) { cp = it }
                    Num(cc, "Carbs g", Modifier.weight(1f)) { cc = it }
                    Num(cf, "Fat g", Modifier.weight(1f)) { cf = it }
                }
                Button({
                    val k = ck.toDoubleOrNull()
                    if (cn.isNotBlank() && k != null) {
                        val nf = F(cn.trim(), "1 serving", k, cp.toDoubleOrNull() ?: 0, cc.toDoubleOrNull() ?: 0, cf.toDoubleOrNull() ?: 0)
                        s.custom.add(0, nf); add(nf, 1.0)
                    }
                }, Modifier.fillMaxWidth()) { Text("Save and add") }
                TextButton({ mode = 0 }) { Text("Back") }
            } else if (mode == 2) {
                Text("Just know the calories? Enter them here.", style = MaterialTheme.typography.bodySmall)
                Num(ck, "Calories (kcal)", Modifier.fillMaxWidth()) { ck = it }
                Button({ ck.toDoubleOrNull()?.let { add(F("Quick add", "calories", it, 0, 0, 0), 1.0) } }, Modifier.fillMaxWidth()) { Text("Add") }
                TextButton({ mode = 0 }) { Text("Back") }
            } else {
                Button({ scan() }, Modifier.fillMaxWidth()) { Text("Scan barcode") }
                if (msg.isNotEmpty()) Text(msg, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(q, { q = it }, label = { Text("Search foods") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items((recent + s.custom + FOODS).distinct().filter { it.name.contains(q, true) }) { x ->
                        ListItem(headlineContent = { Text(x.name) }, supportingContent = { Text(x.serving) },
                            trailingContent = { Text("${x.kcal.roundToInt()} kcal") },
                            modifier = Modifier.clickable { pick = x; qty = "1" })
                    }
                }
                Row { TextButton({ mode = 1 }) { Text("Create food") }; TextButton({ mode = 2; ck = "" }) { Text("Quick add calories") } }
            }
        }
    }
}

val ACTIVITIES = listOf("Walking" to 3.5, "Jogging" to 7.0, "Running" to 9.8, "Cycling" to 7.5, "Swimming" to 6.0,
    "Dancing" to 5.0, "Basketball" to 6.5, "Strength training" to 5.0, "Yoga" to 3.0, "Housework" to 3.3)

@Composable
fun Exercise(s: Store) {
    val key = LocalDate.now().toString()
    var pick by remember { mutableStateOf<Pair<String, Double>?>(null) }
    var mins by remember { mutableStateOf("30") }
    val today = s.ex.filter { it.date == key }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Exercise", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { Text("Today: ${today.sumOf { it.kcal }} kcal burned (estimate)", style = MaterialTheme.typography.titleMedium) }
        items(today) { e ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${e.name} · ${e.min} min · ${e.kcal} kcal", Modifier.weight(1f))
                IconButton({ s.ex.remove(e); s.save() }) { Icon(Icons.Default.Delete, "Delete") }
            }
        }
        item { Text("Tap an activity to log it", style = MaterialTheme.typography.bodySmall) }
        items(ACTIVITIES) { a -> ListItem(headlineContent = { Text(a.first) }, modifier = Modifier.clickable { pick = a; mins = "30" }) }
    }
    pick?.let { a ->
        AlertDialog(onDismissRequest = { pick = null }, title = { Text(a.first) },
            text = { Num(mins, "Minutes", Modifier.fillMaxWidth()) { mins = it } },
            confirmButton = { TextButton({
                mins.toIntOrNull()?.takeIf { it > 0 }?.let { m ->
                    s.ex.add(Ex(key, a.first, m, (a.second * s.weightKg() * m / 60).roundToInt())); s.save(); pick = null }
            }) { Text("Log") } },
            dismissButton = { TextButton({ pick = null }) { Text("Cancel") } })
    }
}

@Composable
fun Progress(s: Store) {
    var w by remember { mutableStateOf("") }
    val line = MaterialTheme.colorScheme.primary
    val days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
    val cals = days.map { d -> s.rows.filter { it.date == d.toString() }.sumOf { it.k } }
    val ws = s.weights.toSortedMap().values.toList().takeLast(30)
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Progress", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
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
            Text("Latest: ${"%.1f".format(s.weightKg())} kg")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Num(w, "Today's weight", Modifier.weight(1f)) { w = it }
                Button({ w.toDoubleOrNull()?.takeIf { it > 0 }?.let { s.weights[LocalDate.now().toString()] = it; s.save(); w = "" } }) { Text("Log") }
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
    }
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

val ACTS = listOf(Triple("Sedentary", "Little or no exercise", 1.2), Triple("Lightly active", "Exercise 1–3 days a week", 1.375),
    Triple("Moderately active", "Exercise 3–5 days a week", 1.55), Triple("Very active", "Hard exercise 6–7 days a week", 1.725),
    Triple("Extra active", "Physical job or training twice a day", 1.9))
val AIMS = listOf(Triple("Lose weight steadily", "About 0.5 kg per week", -500), Triple("Lose weight slowly", "About 0.25 kg per week", -250),
    Triple("Maintain weight", "Stay where you are", 0), Triple("Build muscle", "Small calorie surplus", 300))

fun bmr(p: Prof) = 10 * (p.wt.toDoubleOrNull() ?: 0.0) + 6.25 * (p.ht.toDoubleOrNull() ?: 0.0) - 5 * (p.age.toDoubleOrNull() ?: 0.0) + if (p.male) 5 else -161
fun tdee(p: Prof) = bmr(p) * ACTS[p.act].third
fun target(p: Prof) = maxOf(1200, (tdee(p) + AIMS[p.aim].third).roundToInt())
fun commit(s: Store, p: Prof) {
    s.prof = p; s.goal = target(p); s.setup = true
    p.wt.toDoubleOrNull()?.let { s.weights[LocalDate.now().toString()] = it }
    s.save()
}
val HERO = Brush.linearGradient(listOf(Color(0xFF0B3B35), Color(0xFF14705F)))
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
                    drawArc(color = if (left < 0) Color(0xFFFF8A65) else Color(0xFFFFC857), startAngle = -90f, sweepAngle = 360f * frac, useCenter = false, topLeft = tl, size = sz, style = st)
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
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold); Text(sub, style = MaterialTheme.typography.bodySmall) }
            if (on) Icon(Icons.Default.Check, null, tint = pr)
        }
    }
}

@Composable
fun Onboarding(s: Store) {
    var step by remember { mutableIntStateOf(0) }
    var p by remember { mutableStateOf(s.prof) }
    val ok = when (step) {
        0 -> (p.age.toDoubleOrNull() ?: 0.0) in 10.0..100.0
        1 -> (p.ht.toDoubleOrNull() ?: 0.0) > 50 && (p.wt.toDoubleOrNull() ?: 0.0) > 20
        else -> true
    }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LinearProgressIndicator(progress = { (step + 1) / 5f }, modifier = Modifier.fillMaxWidth())
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (step) {
                0 -> {
                    Text("Welcome to FitnessDay1", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Text("Free and simple calorie tracking. Let's calculate your daily calories (TDEE). First, a little about you.")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(p.male, { p = p.copy(male = true) }, { Text("Male") }); FilterChip(!p.male, { p = p.copy(male = false) }, { Text("Female") })
                    }
                    Num(p.age, "Age (years)", Modifier.fillMaxWidth()) { p = p.copy(age = it) }
                }
                1 -> {
                    Text("Your body", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Num(p.ht, "Height (cm)", Modifier.fillMaxWidth()) { p = p.copy(ht = it) }
                    Num(p.wt, "Weight (kg)", Modifier.fillMaxWidth()) { p = p.copy(wt = it) }
                }
                2 -> {
                    Text("How active are you?", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    ACTS.forEachIndexed { i, a -> Choice(a.first, a.second, p.act == i) { p = p.copy(act = i) } }
                }
                3 -> {
                    Text("What is your goal?", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    AIMS.forEachIndexed { i, a -> Choice(a.first, a.second, p.aim == i) { p = p.copy(aim = i) } }
                }
                else -> {
                    Text("Your plan", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    TdeeCard(p)
                    Text("Estimates only, not medical advice. Talk to a doctor before big diet changes.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (step > 0) OutlinedButton({ step-- }, Modifier.weight(1f)) { Text("Back") }
            Button({ if (step < 4) step++ else commit(s, p) }, Modifier.weight(2f), enabled = ok) { Text(if (step < 4) "Continue" else "Start tracking") }
        }
    }
}

@Composable
fun Profile(s: Store) {
    var p by remember { mutableStateOf(s.prof) }
    var manual by remember { mutableStateOf("") }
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
        item { Button({ if (bmr(p) > 0) commit(s, p) }, Modifier.fillMaxWidth()) { Text("Recalculate and save") } }
        item { Num(manual, "Or set your own goal (kcal)", Modifier.fillMaxWidth()) { manual = it } }
        item { OutlinedButton({ manual.toIntOrNull()?.takeIf { it in 800..6000 }?.let { s.goal = it; s.save(); manual = "" } }, Modifier.fillMaxWidth()) { Text("Save my goal") } }
        item { Text("Estimates only, not medical advice. Your data stays on this device. Barcode product data comes from Open Food Facts (openfoodfacts.org), available under the Open Database License.", style = MaterialTheme.typography.bodySmall) }
    }
}
