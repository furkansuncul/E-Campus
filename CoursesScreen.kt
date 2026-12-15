package com.example.e_campus

import android.content.Context
import android.content.SharedPreferences
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoFixNormal
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.e_campus.ui.theme.ECampusTheme
import org.json.JSONArray
import org.json.JSONObject

data class Course(
    val code: String,
    val name: String,
    val members: Int,
    val online: Int
)

val allCourses = listOf(
    Course("VCD 471", "Advanced Motion Graphics", 90, 42),
    Course("CSE 101", "Introduction to Computer Engineering", 185, 68),
    Course("CSE 211", "Data Structures", 142, 54),
    Course("CSE 343", "Software Engineering", 120, 39),
    Course("MATH 153", "Calculus I", 260, 110),
    Course("MATH 154", "Calculus II", 215, 85),
    Course("PHYS 101", "General Physics I", 230, 92),
    Course("ARCH 201", "Architectural Design Studio II", 78, 31),
    Course("ARCH 302", "Urban Design & Planning", 65, 24),
    Course("EE 203", "Electric Circuit Theory", 110, 47),
    Course("ME 205", "Thermodynamics", 95, 36),
    Course("LAW 105", "Anayasa Hukuku", 175, 59),
    Course("MED 301", "Patoloji ve Patofizyoloji", 140, 62)
)

// =====================================================================
// DERS GÖNDERİLERİ YÖNETİCİSİ (KALICI SHAREDPREFERENCES)
// =====================================================================
class CourseDataManager(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ecampus_course_posts_prefs", Context.MODE_PRIVATE)

    fun getCoursePosts(courseCode: String): List<MockFeedPost> {
        val jsonStr = prefs.getString("posts_$courseCode", null)
        val rawList = if (jsonStr.isNullOrBlank()) {
            val defaults = getDefaultPostsForCourse(courseCode)
            saveCoursePosts(courseCode, defaults)
            defaults
        } else {
            try {
                val array = JSONArray(jsonStr)
                val list = mutableListOf<MockFeedPost>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val userObj = obj.optJSONObject("user")
                    val authorName = userObj?.optString("name", "Öğrenci") ?: "Öğrenci"
                    val authorHandle = userObj?.optString("username", "") ?: ""
                    val isMyPost = userObj?.optString("id", "") == "current_user" || authorName.equals("Furkan Suncul", ignoreCase = true)
                    val resolvedAvatar = UserProfileResolver.getAvatarUrl(
                        context = context,
                        name = authorName,
                        username = authorHandle,
                        isCurrentUser = isMyPost,
                        fallback = userObj?.optString("avatarUrl", "") ?: ""
                    )

                    val user = UserProfileData(
                        id = userObj?.optString("id", "user_course") ?: "user_course",
                        name = authorName,
                        username = authorHandle,
                        department = userObj?.optString("department", "$courseCode Öğrencisi") ?: "$courseCode Öğrencisi",
                        bio = userObj?.optString("bio", "") ?: "",
                        avatarUrl = resolvedAvatar,
                        coverUrl = userObj?.optString("coverUrl", "") ?: ""
                    )

                    list.add(
                        MockFeedPost(
                            id = obj.getString("id"),
                            title = obj.optString("title", ""),
                            description = obj.getString("description"),
                            date = obj.optString("date", "Bugün"),
                            imageUrl = obj.optString("imageUrl", ""),
                            baseLikes = obj.optInt("baseLikes", 10),
                            isClub = false,
                            user = user,
                            timestamp = obj.optLong("timestamp", 0L)
                        )
                    )
                }
                list
            } catch (e: Exception) {
                getDefaultPostsForCourse(courseCode)
            }
        }
        return rawList
    }

    fun addCoursePost(courseCode: String, newPost: MockFeedPost) {
        val current = getCoursePosts(courseCode).toMutableList()
        current.add(0, newPost)
        saveCoursePosts(courseCode, current)
    }

    private fun saveCoursePosts(courseCode: String, posts: List<MockFeedPost>) {
        val array = JSONArray()
        for (post in posts) {
            val obj = JSONObject()
            obj.put("id", post.id)
            obj.put("title", post.title)
            obj.put("description", post.description)
            obj.put("date", post.date)
            obj.put("imageUrl", post.imageUrl)
            obj.put("baseLikes", post.baseLikes)
            obj.put("timestamp", post.timestamp)
            if (post.user != null) {
                val u = JSONObject()
                u.put("id", post.user.id)
                u.put("name", post.user.name)
                u.put("username", post.user.username)
                u.put("department", post.user.department)
                u.put("avatarUrl", post.user.avatarUrl)
                obj.put("user", u)
            }
            array.put(obj)
        }
        prefs.edit().putString("posts_$courseCode", array.toString()).apply()
    }

    private fun getDefaultPostsForCourse(courseCode: String): List<MockFeedPost> {
        val userManager = UserManager(context)
        val canberk = userManager.getUserByName("Canberk Özkan") ?: UserManager.defaultCampusUsers[9]
        val ece = userManager.getUserByName("Ece Yıldız") ?: UserManager.defaultCampusUsers[8]
        val deniz = userManager.getUserByName("Deniz Arda") ?: UserManager.defaultCampusUsers[11]
        val ali = userManager.getUserByName("Ali Yılmaz") ?: UserManager.defaultCampusUsers[0]

        return if (courseCode.contains("VCD", ignoreCase = true) || courseCode == "VCD 471") {
            listOf(
                MockFeedPost(
                    id = "course_${courseCode}_post_1",
                    title = "",
                    description = "Hi everyone! I missed a few classes and was wondering if anyone could share their notes. I'd really appreciate it!",
                    date = "2 saat önce",
                    imageUrl = "",
                    baseLikes = 7,
                    isClub = false,
                    user = canberk,
                    timestamp = parseDateToTimestamp("2 saat önce")
                ),
                MockFeedPost(
                    id = "course_${courseCode}_post_2",
                    title = "After Effects & Cinema4D Ara Proje Render Denemeleri 🎬",
                    description = "VCD 471 ara proje teslimi için hazırladığım kamera hareketi ve tipografi animasyonu. Keyframe geçişleri hakkında geri bildirim verirseniz çok sevinirim!",
                    date = "Dün 16:45",
                    imageUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=600&auto=format&fit=crop&q=80",
                    baseLikes = 23,
                    isClub = false,
                    user = ece,
                    timestamp = parseDateToTimestamp("Dün 16:45")
                ),
                MockFeedPost(
                    id = "course_${courseCode}_post_3",
                    title = "VCD 471 Proje Teslim Kriterleri ve Render Formatları 📌",
                    description = "Vize projesi tesliminde MP4 H.264 (1920x1080 60fps) formatı zorunludur. Proje dosyalarıyla birlikte kaynak klasörünü de Drive'a yüklemeyi unutmayın.",
                    date = "3 gün önce",
                    imageUrl = "",
                    baseLikes = 41,
                    isClub = false,
                    user = deniz,
                    timestamp = parseDateToTimestamp("3 gün önce")
                )
            )
        } else {
            listOf(
                MockFeedPost(
                    id = "course_${courseCode}_post_gen_1",
                    title = "$courseCode Vize Sınav Kapsamı ve Çıkmış Sorular 📚",
                    description = "Arkadaşlar vize konularında ilk 4 üniteden sorumluyuz. Geçen senenin çıkmış sorularını kütüphane çalışma grubuna bıraktım.",
                    date = "3 saat önce",
                    imageUrl = "",
                    baseLikes = 16,
                    isClub = false,
                    user = ali,
                    timestamp = parseDateToTimestamp("3 saat önce")
                ),
                MockFeedPost(
                    id = "course_${courseCode}_post_gen_2",
                    title = "Haftalık Laboratuvar / Atölye Notları 💻",
                    description = "Dünkü uygulamalı derste işlediğimiz adımların ekran görüntülerini ve özet dokümanını paylaşıyorum. Takılan olursa sorabilir.",
                    date = "Dün 14:20",
                    imageUrl = "https://picsum.photos/seed/course-${courseCode.lowercase()}/600/400",
                    baseLikes = 29,
                    isClub = false,
                    user = canberk,
                    timestamp = parseDateToTimestamp("Dün 14:20")
                )
            )
        }
    }
}

// =====================================================================
// DERSLER SAYFASI: Seçili ders yoksa liste, varsa ders detayı
// =====================================================================
@Composable
fun CoursesPageView(
    selectedCourse: Course?,
    onSelectCourse: (Course?) -> Unit,
    onOpenMenu: () -> Unit,
    onUserClick: (UserProfileData) -> Unit = {},
    modifier: Modifier = Modifier,
    primaryBlue: Color = Color(0xFF0052CC)
) {
    if (selectedCourse == null) {
        CourseListView(
            onCourseClick = { onSelectCourse(it) },
            onOpenMenu = onOpenMenu,
            modifier = modifier,
            primaryBlue = primaryBlue
        )
    } else {
        CourseDetailView(
            course = selectedCourse,
            onBack = { onSelectCourse(null) },
            onOpenMenu = onOpenMenu,
            onUserClick = onUserClick,
            modifier = modifier,
            primaryBlue = primaryBlue
        )
    }
}

// ---------------------------------------------------------------------
// 1. Tüm Dersler Listesi + Arama
// ---------------------------------------------------------------------
@Composable
fun CourseListView(
    onCourseClick: (Course) -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier,
    primaryBlue: Color = Color(0xFF0052CC)
) {
    var query by remember { mutableStateOf("") }
    val filtered = allCourses.filter {
        it.code.contains(query.trim(), ignoreCase = true) ||
                it.name.contains(query.trim(), ignoreCase = true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Üst Bar: Hamburger + Arama
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenMenu) {
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = "Menü",
                    tint = Color.Black,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .background(Color(0xFFF1F5F9), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Ara",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (query.isEmpty()) {
                        Text("Ders ara (örn. VCD 471, CSE 101)...", color = Color.Gray, fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 13.sp, color = Color(0xFF1E293B)),
                        cursorBrush = SolidColor(primaryBlue),
                        singleLine = true
                    )
                }
            }
        }

        Text(
            text = "DERS TOPLULUKLARI (${filtered.size})",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.code }) { course ->
                CourseListItem(
                    course = course,
                    onClick = { onCourseClick(course) },
                    primaryBlue = primaryBlue
                )
            }
        }
    }
}

@Composable
private fun CourseListItem(
    course: Course,
    onClick: () -> Unit,
    primaryBlue: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(primaryBlue.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = course.code.split(" ").firstOrNull() ?: "DERS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = course.code,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Text(
                text = course.name,
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                maxLines = 1
            )
        }
        Text(
            text = "${course.members} üye",
            fontSize = 11.sp,
            color = Color.Gray
        )
    }
}

// ---------------------------------------------------------------------
// 2. Ders Detay Sayfası (Sadece Posts ve Resources Sekmeleri)
// ---------------------------------------------------------------------
@Composable
fun CourseDetailView(
    course: Course,
    onBack: () -> Unit,
    onOpenMenu: () -> Unit,
    onUserClick: (UserProfileData) -> Unit = {},
    modifier: Modifier = Modifier,
    primaryBlue: Color = Color(0xFF0052CC)
) {
    val context = LocalContext.current
    var joined by remember(course.code) { mutableStateOf(true) }
    var tab by remember(course.code) { mutableIntStateOf(0) }
    // KULLANICI İSTEĞİ: "discussion kısmı olmasın sadece post kısmı ve resources kısmı olsun"
    val tabs = listOf("Posts", "Resources")
    val greyBox = Color(0xFFEAEAEA)

    var selectedPostForDetail by remember { mutableStateOf<MockFeedPost?>(null) }

    BackHandler {
        if (selectedPostForDetail != null) {
            selectedPostForDetail = null
        } else {
            onBack()
        }
    }

    if (selectedPostForDetail != null) {
        PostDetailScreen(
            post = selectedPostForDetail!!,
            onNavigateBack = { selectedPostForDetail = null },
            onUserClick = onUserClick,
            primaryBlue = primaryBlue
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        // Üst Bar: Hamburger + Geri + Sağ araç çubuğu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenMenu) {
                    Icon(
                        imageVector = Icons.Outlined.Menu,
                        contentDescription = "Menü",
                        tint = Color.Black,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(primaryBlue, CircleShape)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .height(28.dp)
                    .background(greyBox, RoundedCornerShape(4.dp))
                    .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Ekle", tint = Color(0xFF555555), modifier = Modifier.size(13.dp))
                Icon(
                    Icons.Outlined.Share,
                    contentDescription = "Paylaş",
                    tint = Color(0xFF555555),
                    modifier = Modifier
                        .size(13.dp)
                        .clickable {
                            Toast.makeText(context, "${course.code} bağlantısı kopyalandı", Toast.LENGTH_SHORT).show()
                        }
                )
                Icon(Icons.Outlined.Search, contentDescription = "Ara", tint = Color(0xFF555555), modifier = Modifier.size(13.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Başlık Kartı: Mavi şerit + gri alan (avatar, ders kodu, Joined, istatistikler, açıklama)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(greyBox, RoundedCornerShape(8.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(primaryBlue, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color(0xFFCBD5E1), CircleShape)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = course.code,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .height(20.dp)
                                .background(
                                    if (joined) primaryBlue else Color(0xFF94A3B8),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    joined = !joined
                                    Toast.makeText(
                                        context,
                                        if (joined) "${course.code} dersine katıldın" else "${course.code} dersinden ayrıldın",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (joined) "Joined" else "Join",
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• ${course.members} Members   • ${course.online} online   • Academic Channel",
                        fontSize = 9.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
            Text(
                text = "Official course support & discussion community for Yeditepe ${course.code} Students. " +
                        "Share notes, ask questions about exams, and discuss about works.",
                fontSize = 9.sp,
                color = Color(0xFF334155),
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sekmeler (Sadece Posts ve Resources)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                val selected = tab == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { tab = index },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        color = if (selected) primaryBlue else Color(0xFF334155),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (selected) 2.5.dp else 1.dp)
                            .background(if (selected) primaryBlue else Color(0xFFCBD5E1))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        when (tab) {
            0 -> CoursePostsTab(
                course = course,
                primaryBlue = primaryBlue,
                onOpenPostDetail = { selectedPostForDetail = it },
                onUserClick = onUserClick
            )
            else -> CourseResourcesTab(primaryBlue)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// ---------------------------------------------------------------------
// 3. Posts Sekmesi (Gönderi Paylaşma + Tüm Ders Gönderileri)
// ---------------------------------------------------------------------
@Composable
private fun CoursePostsTab(
    course: Course,
    primaryBlue: Color,
    onOpenPostDetail: (MockFeedPost) -> Unit,
    onUserClick: (UserProfileData) -> Unit
) {
    val context = LocalContext.current
    val dataManager = remember(course.code) { CourseDataManager(context) }
    val profileManager = remember { ProfileDataManager(context) }
    val interactionManager = remember { PostInteractionManager(context) }

    val coursePosts = remember(course.code) {
        mutableStateListOf<MockFeedPost>().apply {
            addAll(dataManager.getCoursePosts(course.code))
        }
    }

    var refreshVersion by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // A) Ders İçi Gönderi Paylaşım Kutusu
        CourseQuickPostBox(
            courseCode = course.code,
            primaryBlue = primaryBlue,
            onPostCreated = { newPost ->
                dataManager.addCoursePost(course.code, newPost)
                coursePosts.add(0, newPost)
                refreshVersion++
            }
        )

        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

        Text(
            text = "${course.code} GÖNDERİLERİ (${coursePosts.size})",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            letterSpacing = 0.5.sp
        )

        // B) Ders Gönderileri Listesi
        if (coursePosts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Henüz bu derste paylaşım yapılmamış. İlk notu veya soruyu sen paylaş!",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            coursePosts.forEach { post ->
                CoursePostCard(
                    post = post,
                    courseCode = course.code,
                    primaryBlue = primaryBlue,
                    refreshVersion = refreshVersion,
                    onOpenPostDetail = onOpenPostDetail,
                    onUserClick = onUserClick,
                    onLikeToggled = { refreshVersion++ }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------
// 3.1. Ders İçi Hızlı Gönderi Paylaşım Kutusu (Metin + Çizim + Görsel)
// ---------------------------------------------------------------------
@Composable
private fun CourseQuickPostBox(
    courseCode: String,
    primaryBlue: Color,
    onPostCreated: (MockFeedPost) -> Unit
) {
    val context = LocalContext.current
    val profileManager = remember { ProfileDataManager(context) }
    val currentUserName = remember { profileManager.getUserName() }
    val currentUserAvatar = remember { profileManager.getAvatarUrl() }

    var postText by remember { mutableStateOf("") }
    var attachedImageUrl by remember { mutableStateOf<String?>(null) }
    var isDrawMode by remember { mutableStateOf(false) }

    // Çizim aracı durumu
    val drawingPaths = remember { mutableStateListOf<DrawPath>() }
    var currentPathPoints by remember { mutableStateOf(listOf<Offset>()) }
    var currentColor by remember { mutableStateOf(Color.Black) }
    var isEraserActive by remember { mutableStateOf(false) }

    val hasContent = postText.isNotBlank() || attachedImageUrl != null || drawingPaths.isNotEmpty()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Kullanıcı Avatarı + Giriş Alanı
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(primaryBlue.copy(alpha = 0.1f))
                ) {
                    RemoteImage(url = currentUserAvatar, contentDescription = currentUserName)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 4.dp)
                ) {
                    if (postText.isEmpty()) {
                        Text(
                            text = "$courseCode hakkında bir soru sor veya not paylaş...",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8),
                            lineHeight = 17.sp
                        )
                    }
                    BasicTextField(
                        value = postText,
                        onValueChange = { postText = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(
                            fontSize = 12.sp,
                            color = Color(0xFF1E293B),
                            lineHeight = 17.sp
                        ),
                        cursorBrush = SolidColor(primaryBlue)
                    )
                }
            }

            // Eklenen Görsel Önizleme Kutusu
            if (attachedImageUrl != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE2E8F0))
                ) {
                    RemoteImage(url = attachedImageUrl, contentDescription = "Eklenen Görsel")
                    IconButton(
                        onClick = { attachedImageUrl = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(24.dp)
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Kaldır", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Çizim Alanı
            if (isDrawMode) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val colors = listOf(Color.Black, primaryBlue, Color(0xFFEF4444), Color(0xFF10B981))
                            colors.forEach { color ->
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(color, CircleShape)
                                        .border(
                                            width = if (currentColor == color && !isEraserActive) 2.dp else 0.dp,
                                            color = if (currentColor == color && !isEraserActive) Color(0xFF1E293B) else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            currentColor = color
                                            isEraserActive = false
                                        }
                                )
                            }

                            // Silgi
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(if (isEraserActive) Color(0xFFE2E8F0) else Color.Transparent, CircleShape)
                                    .clickable { isEraserActive = !isEraserActive },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoFixNormal,
                                    contentDescription = "Silgi",
                                    tint = if (isEraserActive) primaryBlue else Color.Gray,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Temizle",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                modifier = Modifier.clickable { drawingPaths.clear() }
                            )
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Kapat",
                                tint = Color.Gray,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        isDrawMode = false
                                        drawingPaths.clear()
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(Color.White, RoundedCornerShape(6.dp))
                            .clip(RoundedCornerShape(6.dp))
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(isEraserActive, currentColor) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            currentPathPoints = listOf(offset)
                                        },
                                        onDrag = { change, _ ->
                                            currentPathPoints = currentPathPoints + change.position
                                        },
                                        onDragEnd = {
                                            if (currentPathPoints.isNotEmpty()) {
                                                val pathColor = if (isEraserActive) Color.White else currentColor
                                                val width = if (isEraserActive) 26f else 5f
                                                drawingPaths.add(DrawPath(currentPathPoints, pathColor, width))
                                                currentPathPoints = emptyList()
                                            }
                                        }
                                    )
                                }
                        ) {
                            drawingPaths.forEach { drawPath ->
                                for (i in 0 until drawPath.points.size - 1) {
                                    drawLine(
                                        color = drawPath.color,
                                        start = drawPath.points[i],
                                        end = drawPath.points[i + 1],
                                        strokeWidth = drawPath.strokeWidth,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                            if (currentPathPoints.size > 1) {
                                val currentDrawColor = if (isEraserActive) Color.White else currentColor
                                val currentWidth = if (isEraserActive) 26f else 5f
                                for (i in 0 until currentPathPoints.size - 1) {
                                    drawLine(
                                        color = currentDrawColor,
                                        start = currentPathPoints[i],
                                        end = currentPathPoints[i + 1],
                                        strokeWidth = currentWidth,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(6.dp))

            // Alt Bar: Araçlar (Görsel, Çizim) ve Paylaş Butonu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            attachedImageUrl = "https://picsum.photos/seed/${courseCode.lowercase()}-${System.currentTimeMillis() % 1000}/600/400"
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = "Görsel Ekle",
                            tint = if (attachedImageUrl != null) primaryBlue else Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { isDrawMode = !isDrawMode },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Brush,
                            contentDescription = "Çizim Yap",
                            tint = if (isDrawMode || drawingPaths.isNotEmpty()) primaryBlue else Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (hasContent) {
                            val drawingUrl = if (drawingPaths.isNotEmpty()) {
                                DrawingUtils.saveDrawingToBitmapFile(context, drawingPaths)
                            } else ""

                            val finalImage = attachedImageUrl ?: (if (drawingUrl.isNotBlank()) drawingUrl else "")

                            val newPost = MockFeedPost(
                                id = "course_${courseCode}_post_${System.currentTimeMillis()}",
                                title = if (postText.lines().isNotEmpty()) postText.lines().first().take(45) else "$courseCode Gönderisi",
                                description = postText,
                                date = "Şimdi",
                                imageUrl = finalImage,
                                baseLikes = 0,
                                isClub = false,
                                user = UserProfileData(
                                    id = "current_user",
                                    name = currentUserName.ifBlank { "Furkan Suncul" },
                                    username = profileManager.getUserHandle(),
                                    department = "Bilgisayar Mühendisliği 3. sınıf",
                                    bio = profileManager.getUserBio(),
                                    avatarUrl = currentUserAvatar,
                                    coverUrl = profileManager.getCoverUrl()
                                ),
                                timestamp = System.currentTimeMillis()
                            )

                            onPostCreated(newPost)

                            postText = ""
                            attachedImageUrl = null
                            drawingPaths.clear()
                            isDrawMode = false
                            Toast.makeText(context, "$courseCode panosuna gönderiniz paylaşıldı!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = hasContent,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryBlue,
                        disabledContainerColor = Color(0xFFCBD5E1)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Paylaş", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------
// 3.2. Ders Gönderi Kartı (Reddit / Instagram Tarzı Etkileşimli)
// ---------------------------------------------------------------------
@Composable
private fun CoursePostCard(
    post: MockFeedPost,
    courseCode: String,
    primaryBlue: Color,
    refreshVersion: Int,
    onOpenPostDetail: (MockFeedPost) -> Unit,
    onUserClick: (UserProfileData) -> Unit,
    onLikeToggled: () -> Unit
) {
    val context = LocalContext.current
    val interactionManager = remember { PostInteractionManager(context) }
    val authorName = post.user?.name ?: "Öğrenci"
    val authorAvatar = UserProfileResolver.getAvatarUrl(
        context = context,
        name = authorName,
        username = post.user?.username ?: "",
        isCurrentUser = post.user?.id == "current_user" || authorName.equals("Furkan Suncul", ignoreCase = true),
        fallback = post.user?.avatarUrl ?: ""
    )

    val voteStatus = interactionManager.getPostVote(post.id)
    val score = interactionManager.getPostScore(post.id, post.baseLikes)
    val commentCount = interactionManager.getCommentCount(post.id)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        // Üst Kısım: Avatar + Yazar Bilgisi + Tarih
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        if (post.user != null) onUserClick(post.user)
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFCBD5E1))
                ) {
                    RemoteImage(url = authorAvatar, contentDescription = authorName)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = authorName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(primaryBlue.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(courseCode, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = primaryBlue)
                        }
                    }
                    Text(
                        text = post.date,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Gönderi Başlığı ve Açıklaması
        if (post.title.isNotBlank() && !post.title.trim().equals(post.description.trim(), ignoreCase = true)) {
            Text(
                text = post.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                modifier = Modifier.clickable { onOpenPostDetail(post) }
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        if (post.description.isNotBlank()) {
            Text(
                text = post.description,
                fontSize = 12.sp,
                color = Color(0xFF334155),
                lineHeight = 18.sp,
                modifier = Modifier.clickable { onOpenPostDetail(post) }
            )
        }

        // Gönderi Görseli (Eğer görsel varsa veya çizim yapıldıysa)
        if (post.imageUrl.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE2E8F0))
                    .clickable { onOpenPostDetail(post) }
            ) {
                RemoteImage(url = post.imageUrl, contentDescription = post.title, contentScale = ContentScale.Crop)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Etkileşim Butonları (Beğen, Yorum Yap, Paylaş)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Beğeni Butonu
            RedditVoteButtons(
                score = score,
                voteStatus = voteStatus,
                onUpvote = {
                    interactionManager.setUpvotePost(post.id)
                    onLikeToggled()
                },
                onDownvote = {
                    interactionManager.setDownvotePost(post.id)
                    onLikeToggled()
                }
            )

            // Yorum Butonu (Reddit tarzı PostDetailScreen açar)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onOpenPostDetail(post) }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Yorum Yap",
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (commentCount > 0) "$commentCount Yorum" else "Yorum Yap",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF334155)
                )
            }

            // Paylaş Butonu
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        Toast.makeText(context, "${courseCode} gönderisi bağlantısı kopyalandı", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Paylaş",
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Paylaş",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------
// 4. Resources Sekmesi (Ders Kaynakları ve Belgeleri)
// ---------------------------------------------------------------------
@Composable
private fun CourseResourcesTab(primaryBlue: Color) {
    val context = LocalContext.current
    val resourceTitles = listOf(
        "Syllabus & Course Outline.pdf",
        "Lecture 1: Principles of Motion.pdf",
        "Lecture 2: Camera Tracking Guide.pdf",
        "Midterm Project Guidelines.pdf",
        "Overlord & Motion 4 Plugins.zip",
        "Keyframe Animation Cheatsheet.pdf",
        "Cinema4D Render Settings.pdf",
        "Typography in Motion References.pdf",
        "Past Exam Sample Solutions.pdf",
        "Recommended Reading List.pdf"
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "DERS DOKÜMANLARI & KAYNAKLAR (${resourceTitles.size})",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            letterSpacing = 0.5.sp
        )

        resourceTitles.forEachIndexed { index, title ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                    .clickable {
                        Toast.makeText(context, "$title indiriliyor...", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(primaryBlue.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (title.endsWith(".zip")) Icons.Outlined.Folder else Icons.Outlined.Description,
                            contentDescription = null,
                            tint = primaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E293B),
                            maxLines = 1
                        )
                        Text(
                            text = "Hafta ${(index / 2) + 1} • Ekleyen: Ders Koordinatörü",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .background(primaryBlue.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "İndir",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CoursesPageViewPreview() {
    ECampusTheme {
        CoursesPageView(selectedCourse = allCourses[0], onSelectCourse = {}, onOpenMenu = {})
    }
}
