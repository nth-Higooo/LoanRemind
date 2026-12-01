package vn.amaz.loanremind.messaging

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import vn.amaz.loanremind.data.local.DatabaseProvider

class SmsResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(NativeSmsGateway.EXTRA_ID) ?: return
        val status = when (intent.action) {
            NativeSmsGateway.ACTION_SENT -> if (resultCode == android.app.Activity.RESULT_OK) SmsDispatchState.SUBMITTED.name else SmsDispatchState.FAILED.name
            NativeSmsGateway.ACTION_DELIVERED -> if (resultCode == android.app.Activity.RESULT_OK) SmsDispatchState.DELIVERED.name else SmsDispatchState.UNKNOWN.name
            else -> return
        }
        val pending = goAsync()
        Thread {
            try { kotlinx.coroutines.runBlocking { DatabaseProvider.get(context).sendAttemptDao().updateSmsStatus(id, status) } } finally { pending.finish() }
        }.start()
    }
}
