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
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Share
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun UserProfileScreen(
    user: UserProfileData,
    onNavigateBack: () -> Unit,
    onClubClick: (MockClub) -> Unit = {},
    onUserClick: (UserProfileData) -> Unit = {},
    primaryBlue: Color = Color(0xFF0052CC)
) {
    var selectedPostForDetail by remember { mutableStateOf<MockFeedPost?>(null) }
    var interactionVersion by remember { mutableIntStateOf(0) }

    BackHandler {
        if (selectedPostForDetail != null) {
            selectedPostForDetail = null
            interactionVersion++
        } else {
            onNavigateBack()
        }
    }

    if (selectedPostForDetail != null) {
        PostDetailScreen(
            post = selectedPostForDetail!!,
            onNavigateBack = {
                selectedPostForDetail = null
                interactionVersion++
            },
            onClubClick = onClubClick,
            onUserClick = onUserClick,
            primaryBlue = primaryBlue
        )
        return
    }

    val context = LocalContext.current
    val userManager = remember { UserManager(context) }
    val profileManager = remember { ProfileDataManager(context) }
    val interactionManager = remember { PostInteractionManager(context) }
    val currentUserName = remember { profileManager.getUserName() }
    val isMyProfile = user.id == "current_user" || user.name.equals(currentUserName, ignoreCase = true)

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Gönderiler, 1: Hakkında

    val rawPosts = remember(user.id, user.email, isMyProfile, PostInteractionManager.globalInteractionVersion) {
        if (isMyProfile) {
            profileManager.getUserPosts()
        } else if (user.isRegisteredUser && user.email.isNotBlank()) {
            profileManager.getPostsForAccount(user.email).ifEmpty {
                userManager.getUserPosts(user)
            }
        } else {
            userManager.getUserPosts(user)
        }
    }

    val posts = remember(rawPosts) {
        rawPosts.filter { !it.isAnonymous }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // -------------------------------------------------------------
        // 1. Üst Bar: Geri Tuşu + Kullanıcı Başlığı + Paylaş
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

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = user.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = user.username,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                IconButton(
                    onClick = {
                        Toast.makeText(context, "${user.name} profili paylaşıldı", Toast.LENGTH_SHORT).show()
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

        // -------------------------------------------------------------
        // 2. Kapak Fotoğrafı + Büyük Profil Avatarı
        // -------------------------------------------------------------
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                // Kapak Görseli
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(Color(0xFFE2E8F0))
                ) {
                    RemoteImage(
                        url = user.coverUrl,
                        contentScale = ContentScale.Crop,
                        contentDescription = "Kapak"
                    )
                }

                // Avatar (Kapağın sol altından dışarı taşan daire)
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
                        url = user.avatarUrl,
                        contentDescription = user.name
                    )
                }
            }
        }

        // -------------------------------------------------------------
        // 3. Kullanıcı Bilgileri: İsim, Handle, Bölüm & Bio
        // -------------------------------------------------------------
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = user.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = user.username,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryBlue
                        )
                    }

                    if (user.isRegisteredUser) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFECFDF5), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFF10B981).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Yeni Üye 🎓",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF047857)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bölüm / Fakülte Etiketi
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = null,
                        tint = primaryBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = user.department,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF334155)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Biyografi
                Text(
                    text = user.bio,
                    fontSize = 13.sp,
                    color = Color(0xFF475569),
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ---------------------------------------------------------
                // 4. İstatistik Kutusu: Gönderi ve Topluluk Sayısı
                // ---------------------------------------------------------
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${posts.size}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(text = "Gönderi", fontSize = 11.sp, color = Color.Gray)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${posts.map { it.club.id }.distinct().size}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(text = "Topluluklar", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                // ---------------------------------------------------------
                // 5. Aksiyon Butonu (Mesaj Gönder — kullanıcı takibi yok)
                // ---------------------------------------------------------
                if (!isMyProfile) {
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = {
                            Toast.makeText(context, "${user.name} kullanıcısına mesaj gönderiliyor...", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = primaryBlue
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mesaj Gönder",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // 6. Sekmeler: Gönderiler / Hakkında
        // -------------------------------------------------------------
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val tabs = listOf("Gönderiler (${posts.size})", "Hakkında")
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = index }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = title,
                            fontSize = 13.sp,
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
            Spacer(modifier = Modifier.height(12.dp))
        }

        // -------------------------------------------------------------
        // 7. Gönderiler veya Hakkında İçeriği
        // -------------------------------------------------------------
        if (selectedTab == 0) {
            if (posts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "📷", fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Henüz bir gönderi paylaşmadı",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B),
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${user.name} kullanıcısının paylaşımları burada görünecektir.",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(posts, key = { it.id }) { post ->
                    val feedPostId = "user_post_${post.id}"
                    val voteStatus = interactionManager.getPostVote(feedPostId)
                    val score = interactionManager.getPostScore(feedPostId, post.likes)
                    val commentCount = interactionManager.getCommentCount(feedPostId)

                    val feedPost = MockFeedPost(
                        id = feedPostId,
                        title = post.title,
                        description = post.description,
                        date = post.date,
                        imageUrl = post.imageUrl,
                        baseLikes = post.likes,
                        isClub = true,
                        club = post.club,
                        user = user
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .clickable {
                                selectedPostForDetail = feedPost
                            }
                            .padding(14.dp)
                    ) {
                        // Üst satır: Paylaşılan Topluluk Avatarı + Topluluk İsmi (Üstte) + Kullanıcı & Tarih (Altında)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onClubClick(post.club) }
                                    .padding(vertical = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFCBD5E1))
                                ) {
                                    RemoteImage(url = post.club.imageUrl, contentDescription = post.club.name)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = post.club.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F4C81)
                                    )
                                    Text(
                                        text = "${user.name} • ${post.date}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(primaryBlue.copy(alpha = 0.1f))
                                    .clickable { onClubClick(post.club) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = post.club.tag,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryBlue
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val hasDistinctTitleAndDesc = post.title.isNotBlank() &&
                            post.description.isNotBlank() &&
                            !post.title.trim().equals(post.description.trim(), ignoreCase = true)

                        if (hasDistinctTitleAndDesc) {
                            Text(
                                text = post.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = post.description,
                                fontSize = 12.sp,
                                color = Color(0xFF475569),
                                lineHeight = 17.sp
                            )
                        } else {
                            val contentText = if (post.description.isNotBlank()) post.description else post.title
                            Text(
                                text = contentText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A)
                            )
                        }

                        // Görsel
                        if (post.imageUrl.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE2E8F0))
                            ) {
                                RemoteImage(url = post.imageUrl, contentDescription = post.title)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Beğeni ve Yorum Satırı
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            RedditVoteButtons(
                                score = score,
                                voteStatus = voteStatus,
                                onUpvote = {
                                    interactionManager.setUpvotePost(feedPostId)
                                    interactionVersion++
                                },
                                onDownvote = {
                                    interactionManager.setDownvotePost(feedPostId)
                                    interactionVersion++
                                }
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        selectedPostForDetail = feedPost
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = "Yorum",
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (commentCount > 0) "$commentCount Yorum" else "Yorum Yap",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // =========================================================
            // SEKME 1: HAKKINDA
            // =========================================================
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Bölüm & Üniversite Bilgisi
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(primaryBlue.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.School, contentDescription = null, tint = primaryBlue, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Üniversite & Bölüm", fontSize = 11.sp, color = Color.Gray)
                            Text(user.department, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        }
                    }

                    // E-Posta Bilgisi
                    if (user.email.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(primaryBlue.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Email, contentDescription = null, tint = primaryBlue, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Öğrenci E-Postası", fontSize = 11.sp, color = Color.Gray)
                                Text(user.email, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                            }
                        }
                    }

                    // İlgi Alanı / Topluluklar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(primaryBlue.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Groups, contentDescription = null, tint = primaryBlue, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Üye Olduğu Topluluklar", fontSize = 11.sp, color = Color.Gray)
                            Text("Fotoğrafçılık, Yazılım Topluluğu, Doğa Sporları", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

