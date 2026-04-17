package com.personal.shieldcall.services

import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import com.personal.shieldcall.core.di.ApplicationScope
import com.personal.shieldcall.sms.SmsAutoResponder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@AndroidEntryPoint
class ShieldCallScreeningService : CallScreeningService() {
    @Inject lateinit var processor: CallScreeningProcessor
    @Inject lateinit var responseFactory: CallResponseFactory
    @Inject lateinit var smsAutoResponder: SmsAutoResponder
    @Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

    override fun onScreenCall(callDetails: Call.Details) {
        val result = runBlocking {
            withTimeoutOrNull(SCREENING_TIMEOUT_MILLIS) {
                runCatching { processor.process(callDetails) }
                    .onFailure { Log.e(TAG, "Falha ao avaliar chamada; permitindo por segurança.", it) }
                    .getOrNull()
            }
        } ?: ScreeningResult(responseFactory.allow())

        respondToCall(callDetails, result.response)

        result.smsRequest?.let { request ->
            applicationScope.launch {
                runCatching { smsAutoResponder.handle(request) }
                    .onFailure { Log.e(TAG, "Falha no módulo de SMS automático.", it) }
            }
        }
    }

    private companion object {
        const val TAG = "ShieldCallScreening"
        const val SCREENING_TIMEOUT_MILLIS = 4_200L
    }
}
