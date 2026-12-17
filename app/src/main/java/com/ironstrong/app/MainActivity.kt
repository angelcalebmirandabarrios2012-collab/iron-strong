@file:OptIn(ExperimentalMaterial3Api::class)

package com.ironstrong.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IronApp() }
    }
}

enum class Pantalla(val titulo: String) {
    HOY("Hoy"), EJERCICIOS("Ejercicios"), PROGRESO("Progreso"), PERFIL("Perfil")
}

val Azul = Color(0xFF5CC8FF)
val Rosa = Color(0xFFFF9FD2)
val Muted = Color(0xFF8FA3CF)
val Ink = Color(0xFF041229)
val NivelColores = listOf(
    Color(0xFFC9A06A), Color(0xFFB8C2CC), Color(0xFFFFD166),
    Color(0xFF5CC8FF), Color(0xFF4CF0C0), Color(0xFFFF9FD2)
)
val SUGERENCIAS = listOf(
    "Correr", "Caminar", "Flexiones", "Sentadillas", "Dominadas",
    "Press banca", "Plancha", "Abdominales", "Bicicleta", "Estiramientos"
)

private val Colores = darkColorScheme(
    primary = Azul,
    onPrimary = Ink,
    secondary = Rosa,
    onSecondary = Ink,
    background = Color(0xFF070B14),
    onBackground = Color(0xFFEAF3FF),
    surface = Color(0xFF121A2B),
    onSurface = Color(0xFFEAF3FF),
    surfaceVariant = Color(0xFF1B2640),
    onSurfaceVariant = Muted,
    outline = Color(0xFF1F3170)
)

@Composable
fun IronApp() {
    val ctx = LocalContext.current
    val estado = remember { Almacen.cargar(ctx) }
    var version by remember { mutableIntStateOf(0) }
    val cambio: () -> Unit = {
        Almacen.guardar(ctx, estado)
        version++
    }
    var pantalla by remember { mutableStateOf(Pantalla.HOY) }
    var fecha by remember { mutableStateOf(Logica.hoy()) }
    var abierto by remember { mutableStateOf<String?>(null) }
    var descansoFin by remember { mutableLongStateOf(0L) }
    val cajon = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = Colores) {
        ModalNavigationDrawer(
            drawerState = cajon,
            drawerContent = {
                ModalDrawerSheet {
                    Text(
                        "Iron Strong",
                        modifier = Modifier.padding(20.dp),
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        color = Rosa
                    )
                    Pantalla.values().forEach { p ->
                        NavigationDrawerItem(
                            label = { Text(p.titulo) },
                            selected = pantalla == p,
                            onClick = {
                                pantalla = p
                                abierto = null
                                scope.launch { cajon.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(pantalla.titulo, fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            TextButton(onClick = { scope.launch { cajon.open() } }) {
                                Text("☰", fontSize = 22.sp)
                            }
                        }
                    )
                }
            ) { pad ->
                Box(Modifier.padding(pad).fillMaxSize()) {
                    when (pantalla) {
                        Pantalla.HOY -> PantallaHoy(
                            e = estado,
                            version = version,
                            fecha = fecha,
                            onFecha = { fecha = it },
                            abierto = abierto,
                            onAbrir = { abierto = it },
                            cambio = cambio,
                            onDescanso = { s -> descansoFin = System.currentTimeMillis() + s * 1000L }
                        )
                        Pantalla.EJERCICIOS -> PantallaEjercicios(estado, version, cambio)
                        Pantalla.PROGRESO -> PantallaProgreso(estado, version)
                        Pantalla.PERFIL -> PantallaPerfil(estado, version, cambio)
                    }
                    BarraDescanso(descansoFin) { descansoFin = 0L }
                }
            }
        }
    }
}

@Composable
fun Tarjeta(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(titulo, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Muted)
            Spacer(Modifier.height(10.dp))
            Column { contenido() }
        }
    }
}

@Composable
fun Mini(valor: String, etiqueta: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valor, fontSize = 22.sp, fontWeight = FontWeight.Black, color = Rosa)
            Text(etiqueta, fontSize = 11.sp, color = Muted)
        }
    }
}

@Composable
fun Campo(etiqueta: String, valor: Double, onCambio: (Double) -> Unit, modifier: Modifier = Modifier) {
    var txt by remember { mutableStateOf(if (valor == 0.0) "" else Logica.fmt(valor)) }
    OutlinedTextField(
        value = txt,
        onValueChange = { t ->
            txt = t
            onCambio(t.replace(',', '.').toDoubleOrNull() ?: 0.0)
        },
        label = { Text(etiqueta) },
        singleLine = true,
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

@Composable
fun Anillo(p: Float, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            drawArc(Color(0xFF1B2A62), -90f, 360f, false, style = s)
            drawArc(Azul, -90f, 360f * p, false, style = s)
        }
        Text("${(p * 100).toInt()}%", fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

fun mensajeDia(n: Int, h: Int): String = when {
    n == 0 -> "Añade ejercicios para empezar"
    h == n -> "¡Día completo! Buen trabajo"
    h == 0 -> "Aún no has empezado"
    else -> "Te faltan ${n - h}"
}

@Composable
fun PantallaHoy(
    e: Estado,
    version: Int,
    fecha: String,
    onFecha: (String) -> Unit,
    abierto: String?,
    onAbrir: (String?) -> Unit,
    cambio: () -> Unit,
    onDescanso: (Int) -> Unit
) {
    val n = e.ejercicios.size
    val hechos = Logica.hechos(e, fecha)
    val progreso = if (n == 0) 0f else hechos.toFloat() / n
    val esHoy = fecha == Logica.hoy()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                (6 downTo 0).forEach { i ->
                    val d = Logica.desplazar(Logica.hoy(), -i)
                    val sel = d == fecha
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (sel) Azul else MaterialTheme.colorScheme.surface)
                            .clickable { onFecha(d) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(Logica.letraDia(d), fontSize = 12.sp, color = if (sel) Ink else Muted)
                        Text(
                            Logica.diaMes(d),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (sel) Ink else MaterialTheme.colorScheme.onSurface
                        )
                        if (Logica.activo(e, d)) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(if (sel) Ink else Rosa))
                        }
                    }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Anillo(progreso, Modifier.size(96.dp))
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("$hechos de $n", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Rosa)
                        Text(
                            if (esHoy) "ejercicios completados hoy" else "ejercicios de ese día",
                            color = Muted,
                            fontSize = 13.sp
                        )
                        Text(mensajeDia(n, hechos), color = Muted, fontSize = 13.sp)
                    }
                }
            }
        }
        item { ResumenMini(e, version) }
        if (e.plantillas.isNotEmpty() && n > 0) {
            item {
                Tarjeta("CARGAR PLANTILLA") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        e.plantillas.forEach { p ->
                            AssistChip(
                                onClick = {
                                    p.ids.forEach { id ->
                                        if (e.ejercicios.any { it.id == id }) Logica.regOrCrear(e, fecha, id).hecho = true
                                    }
                                    cambio()
                                },
                                label = { Text(p.nombre) }
                            )
                        }
                    }
                }
            }
        }
        if (n == 0) {
            item { Text("Añade tus ejercicios en el menú, en Ejercicios.", color = Muted) }
        }
        items(e.ejercicios, key = { it.id }) { x ->
            TarjetaEjercicio(
                e = e,
                f = fecha,
                x = x,
                abierto = abierto == x.id,
                onAbrir = { onAbrir(if (abierto == x.id) null else x.id) },
                cambio = cambio,
                onDescanso = onDescanso
            )
        }
        item {
            Tarjeta("NOTAS DEL DÍA") {
                OutlinedTextField(
                    value = e.notas[fecha] ?: "",
                    onValueChange = {
                        if (it.isBlank()) e.notas.remove(fecha) else e.notas[fecha] = it
                        cambio()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Cómo te sentiste, molestias, observaciones...") },
                    minLines = 3
                )
            }
        }
    }
}

@Composable
fun ResumenMini(e: Estado, version: Int) {
    val semana = Logica.semana(e, Logica.lunes(Logica.hoy()))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Mini("${Logica.racha(e)}", "Racha (días)", Modifier.weight(1f))
        Mini("$semana", "Esta semana", Modifier.weight(1f))
        Mini("${Logica.totalHechos(e)}", "Total hechos", Modifier.weight(1f))
    }
}

@Composable
fun TarjetaEjercicio(
    e: Estado,
    f: String,
    x: Ejercicio,
    abierto: Boolean,
    onAbrir: () -> Unit,
    cambio: () -> Unit,
    onDescanso: (Int) -> Unit
) {
    val r = Logica.reg(e, f, x.id)
    val ultima = Logica.ultima(e, x.id, f)
    val sug = Logica.sugerencia(e, x.id, f)
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (r?.hecho == true) Color(0xFF13243F) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = r?.hecho == true,
                    onCheckedChange = {
                        Logica.regOrCrear(e, f, x.id).hecho = it
                        cambio()
                    },
                    colors = CheckboxDefaults.colors(checkedColor = Azul, checkmarkColor = Ink)
                )
                Column(Modifier.weight(1f).clickable { onAbrir() }) {
                    Text(x.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(Logica.resumen(r).ifEmpty { "Toca para anotar series" }, color = Muted, fontSize = 13.sp)
                }
                Text(if (abierto) "▴" else "▾", color = Muted)
            }
            if (abierto) {
                key(f, x.id) {
                    val reg = Logica.regOrCrear(e, f, x.id)
                    Spacer(Modifier.height(8.dp))
                    key(reg.series.size) {
                        reg.series.forEachIndexed { i, s ->
                            FilaSerie(i, s, cambio) {
                                reg.series.removeAt(i)
                                cambio()
                            }
                        }
                    }
                    TextButton(onClick = {
                        val last = reg.series.lastOrNull()
                        reg.series.add(Serie(last?.reps ?: 0.0, last?.kg ?: 0.0))
                        cambio()
                    }) { Text("+ Añadir serie") }
                    Campo("Minutos", reg.min, { reg.min = it; cambio() }, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Descanso:", color = Muted, fontSize = 13.sp)
                        listOf(30, 60, 90).forEach { s ->
                            AssistChip(onClick = { onDescanso(s) }, label = { Text("${s}s") })
                        }
                    }
                    if (sug != null) {
                        Spacer(Modifier.height(8.dp))
                        AssistChip(onClick = {}, label = { Text(sug) })
                    }
                    if (ultima != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Última vez (${Logica.diaMes(ultima.first)}): ${Logica.resumen(ultima.second).ifEmpty { "sin datos" }}",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilaSerie(i: Int, s: Serie, cambio: () -> Unit, borrar: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("${i + 1}", color = Muted, modifier = Modifier.width(20.dp))
        Campo("Reps", s.reps, { s.reps = it; cambio() }, Modifier.weight(1f))
        Text("×", color = Muted)
        Campo("Kg", s.kg, { s.kg = it; cambio() }, Modifier.weight(1f))
        FilterChip(
            selected = s.fallo,
            onClick = { s.fallo = !s.fallo; cambio() },
            label = { Text("Fallo", fontSize = 12.sp) }
        )
        TextButton(onClick = borrar) { Text("✕") }
    }
}

@Composable
fun BoxScope.BarraDescanso(fin: Long, onFin: () -> Unit) {
    var restante by remember { mutableLongStateOf(0L) }
    LaunchedEffect(fin) {
        if (fin == 0L) {
            restante = 0L
            return@LaunchedEffect
        }
        while (true) {
            val s = ((fin - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
            restante = s
            if (s <= 0L) {
                onFin()
                break
            }
            delay(250L)
        }
    }
    if (restante > 0L) {
        Card(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2640))
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "⏱ Descanso ${restante / 60}:${(restante % 60).toString().padStart(2, '0')}",
                    fontWeight = FontWeight.Bold,
                    color = Rosa,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onFin) { Text("Parar") }
            }
        }
    }
}

@Composable
fun PantallaEjercicios(e: Estado, version: Int, cambio: () -> Unit) {
    var nuevo by remember { mutableStateOf("") }
    var nombrePlan by remember { mutableStateOf("") }
    var borrarId by remember { mutableStateOf<String?>(null) }
    val marcados = remember { mutableStateListOf<String>() }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Tarjeta("AÑADIR EJERCICIO") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nuevo,
                        onValueChange = { nuevo = it.take(40) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("Ej. Sentadillas") }
                    )
                    Button(onClick = {
                        Logica.agregar(e, nuevo)
                        nuevo = ""
                        cambio()
                    }) { Text("Añadir") }
                }
                Spacer(Modifier.height(10.dp))
                SUGERENCIAS.filter { s -> e.ejercicios.none { it.nombre.equals(s, true) } }
                    .chunked(3)
                    .forEach { fila ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            fila.forEach { s ->
                                AssistChip(onClick = {
                                    Logica.agregar(e, s)
                                    cambio()
                                }, label = { Text("+ $s", fontSize = 12.sp) })
                            }
                        }
                    }
            }
        }
        item {
            Tarjeta("MIS EJERCICIOS (${e.ejercicios.size})") {
                if (e.ejercicios.isEmpty()) Text("Aún no hay ejercicios.", color = Muted)
                e.ejercicios.forEach { x ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(x.nombre, fontWeight = FontWeight.Bold)
                            Text("${Logica.sesiones(e, x.id)} sesiones", color = Muted, fontSize = 12.sp)
                        }
                        TextButton(onClick = {
                            if (borrarId == x.id) {
                                Logica.quitarEjercicio(e, x.id)
                                borrarId = null
                                cambio()
                            } else {
                                borrarId = x.id
                            }
                        }) {
                            Text(
                                if (borrarId == x.id) "¿Seguro?" else "Quitar",
                                color = if (borrarId == x.id) Rosa else Muted
                            )
                        }
                    }
                }
            }
        }
        item {
            Tarjeta("META SEMANAL") {
                Text("¿Cuántos días quieres entrenar por semana?", color = Muted, fontSize = 13.sp)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    (0..7).forEach { n ->
                        FilterChip(
                            selected = e.meta == n,
                            onClick = { e.meta = n; cambio() },
                            label = { Text(if (n == 0) "Sin" else "$n") }
                        )
                    }
                }
            }
        }
        item {
            Tarjeta("PLANTILLAS DE RUTINA") {
                OutlinedTextField(
                    value = nombrePlan,
                    onValueChange = { nombrePlan = it.take(30) },
                    singleLine = true,
                    placeholder = { Text("Ej. Día de piernas") },
                    modifier = Modifier.fillMaxWidth()
                )
                e.ejercicios.forEach { x ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = x.id in marcados,
                            onCheckedChange = { c -> if (c) marcados.add(x.id) else marcados.remove(x.id) }
                        )
                        Text(x.nombre)
                    }
                }
                Button(onClick = {
                    if (nombrePlan.isNotBlank() && marcados.isNotEmpty()) {
                        e.plantillas.add(Plantilla(Logica.uid(), nombrePlan.trim(), marcados.toList()))
                        nombrePlan = ""
                        marcados.clear()
                        cambio()
                    }
                }) { Text("Guardar plantilla") }
                e.plantillas.forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.nombre, fontWeight = FontWeight.Bold)
                            Text(
                                p.ids.mapNotNull { id -> e.ejercicios.find { it.id == id }?.nombre }.joinToString(", "),
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = {
                            e.plantillas.remove(p)
                            cambio()
                        }) { Text("Quitar") }
                    }
                }
            }
        }
    }
}

@Composable
fun Grafica(pts: List<Pair<String, Double>>, unidad: String) {
    if (pts.size < 2) {
        Text("Necesitas al menos dos registros de este dato.", color = Muted, fontSize = 13.sp)
        return
    }
    val vals = pts.map { it.second }
    val mn0 = vals.min()
    val mx0 = vals.max()
    val mn = if (mn0 == mx0) mn0 - 1 else mn0
    val mx = if (mn0 == mx0) mx0 + 1 else mx0
    Column {
        Canvas(Modifier.fillMaxWidth().height(160.dp)) {
            val w = size.width
            val h = size.height
            fun px(i: Int): Float = if (pts.size == 1) 0f else i * w / (pts.size - 1)
            fun py(v: Double): Float = (h - ((v - mn) / (mx - mn) * h * 0.85 + h * 0.075)).toFloat()
            val path = Path()
            pts.forEachIndexed { i, p ->
                if (i == 0) path.moveTo(px(i), py(p.second)) else path.lineTo(px(i), py(p.second))
            }
            drawPath(path, Azul, style = Stroke(width = 6f))
            pts.forEachIndexed { i, p -> drawCircle(Rosa, 8f, Offset(px(i), py(p.second))) }
        }
        Text(
            "${Logica.diaMes(pts.first().first)} → ${Logica.diaMes(pts.last().first)} · $unidad",
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun PantallaProgreso(e: Estado, version: Int) {
    var exId by remember { mutableStateOf<String?>(null) }
    var metrica by remember { mutableStateOf("kg") }
    val elegido = e.ejercicios.find { it.id == exId } ?: e.ejercicios.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { NivelGeneral(e) }
        item { NivelesEjercicio(e) }
        item { Resumen(e) }
        item {
            Tarjeta("GRÁFICA") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf("kg" to "Peso", "min" to "Minutos", "reps" to "Reps").forEach { (k, t) ->
                        FilterChip(selected = metrica == k, onClick = { metrica = k }, label = { Text(t) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    e.ejercicios.forEach { x ->
                        FilterChip(
                            selected = elegido?.id == x.id,
                            onClick = { exId = x.id },
                            label = { Text(x.nombre) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (elegido != null) {
                    Grafica(Logica.serie(e, elegido.id, metrica), unidadDe(metrica))
                }
            }
        }
        item {
            Tarjeta("ÚLTIMAS 4 SEMANAS") { Calendario(e) }
        }
        item {
            Tarjeta("PROGRESO POR EJERCICIO") {
                e.ejercicios.forEach { x -> ProgresoEjercicio(e, x) }
                if (e.ejercicios.isEmpty()) Text("Añade ejercicios para ver tu progreso.", color = Muted)
            }
        }
    }
}

fun unidadDe(k: String): String = when (k) {
    "kg" -> "kg"
    "min" -> "min"
    else -> "reps"
}

@Composable
fun NivelGeneral(e: Estado) {
    val (i, f, conFuerza) = Logica.nivelGeneral(e)
    Tarjeta("NIVEL GENERAL") {
        Text(NIVELES[i], fontSize = 34.sp, fontWeight = FontWeight.Black, color = NivelColores[i])
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(progress = f.toFloat(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Text(
            if (i < 5) "Progreso hacia ${NIVELES[i + 1]}: ${(f * 100).toInt()}%" else "Nivel máximo alcanzado",
            color = Muted,
            fontSize = 13.sp
        )
        Text(
            if (conFuerza) "Calculado con tu fuerza (70%) y tu constancia de 30 días (30%)."
            else "Por ahora solo con tu constancia. Completa tu perfil y anota peso y repeticiones.",
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun NivelesEjercicio(e: Estado) {
    Tarjeta("NIVEL POR EJERCICIO") {
        if (!Logica.perfilOk(e.perfil)) {
            Text("Completa tu perfil (edad, estatura y peso) en la sección Perfil.", color = Muted)
            return@Tarjeta
        }
        val lista = Logica.nivelesEj(e)
        if (lista.isEmpty()) Text("Anota series con peso y repeticiones para ver tu nivel.", color = Muted)
        lista.forEach { a ->
            Column(Modifier.padding(vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(a.ejercicio.nombre, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(NIVELES[a.nivel], color = NivelColores[a.nivel], fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                LinearProgressIndicator(progress = a.frac.toFloat(), modifier = Modifier.fillMaxWidth())
                Text(
                    "1RM estimado: ${Logica.fmt(a.e1)} kg" +
                        if (a.nivel < 5) " · Para ${NIVELES[a.nivel + 1]}: ${Logica.fmt(maxOf(0.0, a.falta))} kg más" else "",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun Resumen(e: Estado) {
    val t = Logica.hoy()
    var act30 = 0
    for (i in 0 until 30) if (Logica.activo(e, Logica.desplazar(t, -i))) act30++
    Tarjeta("RESUMEN") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Mini("${Logica.racha(e)}", "Racha actual", Modifier.weight(1f))
            Mini("${Logica.mejorRacha(e)}", "Mejor racha", Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Mini("$act30", "Días activos (30)", Modifier.weight(1f))
            Mini("${Logica.totalHechos(e)}", "Ejercicios hechos", Modifier.weight(1f))
        }
    }
}

@Composable
fun Calendario(e: Estado) {
    val t = Logica.hoy()
    val ini = Logica.desplazar(Logica.lunes(t), -21)
    Column {
        Row(Modifier.fillMaxWidth()) {
            listOf("L", "M", "X", "J", "V", "S", "D").forEach {
                Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 11.sp, color = Muted)
            }
        }
        for (w in 0 until 4) {
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (dd in 0 until 7) {
                    val d = Logica.desplazar(ini, w * 7 + dd)
                    val fr = if (e.ejercicios.isEmpty()) 0f else Logica.hechos(e, d).toFloat() / e.ejercicios.size
                    val futuro = d > t
                    val color = if (fr > 0f && !futuro) Azul.copy(alpha = 0.25f + 0.75f * fr) else Color(0xFF17245A)
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(color)
                    )
                }
            }
        }
    }
}

@Composable
fun ProgresoEjercicio(e: Estado, x: Ejercicio) {
    val clave = listOf("kg", "min", "reps").firstOrNull { Logica.serie(e, x.id, it).isNotEmpty() }
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(x.nombre, fontWeight = FontWeight.Bold)
        if (clave == null) {
            Text("Anota peso, minutos o repeticiones para ver tu mejora.", color = Muted, fontSize = 12.sp)
        } else {
            val pts = Logica.serie(e, x.id, clave)
            val u = unidadDe(clave)
            val rec = pts.maxOf { it.second }
            val delta = if (pts.size >= 2) pts.last().second - pts.first().second else null
            val extra = if (delta != null) " · " + (if (delta >= 0) "+" else "") + Logica.fmt(delta) + " $u" else ""
            Text(
                "Récord: ${Logica.fmt(rec)} $u · Último: ${Logica.fmt(pts.last().second)} $u$extra",
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun PantallaPerfil(e: Estado, version: Int, cambio: () -> Unit) {
    val p = e.perfil
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Tarjeta("PERFIL") {
                Campo("Edad", p.edad.toDouble(), { p.edad = it.toInt(); cambio() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Campo("Estatura (cm)", p.estatura.toDouble(), { p.estatura = it.toInt(); cambio() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Campo("Peso (kg)", p.peso, { p.peso = it; cambio() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Text("Sexo", color = Muted, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("m" to "Hombre", "f" to "Mujer", "" to "Sin indicar").forEach { (k, t) ->
                        FilterChip(selected = p.sexo == k, onClick = { p.sexo = k; cambio() }, label = { Text(t) })
                    }
                }
            }
        }
        item {
            Tarjeta("CÁLCULO") {
                if (Logica.perfilOk(p)) {
                    Text("Masa magra estimada: ${Logica.fmt(Logica.masaMagra(p))} kg")
                    Text("Factor de edad: ${(Logica.factorEdad(p.edad) * 100).toInt()}%")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Tu 1RM se estima con la fórmula de Epley y se compara con esta capacidad para cada ejercicio. Son valores orientativos.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                } else {
                    Text(
                        "Completa edad (10 a 100), estatura (100 a 230 cm) y peso (30 a 250 kg).",
                        color = Muted
                    )
                }
            }
        }
    }
}
