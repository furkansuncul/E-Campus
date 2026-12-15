package com.example.e_campus

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.SentimentSatisfiedAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun PostDetailScreen(
    post: MockFeedPost,
    onNavigateBack: () -> Unit,
    targetCommentId: String? = null,
    onClubClick: (MockClub) -> Unit = {},
    onUserClick: (UserProfileData) -> Unit = {},
    primaryBlue: Color = Color(0xFF0052CC)
) {
    var isCommentComposerExpanded by remember { mutableStateOf(false) }
    val commentFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val context = LocalContext.current
    val interactionManager = remember { PostInteractionManager(context) }
    val profileManager = remember { ProfileDataManager(context) }
    val currentUserName = remember { profileManager.getUserName() }
    val currentUserHandle = remember { profileManager.getUserHandle() }
    val currentUserAvatar = remember { profileManager.getAvatarUrl() }

    val navNavy = Color(0xFF0F4C81)
    val greyBoxBg = Color(0xFFDCDCDC)
    val mutedIconColor = Color(0xFF7A7A7A)

    val voteStatus = interactionManager.getPostVote(post.id)
    val score = interactionManager.getPostScore(post.id, post.baseLikes)
    val isSaved = interactionManager.isPostSaved(post.id)
    var postMenuExpanded by remember { mutableStateOf(false) }

    val comments = remember(post.id) {
        mutableStateListOf<PostComment>().apply {
            addAll(interactionManager.getComments(post.id))
        }
    }
    var replyingToComment by remember { mutableStateOf<PostComment?>(null) }
    val expandedRepliesMap = remember { mutableStateMapOf<String, Boolean>() }

    var commentInput by remember { mutableStateOf("") }
    var activeCommentPanel by remember { mutableStateOf<String?>(null) }
    val commentMedia = remember { mutableStateListOf<AttachedMediaItem>() }
    val commentFiles = remember { mutableStateListOf<AttachedFileItem>() }
    var isAnonymousComment by remember { mutableStateOf(false) }
    var anonymousCommentNick by remember { mutableStateOf("Anonim Kullanıcı") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    BackHandler {
        if (isCommentComposerExpanded) {
            isCommentComposerExpanded = false
            activeCommentPanel = null
            replyingToComment = null
            keyboardController?.hide()
            focusManager.clearFocus()
        } else {
            onNavigateBack()
        }
    }

    LaunchedEffect(isCommentComposerExpanded) {
        if (isCommentComposerExpanded) {
            kotlinx.coroutines.delay(80)
            commentFocusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    // Bildirimden bir yoruma tıklandığında ilgili yoruma yumuşak kaydır ve vurgula
    LaunchedEffect(targetCommentId, comments.size) {
        if (!targetCommentId.isNullOrBlank()) {
            val targetIndex = comments.indexOfFirst { it.id == targetCommentId || it.replies.any { r -> r.id == targetCommentId } }
            if (targetIndex != -1) {
                val parent = comments[targetIndex]
                if (parent.replies.any { it.id == targetCommentId }) {
                    expandedRepliesMap[parent.id] = true
                }
                kotlinx.coroutines.delay(200)
                // 0: Post Card, 1: Yorumlar Başlığı, 2+: Yorumlar
                listState.animateScrollToItem(targetIndex + 2)
            }
        }
    }

    val isAnonPost = post.isAnonymous
    val anonDisplayName = post.anonymousName.ifBlank { "Anonim Kullanıcı" }
    val authorName = if (isAnonPost) {
        anonDisplayName
    } else if (post.club != null && post.user == null) {
        post.club.name
    } else {
        post.user?.name ?: post.club?.name ?: "Öğrenci"
    }
    val authorAvatar = if (post.club != null) {
        post.club.imageUrl
    } else if (isAnonPost) {
        ""
    } else {
        UserProfileResolver.getAvatarUrl(
            context = context,
            name = authorName,
            username = post.user?.username ?: "",
            isCurrentUser = post.user?.id == "current_user" || authorName.equals(currentUserName, ignoreCase = true),
            fallback = post.user?.avatarUrl ?: ""
        )
    }
    val authorSubtitle = if (isAnonPost) {
        if (post.club != null) "${post.club.tag} • Anonim Gönderi" else "Anonim Gönderi"
    } else if (post.isClub) {
        post.club?.tag ?: "#Topluluk"
    } else {
        post.user?.department ?: "Yeditepe Üniversitesi"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        // -------------------------------------------------------------
        // 1. Üst Bar: Geri Butonu + Gönderi Başlığı + Paylaş
        // -------------------------------------------------------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFF1E293B)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Gönderi",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = post.club?.name ?: authorName,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Row {
                IconButton(onClick = {
                    Toast.makeText(context, "Gönderi bağlantısı kopyalandı", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Paylaş",
                        tint = Color(0xFF1E293B),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = {
                    val nowSaved = interactionManager.toggleSavePost(post.id)
                    val msg = if (nowSaved) "Kütüphanene kaydedildi" else "Kaydedilenlerden çıkarıldı"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Kaydet",
                        tint = if (isSaved) primaryBlue else Color(0xFF1E293B),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

        // -------------------------------------------------------------
        // 2. Reddit Tarzı Post İçeriği ve Yorum Akışı
        // -------------------------------------------------------------
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Post Ana Kartı
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    // Yazar / Topluluk Başlığı (Üstte Topluluk Adı + Altında Yazar veya Anonim Nickname) + Üç Nokta Menüsü
                    val displayHandle = if (isAnonPost) {
                        anonDisplayName
                    } else if (post.club != null) {
                        post.club.name
                    } else {
                        post.user?.username?.ifBlank { "@${authorName.lowercase().replace(" ", "")}" } ?: "@ogrenci"
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (post.club != null) Color(0xFFB668E8) else if (isAnonPost) Color(0xFF334155) else Color(0xFFB668E8))
                                    .clickable {
                                        if (post.club != null) {
                                            onClubClick(post.club)
                                        } else if (isAnonPost) {
                                            Toast.makeText(context, "Anonim gönderi: Kullanıcı profili gizlidir", Toast.LENGTH_SHORT).show()
                                        } else if (post.user != null) {
                                            onUserClick(post.user)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (post.club != null || !isAnonPost) {
                                    RemoteImage(url = authorAvatar, contentDescription = post.club?.name ?: authorName)
                                } else {
                                    Text("🕵️", fontSize = 16.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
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
                                            color = navNavy
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = "Topluluk Detayı",
                                            tint = mutedIconColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = displayHandle,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = navNavy
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = "Detay",
                                            tint = mutedIconColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }

                                if (isAnonPost) {
                                    Text(
                                        text = "🕵️ $anonDisplayName",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF64748B),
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
                                        modifier = Modifier.clickable { onUserClick(post.user) }
                                    )
                                }
                            }
                        }

                        // Sağ: Üç Nokta Menüsü (Copy the Link, Report, Not Interested)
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
                                        Toast.makeText(context, "Benzer gönderiler gizlendi", Toast.LENGTH_SHORT).show()
                                        onNavigateBack()
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (post.imageUrl.isBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(primaryBlue.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                .border(1.dp, primaryBlue.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Forum,
                                contentDescription = null,
                                tint = primaryBlue,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (post.isClub) "Topluluk Duyurusu / Forum" else "Soru & Tartışma",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Başlık (Reddit tarzı belirgin başlık)
                    Text(
                        text = post.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Açıklama / İçerik
                    Text(
                        text = post.description,
                        fontSize = 14.sp,
                        color = Color(0xFF334155),
                        lineHeight = 20.sp
                    )

                    // Görsel (Sadece görsel varsa gösterilir, metin gönderisinde boş kutu çıkmaz)
                    if (post.imageUrl.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 11f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE2E8F0))
                        ) {
                            RemoteImage(url = post.imageUrl, contentDescription = post.title)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // -----------------------------------------------------
                    // Etkileşim Butonları: Sol (⬆ 1 ⬇  💬 6) | Sağ (🔖 Kaydet  ⬆ Paylaş)
                    // -----------------------------------------------------
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.ArrowUpward,
                                    contentDescription = "Upvote",
                                    tint = if (voteStatus == 1) navNavy else mutedIconColor,
                                    modifier = Modifier
                                        .size(21.dp)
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
                                        .size(21.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            val newVote = interactionManager.setDownvotePost(post.id)
                                            val msg = if (newVote == -1) "Downvoteladın 🔻" else "Oyun geri alındı"
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = "Yorumlar",
                                    tint = mutedIconColor,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${comments.size}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = mutedIconColor
                                )
                            }
                        }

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

            // Yorumlar Başlığı (Reddit Tarzı)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "YORUMLAR (${comments.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Sırala: En İyiler ▼",
                            fontSize = 11.sp,
                            color = primaryBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Yorumlar Listesi
            if (comments.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Henüz bir yorum yok. İlk yorumu sen yap!",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(comments, key = { it.id }) { comment ->
                    val commentVote = interactionManager.getCommentVote(comment.id)
                    val commentScore = interactionManager.getCommentScore(comment.id, comment.likes)

                    // Ana Yorum + Doğrudan Avatar Altından Başlayan Dikey Çizgi ve Yanıtlar Grubu
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                            .height(IntrinsicSize.Min)
                    ) {
                        // Sol Sütun: Ana Yorum Avatarı + Avatarın tam altından yanıtların sonuna kadar kesintisiz uzanan çizgi
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(34.dp)
                                .fillMaxHeight()
                        ) {
                            val commentAvatar = UserProfileResolver.getAvatarUrl(
                                context = context,
                                name = comment.authorName,
                                username = comment.authorUsername,
                                isCurrentUser = comment.isUserComment,
                                fallback = comment.authorAvatar
                            )

                            // Ana Yorum Avatarı
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (comment.isAnonymous) Color(0xFF334155) else Color(0xFFCBD5E1))
                                    .clickable {
                                        if (comment.isAnonymous) {
                                            Toast.makeText(context, "Anonim yorumcu profili gizlidir", Toast.LENGTH_SHORT).show()
                                        } else {
                                            val matchedProfile = UserProfileResolver.getUserProfile(
                                                context = context,
                                                name = comment.authorName,
                                                username = comment.authorUsername,
                                                isCurrentUser = comment.isUserComment
                                            )
                                            if (matchedProfile != null) onUserClick(matchedProfile)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (comment.isAnonymous) {
                                    Text("🕵️", fontSize = 15.sp)
                                } else {
                                    RemoteImage(url = commentAvatar, contentDescription = comment.authorName)
                                }
                            }

                            // Eğer yanıt varsa, avatarın HEMEN ALTINDAN başlayıp tüm yanıtların sonuna kadar uzanan dikey çizgi
                            if (comment.replies.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .weight(1f)
                                        .background(Color(0xFFCBD5E1), RoundedCornerShape(1.dp))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Sağ Sütun: Ana Yorum Kutusu + Altında Yanıtlar
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            // 1. Ana Yorum Kutusu
                            val isHighlightedComment = comment.id == targetCommentId
                            val commentBg = if (isHighlightedComment) Color(0xFFEFF6FF) else Color(0xFFF8FAFC)
                            val commentBorder = if (isHighlightedComment) {
                                Modifier.border(1.5.dp, primaryBlue, RoundedCornerShape(12.dp))
                            } else {
                                Modifier.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(commentBg, RoundedCornerShape(12.dp))
                                    .then(commentBorder)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = comment.authorName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E293B),
                                            modifier = Modifier.clickable {
                                                if (comment.isAnonymous) {
                                                    Toast.makeText(context, "Anonim yorumcu profili gizlidir", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    val matchedProfile = UserProfileResolver.getUserProfile(
                                                        context = context,
                                                        name = comment.authorName,
                                                        username = comment.authorUsername,
                                                        isCurrentUser = comment.isUserComment
                                                    )
                                                    if (matchedProfile != null) onUserClick(matchedProfile)
                                                }
                                            }
                                        )
                                        if (comment.isAnonymous) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF334155), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text("Anonim", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        } else if (comment.isUserComment) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(primaryBlue.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text("Sen", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = primaryBlue)
                                            }
                                        }
                                    }
                                    Text(
                                        text = comment.timeAgo,
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = comment.text,
                                    fontSize = 13.sp,
                                    color = Color(0xFF334155),
                                    lineHeight = 18.sp
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Yorum aksiyonları (Reddit Tarzı Upvote/Downvote & Yanıtla)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    RedditVoteButtons(
                                        score = commentScore,
                                        voteStatus = commentVote,
                                        onUpvote = { interactionManager.setUpvoteComment(comment.id) },
                                        onDownvote = { interactionManager.setDownvoteComment(comment.id) },
                                        isSmall = true
                                    )

                                    Text(
                                        text = "Yanıtla",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = primaryBlue,
                                        modifier = Modifier.clickable {
                                            replyingToComment = comment
                                            isCommentComposerExpanded = true
                                        }
                                    )
                                }
                            }

                            // 2. Alt Yanıtlar (Reddit / Instagram Tarzı Özel İç Alan)
                            if (comment.replies.isNotEmpty()) {
                                val isExpanded = expandedRepliesMap[comment.id] ?: false
                                val visibleReplies = if (isExpanded || comment.replies.size == 1) {
                                    comment.replies
                                } else {
                                    listOf(comment.replies.first())
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    visibleReplies.forEach { reply ->
                                        val replyVote = interactionManager.getCommentVote(reply.id)
                                        val replyScore = interactionManager.getCommentScore(reply.id, reply.likes)

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            val replyAvatar = UserProfileResolver.getAvatarUrl(
                                                context = context,
                                                name = reply.authorName,
                                                username = reply.authorUsername,
                                                isCurrentUser = reply.isUserComment,
                                                fallback = reply.authorAvatar
                                            )

                                            // Yanıt avatarı
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(if (reply.isAnonymous) Color(0xFF334155) else Color(0xFFCBD5E1))
                                                    .clickable {
                                                        if (reply.isAnonymous) {
                                                            Toast.makeText(context, "Anonim yorumcu profili gizlidir", Toast.LENGTH_SHORT).show()
                                                        } else {
                                                            val matchedProfile = UserProfileResolver.getUserProfile(
                                                                context = context,
                                                                name = reply.authorName,
                                                                username = reply.authorUsername,
                                                                isCurrentUser = reply.isUserComment
                                                            )
                                                            if (matchedProfile != null) onUserClick(matchedProfile)
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (reply.isAnonymous) {
                                                    Text("🕵️", fontSize = 13.sp)
                                                } else {
                                                    RemoteImage(url = replyAvatar, contentDescription = reply.authorName)
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(8.dp))

                                            val isHighlightedReply = reply.id == targetCommentId
                                            val replyBg = if (isHighlightedReply) Color(0xFFEFF6FF) else Color(0xFFF1F5F9)
                                            val replyBorder = if (isHighlightedReply) {
                                                Modifier.border(1.5.dp, primaryBlue, RoundedCornerShape(10.dp))
                                            } else {
                                                Modifier
                                            }

                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .background(replyBg, RoundedCornerShape(10.dp))
                                                    .then(replyBorder)
                                                    .padding(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = reply.authorName,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF1E293B),
                                                            modifier = Modifier.clickable {
                                                                if (reply.isAnonymous) {
                                                                    Toast.makeText(context, "Anonim yorumcu profili gizlidir", Toast.LENGTH_SHORT).show()
                                                                } else {
                                                                    val matchedProfile = UserProfileResolver.getUserProfile(
                                                                        context = context,
                                                                        name = reply.authorName,
                                                                        username = reply.authorUsername,
                                                                        isCurrentUser = reply.isUserComment
                                                                    )
                                                                    if (matchedProfile != null) onUserClick(matchedProfile)
                                                                }
                                                            }
                                                        )
                                                        if (reply.isAnonymous) {
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(Color(0xFF334155), RoundedCornerShape(4.dp))
                                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                                            ) {
                                                                Text("Anonim", fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                            }
                                                        } else if (reply.isUserComment) {
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(primaryBlue.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                                                ) {
                                                                    Text("Sen", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = primaryBlue)
                                                                }
                                                        }
                                                    }
                                                    Text(
                                                        text = reply.timeAgo,
                                                        fontSize = 9.sp,
                                                        color = Color.Gray
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(3.dp))

                                                Text(
                                                    text = reply.text,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF334155),
                                                    lineHeight = 16.sp
                                                )

                                                Spacer(modifier = Modifier.height(6.dp))

                                                // Yanıt Aksiyonları (Reddit Tarzı Upvote/Downvote & Yanıtla)
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    RedditVoteButtons(
                                                        score = replyScore,
                                                        voteStatus = replyVote,
                                                        onUpvote = { interactionManager.setUpvoteComment(reply.id) },
                                                        onDownvote = { interactionManager.setDownvoteComment(reply.id) },
                                                        isSmall = true
                                                    )

                                                    Text(
                                                        text = "Yanıtla",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = primaryBlue,
                                                        modifier = Modifier.clickable {
                                                            replyingToComment = comment
                                                            isCommentComposerExpanded = true
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // 1'den fazla yanıt varsa "Tüm yanıtları gör" butonu
                                    if (comment.replies.size > 1) {
                                        val remaining = comment.replies.size - 1
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .clickable {
                                                    expandedRepliesMap[comment.id] = !isExpanded
                                                }
                                                .padding(vertical = 4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(18.dp)
                                                    .height(1.5.dp)
                                                    .background(primaryBlue.copy(alpha = 0.5f))
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isExpanded) "─── Yanıtları gizle" else "─── Tüm yanıtları gör ($remaining yanıt daha)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = primaryBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // -------------------------------------------------------------
        // 3. Sabit Alt Yorum Çubuğu (Reddit / Instagram Bottom Bar)
        // -------------------------------------------------------------
        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

        // Birine yanıt veriliyorsa görünen şık yanıt başlığı
        if (replyingToComment != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEEF2FF))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Reply,
                        contentDescription = null,
                        tint = primaryBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${replyingToComment!!.authorName} kullanıcısına yanıt veriliyor",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryBlue
                    )
                }
                IconButton(
                    onClick = { replyingToComment = null },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Vazgeç",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            HorizontalDivider(color = Color(0xFFE0E7FF), thickness = 1.dp)
        }

        // -------------------------------------------------------------
        // 3. Yeni Yorum Ekleme Kartı (Başta tek satır; dokununca büyür ve tüm özellikler açılır)
        // -------------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFFBF7))
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .animateContentSize()
        ) {
            if (!isCommentComposerExpanded) {
                // Daraltılmış tek satırlık Add comment... çubuğu (ikon/buton yok)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(greyBoxBg)
                        .clickable { isCommentComposerExpanded = true }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = if (commentInput.isNotBlank()) commentInput else "Add comment...",
                        color = if (commentInput.isNotBlank()) Color(0xFF1E293B) else Color(0xFF64748B),
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(greyBoxBg)
                        .padding(12.dp)
                ) {
                    // Üst Satır: Avatar + @handle | Sağda Anonim Geçişi + Küçültme Oku
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (isAnonymousComment) Color(0xFF334155) else Color(0xFFB668E8)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isAnonymousComment) {
                                    Text("🕵️", fontSize = 14.sp)
                                } else {
                                    RemoteImage(url = currentUserAvatar, contentDescription = currentUserName)
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAnonymousComment) anonymousCommentNick.ifBlank { "Anonim Kullanıcı" } else currentUserHandle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = navNavy
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isAnonymousComment) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.White.copy(alpha = 0.75f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("@", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    BasicTextField(
                                        value = anonymousCommentNick,
                                        onValueChange = { anonymousCommentNick = it.take(16) },
                                        singleLine = true,
                                        textStyle = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = navNavy),
                                        cursorBrush = SolidColor(navNavy),
                                        modifier = Modifier.widthIn(min = 48.dp, max = 90.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isAnonymousComment) Color(0xFF1E293B) else Color.White.copy(alpha = 0.65f))
                                    .clickable { isAnonymousComment = !isAnonymousComment }
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (isAnonymousComment) "🕵️ Anonim Açık" else "🕵️ Anonim",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isAnonymousComment) Color.White else navNavy
                                )
                            }
                            IconButton(
                                onClick = {
                                    isCommentComposerExpanded = false
                                    activeCommentPanel = null
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = "Daralt",
                                    tint = mutedIconColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Orta Alan: Add comment...
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 4.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        if (commentInput.isEmpty()) {
                            Text(
                                text = if (replyingToComment != null) "${replyingToComment!!.authorName} için yanıt yaz..." else "Add comment...",
                                color = Color(0xFF8E8E8E),
                                fontSize = 13.sp
                            )
                        }
                        BasicTextField(
                            value = commentInput,
                            onValueChange = { commentInput = it },
                            textStyle = TextStyle(fontSize = 13.sp, color = Color(0xFF1E293B)),
                            cursorBrush = SolidColor(navNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(commentFocusRequester)
                                .padding(bottom = 8.dp)
                        )
                    }

                    // Fotoğraf / Video Yükleme Alanı
                    if (activeCommentPanel == "MEDIA" || commentMedia.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        InlineMediaUploadPanel(
                            mediaList = commentMedia,
                            showUploadControls = activeCommentPanel == "MEDIA",
                            navNavy = navNavy,
                            onAddPhoto = {
                                val idx = commentMedia.size + 1
                                commentMedia.add(
                                    AttachedMediaItem(
                                        id = System.currentTimeMillis() + idx,
                                        isVideo = false,
                                        previewUrl = "https://picsum.photos/seed/cmt-img-${idx}-${System.currentTimeMillis() % 100}/300/300"
                                    )
                                )
                            },
                            onAddVideo = {
                                val idx = commentMedia.size + 1
                                commentMedia.add(
                                    AttachedMediaItem(
                                        id = System.currentTimeMillis() + idx,
                                        isVideo = true,
                                        previewUrl = "https://picsum.photos/seed/cmt-vid-${idx}-${System.currentTimeMillis() % 100}/300/300"
                                    )
                                )
                            }
                        )
                    }

                    // Dosya Yükleme Alanı (.zip, .pdf, .docx)
                    if (activeCommentPanel == "FILE" || commentFiles.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        InlineFileUploadPanel(
                            fileList = commentFiles,
                            showUploadControls = activeCommentPanel == "FILE",
                            navNavy = navNavy,
                            onAddFile = { prefix, ext, emoji ->
                                val idx = commentFiles.size + 1
                                commentFiles.add(
                                    AttachedFileItem(
                                        id = System.currentTimeMillis() + idx,
                                        name = "${prefix}_$idx.$ext",
                                        sizeLabel = "${idx}.2 MB",
                                        iconEmoji = emoji
                                    )
                                )
                            }
                        )
                    }

                    // Tüm Emojiler Sekmesi
                    if (activeCommentPanel == "EMOJI") {
                        Spacer(modifier = Modifier.height(6.dp))
                        InlineEmojiPickerPanel(
                            navNavy = navNavy,
                            onEmojiSelected = { emoji ->
                                commentInput += emoji
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Alt Satır: Solda 3 İkon (Görsel/Video, Ataç/Dosya, Emoji Sekmesi) | Sağda Lacivert Gönder Dairesi
                    val canSendComment = commentInput.isNotBlank() || commentMedia.isNotEmpty() || commentFiles.isNotEmpty()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = "Fotoğraf ve Video Yükle",
                                tint = if (activeCommentPanel == "MEDIA" || commentMedia.isNotEmpty()) navNavy else mutedIconColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clickable {
                                        activeCommentPanel = if (activeCommentPanel == "MEDIA") null else "MEDIA"
                                    }
                            )
                            Icon(
                                imageVector = Icons.Outlined.AttachFile,
                                contentDescription = "Dosya Yükle (.zip, .pdf)",
                                tint = if (activeCommentPanel == "FILE" || commentFiles.isNotEmpty()) navNavy else mutedIconColor,
                                modifier = Modifier
                                    .size(21.dp)
                                    .clickable {
                                        activeCommentPanel = if (activeCommentPanel == "FILE") null else "FILE"
                                    }
                            )
                            Icon(
                                imageVector = Icons.Outlined.SentimentSatisfiedAlt,
                                contentDescription = "Emoji Seç",
                                tint = if (activeCommentPanel == "EMOJI") navNavy else mutedIconColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clickable {
                                        activeCommentPanel = if (activeCommentPanel == "EMOJI") null else "EMOJI"
                                    }
                            )
                        }

                        // Sağda Yuvarlak Lacivert Gönder Butonu
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (canSendComment) navNavy else navNavy.copy(alpha = 0.7f))
                                .clickable {
                                    if (canSendComment) {
                                        val attachmentsSummary = buildString {
                                            if (commentMedia.isNotEmpty()) {
                                                val imgCount = commentMedia.count { !it.isVideo }
                                                val vidCount = commentMedia.count { it.isVideo }
                                                if (imgCount > 0) append(" [📷 $imgCount Fotoğraf]")
                                                if (vidCount > 0) append(" [🎬 $vidCount Video]")
                                            }
                                            commentFiles.forEach { append(" [${it.iconEmoji} ${it.name}]") }
                                        }
                                        val finalText = (commentInput.trim() + attachmentsSummary).trim()

                                        val effAuthor = if (isAnonymousComment) anonymousCommentNick.trim().ifBlank { "Anonim Kullanıcı" } else currentUserName
                                        val effUsername = if (isAnonymousComment) "@${effAuthor.lowercase().replace(" ", "")}" else profileManager.getUserHandle()
                                        val effAvatar = if (isAnonymousComment) "" else currentUserAvatar

                                        if (replyingToComment != null) {
                                            val targetParent = replyingToComment!!
                                            val newReply = interactionManager.addReply(
                                                postId = post.id,
                                                parentCommentId = targetParent.id,
                                                authorName = effAuthor,
                                                authorUsername = effUsername,
                                                authorAvatar = effAvatar,
                                                text = finalText,
                                                isAnonymous = isAnonymousComment
                                            )
                                            if (newReply != null) {
                                                val idx = comments.indexOfFirst { it.id == targetParent.id }
                                                if (idx != -1) {
                                                    val currentReplies = comments[idx].replies
                                                    val updatedReplies = (currentReplies + newReply).toMutableList()
                                                    comments[idx] = comments[idx].copy(replies = updatedReplies)
                                                    expandedRepliesMap[targetParent.id] = true
                                                }
                                            }
                                            replyingToComment = null
                                            commentInput = ""
                                            commentMedia.clear()
                                            commentFiles.clear()
                                            activeCommentPanel = null
                                            isCommentComposerExpanded = false
                                            keyboardController?.hide()
                                            focusManager.clearFocus()
                                            val msg = if (isAnonymousComment) "Yanıtınız anonim olarak paylaşıldı (Rumuz: $effAuthor)!" else "Yanıtınız paylaşıldı!"
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        } else {
                                            val newComment = interactionManager.addComment(
                                                postId = post.id,
                                                authorName = effAuthor,
                                                authorUsername = effUsername,
                                                authorAvatar = effAvatar,
                                                text = finalText,
                                                isAnonymous = isAnonymousComment
                                            )
                                            comments.add(newComment)
                                            commentInput = ""
                                            commentMedia.clear()
                                            commentFiles.clear()
                                            activeCommentPanel = null
                                            isCommentComposerExpanded = false
                                            keyboardController?.hide()
                                            focusManager.clearFocus()
                                            val msg = if (isAnonymousComment) "Yorumunuz anonim olarak paylaşıldı (Rumuz: $effAuthor)!" else "Yorumunuz paylaşıldı!"
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            scope.launch {
                                                listState.animateScrollToItem(comments.size)
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Gönder",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

