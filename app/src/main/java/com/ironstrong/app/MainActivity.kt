@file:OptIn(ExperimentalMaterial3Api::class)

package com.ironstrong.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IronApp() }
    }
}

enum class Tab(val titulo: String, val icono: String) {
    HOY("Hoy", "🏠"), EJERCICIOS("Ejercicios", "🏋️"), PROGRESO("Progreso", "📈"), PERFIL("Perfil", "👤")
}

val Azul = Color(0xFF38BDF8)
val Rosa = Color(0xFFA5B4FC)
val Muted = Color(0xFF94A3B8)
val Ink = Color(0xFF0B1220)
val Tarjeta = Color(0xFF131B2C)
val BordeSuave = Color(0xFF243047)
val NivelColores = listOf(
    Color(0xFFC08457), Color(0xFF94A3B8), Color(0xFFFBBF24),
    Color(0xFF38BDF8), Color(0xFF34D399), Color(0xFFA5B4FC)
)
val SUGERENCIAS = listOf("Correr", "Flexiones", "Sentadillas", "Dominadas", "Press banca", "Plancha")

private val Colores = darkColorScheme(
    primary = Azul,
    onPrimary = Ink,
    secondary = Rosa,
    background = Color(0xFF0A0F1A),
    onBackground = Color(0xFFF1F5F9),
    surface = Tarjeta,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Muted,
    outline = Color(0xFF243047)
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
    var tab by remember { mutableStateOf(Tab.HOY) }
    var fecha by remember { mutableStateOf(Logica.hoy()) }
    var abierto by remember { mutableStateOf<String?>(null) }
    var descansoFin by remember { mutableLongStateOf(0L) }

    MaterialTheme(colorScheme = Colores) {
        Scaffold(
            containerColor = Color(0xFF0A0F1A),
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Iron Strong", fontWeight = FontWeight.Black, color = Rosa) }
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF0B1220), tonalElevation = 0.dp) {
                    Tab.values().forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t },
                            icon = { Text(t.icono, fontSize = 20.sp) },
                            label = { Text(t.titulo, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Azul.copy(alpha = 0.18f),
                                selectedTextColor = Rosa
                            )
                        )
                    }
                }
            }
        ) { pad ->
            Box(Modifier.padding(pad).fillMaxSize()) {
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
                    label = "tab"
                ) { t ->
                    when (t) {
                        Tab.HOY -> PantallaHoy(
                            e = estado,
                            version = version,
                            fecha = fecha,
                            onFecha = { fecha = it },
                            abierto = abierto,
                            onAbrir = { abierto = it },
                            cambio = cambio,
                            onDescanso = { s -> descansoFin = System.currentTimeMillis() + s * 1000L }
                        )
                        Tab.EJERCICIOS -> PantallaEjercicios(estado, version, cambio)
                        Tab.PROGRESO -> PantallaProgreso(estado, version)
                        Tab.PERFIL -> PantallaPerfil(estado, version, cambio)
                    }
                }
                BarraDescanso(descansoFin) { descansoFin = 0L }
            }
        }
    }
}

@Composable
fun Tarjeta(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth().border(1.dp, BordeSuave, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Tarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                titulo.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                color = Muted
            )
            Spacer(Modifier.height(10.dp))
            Column { contenido() }
        }
    }
}

@Composable
fun Mini(valor: String, etiqueta: String, modifier: Modifier = Modifier) {
    Card(
        modifier.border(1.dp, BordeSuave, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Tarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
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
fun Stepper(unidad: String, valor: Double, paso: Double, onCambio: (Double) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledTonalButton(
            onClick = { onCambio(max(0.0, valor - paso)) },
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(34.dp)
        ) { Text("−", fontSize = 18.sp) }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(56.dp)
        ) {
            Text(Logica.fmt(valor), fontWeight = FontWeight.Black, fontSize = 18.sp)
            Text(unidad, color = Muted, fontSize = 10.sp)
        }
        FilledTonalButton(
            onClick = { onCambio(valor + paso) },
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(34.dp)
        ) { Text("+", fontSize = 18.sp) }
    }
}

@Composable
fun CheckGrande(hecho: Boolean, onClick: () -> Unit) {
    val fondo by animateColorAsState(if (hecho) Azul else Color.Transparent, tween(250), label = "chk")
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(fondo)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(44.dp)) {
            if (!hecho) {
                drawCircle(Muted, radius = size.minDimension / 2 - 2f, style = Stroke(width = 3f))
            } else {
                val p = Path().apply {
                    moveTo(size.width * 0.28f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.68f)
                    lineTo(size.width * 0.74f, size.height * 0.34f)
                }
                drawPath(p, Ink, style = Stroke(width = 5f, cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
fun Anillo(p: Float, modifier: Modifier) {
    val animado by animateFloatAsState(p, tween(700), label = "anillo")
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            drawArc(Color(0xFF1E293B), -90f, 360f, false, style = s)
            drawArc(Azul, -90f, 360f * animado, false, style = s)
        }
        Text("${(animado * 100).toInt()}%", fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

fun mensajeDia(n: Int, h: Int): String = when {
    n == 0 -> "Añade ejercicios para empezar"
    h == n -> "¡Día completo! 🎉"
    h == 0 -> "Empieza cuando quieras"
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                (6 downTo 0).forEach { i ->
                    val d = Logica.desplazar(Logica.hoy(), -i)
                    val sel = d == fecha
                    val fondo by animateColorAsState(if (sel) Azul else Tarjeta, tween(250), label = "dia")
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(fondo)
                            .clickable { onFecha(d) }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(Logica.letraDia(d), fontSize = 11.sp, color = if (sel) Ink else Muted)
                        Text(
                            Logica.diaMes(d),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (sel) Ink else Color(0xFFF1F5F9)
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
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Anillo(progreso, Modifier.size(100.dp))
                    Spacer(Modifier.width(18.dp))
                    Column {
                        Text("$hechos de $n", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Rosa)
                        Text(
                            if (esHoy) "ejercicios de hoy" else "ejercicios de ese día",
                            color = Muted,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(mensajeDia(n, hechos), color = Azul, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (e.plantillas.isNotEmpty() && n > 0) {
            item {
                Tarjeta("CARGAR PLANTILLA") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        e.plantillas.forEach { p ->
                            AssistChip(
                                onClick = {
                                    p.ids.forEach { id ->
                                        if (e.ejercicios.any { it.id == id }) {
                                            Logica.regOrCrear(e, fecha, id).hecho = true
                                        }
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
            item { Tarjeta("SIN EJERCICIOS") { Text("Ve a la pestaña Ejercicios y añade los tuyos.", color = Muted) } }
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
                    placeholder = { Text("Cómo te sentiste...") },
                    minLines = 2
                )
            }
        }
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
    val hecho = r?.hecho == true
    val fondo by animateColorAsState(
        if (hecho) Color(0xFF1E3A5F) else Tarjeta, tween(300), label = "ej"
    )
    Card(
        Modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = fondo)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CheckGrande(hecho) {
                    Logica.regOrCrear(e, f, x.id).let { it.hecho = !it.hecho }
                    cambio()
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).clickable { onAbrir() }) {
                    Text(x.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(Logica.resumen(r).ifEmpty { "Toca para anotar" }, color = Muted, fontSize = 13.sp)
                }
                Text(if (abierto) "⌃" else "⌄", color = Muted, fontSize = 20.sp)
            }
            if (abierto) {
                key(f, x.id) {
                    Detalle(e, f, x, cambio, onDescanso)
                }
            }
        }
    }
}

@Composable
fun Detalle(e: Estado, f: String, x: Ejercicio, cambio: () -> Unit, onDescanso: (Int) -> Unit) {
    val reg = Logica.regOrCrear(e, f, x.id)
    Spacer(Modifier.height(12.dp))
    key(reg.series.size) {
        reg.series.forEachIndexed { i, s ->
            FilaSerie(i, s, cambio) {
                reg.series.removeAt(i)
                cambio()
            }
        }
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedButton(onClick = {
            val l = reg.series.lastOrNull()
            reg.series.add(Serie(l?.reps ?: 10.0, l?.kg ?: 0.0))
            cambio()
        }) { Text("+ Serie") }
        listOf(30, 60, 90).forEach { s ->
            AssistChip(onClick = { onDescanso(s) }, label = { Text("${s}s") })
        }
    }
    Logica.sugerencia(e, x.id, f)?.let { txt ->
        Spacer(Modifier.height(10.dp))
        AssistChip(onClick = {}, label = { Text(txt, color = Rosa) })
    }
    Logica.ultima(e, x.id, f)?.let { (d, rr) ->
        Spacer(Modifier.height(6.dp))
        Text(
            "Última vez (${Logica.diaMes(d)}): ${Logica.resumen(rr).ifEmpty { "sin datos" }}",
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun FilaSerie(i: Int, s: Serie, cambio: () -> Unit, borrar: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("S${i + 1}", color = Muted, fontSize = 12.sp, modifier = Modifier.width(30.dp))
        Stepper("reps", s.reps, 1.0) { s.reps = it; cambio() }
        Stepper("kg", s.kg, 2.5) { s.kg = it; cambio() }
        Spacer(Modifier.weight(1f))
        FilterChip(
            selected = s.fallo,
            onClick = { s.fallo = !s.fallo; cambio() },
            label = { Text("Fallo", fontSize = 12.sp) }
        )
        TextButton(onClick = borrar) { Text("✕", color = Muted) }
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
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "⏱ ${restante / 60}:${(restante % 60).toString().padStart(2, '0')}",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Tarjeta("AÑADIR") {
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    SUGERENCIAS.filter { s -> e.ejercicios.none { it.nombre.equals(s, true) } }.forEach { s ->
                        AssistChip(onClick = {
                            Logica.agregar(e, s)
                            cambio()
                        }, label = { Text("+ $s") })
                    }
                }
            }
        }
        item {
            Tarjeta("MIS EJERCICIOS (${e.ejercicios.size})") {
                if (e.ejercicios.isEmpty()) Text("Aún no hay ejercicios.", color = Muted)
                e.ejercicios.forEach { x ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    (0..7).forEach { n ->
                        FilterChip(
                            selected = e.meta == n,
                            onClick = { e.meta = n; cambio() },
                            label = { Text(if (n == 0) "Sin meta" else "$n días") }
                        )
                    }
                }
            }
        }
        item {
            Tarjeta("PLANTILLAS") {
                OutlinedTextField(
                    value = nombrePlan,
                    onValueChange = { nombrePlan = it.take(30) },
                    singleLine = true,
                    placeholder = { Text("Ej. Día de piernas") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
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
                        Text(p.nombre, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { e.plantillas.remove(p); cambio() }) { Text("Quitar", color = Muted) }
                    }
                }
            }
        }
    }
}

@Composable
fun NivelCard(e: Estado) {
    val (i, f, conFuerza) = Logica.nivelGeneral(e)
    val animado by animateFloatAsState(f.toFloat(), tween(700), label = "nivel")
    Tarjeta("NIVEL GENERAL") {
        Text(NIVELES[i], fontSize = 36.sp, fontWeight = FontWeight.Black, color = NivelColores[i])
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(progress = animado, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Text(
            if (i < 5) "Siguiente nivel: ${NIVELES[i + 1]} (${(f * 100).toInt()}%)" else "Nivel máximo",
            color = Muted,
            fontSize = 13.sp
        )
        if (!conFuerza) {
            Text("Completa tu perfil y anota peso para sumar tu fuerza.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
fun BarrasSemana(e: Estado) {
    val dias = (6 downTo 0).map { Logica.desplazar(Logica.hoy(), -it) }
    val vals = dias.map { d -> if (e.ejercicios.isEmpty()) 0f else Logica.hechos(e, d).toFloat() / e.ejercicios.size }
    Row(
        Modifier.fillMaxWidth().height(130.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        vals.forEachIndexed { i, v ->
            val alto by animateFloatAsState(v, tween(600), label = "barra")
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height((96f * alto).coerceAtLeast(4f).dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (v > 0f) Azul else Color(0xFF1E293B))
                )
                Spacer(Modifier.height(4.dp))
                Text(Logica.letraDia(dias[i]), fontSize = 11.sp, color = Muted)
            }
        }
    }
}

@Composable
fun PantallaProgreso(e: Estado, version: Int) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { NivelCard(e) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Mini("${Logica.racha(e)}", "Racha actual", Modifier.weight(1f))
                Mini("${Logica.mejorRacha(e)}", "Mejor racha", Modifier.weight(1f))
                Mini("${Logica.totalHechos(e)}", "Total", Modifier.weight(1f))
            }
        }
        item {
            Tarjeta("ÚLTIMOS 7 DÍAS") { BarrasSemana(e) }
        }
        item {
            Tarjeta("RÉCORDS") {
                val filas = e.ejercicios.mapNotNull { x ->
                    val kg = Logica.serie(e, x.id, "kg")
                    val min = Logica.serie(e, x.id, "min")
                    val reps = Logica.serie(e, x.id, "reps")
                    when {
                        kg.isNotEmpty() -> Triple(x.nombre, kg.maxOf { it.second }, "kg")
                        min.isNotEmpty() -> Triple(x.nombre, min.maxOf { it.second }, "min")
                        reps.isNotEmpty() -> Triple(x.nombre, reps.maxOf { it.second }, "reps")
                        else -> null
                    }
                }
                if (filas.isEmpty()) Text("Anota peso o repeticiones para ver tus récords.", color = Muted)
                filas.forEach { (nombre, valor, unidad) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text(nombre, modifier = Modifier.weight(1f))
                        Text("${Logica.fmt(valor)} $unidad", color = Rosa, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaPerfil(e: Estado, version: Int, cambio: () -> Unit) {
    val p = e.perfil
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Tarjeta("TUS DATOS") {
                Campo("Edad", p.edad.toDouble(), { p.edad = it.toInt(); cambio() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Campo("Estatura (cm)", p.estatura.toDouble(), { p.estatura = it.toInt(); cambio() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Campo("Peso (kg)", p.peso, { p.peso = it; cambio() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("m" to "Hombre", "f" to "Mujer", "" to "Sin indicar").forEach { (k, t) ->
                        FilterChip(selected = p.sexo == k, onClick = { p.sexo = k; cambio() }, label = { Text(t) })
                    }
                }
            }
        }
        item { TarjetaRecordatorio() }
        item {
            Tarjeta("CÁLCULO") {
                if (Logica.perfilOk(p)) {
                    Text("Masa magra estimada: ${Logica.fmt(Logica.masaMagra(p))} kg")
                    Text("Factor de edad: ${(Logica.factorEdad(p.edad) * 100).toInt()}%")
                } else {
                    Text("Completa edad (10 a 100), estatura (100 a 230 cm) y peso (30 a 250 kg).", color = Muted)
                }
            }
        }
    }
}

@Composable
fun TarjetaRecordatorio() {
    val ctx = LocalContext.current
    var c by remember { mutableStateOf(Recordatorio.cargar(ctx)) }
    var mensaje by remember { mutableStateOf(c.mensaje) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun aplicar(nuevo: Config) {
        c = nuevo
        Recordatorio.guardar(ctx, nuevo)
    }

    Tarjeta("RECORDATORIO") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Activado", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Switch(
                checked = c.activo,
                onCheckedChange = { on ->
                    if (on && Build.VERSION.SDK_INT >= 33) pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                    aplicar(c.copy(activo = on))
                }
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Hora", modifier = Modifier.weight(1f))
            Stepper("hora", c.hora.toDouble(), 1.0) { aplicar(c.copy(hora = it.toInt().coerceIn(0, 23))) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Minutos", modifier = Modifier.weight(1f))
            Stepper("min", c.minuto.toDouble(), 5.0) { aplicar(c.copy(minuto = it.toInt().coerceIn(0, 55))) }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(2 to "L", 3 to "M", 4 to "X", 5 to "J", 6 to "V", 7 to "S", 1 to "D").forEach { (d, nombre) ->
                FilterChip(
                    selected = d in c.dias,
                    onClick = { aplicar(c.copy(dias = if (d in c.dias) c.dias - d else c.dias + d)) },
                    label = { Text(nombre) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = mensaje,
            onValueChange = { mensaje = it.take(60) },
            label = { Text("Tu mensaje") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { aplicar(c.copy(mensaje = mensaje.ifBlank { "¡Hora de entrenar!" })) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar recordatorio") }
        Spacer(Modifier.height(6.dp))
        Text(
            if (c.activo) "Suena a las ${"%02d".format(c.hora)}:${"%02d".format(c.minuto)} en los días marcados."
            else "Recordatorio desactivado.",
            color = Muted,
            fontSize = 12.sp
        )
    }
}
