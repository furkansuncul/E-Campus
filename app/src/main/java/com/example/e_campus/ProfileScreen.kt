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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.e_campus.ui.theme.ECampusTheme

@Composable
fun ProfilePageView(
    userName: String,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    onEditProfile: () -> Unit = {},
    onOpenMenu: () -> Unit = {},
    onClubClick: (MockClub) -> Unit = {},
    onUserClick: (UserProfileData) -> Unit = {},
    modifier: Modifier = Modifier,
    primaryBlue: Color = Color(0xFF0052CC)
) {
    val context = LocalContext.current
    val dataManager = remember { ProfileDataManager(context) }
    val interactionManager = remember { PostInteractionManager(context) }

    // Kalıcı Profil Durumları (SharedPreferences)
    var currentName by remember { mutableStateOf(dataManager.getUserName(if (userName.isNotBlank()) userName else "Furkan Suncul")) }
    var currentBio by remember { mutableStateOf(dataManager.getUserBio()) }
    var currentAvatarUrl by remember { mutableStateOf(dataManager.getAvatarUrl()) }
    var currentCoverUrl by remember { mutableStateOf(dataManager.getCoverUrl()) }
    var userPosts = remember { mutableStateListOf<MockPost>().apply { addAll(dataManager.getUserPosts().filter { !it.isAnonymous }) } }

    // Seçili Gönderi Detayı (Reddit tarzı PostDetailScreen açılması)
    var selectedPostForDetail by remember { mutableStateOf<MockFeedPost?>(null) }
    var interactionVersion by remember { mutableIntStateOf(0) }
    val joinedClubCount = remember(PostInteractionManager.globalInteractionVersion, interactionVersion) {
        dataManager.getJoinedClubIds().size
    }

    // Dialog durumları
    var showEditAvatarDialog by remember { mutableStateOf(false) }
    var showEditCoverDialog by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<MockPost?>(null) }
    var deletingPostId by remember { mutableStateOf<Int?>(null) }
    var postMenuExpandedId by remember { mutableStateOf<Int?>(null) }

    // Sayfa her odaklandığında profil bilgilerini ve gönderileri senkronize et
    LaunchedEffect(interactionVersion, PostInteractionManager.globalInteractionVersion) {
        currentName = dataManager.getUserName(if (userName.isNotBlank()) userName else "Furkan Suncul")
        currentBio = dataManager.getUserBio()
        currentAvatarUrl = dataManager.getAvatarUrl()
        currentCoverUrl = dataManager.getCoverUrl()
        val posts = dataManager.getUserPosts().filter { !it.isAnonymous }
        userPosts.clear()
        userPosts.addAll(posts)
    }

    // Fiziksel geri tuşu yönetimi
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
                val posts = dataManager.getUserPosts().filter { !it.isAnonymous }
                userPosts.clear()
                userPosts.addAll(posts)
            },
            onClubClick = onClubClick,
            onUserClick = onUserClick,
            primaryBlue = primaryBlue
        )
        return
    }

    val cardBg = Color(0xFFE8E8E8)
    val lightGreyBar = Color(0xFFE2E8F0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        // -------------------------------------------------------------
        // 1. Üst Bar (Sol Hamburger + Mavi Geri Tuşu + Sağ Araçlar)
        // -------------------------------------------------------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sol: Hamburger Menü + Mavi Daire Geri Tuşu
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
                        .clickable { onNavigateBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri Dön",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Sağ: Tek Ayarlar Çarkı İkonu
            IconButton(onClick = { onEditProfile() }) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Ayarlar",
                    tint = Color(0xFF0F4C81),
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // -------------------------------------------------------------
        // 2. Profil Kapak Alanı ve Dairesel Avatar (Fotoğraf Değiştirme Butonlarıyla)
        // -------------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(cardBg, RoundedCornerShape(14.dp))
        ) {
            // Kapak Görseli
            RemoteImage(
                url = currentCoverUrl,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
            )

            // Kapak Fotoğrafı Değiştir Butonu (Sağ Üstte)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .clickable { showEditCoverDialog = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = "Kapağı Değiştir",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Kapağı Değiştir",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }

            // Sol Alt Köşedeki Profil Avatarı + Avatar Değiştir Butonu
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, bottom = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .border(3.dp, Color.White, CircleShape)
                        .background(Color(0xFFCBD5E1), CircleShape)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    RemoteImage(
                        url = currentAvatarUrl,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Avatarın üzerindeki küçük kamera rozeti
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(24.dp)
                        .background(primaryBlue, CircleShape)
                        .border(1.5.dp, Color.White, CircleShape)
                        .clip(CircleShape)
                        .clickable { showEditAvatarDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = "Avatarı Değiştir",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Kullanıcı Adı / İsim
        Text(
            text = currentName,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = primaryBlue
        )
        Text(
            text = dataManager.getUserHandle(),
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Bio
        Text(
            text = currentBio,
            fontSize = 12.sp,
            color = Color(0xFF475569),
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // -------------------------------------------------------------
        // 3. İstatistik Kutusu: Gönderi ve Üye Olunan Topluluklar
        // -------------------------------------------------------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Gönderi Sayısı (Dinamik)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${userPosts.size}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Text(text = "Gönderi", fontSize = 11.sp, color = Color.Gray)
            }

            // Üye Olunan Topluluk Sayısı
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$joinedClubCount",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Text(text = "Topluluklar", fontSize = 11.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // -------------------------------------------------------------
        // 4. Topluluklarda Paylaşılan Gönderiler
        // -------------------------------------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TOPLULUK PAYLAŞIMLARI (${userPosts.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B),
                letterSpacing = 0.5.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (userPosts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Henüz bir topluluk paylaşımın bulunmuyor.", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            userPosts.forEach { post ->
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Üst Bar: Topluluk Avatarı + Topluluk İsmi + Kullanıcı & Tarih | Sağda Üç Çizgi Menüsü (Düzenle, Sil)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onClubClick(post.club) }
                                .padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFB668E8)),
                                contentAlignment = Alignment.Center
                            ) {
                                RemoteImage(url = post.club.imageUrl, contentDescription = post.club.name)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = post.club.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F4C81)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "@${post.club.tag.removePrefix("#")}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                                Text(
                                    text = "$currentName • ${post.date}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        // Üç Çizgi Menü Butonu (Düzenle, Sil)
                        Box {
                            IconButton(
                                onClick = { postMenuExpandedId = post.id },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Menu,
                                    contentDescription = "Seçenekler",
                                    tint = Color(0xFF475569),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = postMenuExpandedId == post.id,
                                onDismissRequest = { postMenuExpandedId = null }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Düzenle", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = null,
                                            tint = primaryBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        postMenuExpandedId = null
                                        editingPost = post
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Sil", color = Color(0xFFEF4444), fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = null,
                                            tint = Color(0xFFEF4444),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        postMenuExpandedId = null
                                        deletingPostId = post.id
                                    }
                                )
                            }
                        }
                    }

                    val feedPostId = "user_post_${post.id}"
                    val feedPost = MockFeedPost(
                        id = feedPostId,
                        title = post.title,
                        description = post.description,
                        date = post.date,
                        imageUrl = post.imageUrl,
                        baseLikes = post.likes,
                        isClub = true,
                        club = post.club,
                        user = UserProfileData(
                            id = "current_user",
                            name = currentName,
                            username = dataManager.getUserHandle(),
                            department = "Bilgisayar Mühendisliği 3. sınıf",
                            bio = currentBio,
                            avatarUrl = currentAvatarUrl,
                            coverUrl = currentCoverUrl
                        ),
                        privacy = post.privacy,
                        excludedUserNames = post.excludedUserNames,
                        timestamp = post.timestamp
                    )

                    val voteStatus = interactionManager.getPostVote(feedPostId)
                    val score = interactionManager.getPostScore(feedPostId, post.likes)
                    val commentCount = interactionManager.getCommentCount(feedPostId)

                    val isTextOnly = post.imageUrl.isBlank()
                    val isVideo = !isTextOnly && (post.imageUrl.contains("vid", ignoreCase = true) || post.imageUrl.contains("video", ignoreCase = true))
                    val hasDistinctTitleAndDesc = post.title.isNotBlank() &&
                        post.description.isNotBlank() &&
                        !post.title.trim().equals(post.description.trim(), ignoreCase = true)

                    if (isTextOnly) {
                        // -------------------------------------------------------------
                        // SADECE YAZI POSTU (Reddit / Tweet Tarzı Özel Metin Kartı)
                        // -------------------------------------------------------------
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                .clickable { selectedPostForDetail = feedPost }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            if (hasDistinctTitleAndDesc) {
                                Text(
                                    text = post.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B),
                                    lineHeight = 20.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = post.description,
                                    fontSize = 13.sp,
                                    color = Color(0xFF475569),
                                    lineHeight = 19.sp
                                )
                            } else {
                                val contentText = if (post.description.isNotBlank()) post.description else post.title
                                Text(
                                    text = contentText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF1E293B),
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    } else {
                        // -------------------------------------------------------------
                        // GÖRSEL VEYA VİDEO İÇEREN POST
                        // -------------------------------------------------------------
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(cardBg)
                                .clickable { selectedPostForDetail = feedPost },
                            contentAlignment = Alignment.Center
                        ) {
                            RemoteImage(
                                url = post.imageUrl,
                                contentDescription = post.title,
                                contentScale = ContentScale.Crop
                            )

                            if (isVideo) {
                                // Video Oynat İkonu
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(Color.White.copy(alpha = 0.9f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "Videoyu Oynat",
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }

                                // Sağ Alt: Video Rozeti
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp)
                                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.Videocam,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Video",
                                            fontSize = 10.sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (hasDistinctTitleAndDesc) {
                            Text(
                                text = post.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B),
                                modifier = Modifier.clickable { selectedPostForDetail = feedPost }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = post.description,
                                fontSize = 12.sp,
                                color = Color(0xFF475569),
                                lineHeight = 16.sp,
                                modifier = Modifier.clickable { selectedPostForDetail = feedPost }
                            )
                        } else {
                            val contentText = if (post.description.isNotBlank()) post.description else post.title
                            Text(
                                text = contentText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E293B),
                                modifier = Modifier.clickable { selectedPostForDetail = feedPost }
                            )
                        }
                    }

                    // -------------------------------------------------------------
                    // Alt Kısım: Etkileşimli Beğen, Yorum Yap ve Paylaş Butonları
                    // (Ana Sayfa ile Birebir Aynı ve Senkronize)
                    // -------------------------------------------------------------
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // 1. Reddit Tarzı Upvote / Downvote Butonları (Kalıcı ve Ortak Merkezli)
                        RedditVoteButtons(
                            score = score,
                            voteStatus = voteStatus,
                            onUpvote = {
                                val newVote = interactionManager.setUpvotePost(feedPostId)
                                interactionVersion++
                                val msg = if (newVote == 1) "Upvoteladın 🔺" else "Oyun geri alındı"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            onDownvote = {
                                val newVote = interactionManager.setDownvotePost(feedPostId)
                                interactionVersion++
                                val msg = if (newVote == -1) "Downvoteladın 🔻" else "Oyun geri alındı"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        )

                        // 2. Yorum Yap Butonu (Reddit tarzı gönderi detayını ve tüm yorumları açar)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { selectedPostForDetail = feedPost }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "Yorum Yap",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (commentCount > 0) "$commentCount Yorum" else "Yorum Yap",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF334155)
                            )
                        }

                        // 3. Paylaş Butonu
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    Toast.makeText(context, "Gönderi bağlantısı kopyalandı", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Paylaş",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Paylaş",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // =====================================================================
    // DİALOG 1: Kapak Fotoğrafı Değiştirme Dialogu (Kalıcı)
    // =====================================================================
    if (showEditCoverDialog) {
        val sampleCovers = listOf(
            "https://picsum.photos/seed/profil-kapak/600/400",
            "https://picsum.photos/seed/cover-campus/600/400",
            "https://picsum.photos/seed/cover-nature/600/400",
            "https://picsum.photos/seed/cover-library/600/400",
            "https://picsum.photos/seed/cover-architecture/600/400"
        )
        var customCoverUrl by remember { mutableStateOf(currentCoverUrl) }

        AlertDialog(
            onDismissRequest = { showEditCoverDialog = false },
            title = { Text("Kapak Fotoğrafını Değiştir", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    Text("Hazır kampüs şablonlarından seçin:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sampleCovers) { url ->
                            Box(
                                modifier = Modifier
                                    .size(70.dp, 45.dp)
                                    .border(
                                        if (customCoverUrl == url) 2.dp else 1.dp,
                                        if (customCoverUrl == url) primaryBlue else Color.LightGray,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { customCoverUrl = url }
                            ) {
                                RemoteImage(url = url)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Veya özel görsel URL'si girin:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BasicTextField(
                            value = customCoverUrl,
                            onValueChange = { customCoverUrl = it },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 12.sp, color = Color(0xFF1E293B)),
                            cursorBrush = SolidColor(primaryBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        currentCoverUrl = customCoverUrl
                        dataManager.updateProfile(coverUrl = customCoverUrl)
                        showEditCoverDialog = false
                        Toast.makeText(context, "Kapak fotoğrafı güncellendi", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditCoverDialog = false }) {
                    Text("İptal", color = Color.Gray)
                }
            }
        )
    }

    // =====================================================================
    // DİALOG 2: Profil Fotoğrafı (Avatar) Değiştirme Dialogu (Kalıcı)
    // =====================================================================
    if (showEditAvatarDialog) {
        val sampleAvatars = (1..6).map { "https://i.pravatar.cc/150?img=${it * 8 + 3}" }
        var selectedAvatarUrl by remember { mutableStateOf(currentAvatarUrl) }

        AlertDialog(
            onDismissRequest = { showEditAvatarDialog = false },
            title = { Text("Profil Fotoğrafını Değiştir", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    Text("Öğrenci avatarlarından birini seçin:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(sampleAvatars) { url ->
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .border(
                                        if (selectedAvatarUrl == url) 2.5.dp else 1.dp,
                                        if (selectedAvatarUrl == url) primaryBlue else Color.LightGray,
                                        CircleShape
                                    )
                                    .clip(CircleShape)
                                    .clickable { selectedAvatarUrl = url }
                            ) {
                                RemoteImage(url = url)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Veya özel avatar URL'si girin:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BasicTextField(
                            value = selectedAvatarUrl,
                            onValueChange = { selectedAvatarUrl = it },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 12.sp, color = Color(0xFF1E293B)),
                            cursorBrush = SolidColor(primaryBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        currentAvatarUrl = selectedAvatarUrl
                        dataManager.updateProfile(avatarUrl = selectedAvatarUrl)
                        showEditAvatarDialog = false
                        Toast.makeText(context, "Profil fotoğrafı güncellendi", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditAvatarDialog = false }) {
                    Text("İptal", color = Color.Gray)
                }
            }
        )
    }

    // =====================================================================
    // DİALOG 3: Gönderi Düzenleme Dialogu (Kalıcı)
    // =====================================================================
    editingPost?.let { post ->
        var editTitle by remember(post.id) { mutableStateOf(post.title) }
        var editDescription by remember(post.id) { mutableStateOf(post.description) }
        var editImageUrl by remember(post.id) { mutableStateOf(post.imageUrl) }

        val sampleImages = listOf(
            "https://picsum.photos/seed/post-edit1/600/400",
            "https://picsum.photos/seed/post-edit2/600/400",
            "https://picsum.photos/seed/post-edit3/600/400",
            "https://picsum.photos/seed/post-edit4/600/400"
        )

        AlertDialog(
            onDismissRequest = { editingPost = null },
            title = { Text("Gönderiyi Düzenle", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Başlık", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    ) {
                        BasicTextField(
                            value = editTitle,
                            onValueChange = { editTitle = it },
                            textStyle = TextStyle(fontSize = 13.sp, color = Color(0xFF1E293B), fontWeight = FontWeight.SemiBold),
                            cursorBrush = SolidColor(primaryBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Açıklama", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    ) {
                        BasicTextField(
                            value = editDescription,
                            onValueChange = { editDescription = it },
                            textStyle = TextStyle(fontSize = 12.sp, color = Color(0xFF1E293B)),
                            cursorBrush = SolidColor(primaryBlue),
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Fotoğraf / Görsel", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        if (editImageUrl.isNotBlank()) {
                            Text(
                                text = "Fotoğrafı Kaldır",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFEF4444),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { editImageUrl = "" }
                                    .padding(4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sampleImages) { url ->
                            Box(
                                modifier = Modifier
                                    .size(60.dp, 40.dp)
                                    .border(
                                        if (editImageUrl == url) 2.dp else 1.dp,
                                        if (editImageUrl == url) primaryBlue else Color.LightGray,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { editImageUrl = url }
                            ) {
                                RemoteImage(url = url)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = post.copy(
                            title = editTitle.trim(),
                            description = editDescription.trim(),
                            imageUrl = editImageUrl
                        )
                        dataManager.updatePost(updated)
                        val idx = userPosts.indexOfFirst { it.id == post.id }
                        if (idx != -1) {
                            userPosts[idx] = updated
                        }
                        editingPost = null
                        Toast.makeText(context, "Gönderi güncellendi", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    Text("Güncelle")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPost = null }) {
                    Text("İptal", color = Color.Gray)
                }
            }
        )
    }

    // =====================================================================
    // DİALOG 4: Gönderi Silme Onay Dialogu (Kalıcı)
    // =====================================================================
    deletingPostId?.let { postId ->
        AlertDialog(
            onDismissRequest = { deletingPostId = null },
            title = { Text("Gönderiyi Sil", fontWeight = FontWeight.Bold, color = Color(0xFFEF4444)) },
            text = { Text("Bu gönderiyi kalıcı olarak silmek istediğinizden emin misiniz?") },
            confirmButton = {
                Button(
                    onClick = {
                        dataManager.deletePost(postId)
                        userPosts.removeAll { it.id == postId }
                        deletingPostId = null
                        Toast.makeText(context, "Gönderi silindi", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Sil", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPostId = null }) {
                    Text("Vazgeç", color = Color.Gray)
                }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfilePageViewPreview() {
    ECampusTheme {
        ProfilePageView(
            userName = "Furkan",
            onNavigateBack = {},
            onLogout = {}
        )
    }
}
