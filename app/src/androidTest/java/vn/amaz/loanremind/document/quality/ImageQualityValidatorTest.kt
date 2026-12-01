package vn.amaz.loanremind.document.quality

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ImageQualityValidatorTest {
    private val validator = ImageQualityValidator()

    @Test
    fun rejectsImagesBelowMinimumSize() {
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)

        assertEquals(ImageQualityState.RETAKE_REQUIRED, validator.validate(bitmap).state)
    }

    @Test
    fun rejectsVeryDarkImages() {
        val bitmap = Bitmap.createBitmap(600, 600, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLACK)

        assertEquals(ImageQualityState.RETAKE_REQUIRED, validator.validate(bitmap).state)
    }

    @Test
    fun rejectsVeryBrightImages() {
        val bitmap = Bitmap.createBitmap(600, 600, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.WHITE)

        assertEquals(ImageQualityState.RETAKE_REQUIRED, validator.validate(bitmap).state)
    }
}
