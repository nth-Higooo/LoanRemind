package vn.amaz.loanremind.messaging

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

enum class SmsDispatchState { QUEUED, SENDING, SUBMITTED, DELIVERED, FAILED, UNKNOWN }

data class SmsSendRequest(val id: String, val destination: String, val body: String, val subscriptionId: Int? = null)

interface SmsGateway {
    fun send(request: SmsSendRequest): Result<Unit>
}

class NativeSmsGateway(private val context: Context) : SmsGateway {
    override fun send(request: SmsSendRequest): Result<Unit> = runCatching {
        check(ContextCompat.checkSelfPermission(context, "android.permission.SEND_SMS") == PackageManager.PERMISSION_GRANTED) { "Chưa được cấp quyền gửi SMS." }
        val manager = request.subscriptionId?.let { SmsManager.getSmsManagerForSubscriptionId(it) } ?: SmsManager.getDefault()
        val parts = manager.divideMessage(request.body)
        val sent = ArrayList(parts.mapIndexed { index, _ -> PendingIntent.getBroadcast(context, request.id.hashCode() + index, Intent(ACTION_SENT).setPackage(context.packageName).putExtra(EXTRA_ID, request.id), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE) })
        val delivered = ArrayList(parts.mapIndexed { index, _ -> PendingIntent.getBroadcast(context, request.id.hashCode() + 1000 + index, Intent(ACTION_DELIVERED).setPackage(context.packageName).putExtra(EXTRA_ID, request.id), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE) })
        manager.sendMultipartTextMessage(request.destination, null, parts, sent, delivered)
    }

    companion object {
        const val ACTION_SENT = "vn.amaz.loanremind.SMS_SENT"
        const val ACTION_DELIVERED = "vn.amaz.loanremind.SMS_DELIVERED"
        const val EXTRA_ID = "notification_id"
    }
}

class FakeSmsGateway : SmsGateway {
    val sentRequests = mutableListOf<SmsSendRequest>()
    override fun send(request: SmsSendRequest): Result<Unit> { sentRequests += request; return Result.success(Unit) }
}

object SmsComposerFallback {
    fun intent(destination: String, body: String): Intent = Intent(Intent.ACTION_SENDTO).apply {
        data = android.net.Uri.parse("smsto:${android.net.Uri.encode(destination)}")
        putExtra("sms_body", body)
    }
}

object SmsSegmentEstimator {
    fun count(body: String): Int = if (body.isEmpty()) 0 else SmsManager.getDefault().divideMessage(body).size
}
