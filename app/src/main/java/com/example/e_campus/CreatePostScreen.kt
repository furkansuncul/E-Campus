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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.SentimentSatisfiedAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.e_campus.ui.theme.ECampusTheme
import kotlinx.coroutines.launch

data class PostTypeChip(
    val title: String,
    val icon: ImageVector
)

data class DrawPath(
    val points: List<Offset>,
    val color: Color,
    val strokeWidth: Float
)

data class AttachedMediaItem(
    val id: Long,
    val isVideo: Boolean,
    val previewUrl: String
)

data class AttachedFileItem(
    val id: Long,
    val name: String,
    val sizeLabel: String,
    val iconEmoji: String
)

val campusEmojiPalette = listOf(
    "😀", "😂", "🥰", "😎", "🤔", "😭", "🥳", "🤩",
    "🔥", "❤️", "👍", "👏", "🎉", "🚀", "💯", "🤝",
    "💻", "📸", "🎸", "🏀", "🎮", "📚", "✨", "💡",
    "🙏", "👀", "😱", "😴", "💜", "💙", "💚", "🎓",
    "🏆", "⚡", "🌟", "📌", "☕", "🍕", "🎵", "📝"
)

@Composable
fun CreatePostView(
    onNavigateBack: () -> Unit,
    onPostCreated: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    primaryBlue: Color = Color(0xFF0052CC)
) {
    BackHandler {
        onNavigateBack()
    }

    val context = LocalContext.current
    val profileManager = remember { ProfileDataManager(context) }
    val scope = rememberCoroutineScope()

    val warmCreamBg = Color(0xFFFFFBF7)
    val navNavy = Color(0xFF0F4C81)
    val greyCardBg = Color(0xFFDCDCDC)
    val mutedIconColor = Color(0xFF7A7A7A)

    val maxCharacters = 300
    var postTitle by remember { mutableStateOf("") }
    var postText by remember { mutableStateOf("") }

    // Topluluk seçimi (Yalnızca üyesi olunan topluluklar)
    val joinedClubs = remember(PostInteractionManager.globalInteractionVersion) {
        profileManager.getJoinedClubs()
    }
    var selectedClub by remember { mutableStateOf<MockClub?>(joinedClubs.firstOrNull()) }
    LaunchedEffect(joinedClubs) {
        if (selectedClub == null || joinedClubs.none { it.id == selectedClub?.id }) {
            selectedClub = joinedClubs.firstOrNull()
        }
    }
    var isCommunityDropdownExpanded by remember { mutableStateOf(false) }

    // Anonim paylaşım durumu (Visibility / Post Anonymously)
    var isAnonymousPost by remember { mutableStateOf(false) }
    var anonymousNickname by remember { mutableStateOf("Anonim Kullanıcı") }

    // Alt 3 İkon Paneli: "MEDIA" (Fotoğraf/Video), "FILE" (Zip/Pdf/Belge), "EMOJI" (Tüm Emojiler)
    var activeBottomPanel by remember { mutableStateOf<String?>(null) }
    val attachedMedia = remember { mutableStateListOf<AttachedMediaItem>() }
    val attachedFiles = remember { mutableStateListOf<AttachedFileItem>() }

    val canSubmit = selectedClub != null && (postTitle.isNotBlank() || postText.isNotBlank() || attachedMedia.isNotEmpty() || attachedFiles.isNotEmpty())

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(warmCreamBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // -------------------------------------------------------------
        // 1. Üst Başlık: Bağımsız Geri Ok Tuşu + Create post Başlığı
        // -------------------------------------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = navNavy,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Create post",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = navNavy
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // -------------------------------------------------------------
        // 2. Kutucuksuz Altı Çizili Topluluk Seçici (@topluluk)
        // -------------------------------------------------------------
        Column(modifier = Modifier.fillMaxWidth()) {
            Box {
                Row(
                    modifier = Modifier
                        .clickable { isCommunityDropdownExpanded = !isCommunityDropdownExpanded }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedClub != null) "@${selectedClub!!.tag.removePrefix("#")}" else "Topluluk Seç",
                        color = navNavy,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "↕",
                        color = navNavy,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                val menuScrollState = rememberScrollState()
                val totalOptions = joinedClubs.size

                DropdownMenu(
                    expanded = isCommunityDropdownExpanded,
                    onDismissRequest = { isCommunityDropdownExpanded = false },
                    modifier = Modifier
                        .background(Color(0xFF475569), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF64748B), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 176.dp)
                            .verticalScroll(menuScrollState)
                    ) {
                        if (joinedClubs.isEmpty()) {
                            DropdownMenuItem(
                                modifier = Modifier.height(44.dp),
                                text = {
                                    Text(
                                        text = "Önce bir topluluğa katılmalısın",
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 12.sp
                                    )
                                },
                                onClick = { isCommunityDropdownExpanded = false }
                            )
                        } else {
                            joinedClubs.forEach { club ->
                                DropdownMenuItem(
                                    modifier = Modifier.height(44.dp),
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "@${club.tag.removePrefix("#")}",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = if (selectedClub?.id == club.id) FontWeight.Bold else FontWeight.Normal
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "(${club.name})",
                                                color = Color(0xFFCBD5E1),
                                                fontSize = 11.sp
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedClub = club
                                        isCommunityDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 4'ten fazla seçenek varsa aşağı kaydırmayı belirten ok göstergesi
                    if (totalOptions > 4) {
                        HorizontalDivider(color = Color(0xFF64748B), thickness = 0.5.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF334155))
                                .clickable {
                                    scope.launch {
                                        menuScrollState.animateScrollTo(menuScrollState.maxValue)
                                    }
                                }
                                .padding(vertical = 5.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Aşağı Kaydır",
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Aşağı kaydır (${totalOptions - 4}+)",
                                fontSize = 10.sp,
                                color = Color(0xFFCBD5E1),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            if (joinedClubs.isEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Paylaşım yapmak için önce bir topluluğa üye olmalısın.",
                    fontSize = 12.sp,
                    color = Color(0xFFDC2626),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // -------------------------------------------------------------
        // 3. Başlık Alanı (Title)
        // -------------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(greyCardBg)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (postTitle.isEmpty()) {
                Text(
                    text = "Title",
                    fontSize = 13.sp,
                    color = Color(0xFF8E8E8E),
                    fontWeight = FontWeight.Medium
                )
            }
            BasicTextField(
                value = postTitle,
                onValueChange = { if (it.length <= 80) postTitle = it },
                singleLine = true,
                textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = navNavy),
                cursorBrush = SolidColor(navNavy),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // -------------------------------------------------------------
        // 4. Ana İçerik Kartı: Body text + Medya / Dosya / Emoji Panelleri
        // -------------------------------------------------------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 210.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(greyCardBg)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (activeBottomPanel != null || attachedMedia.isNotEmpty() || attachedFiles.isNotEmpty()) 64.dp else 130.dp)
                ) {
                    if (postText.isEmpty()) {
                        Text(
                            text = "Body text (optional)",
                            color = Color(0xFF8E8E8E),
                            fontSize = 13.sp
                        )
                    }
                    BasicTextField(
                        value = postText,
                        onValueChange = {
                            if (it.length <= maxCharacters) postText = it
                        },
                        textStyle = TextStyle(
                            fontSize = 13.sp,
                            color = Color(0xFF1E293B),
                            lineHeight = 18.sp
                        ),
                        cursorBrush = SolidColor(navNavy),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Eklenen Fotoğraf / Videoların Görüntülenmesi veya Medya Yükleme Alanı
                if (activeBottomPanel == "MEDIA" || attachedMedia.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    InlineMediaUploadPanel(
                        mediaList = attachedMedia,
                        showUploadControls = activeBottomPanel == "MEDIA",
                        navNavy = navNavy,
                        onAddPhoto = {
                            val idx = attachedMedia.size + 1
                            attachedMedia.add(
                                AttachedMediaItem(
                                    id = System.currentTimeMillis() + idx,
                                    isVideo = false,
                                    previewUrl = "https://picsum.photos/seed/upload-${idx}-${System.currentTimeMillis() % 100}/400/400"
                                )
                            )
                        },
                        onAddVideo = {
                            val idx = attachedMedia.size + 1
                            attachedMedia.add(
                                AttachedMediaItem(
                                    id = System.currentTimeMillis() + idx,
                                    isVideo = true,
                                    previewUrl = "https://picsum.photos/seed/vid-${idx}-${System.currentTimeMillis() % 100}/400/400"
                                )
                            )
                        }
                    )
                }

                // Eklenen Dosyaların (.zip, .pdf vb.) Görüntülenmesi veya Dosya Yükleme Alanı
                if (activeBottomPanel == "FILE" || attachedFiles.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    InlineFileUploadPanel(
                        fileList = attachedFiles,
                        showUploadControls = activeBottomPanel == "FILE",
                        navNavy = navNavy,
                        onAddFile = { prefix, ext, emoji ->
                            val idx = attachedFiles.size + 1
                            val sizes = listOf("1.2 MB", "3.4 MB", "850 KB", "5.1 MB")
                            attachedFiles.add(
                                AttachedFileItem(
                                    id = System.currentTimeMillis() + idx,
                                    name = "${prefix}_$idx.$ext",
                                    sizeLabel = sizes[idx % sizes.size],
                                    iconEmoji = emoji
                                )
                            )
                        }
                    )
                }

                // Tüm Emojilerin Olduğu Seçim Sekmesi
                if (activeBottomPanel == "EMOJI") {
                    Spacer(modifier = Modifier.height(12.dp))
                    InlineEmojiPickerPanel(
                        navNavy = navNavy,
                        onEmojiSelected = { emoji ->
                            if (postText.length + emoji.length <= maxCharacters) {
                                postText += emoji
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sol Alt 3 İkon: 1) Fotoğraf/Video, 2) Dosya Yükle (.zip vb.), 3) Emoji Sekmesi
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = "Fotoğraf ve Video Yükle",
                    tint = if (activeBottomPanel == "MEDIA" || attachedMedia.isNotEmpty()) navNavy else mutedIconColor,
                    modifier = Modifier
                        .size(23.dp)
                        .clickable {
                            activeBottomPanel = if (activeBottomPanel == "MEDIA") null else "MEDIA"
                        }
                )
                Icon(
                    imageVector = Icons.Outlined.AttachFile,
                    contentDescription = "Dosya Yükle (.zip, .pdf)",
                    tint = if (activeBottomPanel == "FILE" || attachedFiles.isNotEmpty()) navNavy else mutedIconColor,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable {
                            activeBottomPanel = if (activeBottomPanel == "FILE") null else "FILE"
                        }
                )
                Icon(
                    imageVector = Icons.Outlined.SentimentSatisfiedAlt,
                    contentDescription = "Emoji Seç",
                    tint = if (activeBottomPanel == "EMOJI") navNavy else mutedIconColor,
                    modifier = Modifier
                        .size(23.dp)
                        .clickable {
                            activeBottomPanel = if (activeBottomPanel == "EMOJI") null else "EMOJI"
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Karakter Sayacı (Sağ hizalı)
        val remaining = maxCharacters - postText.length
        Text(
            text = "$remaining/$maxCharacters character left",
            fontSize = 11.sp,
            color = Color(0xFF8E8E8E),
            modifier = Modifier.align(Alignment.End)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // -------------------------------------------------------------
        // 5. Visibility / Post Anonymously Kartı + Sağda Switch
        // -------------------------------------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(greyCardBg)
                    .clickable {
                        val nextState = !isAnonymousPost
                        isAnonymousPost = nextState
                        if (nextState && anonymousNickname.isBlank()) {
                            anonymousNickname = "Anonim Kullanıcı"
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = "Visibility",
                    tint = navNavy,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Visibility",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = navNavy
                    )
                    Text(
                        text = "Post Anonymously",
                        fontSize = 11.sp,
                        color = navNavy
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Switch(
                checked = isAnonymousPost,
                onCheckedChange = { checked ->
                    isAnonymousPost = checked
                    if (checked && anonymousNickname.isBlank()) {
                        anonymousNickname = "Anonim Kullanıcı"
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = navNavy,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFCBD5E1)
                )
            )
        }

        // Anonim açıksa görünür ve belirgin anonim rumuz giriş alanı
        if (isAnonymousPost) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F5F9))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "Anonim Nickname (İstersen değiştirebilirsin)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = navNavy
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(1.5.dp, navNavy, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Anonim İsim Düzenle",
                        tint = navNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (anonymousNickname.isEmpty()) {
                            Text(
                                text = "Anonim Kullanıcı",
                                fontSize = 14.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        BasicTextField(
                            value = anonymousNickname,
                            onValueChange = { anonymousNickname = it.take(25) },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A)
                            ),
                            cursorBrush = SolidColor(navNavy),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (anonymousNickname.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Temizle",
                            tint = Color(0xFF64748B),
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { anonymousNickname = "" }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Gönderide üstte seçtiğin topluluk, altında bu anonim isim görünür.",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // -------------------------------------------------------------
        // 6. POST Butonu
        // -------------------------------------------------------------
        Button(
            onClick = {
                val targetClub = selectedClub ?: return@Button
                val trimmedTitle = postTitle.trim()
                val filesNote = if (attachedFiles.isNotEmpty()) {
                    "\n\nEklenen Dosyalar:\n" + attachedFiles.joinToString("\n") { "${it.iconEmoji} ${it.name} (${it.sizeLabel})" }
                } else ""
                val trimmedBody = (postText.trim() + filesNote).trim()

                val finalTitle = when {
                    trimmedTitle.isNotBlank() -> trimmedTitle
                    trimmedBody.isNotBlank() -> trimmedBody.lines().firstOrNull()?.take(50) ?: "Yeni Kampüs Paylaşımı"
                    attachedMedia.any { it.isVideo } -> "Video Paylaşımı"
                    attachedMedia.isNotEmpty() -> "Fotoğraf Paylaşımı"
                    else -> "Dosya Paylaşımı"
                }

                val imageUrl = attachedMedia.firstOrNull()?.previewUrl ?: ""
                val anonName = if (isAnonymousPost) anonymousNickname.trim().ifBlank { "Anonim Kullanıcı" } else ""

                profileManager.addNewUserPost(
                    title = finalTitle,
                    description = trimmedBody,
                    imageUrl = imageUrl,
                    privacy = PostPrivacy.EVERYONE,
                    excludedUserNames = emptyList(),
                    clubId = targetClub.id,
                    isClubPost = true,
                    isAnonymous = isAnonymousPost,
                    anonymousName = anonName
                )
                PostInteractionManager.notifyInteractionChanged()

                val anonMsg = if (isAnonymousPost) " [Anonim: $anonName]" else ""
                Toast.makeText(context, "Gönderi paylaşıldı (${targetClub.name})$anonMsg! 🚀", Toast.LENGTH_SHORT).show()
                onPostCreated(trimmedBody.ifBlank { finalTitle })
                onNavigateBack()
            },
            enabled = canSubmit,
            modifier = Modifier
                .width(140.dp)
                .height(44.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = navNavy,
                disabledContainerColor = Color(0xFF94A3B8)
            )
        ) {
            Text(
                text = "POST",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 0.8.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// =====================================================================
// PAYLAŞILABİLİR PANEL 1: FOTOĞRAF & VİDEO YÜKLEME ALANI
// =====================================================================
@Composable
fun InlineMediaUploadPanel(
    mediaList: MutableList<AttachedMediaItem>,
    showUploadControls: Boolean,
    navNavy: Color,
    onAddPhoto: () -> Unit,
    onAddVideo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        if (showUploadControls) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(navNavy)
                        .clickable { onAddPhoto() }
                        .padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Fotoğraf Yükle", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF334155))
                        .clickable { onAddVideo() }
                        .padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Video Yükle", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (mediaList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        if (mediaList.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(mediaList, key = { _, item -> item.id }) { index, item ->
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF8E8E8E))
                    ) {
                        RemoteImage(url = item.previewUrl, contentDescription = "Yüklenen Medya")

                        if (item.isVideo) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Video", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(4.dp)
                                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("Video", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Kaldır (✕) butonu
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f))
                                .clickable { mediaList.removeAt(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Kaldır", tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                item {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, Color(0xFF94A3B8), RoundedCornerShape(12.dp))
                            .clickable { onAddPhoto() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Ekle", tint = navNavy, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }
}

// =====================================================================
// PAYLAŞILABİLİR PANEL 2: DOSYA YÜKLEME ALANI (.zip, .pdf, .docx)
// =====================================================================
@Composable
fun InlineFileUploadPanel(
    fileList: MutableList<AttachedFileItem>,
    showUploadControls: Boolean,
    navNavy: Color,
    onAddFile: (String, String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showUploadControls) {
            Text(
                text = "Dosya Yükle (Arşiv / Belge)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = navNavy
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FileUploadChip("📦 .ZIP", navNavy) { onAddFile("proje_paketi", "zip", "📦") }
                FileUploadChip("📄 .PDF", Color(0xFFB91C1C)) { onAddFile("ders_notlari", "pdf", "📄") }
                FileUploadChip("📝 .DOCX", Color(0xFF334155)) { onAddFile("rapor_taslagi", "docx", "📝") }
            }
        }

        if (fileList.isNotEmpty()) {
            fileList.forEachIndexed { index, file ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(file.iconEmoji, fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = file.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = navNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = file.sizeLabel,
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dosyayı Kaldır",
                        tint = Color(0xFF64748B),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { fileList.removeAt(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FileUploadChip(
    label: String,
    bgColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// =====================================================================
// PAYLAŞILABİLİR PANEL 3: TÜM EMOJİLERİN OLDUĞU SEÇİM SEKMESİ
// =====================================================================
@Composable
fun InlineEmojiPickerPanel(
    navNavy: Color,
    onEmojiSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(
            text = "Emoji Seç",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = navNavy
        )
        Spacer(modifier = Modifier.height(6.dp))
        campusEmojiPalette.chunked(8).forEach { rowEmojis ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                rowEmojis.forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onEmojiSelected(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

// Ortasında Artı (+) İkonu Olan Yuva Kutusu
@Composable
fun AddSlotBox(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFFE2E8F0),
    iconSize: androidx.compose.ui.unit.Dp = 22.dp,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = "Ekle",
            tint = Color(0xFF888888),
            modifier = Modifier.size(iconSize)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreatePostViewPreview() {
    ECampusTheme {
        CreatePostView(onNavigateBack = {})
    }
}
