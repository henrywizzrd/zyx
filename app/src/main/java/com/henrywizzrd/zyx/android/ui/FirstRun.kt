package com.henrywizzrd.zyx.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.henrywizzrd.zyx.android.keep.Library
import com.henrywizzrd.zyx.android.link.Account
import com.henrywizzrd.zyx.android.log.AppLog
import java.util.Locale

/** The first-run steps of ZYX Lab (src/screens/onboarding/Flow.tsx), in the Dot style: language, sign in, country, age group, occupation. */
object FirstRun {
    val steps get() = if (Account.me == null && Library.recent.isEmpty()) listOf("language", "signin", "country", "age", "job") else listOf("country", "age", "job")
    val up get() = !Kept.asked && Pages.stack.isEmpty() && !Sheet.up
}

private val FLOW_RED = Color(0xFFD71921)

@Composable
fun FirstRunHost() {
    if (Kept.asked) return
    val all = remember { FirstRun.steps }
    var at by remember { mutableIntStateOf(0) }
    var country by remember { mutableStateOf(Kept.country) }
    var age by remember { mutableStateOf<String?>(null) }
    var job by remember { mutableStateOf<String?>(null) }
    // an account that has answered on another phone is not asked again; signing in moves on by itself
    LaunchedEffect(Account.me) {
        if (Account.me == null) return@LaunchedEffect
        if (Account.aboutKnown()) { AppLog.add("ui", "first-run questions already answered on this account · ui/FirstRun.kt"); return@LaunchedEffect Kept.nowAsked() }
        if (all[at] == "signin") at++
    }
    if (!FirstRun.up) return
    val dark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalColors provides remember(dark) { Wear("dot", dotDark = dark).colors(dark) }) {
        val c = LocalColors.current
        val scope = rememberCoroutineScope()
        fun next(skip: Boolean = false) {
            if (at < all.size - 1) { at++; return }
            Kept.chooseCountry(country)
            Kept.nowAsked()
            AppLog.add("ui", "first-run questions done · ui/FirstRun.kt")
            Account.tellAbout(country, age, if (skip) null else job)
        }
        BackHandler { if (at > 0) at-- }
        Column(Modifier.fillMaxSize().background(c.page).pointerInput(Unit) { detectTapGestures { } }.statusBarsPadding().navigationBarsPadding().imePadding().padding(horizontal = 24.dp, vertical = 12.dp)) {
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(64.dp)) { if (at > 0) Box(Modifier.size(42.dp).tap(say("Quay lại", "Back")) { at-- }.raised(c, CircleShape), Alignment.Center) { Icon(Glyphs.back, 20.dp, c.text) } }
                Row(Modifier.weight(1f), Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
                    for (i in all.indices) Spacer(Modifier.size(if (i == at) 9.dp else 7.dp).background(if (i == at) FLOW_RED else if (i < at) c.text else c.line, CircleShape))
                }
                Box(Modifier.width(64.dp), Alignment.CenterEnd) { if (all[at] == "age" || all[at] == "job") Words(say("Bỏ qua", "Skip"), 15.sp, Modifier.tap(null) { if (all[at] == "age") age = null; next(true) }.padding(vertical = 10.dp), color = c.soft) }
            }
            AnimatedContent(at, Modifier.weight(1f).fillMaxWidth(), { val d = if (targetState > initialState) 1 else -1; slideInHorizontally(tween(320)) { it * d } togetherWith slideOutHorizontally(tween(320)) { -it * d } }, label = "step") { n ->
                Column(Modifier.fillMaxSize().padding(top = 26.dp), Arrangement.spacedBy(12.dp)) {
                    when (all[n]) {
                        "language" -> {
                            Head("Pick your\nlanguage", "You can change it later in Settings.")
                            for ((id, name, sub) in listOf(Triple("vi", "Tiếng Việt", "Vietnamese"), Triple("en", "English", "English"))) Pickable(name, if (Locale.getDefault().language == id) "$sub, matches your phone" else sub, say("vi", "en") == id) { Kept.speak(id) }
                        }
                        "signin" -> {
                            Head(say("Đăng nhập", "Sign in"), say("Playlist, bài đã thích và chuỗi ngày nghe đi theo tài khoản của bạn.", "Your playlists, likes and streak follow your account."))
                            Pickable(say("Đăng nhập hoặc tạo tài khoản", "Sign in or create an account"), say("Google hoặc tài khoản ZYX", "Google or a ZYX account"), false) { Pages.open(Place("signin")) }
                            Pickable(say("Dùng với tư cách khách", "Continue as guest"), say("Đăng nhập sau cũng được", "You can sign in later"), false) { next() }
                        }
                        "country" -> {
                            Head(say("Bạn nghe nhạc\nở đâu?", "Where are\nyou listening?"), say("Dùng cho bảng xếp hạng và mục thịnh hành.", "Sets your charts and trending."))
                            var find by remember { mutableStateOf(TextFieldValue()) }
                            val every = remember { Locale.getISOCountries().map { it to countryName(it) }.sortedWith(compareBy(java.text.Collator.getInstance()) { it.second }) }
                            val shown = remember(find.text, country) { val k = fold(find.text.trim()); if (k.isEmpty()) every.sortedByDescending { it.first == country } else every.filter { k in fold(it.second) || it.first.equals(k, true) } }
                            PopField(find, { find = it }, say("Tìm quốc gia", "Search a country"), Modifier.fillMaxWidth(), say("Tìm quốc gia", "Search a country"))
                            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) { items(shown, { it.first }) { (code, name) -> Pickable(name, if (code == Kept.country && !Kept.countryPicked) say("Lấy theo máy của bạn", "Detected from your phone") else null, country == code) { country = code } } }
                        }
                        "age" -> {
                            Head(say("Bạn bao nhiêu\ntuổi?", "How old\nare you?"), say("Chỉ cần khoảng tuổi. Giúp gợi ý nhạc mà người cùng lứa hay nghe. Không hiện trên hồ sơ.", "Only a range. Helps pick music people your age play. Never shown on your profile."))
                            for ((id, name) in listOf("u18" to say("Dưới 18", "Under 18"), "18_24" to "18–24", "25_34" to "25–34", "35p" to "35+")) Pickable(name, null, age == id) { age = id }
                        }
                        else -> {
                            Head(say("Bạn đang\nlàm gì?", "What keeps\nyou busy?"), say("Giúp ZYX biết mình đang phục vụ ai. Không hiện trên hồ sơ.", "Helps us know who ZYX is for. Never shown on your profile."))
                            Pickable(say("Học sinh, sinh viên", "Student"), say("Đang đi học", "School or university"), job == "student") { job = "student" }
                            Pickable(say("Đã đi làm", "Working"), say("Đi làm hoặc tự kinh doanh", "A job or my own business"), job == "working") { job = "working" }
                            Pickable(say("Chưa có việc ổn định", "Between things"), say("Hiện chưa có công việc cố định", "No steady work right now"), job == "between") { job = "between" }
                            Pickable(say("Không muốn nói", "Rather not say"), null, job == "na") { job = "na" }
                        }
                    }
                }
            }
            if (all[at] != "signin") {
                val ok = when (all[at]) { "age" -> age != null; "job" -> job != null; else -> true }
                Box(Modifier.padding(top = 12.dp).fillMaxWidth().height(58.dp).tap(null, 0.98f, ok) { next() }.background(if (ok) c.text else c.line, CircleShape), Alignment.Center) { Words(if (at == all.size - 1) say("Bắt đầu nghe", "Start listening") else say("Tiếp tục", "Continue"), 18.sp, color = if (ok) c.page else c.soft, weight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun Head(title: String, sub: String) {
    Words(title, 42.sp, weight = FontWeight.Bold, lines = 3)
    Words(sub, 15.sp, Modifier.padding(bottom = 6.dp), color = LocalColors.current.soft, lines = 4)
}

/** A choice lies in a well; the chosen one is a raised block with a red dot. */
@Composable
private fun Pickable(name: String, sub: String?, on: Boolean, onTap: () -> Unit) {
    val c = LocalColors.current
    val shape = RoundedCornerShape(20.dp)
    Row(Modifier.fillMaxWidth().height(if (sub == null) 58.dp else 68.dp).semantics { selected = on; role = Role.RadioButton }.tap(null, 0.98f, onClick = onTap).then(if (on) Modifier.raised(c, shape) else Modifier.pressed(c, shape)).padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Words(name, 17.sp, weight = FontWeight.SemiBold)
            if (sub != null) Words(sub, 13.sp, color = c.soft)
        }
        if (on) Spacer(Modifier.size(10.dp).background(FLOW_RED, CircleShape))
    }
}
