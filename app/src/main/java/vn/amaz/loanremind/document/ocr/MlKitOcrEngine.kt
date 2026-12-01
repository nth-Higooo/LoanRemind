package vn.amaz.loanremind.document.ocr

import android.content.Context
import android.net.Uri
import android.os.SystemClock
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

data class OcrTextBlock(val text: String, val left: Int, val top: Int, val right: Int, val bottom: Int)

data class OcrPocResult(val blocks: List<OcrTextBlock>, val processingTimeMs: Long)

/** Isolated offline ML Kit harness; it does not persist source images or OCR text. */
class MlKitOcrEngine {
    suspend fun recognize(context: Context, imageUri: Uri): OcrPocResult {
        val inputImage = InputImage.fromFilePath(context, imageUri)
        val startedAt = SystemClock.elapsedRealtime()
        val result = recognizeText(inputImage)
        return OcrPocResult(
            blocks = result.textBlocks.flatMap { block ->
                block.lines.flatMap { line -> line.elements.mapNotNull { it.toOcrTextBlock() } }
            },
            processingTimeMs = SystemClock.elapsedRealtime() - startedAt,
        )
    }

    private suspend fun recognizeText(inputImage: InputImage): Text = suspendCoroutine { continuation ->
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(inputImage)
            .addOnSuccessListener(continuation::resume)
            .addOnFailureListener(continuation::resumeWithException)
            .addOnCompleteListener { recognizer.close() }
    }
}

private fun Text.Element.toOcrTextBlock(): OcrTextBlock? {
    val box = boundingBox ?: return null
    return OcrTextBlock(text, box.left, box.top, box.right, box.bottom)
}
