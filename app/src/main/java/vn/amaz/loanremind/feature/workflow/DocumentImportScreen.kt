package vn.amaz.loanremind.feature.workflow

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.amaz.loanremind.core.ui.PrimaryActionButton
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.SecondaryActionButton
import vn.amaz.loanremind.core.ui.StepIndicator
import vn.amaz.loanremind.data.local.DatabaseProvider
import vn.amaz.loanremind.data.local.MonthlyStatementEntity
import vn.amaz.loanremind.data.local.StatementImageEntity
import vn.amaz.loanremind.data.repository.DocumentImportRepository
import vn.amaz.loanremind.data.repository.LocalMonthlyStatementRepository
import vn.amaz.loanremind.document.quality.ImageQualityProcessor
import vn.amaz.loanremind.document.quality.ImageQualityState
import vn.amaz.loanremind.document.ocr.StatementOcrService
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens

@Composable
fun DocumentImportScreen(onBack: () -> Unit, onContinue: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val repository = remember { DocumentImportRepository(context, database) }
    val statementRepository = remember { LocalMonthlyStatementRepository(database) }
    val qualityProcessor = remember { ImageQualityProcessor(context, database) }
    var statementId by remember { mutableStateOf<String?>(null) }
    var images by remember { mutableStateOf<List<StatementImageEntity>>(emptyList()) }
    var message by remember { mutableStateOf<String?>(null) }
    var cameraOpen by remember { mutableStateOf(false) }
    var pendingReplacement by remember { mutableStateOf<String?>(null) }
    var ocrRunning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val statement = statementRepository.getOrCreate(java.time.YearMonth.now())
        statementId = statement.id
        repository.observeImages(statement.id).collect {
            images = it
            qualityProcessor.processStatement(statement.id)
        }
    }

    val importUris = rememberLauncherForActivityResult(PickMultipleVisualMedia(20)) { uris ->
        if (uris.isNotEmpty()) statementId?.let { id -> launchImport(repository, id, uris) { message = it } }
    }
    val replaceLauncher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) pendingReplacement?.let { imageId -> launchReplace(repository, imageId, uri) { message = it }; pendingReplacement = null }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) cameraOpen = true else message = "Bạn chưa cấp quyền camera. Có thể chọn ảnh có sẵn."
    }

    if (cameraOpen) {
        CameraCapturePanel(
            onCaptured = { uri ->
                cameraOpen = false
                statementId?.let { id -> launchImport(repository, id, listOf(uri)) { message = it } }
            },
            onCancel = { cameraOpen = false },
        )
        return
    }

    Column(modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Chụp bảng kê", onNavigationClick = onBack)
        StepIndicator(1, 4)
        Text("${images.size} ảnh đã thêm", style = MaterialTheme.typography.titleMedium)
        PrimaryActionButton("Chụp ảnh", {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) cameraOpen = true else permissionLauncher.launch(Manifest.permission.CAMERA)
        }, modifier = Modifier.fillMaxWidth())
        SecondaryActionButton("Chọn ảnh có sẵn", { importUris.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth())
        if (message != null) Text(message!!, color = LoanRemindTokens.Error, style = MaterialTheme.typography.bodyMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f, fill = false)) {
            items(images, key = { it.id }) { image ->
                ImportedImageRow(image, onReplace = { pendingReplacement = image.id; replaceLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }, onRemove = { launchRemove(repository, image.id) { message = it } })
            }
        }
        PrimaryActionButton("Đọc bảng kê", {
            statementId?.let { id ->
                ocrRunning = true
                message = null
                scope.launch {
                    StatementOcrService(context, database).process(id).onSuccess {
                        message = "Đã đọc ${it.recordCount} dòng. Vui lòng kiểm tra và xác nhận dữ liệu."
                        onContinue()
                    }.onFailure { message = "Không thể đọc bảng kê: ${it.message ?: "dữ liệu không hợp lệ"}" }
                    ocrRunning = false
                }
            }
        }, modifier = Modifier.fillMaxWidth(), enabled = images.isNotEmpty() && !ocrRunning)
        if (ocrRunning) Text("Đang đọc bảng kê trên thiết bị…", color = LoanRemindTokens.SecondaryText, style = MaterialTheme.typography.bodyMedium)
        Text("OCR chạy cục bộ bằng ML Kit. Mọi dòng đọc được vẫn phải được kiểm tra thủ công trước khi tiếp tục.", color = LoanRemindTokens.SecondaryText, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ImportedImageRow(image: StatementImageEntity, onReplace: () -> Unit, onRemove: () -> Unit) {
    var bitmap by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(image.sourceReference) {
        bitmap = withContext(Dispatchers.IO) {
            BitmapFactory.decodeFile(image.sourceReference, BitmapFactory.Options().apply { inSampleSize = 4 })?.asImageBitmap()
        }
    }
    Card(colors = CardDefaults.cardColors(containerColor = LoanRemindTokens.Surface)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (bitmap != null) Image(bitmap!!, contentDescription = "Ảnh bảng kê", modifier = Modifier.height(80.dp).clip(RoundedCornerShape(12.dp)))
            Column(Modifier.weight(1f)) {
                Text("Ảnh ${image.id.take(6)}", style = MaterialTheme.typography.titleMedium)
                Text(userFacingStatus(image.qualityStatus, image.qualityMessage), color = if (image.qualityStatus == ImageQualityState.RETAKE_REQUIRED.name) LoanRemindTokens.Error else LoanRemindTokens.SecondaryText, style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryActionButton("Thay ảnh", onReplace)
                    SecondaryActionButton("Xóa", onRemove)
                }
            }
        }
    }
}

private fun userFacingStatus(status: String, message: String?): String = when (status) {
    ImageQualityState.PROCESSING.name -> "Đang kiểm tra ảnh…"
    ImageQualityState.QUALITY_PASSED.name -> "Ảnh đạt yêu cầu sơ bộ"
    ImageQualityState.RETAKE_REQUIRED.name -> message ?: "Ảnh chưa rõ chữ. Vui lòng chụp lại."
    ImageQualityState.DUPLICATE.name -> message ?: "Ảnh trùng với ảnh đã thêm."
    ImageQualityState.INVALID.name -> message ?: "Tệp ảnh không hợp lệ."
    else -> "Đang chờ kiểm tra"
}

@Composable
private fun CameraCapturePanel(onCaptured: (Uri) -> Unit, onCancel: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build() }
    LaunchedEffect(Unit) { bindCamera(context, lifecycleOwner, previewView, imageCapture) }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AndroidViewPreview(previewView)
        PrimaryActionButton("Chụp ảnh", {
            val file = java.io.File(context.cacheDir, "capture-${UUID.randomUUID()}.jpg")
            imageCapture.takePicture(ImageCapture.OutputFileOptions.Builder(file).build(), ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) { onCaptured(Uri.fromFile(file)) }
                override fun onError(exception: ImageCaptureException) { onCancel() }
            })
        }, modifier = Modifier.fillMaxWidth())
        SecondaryActionButton("Hủy", onCancel, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun AndroidViewPreview(previewView: PreviewView) {
    androidx.compose.ui.viewinterop.AndroidView({ previewView }, modifier = Modifier.fillMaxWidth().height(360.dp))
}

private fun bindCamera(context: Context, lifecycleOwner: LifecycleOwner, previewView: PreviewView, imageCapture: ImageCapture) {
    val providerFuture = ProcessCameraProvider.getInstance(context)
    providerFuture.addListener({
        val provider = providerFuture.get()
        provider.unbindAll()
        provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }, imageCapture)
    }, ContextCompat.getMainExecutor(context))
}

private fun launchImport(repository: DocumentImportRepository, statementId: String, uris: List<Uri>, onMessage: (String) -> Unit) {
    kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch {
        uris.forEach { uri -> repository.importImage(statementId, uri).onFailure { onMessage("Không thể thêm ảnh: ${it.message ?: "tệp không hợp lệ"}") } }
    }
}

private fun launchReplace(repository: DocumentImportRepository, imageId: String, uri: Uri, onMessage: (String) -> Unit) {
    kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch { repository.replaceImage(imageId, uri).onFailure { onMessage("Không thể thay ảnh.") } }
}

private fun launchRemove(repository: DocumentImportRepository, imageId: String, onMessage: (String) -> Unit) {
    kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch { repository.removeImage(imageId).onFailure { onMessage("Không thể xóa ảnh.") } }
}
