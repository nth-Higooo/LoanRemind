package vn.amaz.loanremind.document.quality

import android.graphics.Bitmap
import kotlin.math.abs

enum class ImageQualityState { ADDED, PROCESSING, QUALITY_PASSED, RETAKE_REQUIRED, DUPLICATE, INVALID }

data class ImageQualityThresholds(
    val minimumDimensionPx: Int = 500,
    val minimumAverageLuma: Double = 35.0,
    val maximumAverageLuma: Double = 245.0,
    val minimumEdgeVariance: Double = 18.0,
)

data class ImageQualityResult(
    val state: ImageQualityState,
    val message: String?,
    val contentHash: String,
)

class ImageQualityValidator(private val thresholds: ImageQualityThresholds = ImageQualityThresholds()) {
    fun validate(bitmap: Bitmap, contentHash: String = ""): ImageQualityResult {
        if (bitmap.width < thresholds.minimumDimensionPx || bitmap.height < thresholds.minimumDimensionPx) {
            return ImageQualityResult(ImageQualityState.RETAKE_REQUIRED, "Ảnh bị cắt hoặc quá nhỏ.", contentHash)
        }
        val luma = averageLuma(bitmap)
        if (luma < thresholds.minimumAverageLuma) return ImageQualityResult(ImageQualityState.RETAKE_REQUIRED, "Ảnh quá tối.", contentHash)
        if (luma > thresholds.maximumAverageLuma) return ImageQualityResult(ImageQualityState.RETAKE_REQUIRED, "Ảnh bị sáng quá.", contentHash)
        if (edgeVariance(bitmap) < thresholds.minimumEdgeVariance) return ImageQualityResult(ImageQualityState.RETAKE_REQUIRED, "Ảnh chưa rõ chữ.", contentHash)
        return ImageQualityResult(ImageQualityState.QUALITY_PASSED, null, contentHash)
    }

    private fun averageLuma(bitmap: Bitmap): Double {
        val sample = Bitmap.createScaledBitmap(bitmap, 32, 32, true)
        var total = 0L
        for (y in 0 until sample.height) for (x in 0 until sample.width) {
            val p = sample.getPixel(x, y)
            total += (0.299 * ((p shr 16) and 0xff) + 0.587 * ((p shr 8) and 0xff) + 0.114 * (p and 0xff)).toLong()
        }
        sample.recycle()
        return total.toDouble() / (32 * 32)
    }

    private fun edgeVariance(bitmap: Bitmap): Double {
        val sample = Bitmap.createScaledBitmap(bitmap, 64, 64, true)
        val values = Array(64) { DoubleArray(64) }
        for (y in 0 until 64) for (x in 0 until 64) {
            val p = sample.getPixel(x, y)
            values[y][x] = 0.299 * ((p shr 16) and 0xff) + 0.587 * ((p shr 8) and 0xff) + 0.114 * (p and 0xff)
        }
        var sum = 0.0
        var sumSquares = 0.0
        var count = 0
        for (y in 1 until 63) for (x in 1 until 63) {
            val laplacian = values[y][x] * 4 - values[y - 1][x] - values[y + 1][x] - values[y][x - 1] - values[y][x + 1]
            sum += laplacian
            sumSquares += laplacian * laplacian
            count++
        }
        sample.recycle()
        val mean = sum / count
        return abs(sumSquares / count - mean * mean)
    }
}
