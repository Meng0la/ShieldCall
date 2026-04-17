package com.personal.shieldcall.sms

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import com.personal.shieldcall.domain.model.SmsStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DirectSmsSender @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun canSendDirect(): Boolean {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
        val hasMessaging = context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY_MESSAGING)
        return hasPermission && hasMessaging
    }

    fun send(destination: String, message: String): SmsSendResult {
        if (!canSendDirect()) {
            return SmsSendResult(
                status = SmsStatus.FAILED,
                errorMessage = "Envio direto indisponível: permissão SEND_SMS ou telephony messaging ausente."
            )
        }
        return try {
            @Suppress("DEPRECATION")
            SmsManager.getDefault().sendTextMessage(destination, null, message, null, null)
            SmsSendResult(status = SmsStatus.SENT)
        } catch (security: SecurityException) {
            SmsSendResult(SmsStatus.FAILED, security.message ?: "Permissão SEND_SMS negada pelo sistema.")
        } catch (unsupported: UnsupportedOperationException) {
            SmsSendResult(SmsStatus.FAILED, unsupported.message ?: "Dispositivo sem suporte a SMS.")
        } catch (error: RuntimeException) {
            SmsSendResult(SmsStatus.FAILED, error.message ?: "Falha ao enviar SMS.")
        }
    }
}
