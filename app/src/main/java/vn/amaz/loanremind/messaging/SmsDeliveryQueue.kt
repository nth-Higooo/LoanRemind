package vn.amaz.loanremind.messaging

import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.amaz.loanremind.data.local.LoanRemindDatabase
import vn.amaz.loanremind.data.local.SendAttemptEntity
import java.util.UUID

class SmsDeliveryQueue(private val database: LoanRemindDatabase, private val gateway: SmsGateway) {
    suspend fun enqueueConfirmed(statementId: String) = withContext(Dispatchers.IO) {
        database.notificationDao().observeForStatement(statementId).let { flow ->
            flow.collect { notifications -> notifications.filter { it.status == "CONFIRMED" }.forEach { notification ->
                val existing = database.sendAttemptDao().findByAttemptKey(notification.id, "SMS")
                if (existing == null) database.sendAttemptDao().insert(SendAttemptEntity(UUID.randomUUID().toString(), notification.id, "SMS", "SMS", SmsDispatchState.QUEUED.name, System.currentTimeMillis(), null))
            } }
        }
    }

    suspend fun sendOne(notificationId: String, destination: String, body: String, subscriptionId: Int? = null): SmsDispatchState = withContext(Dispatchers.IO) {
        val attempt = database.sendAttemptDao().findByAttemptKey(notificationId, "SMS") ?: return@withContext SmsDispatchState.FAILED
        database.sendAttemptDao().updateStatus(attempt.id, SmsDispatchState.SENDING.name)
        val result = gateway.send(SmsSendRequest(notificationId, destination, body, subscriptionId))
        val state = if (result.isSuccess) SmsDispatchState.SUBMITTED else SmsDispatchState.UNKNOWN
        database.sendAttemptDao().updateStatus(attempt.id, state.name)
        state
    }
}
