package vn.amaz.loanremind.messaging

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent

object ZaloShareHelper {
    fun copyMessage(context: Context, message: String) {
        context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Tin nhắn", message))
    }

    fun shareIntent(message: String): Intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }

    fun isZaloAvailable(context: Context): Boolean = context.packageManager.getLaunchIntentForPackage("com.zing.zalo") != null
}
