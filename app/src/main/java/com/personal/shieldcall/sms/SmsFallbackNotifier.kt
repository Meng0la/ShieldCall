package com.personal.shieldcall.sms

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.personal.shieldcall.R
import com.personal.shieldcall.domain.model.SmsStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsFallbackNotifier @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun createComposerIntent(number: String, message: String): Intent {
        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${Uri.encode(number)}")
            putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun notifyComposerReady(number: String, message: String): SmsSendResult {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return SmsSendResult(
                SmsStatus.FAILED,
                "Fallback preparado, mas a permissão de notificação não foi concedida."
            )
        }

        ensureChannel()
        val intent = createComposerIntent(number, message)
        val pendingIntent = PendingIntent.getActivity(
            context,
            number.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_shield_call)
            .setContentTitle("SMS pronto para envio")
            .setContentText("Toque para revisar e enviar a resposta para $number.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Toque para abrir seu app de SMS com a mensagem preenchida. O envio pode gerar cobrança da operadora."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(number.hashCode(), notification)
        return SmsSendResult(SmsStatus.FALLBACK_READY)
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Respostas SMS",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisa quando há uma resposta SMS pronta para envio manual."
        }
        manager.createNotificationChannel(channel)
    }

    private companion object {
        const val CHANNEL_ID = "shieldcall_sms_fallback"
    }
}
