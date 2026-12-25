package com.example.organizadorgeladeira.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.organizadorgeladeira.data.local.AppDatabase
import java.util.concurrent.TimeUnit
import com.example.organizadorgeladeira.data.model.EstadoItem


class NotificacaoValidadeWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val dao = AppDatabase.getDatabase(applicationContext).appDao()
        val itens = dao.listarEstoqueUmaVez().map { it.toModel() }

        val agora = System.currentTimeMillis()
        val diasLimiteCongelado = 180L // ~6 meses
        val msPorDia = 1000L * 60 * 60 * 24

        val vencidos = itens.filter { item ->
            val dias = Formatadores.diasParaVencer(item.dataValidade)
            item.quantidade > 0.0 && dias != null && dias < 0
        }

        val prestesAVencer = itens.filter { item ->
            val dias = Formatadores.diasParaVencer(item.dataValidade)
            item.quantidade > 0.0 && dias != null && dias in 0..3
        }

        val esquecidosNoFreezer = itens.filter { item ->
            val dataCong = item.dataCongelado
            if (item.quantidade <= 0.0 || item.estado != EstadoItem.CONGELADO || dataCong == null) {
                false
            } else {
                val diasCongelado = (agora - dataCong) / msPorDia
                diasCongelado >= diasLimiteCongelado
            }
        }

        if (vencidos.isEmpty() && prestesAVencer.isEmpty() && esquecidosNoFreezer.isEmpty()) {
            return Result.success()
        }

        val titulo = when {
            vencidos.isNotEmpty() ->
                "${vencidos.size} item(ns) vencido(s)"
            prestesAVencer.isNotEmpty() ->
                "${prestesAVencer.size} item(ns) prestes a vencer"
            else ->
                "${esquecidosNoFreezer.size} item(ns) há mais de 6 meses no freezer"
        }

        val partes = mutableListOf<String>()
        if (vencidos.isNotEmpty()) {
            partes.add("Vencidos: ${vencidos.joinToString(", ") { it.nome }}")
        }
        if (prestesAVencer.isNotEmpty()) {
            partes.add("Vence em breve: ${prestesAVencer.joinToString(", ") { it.nome }}")
        }
        if (esquecidosNoFreezer.isNotEmpty()) {
            partes.add("Congelados há 6+ meses: ${esquecidosNoFreezer.joinToString(", ") { it.nome }}")
        }
        val mensagem = partes.joinToString("\n")

        enviarNotificacao(applicationContext, titulo, mensagem)
        return Result.success()

    }

    private fun enviarNotificacao(context: Context, titulo: String, mensagem: String) {
        val channelId = "validade_itens"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Avisos de validade",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifica quando itens da cozinha estão vencidos ou perto de vencer"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permitido = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!permitido) return
        }

        val notificacao = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensagem)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensagem))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1001, notificacao)
    }

    companion object {
        private const val WORK_NAME = "checar_validade_diario"

        fun agendar(context: Context) {
            val request = PeriodicWorkRequestBuilder<NotificacaoValidadeWorker>(
                1, TimeUnit.DAYS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
