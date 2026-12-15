package com.example.e_campus

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.e_campus.ui.theme.ECampusTheme
import kotlinx.coroutines.launch

data class CampusPost(
    val clubTag: String
)

@Composable
fun HomeScreen(
    userName: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dataManager = remember { ProfileDataManager(context) }
    val joinedClubs = remember(PostInteractionManager.globalInteractionVersion) {
        dataManager.getJoinedClubs()
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showSettingsMenu by remember { mutableStateOf(false) }
    var isEditingProfile by remember { mutableStateOf(false) }
    var currentUserName by remember { mutableStateOf(userName) }
    var darkMode by remember { mutableStateOf(false) }
    var selectedCourse by remember { mutableStateOf<Course?>(null) }

    // Sekme Bazlı Ayrı Navigasyon Durumları (Her sekme kendi gezinme geçmişini korur)
    // Sekme 0: Ana Sayfa
    var homeSelectedPost by remember { mutableStateOf<MockFeedPost?>(null) }
    var homeSelectedUser by remember { mutableStateOf<UserProfileData?>(null) }
    var homeSelectedClub by remember { mutableStateOf<MockClub?>(null) }
    var feedRefreshTrigger by remember { mutableIntStateOf(0) }

    // Sekme 1: Keşfet (Search & Communities)
    var searchSelectedPost by remember { mutableStateOf<MockFeedPost?>(null) }
    var searchSelectedUser by remember { mutableStateOf<UserProfileData?>(null) }
    var searchSelectedClub by remember { mutableStateOf<MockClub?>(null) }

    // Sekme 3: Bildirimler
    var notifSelectedUser by remember { mutableStateOf<UserProfileData?>(null) }
    var notifSelectedClub by remember { mutableStateOf<MockClub?>(null) }
    var notifSelectedPost by remember { mutableStateOf<MockFeedPost?>(null) }
    var notifTargetCommentId by remember { mutableStateOf<String?>(null) }

    // Sekme 4: Profil
    var profileSelectedUser by remember { mutableStateOf<UserProfileData?>(null) }
    var profileSelectedClub by remember { mutableStateOf<MockClub?>(null) }
    var initialSettingsClub by remember { mutableStateOf<MockClub?>(null) }

    val openCommunitySettings: (MockClub) -> Unit = { club ->
        initialSettingsClub = club
        homeSelectedPost = null
        homeSelectedUser = null
        homeSelectedClub = null
        searchSelectedPost = null
        searchSelectedUser = null
        searchSelectedClub = null
        notifSelectedPost = null
        notifSelectedUser = null
        notifSelectedClub = null
        profileSelectedUser = null
        profileSelectedClub = null
        isEditingProfile = true
        selectedTab = 4
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Fiziksel geri tuşuna basıldığında aktif sekmenin içindeki detaydan geri çıkılır
    BackHandler {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            when (selectedTab) {
                0 -> {
                    if (homeSelectedPost != null) homeSelectedPost = null
                    else if (homeSelectedUser != null) homeSelectedUser = null
                    else if (homeSelectedClub != null) homeSelectedClub = null
                    else onLogout()
                }
                1 -> {
                    if (searchSelectedPost != null) searchSelectedPost = null
                    else if (searchSelectedUser != null) searchSelectedUser = null
                    else if (searchSelectedClub != null) searchSelectedClub = null
                    else if (searchQuery.isNotEmpty()) searchQuery = ""
                    else selectedTab = 0
                }
                2 -> selectedTab = 0
                3 -> {
                    if (notifSelectedPost != null) {
                        notifSelectedPost = null
                        notifTargetCommentId = null
                    }
                    else if (notifSelectedUser != null) notifSelectedUser = null
                    else if (notifSelectedClub != null) notifSelectedClub = null
                    else selectedTab = 0
                }
                4 -> {
                    if (profileSelectedUser != null) profileSelectedUser = null
                    else if (profileSelectedClub != null) profileSelectedClub = null
                    else if (isEditingProfile) isEditingProfile = false
                    else selectedTab = 0
                }
                5 -> {
                    if (selectedCourse != null) selectedCourse = null
                    else selectedTab = 0
                }
                6 -> selectedTab = 0
                7 -> selectedTab = 0
                else -> onLogout()
            }
        }
    }

    val primaryBlue = Color(0xFF0052CC)
    val navNavyColor = Color(0xFF0F4C81)
    val lightGreyBg = Color(0xFFEAEAEA)
    val inactiveIconColor = Color(0xFF333333)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.76f),
                drawerContainerColor = Color(0xFFFFFBF7),
                drawerShape = RoundedCornerShape(0.dp)
            ) {
                val scrollState = rememberScrollState()
                var isCommunitiesExpanded by remember { mutableStateOf(false) }
                var isSettingsExpanded by remember { mutableStateOf(false) }
                val communitiesArrowRotation by animateFloatAsState(
                    targetValue = if (isCommunitiesExpanded) 180f else 0f,
                    label = "communitiesArrowRotation"
                )
                val settingsArrowRotation by animateFloatAsState(
                    targetValue = if (isSettingsExpanded) 180f else 0f,
                    label = "settingsArrowRotation"
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    // 1. En Üst: Hamburger Menü İkonu (≡)
                    IconButton(
                        onClick = { scope.launch { drawerState.close() } },
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = "Menüyü Kapat",
                            tint = navNavyColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 1.5. Create new community satırı (Sol altı çizili + Sağda lacivert + dairesi)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch { drawerState.close() }
                                selectedTab = 7
                            }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Create new\ncommunity",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = navNavyColor,
                            textDecoration = TextDecoration.Underline,
                            lineHeight = 22.sp
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2B2D6E)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Create new community",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Profile Başlığı (Altı çizili, lacivert)
                    Text(
                        text = "Profile",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = navNavyColor,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clickable {
                                scope.launch { drawerState.close() }
                                profileSelectedUser = null
                                profileSelectedClub = null
                                isEditingProfile = false
                                selectedTab = 4
                            }
                            .padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 3. Your Communities Başlığı (Altı çizili + Açılır/Kapanır Aşağı Ok İkonu)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isCommunitiesExpanded = !isCommunitiesExpanded }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your Communities",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = navNavyColor,
                            textDecoration = TextDecoration.Underline
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Toplulukları Aç/Kapat",
                            tint = navNavyColor,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(communitiesArrowRotation)
                        )
                    }

                    // Katılınan Toplulukların Madde İşaretli Açılır Listesi
                    AnimatedVisibility(visible = isCommunitiesExpanded) {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            if (joinedClubs.isEmpty()) {
                                Text(
                                    text = "• Henüz bir topluluğa katılmadınız",
                                    fontSize = 14.sp,
                                    color = navNavyColor.copy(alpha = 0.6f),
                                    modifier = Modifier.padding(start = 6.dp, top = 3.dp, bottom = 3.dp)
                                )
                            } else {
                                joinedClubs.forEach { club ->
                                    Text(
                                        text = "• ${club.name}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = navNavyColor,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                scope.launch { drawerState.close() }
                                                homeSelectedClub = club
                                                selectedTab = 0
                                            }
                                            .padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "• Tüm Toplulukları Keşfet",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryBlue,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        scope.launch { drawerState.close() }
                                        selectedTab = 6
                                    }
                                    .padding(start = 4.dp, top = 6.dp, bottom = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // 4. Settings Başlığı (Altı çizili + Açılır/Kapanır Aşağı Ok İkonu)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isSettingsExpanded = !isSettingsExpanded }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Settings",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = navNavyColor,
                            textDecoration = TextDecoration.Underline
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Ayarları Aç/Kapat",
                            tint = navNavyColor,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(settingsArrowRotation)
                        )
                    }

                    // Settings Alt Maddeleri (Açılır Liste)
                    AnimatedVisibility(visible = isSettingsExpanded) {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            Text(
                                text = "• General",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = navNavyColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        scope.launch { drawerState.close() }
                                        Toast.makeText(context, "Genel Ayarlar", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
                            )
                            Text(
                                text = "• Edit Profile",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = navNavyColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        scope.launch { drawerState.close() }
                                        profileSelectedUser = null
                                        profileSelectedClub = null
                                        initialSettingsClub = null
                                        isEditingProfile = true
                                        selectedTab = 4
                                    }
                                    .padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
                            )
                            Text(
                                text = "• Privacy & Security",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = navNavyColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        scope.launch { drawerState.close() }
                                        Toast.makeText(context, "Gizlilik ve Güvenlik Ayarları", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
                            )
                            Text(
                                text = "• Manage Communities",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = navNavyColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        scope.launch { drawerState.close() }
                                        selectedTab = 6
                                    }
                                    .padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(36.dp))

                    // 5. Alt Bölüm (Language, Dark Mode, Font Size, Delete Browsing History)
                    // Language
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Language",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = navNavyColor
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFCBD5E1))
                                .clickable {
                                    Toast.makeText(context, "Dil: Türkçe (TR)", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Dil Seç",
                                tint = navNavyColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Dark Mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Dark Mode",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = navNavyColor
                        )
                        Switch(
                            checked = darkMode,
                            onCheckedChange = { darkMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = navNavyColor,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color(0xFFCBD5E1)
                            )
                        )
                    }

                    // Font Size
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Font Size",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = navNavyColor
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFCBD5E1))
                                .clickable {
                                    Toast.makeText(context, "Yazı Boyutu: Standart (100%)", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Yazı Boyutu Seç",
                                tint = navNavyColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Delete Browsing History
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Delete Browsing\nHistory",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = navNavyColor,
                            lineHeight = 17.sp
                        )
                        IconButton(
                            onClick = {
                                Toast.makeText(context, "Tarama geçmişi temizlendi", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete Browsing History",
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // 6. Log Out (En altta ortalı, kırmızı altı çizili)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Log Out",
                            color = Color(0xFFDC2626),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .clickable {
                                    scope.launch { drawerState.close() }
                                    onLogout()
                                }
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.White,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                val isCurrentTabInDetail = when (selectedTab) {
                    0 -> homeSelectedPost != null || homeSelectedUser != null || homeSelectedClub != null
                    1 -> searchSelectedPost != null || searchSelectedUser != null || searchSelectedClub != null
                    3 -> notifSelectedPost != null || notifSelectedUser != null || notifSelectedClub != null
                    4 -> profileSelectedUser != null || profileSelectedClub != null || isEditingProfile
                    5 -> true
                    6 -> true
                    7 -> true
                    else -> false
                }

                // Üst Bar: Ana Sayfada (0) sadece E-CAMPUS logosu; Keşfette (1) arama çubuğu yer alır
                if (!isCurrentTabInDetail) {
                    if (selectedTab == 0) {
                        // 1. Ana Sayfa Üst Barı: Sol Menü + Orta E-CAMPUS Logosu + Sağ Ayarlar (Arama çubuğu YOK)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    imageVector = Icons.Outlined.Menu,
                                    contentDescription = "Menü",
                                    tint = Color.Black,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Text(
                                text = "E-CAMPUS",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryBlue,
                                letterSpacing = 1.sp
                            )

                            Spacer(modifier = Modifier.size(48.dp))
                        }
                    } else if (selectedTab == 1) {
                        // 2. Keşfet Üst Barı: Sol Menü + Orta Arama Çubuğu (Kişi, topluluk, #etiket) + Sağ Ekle Butonu
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    imageVector = Icons.Outlined.Menu,
                                    contentDescription = "Menü",
                                    tint = Color.Black,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            // Orta: Arama Alanı (Kişi, Topluluk veya #etiket ara...)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .padding(horizontal = 8.dp)
                                    .background(lightGreyBg, shape = RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = "Ara",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = "Kullanıcı, topluluk veya #etiket...",
                                                color = Color.Gray,
                                                fontSize = 12.sp
                                            )
                                        }
                                        BasicTextField(
                                            value = searchQuery,
                                            onValueChange = { searchQuery = it },
                                            singleLine = true,
                                            textStyle = TextStyle(fontSize = 13.sp, color = Color.Black),
                                            cursorBrush = SolidColor(primaryBlue),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = { searchQuery = "" },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Temizle",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Sağ: Artı İkonu
                            IconButton(
                                onClick = {
                                    Toast.makeText(context, "Yeni Topluluk / Gönderi Ekle", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Ekle",
                                    tint = Color.Black,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                // Alt Gezinme Çubuğu (Ortasında Mavi Artı Butonu olan 5'li Dock Bar)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .background(Color(0xFFEEEEEE), shape = RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Tüm Ekranlarda Sabit 5'li Dock Bar (Ortasında Mavi Artı Butonu)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 1. Ana Sayfa (Home)
                            IconButton(onClick = { selectedTab = 0 }) {
                                Icon(
                                    imageVector = Icons.Outlined.Home,
                                    contentDescription = "Home",
                                    tint = if (selectedTab == 0) primaryBlue else inactiveIconColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            // 2. Gruplar / Topluluklar / Keşfet
                            IconButton(onClick = { selectedTab = 1 }) {
                                Icon(
                                    imageVector = Icons.Outlined.Groups,
                                    contentDescription = "Groups",
                                    tint = if (selectedTab == 1 || selectedTab == 6) primaryBlue else inactiveIconColor,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // 3. Ortadaki Mavi Dairesel Artı (+) Butonu (Create Post)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(primaryBlue, shape = CircleShape)
                                    .clickable { selectedTab = 2 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Paylaş",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // 4. Bildirimler (Notifications)
                            IconButton(onClick = { selectedTab = 3 }) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = if (selectedTab == 3) primaryBlue else inactiveIconColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            // 5. Profil
                            IconButton(onClick = { selectedTab = 4 }) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountCircle,
                                    contentDescription = "Profile",
                                    tint = if (selectedTab == 4) primaryBlue else inactiveIconColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
            ) {
                when (selectedTab) {
                    0 -> {
                        // Sekme 0: Ana Sayfa Akışı ve Alt Detay Ekranları
                        if (homeSelectedPost != null) {
                            PostDetailScreen(
                                post = homeSelectedPost!!,
                                onNavigateBack = {
                                    homeSelectedPost = null
                                    feedRefreshTrigger++
                                },
                                onClubClick = { club ->
                                    homeSelectedPost = null
                                    homeSelectedClub = club
                                },
                                onUserClick = { user ->
                                    homeSelectedPost = null
                                    homeSelectedUser = user
                                },
                                primaryBlue = primaryBlue
                            )
                        } else if (homeSelectedUser != null) {
                            UserProfileScreen(
                                user = homeSelectedUser!!,
                                onNavigateBack = {
                                    homeSelectedUser = null
                                    feedRefreshTrigger++
                                },
                                onClubClick = { club ->
                                    homeSelectedClub = club
                                },
                                primaryBlue = primaryBlue
                            )
                        } else if (homeSelectedClub != null) {
                            CommunityProfileScreen(
                                club = homeSelectedClub!!,
                                onNavigateBack = {
                                    homeSelectedClub = null
                                    feedRefreshTrigger++
                                },
                                onOpenCommunitySettings = openCommunitySettings,
                                primaryBlue = primaryBlue
                            )
                        } else {
                            MainFeedContent(
                                primaryBlue = primaryBlue,
                                feedRefreshTrigger = feedRefreshTrigger,
                                onClubClick = { club -> homeSelectedClub = club },
                                onUserClick = { user -> homeSelectedUser = user },
                                onPostClick = { post -> homeSelectedPost = post }
                            )
                        }
                    }
                    1 -> {
                        // Sekme 1: Keşfet (Search & Communities) ve Alt Detay Ekranları
                        if (searchSelectedPost != null) {
                            PostDetailScreen(
                                post = searchSelectedPost!!,
                                onNavigateBack = {
                                    searchSelectedPost = null
                                    feedRefreshTrigger++
                                },
                                onClubClick = { club ->
                                    searchSelectedPost = null
                                    searchSelectedClub = club
                                },
                                onUserClick = { user ->
                                    searchSelectedPost = null
                                    searchSelectedUser = user
                                },
                                primaryBlue = primaryBlue
                            )
                        } else if (searchSelectedUser != null) {
                            UserProfileScreen(
                                user = searchSelectedUser!!,
                                onNavigateBack = { searchSelectedUser = null },
                                onClubClick = { club ->
                                    searchSelectedClub = club
                                },
                                primaryBlue = primaryBlue
                            )
                        } else if (searchSelectedClub != null) {
                            CommunityProfileScreen(
                                club = searchSelectedClub!!,
                                onNavigateBack = { searchSelectedClub = null },
                                onOpenCommunitySettings = openCommunitySettings,
                                primaryBlue = primaryBlue
                            )
                        } else {
                            SearchPageView(
                                searchQuery = searchQuery,
                                onSearchQueryChange = { searchQuery = it },
                                primaryBlue = primaryBlue,
                                onClubClick = { club -> searchSelectedClub = club },
                                onUserClick = { user -> searchSelectedUser = user },
                                onPostClick = { post -> searchSelectedPost = post },
                                onOpenAllCommunities = { selectedTab = 6 }
                            )
                        }
                    }
                    2 -> CreatePostView(
                        onNavigateBack = { selectedTab = 0 },
                        onPostCreated = {
                            feedRefreshTrigger++
                            selectedTab = 0
                        },
                        primaryBlue = primaryBlue
                    )
                    3 -> {
                        // Sekme 3: Bildirimler ve Alt Detay Ekranları
                        if (notifSelectedPost != null) {
                            PostDetailScreen(
                                post = notifSelectedPost!!,
                                targetCommentId = notifTargetCommentId,
                                onNavigateBack = {
                                    notifSelectedPost = null
                                    notifTargetCommentId = null
                                    feedRefreshTrigger++
                                },
                                onClubClick = { club ->
                                    notifSelectedClub = club
                                },
                                onUserClick = { user ->
                                    notifSelectedUser = user
                                },
                                primaryBlue = primaryBlue
                            )
                        } else if (notifSelectedUser != null) {
                            UserProfileScreen(
                                user = notifSelectedUser!!,
                                onNavigateBack = { notifSelectedUser = null },
                                onClubClick = { club ->
                                    notifSelectedClub = club
                                },
                                primaryBlue = primaryBlue
                            )
                        } else if (notifSelectedClub != null) {
                            CommunityProfileScreen(
                                club = notifSelectedClub!!,
                                onNavigateBack = { notifSelectedClub = null },
                                onOpenCommunitySettings = openCommunitySettings,
                                primaryBlue = primaryBlue
                            )
                        } else {
                            NotificationsPageView(
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onUserClick = { user -> notifSelectedUser = user },
                                onClubClick = { club -> notifSelectedClub = club },
                                onPostClick = { post, commentId ->
                                    notifSelectedPost = post
                                    notifTargetCommentId = commentId
                                },
                                primaryBlue = primaryBlue
                            )
                        }
                    }
                    5 -> CoursesPageView(
                        selectedCourse = selectedCourse,
                        onSelectCourse = { selectedCourse = it },
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onUserClick = { user ->
                            profileSelectedUser = user
                            selectedTab = 4
                        },
                        primaryBlue = primaryBlue
                    )
                    6 -> CommunitiesPageView(
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onNavigateBack = { selectedTab = 0 },
                        onOpenCommunitySettings = openCommunitySettings,
                        primaryBlue = primaryBlue
                    )
                    7 -> CreateNewCommunityScreen(
                        onNavigateBack = { selectedTab = 0 },
                        onCommunityCreated = { newClub ->
                            feedRefreshTrigger++
                            homeSelectedClub = newClub
                            selectedTab = 0
                        }
                    )
                    4 -> {
                        // Sekme 4: Kullanıcının Kendi Profili
                        if (profileSelectedUser != null) {
                            UserProfileScreen(
                                user = profileSelectedUser!!,
                                onNavigateBack = { profileSelectedUser = null },
                                onClubClick = { club ->
                                    profileSelectedClub = club
                                },
                                primaryBlue = primaryBlue
                            )
                        } else if (profileSelectedClub != null) {
                            CommunityProfileScreen(
                                club = profileSelectedClub!!,
                                onNavigateBack = { profileSelectedClub = null },
                                onOpenCommunitySettings = openCommunitySettings,
                                primaryBlue = primaryBlue
                            )
                        } else if (isEditingProfile) {
                            SettingsScreen(
                                userName = currentUserName,
                                onNavigateBack = {
                                    isEditingProfile = false
                                    initialSettingsClub = null
                                },
                                onLogout = onLogout,
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onProfileUpdated = { newName ->
                                    currentUserName = newName
                                    ProfileDataManager(context).updateProfile(name = newName)
                                },
                                onOpenCommunities = {
                                    isEditingProfile = false
                                    initialSettingsClub = null
                                    selectedTab = 6
                                },
                                initialManagedClub = initialSettingsClub,
                                primaryBlue = primaryBlue
                            )
                        } else {
                            ProfilePageView(
                                userName = currentUserName,
                                onNavigateBack = { selectedTab = 0 },
                                onLogout = onLogout,
                                onEditProfile = {
                                    initialSettingsClub = null
                                    isEditingProfile = true
                                },
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onClubClick = { club -> profileSelectedClub = club },
                                onUserClick = { user -> profileSelectedUser = user },
                                primaryBlue = primaryBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

// Ana Sayfa İçeriği: Üstte "Your Communities" Filtre Alanı + Posts Başlığı + Gönderiler
@Composable
fun MainFeedContent(
    primaryBlue: Color,
    feedRefreshTrigger: Int = 0,
    onClubClick: (MockClub) -> Unit = {},
    onUserClick: (UserProfileData) -> Unit = {},
    onPostClick: (MockFeedPost) -> Unit = {}
) {
    val context = LocalContext.current
    val interactionManager = remember { PostInteractionManager(context) }
    val profileManager = remember { ProfileDataManager(context) }
    val posts = remember { mutableStateListOf<MockFeedPost>().apply { addAll(interactionManager.getCombinedFeedPosts()) } }
    var selectedFilterClub by remember { mutableStateOf<MockClub?>(null) }

    val joinedClubs = remember(PostInteractionManager.globalInteractionVersion, feedRefreshTrigger) {
        val joined = profileManager.getJoinedClubs()
        if (joined.isNotEmpty()) joined else mockClubs
    }

    LaunchedEffect(feedRefreshTrigger, PostInteractionManager.globalInteractionVersion) {
        val updated = interactionManager.getCombinedFeedPosts()
        posts.clear()
        posts.addAll(updated)
    }

    val filteredPosts = remember(posts.toList(), selectedFilterClub) {
        if (selectedFilterClub == null) {
            posts.toList()
        } else {
            posts.filter { it.club?.id == selectedFilterClub!!.id }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Üst Kısım: "Your Communities" Seçilebilir Topluluk Şeridi
        item {
            HomeYourCommunitiesSection(
                clubs = joinedClubs,
                selectedClub = selectedFilterClub,
                onSelectClub = { club ->
                    selectedFilterClub = if (selectedFilterClub?.id == club.id) null else club
                }
            )
        }

        // 1.2. "Posts" Başlık ve Filtre Satırı
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedFilterClub != null) "Posts • ${selectedFilterClub!!.name}" else "Posts",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F4C81)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selectedFilterClub != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFDBEAFE))
                                .clickable { selectedFilterClub = null }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Tümünü Gör ✕",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F4C81)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Filtrele",
                        tint = Color(0xFF0F4C81),
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (selectedFilterClub != null) {
                                    selectedFilterClub = null
                                    Toast.makeText(context, "Tüm topluluk gönderileri gösteriliyor", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Filtrelemek için yukarıdan bir topluluğa dokunun", Toast.LENGTH_SHORT).show()
                                }
                            }
                    )
                }
            }
        }

        // 2. Alt Kısım: Gönderiler (Filtre seçiliyse sadece o topluluğun gönderileri, değilse tümü)
        if (filteredPosts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${selectedFilterClub?.name ?: "Bu topluluk"} içinde henüz gönderi yok",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Alttaki + butonundan bu toplulukta ilk paylaşımı sen yapabilirsin!",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredPosts, key = { it.id }) { post ->
                CommunityPostItem(
                    post = post,
                    primaryBlue = primaryBlue,
                    refreshTrigger = feedRefreshTrigger,
                    onClubClick = onClubClick,
                    onUserClick = onUserClick,
                    onPostClick = onPostClick
                )
            }
        }

        // 3. Liste sonu: "Hepsini gördün" mesajı
        item {
            AllCaughtUpFooter(primaryBlue = primaryBlue)
        }

        // En alttan biraz boşluk
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// Instagram tarzı liste sonu mesajı
@Composable
fun AllCaughtUpFooter(primaryBlue: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .border(2.dp, primaryBlue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = primaryBlue,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Hepsini gördün",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Son günlerde topluluklarından gelen tüm gönderileri gördün.",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

// Ana Sayfa Üst Kısmı: "Your Communities" Seçilebilir Topluluk Filtreleme Şeridi
@Composable
fun HomeYourCommunitiesSection(
    clubs: List<MockClub>,
    selectedClub: MockClub?,
    onSelectClub: (MockClub) -> Unit
) {
    val navNavyColor = Color(0xFF0F4C81)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp)
    ) {
        Text(
            text = "Your Communities",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = navNavyColor
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(clubs, key = { it.id }) { club ->
                val isSelected = selectedClub?.id == club.id
                val circleColor = when (club.id) {
                    12 -> Color(0xFF009944) // yugdaclub (Yeşil)
                    13 -> Color(0xFFB668E8) // VCD 471 (Mor)
                    11 -> Color(0xFF0F4C81) // Sportify (Lacivert)
                    1 -> Color(0xFFE11D48)
                    2 -> Color(0xFF2563EB)
                    3 -> Color(0xFFD97706)
                    4 -> Color(0xFF7C3AED)
                    5 -> Color(0xFF0D9488)
                    6 -> Color(0xFF16A34A)
                    7 -> Color(0xFFEA580C)
                    8 -> Color(0xFF4F46E5)
                    9 -> Color(0xFFDB2777)
                    else -> Color(0xFF0284C7)
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) Color(0xFFDBEAFE) else Color(0xFFE2E2E2))
                        .border(
                            width = if (isSelected) 2.dp else 0.dp,
                            color = if (isSelected) navNavyColor else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectClub(club) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(circleColor),
                        contentAlignment = Alignment.Center
                    ) {
                        RemoteImage(
                            url = club.imageUrl,
                            contentDescription = club.name
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = club.name.uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = navNavyColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// Post Kartı (Kulüp / Kullanıcı Avatarı/Adına tıklanınca profile gider, karta tıklanınca Reddit tarzı post açılır)
@Composable
fun CommunityPostItem(
    post: MockFeedPost,
    primaryBlue: Color,
    refreshTrigger: Int = 0,
    onClubClick: (MockClub) -> Unit = {},
    onUserClick: (UserProfileData) -> Unit = {},
    onPostClick: (MockFeedPost) -> Unit = {}
) {
    val context = LocalContext.current
    val interactionManager = remember { PostInteractionManager(context) }
    val profileManager = remember { ProfileDataManager(context) }
    val currentUserName = remember { profileManager.getUserName() }
    val isMyPost = post.id.startsWith("user_post_") ||
        post.user?.id == "current_user" ||
        (!post.isAnonymous && post.user?.name.equals(currentUserName, ignoreCase = true))

    val navNavy = Color(0xFF0F4C81)
    val greyBoxBg = Color(0xFFDCDCDC)
    val mutedIconColor = Color(0xFF7A7A7A)

    val voteStatus = interactionManager.getPostVote(post.id)
    val score = interactionManager.getPostScore(post.id, post.baseLikes)
    val commentCount = interactionManager.getCommentCount(post.id)
    val isSaved = interactionManager.isPostSaved(post.id)

    var postMenuExpanded by remember { mutableStateOf(false) }
    var isDeleted by remember { mutableStateOf(false) }

    if (isDeleted) return

    val isAnon = post.isAnonymous
    val anonDisplayName = post.anonymousName.ifBlank { "Anonim Kullanıcı" }
    val authorName = if (isAnon) {
        anonDisplayName
    } else if (post.club != null && post.user == null) {
        post.club.name
    } else {
        post.user?.name ?: post.club?.name ?: "Öğrenci"
    }
    val authorAvatar = if (post.club != null) {
        post.club.imageUrl
    } else if (isAnon) {
        ""
    } else {
        UserProfileResolver.getAvatarUrl(
            context = context,
            name = authorName,
            username = post.user?.username ?: "",
            isCurrentUser = isMyPost,
            fallback = post.user?.avatarUrl ?: ""
        )
    }

    val openAuthorProfile: () -> Unit = {
        if (isAnon) {
            Toast.makeText(context, "Anonim gönderi: Kullanıcı profili gizlidir", Toast.LENGTH_SHORT).show()
        } else if (post.user != null) {
            val targetUser = if (isMyPost) {
                UserProfileData(
                    id = "current_user",
                    name = profileManager.getUserName(),
                    username = profileManager.getUserHandle(),
                    department = "Bilgisayar Mühendisliği 3. sınıf",
                    bio = profileManager.getUserBio(),
                    avatarUrl = profileManager.getAvatarUrl(),
                    coverUrl = profileManager.getCoverUrl()
                )
            } else {
                post.user
            }
            onUserClick(targetUser)
        } else if (post.club != null) {
            onClubClick(post.club)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // 1. Üst Satır: Yuvarlak Topluluk Avatarı + Üstte Topluluk Adı (ⓘ) + Altında Yazar veya Anonim Nickname | Sağda Üç Nokta (•••)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (post.club != null) Color(0xFFB668E8) else if (isAnon) Color(0xFF334155) else Color(0xFFB668E8))
                        .clickable {
                            if (post.club != null) onClubClick(post.club) else openAuthorProfile()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (post.club != null || !isAnon) {
                        RemoteImage(url = authorAvatar, contentDescription = post.club?.name ?: authorName)
                    } else {
                        Text("🕵️", fontSize = 14.sp)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    // Üst satır: Her zaman topluluk ismi (varsa) + bilgi ikonu
                    if (post.club != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onClubClick(post.club) }
                        ) {
                            Text(
                                text = post.club.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = navNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Topluluk Detayı",
                                tint = mutedIconColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Alt satır: Anonim nickname veya paylaşan kullanıcı
                    if (isAnon) {
                        Text(
                            text = "🕵️ $anonDisplayName",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable {
                                Toast.makeText(context, "Anonim gönderi: Kullanıcı profili gizlidir", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else if (post.user != null) {
                        Text(
                            text = "${post.user.name} (${post.user.username})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { openAuthorProfile() }
                        )
                    }
                }
            }

            // Sağ: Üç Nokta Menüsü (•••) — Copy the Link, Report, Not Interested
            Box {
                IconButton(
                    onClick = { postMenuExpanded = true },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreHoriz,
                        contentDescription = "Seçenekler",
                        tint = mutedIconColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                DropdownMenu(
                    expanded = postMenuExpanded,
                    onDismissRequest = { postMenuExpanded = false },
                    modifier = Modifier.background(Color(0xFFFFFBF7))
                ) {
                    DropdownMenuItem(
                        text = { Text("Copy the Link", fontSize = 13.sp, color = mutedIconColor) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Link,
                                contentDescription = null,
                                tint = mutedIconColor,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            postMenuExpanded = false
                            Toast.makeText(context, "Gönderi bağlantısı kopyalandı", Toast.LENGTH_SHORT).show()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Report", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Flag,
                                contentDescription = null,
                                tint = Color(0xFFB91C1C),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            postMenuExpanded = false
                            Toast.makeText(context, "Gönderi moderasyona bildirildi", Toast.LENGTH_SHORT).show()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Not Interested", fontSize = 13.sp, color = mutedIconColor) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.VisibilityOff,
                                contentDescription = null,
                                tint = mutedIconColor,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            postMenuExpanded = false
                            isDeleted = true
                            Toast.makeText(context, "Benzer gönderiler gizlendi", Toast.LENGTH_SHORT).show()
                        }
                    )

                    if (isMyPost) {
                        HorizontalDivider(color = Color(0xFFE2E8F0))
                        DropdownMenuItem(
                            text = { Text("Sil", color = Color(0xFFEF4444), fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            onClick = {
                                postMenuExpanded = false
                                val postIdNum = post.id.removePrefix("user_post_").toIntOrNull()
                                if (postIdNum != null) {
                                    profileManager.deletePost(postIdNum)
                                }
                                isDeleted = true
                                Toast.makeText(context, "Gönderi silindi", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 2. Başlık (Kutucuksuz, daha kalın punto)
        Text(
            text = post.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A),
            lineHeight = 21.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onPostClick(post) }
        )

        // 3. İçerik / Medya (Kutucuksuz temiz düzen)
        if (post.imageUrl.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE2E8F0))
                    .clickable { onPostClick(post) },
                contentAlignment = Alignment.Center
            ) {
                RemoteImage(url = post.imageUrl, contentDescription = post.title)
            }
        }

        if (post.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = post.description,
                fontSize = 13.sp,
                color = Color(0xFF334155),
                lineHeight = 18.sp,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPostClick(post) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4. Alt Aksiyon Çubuğu: Sol (⬆ 1 ⬇  💬 6) | Sağ (🔖 Kaydet  ⬆ Paylaş)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Sol: Upvote + Skor + Downvote + Yorum
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowUpward,
                        contentDescription = "Upvote",
                        tint = if (voteStatus == 1) navNavy else mutedIconColor,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .clickable {
                                val newVote = interactionManager.setUpvotePost(post.id)
                                val msg = if (newVote == 1) "Upvoteladın 🔺" else "Oyun geri alındı"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$score",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = when (voteStatus) {
                            1 -> navNavy
                            -1 -> Color(0xFFDC2626)
                            else -> mutedIconColor
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Outlined.ArrowDownward,
                        contentDescription = "Downvote",
                        tint = if (voteStatus == -1) Color(0xFFDC2626) else mutedIconColor,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .clickable {
                                val newVote = interactionManager.setDownvotePost(post.id)
                                val msg = if (newVote == -1) "Downvoteladın 🔻" else "Oyun geri alındı"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onPostClick(post) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Yorumlar",
                        tint = mutedIconColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$commentCount",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = mutedIconColor
                    )
                }
            }

            // Sağ: Kaydet (Doğrudan Kütüphaneye Kaydet) & Paylaş
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Kaydet",
                    tint = if (isSaved) primaryBlue else mutedIconColor,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .clickable {
                            val nowSaved = interactionManager.toggleSavePost(post.id)
                            val msg = if (nowSaved) "Kütüphanene kaydedildi" else "Kaydedilenlerden çıkarıldı"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                )
                Icon(
                    imageVector = Icons.Outlined.FileUpload,
                    contentDescription = "Paylaş",
                    tint = mutedIconColor,
                    modifier = Modifier
                        .size(21.dp)
                        .clip(CircleShape)
                        .clickable {
                            Toast.makeText(context, "Gönderi paylaşıldı", Toast.LENGTH_SHORT).show()
                        }
                )
            }
        }
    }
}

// Gruplar Sekmesi
@Composable
fun GroupsPlaceholderView(primaryBlue: Color) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Groups,
            contentDescription = null,
            tint = primaryBlue,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Yeditepe Kampüs Toplulukları",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Kulüp ve topluluk duyuruları burada listelenecek.",
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}

// Bildirimler Sekmesi
@Composable
fun NotificationsPlaceholderView(primaryBlue: Color) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Notifications,
            contentDescription = null,
            tint = primaryBlue,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Bildirimler",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Henüz yeni bir bildiriminiz bulunmuyor.",
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}

// Profil Sekmesi
@Composable
fun ProfileView(userName: String, onLogout: () -> Unit, primaryBlue: Color) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(Color(0xFFE3F2FD), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(50.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Hoş geldin,",
                fontSize = 16.sp,
                color = Color.Gray
            )
            Text(
                text = userName.ifBlank { "Yeditepeli" },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue
            )
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🎓 E-Campus Hesabı",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Giriş yapılmış oturum aktif. Çıkış yapana kadar cihazınızda açık kalacaktır.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
        ) {
            Icon(imageVector = Icons.Outlined.ExitToApp, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.size(8.dp))
            Text("Çıkış Yap", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun DrawerMenuItem(
    icon: ImageVector,
    title: String,
    textColor: Color = Color(0xFF1E293B),
    iconColor: Color = Color(0xFF4B5563),
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = textColor)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    ECampusTheme {
        HomeScreen(userName = "Furkan", onLogout = {})
    }
}
