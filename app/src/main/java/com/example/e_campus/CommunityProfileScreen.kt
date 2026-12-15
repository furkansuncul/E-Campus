package com.example.e_campus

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CommunityProfileScreen(
    club: MockClub,
    onNavigateBack: () -> Unit,
    onOpenCommunitySettings: ((MockClub) -> Unit)? = null,
    primaryBlue: Color = Color(0xFF0052CC)
) {
    val context = LocalContext.current
    val dataManager = remember { ProfileDataManager(context) }
    val version = PostInteractionManager.globalInteractionVersion
    val clubName = remember(club.id, version) { dataManager.getClubName(club) }
    val clubBio = remember(club.id, version) { dataManager.getClubBio(club) }
    val isAdmin = remember(club.id, version) { dataManager.isCurrentUserAdmin(club.id) }
    val isModerator = remember(club.id, version) { dataManager.isCurrentUserModerator(club.id) }
    var isFollowing by remember(club.id, version) { mutableStateOf(dataManager.isClubFollowed(club.id)) }
    var isJoined by remember(club.id, version) {
        mutableStateOf(dataManager.isClubJoined(club.id))
    }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Gönderiler, 1: Galeri
    var selectedPostForDetail by remember { mutableStateOf<MockFeedPost?>(null) }

    BackHandler {
        if (selectedPostForDetail != null) {
            selectedPostForDetail = null
        } else {
            onNavigateBack()
        }
    }

    if (selectedPostForDetail != null) {
        PostDetailScreen(
            post = selectedPostForDetail!!,
            onNavigateBack = { selectedPostForDetail = null },
            onClubClick = {},
            primaryBlue = primaryBlue
        )
        return
    }

    // Bu kulübe ait gönderiler (mock verilerden filtrele + tüm hesapların topluluğa attığı gönderiler)
    val clubPosts = remember(club.id, PostInteractionManager.globalInteractionVersion) {
        val staticPosts = mockPosts.filter { it.club.id == club.id }
        val userClubPosts = dataManager.getAllAccountsPosts().filter { it.club.id == club.id }
        val combined = (userClubPosts + staticPosts).distinctBy { it.id }
        if (combined.isNotEmpty()) combined else listOf(
            MockPost(
                id = 999,
                club = club,
                title = "${club.name} Dönem Açılış Buluşması",
                description = "Yeni dönem etkinliklerimiz başlıyor. Tüm üyelerimizi kampüs merkez kafeye bekliyoruz!",
                date = "1 Kas 2026",
                imageUrl = club.coverUrl
            )
        )
    }

    val followerCount = if (isFollowing) club.followers + 1 else club.followers

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // -------------------------------------------------------------
        // 1. Üst Bar: Geri Dön Tuşu + Başlık + Paylaş Butonu
        // -------------------------------------------------------------
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF1E293B)
                    )
                }

                Text(
                    text = clubName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    maxLines = 1
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if ((isAdmin || isModerator) && onOpenCommunitySettings != null) {
                        IconButton(
                            onClick = { onOpenCommunitySettings(club) }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Topluluk Ayarları",
                                tint = Color(0xFF0F4C81),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            Toast.makeText(context, "$clubName profili paylaşıldı", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Paylaş",
                            tint = Color(0xFF1E293B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // 2. Kapak Fotoğrafı + Büyük Profil Avatarı
        // -------------------------------------------------------------
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                // Kapak
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(Color(0xFFE2E8F0))
                ) {
                    RemoteImage(
                        url = club.coverUrl,
                        contentScale = ContentScale.Crop,
                        contentDescription = "Kapak"
                    )
                }

                // Avatar (Kapağın sol altında dışarı taşan daire)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp)
                        .size(80.dp)
                        .border(3.dp, Color.White, CircleShape)
                        .background(primaryBlue, CircleShape)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    RemoteImage(
                        url = club.imageUrl,
                        contentDescription = club.name
                    )
                }
            }
        }

        // -------------------------------------------------------------
        // 3. Kulüp Bilgileri: İsim, Etiket, Bio, İstatistikler
        // -------------------------------------------------------------
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = clubName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = club.tag,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Yeditepe Topluluğu",
                            fontSize = 10.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (isAdmin || isModerator) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF0F4C81).copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isAdmin) "Yönetici" else "Moderatör",
                                fontSize = 10.sp,
                                color = Color(0xFF0F4C81),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = clubBio,
                    fontSize = 13.sp,
                    color = Color(0xFF334155),
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // İstatistik Kutusu: Gönderi, Takipçi, Üye
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = clubPosts.size.toString(),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(text = "Gönderi", fontSize = 11.sp, color = Color.Gray)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = followerCount.toString(),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(text = "Takipçi", fontSize = 11.sp, color = Color.Gray)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = (if (isJoined) club.members + 1 else club.members).toString(),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(text = "Üye", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // -------------------------------------------------------------
                // 4. KULLANICININ İSTEDİĞİ TUŞLAR:
                //    - "Takip Et"
                //    - "Community'e Katıl / Katılma İsteği Gönder"
                // -------------------------------------------------------------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Takip Et Butonu
                    Button(
                        onClick = {
                            isFollowing = dataManager.toggleClubFollow(club.id)
                            val msg = if (isFollowing) "$clubName takip ediliyor" else "$clubName takipten çıkarıldı"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowing) Color(0xFFE2E8F0) else primaryBlue,
                            contentColor = if (isFollowing) Color(0xFF1E293B) else Color.White
                        )
                    ) {
                        Icon(
                            imageVector = if (isFollowing) Icons.Outlined.Check else Icons.Outlined.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFollowing) "Takip Ediliyor" else "Takip Et",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Community'e Katılma İsteği Gönder / Katıl Butonu
                    Button(
                        onClick = {
                            val newJoined = dataManager.toggleClubJoin(club.id)
                            isJoined = newJoined
                            val msg = if (newJoined) "$clubName topluluğuna katıldınız!" else "$clubName topluluğundan ayrıldınız"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(44.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isJoined) Color(0xFF10B981) else Color(0xFF0F172A),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = if (isJoined) Icons.Outlined.Check else Icons.Outlined.GroupAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isJoined) "Katıldın (Üyesin)" else "Katılma İsteği Gönder",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // 5. Sekmeler: Gönderiler / Galeri
        // -------------------------------------------------------------
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                listOf("GÖNDERİLER (${clubPosts.size})", "GALERİ").forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = index }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) primaryBlue else Color.Gray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isSelected) 2.5.dp else 1.dp)
                                .background(if (isSelected) primaryBlue else Color(0xFFE2E8F0))
                        )
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // 6. Önceki Paylaşımlar Listesi
        // -------------------------------------------------------------
        if (selectedTab == 0) {
            items(clubPosts, key = { it.id }) { post ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val feedId = if (post.id > 1000) "user_post_${post.id}" else "feed_post_${post.id}"
                            selectedPostForDetail = MockFeedPost(
                                id = feedId,
                                title = post.title,
                                description = post.description,
                                date = post.date,
                                imageUrl = post.imageUrl,
                                baseLikes = post.likes,
                                isClub = true,
                                club = club,
                                user = if (post.isAnonymous) null else UserProfileData(
                                    id = "author_${post.id}",
                                    name = post.authorName,
                                    username = post.authorUsername,
                                    department = "Öğrenci",
                                    bio = "",
                                    avatarUrl = post.authorAvatar,
                                    coverUrl = ""
                                ),
                                isAnonymous = post.isAnonymous,
                                anonymousName = post.anonymousName
                            )
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    if (post.imageUrl.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .background(Color(0xFFE8E8E8), RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            RemoteImage(url = post.imageUrl, contentDescription = post.title)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Topluluk Adı Üstte + Yazar / Anonim Nickname Altında
                    Column {
                        Text(
                            text = club.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F4C81)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        if (post.isAnonymous) {
                            Text(
                                text = "🕵️ ${post.anonymousName.ifBlank { "Anonim Kullanıcı" }} • ${post.date}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF475569)
                            )
                        } else {
                            Text(
                                text = "${post.authorName} • ${post.date}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF475569)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = post.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryBlue
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = post.description,
                        fontSize = 12.sp,
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = post.date,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            // Galeri görünümü (3'lü ızgara)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    clubPosts.chunked(3).forEach { rowPosts ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowPosts.forEach { p ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .background(Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                                        .clip(RoundedCornerShape(6.dp))
                                ) {
                                    RemoteImage(url = p.imageUrl, contentDescription = p.title)
                                }
                            }
                            repeat(3 - rowPosts.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

