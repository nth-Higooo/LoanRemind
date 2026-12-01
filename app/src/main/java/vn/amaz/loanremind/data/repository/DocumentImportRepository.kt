package vn.amaz.loanremind.data.repository

import android.content.Context
import android.net.Uri
import android.os.StatFs
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import vn.amaz.loanremind.data.local.LoanRemindDatabase
import vn.amaz.loanremind.data.local.StatementImageEntity

class DocumentImportRepository(private val context: Context, private val database: LoanRemindDatabase) {
    fun observeImages(statementId: String): Flow<List<StatementImageEntity>> = database.statementImageDao().observeForStatement(statementId)

    suspend fun importImage(statementId: String, sourceUri: Uri): Result<StatementImageEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val id = UUID.randomUUID().toString()
            val imageDir = File(context.filesDir, "statement-images").apply { mkdirs() }
            val target = File(imageDir, "$id.jpg")
            val sourceLength = context.contentResolver.openAssetFileDescriptor(sourceUri, "r")?.use { it.length } ?: -1L
            if (sourceLength > 0 && StatFs(context.filesDir.path).availableBytes < sourceLength) throw IOException("Insufficient private storage")
            context.contentResolver.openInputStream(sourceUri)?.use { input -> target.outputStream().use { output -> input.copyTo(output, DEFAULT_BUFFER_SIZE) } }
                ?: throw IOException("Source image is unavailable")
            StatementImageEntity(id, statementId, target.absolutePath, 0, "IMPORTED").also { database.statementImageDao().insert(it) }
        }
    }

    suspend fun replaceImage(imageId: String, sourceUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val current = database.statementImageDao().findById(imageId) ?: throw IOException("Image record is missing")
            val target = File(current.sourceReference)
            context.contentResolver.openInputStream(sourceUri)?.use { input -> target.outputStream().use { output -> input.copyTo(output, DEFAULT_BUFFER_SIZE) } }
                ?: throw IOException("Replacement source is unavailable")
            database.statementImageDao().updateSource(imageId, target.absolutePath, 0, "IMPORTED")
        }
    }

    suspend fun removeImage(imageId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val current = database.statementImageDao().findById(imageId)
            database.statementImageDao().deleteById(imageId)
            current?.sourceReference?.let { File(it).delete() }
            Unit
        }
    }

    companion object {
        private const val DEFAULT_BUFFER_SIZE = 16 * 1024
    }
}
