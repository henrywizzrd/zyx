package com.henrywizzrd.zyx.android.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Answer
import com.henrywizzrd.zyx.android.play.Now
import com.henrywizzrd.zyx.android.play.Streak
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

private const val NAME_MOST = 24
private const val SHORT_MOST = 20
private const val COVER_TALL = 520f // the cover's shape, the same in every ZYX app
private val CODE = Regex("[a-z0-9_.]{3,20}")

/** What a tap on one's own picture in Library offers (ZYX Lab, the CenterMenu of src/screens/LibraryScreen.tsx). */
fun openMe() {
    val me = Account.me ?: return run { Drawer.up = true }
    Popup.open { close ->
        val context = LocalContext.current
        val looks = Account.looks
        Column(Modifier.fillMaxWidth().padding(top = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) { Avatar(96.dp, Kept.worn) }
        PopTitle(looks?.let { "${it.name} #${it.tag}" } ?: me.username, Account.follows?.let { say("${it.first} người theo dõi", "${it.first} followers") }, 14.dp)
        Spacer(Modifier.height(14.dp))
        PopRow(say("Trang của tôi", "My page")) { close.then { openPerson(me.id) } }
        PopRow(say("Sửa hồ sơ", "Edit profile")) { close.then { Pages.open(Place("profile")) } }
        PopRow(say("Chia sẻ hồ sơ", "Share profile")) { close.then { context.shareText(say("${looks?.name ?: me.username} trên ZYX: zyx/${me.username}", "${looks?.name ?: me.username} on ZYX: zyx/${me.username}")) } }
        PopRow(say("Mã QR của tôi", "My QR code")) { close.then { openMyCode() } }
        Spacer(Modifier.height(16.dp))
    }
}

/**
 * Edit profile (ZYX Lab, src/screens/EditProfileScreen.tsx): Library's header on top, where a tap on a picture changes it,
 * one block with the text fields, then the streak rings. Pictures and ring apply at once, the names with Save.
 */
@Composable
fun ProfilePage(onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val me = Account.me
    val looks = Account.looks
    val wasName = looks?.name ?: me?.username.orEmpty()
    val wasTag = looks?.tag ?: me?.username.orEmpty()
    val wasCode = me?.username.orEmpty()
    var name by rememberSaveable(wasName) { mutableStateOf(wasName) }
    var tag by rememberSaveable(wasTag) { mutableStateOf(wasTag) }
    var code by rememberSaveable(wasCode) { mutableStateOf(wasCode) }
    var saving by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf<Boolean?>(null) } // which picture is on its way: true the avatar, false the cover
    var fault by remember { mutableStateOf<String?>(null) }
    var crop by remember { mutableStateOf<Pair<Boolean, Bitmap>?>(null) }
    val names = name.trim() != wasName || tag != wasTag
    val dirty = name.isNotBlank() && tag.isNotEmpty() && (names || code != wasCode)

    fun save() {
        if (!dirty || saving) return
        focus.clearFocus()
        if (!CODE.matches(code)) {
            fault = say("Mã dài 3 đến 20 ký tự: chữ thường, số, dấu _ và dấu chấm", "A code is 3 to 20 characters: small letters, numbers, _ and dots")
            return
        }
        saving = true
        fault = null
        scope.launch {
            val a = if (names) Account.rename(name.trim(), tag) else Answer.Ok
            if (a != Answer.Ok) fault = if (a == Answer.Taken) say("Tên#tag này đã có người dùng. Thử tag khác", "Someone already has this name#tag. Try another tag") else faultOf(a)
            else if (code != wasCode) {
                val b = Account.recode(code)
                if (b != Answer.Ok) fault = when (b) {
                    Answer.Taken -> say("Mã này đã có người dùng. Thử mã khác", "This code is taken. Try another one")
                    Answer.Offline -> say("Chưa đổi được mã. Kiểm tra mạng rồi thử lại", "Couldn't change the code. Check your connection and try again")
                    else -> faultOf(b)
                }
            }
            saving = false
            if (fault == null) context.toast(say("Đã lưu", "Saved"))
        }
    }

    fun send(avatar: Boolean, picture: Bitmap?) {
        sending = avatar
        scope.launch {
            val a = if (picture == null) Account.picture(avatar, null) else {
                val (bytes, light) = withContext(Dispatchers.Default) { ByteArrayOutputStream().also { picture.compress(Bitmap.CompressFormat.JPEG, 85, it) }.toByteArray() to bright(picture) }
                Account.picture(avatar, bytes, light)
            }
            sending = null
            if (a != Answer.Ok) context.toast(if (a == Answer.Offline) say("Đang mất mạng, chưa lưu được ảnh", "You're offline, the picture was not saved") else say("Không lưu được ảnh. Thử lại nhé.", "Couldn't save the picture. Please try again."))
        }
    }

    fun take(avatar: Boolean, from: Uri) {
        scope.launch {
            val b = try {
                Now.bitmap(from, 2400, false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            if (b == null) context.toast(say("Không mở được ảnh này", "Couldn't open this picture")) else crop = avatar to b
        }
    }

    var forAvatar by rememberSaveable { mutableStateOf(true) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { if (it != null) take(forAvatar, it) }
    val shot = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { if (it) take(forAvatar, Uri.fromFile(shotFile(context))) }

    fun shoot() = runCatching { shot.launch(FileProvider.getUriForFile(context, "${context.packageName}.shared", shotFile(context))) }.onFailure { context.toast(say("Không mở được máy ảnh", "Couldn't open the camera")) }.let { }
    val lens = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) shoot() else context.toast(say("ZYX chưa được phép dùng máy ảnh", "ZYX may not use the camera yet")) }

    fun ask(avatar: Boolean) {
        if (sending != null) return
        forAvatar = avatar
        focus.clearFocus()
        Popup.open { close ->
            val at = if (avatar) Account.looks?.avatar else Account.looks?.cover
            if (avatar) Column(Modifier.fillMaxWidth().padding(top = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) { Avatar(112.dp, null) }
            else if (at != null) PopHero(at)
            PopTitle(if (avatar) say("Ảnh đại diện", "Profile picture") else say("Ảnh bìa", "Cover"), top = if (avatar) 14.dp else if (at != null) 4.dp else 36.dp)
            Spacer(Modifier.height(8.dp))
            if (at != null) PopRow(say("Xoá ảnh", "Remove picture"), danger = true) { close.then { send(avatar, null) } }
            PopButtons(
                Btn(say("Chụp ảnh", "Take photo")) {
                    close.then { if (context.checkSelfPermission(android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) shoot() else lens.launch(android.Manifest.permission.CAMERA) }
                },
                Btn(say("Chọn ảnh", "Choose photo")) {
                    close.then {
                        runCatching { pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }.onFailure { context.toast(say("Không mở được thư viện ảnh", "Couldn't open your photo library")) }
                    }
                },
                top = 12.dp,
            )
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            TopButton(Glyphs.back, say("Quay lại", "Back"), onBack)
            Words(say("Sửa hồ sơ", "Edit profile"), 20.sp, weight = FontWeight.Bold)
            Box(Modifier.height(40.dp).graphicsLayer { alpha = if (dirty) 1f else 0.4f }.tap(null, enabled = dirty && !saving) { save() }.background(c.accent, c.pill()).padding(horizontal = 20.dp), Alignment.Center) {
                if (saving) Waiting(18.dp, c.onAccent) else Words(say("Lưu", "Save"), 15.sp, color = c.onAccent, weight = FontWeight.Bold)
            }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding()) {
            // the header is Library's own, and the pictures are changed right on it
            Box(Modifier.padding(top = 8.dp).fillMaxWidth()) {
                Column {
                    Box(Modifier.fillMaxWidth().height(150.dp).tap(say("Đổi ảnh bìa", "Change the cover"), 0.98f) { ask(false) }.clip(RoundedCornerShape(28.dp)).background(c.mono(Color(looks?.wall ?: 0xFF3B2E8F)))) {
                        if (looks?.cover != null) AsyncImage(remember(looks.cover) { ImageRequest.Builder(context).data(looks.cover).size(1080).build() }, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = c.picture)
                        Camera(40, Modifier.align(Alignment.TopEnd).padding(12.dp), sending == false)
                    }
                    Column(Modifier.fillMaxWidth().padding(start = 132.dp, top = 8.dp).heightIn(min = 44.dp), Arrangement.Center) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Words(name.trim().ifEmpty { wasName }, 20.sp, Modifier.weight(1f, false), weight = FontWeight.ExtraBold)
                            Words("#" + tag.ifEmpty { wasTag }, 20.sp, color = c.soft, weight = FontWeight.ExtraBold)
                        }
                        Words("zyx/$code", 12.sp, color = c.soft)
                    }
                }
                Box(Modifier.padding(start = 24.dp, top = 88.dp).size(96.dp).tap(say("Đổi ảnh đại diện", "Change the profile picture"), 0.95f) { ask(true) }) {
                    Avatar(96.dp, Kept.worn)
                    Camera(34, Modifier.align(Alignment.BottomEnd), sending == true)
                }
            }
            Column(Modifier.padding(top = 16.dp).fillMaxWidth().raised(c, RoundedCornerShape(22.dp))) {
                Row {
                    Cell(say("Tên hiển thị", "Display name"), name, Modifier.weight(1f), NAME_MOST, onDone = ::save) { name = it; fault = null }
                    Spacer(Modifier.padding(vertical = 12.dp).width(1.dp).height(40.dp).background(c.line))
                    Cell("Hashtag", tag, Modifier.width(132.dp), SHORT_MOST, "#", false, ::save) { t -> tag = t.filter { it.isLetterOrDigit() || it == '_' }; fault = null }
                }
                Spacer(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(c.line))
                Cell(say("Mã kết bạn", "Friend code"), code, Modifier.fillMaxWidth(), SHORT_MOST, "zyx/", onDone = ::save) { t -> code = t.lowercase().filter { it in 'a'..'z' || it in '0'..'9' || it == '_' || it == '.' }; fault = null }
            }
            Words(fault ?: say("Bạn bè nhập mã này để kết bạn. Đây cũng là tên đăng nhập của bạn.", "Friends enter this code to add you. It is also your sign-in name."), 12.5.sp, Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp), color = if (fault != null) c.danger else c.soft, lines = 3)
            Words(say("Viền streak", "Streak ring"), 17.sp, Modifier.padding(start = 4.dp, top = 28.dp, bottom = 12.dp), weight = FontWeight.ExtraBold)
            Rings()
            Spacer(Modifier.height(32.dp))
        }
    }
    crop?.let { (avatar, b) -> Cropper(b, avatar, { crop = null }) { crop = null; send(avatar, it) } }
}

private fun shotFile(context: Context) = File(File(context.cacheDir, "camera").apply { mkdirs() }, "profile.jpg")

@Composable
private fun Camera(size: Int, modifier: Modifier, busy: Boolean) = Box(modifier.size(size.dp).background(Color(0x99141518), CircleShape), Alignment.Center) {
    if (busy) Waiting((size * 0.5f).dp, Color.White)
    else Spacer(Modifier.size((size * 0.5f).dp).drawBehind {
        val u = this.size.width / 24
        val line = Stroke(2 * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val body = Path().apply {
            moveTo(3 * u, 9 * u)
            quadraticTo(3 * u, 7 * u, 5 * u, 7 * u)
            lineTo(7.5f * u, 7 * u)
            lineTo(9 * u, 4.5f * u)
            lineTo(15 * u, 4.5f * u)
            lineTo(16.5f * u, 7 * u)
            lineTo(19 * u, 7 * u)
            quadraticTo(21 * u, 7 * u, 21 * u, 9 * u)
            lineTo(21 * u, 17.5f * u)
            quadraticTo(21 * u, 19.5f * u, 19 * u, 19.5f * u)
            lineTo(5 * u, 19.5f * u)
            quadraticTo(3 * u, 19.5f * u, 3 * u, 17.5f * u)
            close()
        }
        drawPath(body, Color.White, style = line)
        drawCircle(Color.White, 3.6f * u, Offset(12 * u, 13 * u), style = line)
    })
}

/** One text field of the block, its name above and how long it may be. */
@Composable
private fun Cell(label: String, value: String, modifier: Modifier, most: Int, before: String = "", count: Boolean = true, onDone: () -> Unit, onText: (String) -> Unit) {
    val c = LocalColors.current
    Column(modifier.heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp), Arrangement.Center) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Words(label, 12.sp, color = c.soft)
            if (count) Words("${value.trim().length} / $most", 12.sp, color = c.soft)
        }
        Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (before.isNotEmpty()) Words(before, 16.sp, color = c.soft, weight = FontWeight.Bold)
            BasicTextField(
                value, { onText(it.take(most)) }, Modifier.weight(1f).semantics { contentDescription = label }, singleLine = true, cursorBrush = SolidColor(c.accent),
                textStyle = TextStyle(color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Bold).face(c),
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { onDone() }),
            )
        }
    }
}

/** The rings a streak has earned; those not reached yet say how many days they take. */
@Composable
private fun Rings() {
    val c = LocalColors.current
    val best = rememberStreak().best
    Row(Modifier.wide().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), Arrangement.spacedBy(4.dp)) {
        for ((id, days) in listOf<Pair<String?, Int>>(null to 0) + Streak.RINGS) {
            val have = best >= days
            val on = Kept.worn == id
            val name = if (id == null) say("Không", "None") else ringName(id)
            Column(Modifier.width(76.dp).semantics { selected = on }.tap(name, 0.94f, have) { Kept.wear(id) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(60.dp), Alignment.Center) {
                    Avatar(56.dp, id, Modifier.graphicsLayer { alpha = if (have) 1f else 0.35f })
                    if (on) Box(Modifier.align(Alignment.TopEnd).size(22.dp).background(c.page, CircleShape).padding(2.dp).background(c.accent, CircleShape), Alignment.Center) { Icon(Glyphs.tick, 12.dp, c.onAccent) }
                }
                Words(name, 12.sp, Modifier.padding(top = 8.dp), color = if (on) c.text else c.soft, weight = if (on) FontWeight.Bold else FontWeight.Medium, align = TextAlign.Center)
                Words(if (have) "" else say("$days ngày", "$days days"), 11.sp, color = c.soft)
            }
        }
    }
}

// ---- choosing the part of a picture

/** The picture lies under a fixed frame and always fills it: one finger moves it, two zoom (ZYX Lab, src/components/CoverCropper.tsx). */
@Composable
private fun Cropper(picture: Bitmap, round: Boolean, onCancel: () -> Unit, onDone: (Bitmap) -> Unit) {
    val scope = rememberCoroutineScope()
    val image = remember(picture) { picture.asImageBitmap() }
    BackHandler { onCancel() }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val wide = constraints.maxWidth.toFloat()
        val tall = constraints.maxHeight.toFloat()
        val d = LocalDensity.current.density
        val shape = if (round) 1f else min(wide / d, tall / d) / COVER_TALL
        val fw = min(wide - 32 * d, (tall - 200 * d) * shape)
        val fh = fw / shape
        val least = max(fw / picture.width, fh / picture.height)
        var k by remember { mutableFloatStateOf(least) }
        var at by remember { mutableStateOf(Offset.Zero) } // the picture's middle, from the frame's
        val mid = Offset(wide / 2, tall / 2 - 20 * d)
        Spacer(
            Modifier.fillMaxSize().pointerInput(picture) {
                detectTransformGestures { centre, pan, by, _ ->
                    val to = (k * by).coerceIn(least, least * 5)
                    val f = centre - mid
                    val p = f + (at - f) * (to / k) + pan
                    val mx = max(0f, (picture.width * to - fw) / 2)
                    val my = max(0f, (picture.height * to - fh) / 2)
                    k = to
                    at = Offset(p.x.coerceIn(-mx, mx), p.y.coerceIn(-my, my))
                }
            }.drawBehind {
                val w = picture.width * k
                val h = picture.height * k
                drawImage(image, dstOffset = IntOffset((mid.x + at.x - w / 2).roundToInt(), (mid.y + at.y - h / 2).roundToInt()), dstSize = IntSize(w.roundToInt(), h.roundToInt()))
                val frame = Rect(mid.x - fw / 2, mid.y - fh / 2, mid.x + fw / 2, mid.y + fh / 2)
                val r = CornerRadius(if (round) fw / 2 else 28 * d)
                drawPath(Path().apply { fillType = PathFillType.EvenOdd; addRect(Rect(Offset.Zero, size)); addRoundRect(RoundRect(frame, r)) }, Color(0xA6000000))
                drawRoundRect(Color.White, frame.topLeft, Size(fw, fh), r, Stroke(1.5f * d))
            }
        )
        Row(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(20.dp).fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).height(52.dp).tap(null, 0.97f, onClick = onCancel).background(Color(0x33FFFFFF), CircleShape), Alignment.Center) { Words(say("Huỷ", "Cancel"), 16.sp, color = Color.White, weight = FontWeight.SemiBold) }
            Box(Modifier.weight(1f).height(52.dp).tap(null, 0.97f) {
                val w = (fw / k).roundToInt().coerceIn(1, picture.width)
                val h = (fh / k).roundToInt().coerceIn(1, picture.height)
                val x = ((picture.width - fw / k) / 2 - at.x / k).roundToInt().coerceIn(0, picture.width - w)
                val y = ((picture.height - fh / k) / 2 - at.y / k).roundToInt().coerceIn(0, picture.height - h)
                scope.launch {
                    val most = if (round) 800 else 1600
                    onDone(withContext(Dispatchers.Default) {
                        val part = Bitmap.createBitmap(picture, x, y, w, h)
                        if (w > most) Bitmap.createScaledBitmap(part, most, (h * most.toFloat() / w).roundToInt().coerceAtLeast(1), true) else part
                    })
                }
            }.background(Color.White, CircleShape), Alignment.Center) { Words(say("Xong", "Done"), 16.sp, color = Color(0xFF111111), weight = FontWeight.SemiBold) }
        }
    }
}

/** Whether the part of a cover where other ZYX apps write the name is light (src/data/profile.ts, measureCoverTone()). */
private fun bright(b: Bitmap): Boolean {
    fun line(v: Int) = (v / 255f).let { if (it <= 0.04045f) it / 12.92f else ((it + 0.055f) / 1.055f).pow(2.4f) }
    var sum = 0f
    var n = 0
    for (i in 0 until 32) for (j in 0 until 16) {
        val p = b.getPixel(((0.3f + 0.7f * i / 32) * b.width).toInt().coerceAtMost(b.width - 1), ((0.14f + 0.28f * j / 16) * b.height).toInt().coerceAtMost(b.height - 1))
        sum += 0.2126f * line(p shr 16 and 255) + 0.7152f * line(p shr 8 and 255) + 0.0722f * line(p and 255)
        n++
    }
    return (sum / n).pow(1 / 2.2f) >= 0.6f
}
