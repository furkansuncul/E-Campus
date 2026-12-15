package com.example.e_campus

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Topluluk Kategorileri
 */
fun getClubCategory(clubId: Int): String = when (clubId) {
    1 -> "Sanat & Fotoğrafçılık"
    2 -> "Yazılım & Bilişim"
    3 -> "Müzik & Sahne Sanatları"
    4 -> "Tiyatro & Oyunculuk"
    5 -> "Strateji & Zeka Oyunları"
    6 -> "Doğa & Ekstrem Sporlar"
    7 -> "Girişimcilik & İnovasyon"
    8 -> "Sinema & Kısa Film"
    9 -> "Dans & Performans"
    10 -> "Hitabet & Münazara"
    11 -> "Spor & Sağlıklı Yaşam"
    12 -> "Oyun Geliştirme & Dijital Sanat"
    13 -> "Akademik & Ders Topluluğu"
    else -> "Kampüs Topluluğu"
}

/**
 * Kulübün Neler Yaptığı / Faaliyet Çeşitleri
 */
fun getClubActivities(clubId: Int): List<String> = when (clubId) {
    1 -> listOf("Haftalık Fotoğraf Yürüyüşleri", "Karanlık Oda Baskı Atölyesi", "Dönem Sonu Sergileri")
    2 -> listOf("Mobil & Web Atölyeleri", "48 Saatlik Hackathonlar", "Açık Kaynak Projeler")
    3 -> listOf("Akustik Kampüs Konserleri", "Koro ve Orkestra Provaları", "Enstrüman Dersleri")
    4 -> listOf("Dönem Oyunları & Seçmeler", "Doğaçlama Tiyatro", "Sahne Sanatları Eğitimi")
    5 -> listOf("Haftalık Hızlı Satranç Turnuvaları", "Simultane Gösteriler", "Üniversiteler Ligi")
    6 -> listOf("Hafta Sonu Doğa Yürüyüşleri", "Kaya Tırmanışı Eğitimi", "Şile Kamp Geceleri")
    7 -> listOf("Startup Pitch Günleri", "Yatırımcı Buluşmaları", "Girişimci Söyleşileri")
    8 -> listOf("Yönetmen Söyleşileri", "Kült Film Gösterimleri", "Kısa Film Yarışmaları")
    9 -> listOf("Salsa & Bachata Atölyeleri", "Hip-hop Koreografi", "Bahar Şenliği Sahnesi")
    10 -> listOf("Parlamenter Münazara Ligi", "Retorik & Hitabet Eğitimi", "Ulusal Turnuvalar")
    11 -> listOf("Kampüs Koşu Günleri", "3v3 Basketbol Turnuvası", "Pilates & Fitness Atölyeleri")
    12 -> listOf("48 Saatlik Game Jam", "Blender 3D Modelleme", "Unity / Unreal Engine Atölyeleri")
    13 -> listOf("Haftalık Ders Notları Paylaşımı", "Vize & Final Proje Tartışmaları", "Öğrenci Portfolyo İncelemeleri")
    else -> listOf("Haftalık Toplantılar", "Kampüs Etkinlikleri", "Atölye Çalışmaları")
}

/**
 * Kulübe ait gönderileri MockFeedPost listesi olarak çeker.
 */
fun getPostsForClub(context: Context, club: MockClub): List<MockFeedPost> {
    val profileManager = ProfileDataManager(context)
    val userClubPosts = profileManager.getAllAccountsPosts().filter { it.club.id == club.id && it.isClubPost }.map { p ->
        MockFeedPost(
            id = "user_post_${p.id}",
            title = p.title,
            description = p.description,
            date = p.date,
            imageUrl = p.imageUrl,
            baseLikes = p.likes,
            isClub = true,
            club = club,
            user = if (p.isAnonymous) null else UserProfileData(
                id = "author_${p.id}",
                name = p.authorName,
                username = p.authorUsername,
                department = "Öğrenci",
                bio = "",
                avatarUrl = p.authorAvatar,
                coverUrl = ""
            ),
            isAnonymous = p.isAnonymous,
            anonymousName = p.anonymousName,
            timestamp = if (p.timestamp > 0L) p.timestamp else parseDateToTimestamp(p.date)
        )
    }
    val clubMockPosts = mockPosts.filter { it.club.id == club.id }.map { p ->
        MockFeedPost(
            id = "feed_post_${p.id}",
            title = p.title,
            description = p.description,
            date = p.date,
            imageUrl = p.imageUrl,
            baseLikes = p.likes,
            isClub = true,
            club = club,
            timestamp = parseDateToTimestamp(p.date)
        )
    }
    val combined = (userClubPosts + clubMockPosts).sortedByDescending { it.timestamp }
    return if (combined.isNotEmpty()) {
        combined
    } else {
        listOf(
            MockFeedPost(
                id = "feed_post_gen_${club.id}_1",
                title = "${club.name} Dönem Açılış Toplantısı 🎉",
                description = "Yeni dönem hedeflerimizi ve etkinlik takvimimizi belirlemek için toplanıyoruz. Tüm üyelerimiz davetlidir!",
                date = "Dün",
                imageUrl = club.coverUrl,
                baseLikes = 145,
                isClub = true,
                club = club,
                timestamp = parseDateToTimestamp("Dün")
            ),
            MockFeedPost(
                id = "feed_post_gen_${club.id}_2",
                title = "Haftalık Atölye ve Çalışma Duyurusu 📌",
                description = "Bu haftaki uygulamalı çalışmamız için kayıtlar açıldı. Detaylar için profildeki linke göz atın.",
                date = "3 gün önce",
                imageUrl = "https://picsum.photos/seed/club-gen-${club.id}/600/400",
                baseLikes = 88,
                isClub = true,
                club = club,
                timestamp = parseDateToTimestamp("3 gün önce")
            )
        )
    }
}

// =====================================================================
// TOPLULUKLAR EKRANI (COMMUNITIES)
// En yüksek üyeden en aza doğru sıralı, yatay post kaydırmalı, arama barlı
// =====================================================================
@Composable
fun CommunitiesPageView(
    onOpenMenu: () -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    onClubClick: (MockClub) -> Unit = {},
    onPostClick: (MockFeedPost) -> Unit = {},
    onOpenCommunitySettings: ((MockClub) -> Unit)? = null,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    primaryBlue: Color = Color(0xFF0052CC),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profileManager = remember { ProfileDataManager(context) }

    // Yeni oluşturulan topluluklar en üstte + yerleşik kulüpler üye sayısına göre sıralı
    val sortedClubs = remember(PostInteractionManager.globalInteractionVersion) {
        profileManager.getCustomClubs() + mockClubs.sortedByDescending { it.members }
    }

    var localSearchQuery by remember { mutableStateOf(searchQuery) }
    var followStateVersion by remember { mutableIntStateOf(0) }

    var selectedPostForDetail by remember { mutableStateOf<MockFeedPost?>(null) }
    var selectedClubForProfile by remember { mutableStateOf<MockClub?>(null) }

    BackHandler(enabled = true) {
        if (selectedPostForDetail != null) {
            selectedPostForDetail = null
        } else if (selectedClubForProfile != null) {
            selectedClubForProfile = null
        } else if (onNavigateBack != null) {
            onNavigateBack()
        }
    }

    if (selectedPostForDetail != null) {
        PostDetailScreen(
            post = selectedPostForDetail!!,
            onNavigateBack = { selectedPostForDetail = null },
            onClubClick = { club ->
                selectedPostForDetail = null
                selectedClubForProfile = club
            },
            onUserClick = {},
            primaryBlue = primaryBlue
        )
        return
    }

    if (selectedClubForProfile != null) {
        CommunityProfileScreen(
            club = selectedClubForProfile!!,
            onNavigateBack = {
                selectedClubForProfile = null
                followStateVersion++
            },
            onOpenCommunitySettings = onOpenCommunitySettings,
            primaryBlue = primaryBlue
        )
        return
    }

    // Arama filtrelemesi (Üye sayısı sırasını koruyarak filtreler)
    val effectiveQuery = if (searchQuery.isNotBlank()) searchQuery else localSearchQuery
    val filteredClubs = remember(effectiveQuery, sortedClubs) {
        if (effectiveQuery.isBlank()) {
            sortedClubs
        } else {
            val q = effectiveQuery.trim().lowercase()
            sortedClubs.filter { club ->
                club.name.lowercase().contains(q) ||
                club.tag.lowercase().contains(q) ||
                club.bio.lowercase().contains(q) ||
                getClubCategory(club.id).lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // -------------------------------------------------------------
        // 1. Üst Başlık & Arama Barı
        // -------------------------------------------------------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Geri",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    } else {
                        IconButton(onClick = onOpenMenu) {
                            Icon(
                                imageVector = Icons.Outlined.Menu,
                                contentDescription = "Menü",
                                tint = Color.Black,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Communities",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "Üye sayısına göre sıralı kampüs toplulukları",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .background(primaryBlue.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${filteredClubs.size} Topluluk",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Arama Barı
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Ara",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (effectiveQuery.isEmpty()) {
                            Text(
                                text = "Topluluk ara (örn. Yazılım, Fotoğrafçılık)...",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp
                            )
                        }
                        BasicTextField(
                            value = effectiveQuery,
                            onValueChange = {
                                localSearchQuery = it
                                onSearchQueryChange(it)
                            },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 13.sp, color = Color(0xFF1E293B)),
                            cursorBrush = SolidColor(primaryBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (effectiveQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                localSearchQuery = ""
                                onSearchQueryChange("")
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Temizle",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

        // -------------------------------------------------------------
        // 2. Dikey Topluluk Akışı (Aşağı kaydıra kaydıra tüm kulüpler)
        // -------------------------------------------------------------
        if (filteredClubs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "\"$effectiveQuery\" ile eşleşen bir topluluk bulunamadı.",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                itemsIndexed(filteredClubs, key = { _, club -> club.id }) { index, club ->
                    CommunityCardItem(
                        club = club,
                        rank = index + 1,
                        primaryBlue = primaryBlue,
                        followStateVersion = followStateVersion,
                        onFollowToggled = { followStateVersion++ },
                        onClubClick = { selectedClubForProfile = club },
                        onPostClick = { selectedPostForDetail = it }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------
// 3. Tekil Topluluk Kartı (Başlık + Takip Et + Yana Kaydırılan Postlar + Bilgiler)
// ---------------------------------------------------------------------
@Composable
private fun CommunityCardItem(
    club: MockClub,
    rank: Int,
    primaryBlue: Color,
    followStateVersion: Int,
    onFollowToggled: () -> Unit,
    onClubClick: () -> Unit,
    onPostClick: (MockFeedPost) -> Unit
) {
    val context = LocalContext.current
    val profileManager = remember { ProfileDataManager(context) }
    val interactionManager = remember { PostInteractionManager(context) }
    val isFollowed = remember(club.id, followStateVersion) { profileManager.isClubFollowed(club.id) }
    val isJoined = remember(club.id, followStateVersion, PostInteractionManager.globalInteractionVersion) {
        profileManager.isClubJoined(club.id)
    }
    val posts = remember(club.id, PostInteractionManager.globalInteractionVersion) { getPostsForClub(context, club) }
    val category = getClubCategory(club.id)
    val activities = getClubActivities(club.id)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // A) En Üst: Kulüp Logosu + İsmi + Rank + Takip Et Butonu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onClubClick() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(primaryBlue.copy(alpha = 0.1f))
                            .border(1.5.dp, primaryBlue.copy(alpha = 0.3f), CircleShape)
                    ) {
                        RemoteImage(url = club.imageUrl, contentDescription = club.name)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = club.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(primaryBlue.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = club.tag,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryBlue
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFFEF3C7), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "#$rank • ${club.members} Üye",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF92400E)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 1. TAKİP ET BUTONU (Tüm uygulamada çalışır & kalıcı senkronizedir)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isFollowed) Color(0xFFF1F5F9) else primaryBlue)
                            .border(
                                width = if (isFollowed) 1.dp else 0.dp,
                                color = if (isFollowed) Color(0xFFCBD5E1) else Color.Transparent,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                val newFollow = profileManager.toggleClubFollow(club.id)
                                onFollowToggled()
                                val msg = if (newFollow) "${club.name} takip edildi!" else "${club.name} takipten çıkarıldı"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isFollowed) Icons.Default.Check else Icons.Outlined.Add,
                                contentDescription = null,
                                tint = if (isFollowed) Color(0xFF334155) else Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isFollowed) "Takipte" else "Takip Et",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFollowed) Color(0xFF334155) else Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(5.dp))

                    // 2. KATIL / KATILMA İSTEĞİ BUTONU
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isJoined) Color(0xFFE8F5E9) else Color(0xFF0F172A))
                            .border(
                                width = if (isJoined) 1.dp else 0.dp,
                                color = if (isJoined) Color(0xFF81C784) else Color.Transparent,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                val newJoined = profileManager.toggleClubJoin(club.id)
                                onFollowToggled()
                                val msg = if (newJoined) "${club.name} topluluğuna katılma isteğiniz onaylandı (Katıldınız)!" else "${club.name} topluluğundan ayrıldınız"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isJoined) Icons.Default.Check else Icons.Outlined.GroupAdd,
                                contentDescription = null,
                                tint = if (isJoined) Color(0xFF2E7D32) else Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isJoined) "Üyesin" else "Katıl",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isJoined) Color(0xFF2E7D32) else Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // B) Kulübün Altında Postları: YANA KAYDIRILARAK GEZİLEBİLEN POSTLAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KULÜP GÖNDERİLERİ (${posts.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Yana kaydır ➔",
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(posts, key = { it.id }) { post ->
                    Card(
                        modifier = Modifier
                            .width(230.dp)
                            .clickable { onPostClick(post) },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column {
                            // Görsel
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(105.dp)
                                    .background(Color(0xFFE2E8F0))
                            ) {
                                RemoteImage(url = post.imageUrl, contentDescription = post.title, contentScale = ContentScale.Crop)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(6.dp)
                                        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = post.date,
                                        fontSize = 9.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Başlık ve Açıklama
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = post.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = post.description,
                                    fontSize = 10.sp,
                                    color = Color(0xFF475569),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 14.sp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val postVote = interactionManager.getPostVote(post.id)
                                    val postScore = interactionManager.getPostScore(post.id, post.baseLikes)
                                    RedditVoteButtons(
                                        score = postScore,
                                        voteStatus = postVote,
                                        onUpvote = { interactionManager.setUpvotePost(post.id) },
                                        onDownvote = { interactionManager.setDownvotePost(post.id) },
                                        isSmall = true
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.ChatBubbleOutline,
                                            contentDescription = null,
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "Yorumlar",
                                            fontSize = 10.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // C) Postların Altında: KULÜP HAKKINDA BİLGİLER (Kaç kişi var, neler yapıyorlar)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                // Bilgi Çeşitleri Şeridi: Üye, Takipçi, Kategori
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Groups,
                            contentDescription = null,
                            tint = primaryBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${club.members} Aktif Üye",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${club.followers} Takipçi",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E293B)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(Color.White, RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = category,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(8.dp))

                // Kulüp Açıklaması
                Text(
                    text = club.bio,
                    fontSize = 11.sp,
                    color = Color(0xFF334155),
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Neler Yapıyorlar (Faaliyet Çeşitleri)
                Text(
                    text = "Neler Yapıyoruz?",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 0.3.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    activities.take(3).forEach { act ->
                        Box(
                            modifier = Modifier
                                .background(Color.White, RoundedCornerShape(6.dp))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "• $act",
                                fontSize = 9.sp,
                                color = Color(0xFF1E293B),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Topluluk Profiline Git Butonu
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onClubClick() }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Topluluk Profilini Gör",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = primaryBlue,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}
