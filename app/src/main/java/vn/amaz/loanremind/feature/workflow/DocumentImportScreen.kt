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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.tooling.preview.Preview as ComposePreview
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
import vn.amaz.loanremind.core.ui.EmptyState
import vn.amaz.loanremind.core.ui.FeedbackSurface
import vn.amaz.loanremind.core.ui.FeedbackTone
import vn.amaz.loanremind.core.ui.GlassVariant
import vn.amaz.loanremind.core.ui.LiquidGlass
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

    val hasBlockingImages = images.any { it.qualityStatus != ImageQualityState.QUALITY_PASSED.name }
    val hasImages = images.isNotEmpty()

    Column(modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Chụp bảng kê", onNavigationClick = onBack)
        StepIndicator(1, 4)
        Text("Thêm từng trang bảng kê", style = MaterialTheme.typography.titleLarge)
        Text("Chụp đủ sáng, giữ thẳng máy và để toàn bộ bảng nằm trong khung hình.", style = MaterialTheme.typography.bodyLarge, color = LoanRemindTokens.SecondaryText)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            PrimaryActionButton("Chụp ảnh", {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) cameraOpen = true else permissionLauncher.launch(Manifest.permission.CAMERA)
            }, modifier = Modifier.fillMaxWidth())
            SecondaryActionButton("Chọn ảnh có sẵn", { importUris.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth())
        }
        if (message != null) ImportNotice(message!!, isError = true)
        if (!hasImages) {
            EmptyState("Chưa có ảnh bảng kê", "Ảnh được lưu riêng trên thiết bị và sẽ được kiểm tra trước khi đọc.")
        } else {
            Text("${images.size} ảnh đã thêm", style = MaterialTheme.typography.titleMedium)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f, fill = false)) {
            items(images, key = { it.id }) { image ->
                ImportedImageRow(image, onReplace = { pendingReplacement = image.id; replaceLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }, onRemove = { launchRemove(repository, image.id) { message = it } })
            }
        }
        if (hasBlockingImages && hasImages) {
            FeedbackSurface("Cần thay ảnh trước khi tiếp tục", "Mỗi ảnh phải đạt kiểm tra sơ bộ. Chọn “Thay ảnh” ở đúng dòng cần xử lý.", FeedbackTone.Warning)
        } else if (hasImages) {
            FeedbackSurface("Ảnh đã sẵn sàng", "Bạn vẫn sẽ kiểm tra lại các dòng OCR ở bước tiếp theo.", FeedbackTone.Success)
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
        }, modifier = Modifier.fillMaxWidth(), enabled = hasImages && !hasBlockingImages && !ocrRunning)
        if (ocrRunning) FeedbackSurface("Đang đọc bảng kê", "Đang xử lý trên thiết bị…", FeedbackTone.Neutral, loading = true)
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
    LiquidGlass(Modifier.fillMaxWidth(), GlassVariant.Frosted) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (bitmap != null) Image(bitmap!!, contentDescription = "Ảnh bảng kê", modifier = Modifier.height(96.dp).clip(RoundedCornerShape(12.dp)))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ảnh ${image.id.take(6)}", style = MaterialTheme.typography.titleMedium)
                Text(userFacingStatus(image.qualityStatus, image.qualityMessage), color = if (image.qualityStatus == ImageQualityState.RETAKE_REQUIRED.name) LoanRemindTokens.Error else LoanRemindTokens.SecondaryText, style = MaterialTheme.typography.bodyMedium)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SecondaryActionButton("Thay ảnh", onReplace, modifier = Modifier.fillMaxWidth())
                    SecondaryActionButton("Xóa ảnh", onRemove, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ImportNotice(message: String, isError: Boolean) {
    LiquidGlass(Modifier.fillMaxWidth(), if (isError) GlassVariant.Tinted else GlassVariant.Frosted) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (isError) "Chưa hoàn tất" else "Thông tin", style = MaterialTheme.typography.titleMedium, color = if (isError) LoanRemindTokens.Error else LoanRemindTokens.PrimaryText)
            Text(message, style = MaterialTheme.typography.bodyLarge)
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

@ComposePreview(showBackground = true, widthDp = 390, heightDp = 900)
@Composable
private fun DocumentImportStatePreview() {
    vn.amaz.loanremind.core.ui.theme.LoanRemindTheme {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ScreenHeader("Chụp bảng kê")
            StepIndicator(1, 4)
            Text("Thêm từng trang bảng kê", style = MaterialTheme.typography.titleLarge)
            EmptyState("Chưa có ảnh bảng kê", "Ảnh được lưu riêng trên thiết bị và sẽ được kiểm tra trước khi đọc.")
            FeedbackSurface("Đang kiểm tra ảnh", "Đang xử lý trên thiết bị…", FeedbackTone.Neutral, loading = true)
            ImportNotice("Ảnh chưa đủ rõ. Hãy chụp lại trong nơi đủ sáng.", isError = true)
            FeedbackSurface("Ảnh đã sẵn sàng", "Bạn vẫn sẽ kiểm tra lại các dòng OCR ở bước tiếp theo.", FeedbackTone.Success)
        }
    }
}
