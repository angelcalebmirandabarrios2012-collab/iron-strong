package com.ironstrong.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.util.Calendar

data class Config(
    val activo: Boolean,
    val hora: Int,
    val minuto: Int,
    val dias: Set<Int>,
    val mensaje: String
)

object Recordatorio {
    private const val PREF = "recordatorio"
    private const val CANAL = "entreno"

    fun cargar(ctx: Context): Config {
        val p = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val dias = p.getStringSet("dias", null)?.map { it.toInt() }?.toSet() ?: setOf(2, 3, 4, 5, 6)
        return Config(
            activo = p.getBoolean("activo", false),
            hora = p.getInt("hora", 7),
            minuto = p.getInt("minuto", 0),
            dias = dias,
            mensaje = p.getString("mensaje", "¡Hora de entrenar!") ?: "¡Hora de entrenar!"
        )
    }

    fun guardar(ctx: Context, c: Config) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putBoolean("activo", c.activo)
            .putInt("hora", c.hora)
            .putInt("minuto", c.minuto)
            .putStringSet("dias", c.dias.map { it.toString() }.toSet())
            .putString("mensaje", c.mensaje)
            .apply()
        if (c.activo) programar(ctx, c) else cancelar(ctx)
    }

    fun proximo(c: Config): Long? {
        val ahora = Calendar.getInstance()
        for (i in 0..7) {
            val cal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, i)
                set(Calendar.HOUR_OF_DAY, c.hora)
                set(Calendar.MINUTE, c.minuto)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (cal.after(ahora) && cal.get(Calendar.DAY_OF_WEEK) in c.dias) return cal.timeInMillis
        }
        return null
    }

    fun programar(ctx: Context, c: Config) {
        val t = proximo(c) ?: return
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pendiente(ctx))
    }

    fun cancelar(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendiente(ctx))
    }

    private fun pendiente(ctx: Context): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java)
        return PendingIntent.getBroadcast(
            ctx, 1, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun mostrar(ctx: Context, mensaje: String) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(CANAL, "Entrenamiento", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val n = NotificationCompat.Builder(ctx, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Iron Strong")
            .setContentText(mensaje)
            .setAutoCancel(true)
            .build()
        nm.notify(7, n)
    }
}
