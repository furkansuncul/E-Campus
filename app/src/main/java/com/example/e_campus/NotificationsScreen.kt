package com.example.e_campus

import android.widget.Toast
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.e_campus.ui.theme.ECampusTheme

enum class NotificationAvatarType {
    GreyAvatar,
    BlueCircle,
    None
}

data class NotificationItemData(
    val avatarType: NotificationAvatarType,
    val title: String = ""
)

@Composable
fun NotificationsPageView(
    modifier: Modifier = Modifier,
    onOpenMenu: () -> Unit = {},
    onUserClick: (UserProfileData) -> Unit = {},
    onClubClick: (MockClub) -> Unit = {},
    onPostClick: (MockFeedPost, String?) -> Unit = { _, _ -> },
    primaryBlue: Color = Color(0xFF0052CC)
) {
    val context = LocalContext.current
    val userManager = remember { UserManager(context) }
    val interactionManager = remember { PostInteractionManager(context) }
    val itemBg = Color(0xFFE8E8E8)
    val purpleBorder = Color(0xFF8B5CF6)

    val notifications = listOf(
        NotificationItemData(NotificationAvatarType.GreyAvatar, "Yeni mesaj isteği"),
        NotificationItemData(NotificationAvatarType.BlueCircle, "Topluluk duyurusu"),
        NotificationItemData(NotificationAvatarType.BlueCircle, "Kampüs etkinliği"),
        NotificationItemData(NotificationAvatarType.None, "Sistem bildirimi"),
        NotificationItemData(NotificationAvatarType.GreyAvatar, "Profilini görüntüleyenler")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        // -------------------------------------------------------------
        // 1. Üst Bar: Sol Hamburger + Sağ Sohbet İkonu
        // -------------------------------------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sol: Hamburger Menü
            IconButton(onClick = onOpenMenu) {
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = "Menü",
                    tint = Color.Black,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Sağ: Sohbet / Mesaj Balonu İkonu
            Box(
                modifier = Modifier.clickable {
                    Toast.makeText(context, "Mesajlar kutusu", Toast.LENGTH_SHORT).show()
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "Mesajlar",
                    tint = Color(0xFFB0B0B0),
                    modifier = Modifier.size(30.dp)
                )
                // Sol üstteki küçük bildirim noktası
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(Color(0xFFCBD5E1), CircleShape)
                        .align(Alignment.TopStart)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // -------------------------------------------------------------
        // 2. Üst Vurgulu Kutu (Çizimdeki Mor Çerçeveli Kutu)
        // -------------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(itemBg, shape = RoundedCornerShape(6.dp))
                .border(2.dp, purpleBorder, shape = RoundedCornerShape(6.dp))
                .clickable {
                    Toast.makeText(context, "Önemli duyuru alanı", Toast.LENGTH_SHORT).show()
                }
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "📢 Kulüp Haftası başvuruları açıldı! Son gün 15 Kasım.",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E293B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // -------------------------------------------------------------
        // 3. Bildirim Listesi Öğeleri
        // -------------------------------------------------------------
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            mockNotifications.forEach { item ->
                NotificationRowItem(
                    item = item,
                    primaryBlue = primaryBlue,
                    itemBg = itemBg,
                    onClick = {
                        if (!item.targetPostId.isNullOrBlank()) {
                            val targetPost = interactionManager.findPostById(item.targetPostId)
                            if (targetPost != null) {
                                onPostClick(targetPost, item.targetCommentId)
                                return@NotificationRowItem
                            }
                        }
                        val matchedClub = mockClubs.find { item.text.contains(it.name.take(4), ignoreCase = true) }
                        if (matchedClub != null) {
                            onClubClick(matchedClub)
                        } else {
                            val matchedUser = userManager.getAllUsers().find { user ->
                                item.text.contains(user.name.split(" ").first(), ignoreCase = true)
                            }
                            if (matchedUser != null) {
                                onUserClick(matchedUser)
                            } else {
                                Toast.makeText(context, item.text, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // -------------------------------------------------------------
        // 4. "See more" (Daha Fazla Gör) Butonu
        // -------------------------------------------------------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    Toast.makeText(context, "Daha fazla bildirim yükleniyor...", Toast.LENGTH_SHORT).show()
                }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "See more",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Normal
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// Bildirim Satır Bileşeni (avatar + metin + zaman; okunmamışlar mavi halka/nokta ile)
@Composable
fun NotificationRowItem(
    item: MockNotification,
    primaryBlue: Color,
    itemBg: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar: okunmamışsa mavi halka
        val avatarModifier = if (item.unread) {
            Modifier
                .size(36.dp)
                .border(2.dp, primaryBlue, CircleShape)
                .padding(2.dp)
        } else {
            Modifier.size(36.dp)
        }
        Box(modifier = avatarModifier) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFCBD5E1), CircleShape)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(20.dp)
                )
                RemoteImage(url = item.avatarUrl)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))

        // Bildirim İçerik Kutusu (Gri Kutu)
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 44.dp)
                .background(itemBg, shape = RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.text,
                    fontSize = 12.sp,
                    fontWeight = if (item.unread) FontWeight.SemiBold else FontWeight.Normal,
                    color = Color(0xFF1E293B),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = item.time, fontSize = 10.sp, color = Color.Gray)
            }
            if (item.unread) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(primaryBlue, CircleShape)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NotificationsPageViewPreview() {
    ECampusTheme {
        NotificationsPageView()
    }
}

