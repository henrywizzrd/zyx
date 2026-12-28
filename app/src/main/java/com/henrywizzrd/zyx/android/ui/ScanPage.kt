package com.henrywizzrd.zyx.android.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.ImageReader
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import android.provider.Settings
import android.view.Surface
import android.view.TextureView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.zxing.BinaryBitmap
import com.google.zxing.LuminanceSource
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Feed
import com.henrywizzrd.zyx.android.link.People
import com.henrywizzrd.zyx.android.link.Person
import com.henrywizzrd.zyx.android.log.AppLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val FRIEND = Regex("^zyx://u/([0-9a-fA-F-]{36})")

private fun read(from: LuminanceSource): String? = try {
    QRCodeReader().decode(BinaryBitmap(HybridBinarizer(from))).text
} catch (e: ReaderException) {
    null
} catch (e: NotFoundException) {
    null
}

/** Points the camera at a friend's code, or reads it from a picture (ZYX Lab, src/components/QrScanner.tsx). */
@Composable
fun ScanPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var may by remember { mutableStateOf(context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var asked by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf<Person?>(null) }
    var note by remember { mutableStateOf<String?>(null) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { may = it; asked = true }
    LaunchedEffect(Unit) { if (!may) ask.launch(Manifest.permission.CAMERA) }
    fun work(what: String, run: suspend () -> Unit) {
        if (busy) return
        busy = true
        note = null
        scope.launch {
            try {
                run()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("feed", "$what failed: ${e.message?.take(100)} · ui/ScanPage.kt")
                note = say("Chưa tìm được. Kiểm tra mạng rồi thử lại.", "Couldn't look that up. Check your connection and try again.")
            }
            busy = false
        }
    }
    fun got(text: String) {
        val id = FRIEND.find(text)?.groupValues?.get(1)
        if (id == null) { note = say("Đây không phải mã bạn bè của ZYX.", "This isn't a ZYX friend code."); return }
        if (found == null) work("reading a code") { found = People.card(id); if (found == null) note = say("Không có ai dùng mã này.", "Nobody uses this code.") }
    }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val text = withContext(Dispatchers.IO) { runCatching { fromPicture(context, uri) }.getOrNull() }
            if (text == null) note = say("Không thấy mã QR trong ảnh này.", "No QR code in this picture.") else got(text)
        }
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (may) {
            Lens(found == null && !busy) { got(it) }
            if (found == null) Box(Modifier.align(Alignment.Center).size(240.dp).border(3.dp, Color.White, RoundedCornerShape(34.dp)))
        } else Column(Modifier.align(Alignment.Center).padding(40.dp), Arrangement.spacedBy(18.dp), Alignment.CenterHorizontally) {
            Words(say("ZYX cần máy ảnh để quét mã của bạn bè.", "ZYX needs the camera to scan a friend's code."), 15.sp, color = Color.White, lines = 3, align = TextAlign.Center)
            Key(say("Cho phép", "Allow"), true) { if (asked) context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) else ask.launch(Manifest.permission.CAMERA) }
        }
        Box(Modifier.padding(top = top() + 6.dp, start = PAGE_SIDE)) { TopButton(Glyphs.back, say("Quay lại", "Back"), onBack) }
        androidx.compose.foundation.layout.Spacer(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(220.dp).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Transparent, Color(0xB3000000)))))
        Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(20.dp).fillMaxWidth(), Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally) {
            val p = found
            if (p != null) {
                val c = LocalColors.current
                Column(Modifier.fillMaxWidth().background(c.float, RoundedCornerShape(28.dp)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    PostFace(p.who, 84.dp)
                    Words(p.who.name + if (p.who.tag.isEmpty()) "" else " #${p.who.tag}", 20.sp, Modifier.padding(top = 12.dp), weight = FontWeight.Bold)
                    val done = p.followed || p.who.id == Account.me?.id
                    Words(note ?: if (p.who.id == Account.me?.id) say("Đây là mã của bạn", "This is your own code") else if (done) say("Đang theo dõi", "Following") else say("${p.followers} người theo dõi", "${p.followers} followers"), 14.sp, Modifier.padding(top = 4.dp), color = c.soft, lines = 2, align = TextAlign.Center)
                    Row(Modifier.padding(top = 18.dp), Arrangement.spacedBy(10.dp)) {
                        Big(say("Quét tiếp", "Scan again"), Modifier.weight(1f), filled = false) { found = null; note = null }
                        if (done) Big(say("Xem hồ sơ", "See profile"), Modifier.weight(1f)) { onBack(); openPerson(p.who.id) }
                        else Big(say("Kết bạn", "Add friend"), Modifier.weight(1f)) { if (mayAct()) work("following") { Feed.follow(p.who.id); found = p.copy(followed = true) } }
                    }
                }
            } else {
                Words(note ?: if (busy) say("Đang tìm...", "Looking...") else say("Đưa mã của bạn bè vào khung", "Put a friend's code in the frame"), 15.sp, color = Color.White, weight = FontWeight.SemiBold, lines = 2, align = TextAlign.Center)
                Key(say("Chọn ảnh có mã", "Choose a picture"), false) { runCatching { pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }.onFailure { context.toast(say("Không mở được thư viện ảnh", "Couldn't open your photo library")) } }
            }
        }
    }
}

@Composable
private fun Key(text: String, filled: Boolean, onTap: () -> Unit) = Box(Modifier.height(48.dp).tap(text, 0.97f, onClick = onTap).background(if (filled) Color.White else Color(0x40FFFFFF), CircleShape).padding(horizontal = 26.dp), Alignment.Center) {
    Words(text, 15.sp, color = if (filled) Color.Black else Color.White, weight = FontWeight.Bold)
}

private fun fromPicture(context: Context, uri: Uri): String? {
    val size = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, size) }
    var by = 1
    while (maxOf(size.outWidth, size.outHeight) / by > 1600) by *= 2
    val b = context.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, android.graphics.BitmapFactory.Options().apply { inSampleSize = by }) } ?: return null
    val px = IntArray(b.width * b.height)
    b.getPixels(px, 0, b.width, 0, 0, b.width, b.height)
    val from = RGBLuminanceSource(b.width, b.height, px)
    return read(from) ?: read(from.invert())
}

/** The back camera behind the page; what it sees is read a few times a second. */
@Composable
private fun Lens(reading: Boolean, onText: (String) -> Unit) {
    val context = LocalContext.current
    val eye = remember { Eye(context.applicationContext) }
    eye.reading = reading
    eye.onText = onText
    DisposableEffect(Unit) { onDispose { eye.close() } }
    AndroidView({ TextureView(it).apply { surfaceTextureListener = eye; eye.view = this } }, Modifier.fillMaxSize())
}

private class Eye(private val context: Context) : TextureView.SurfaceTextureListener {
    @Volatile var reading = true
    var onText: (String) -> Unit = {}
    private val thread = HandlerThread("eye").apply { start() }
    private val hand = Handler(thread.looper)
    private var camera: CameraDevice? = null
    private var frames: ImageReader? = null
    private var closed = false
    private var last = 0L

    @SuppressLint("MissingPermission")
    override fun onSurfaceTextureAvailable(on: SurfaceTexture, w: Int, h: Int) {
        try {
            val all = context.getSystemService(CameraManager::class.java)
            val id = all.cameraIdList.firstOrNull { all.getCameraCharacteristics(it).get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK } ?: all.cameraIdList.firstOrNull() ?: return
            val sizes = all.getCameraCharacteristics(id).get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)?.getOutputSizes(ImageFormat.YUV_420_888).orEmpty()
            val size = sizes.filter { it.width in 960..1920 }.minByOrNull { kotlin.math.abs(it.width * 9 - it.height * 16) * 10 + it.width } ?: sizes.firstOrNull() ?: return
            on.setDefaultBufferSize(size.width, size.height)
            view(w.toFloat(), h.toFloat(), size.width.toFloat(), size.height.toFloat())
            val r = ImageReader.newInstance(size.width, size.height, ImageFormat.YUV_420_888, 2)
            frames = r
            r.setOnImageAvailableListener({ look(it) }, hand)
            all.openCamera(id, object : CameraDevice.StateCallback() {
                override fun onOpened(c: CameraDevice) {
                    if (closed) return c.close()
                    camera = c
                    val screen = Surface(on)
                    @Suppress("DEPRECATION")
                    c.createCaptureSession(listOf(screen, r.surface), object : CameraCaptureSession.StateCallback() {
                        override fun onConfigured(s: CameraCaptureSession) {
                            if (closed) return
                            val ask = c.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                                addTarget(screen)
                                addTarget(r.surface)
                                set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
                            }
                            runCatching { s.setRepeatingRequest(ask.build(), null, hand) }
                        }
                        override fun onConfigureFailed(s: CameraCaptureSession) = AppLog.add("feed", "camera not set up · ui/ScanPage.kt")
                    }, hand)
                }
                override fun onDisconnected(c: CameraDevice) = c.close()
                override fun onError(c: CameraDevice, error: Int) {
                    AppLog.add("feed", "camera error $error · ui/ScanPage.kt")
                    c.close()
                }
            }, hand)
        } catch (e: Exception) {
            AppLog.add("feed", "camera not opened: ${e.message?.take(100)} · ui/ScanPage.kt")
        }
    }

    var view: TextureView? = null

    /** The picture fills the page instead of being stretched to it. The phone is upright, so its width is the picture's height. */
    private fun view(w: Float, h: Float, pw: Float, ph: Float) {
        val over = maxOf(w / ph, h / pw)
        view?.setTransform(Matrix().apply { setScale(ph * over / w, pw * over / h, w / 2, h / 2) })
    }

    private fun look(r: ImageReader) {
        val f = runCatching { r.acquireLatestImage() }.getOrNull() ?: return
        f.use {
            val now = System.currentTimeMillis()
            if (!reading || now - last < 180) return
            last = now
            val p = it.planes[0]
            val bytes = ByteArray(p.buffer.remaining())
            p.buffer.get(bytes)
            // a code reads at any angle, so nothing is turned; the last line of the plane may be short
            val lines = minOf(it.height, (bytes.size + p.rowStride - it.width) / p.rowStride)
            val from = PlanarYUVLuminanceSource(bytes, p.rowStride, lines, 0, 0, minOf(it.width, p.rowStride), lines, false)
            read(from)?.let { text -> Handler(android.os.Looper.getMainLooper()).post { if (!closed && reading) onText(text) } }
        }
    }

    override fun onSurfaceTextureSizeChanged(on: SurfaceTexture, w: Int, h: Int) = Unit
    override fun onSurfaceTextureUpdated(on: SurfaceTexture) = Unit
    override fun onSurfaceTextureDestroyed(on: SurfaceTexture): Boolean {
        close()
        return true
    }

    fun close() {
        if (closed) return
        closed = true
        hand.post {
            runCatching { camera?.close() }
            runCatching { frames?.close() }
            thread.quitSafely()
        }
    }
}
