package com.ironstrong.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

data class Serie(var reps: Double = 0.0, var kg: Double = 0.0, var fallo: Boolean = false)
data class Ejercicio(val id: String, var nombre: String)
data class Registro(var hecho: Boolean = false, val series: MutableList<Serie> = mutableListOf(), var min: Double = 0.0)
data class Perfil(var edad: Int = 0, var estatura: Int = 0, var peso: Double = 0.0, var sexo: String = "")
data class Plantilla(val id: String, val nombre: String, val ids: List<String>)

val NIVELES = listOf("Principiante", "Novato", "Intermedio", "Avanzado", "Élite", "Titán")
val UMBRAL_FUERZA = listOf(0.0, 0.67, 1.0, 1.42, 1.87, 2.33)
val UMBRAL_CONSTANCIA = listOf(0, 4, 8, 12, 18, 24)

class Estado {
    val ejercicios = mutableListOf<Ejercicio>()
    val registros = mutableMapOf<String, MutableMap<String, Registro>>()
    val notas = mutableMapOf<String, String>()
    val plantillas = mutableListOf<Plantilla>()
    var meta = 0
    var perfil = Perfil()
}

object Almacen {
    private const val PREF = "ironstrong"
    private const val CLAVE = "estado"

    fun cargar(ctx: Context): Estado {
        val e = Estado()
        val texto = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(CLAVE, null) ?: return e
        try {
            val o = JSONObject(texto)
            val ex = o.optJSONArray("ejercicios") ?: JSONArray()
            for (i in 0 until ex.length()) {
                val x = ex.getJSONObject(i)
                e.ejercicios.add(Ejercicio(x.getString("id"), x.getString("nombre")))
            }
            val reg = o.optJSONObject("registros") ?: JSONObject()
            for (f in reg.keys()) {
                val dia = mutableMapOf<String, Registro>()
                val d = reg.getJSONObject(f)
                for (id in d.keys()) {
                    val r = d.getJSONObject(id)
                    val lista = mutableListOf<Serie>()
                    val sa = r.optJSONArray("series") ?: JSONArray()
                    for (j in 0 until sa.length()) {
                        val s = sa.getJSONObject(j)
                        lista.add(Serie(s.optDouble("reps", 0.0), s.optDouble("kg", 0.0), s.optBoolean("fallo", false)))
                    }
                    dia[id] = Registro(r.optBoolean("hecho", false), lista, r.optDouble("min", 0.0))
                }
                e.registros[f] = dia
            }
            val no = o.optJSONObject("notas") ?: JSONObject()
            for (k in no.keys()) e.notas[k] = no.getString(k)
            val pl = o.optJSONArray("plantillas") ?: JSONArray()
            for (i in 0 until pl.length()) {
                val p = pl.getJSONObject(i)
                val ids = p.getJSONArray("ids")
                e.plantillas.add(Plantilla(p.getString("id"), p.getString("nombre"), (0 until ids.length()).map { ids.getString(it) }))
            }
            e.meta = o.optInt("meta", 0)
            val pf = o.optJSONObject("perfil") ?: JSONObject()
            e.perfil = Perfil(pf.optInt("edad", 0), pf.optInt("estatura", 0), pf.optDouble("peso", 0.0), pf.optString("sexo", ""))
        } catch (_: Exception) {
        }
        return e
    }

    fun guardar(ctx: Context, e: Estado) {
        val o = JSONObject()
        val ex = JSONArray()
        e.ejercicios.forEach { ex.put(JSONObject().put("id", it.id).put("nombre", it.nombre)) }
        o.put("ejercicios", ex)
        val reg = JSONObject()
        e.registros.forEach { (f, dia) ->
            val d = JSONObject()
            dia.forEach { (id, r) ->
                val sa = JSONArray()
                r.series.forEach { sa.put(JSONObject().put("reps", it.reps).put("kg", it.kg).put("fallo", it.fallo)) }
                d.put(id, JSONObject().put("hecho", r.hecho).put("series", sa).put("min", r.min))
            }
            reg.put(f, d)
        }
        o.put("registros", reg)
        val no = JSONObject()
        e.notas.forEach { (k, v) -> no.put(k, v) }
        o.put("notas", no)
        val pl = JSONArray()
        e.plantillas.forEach { p -> pl.put(JSONObject().put("id", p.id).put("nombre", p.nombre).put("ids", JSONArray(p.ids))) }
        o.put("plantillas", pl)
        o.put("meta", e.meta)
        o.put("perfil", JSONObject().put("edad", e.perfil.edad).put("estatura", e.perfil.estatura).put("peso", e.perfil.peso).put("sexo", e.perfil.sexo))
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(CLAVE, o.toString()).apply()
    }
}

object Logica {
    private val TABLA_EJ = listOf(
        listOf("banca", "bench", "pecho") to 1.0,
        listOf("militar", "hombro", "ohp") to 0.62,
        listOf("prensa") to 2.4,
        listOf("sentadilla", "squat", "zancada") to 1.33,
        listOf("muerto", "deadlift", "hip thrust") to 1.67,
        listOf("remo", "row") to 0.9,
        listOf("dominada", "jalon", "polea") to 0.85,
        listOf("curl", "biceps") to 0.5,
        listOf("triceps", "fondos") to 0.55
    )

    fun uid(): String = System.currentTimeMillis().toString(36) + (Math.random() * 1e9).toLong().toString(36)
    fun hoy(): String = LocalDate.now().toString()
    fun desplazar(f: String, n: Int): String = LocalDate.parse(f).plusDays(n.toLong()).toString()
    fun lunes(f: String): String {
        val d = LocalDate.parse(f)
        return d.minusDays(((d.dayOfWeek.value + 6) % 7).toLong()).toString()
    }
    fun letraDia(f: String): String = listOf("D", "L", "M", "X", "J", "V", "S")[LocalDate.parse(f).dayOfWeek.value % 7]
    fun diaMes(f: String): String {
        val d = LocalDate.parse(f)
        return "${d.dayOfMonth}/${d.monthValue}"
    }

    fun fmt(n: Double): String = if (n % 1.0 == 0.0) n.toLong().toString() else "%.1f".format(n)

    fun reg(e: Estado, f: String, id: String): Registro? = e.registros[f]?.get(id)
    fun regOrCrear(e: Estado, f: String, id: String): Registro =
        e.registros.getOrPut(f) { mutableMapOf() }.getOrPut(id) { Registro() }
    fun hechos(e: Estado, f: String): Int = e.ejercicios.count { reg(e, f, it.id)?.hecho == true }
    fun activo(e: Estado, f: String): Boolean = hechos(e, f) > 0
    fun semana(e: Estado, lunes: String): Int = (0..6).count { activo(e, desplazar(lunes, it)) }
    fun totalHechos(e: Estado): Int = e.registros.keys.sumOf { hechos(e, it) }
    fun sesiones(e: Estado, id: String): Int = e.registros.values.count { it[id]?.hecho == true }

    fun racha(e: Estado): Int {
        var d = hoy()
        if (!activo(e, d)) d = desplazar(d, -1)
        var n = 0
        while (activo(e, d)) {
            n++
            d = desplazar(d, -1)
        }
        return n
    }

    fun mejorRacha(e: Estado): Int {
        val dias = e.registros.keys.filter { activo(e, it) }.sorted()
        var best = 0
        var cur = 0
        var prev: String? = null
        for (d in dias) {
            cur = if (prev != null && desplazar(prev, 1) == d) cur + 1 else 1
            if (cur > best) best = cur
            prev = d
        }
        return best
    }

    fun agregar(e: Estado, nombre: String) {
        val n = nombre.trim().replace(Regex("\\s+"), " ").take(40)
        if (n.isEmpty() || e.ejercicios.any { it.nombre.equals(n, true) }) return
        e.ejercicios.add(Ejercicio(uid(), n))
    }

    fun quitarEjercicio(e: Estado, id: String) {
        e.ejercicios.removeAll { it.id == id }
        e.registros.values.forEach { it.remove(id) }
        e.plantillas.replaceAll { p -> p.copy(ids = p.ids.filter { it != id }) }
    }

    fun resumen(r: Registro?): String {
        if (r == null) return ""
        val p = mutableListOf<String>()
        val s = r.series
        if (s.isNotEmpty()) {
            p.add("${s.size}×${fmt(s.maxOf { it.reps })}")
            val kg = s.maxOf { it.kg }
            if (kg > 0) p.add("${fmt(kg)} kg")
            if (s.any { it.fallo }) p.add("fallo")
        }
        if (r.min > 0) p.add("${fmt(r.min)} min")
        return p.joinToString(" · ")
    }

    fun ultima(e: Estado, id: String, f: String): Pair<String, Registro>? =
        e.registros.keys.filter { it < f }.sortedDescending().firstNotNullOfOrNull { d ->
            reg(e, d, id)?.takeIf { it.hecho || it.series.isNotEmpty() }?.let { d to it }
        }

    fun sugerencia(e: Estado, id: String, f: String): String? {
        val (_, r) = ultima(e, id, f) ?: return null
        val w = r.series.maxOfOrNull { it.kg } ?: 0.0
        val reps = r.series.maxOfOrNull { it.reps } ?: 0.0
        if (w <= 0 || reps <= 0) return null
        return if (reps < 12) "Sugerencia: ${fmt(w)} kg × ${fmt(reps + 1)} reps"
        else "Sugerencia: ${fmt(w + 2.5)} kg × 8 reps"
    }

    fun serie(e: Estado, id: String, clave: String): List<Pair<String, Double>> =
        e.registros.keys.sorted().mapNotNull { d ->
            val r = reg(e, d, id)?.takeIf { it.hecho } ?: return@mapNotNull null
            val v = when (clave) {
                "kg" -> r.series.maxOfOrNull { it.kg } ?: 0.0
                "reps" -> r.series.maxOfOrNull { it.reps } ?: 0.0
                else -> r.min
            }
            if (v > 0) d to v else null
        }

    fun e1(e: Estado, id: String): Double {
        var best = 0.0
        e.registros.values.forEach { dia ->
            val r = dia[id] ?: return@forEach
            if (!r.hecho) return@forEach
            r.series.forEach { s ->
                if (s.reps > 0 && s.kg > 0) {
                    val rr = min(s.reps + if (s.fallo) 0.0 else 2.0, 12.0)
                    val v = if (s.reps == 1.0 && s.fallo) s.kg else s.kg * (1 + rr / 30)
                    if (v > best) best = v
                }
            }
        }
        return best
    }

    fun perfilOk(p: Perfil): Boolean = p.edad in 10..100 && p.estatura in 100..230 && p.peso in 30.0..250.0

    fun masaMagra(p: Perfil): Double {
        val m = 0.407 * p.peso + 0.267 * p.estatura - 19.2
        val f = 0.252 * p.peso + 0.473 * p.estatura - 48.3
        val v = when (p.sexo) {
            "m" -> m
            "f" -> f
            else -> (m + f) / 2
        }
        return max(20.0, v)
    }

    fun factorEdad(a: Int): Double =
        if (a < 25) max(0.7, 0.7 + (a - 14) * 0.3 / 11)
        else if (a < 40) 1.0
        else max(0.55, 1 - (a - 39) * 0.011)

    fun factorSexo(s: String): Double = when (s) {
        "m" -> 1.0
        "f" -> 0.62
        else -> 0.81
    }

    fun factorEjercicio(nombre: String): Double {
        val n = java.text.Normalizer.normalize(nombre.lowercase(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")
        return TABLA_EJ.firstOrNull { (claves, _) -> claves.any { n.contains(it) } }?.second ?: 0.8
    }

    fun nivel(r: Double): Pair<Int, Double> {
        var i = 0
        while (i < 5 && r >= UMBRAL_FUERZA[i + 1]) i++
        val f = if (i < 5) (r - UMBRAL_FUERZA[i]) / (UMBRAL_FUERZA[i + 1] - UMBRAL_FUERZA[i]) else 1.0
        return i to f
    }

    class NivelEj(val ejercicio: Ejercicio, val e1: Double, val nivel: Int, val frac: Double, val falta: Double)

    fun nivelesEj(e: Estado): List<NivelEj> {
        val p = e.perfil
        if (!perfilOk(p)) return emptyList()
        val base = masaMagra(p) * factorEdad(p.edad) * factorSexo(p.sexo)
        return e.ejercicios.mapNotNull { x ->
            val v = e1(e, x.id)
            if (v <= 0) null
            else {
                val cap = base * factorEjercicio(x.nombre)
                val (i, f) = nivel(v / cap)
                NivelEj(x, v, i, f, if (i < 5) UMBRAL_FUERZA[i + 1] * cap - v else 0.0)
            }
        }
    }

    fun nivelGeneral(e: Estado): Triple<Int, Double, Boolean> {
        var n = 0
        for (i in 0 until 30) if (activo(e, desplazar(hoy(), -i))) n++
        var ci = 0
        while (ci < 5 && n >= UMBRAL_CONSTANCIA[ci + 1]) ci++
        val c = ci + if (ci < 5) (n - UMBRAL_CONSTANCIA[ci]).toDouble() / (UMBRAL_CONSTANCIA[ci + 1] - UMBRAL_CONSTANCIA[ci]) else 1.0
        val lv = nivelesEj(e)
        val s: Double? = if (lv.isNotEmpty()) lv.sumOf { it.nivel + it.frac } / lv.size else null
        val v = if (s == null) c else 0.7 * s + 0.3 * c
        val i = min(5, floor(v).toInt())
        val f = if (i < 5) v - i else 1.0
        return Triple(i, f, s != null)
    }
}
