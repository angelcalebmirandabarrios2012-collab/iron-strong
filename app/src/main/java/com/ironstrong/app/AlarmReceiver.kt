package com.ironstrong.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = Recordatorio.cargar(context)
        if (!c.activo) return
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Recordatorio.programar(context, c)
            return
        }
        Recordatorio.mostrar(context, c.mensaje)
        Recordatorio.programar(context, c)
    }
}
