package vn.amaz.loanremind.document.quality

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.amaz.loanremind.data.local.LoanRemindDatabase

class ImageQualityProcessor(private val context: Context, private val database: LoanRemindDatabase, private val validator: ImageQualityValidator = ImageQualityValidator()) {
    suspend fun processStatement(statementId: String) {
        database.statementImageDao().resetInterruptedProcessing()
        database.statementImageDao().findForStatement(statementId).filter { it.qualityStatus == ImageQualityState.ADDED.name }.forEach { process(it.id) }
    }

    suspend fun process(imageId: String): Result<ImageQualityResult> = withContext(Dispatchers.IO) {
        runCatching {
            database.statementImageDao().updateQuality(imageId, ImageQualityState.PROCESSING.name, null, null, 0)
            val record = database.statementImageDao().findById(imageId) ?: error("Ảnh không còn tồn tại")
            val bitmap = BitmapFactory.decodeFile(record.sourceReference) ?: run {
                database.statementImageDao().updateQuality(imageId, ImageQualityState.INVALID.name, "Không thể đọc tệp ảnh.", null, 0)
                return@runCatching ImageQualityResult(ImageQualityState.INVALID, "Không thể đọc tệp ảnh.", "")
            }
            val exif = ExifInterface(File(record.sourceReference))
            val orientation = exif.rotationDegrees()
            val corrected = bitmap.rotate(orientation)
            val hash = perceptualHash(corrected)
            val duplicate = database.statementImageDao().findByContentHash(record.statementId, hash)
            val result = if (duplicate != null && duplicate.id != imageId) ImageQualityResult(ImageQualityState.DUPLICATE, "Ảnh này đã được thêm.", hash) else validator.validate(corrected, hash)
            database.statementImageDao().updateQuality(imageId, result.state.name, result.message, result.contentHash, orientation)
            if (corrected !== bitmap) corrected.recycle()
            bitmap.recycle()
            result
        }
    }

    private fun ExifInterface.rotationDegrees(): Int = when (getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90
        ExifInterface.ORIENTATION_ROTATE_180 -> 180
        ExifInterface.ORIENTATION_ROTATE_270 -> 270
        else -> 0
    }

    private fun Bitmap.rotate(degrees: Int): Bitmap {
        if (degrees == 0) return this
        return Bitmap.createBitmap(this, 0, 0, width, height, Matrix().apply { postRotate(degrees.toFloat()) }, true)
    }

    private fun perceptualHash(bitmap: Bitmap): String {
        val sample = Bitmap.createScaledBitmap(bitmap, 16, 16, true)
        val bytes = ByteArray(256)
        var index = 0
        for (y in 0 until 16) for (x in 0 until 16) {
            val p = sample.getPixel(x, y)
            bytes[index++] = (0.299 * ((p shr 16) and 0xff) + 0.587 * ((p shr 8) and 0xff) + 0.114 * (p and 0xff)).toInt().toByte()
        }
        sample.recycle()
        return MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
