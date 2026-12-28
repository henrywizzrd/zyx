package com.henrywizzrd.zyx.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.link.Answer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class At { Start, Create, Code, Forgot, NewPass, Name }

/** What went wrong, in words. */
fun faultOf(a: Answer): String = when (a) {
    Answer.Wrong -> say("Sai username, email hoặc mật khẩu", "Wrong username, email or password")
    Answer.Taken -> say("Username này đã có người dùng, chọn tên khác nhé", "That username is taken, try another one")
    Answer.EmailTaken -> say("Email này đã được dùng cho tài khoản khác", "This email is already used by another account")
    Answer.Invalid -> say("Username 3–20 ký tự: chữ thường không dấu, số, dấu _ hoặc .", "Username must be 3–20 characters: lowercase letters, numbers, _ or .")
    Answer.None -> say("Không có tài khoản ZYX nào với username hoặc email đó", "No ZYX account with that username or email")
    Answer.Google -> say("Tài khoản này đăng nhập bằng Google nên không có mật khẩu. Hãy dùng Tiếp tục với Google.", "This account signs in with Google, so it has no password. Use Continue with Google.")
    Answer.Soon -> say("Hơi nhanh, chờ một phút rồi thử lại nhé", "Too fast, wait a minute and try again")
    Answer.Weak -> say("Mật khẩu cần ít nhất 6 ký tự", "Password needs at least 6 characters")
    Answer.Offline -> say("Không kết nối được server. Kiểm tra mạng rồi thử lại nhé", "Can't reach the server. Check your connection and try again")
    else -> say("Server đang gặp lỗi, thử lại sau nhé", "Server error, please try again later")
}

/** A field with its name inside; [secret] hides what is typed until asked. */
@Composable
fun TextBox(text: String, onText: (String) -> Unit, name: String, modifier: Modifier = Modifier, secret: Boolean = false, keys: KeyboardType = KeyboardType.Text, last: Boolean = false, onDone: () -> Unit = {}) {
    val c = LocalColors.current
    var seen by remember { mutableStateOf(false) }
    Row(modifier.fillMaxWidth().height(54.dp).background(if (c.dark) c.sunk else c.chosen, RoundedCornerShape(17.dp)).padding(start = 16.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicTextField(
            text, onText, Modifier.weight(1f), textStyle = TextStyle(color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Medium).face(LocalColors.current), singleLine = true, cursorBrush = SolidColor(c.accent),
            visualTransformation = if (secret && !seen) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = if (secret) KeyboardType.Password else keys, imeAction = if (last) ImeAction.Done else ImeAction.Next),
            keyboardActions = if (last) KeyboardActions(onDone = { onDone() }) else KeyboardActions.Default,
        ) { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (text.isEmpty()) Words(name, 16.sp, color = c.soft)
                inner()
            }
        }
        if (secret && text.isNotEmpty()) Box(Modifier.height(44.dp).tap(null) { seen = !seen }.padding(horizontal = 10.dp), Alignment.Center) { Words(if (seen) say("Ẩn", "Hide") else say("Hiện", "Show"), 14.sp, color = c.soft, weight = FontWeight.SemiBold) }
    }
}

private val USERNAME = Regex("[a-z0-9_.]{3,20}")
private val MAIL = Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")

/** Signing in, making an account, a forgotten password (ZYX Lab, src/screens/AuthScreen.tsx). */
@Composable
fun SignInPage(onBack: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var at by remember { mutableStateOf(if (Account.choosing) At.Name else At.Start) }
    var login by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var mail by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var fault by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var wait by remember { mutableIntStateOf(0) } // seconds until another code may be sent
    LaunchedEffect(wait) { if (wait > 0) { delay(1000); wait-- } }

    fun took(a: Answer) {
        busy = false
        when (a) {
            Answer.Ok -> {
                context.toast(say("Chào ${Account.me?.username}!", "Hi ${Account.me?.username}!"))
                onBack()
            }
            Answer.Choose -> { fault = null; at = At.Name }
            Answer.Verify -> { fault = null; code = ""; wait = 60; at = if (at == At.Forgot) At.NewPass else At.Code }
            Answer.Wrong -> fault = if (at == At.Code || at == At.NewPass) say("Mã chưa đúng hoặc đã hết hạn", "Wrong or expired code") else faultOf(a)
            else -> fault = faultOf(a)
        }
    }
    fun run(work: suspend () -> Answer) {
        if (busy) return
        busy = true
        fault = null
        scope.launch { took(work()) }
    }
    fun go(to: At) {
        fault = null
        at = to
    }
    val goBack: () -> Unit = {
        when {
            at == At.Start -> onBack()
            at == At.Name -> { Account.signOut(); go(At.Start) }
            else -> go(At.Start)
        }
    }
    BackHandler(at != At.Start && !Popup.up, goBack)
    LaunchedEffect(Account.came) {
        val a = Account.came ?: return@LaunchedEffect
        Account.came = null
        if (a == Answer.Server) fault = say("Chưa đăng nhập Google xong: Google chưa đưa bạn quay lại ZYX. Thử lại, hoặc đăng nhập bằng cách khác.", "Google sign-in was not finished: Google did not send you back to ZYX. Try again, or sign in another way.")
        else took(a)
    }

    @Composable
    fun Title(title: String, sub: String) {
        Words(title, 34.sp, weight = FontWeight.ExtraBold, lines = 2)
        Words(sub, 15.5.sp, Modifier.padding(top = 8.dp, bottom = 22.dp), color = c.soft, lines = 5)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 20.dp)) {
        Box(Modifier.padding(top = 6.dp, bottom = 22.dp)) { TopButton(Glyphs.back, say("Quay lại", "Back"), goBack) }
        when (at) {
            At.Start -> {
                Title(say("Đăng nhập", "Sign in"), say("Playlist, bài đã thích và chuỗi ngày nghe đi theo tài khoản của bạn.", "Your playlists, likes and streak follow your account."))
                Big(say("Tiếp tục với Google", "Continue with Google"), filled = false, busy = busy) { fault = null; Account.google(context) }
                Row(Modifier.padding(vertical = 18.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f).height(1.dp).background(c.line))
                    Words(say("hoặc tài khoản ZYX", "or your ZYX account"), 13.5.sp, color = c.soft)
                    Spacer(Modifier.weight(1f).height(1.dp).background(c.line))
                }
                fun send() {
                    if (login.isBlank()) fault = say("Nhập username hoặc email", "Enter your username or email")
                    else if (pass.isEmpty()) fault = say("Nhập mật khẩu", "Enter your password")
                    else run { Account.signIn(login, pass) }
                }
                TextBox(login, { login = it.trim(); fault = null }, say("Username hoặc email", "Username or email"), keys = KeyboardType.Email)
                TextBox(pass, { pass = it; fault = null }, say("Mật khẩu", "Password"), Modifier.padding(top = 10.dp), secret = true, last = true, onDone = ::send)
                Fault(fault)
                Box(Modifier.align(Alignment.End).height(44.dp).tap(null) { go(At.Forgot) }.padding(horizontal = 4.dp), Alignment.Center) { Words(say("Quên mật khẩu?", "Forgot password?"), 14.5.sp, color = c.soft, weight = FontWeight.SemiBold) }
                Big(say("Đăng nhập", "Sign in"), Modifier.padding(top = 6.dp), busy = busy) { send() }
                Big(say("Tạo tài khoản ZYX", "Create a ZYX account"), Modifier.padding(top = 10.dp), filled = false) { pass = ""; go(At.Create) }
                Box(Modifier.fillMaxWidth().height(52.dp).tap(null, onClick = onBack), Alignment.Center) { Words(say("Dùng với tư cách khách", "Continue as guest"), 15.sp, color = c.soft, weight = FontWeight.SemiBold) }
            }
            At.Create -> {
                Title(say("Tạo tài khoản", "Create account"), say("Tài khoản ZYX dùng chung trên mọi máy. Mã xác nhận sẽ gửi về email này.", "Your ZYX account works on every device. A code will be sent to this email."))
                fun send() {
                    when {
                        !USERNAME.matches(username) -> fault = faultOf(Answer.Invalid)
                        !MAIL.matches(mail) -> fault = say("Email chưa đúng định dạng", "That email address looks wrong")
                        pass.length < 6 -> fault = faultOf(Answer.Weak)
                        else -> run { if (Account.exists(username) == true) Answer.Taken else Account.signUp(username, mail, pass) }
                    }
                }
                TextBox(username, { username = it.trim().lowercase(); fault = null }, "Username")
                TextBox(mail, { mail = it.trim(); fault = null }, "Email", Modifier.padding(top = 10.dp), keys = KeyboardType.Email)
                TextBox(pass, { pass = it; fault = null }, say("Mật khẩu, ít nhất 6 ký tự", "Password, at least 6 characters"), Modifier.padding(top = 10.dp), secret = true, last = true, onDone = { send() })
                Fault(fault)
                Big(say("Tạo tài khoản", "Create account"), Modifier.padding(top = 18.dp), busy = busy) { send() }
            }
            At.Code -> {
                Title(say("Nhập mã xác nhận", "Enter the code"), say("ZYX đã gửi mã tới ${Account.sentTo}. Mở hộp thư (xem cả mục Spam và Quảng cáo) rồi nhập mã vào đây.", "ZYX sent a code to ${Account.sentTo}. Open your mail (check Spam and Promotions too) and enter it here."))
                fun send() {
                    if (code.length !in 6..8) fault = say("Mã gồm 6–8 chữ số", "The code has 6–8 digits") else run { Account.verify(code) }
                }
                TextBox(code, { t -> code = t.filter(Char::isDigit).take(8); fault = null }, say("Mã", "Code"), keys = KeyboardType.Number, last = true, onDone = { send() })
                Fault(fault)
                Big(say("Xác nhận", "Verify"), Modifier.padding(top = 18.dp), busy = busy) { send() }
                Again(wait) {
                    wait = 60
                    scope.launch { val a = Account.resend(); if (a == Answer.Ok) context.toast(say("Đã gửi mã mới", "New code sent")) else fault = faultOf(a) }
                }
            }
            At.Forgot -> {
                Title(say("Đặt lại mật khẩu", "Reset your password"), say("Nhập username hoặc email, ZYX sẽ gửi mã về email của tài khoản.", "Enter your username or email and ZYX sends a code to the account's email."))
                fun send() {
                    if (login.isBlank()) fault = say("Nhập username hoặc email", "Enter your username or email") else run { Account.forgot(login) }
                }
                TextBox(login, { login = it.trim(); fault = null }, say("Username hoặc email", "Username or email"), keys = KeyboardType.Email, last = true, onDone = { send() })
                Fault(fault)
                Big(say("Gửi mã", "Send code"), Modifier.padding(top = 18.dp), busy = busy) { send() }
            }
            At.NewPass -> {
                Title(say("Mật khẩu mới", "New password"), say("Đã gửi mã tới ${Account.sentTo}, email của tài khoản này.", "We sent a code to ${Account.sentTo}, the email of this account."))
                fun send() {
                    when {
                        code.length !in 6..8 -> fault = say("Mã gồm 6–8 chữ số", "The code has 6–8 digits")
                        pass.length < 6 -> fault = faultOf(Answer.Weak)
                        else -> run { Account.reset(login, code, pass) }
                    }
                }
                TextBox(code, { t -> code = t.filter(Char::isDigit).take(8); fault = null }, say("Mã", "Code"), keys = KeyboardType.Number)
                TextBox(pass, { pass = it; fault = null }, say("Mật khẩu mới", "New password"), Modifier.padding(top = 10.dp), secret = true, last = true, onDone = { send() })
                Fault(fault)
                Big(say("Đổi mật khẩu", "Change password"), Modifier.padding(top = 18.dp), busy = busy) { send() }
                Again(wait) {
                    wait = 60
                    scope.launch { val a = Account.forgot(login); if (a == Answer.Verify) context.toast(say("Đã gửi mã mới", "New code sent")) else fault = faultOf(a) }
                }
            }
            At.Name -> {
                Title(say("Chọn username", "Choose a username"), say("Lần đầu đăng nhập bằng Google: chọn một username (3–20 ký tự, không trùng ai). Bạn bè tìm bạn bằng tên này.", "First time with Google: pick a username (3–20 characters, unique). Friends will find you by this name."))
                fun send() {
                    if (!USERNAME.matches(username)) fault = faultOf(Answer.Invalid) else run { Account.choose(username) }
                }
                TextBox(username, { username = it.trim().lowercase(); fault = null }, "Username", last = true, onDone = { send() })
                Fault(fault)
                Big(say("Hoàn tất", "Done"), Modifier.padding(top = 18.dp), busy = busy) { send() }
            }
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun Fault(text: String?) {
    if (text != null) Words(text, 14.sp, Modifier.padding(top = 10.dp, start = 4.dp, end = 4.dp), color = RED, weight = FontWeight.Medium, lines = 4)
}

@Composable
private fun Again(wait: Int, onTap: () -> Unit) = Box(Modifier.fillMaxWidth().height(52.dp).tap(null, enabled = wait == 0, onClick = onTap), Alignment.Center) {
    Words(if (wait > 0) say("Gửi lại mã sau $wait giây", "Resend code in ${wait}s") else say("Gửi lại mã", "Resend code"), 15.sp, color = LocalColors.current.soft, weight = FontWeight.SemiBold)
}
